package com.example.luxeglow.domain.usecase

import com.example.luxeglow.domain.model.AppResult
import com.example.luxeglow.domain.model.PaymentMethod
import com.example.luxeglow.domain.model.Sale
import com.example.luxeglow.domain.model.SaleItem
import com.example.luxeglow.domain.model.User
import com.example.luxeglow.domain.repository.ProductRepository
import com.example.luxeglow.domain.repository.RestockAlertRepository
import com.example.luxeglow.domain.repository.SaleRepository
import javax.inject.Inject

/**
 * Orchestrates a cosmetic sale or customer checkout:
 * 1. Validates actor permissions and non-empty cart
 * 2. Verifies sufficient inventory for every line item
 * 3. Records the sale
 * 4. Decrements inventory and triggers restock alert evaluation
 */
class RecordSaleUseCase @Inject constructor(
    private val productRepository: ProductRepository,
    private val saleRepository: SaleRepository,
    private val restockAlertRepository: RestockAlertRepository
) {
    suspend operator fun invoke(
        actor: User,
        items: List<SaleItem>,
        paymentMethod: PaymentMethod
    ): AppResult<Sale> {
        if (!actor.role.canRecordSale && !actor.role.canShop) {
            return AppResult.Error("Your role (${actor.role.displayName}) cannot complete purchases.")
        }
        if (items.isEmpty()) {
            return AppResult.Error("Cart cannot be empty.")
        }

        // Validate every item has valid quantity and sufficient stock before mutating anything
        for (item in items) {
            if (item.quantity <= 0) {
                return AppResult.Error("Quantity for ${item.productName} must be positive.")
            }
            val product = productRepository.getProductById(item.productId)
                ?: return AppResult.Error("Product '${item.productName}' no longer exists.")
            if (product.stockQuantity < item.quantity) {
                return AppResult.Error(
                    "Insufficient stock for ${product.name}: requested ${item.quantity}, available ${product.stockQuantity}."
                )
            }
        }

        val saleResult = saleRepository.recordSale(
            items = items,
            paymentMethod = paymentMethod,
            actorId = actor.id,
            actorName = actor.name
        )

        if (saleResult is AppResult.Success) {
            for (item in items) {
                val adjusted = productRepository.adjustStock(item.productId, -item.quantity)
                if (adjusted is AppResult.Success) {
                    restockAlertRepository.evaluateAndSyncAlert(adjusted.data)
                }
            }
        }

        return saleResult
    }
}
