package com.example.luxeglow.domain.usecase

import com.example.luxeglow.domain.model.AppResult
import com.example.luxeglow.domain.model.CosmeticProduct
import com.example.luxeglow.domain.model.User
import com.example.luxeglow.domain.repository.ProductRepository
import com.example.luxeglow.domain.repository.RestockAlertRepository
import javax.inject.Inject

/**
 * Adjusts stock for a cosmetic SKU (restock or manual correction) and updates restock alerts.
 */
class AdjustStockUseCase @Inject constructor(
    private val productRepository: ProductRepository,
    private val restockAlertRepository: RestockAlertRepository
) {
    suspend operator fun invoke(
        actor: User,
        productId: String,
        delta: Int
    ): AppResult<CosmeticProduct> {
        if (!actor.role.canManageInventory) {
            return AppResult.Error("Only Admin/Manager can adjust inventory.")
        }
        val current = productRepository.getProductById(productId)
            ?: return AppResult.Error("Product not found.")
        if (current.stockQuantity + delta < 0) {
            return AppResult.Error("Stock cannot become negative (current: ${current.stockQuantity}).")
        }

        val result = productRepository.adjustStock(productId, delta)
        if (result is AppResult.Success) {
            restockAlertRepository.evaluateAndSyncAlert(result.data)
        }
        return result
    }
}
