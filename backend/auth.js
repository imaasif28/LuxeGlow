/**
 * Authenticates incoming requests via:
 * 1. `Authorization: Bearer <Firebase ID Token>` (production: verify with firebase-admin)
 * 2. `X-Demo-User-Id: <userId>` (local development / curl testing)
 */
function authenticateRequest(req, db) {
  const demoUserId = req.headers["x-demo-user-id"];
  if (demoUserId) {
    const user = db.users.find((u) => u.id === demoUserId && u.isActive);
    if (!user) return { error: "Unknown or inactive demo user", status: 401 };
    return { user };
  }

  const authHeader = req.headers["authorization"] || "";
  if (authHeader.startsWith("Bearer ")) {
    const token = authHeader.slice(7).trim();
    if (!token) return { error: "Empty Bearer token", status: 401 };
    // In production, replace with: const decoded = await admin.auth().verifyIdToken(token);
    // Here we decode JWT payload if well-formed, or look up matching user id/email.
    try {
      const parts = token.split(".");
      if (parts.length === 3) {
        const payload = JSON.parse(Buffer.from(parts[1], "base64url").toString("utf8"));
        const user = db.users.find(
          (u) => (u.id === payload.user_id || u.email === payload.email) && u.isActive
        );
        if (user) return { user };
      }
    } catch (_) {
      // Fall through to unauthorized
    }
    return { error: "Invalid Firebase ID token", status: 401 };
  }

  return { error: "Missing Authorization Bearer token or X-Demo-User-Id", status: 401 };
}

function requireRole(user, allowedRoles) {
  if (!allowedRoles.includes(user.role)) {
    return {
      error: `Forbidden: role ${user.role} cannot perform this action`,
      status: 403,
    };
  }
  return null;
}

module.exports = { authenticateRequest, requireRole };
