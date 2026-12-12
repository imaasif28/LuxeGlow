package com.example.luxeglow.domain.repository

import com.example.luxeglow.domain.model.AppResult
import com.example.luxeglow.domain.model.CosmeticProduct
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    fun observeProducts(): Flow<List<CosmeticProduct>>
    fun observeLowStockProducts(): Flow<List<CosmeticProduct>>
    suspend fun getProductById(productId: String): CosmeticProduct?
    suspend fun upsertProduct(product: CosmeticProduct): AppResult<Unit>
    suspend fun adjustStock(productId: String, delta: Int): AppResult<CosmeticProduct>
    suspend fun syncWithRemote(): AppResult<Unit>
}
