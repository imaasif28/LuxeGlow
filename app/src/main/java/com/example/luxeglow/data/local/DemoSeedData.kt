package com.example.luxeglow.data.local

import com.example.luxeglow.data.local.entity.ProductEntity
import com.example.luxeglow.data.local.entity.RestockAlertEntity
import com.example.luxeglow.data.local.entity.UserEntity
import com.example.luxeglow.domain.model.AlertSeverity
import com.example.luxeglow.domain.model.CosmeticCategory
import com.example.luxeglow.domain.model.UserRole

object DemoSeedData {
    val products: List<ProductEntity>
        get() {
            val now = System.currentTimeMillis()
            return listOf(
                ProductEntity(
                    id = "prod-1",
                    sku = "LG-SER-001",
                    name = "Hyaluronic Dew Serum",
                    brand = "Aafiya Glam Studio",
                    category = CosmeticCategory.SERUM.name,
                    shadeOrVariant = "30ml Clear",
                    price = 1299.00,
                    stockQuantity = 18,
                    lowStockThreshold = 6,
                    updatedAtMillis = now
                ),
                ProductEntity(
                    id = "prod-2",
                    sku = "LG-LIP-004",
                    name = "Velvet Matte Lipstick",
                    brand = "Veloura",
                    category = CosmeticCategory.LIPSTICK.name,
                    shadeOrVariant = "Ruby Rose 04",
                    price = 799.00,
                    stockQuantity = 4,
                    lowStockThreshold = 5,
                    updatedAtMillis = now
                ),
                ProductEntity(
                    id = "prod-3",
                    sku = "LG-FND-012",
                    name = "Luminous Silk Foundation",
                    brand = "Aurelia",
                    category = CosmeticCategory.FOUNDATION.name,
                    shadeOrVariant = "Warm Ivory 2N",
                    price = 1899.00,
                    stockQuantity = 12,
                    lowStockThreshold = 5,
                    updatedAtMillis = now
                ),
                ProductEntity(
                    id = "prod-4",
                    sku = "LG-SKN-007",
                    name = "Rosewater Barrier Mist",
                    brand = "Botanica",
                    category = CosmeticCategory.SKINCARE.name,
                    shadeOrVariant = "100ml",
                    price = 649.00,
                    stockQuantity = 0,
                    lowStockThreshold = 5,
                    updatedAtMillis = now
                ),
                ProductEntity(
                    id = "prod-5",
                    sku = "LG-EYE-009",
                    name = "Tubing Lash Mascara",
                    brand = "Aafiya Glam Studio",
                    category = CosmeticCategory.EYE_MAKEUP.name,
                    shadeOrVariant = "Obsidian Black",
                    price = 899.00,
                    stockQuantity = 15,
                    lowStockThreshold = 4,
                    updatedAtMillis = now
                ),
                ProductEntity(
                    id = "prod-6",
                    sku = "LG-FRG-002",
                    name = "White Tea & Peony EDP",
                    brand = "Maison Fleur",
                    category = CosmeticCategory.FRAGRANCE.name,
                    shadeOrVariant = "50ml",
                    price = 2999.00,
                    stockQuantity = 3,
                    lowStockThreshold = 3,
                    updatedAtMillis = now
                )
            )
        }

    val initialAlerts: List<RestockAlertEntity>
        get() {
            val now = System.currentTimeMillis()
            return products.filter { it.stockQuantity <= it.lowStockThreshold }.map { p ->
                RestockAlertEntity(
                    id = "alert-${p.id}",
                    productId = p.id,
                    productName = p.name,
                    brand = p.brand,
                    currentStock = p.stockQuantity,
                    threshold = p.lowStockThreshold,
                    severity = if (p.stockQuantity <= 0) AlertSeverity.CRITICAL.name else AlertSeverity.LOW.name,
                    isAcknowledged = false,
                    createdAtMillis = now
                )
            }
        }

    val users: List<UserEntity> = listOf(
        UserEntity(
            id = "user-admin",
            name = "Maya Lin",
            email = "maya.admin@aafiyaglam.com",
            role = UserRole.ADMIN.name,
            isActive = true
        ),
        UserEntity(
            id = "user-staff",
            name = "Zoe Alvarez",
            email = "zoe.staff@aafiyaglam.com",
            role = UserRole.STAFF.name,
            isActive = true
        ),
        UserEntity(
            id = "user-customer",
            name = "Sofia Patel",
            email = "sofia.customer@aafiyaglam.com",
            role = UserRole.CUSTOMER.name,
            isActive = true
        )
    )
}
