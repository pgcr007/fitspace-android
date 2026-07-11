package com.fitspace.ar.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fitspace.ar.network.LoginRequest
import com.fitspace.ar.network.RegisterRequest
import com.fitspace.ar.network.RetrofitClient
import com.fitspace.ar.network.TokenStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    object Success : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenStore = TokenStore(application)

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.login(LoginRequest(email, password))
                tokenStore.saveToken(response.token)
                _uiState.value = AuthUiState.Success
            } catch (e: HttpException) {
                _uiState.value = AuthUiState.Error(parseHttpError(e))
            } catch (e: IOException) {
                _uiState.value = AuthUiState.Error("Can't reach the server. Check BASE_URL and your network.")
            }
        }
    }

    fun register(email: String, password: String, displayName: String) {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.register(
                    RegisterRequest(email, password, displayName)
                )
                tokenStore.saveToken(response.token)
                _uiState.value = AuthUiState.Success
            } catch (e: HttpException) {
                _uiState.value = AuthUiState.Error(parseHttpError(e))
            } catch (e: IOException) {
                _uiState.value = AuthUiState.Error("Can't reach the server. Check BASE_URL and your network.")
            }
        }
    }

    private fun parseHttpError(e: HttpException): String {
        return e.response()?.errorBody()?.string()?.let { body ->
            Regex("\"error\"\\s*:\\s*\"([^\"]+)\"").find(body)?.groupValues?.get(1)
        } ?: "Something went wrong (${e.code()})"
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}