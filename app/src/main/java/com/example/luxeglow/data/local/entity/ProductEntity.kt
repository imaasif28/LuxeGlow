package com.example.luxeglow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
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
