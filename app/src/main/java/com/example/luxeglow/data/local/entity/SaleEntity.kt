package com.example.luxeglow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sales")
data class SaleEntity(
    @PrimaryKey val id: String,
    val itemsJson: String,
    val totalAmount: Double,
    val paymentMethod: String,
    val cashierOrBuyerId: String,
    val cashierOrBuyerName: String,
    val createdAtMillis: Long
)
