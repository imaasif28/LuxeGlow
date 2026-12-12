package com.example.luxeglow.domain.model

enum class AlertSeverity {
    LOW,
    CRITICAL
}

data class RestockAlert(
    val id: String,
    val productId: String,
    val productName: String,
    val brand: String,
    val currentStock: Int,
    val threshold: Int,
    val severity: AlertSeverity,
    val isAcknowledged: Boolean,
    val createdAtMillis: Long
)
