package com.example.luxeglow.presentation.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.luxeglow.domain.model.SalesSummaryReport
import com.example.luxeglow.domain.usecase.GetSalesSummaryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class ReportsViewModel @Inject constructor(
    getSalesSummaryUseCase: GetSalesSummaryUseCase
) : ViewModel() {

    val report: StateFlow<SalesSummaryReport?> = getSalesSummaryUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
