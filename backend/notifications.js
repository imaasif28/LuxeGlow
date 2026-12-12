/**
 * Evaluates product stock against its lowStockThreshold, updates db.restockAlerts,
 * and dispatches FCM push notifications to registered Admin/Staff devices.
 */
function evaluateRestockAlert(db, product) {
  const existingIdx = db.restockAlerts.findIndex((a) => a.productId === product.id);

  if (product.stockQuantity <= product.lowStockThreshold) {
    const severity = product.stockQuantity <= 0 ? "CRITICAL" : "LOW";
    const existing = existingIdx >= 0 ? db.restockAlerts[existingIdx] : null;
    const isNewOrEscalated =
      !existing || (existing.severity !== severity && severity === "CRITICAL");

    const alert = {
      id: existing ? existing.id : `alert-${product.id}`,
      productId: product.id,
      productName: product.name,
      brand: product.brand,
      currentStock: product.stockQuantity,
      threshold: product.lowStockThreshold,
      severity,
      isAcknowledged: isNewOrEscalated ? false : existing.isAcknowledged,
      createdAtMillis: existing ? existing.createdAtMillis : Date.now(),
    };

    if (existingIdx >= 0) {
      db.restockAlerts[existingIdx] = alert;
    } else {
      db.restockAlerts.push(alert);
    }

    if (isNewOrEscalated) {
      dispatchFcmRestockPush(db, alert);
    }
    return alert;
  }

  if (existingIdx >= 0) {
    db.restockAlerts.splice(existingIdx, 1);
  }
  return null;
}

function dispatchFcmRestockPush(db, alert) {
  const staffTokens = db.fcmTokens.filter((t) => t.role === "ADMIN" || t.role === "STAFF");
  console.log(
    `[FCM Restock Push] ${alert.severity} - ${alert.productName} (stock=${alert.currentStock}/${alert.threshold}) -> ${staffTokens.length} device(s)`
  );
  // In production with firebase-admin:
  // admin.messaging().sendEachForMulticast({ tokens: staffTokens.map(t => t.token), data: { ... } })
}

module.exports = { evaluateRestockAlert };
