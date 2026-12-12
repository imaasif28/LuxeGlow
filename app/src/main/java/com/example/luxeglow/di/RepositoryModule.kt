package com.example.luxeglow.di

import com.example.luxeglow.data.repository.AuthRepositoryImpl
import com.example.luxeglow.data.repository.ProductRepositoryImpl
import com.example.luxeglow.data.repository.RestockAlertRepositoryImpl
import com.example.luxeglow.data.repository.SaleRepositoryImpl
import com.example.luxeglow.data.repository.SettingsRepositoryImpl
import com.example.luxeglow.domain.repository.AuthRepository
import com.example.luxeglow.domain.repository.ProductRepository
import com.example.luxeglow.domain.repository.RestockAlertRepository
import com.example.luxeglow.domain.repository.SaleRepository
import com.example.luxeglow.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindProductRepository(impl: ProductRepositoryImpl): ProductRepository

    @Binds
    @Singleton
    abstract fun bindSaleRepository(impl: SaleRepositoryImpl): SaleRepository

    @Binds
    @Singleton
    abstract fun bindRestockAlertRepository(impl: RestockAlertRepositoryImpl): RestockAlertRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository
}
