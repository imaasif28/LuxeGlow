package com.example.luxeglow.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.luxeglow.data.notification.RestockNotificationHelper
import com.example.luxeglow.domain.repository.ProductRepository
import com.example.luxeglow.domain.repository.RestockAlertRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

/**
 * Periodic background worker that checks inventory thresholds and posts local
 * restock notifications even if the app is backgrounded.
 */
@HiltWorker
class RestockCheckWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val productRepository: ProductRepository,
    private val restockAlertRepository: RestockAlertRepository,
    private val notificationHelper: RestockNotificationHelper
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val lowStock = productRepository.observeLowStockProducts().first()
        lowStock.forEach { product ->
            restockAlertRepository.evaluateAndSyncAlert(product)
            notificationHelper.showRestockNotification(
                productId = product.id,
                productName = product.name,
                currentStock = product.stockQuantity,
                threshold = product.lowStockThreshold
            )
        }
        return Result.success()
    }
}
