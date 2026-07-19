package com.shieldteq.where.domain.repository

import kotlinx.coroutines.flow.Flow
import net.openid.appauth.AuthState
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationRequest
import net.openid.appauth.AuthorizationResponse
import net.openid.appauth.TokenResponse

interface AuthRepository {
    val isAuthorized: Flow<Boolean>
    val authState: Flow<AuthState?>
    
    suspend fun getAuthorizationRequest(baseUrl: String): AuthorizationRequest?
    suspend fun onAuthorizationResponse(response: AuthorizationResponse?, error: AuthorizationException?)
    suspend fun onTokenResponse(response: TokenResponse?, error: AuthorizationException?)
    suspend fun logout()
    
    suspend fun updateAuthState(state: AuthState)
}
