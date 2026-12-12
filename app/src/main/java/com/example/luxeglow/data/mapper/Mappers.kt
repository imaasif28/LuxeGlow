package com.example.luxeglow.data.mapper

import com.example.luxeglow.data.local.entity.ProductEntity
import com.example.luxeglow.data.local.entity.RestockAlertEntity
import com.example.luxeglow.data.local.entity.SaleEntity
import com.example.luxeglow.data.local.entity.UserEntity
import com.example.luxeglow.data.remote.dto.ProductDto
import com.example.luxeglow.data.remote.dto.SaleDto
import com.example.luxeglow.data.remote.dto.SaleItemDto
import com.example.luxeglow.data.remote.dto.UserDto
import com.example.luxeglow.domain.model.AlertSeverity
import com.example.luxeglow.domain.model.CosmeticCategory
import com.example.luxeglow.domain.model.CosmeticProduct
import com.example.luxeglow.domain.model.PaymentMethod
import com.example.luxeglow.domain.model.RestockAlert
import com.example.luxeglow.domain.model.Sale
import com.example.luxeglow.domain.model.SaleItem
import com.example.luxeglow.domain.model.User
import com.example.luxeglow.domain.model.UserRole
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

private val gson = Gson()
private val saleItemListType = object : TypeToken<List<SaleItem>>() {}.type

fun ProductEntity.toDomain(): CosmeticProduct = CosmeticProduct(
    id = id,
    sku = sku,
    name = name,
    brand = brand,
    category = runCatching { CosmeticCategory.valueOf(category) }.getOrDefault(CosmeticCategory.SKINCARE),
    shadeOrVariant = shadeOrVariant,
    price = price,
    stockQuantity = stockQuantity,
    lowStockThreshold = lowStockThreshold,
    updatedAtMillis = updatedAtMillis
)

fun CosmeticProduct.toEntity(): ProductEntity = ProductEntity(
    id = id,
    sku = sku,
    name = name,
    brand = brand,
    category = category.name,
    shadeOrVariant = shadeOrVariant,
    price = price,
    stockQuantity = stockQuantity,
    lowStockThreshold = lowStockThreshold,
    updatedAtMillis = updatedAtMillis
)

fun ProductDto.toEntity(): ProductEntity = ProductEntity(
    id = id,
    sku = sku,
    name = name,
    brand = brand,
    category = category,
    shadeOrVariant = shadeOrVariant,
    price = price,
    stockQuantity = stockQuantity,
    lowStockThreshold = lowStockThreshold,
    updatedAtMillis = updatedAtMillis
)

fun CosmeticProduct.toDto(): ProductDto = ProductDto(
    id = id,
    sku = sku,
    name = name,
    brand = brand,
    category = category.name,
    shadeOrVariant = shadeOrVariant,
    price = price,
    stockQuantity = stockQuantity,
    lowStockThreshold = lowStockThreshold,
    updatedAtMillis = updatedAtMillis
)

fun SaleEntity.toDomain(): Sale = Sale(
    id = id,
    items = runCatching<List<SaleItem>> { gson.fromJson(itemsJson, saleItemListType) }.getOrDefault(emptyList()),
    totalAmount = totalAmount,
    paymentMethod = runCatching { PaymentMethod.valueOf(paymentMethod) }.getOrDefault(PaymentMethod.CARD),
    cashierOrBuyerId = cashierOrBuyerId,
    cashierOrBuyerName = cashierOrBuyerName,
    createdAtMillis = createdAtMillis
)

fun Sale.toEntity(): SaleEntity = SaleEntity(
    id = id,
    itemsJson = gson.toJson(items),
    totalAmount = totalAmount,
    paymentMethod = paymentMethod.name,
    cashierOrBuyerId = cashierOrBuyerId,
    cashierOrBuyerName = cashierOrBuyerName,
    createdAtMillis = createdAtMillis
)

fun Sale.toDto(): SaleDto = SaleDto(
    id = id,
    items = items.map { SaleItemDto(it.productId, it.productName, it.unitPrice, it.quantity) },
    totalAmount = totalAmount,
    paymentMethod = paymentMethod.name,
    cashierOrBuyerId = cashierOrBuyerId,
    cashierOrBuyerName = cashierOrBuyerName,
    createdAtMillis = createdAtMillis
)

fun RestockAlertEntity.toDomain(): RestockAlert = RestockAlert(
    id = id,
    productId = productId,
    productName = productName,
    brand = brand,
    currentStock = currentStock,
    threshold = threshold,
    severity = runCatching { AlertSeverity.valueOf(severity) }.getOrDefault(AlertSeverity.LOW),
    isAcknowledged = isAcknowledged,
    createdAtMillis = createdAtMillis
)

fun UserEntity.toDomain(): User = User(
    id = id,
    name = name,
    email = email,
    role = runCatching { UserRole.valueOf(role) }.getOrDefault(UserRole.CUSTOMER),
    isActive = isActive
)

fun User.toEntity(): UserEntity = UserEntity(
    id = id,
    name = name,
    email = email,
    role = role.name,
    isActive = isActive
)

fun UserDto.toEntity(): UserEntity = UserEntity(
    id = id,
    name = name,
    email = email,
    role = role,
    isActive = isActive
)
