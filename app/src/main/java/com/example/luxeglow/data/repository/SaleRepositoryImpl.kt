package com.example.luxeglow.data.repository

import com.example.luxeglow.data.local.dao.SaleDao
import com.example.luxeglow.data.mapper.toDomain
import com.example.luxeglow.data.mapper.toDto
import com.example.luxeglow.data.mapper.toEntity
import com.example.luxeglow.data.remote.api.LuxeGlowApiService
import com.example.luxeglow.domain.model.AppResult
import com.example.luxeglow.domain.model.PaymentMethod
import com.example.luxeglow.domain.model.Sale
import com.example.luxeglow.domain.model.SaleItem
import com.example.luxeglow.domain.repository.SaleRepository
import com.example.luxeglow.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SaleRepositoryImpl @Inject constructor(
    private val saleDao: SaleDao,
    private val apiService: LuxeGlowApiService,
    private val settingsRepository: SettingsRepository
) : SaleRepository {

    override fun observeSales(): Flow<List<Sale>> =
        saleDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun recordSale(
        items: List<SaleItem>,
        paymentMethod: PaymentMethod,
        actorId: String,
        actorName: String
    ): AppResult<Sale> = runCatching {
        val sale = Sale(
            id = "sale-${UUID.randomUUID().toString().take(8)}",
            items = items,
            totalAmount = items.sumOf { it.lineTotal },
            paymentMethod = paymentMethod,
            cashierOrBuyerId = actorId,
            cashierOrBuyerName = actorName,
            createdAtMillis = System.currentTimeMillis()
        )
        if (settingsRepository.observeUseLiveApi().first()) {
            apiService.createSale(sale.toDto())
        }
        saleDao.insert(sale.toEntity())
        sale
    }.fold(
        onSuccess = { AppResult.Success(it) },
        onFailure = { AppResult.Error(it.message ?: "Failed to record sale", it) }
    )
}
