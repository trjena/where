package com.shieldteq.where.ui.screens.auth

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shieldteq.where.domain.repository.AuthRepository
import com.shieldteq.where.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationResponse
import net.openid.appauth.AuthorizationService
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val settingsRepository: SettingsRepository,
    private val authService: AuthorizationService
) : ViewModel() {

    val isAuthorized: StateFlow<Boolean> = authRepository.isAuthorized
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    private val _loginIntent = MutableSharedFlow<Intent>()
    val loginIntent = _loginIntent.asSharedFlow()

    fun login() {
        viewModelScope.launch {
            val baseUrl = settingsRepository.getBackendUrl().first()
            if (baseUrl != null) {
                val request = authRepository.getAuthorizationRequest(baseUrl)
                if (request != null) {
                    val intent = authService.getAuthorizationRequestIntent(request)
                    _loginIntent.emit(intent)
                }
            }
        }
    }

    fun handleLoginResult(intent: Intent?) {
        if (intent == null) return
        val response = AuthorizationResponse.fromIntent(intent)
        val ex = AuthorizationException.fromIntent(intent)
        
        viewModelScope.launch {
            authRepository.onAuthorizationResponse(response, ex)
            if (response != null) {
                authService.performTokenRequest(response.createTokenExchangeRequest()) { tokenResponse, tokenEx ->
                    viewModelScope.launch {
                        authRepository.onTokenResponse(tokenResponse, tokenEx)
                    }
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }
}
