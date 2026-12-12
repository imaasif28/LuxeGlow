package com.example.luxeglow.data.repository

import com.example.luxeglow.data.local.DemoSeedData
import com.example.luxeglow.data.local.dao.ProductDao
import com.example.luxeglow.data.local.dao.RestockAlertDao
import com.example.luxeglow.data.mapper.toDomain
import com.example.luxeglow.data.mapper.toDto
import com.example.luxeglow.data.mapper.toEntity
import com.example.luxeglow.data.remote.api.LuxeGlowApiService
import com.example.luxeglow.data.remote.dto.StockAdjustmentRequest
import com.example.luxeglow.domain.model.AppResult
import com.example.luxeglow.domain.model.CosmeticProduct
import com.example.luxeglow.domain.repository.ProductRepository
import com.example.luxeglow.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepositoryImpl @Inject constructor(
    private val productDao: ProductDao,
    private val restockAlertDao: RestockAlertDao,
    private val apiService: LuxeGlowApiService,
    private val settingsRepository: SettingsRepository
) : ProductRepository {

    private suspend fun ensureSeeded() {
        if (productDao.count() == 0) {
            productDao.upsertAll(DemoSeedData.products)
            DemoSeedData.initialAlerts.forEach { restockAlertDao.upsert(it) }
        }
    }

    override fun observeProducts(): Flow<List<CosmeticProduct>> =
        productDao.observeAll()
            .onStart { ensureSeeded() }
            .map { list -> list.map { it.toDomain() } }

    override fun observeLowStockProducts(): Flow<List<CosmeticProduct>> =
        productDao.observeLowStock()
            .onStart { ensureSeeded() }
            .map { list -> list.map { it.toDomain() } }

    override suspend fun getProductById(productId: String): CosmeticProduct? {
        ensureSeeded()
        return productDao.getById(productId)?.toDomain()
    }

    override suspend fun upsertProduct(product: CosmeticProduct): AppResult<Unit> = runCatching {
        ensureSeeded()
        if (settingsRepository.observeUseLiveApi().first()) {
            val remote = apiService.upsertProduct(product.id, product.toDto())
            productDao.upsert(remote.toEntity())
        } else {
            productDao.upsert(product.toEntity())
        }
    }.fold(
        onSuccess = { AppResult.Success(Unit) },
        onFailure = { AppResult.Error(it.message ?: "Failed to save product", it) }
    )

    override suspend fun adjustStock(productId: String, delta: Int): AppResult<CosmeticProduct> = runCatching {
        ensureSeeded()
        val current = productDao.getById(productId)
            ?: throw IllegalStateException("Product $productId not found")
        val updatedEntity = if (settingsRepository.observeUseLiveApi().first()) {
            apiService.adjustStock(productId, StockAdjustmentRequest(delta)).toEntity()
        } else {
            current.copy(
                stockQuantity = (current.stockQuantity + delta).coerceAtLeast(0),
                updatedAtMillis = System.currentTimeMillis()
            )
        }
        productDao.upsert(updatedEntity)
        updatedEntity.toDomain()
    }.fold(
        onSuccess = { AppResult.Success(it) },
        onFailure = { AppResult.Error(it.message ?: "Failed to adjust stock", it) }
    )

    override suspend fun syncWithRemote(): AppResult<Unit> = runCatching {
        if (!settingsRepository.observeUseLiveApi().first()) {
            ensureSeeded()
            return@runCatching
        }
        val remoteProducts = apiService.getProducts()
        productDao.upsertAll(remoteProducts.map { it.toEntity() })
    }.fold(
        onSuccess = { AppResult.Success(Unit) },
        onFailure = { AppResult.Error(it.message ?: "Sync failed (check API URL)", it) }
    )
}
