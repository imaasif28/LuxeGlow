package com.example.luxeglow.presentation.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.luxeglow.domain.model.AppResult
import com.example.luxeglow.domain.model.CosmeticCategory
import com.example.luxeglow.domain.model.CosmeticProduct
import com.example.luxeglow.domain.model.PaymentMethod
import com.example.luxeglow.domain.model.Sale
import com.example.luxeglow.domain.model.SaleItem
import com.example.luxeglow.domain.repository.AuthRepository
import com.example.luxeglow.domain.repository.ProductRepository
import com.example.luxeglow.domain.repository.SaleRepository
import com.example.luxeglow.domain.usecase.RecordSaleUseCase
import com.example.luxeglow.presentation.util.formatInr
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CatalogUiState(
    val products: List<CosmeticProduct> = emptyList(),
    val recentSales: List<Sale> = emptyList(),
    val selectedCategory: CosmeticCategory? = null,
    val searchQuery: String = "",
    val cart: Map<String, Int> = emptyMap(),
    val selectedPaymentMethod: PaymentMethod = PaymentMethod.CARD,
    val message: String? = null,
    val isError: Boolean = false
) {
    val cartItemCount: Int get() = cart.values.sum()
    val cartTotal: Double
        get() = cart.entries.sumOf { (id, qty) ->
            val price = products.find { it.id == id }?.price ?: 0.0
            price * qty
        }
}

@HiltViewModel
class CatalogViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val saleRepository: SaleRepository,
    private val authRepository: AuthRepository,
    private val recordSaleUseCase: RecordSaleUseCase
) : ViewModel() {

    private val filterState = MutableStateFlow(Pair<CosmeticCategory?, String>(null, ""))
    private val cartState = MutableStateFlow<Map<String, Int>>(emptyMap())
    private val paymentState = MutableStateFlow(PaymentMethod.CARD)
    private val feedbackState = MutableStateFlow<Pair<String?, Boolean>>(null to false)

    val uiState: StateFlow<CatalogUiState> = combine(
        productRepository.observeProducts(),
        saleRepository.observeSales(),
        filterState,
        cartState,
        combine(paymentState, feedbackState) { pay, feedback -> pay to feedback }
    ) { products, sales, filter, cart, payFeedback ->
        val (category, query) = filter
        val filteredProducts = products.filter { p ->
            (category == null || p.category == category) &&
                (query.isBlank() ||
                    p.name.contains(query, ignoreCase = true) ||
                    p.brand.contains(query, ignoreCase = true) ||
                    p.shadeOrVariant.contains(query, ignoreCase = true))
        }
        CatalogUiState(
            products = filteredProducts,
            recentSales = sales.take(10),
            selectedCategory = category,
            searchQuery = query,
            cart = cart,
            selectedPaymentMethod = payFeedback.first,
            message = payFeedback.second.first,
            isError = payFeedback.second.second
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CatalogUiState())

    fun selectCategory(category: CosmeticCategory?) {
        filterState.update { it.copy(first = category) }
    }

    fun onSearchChange(query: String) {
        filterState.update { it.copy(second = query) }
    }

    fun addToCart(product: CosmeticProduct) {
        cartState.update { current ->
            val existing = current[product.id] ?: 0
            if (existing >= product.stockQuantity) {
                feedbackState.value = "Only ${product.stockQuantity} in stock for ${product.name}" to true
                current
            } else {
                feedbackState.value = null to false
                current + (product.id to existing + 1)
            }
        }
    }

    fun decrementFromCart(productId: String) {
        cartState.update { current ->
            val qty = current[productId] ?: 0
            if (qty <= 1) current - productId else current + (productId to qty - 1)
        }
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        paymentState.value = method
    }

    fun clearFeedback() {
        feedbackState.value = null to false
    }

    fun checkout() {
        viewModelScope.launch {
            val actor = authRepository.observeCurrentUser().first() ?: return@launch
            val allProducts = productRepository.observeProducts().first()
            val items = cartState.value.mapNotNull { (productId, qty) ->
                allProducts.find { it.id == productId }?.let { p ->
                    SaleItem(
                        productId = p.id,
                        productName = "${p.name} (${p.shadeOrVariant})",
                        unitPrice = p.price,
                        quantity = qty
                    )
                }
            }
            when (val result = recordSaleUseCase(actor, items, paymentState.value)) {
                is AppResult.Success -> {
                    cartState.value = emptyMap()
                    feedbackState.value =
                        "Sale #${result.data.id.takeLast(4)} completed (${formatInr(result.data.totalAmount)})" to false
                }
                is AppResult.Error -> {
                    feedbackState.value = result.message to true
                }
            }
        }
    }
}
