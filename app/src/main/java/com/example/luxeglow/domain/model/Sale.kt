package com.example.luxeglow.domain.model

enum class PaymentMethod(val displayName: String) {
    CARD("Card"),
    CASH("Cash"),
    MOBILE_PAY("Mobile Pay")
}

data class SaleItem(
    val productId: String,
    val productName: String,
    val unitPrice: Double,
    val quantity: Int
) {
    val lineTotal: Double get() = unitPrice * quantity
}

data class Sale(
    val id: String,
    val items: List<SaleItem>,
    val totalAmount: Double,
    val paymentMethod: PaymentMethod,
    val cashierOrBuyerId: String,
    val cashierOrBuyerName: String,
    val createdAtMillis: Long
)
