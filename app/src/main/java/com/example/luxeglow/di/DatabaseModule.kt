package com.example.luxeglow.di

import android.content.Context
import androidx.room.Room
import com.example.luxeglow.data.local.LuxeGlowDatabase
import com.example.luxeglow.data.local.dao.ProductDao
import com.example.luxeglow.data.local.dao.RestockAlertDao
import com.example.luxeglow.data.local.dao.SaleDao
import com.example.luxeglow.data.local.dao.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): LuxeGlowDatabase =
        Room.databaseBuilder(
            context,
            LuxeGlowDatabase::class.java,
            "luxeglow.db"
        ).fallbackToDestructiveMigration().build()

    @Provides
    fun provideProductDao(db: LuxeGlowDatabase): ProductDao = db.productDao()

    @Provides
    fun provideSaleDao(db: LuxeGlowDatabase): SaleDao = db.saleDao()

    @Provides
    fun provideRestockAlertDao(db: LuxeGlowDatabase): RestockAlertDao = db.restockAlertDao()

    @Provides
    fun provideUserDao(db: LuxeGlowDatabase): UserDao = db.userDao()
}
