package com.shieldteq.where.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun getBackendUrl(): Flow<String?>
    suspend fun setBackendUrl(url: String)
}
