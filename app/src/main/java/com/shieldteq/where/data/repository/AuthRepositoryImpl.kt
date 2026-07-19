package com.shieldteq.where.data.repository

import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.shieldteq.where.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import net.openid.appauth.AuthState
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationRequest
import net.openid.appauth.AuthorizationResponse
import net.openid.appauth.AuthorizationServiceConfiguration
import net.openid.appauth.ResponseTypeValues
import net.openid.appauth.TokenResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : AuthRepository {

    private object PreferencesKeys {
        val AUTH_STATE = stringPreferencesKey("auth_state")
    }

    override val authState: Flow<AuthState?> = dataStore.data.map { preferences ->
        preferences[PreferencesKeys.AUTH_STATE]?.let { AuthState.jsonDeserialize(it) }
    }

    override val isAuthorized: Flow<Boolean> = authState.map { it?.isAuthorized ?: false }

    override suspend fun getAuthorizationRequest(baseUrl: String): AuthorizationRequest? {
        val serverUrl = baseUrl.removeSuffix("/")
        
        // Keycloak standard paths
        val config = AuthorizationServiceConfiguration(
            Uri.parse("$serverUrl/realms/where-realm/protocol/openid-connect/auth"),
            Uri.parse("$serverUrl/realms/where-realm/protocol/openid-connect/token")
        )

        return AuthorizationRequest.Builder(
            config,
            "where-app-client",
            ResponseTypeValues.CODE,
            Uri.parse("com.shieldteq.where:/oauth2redirect")
        ).setScope("openid profile email")
            .build()
    }

    override suspend fun onAuthorizationResponse(response: AuthorizationResponse?, error: AuthorizationException?) {
        val current = authState.first() ?: AuthState()
        current.update(response, error)
        updateAuthState(current)
    }

    override suspend fun onTokenResponse(response: TokenResponse?, error: AuthorizationException?) {
        val current = authState.first() ?: AuthState()
        current.update(response, error)
        updateAuthState(current)
    }

    override suspend fun updateAuthState(state: AuthState) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.AUTH_STATE] = state.jsonSerializeString()
        }
    }

    override suspend fun logout() {
        dataStore.edit { preferences ->
            preferences.remove(PreferencesKeys.AUTH_STATE)
        }
    }
}
