# LuxeGlow — Beauty & Cosmetics Store, Inventory, POS & Restock Alerts

A **Clean Architecture + Jetpack Compose** Android application built with **MVVM + Unidirectional Data Flow (UDF)**, **Hilt**, **Room**, **DataStore**, **Retrofit**, **WorkManager**, and **Firebase (Auth + Cloud Messaging)**.

## Architecture Overview

```
Presentation (Compose + ViewModels + StateFlow)
        │
        ▼
Domain (Pure Kotlin Models, Repository Interfaces, UseCases)
        ▲
        │  (Dependency Inversion)
Data (Room DB, Retrofit API, Firebase Auth/FCM, DataStore, WorkManager)
```

### Key Layers
- **`domain/`**: Pure Kotlin business rules (`CosmeticProduct`, `Sale`, `User`, `UserRole`, `RestockAlert`) and UseCases (`RecordSaleUseCase`, `AdjustStockUseCase`, `UpsertProductUseCase`, `UpdateUserRoleUseCase`, `ObserveRestockAlertsUseCase`).
- **`data/`**:
  - **Room (`LuxeGlowDatabase`)**: Offline-first Single Source of Truth with pre-seeded cosmetic SKUs and demo roles.
  - **Retrofit (`LuxeGlowApiService`)**: REST API contract ready for your deployed backend (`BuildConfig.API_BASE_URL`).
  - **Firebase (`AuthRepositoryImpl`, `RestockMessagingService`)**: Automatically activates when `app/google-services.json` is added; falls back to Room-backed Demo Mode when offline.
  - **WorkManager (`RestockCheckWorker`) + `RestockNotificationHelper`**: Periodic & immediate low-stock notifications.
- **`presentation/`**: Role-based Material 3 UI (`Shop / POS`, `Inventory`, `Alerts`, `Users & Settings`).

## Setup When Ready for Production
1. Drop your Firebase `google-services.json` into `app/`. (`app/build.gradle.kts` automatically applies `com.google.gms.google-services` when present.)
2. Set `API_BASE_URL` in `app/build.gradle.kts` to your deployed backend URL.
3. In the app (logged in as Admin), open **Users** and toggle **Live REST API Mode** on.
