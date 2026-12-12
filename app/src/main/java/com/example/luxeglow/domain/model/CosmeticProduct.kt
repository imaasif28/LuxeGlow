package com.example.luxeglow.domain.model

enum class CosmeticCategory(val displayName: String) {
    SKINCARE("Skincare"),
    LIPSTICK("Lipstick & Gloss"),
    FOUNDATION("Foundation & Base"),
    SERUM("Serums & Oils"),
    FRAGRANCE("Fragrance"),
    EYE_MAKEUP("Eye Makeup")
}

data class CosmeticProduct(
    val id: String,
    val sku: String,
    val name: String,
    val brand: String,
    val category: CosmeticCategory,
    val shadeOrVariant: String,
    val price: Double,
    val stockQuantity: Int,
    val lowStockThreshold: Int,
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    val isOutOfStock: Boolean get() = stockQuantity <= 0
    val isLowStock: Boolean get() = stockQuantity <= lowStockThreshold
}
