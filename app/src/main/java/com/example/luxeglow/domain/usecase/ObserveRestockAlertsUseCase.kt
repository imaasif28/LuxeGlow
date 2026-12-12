package com.example.luxeglow.domain.usecase

import com.example.luxeglow.domain.model.AlertSeverity
import com.example.luxeglow.domain.model.RestockAlert
import com.example.luxeglow.domain.repository.RestockAlertRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ObserveRestockAlertsUseCase @Inject constructor(
    private val restockAlertRepository: RestockAlertRepository
) {
    operator fun invoke(): Flow<List<RestockAlert>> =
        restockAlertRepository.observeAlerts().map { alerts ->
            alerts.sortedWith(
                compareBy<RestockAlert> { it.isAcknowledged }
                    .thenBy { if (it.severity == AlertSeverity.CRITICAL) 0 else 1 }
                    .thenByDescending { it.createdAtMillis }
            )
        }
}
