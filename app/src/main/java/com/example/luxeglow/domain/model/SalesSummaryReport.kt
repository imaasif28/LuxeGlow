package com.example.luxeglow.domain.model

data class PaymentBreakdown(
    val method: PaymentMethod,
    val orderCount: Int,
    val revenue: Double,
    val sharePercent: Float
)

data class TopProductStat(
    val productId: String,
    val productName: String,
    val unitsSold: Int,
    val revenue: Double
)

data class SalesSummaryReport(
    val totalRevenue: Double,
    val totalOrders: Int,
    val totalUnitsSold: Int,
    val averageOrderValue: Double,
    val inventoryValuation: Double,
    val totalSkus: Int,
    val lowStockCount: Int,
    val outOfStockCount: Int,
    val revenueByPaymentMethod: List<PaymentBreakdown>,
    val topSellingProducts: List<TopProductStat>,
    val recentSales: List<Sale>
)
