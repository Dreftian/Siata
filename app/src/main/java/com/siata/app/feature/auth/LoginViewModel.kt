package com.siata.app.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.siata.app.core.data.SiataRepository
import com.siata.app.core.datastore.SettingsRepository
import com.siata.app.core.network.ApiResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class LoginAuthMode(val label: String) {
    USER_PASSWORD("Usuario y Clave"),
    TALMITA_DNI("Acceso DNI (Talmita)"),
}

data class LoginUiState(
    val authMode: LoginAuthMode = LoginAuthMode.USER_PASSWORD,
    val userId: String = "",
    val password: String = "",
    val empresaId: String = "02",
    val aeroIdText: String = "1",
    val showStationParams: Boolean = false,
    val isLoading: Boolean = false,
    val isRecovering: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
)

class LoginViewModel(
    private val siataRepository: SiataRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = settingsRepository.authSessionFlow.first()
            _uiState.update {
                it.copy(
                    empresaId = saved.empresaId.ifBlank { "02" },
                    aeroIdText = saved.aeroId.toString(),
                )
            }
        }
    }

    fun onAuthModeSelected(mode: LoginAuthMode) {
        _uiState.update { state ->
            val sanitizedUser = if (mode == LoginAuthMode.TALMITA_DNI) {
                state.userId.filter { it.isDigit() }
            } else {
                state.userId
            }
            state.copy(
                authMode = mode,
                userId = sanitizedUser,
                errorMessage = null,
                infoMessage = null,
            )
        }
    }

    fun onUserIdChange(value: String) {
        _uiState.update { state ->
            val filtered = if (state.authMode == LoginAuthMode.TALMITA_DNI) {
                value.filter { it.isDigit() }
            } else {
                value
            }
            state.copy(userId = filtered, errorMessage = null, infoMessage = null)
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null, infoMessage = null) }
    }

    fun onEmpresaIdChange(value: String) {
        _uiState.update { it.copy(empresaId = value, errorMessage = null) }
    }

    fun onAeroIdChange(value: String) {
        _uiState.update { it.copy(aeroIdText = value.filter { ch -> ch.isDigit() }, errorMessage = null) }
    }

    fun toggleStationParams() {
        _uiState.update { it.copy(showStationParams = !it.showStationParams) }
    }

    fun submitLogin() {
        val current = _uiState.value
        if (current.isLoading) return
        val aeroId = current.aeroIdText.toIntOrNull() ?: 1
        val empresaId = current.empresaId.trim().ifBlank { "02" }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            val result = when (current.authMode) {
                LoginAuthMode.USER_PASSWORD -> siataRepository.login(
                    userId = current.userId,
                    password = current.password,
                    empresaId = empresaId,
                    aeroId = aeroId,
                )
                LoginAuthMode.TALMITA_DNI -> siataRepository.loginWithDni(
                    dni = current.userId,
                    empresaId = empresaId,
                    aeroId = aeroId,
                )
            }
            when (result) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            password = "",
                            errorMessage = null,
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message,
                        )
                    }
                }
            }
        }
    }

    fun recoverPassword() {
        val current = _uiState.value
        if (current.isLoading || current.isRecovering) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRecovering = true, errorMessage = null, infoMessage = null) }
            when (val result = siataRepository.recoverPassword(current.userId)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isRecovering = false, infoMessage = result.data) }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isRecovering = false, errorMessage = result.message) }
                }
            }
        }
    }

    companion object {
        fun factory(
            siataRepository: SiataRepository,
            settingsRepository: SettingsRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return LoginViewModel(siataRepository, settingsRepository) as T
            }
        }
    }
}
