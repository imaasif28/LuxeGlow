package com.example.luxeglow.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeUseLiveApi(): Flow<Boolean>
    suspend fun setUseLiveApi(enabled: Boolean)
}
