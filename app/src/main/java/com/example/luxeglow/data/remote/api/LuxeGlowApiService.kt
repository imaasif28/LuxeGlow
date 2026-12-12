package com.example.luxeglow.data.remote.api

import com.example.luxeglow.data.remote.dto.FcmTokenRequest
import com.example.luxeglow.data.remote.dto.ProductDto
import com.example.luxeglow.data.remote.dto.RestockAlertDto
import com.example.luxeglow.data.remote.dto.RoleUpdateRequest
import com.example.luxeglow.data.remote.dto.SaleDto
import com.example.luxeglow.data.remote.dto.StockAdjustmentRequest
import com.example.luxeglow.data.remote.dto.UserDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Production REST API contract for Aafiya Glam Studio.
 * Matches the Node.js backend in /backend/server.js.
 */
interface LuxeGlowApiService {
    @GET("products")
    suspend fun getProducts(
        @Query("category") category: String? = null,
        @Query("search") search: String? = null,
        @Query("lowStockOnly") lowStockOnly: Boolean? = null
    ): List<ProductDto>

    @PUT("products/{id}")
    suspend fun upsertProduct(@Path("id") id: String, @Body product: ProductDto): ProductDto

    @PATCH("products/{id}/stock")
    suspend fun adjustStock(
        @Path("id") id: String,
        @Body request: StockAdjustmentRequest
    ): ProductDto

    @GET("sales")
    suspend fun getSales(): List<SaleDto>

    @POST("sales")
    suspend fun createSale(@Body sale: SaleDto): SaleDto

    @GET("alerts/restock")
    suspend fun getRestockAlerts(): List<RestockAlertDto>

    @POST("alerts/restock/{id}/acknowledge")
    suspend fun acknowledgeRestockAlert(@Path("id") id: String): RestockAlertDto

    @GET("users")
    suspend fun getUsers(): List<UserDto>

    @PATCH("users/{id}/role")
    suspend fun updateUserRole(
        @Path("id") id: String,
        @Body request: RoleUpdateRequest
    ): UserDto

    @POST("notifications/fcm-token")
    suspend fun registerFcmToken(@Body request: FcmTokenRequest)
}
