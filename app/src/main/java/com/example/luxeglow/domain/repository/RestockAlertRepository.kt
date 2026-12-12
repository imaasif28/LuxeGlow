package com.example.luxeglow.domain.repository

import com.example.luxeglow.domain.model.AppResult
import com.example.luxeglow.domain.model.CosmeticProduct
import com.example.luxeglow.domain.model.RestockAlert
import kotlinx.coroutines.flow.Flow

interface RestockAlertRepository {
    fun observeAlerts(): Flow<List<RestockAlert>>
    fun observeUnacknowledgedCount(): Flow<Int>
    suspend fun evaluateAndSyncAlert(product: CosmeticProduct)
    suspend fun acknowledgeAlert(alertId: String): AppResult<Unit>
}
