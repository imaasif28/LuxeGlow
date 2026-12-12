package com.example.luxeglow.data.repository

import com.example.luxeglow.data.local.dao.RestockAlertDao
import com.example.luxeglow.data.local.entity.RestockAlertEntity
import com.example.luxeglow.data.mapper.toDomain
import com.example.luxeglow.data.notification.RestockNotificationHelper
import com.example.luxeglow.domain.model.AlertSeverity
import com.example.luxeglow.domain.model.AppResult
import com.example.luxeglow.domain.model.CosmeticProduct
import com.example.luxeglow.domain.model.RestockAlert
import com.example.luxeglow.domain.repository.RestockAlertRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RestockAlertRepositoryImpl @Inject constructor(
    private val restockAlertDao: RestockAlertDao,
    private val notificationHelper: RestockNotificationHelper
) : RestockAlertRepository {

    override fun observeAlerts(): Flow<List<RestockAlert>> =
        restockAlertDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeUnacknowledgedCount(): Flow<Int> =
        restockAlertDao.observeUnacknowledgedCount()

    override suspend fun evaluateAndSyncAlert(product: CosmeticProduct) {
        if (product.isLowStock) {
            val existing = restockAlertDao.getByProductId(product.id)
            val severity = if (product.isOutOfStock) AlertSeverity.CRITICAL else AlertSeverity.LOW
            val isNewOrEscalated = existing == null ||
                (existing.severity != severity.name && severity == AlertSeverity.CRITICAL)

            val alert = RestockAlertEntity(
                id = existing?.id ?: "alert-${product.id}",
                productId = product.id,
                productName = product.name,
                brand = product.brand,
                currentStock = product.stockQuantity,
                threshold = product.lowStockThreshold,
                severity = severity.name,
                isAcknowledged = if (isNewOrEscalated) false else (existing?.isAcknowledged ?: false),
                createdAtMillis = existing?.createdAtMillis ?: System.currentTimeMillis()
            )
            restockAlertDao.upsert(alert)

            if (isNewOrEscalated) {
                notificationHelper.showRestockNotification(
                    productId = product.id,
                    productName = product.name,
                    currentStock = product.stockQuantity,
                    threshold = product.lowStockThreshold
                )
            }
        } else {
            restockAlertDao.deleteByProductId(product.id)
        }
    }

    override suspend fun acknowledgeAlert(alertId: String): AppResult<Unit> = runCatching {
        restockAlertDao.acknowledge(alertId)
    }.fold(
        onSuccess = { AppResult.Success(Unit) },
        onFailure = { AppResult.Error(it.message ?: "Failed to acknowledge alert", it) }
    )
}
