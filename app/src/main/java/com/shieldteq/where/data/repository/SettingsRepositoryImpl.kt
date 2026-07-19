package com.shieldteq.where.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.shieldteq.where.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {

    private object PreferencesKeys {
        val BACKEND_URL = stringPreferencesKey("backend_url")
    }

    override fun getBackendUrl(): Flow<String?> {
        return dataStore.data.map { preferences ->
            preferences[PreferencesKeys.BACKEND_URL]
        }
    }

    override suspend fun setBackendUrl(url: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.BACKEND_URL] = url
        }
    }
}
