package com.example.luxeglow.domain.usecase

import com.example.luxeglow.domain.model.AppResult
import com.example.luxeglow.domain.model.CosmeticProduct
import com.example.luxeglow.domain.model.User
import com.example.luxeglow.domain.repository.ProductRepository
import com.example.luxeglow.domain.repository.RestockAlertRepository
import javax.inject.Inject

class UpsertProductUseCase @Inject constructor(
    private val productRepository: ProductRepository,
    private val restockAlertRepository: RestockAlertRepository
) {
    suspend operator fun invoke(actor: User, product: CosmeticProduct): AppResult<Unit> {
        if (!actor.role.canManageInventory) {
            return AppResult.Error("Only Admin/Manager can create or edit products.")
        }
        if (product.name.isBlank() || product.brand.isBlank() || product.sku.isBlank()) {
            return AppResult.Error("Name, brand, and SKU are required.")
        }
        if (product.price <= 0.0) {
            return AppResult.Error("Price must be greater than zero.")
        }
        if (product.stockQuantity < 0 || product.lowStockThreshold < 0) {
            return AppResult.Error("Stock and threshold cannot be negative.")
        }

        val result = productRepository.upsertProduct(product)
        if (result is AppResult.Success) {
            restockAlertRepository.evaluateAndSyncAlert(product)
        }
        return result
    }
}
