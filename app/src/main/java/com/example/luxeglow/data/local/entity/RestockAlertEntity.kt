package com.example.luxeglow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "restock_alerts")
data class RestockAlertEntity(
    @PrimaryKey val id: String,
    val productId: String,
    val productName: String,
    val brand: String,
    val currentStock: Int,
    val threshold: Int,
    val severity: String,
    val isAcknowledged: Boolean,
    val createdAtMillis: Long
)
