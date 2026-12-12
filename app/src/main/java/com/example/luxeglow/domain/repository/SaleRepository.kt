package com.example.luxeglow.domain.repository

import com.example.luxeglow.domain.model.AppResult
import com.example.luxeglow.domain.model.PaymentMethod
import com.example.luxeglow.domain.model.Sale
import com.example.luxeglow.domain.model.SaleItem
import kotlinx.coroutines.flow.Flow

interface SaleRepository {
    fun observeSales(): Flow<List<Sale>>
    suspend fun recordSale(
        items: List<SaleItem>,
        paymentMethod: PaymentMethod,
        actorId: String,
        actorName: String
    ): AppResult<Sale>
}
