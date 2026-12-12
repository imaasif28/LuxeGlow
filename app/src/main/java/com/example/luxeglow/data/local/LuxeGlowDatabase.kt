package com.example.luxeglow.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.luxeglow.data.local.dao.ProductDao
import com.example.luxeglow.data.local.dao.RestockAlertDao
import com.example.luxeglow.data.local.dao.SaleDao
import com.example.luxeglow.data.local.dao.UserDao
import com.example.luxeglow.data.local.entity.ProductEntity
import com.example.luxeglow.data.local.entity.RestockAlertEntity
import com.example.luxeglow.data.local.entity.SaleEntity
import com.example.luxeglow.data.local.entity.UserEntity

@Database(
    entities = [
        ProductEntity::class,
        SaleEntity::class,
        RestockAlertEntity::class,
        UserEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LuxeGlowDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun saleDao(): SaleDao
    abstract fun restockAlertDao(): RestockAlertDao
    abstract fun userDao(): UserDao
}
