package com.example.luxeglow.data.remote.dto

data class ProductDto(
    val id: String,
    val sku: String,
    val name: String,
    val brand: String,
    val category: String,
    val shadeOrVariant: String,
    val price: Double,
    val stockQuantity: Int,
    val lowStockThreshold: Int,
    val updatedAtMillis: Long
)

data class StockAdjustmentRequest(
    val delta: Int,
    val reason: String = "MANUAL_ADJUSTMENT"
)

data class SaleItemDto(
    val productId: String,
    val productName: String,
    val unitPrice: Double,
    val quantity: Int
)

data class SaleDto(
    val id: String,
    val items: List<SaleItemDto>,
    val totalAmount: Double,
    val paymentMethod: String,
    val cashierOrBuyerId: String,
    val cashierOrBuyerName: String,
    val createdAtMillis: Long
)

data class RestockAlertDto(
    val id: String,
    val productId: String,
    val productName: String,
    val brand: String,
    val currentStock: Int,
    val threshold: Int,
    val severity: String,
    val isAcknowledged: Boolean,
    val createdAtMillis: Long
)

data class UserDto(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
    val isActive: Boolean
)

data class RoleUpdateRequest(
    val role: String
)

data class FcmTokenRequest(
    val token: String,
    val platform: String = "ANDROID"
)

data class ApiErrorResponse(
    val error: String,
    val code: String? = null
)
