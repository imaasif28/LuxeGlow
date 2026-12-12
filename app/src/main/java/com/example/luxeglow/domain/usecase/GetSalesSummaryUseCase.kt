package com.example.luxeglow.domain.usecase

import com.example.luxeglow.domain.model.PaymentBreakdown
import com.example.luxeglow.domain.model.PaymentMethod
import com.example.luxeglow.domain.model.SalesSummaryReport
import com.example.luxeglow.domain.model.TopProductStat
import com.example.luxeglow.domain.repository.ProductRepository
import com.example.luxeglow.domain.repository.SaleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

/**
 * Pure Domain UseCase that aggregates sales and inventory streams into
 * actionable business insights (revenue, AOV, payment split, top SKUs, stock valuation).
 */
class GetSalesSummaryUseCase @Inject constructor(
    private val saleRepository: SaleRepository,
    private val productRepository: ProductRepository
) {
    operator fun invoke(): Flow<SalesSummaryReport> = combine(
        saleRepository.observeSales(),
        productRepository.observeProducts()
    ) { sales, products ->
        val totalRevenue = sales.sumOf { it.totalAmount }
        val totalOrders = sales.size
        val totalUnitsSold = sales.sumOf { sale -> sale.items.sumOf { it.quantity } }
        val averageOrderValue = if (totalOrders > 0) totalRevenue / totalOrders else 0.0

        val inventoryValuation = products.sumOf { it.price * it.stockQuantity }
        val lowStockCount = products.count { it.isLowStock && !it.isOutOfStock }
        val outOfStockCount = products.count { it.isOutOfStock }

        val paymentBreakdown = PaymentMethod.entries.map { method ->
            val matching = sales.filter { it.paymentMethod == method }
            val methodRevenue = matching.sumOf { it.totalAmount }
            val share = if (totalRevenue > 0.0) (methodRevenue / totalRevenue).toFloat() else 0f
            PaymentBreakdown(
                method = method,
                orderCount = matching.size,
                revenue = methodRevenue,
                sharePercent = share
            )
        }

        val productStats = sales
            .flatMap { it.items }
            .groupBy { it.productId }
            .map { (productId, items) ->
                TopProductStat(
                    productId = productId,
                    productName = items.first().productName,
                    unitsSold = items.sumOf { it.quantity },
                    revenue = items.sumOf { it.lineTotal }
                )
            }
            .sortedByDescending { it.revenue }
            .take(5)

        SalesSummaryReport(
            totalRevenue = totalRevenue,
            totalOrders = totalOrders,
            totalUnitsSold = totalUnitsSold,
            averageOrderValue = averageOrderValue,
            inventoryValuation = inventoryValuation,
            totalSkus = products.size,
            lowStockCount = lowStockCount,
            outOfStockCount = outOfStockCount,
            revenueByPaymentMethod = paymentBreakdown,
            topSellingProducts = productStats,
            recentSales = sales.take(15)
        )
    }
}
