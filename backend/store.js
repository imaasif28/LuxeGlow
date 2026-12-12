const fs = require("node:fs");
const path = require("node:path");

const DB_PATH = path.join(__dirname, "db.json");

function createInitialData() {
  const now = Date.now();
  const products = [
    {
      id: "prod-1",
      sku: "AGS-SER-001",
      name: "Hyaluronic Dew Serum",
      brand: "Aafiya Glam Studio",
      category: "SERUM",
      shadeOrVariant: "30ml Clear",
      price: 1299.0,
      stockQuantity: 18,
      lowStockThreshold: 6,
      updatedAtMillis: now,
    },
    {
      id: "prod-2",
      sku: "AGS-LIP-004",
      name: "Velvet Matte Lipstick",
      brand: "Veloura",
      category: "LIPSTICK",
      shadeOrVariant: "Ruby Rose 04",
      price: 799.0,
      stockQuantity: 4,
      lowStockThreshold: 5,
      updatedAtMillis: now,
    },
    {
      id: "prod-3",
      sku: "AGS-FND-012",
      name: "Luminous Silk Foundation",
      brand: "Aurelia",
      category: "FOUNDATION",
      shadeOrVariant: "Warm Ivory 2N",
      price: 1899.0,
      stockQuantity: 12,
      lowStockThreshold: 5,
      updatedAtMillis: now,
    },
    {
      id: "prod-4",
      sku: "AGS-SKN-007",
      name: "Rosewater Barrier Mist",
      brand: "Botanica",
      category: "SKINCARE",
      shadeOrVariant: "100ml",
      price: 649.0,
      stockQuantity: 0,
      lowStockThreshold: 5,
      updatedAtMillis: now,
    },
    {
      id: "prod-5",
      sku: "AGS-EYE-009",
      name: "Tubing Lash Mascara",
      brand: "Aafiya Glam Studio",
      category: "EYE_MAKEUP",
      shadeOrVariant: "Obsidian Black",
      price: 899.0,
      stockQuantity: 15,
      lowStockThreshold: 4,
      updatedAtMillis: now,
    },
    {
      id: "prod-6",
      sku: "AGS-FRG-002",
      name: "White Tea & Peony EDP",
      brand: "Maison Fleur",
      category: "FRAGRANCE",
      shadeOrVariant: "50ml",
      price: 2999.0,
      stockQuantity: 3,
      lowStockThreshold: 3,
      updatedAtMillis: now,
    },
  ];

  const restockAlerts = products
    .filter((p) => p.stockQuantity <= p.lowStockThreshold)
    .map((p) => ({
      id: `alert-${p.id}`,
      productId: p.id,
      productName: p.name,
      brand: p.brand,
      currentStock: p.stockQuantity,
      threshold: p.lowStockThreshold,
      severity: p.stockQuantity <= 0 ? "CRITICAL" : "LOW",
      isAcknowledged: false,
      createdAtMillis: now,
    }));

  const users = [
    {
      id: "user-admin",
      name: "Maya Lin",
      email: "maya.admin@aafiyaglam.com",
      role: "ADMIN",
      isActive: true,
    },
    {
      id: "user-staff",
      name: "Zoe Alvarez",
      email: "zoe.staff@aafiyaglam.com",
      role: "STAFF",
      isActive: true,
    },
    {
      id: "user-customer",
      name: "Sofia Patel",
      email: "sofia.customer@aafiyaglam.com",
      role: "CUSTOMER",
      isActive: true,
    },
  ];

  return {
    products,
    sales: [],
    restockAlerts,
    users,
    fcmTokens: [],
  };
}

function loadDb() {
  if (!fs.existsSync(DB_PATH)) {
    const initial = createInitialData();
    saveDb(initial);
    return initial;
  }
  return JSON.parse(fs.readFileSync(DB_PATH, "utf8"));
}

function saveDb(db) {
  const tmpPath = `${DB_PATH}.tmp`;
  fs.writeFileSync(tmpPath, JSON.stringify(db, null, 2), "utf8");
  fs.renameSync(tmpPath, DB_PATH);
}

module.exports = { loadDb, saveDb };
