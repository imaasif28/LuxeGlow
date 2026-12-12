package com.example.luxeglow.presentation.alerts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.luxeglow.domain.model.RestockAlert
import com.example.luxeglow.domain.repository.AuthRepository
import com.example.luxeglow.domain.repository.RestockAlertRepository
import com.example.luxeglow.domain.usecase.AdjustStockUseCase
import com.example.luxeglow.domain.usecase.ObserveRestockAlertsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RestockAlertsUiState(
    val alerts: List<RestockAlert> = emptyList(),
    val canRestockDirectly: Boolean = false
)

@HiltViewModel
class RestockAlertsViewModel @Inject constructor(
    observeRestockAlertsUseCase: ObserveRestockAlertsUseCase,
    private val restockAlertRepository: RestockAlertRepository,
    private val authRepository: AuthRepository,
    private val adjustStockUseCase: AdjustStockUseCase
) : ViewModel() {

    val uiState: StateFlow<RestockAlertsUiState> = combine(
        observeRestockAlertsUseCase(),
        authRepository.observeCurrentUser()
    ) { alerts, user ->
        RestockAlertsUiState(
            alerts = alerts,
            canRestockDirectly = user?.role?.canManageInventory == true
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RestockAlertsUiState())

    fun acknowledge(alertId: String) {
        viewModelScope.launch {
            restockAlertRepository.acknowledgeAlert(alertId)
        }
    }

    fun quickRestock(productId: String, amount: Int = 10) {
        viewModelScope.launch {
            val actor = authRepository.observeCurrentUser().first() ?: return@launch
            adjustStockUseCase(actor, productId, amount)
        }
    }
}
