package com.example.luxeglow.presentation.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.luxeglow.domain.model.AppResult
import com.example.luxeglow.domain.model.CosmeticCategory
import com.example.luxeglow.domain.model.CosmeticProduct
import com.example.luxeglow.domain.repository.AuthRepository
import com.example.luxeglow.domain.repository.ProductRepository
import com.example.luxeglow.domain.usecase.AdjustStockUseCase
import com.example.luxeglow.domain.usecase.UpsertProductUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class InventoryUiState(
    val products: List<CosmeticProduct> = emptyList(),
    val statusMessage: String? = null,
    val isError: Boolean = false
)

@HiltViewModel
class InventoryViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val authRepository: AuthRepository,
    private val adjustStockUseCase: AdjustStockUseCase,
    private val upsertProductUseCase: UpsertProductUseCase
) : ViewModel() {

    private val feedbackFlow = MutableStateFlow<Pair<String?, Boolean>>(null to false)

    val uiState: StateFlow<InventoryUiState> = combine(
        productRepository.observeProducts(),
        feedbackFlow
    ) { products, feedback ->
        InventoryUiState(
            products = products,
            statusMessage = feedback.first,
            isError = feedback.second
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InventoryUiState())

    fun adjustStock(productId: String, delta: Int) {
        viewModelScope.launch {
            val actor = authRepository.observeCurrentUser().first() ?: return@launch
            when (val result = adjustStockUseCase(actor, productId, delta)) {
                is AppResult.Success -> {
                    feedbackFlow.value =
                        "Updated ${result.data.name} stock to ${result.data.stockQuantity}" to false
                }
                is AppResult.Error -> {
                    feedbackFlow.value = result.message to true
                }
            }
        }
    }

    fun addProduct(
        name: String,
        brand: String,
        sku: String,
        shade: String,
        category: CosmeticCategory,
        priceText: String,
        stockText: String,
        thresholdText: String
    ) {
        viewModelScope.launch {
            val actor = authRepository.observeCurrentUser().first() ?: return@launch
            val price = priceText.toDoubleOrNull() ?: 0.0
            val stock = stockText.toIntOrNull() ?: 0
            val threshold = thresholdText.toIntOrNull() ?: 5

            val product = CosmeticProduct(
                id = "prod-${UUID.randomUUID().toString().take(8)}",
                sku = sku.trim(),
                name = name.trim(),
                brand = brand.trim(),
                category = category,
                shadeOrVariant = shade.trim().ifBlank { "Standard" },
                price = price,
                stockQuantity = stock,
                lowStockThreshold = threshold
            )
            when (val result = upsertProductUseCase(actor, product)) {
                is AppResult.Success -> feedbackFlow.value = "Added ${product.name}" to false
                is AppResult.Error -> feedbackFlow.value = result.message to true
            }
        }
    }

    fun clearMessage() {
        feedbackFlow.value = null to false
    }
}
