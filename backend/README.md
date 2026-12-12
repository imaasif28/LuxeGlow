# Aafiya Glam Studio — REST API Backend

Zero-dependency Node.js REST API matching `LuxeGlowApiService.kt` in the Android app.

## Run Locally
```bash
cd backend
node server.js
```
Server listens on `http://localhost:8080/v1` (which the Android Emulator reaches at `http://10.0.2.2:8080/v1/`).

## Endpoints
- `GET /v1/health`
- `GET /v1/products?category=&search=&lowStockOnly=true`
- `PUT /v1/products/:id` *(Admin)*
- `PATCH /v1/products/:id/stock` *(Admin)*
- `GET /v1/sales` *(Admin/Staff)*
- `POST /v1/sales` *(Atomic stock check, decrement, and restock alert trigger)*
- `GET /v1/alerts/restock` *(Admin/Staff)*
- `POST /v1/alerts/restock/:id/acknowledge` *(Admin/Staff)*
- `GET /v1/users` *(Admin)*
- `PATCH /v1/users/:id/role` *(Admin)*
- `POST /v1/notifications/fcm-token` *(Register Android FCM token)*
