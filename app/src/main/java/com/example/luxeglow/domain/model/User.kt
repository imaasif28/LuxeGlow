package com.example.luxeglow.domain.model

enum class UserRole(val displayName: String) {
    ADMIN("Admin / Manager"),
    STAFF("Store Staff"),
    CUSTOMER("Customer");

    val canManageInventory: Boolean get() = this == ADMIN
    val canManageUsers: Boolean get() = this == ADMIN
    val canRecordSale: Boolean get() = this == ADMIN || this == STAFF
    val canViewRestockAlerts: Boolean get() = this == ADMIN || this == STAFF
    val canViewReports: Boolean get() = this == ADMIN || this == STAFF
    val canShop: Boolean get() = this == CUSTOMER || this == ADMIN
}

data class User(
    val id: String,
    val name: String,
    val email: String,
    val role: UserRole,
    val isActive: Boolean = true
)
