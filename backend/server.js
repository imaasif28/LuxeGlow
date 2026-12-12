const http = require("node:http");
const crypto = require("node:crypto");
const { loadDb, saveDb } = require("./store");
const { authenticateRequest, requireRole } = require("./auth");
const { evaluateRestockAlert } = require("./notifications");

const PORT = Number(process.env.PORT || 8080);

function sendJson(res, status, data) {
  res.writeHead(status, {
    "Content-Type": "application/json",
    "Access-Control-Allow-Origin": "*",
    "Access-Control-Allow-Methods": "GET,POST,PUT,PATCH,DELETE,OPTIONS",
    "Access-Control-Allow-Headers": "Content-Type,Authorization,X-Demo-User-Id,X-Brand",
  });
  res.end(JSON.stringify(data));
}

function readJsonBody(req) {
  return new Promise((resolve, reject) => {
    let raw = "";
    req.on("data", (chunk) => {
      raw += chunk;
      if (raw.length > 1e6) reject(new Error("Payload too large"));
    });
    req.on("end", () => {
      if (!raw) return resolve({});
      try {
        resolve(JSON.parse(raw));
      } catch (e) {
        reject(new Error("Invalid JSON body"));
      }
    });
    req.on("error", reject);
  });
}

function createServer() {
  return http.createServer(async (req, res) => {
    if (req.method === "OPTIONS") {
      return sendJson(res, 204, {});
    }

    const url = new URL(req.url, `http://${req.headers.host || "localhost"}`);
    const pathname = url.pathname;

    if (req.method === "GET" && pathname === "/v1/health") {
      return sendJson(res, 200, {
        status: "ok",
        brand: "Aafiya Glam Studio",
        timestamp: Date.now(),
      });
    }

    const db = loadDb();

    // Public catalog read (optional auth)
    if (req.method === "GET" && pathname === "/v1/products") {
      const category = url.searchParams.get("category");
      const search = (url.searchParams.get("search") || "").toLowerCase();
      const lowStockOnly = url.searchParams.get("lowStockOnly") === "true";

      const result = db.products.filter((p) => {
        if (category && p.category !== category) return false;
        if (lowStockOnly && p.stockQuantity > p.lowStockThreshold) return false;
        if (
          search &&
          !p.name.toLowerCase().includes(search) &&
          !p.brand.toLowerCase().includes(search) &&
          !p.shadeOrVariant.toLowerCase().includes(search)
        ) {
          return false;
        }
        return true;
      });
      return sendJson(res, 200, result);
    }

    // All remaining endpoints require authentication
    const auth = authenticateRequest(req, db);
    if (auth.error) {
      return sendJson(res, auth.status, { error: auth.error });
    }
    const actor = auth.user;

    try {
      // PUT /v1/products/:id (Admin creates or updates product)
      const putProductMatch = pathname.match(/^\/v1\/products\/([^/]+)$/);
      if (req.method === "PUT" && putProductMatch) {
        const forbidden = requireRole(actor, ["ADMIN"]);
        if (forbidden) return sendJson(res, forbidden.status, { error: forbidden.error });

        const body = await readJsonBody(req);
        const id = putProductMatch[1];
        if (!body.name || !body.brand || !body.sku || Number(body.price) <= 0) {
          return sendJson(res, 400, { error: "Valid name, brand, sku, and positive price required" });
        }

        const product = {
          id,
          sku: String(body.sku),
          name: String(body.name),
          brand: String(body.brand),
          category: String(body.category || "SKINCARE"),
          shadeOrVariant: String(body.shadeOrVariant || "Standard"),
          price: Number(body.price),
          stockQuantity: Math.max(0, Number(body.stockQuantity ?? 0)),
          lowStockThreshold: Math.max(0, Number(body.lowStockThreshold ?? 5)),
          updatedAtMillis: Date.now(),
        };

        const idx = db.products.findIndex((p) => p.id === id);
        if (idx >= 0) db.products[idx] = product;
        else db.products.push(product);

        evaluateRestockAlert(db, product);
        saveDb(db);
        return sendJson(res, 200, product);
      }

      // PATCH /v1/products/:id/stock (Admin adjusts stock)
      const stockMatch = pathname.match(/^\/v1\/products\/([^/]+)\/stock$/);
      if (req.method === "PATCH" && stockMatch) {
        const forbidden = requireRole(actor, ["ADMIN"]);
        if (forbidden) return sendJson(res, forbidden.status, { error: forbidden.error });

        const body = await readJsonBody(req);
        const delta = Number(body.delta);
        if (!Number.isInteger(delta)) {
          return sendJson(res, 400, { error: "Integer delta is required" });
        }

        const product = db.products.find((p) => p.id === stockMatch[1]);
        if (!product) return sendJson(res, 404, { error: "Product not found" });
        if (product.stockQuantity + delta < 0) {
          return sendJson(res, 409, {
            error: `Stock cannot become negative (current: ${product.stockQuantity})`,
          });
        }

        product.stockQuantity += delta;
        product.updatedAtMillis = Date.now();
        evaluateRestockAlert(db, product);
        saveDb(db);
        return sendJson(res, 200, product);
      }

      // GET /v1/sales
      if (req.method === "GET" && pathname === "/v1/sales") {
        const forbidden = requireRole(actor, ["ADMIN", "STAFF"]);
        if (forbidden) return sendJson(res, forbidden.status, { error: forbidden.error });
        return sendJson(res, 200, db.sales);
      }

      // POST /v1/sales (Atomic sale + stock decrement + restock alert evaluation)
      if (req.method === "POST" && pathname === "/v1/sales") {
        const body = await readJsonBody(req);
        const items = Array.isArray(body.items) ? body.items : [];
        if (items.length === 0) {
          return sendJson(res, 400, { error: "Sale must include at least one item" });
        }

        for (const item of items) {
          const product = db.products.find((p) => p.id === item.productId);
          if (!product) {
            return sendJson(res, 404, { error: `Product ${item.productId} not found` });
          }
          if (!Number.isInteger(item.quantity) || item.quantity <= 0) {
            return sendJson(res, 400, { error: `Invalid quantity for ${product.name}` });
          }
          if (product.stockQuantity < item.quantity) {
            return sendJson(res, 409, {
              error: `Insufficient stock for ${product.name}: available ${product.stockQuantity}`,
            });
          }
        }

        const normalizedItems = items.map((item) => {
          const product = db.products.find((p) => p.id === item.productId);
          product.stockQuantity -= item.quantity;
          product.updatedAtMillis = Date.now();
          evaluateRestockAlert(db, product);
          return {
            productId: product.id,
            productName: `${product.name} (${product.shadeOrVariant})`,
            unitPrice: product.price,
            quantity: item.quantity,
          };
        });

        const sale = {
          id: body.id || `sale-${crypto.randomUUID().slice(0, 8)}`,
          items: normalizedItems,
          totalAmount: normalizedItems.reduce((sum, i) => sum + i.unitPrice * i.quantity, 0),
          paymentMethod: body.paymentMethod || "CARD",
          cashierOrBuyerId: actor.id,
          cashierOrBuyerName: actor.name,
          createdAtMillis: Date.now(),
        };

        db.sales.unshift(sale);
        saveDb(db);
        return sendJson(res, 201, sale);
      }

      // GET /v1/alerts/restock
      if (req.method === "GET" && pathname === "/v1/alerts/restock") {
        const forbidden = requireRole(actor, ["ADMIN", "STAFF"]);
        if (forbidden) return sendJson(res, forbidden.status, { error: forbidden.error });
        return sendJson(res, 200, db.restockAlerts);
      }

      // POST /v1/alerts/restock/:id/acknowledge
      const ackMatch = pathname.match(/^\/v1\/alerts\/restock\/([^/]+)\/acknowledge$/);
      if (req.method === "POST" && ackMatch) {
        const forbidden = requireRole(actor, ["ADMIN", "STAFF"]);
        if (forbidden) return sendJson(res, forbidden.status, { error: forbidden.error });

        const alert = db.restockAlerts.find((a) => a.id === ackMatch[1]);
        if (!alert) return sendJson(res, 404, { error: "Restock alert not found" });
        alert.isAcknowledged = true;
        saveDb(db);
        return sendJson(res, 200, alert);
      }

      // GET /v1/users
      if (req.method === "GET" && pathname === "/v1/users") {
        const forbidden = requireRole(actor, ["ADMIN"]);
        if (forbidden) return sendJson(res, forbidden.status, { error: forbidden.error });
        return sendJson(res, 200, db.users);
      }

      // PATCH /v1/users/:id/role
      const roleMatch = pathname.match(/^\/v1\/users\/([^/]+)\/role$/);
      if (req.method === "PATCH" && roleMatch) {
        const forbidden = requireRole(actor, ["ADMIN"]);
        if (forbidden) return sendJson(res, forbidden.status, { error: forbidden.error });

        const body = await readJsonBody(req);
        const newRole = body.role;
        if (!["ADMIN", "STAFF", "CUSTOMER"].includes(newRole)) {
          return sendJson(res, 400, { error: "Invalid role" });
        }

        const target = db.users.find((u) => u.id === roleMatch[1]);
        if (!target) return sendJson(res, 404, { error: "User not found" });

        if (target.role === "ADMIN" && newRole !== "ADMIN") {
          const activeAdmins = db.users.filter((u) => u.role === "ADMIN" && u.isActive);
          if (activeAdmins.length <= 1) {
            return sendJson(res, 409, { error: "Cannot demote the last active Admin" });
          }
        }

        target.role = newRole;
        saveDb(db);
        return sendJson(res, 200, target);
      }

      // POST /v1/notifications/fcm-token
      if (req.method === "POST" && pathname === "/v1/notifications/fcm-token") {
        const body = await readJsonBody(req);
        if (!body.token) return sendJson(res, 400, { error: "FCM token is required" });
        const existing = db.fcmTokens.find((t) => t.userId === actor.id);
        if (existing) {
          existing.token = body.token;
          existing.role = actor.role;
        } else {
          db.fcmTokens.push({ userId: actor.id, role: actor.role, token: body.token });
        }
        saveDb(db);
        return sendJson(res, 200, { registered: true });
      }

      return sendJson(res, 404, { error: `Route not found: ${req.method} ${pathname}` });
    } catch (err) {
      return sendJson(res, 400, { error: err.message || "Bad request" });
    }
  });
}

if (require.main === module) {
  const server = createServer();
  server.listen(PORT, () => {
    console.log(`Aafiya Glam Studio API listening on http://localhost:${PORT}/v1`);
  });
}

module.exports = { createServer };
