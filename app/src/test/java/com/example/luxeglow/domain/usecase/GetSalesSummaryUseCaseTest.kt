package com.example.luxeglow.domain.usecase

import com.example.luxeglow.domain.model.AppResult
import com.example.luxeglow.domain.model.CosmeticCategory
import com.example.luxeglow.domain.model.CosmeticProduct
import com.example.luxeglow.domain.model.PaymentMethod
import com.example.luxeglow.domain.model.Sale
import com.example.luxeglow.domain.model.SaleItem
import com.example.luxeglow.domain.repository.ProductRepository
import com.example.luxeglow.domain.repository.SaleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetSalesSummaryUseCaseTest {

    private class FakeProductRepo(list: List<CosmeticProduct>) : ProductRepository {
        private val flow = MutableStateFlow(list)
        override fun observeProducts(): Flow<List<CosmeticProduct>> = flow
        override fun observeLowStockProducts(): Flow<List<CosmeticProduct>> =
            flow.map { it.filter { p -> p.isLowStock } }
        override suspend fun getProductById(productId: String) = flow.value.find { it.id == productId }
        override suspend fun upsertProduct(product: CosmeticProduct) = AppResult.Success(Unit)
        override suspend fun adjustStock(productId: String, delta: Int) = AppResult.Error("Unused")
        override suspend fun syncWithRemote() = AppResult.Success(Unit)
    }

    private class FakeSaleRepo(list: List<Sale>) : SaleRepository {
        private val flow = MutableStateFlow(list)
        override fun observeSales(): Flow<List<Sale>> = flow
        override suspend fun recordSale(
            items: List<SaleItem>,
            paymentMethod: PaymentMethod,
            actorId: String,
            actorName: String
        ) = AppResult.Error("Unused")
    }

    @Test
    fun `computes total revenue, AOV, top products, and inventory valuation in rupees`() = runTest {
        val products = listOf(
            CosmeticProduct("p1", "S1", "Dew Serum", "Aafiya Glam Studio", CosmeticCategory.SERUM, "30ml", 1299.0, 10, 5),
            CosmeticProduct("p2", "S2", "Matte Lip", "Veloura", CosmeticCategory.LIPSTICK, "Ruby", 799.0, 0, 5)
        )
        val sales = listOf(
            Sale("s1", listOf(SaleItem("p1", "Dew Serum", 1299.0, 2)), 2598.0, PaymentMethod.MOBILE_PAY, "u1", "Zoe", 100L),
            Sale("s2", listOf(SaleItem("p2", "Matte Lip", 799.0, 1)), 799.0, PaymentMethod.CARD, "u1", "Zoe", 200L)
        )

        val useCase = GetSalesSummaryUseCase(FakeSaleRepo(sales), FakeProductRepo(products))
        val report = useCase().first()

        assertEquals(3397.0, report.totalRevenue, 0.01)
        assertEquals(2, report.totalOrders)
        assertEquals(3, report.totalUnitsSold)
        assertEquals(1698.5, report.averageOrderValue, 0.01)
        assertEquals(12990.0, report.inventoryValuation, 0.01)
        assertEquals(1, report.outOfStockCount)
        assertEquals("p1", report.topSellingProducts.first().productId)
    }
}
