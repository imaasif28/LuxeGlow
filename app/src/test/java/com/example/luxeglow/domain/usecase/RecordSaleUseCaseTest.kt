package com.example.luxeglow.domain.usecase

import com.example.luxeglow.domain.model.AppResult
import com.example.luxeglow.domain.model.CosmeticCategory
import com.example.luxeglow.domain.model.CosmeticProduct
import com.example.luxeglow.domain.model.PaymentMethod
import com.example.luxeglow.domain.model.RestockAlert
import com.example.luxeglow.domain.model.Sale
import com.example.luxeglow.domain.model.SaleItem
import com.example.luxeglow.domain.model.User
import com.example.luxeglow.domain.model.UserRole
import com.example.luxeglow.domain.repository.ProductRepository
import com.example.luxeglow.domain.repository.RestockAlertRepository
import com.example.luxeglow.domain.repository.SaleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecordSaleUseCaseTest {

    private class FakeProductRepository(initial: List<CosmeticProduct>) : ProductRepository {
        private val products = MutableStateFlow(initial)
        override fun observeProducts(): Flow<List<CosmeticProduct>> = products
        override fun observeLowStockProducts(): Flow<List<CosmeticProduct>> =
            products.map { list -> list.filter { it.isLowStock } }

        override suspend fun getProductById(productId: String): CosmeticProduct? =
            products.value.find { it.id == productId }

        override suspend fun upsertProduct(product: CosmeticProduct): AppResult<Unit> {
            products.value = products.value.filterNot { it.id == product.id } + product
            return AppResult.Success(Unit)
        }

        override suspend fun adjustStock(productId: String, delta: Int): AppResult<CosmeticProduct> {
            val current = getProductById(productId) ?: return AppResult.Error("Missing")
            val updated = current.copy(stockQuantity = current.stockQuantity + delta)
            upsertProduct(updated)
            return AppResult.Success(updated)
        }

        override suspend fun syncWithRemote(): AppResult<Unit> = AppResult.Success(Unit)
    }

    private class FakeSaleRepository : SaleRepository {
        val recordedSales = mutableListOf<Sale>()
        override fun observeSales(): Flow<List<Sale>> = MutableStateFlow(recordedSales)
        override suspend fun recordSale(
            items: List<SaleItem>,
            paymentMethod: PaymentMethod,
            actorId: String,
            actorName: String
        ): AppResult<Sale> {
            val sale = Sale(
                id = "sale-1",
                items = items,
                totalAmount = items.sumOf { it.lineTotal },
                paymentMethod = paymentMethod,
                cashierOrBuyerId = actorId,
                cashierOrBuyerName = actorName,
                createdAtMillis = 1000L
            )
            recordedSales.add(sale)
            return AppResult.Success(sale)
        }
    }

    private class FakeRestockAlertRepository : RestockAlertRepository {
        val evaluatedProducts = mutableListOf<CosmeticProduct>()
        override fun observeAlerts(): Flow<List<RestockAlert>> = MutableStateFlow(emptyList())
        override fun observeUnacknowledgedCount(): Flow<Int> = MutableStateFlow(0)
        override suspend fun evaluateAndSyncAlert(product: CosmeticProduct) {
            evaluatedProducts.add(product)
        }
        override suspend fun acknowledgeAlert(alertId: String): AppResult<Unit> = AppResult.Success(Unit)
    }

    private val staffUser = User("u1", "Zoe", "zoe@luxeglow.com", UserRole.STAFF)

    @Test
    fun `successful sale decrements stock and evaluates restock alert`() = runTest {
        val serum = CosmeticProduct(
            id = "p1",
            sku = "SKU-1",
            name = "Dew Serum",
            brand = "LuxeGlow",
            category = CosmeticCategory.SERUM,
            shadeOrVariant = "30ml",
            price = 30.0,
            stockQuantity = 7,
            lowStockThreshold = 5
        )
        val productRepo = FakeProductRepository(listOf(serum))
        val saleRepo = FakeSaleRepository()
        val alertRepo = FakeRestockAlertRepository()
        val useCase = RecordSaleUseCase(productRepo, saleRepo, alertRepo)

        val result = useCase(
            actor = staffUser,
            items = listOf(SaleItem("p1", "Dew Serum", 30.0, 3)),
            paymentMethod = PaymentMethod.CARD
        )

        assertTrue(result is AppResult.Success)
        assertEquals(4, productRepo.getProductById("p1")?.stockQuantity)
        assertEquals(1, alertRepo.evaluatedProducts.size)
        assertTrue(alertRepo.evaluatedProducts.first().isLowStock)
    }

    @Test
    fun `sale fails when requested quantity exceeds stock`() = runTest {
        val lipstick = CosmeticProduct(
            id = "p2",
            sku = "SKU-2",
            name = "Matte Lip",
            brand = "Veloura",
            category = CosmeticCategory.LIPSTICK,
            shadeOrVariant = "Ruby",
            price = 25.0,
            stockQuantity = 2,
            lowStockThreshold = 5
        )
        val useCase = RecordSaleUseCase(
            FakeProductRepository(listOf(lipstick)),
            FakeSaleRepository(),
            FakeRestockAlertRepository()
        )

        val result = useCase(
            actor = staffUser,
            items = listOf(SaleItem("p2", "Matte Lip", 25.0, 5)),
            paymentMethod = PaymentMethod.CASH
        )

        assertTrue(result is AppResult.Error)
    }
}
