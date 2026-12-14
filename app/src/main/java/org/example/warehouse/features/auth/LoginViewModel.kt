package org.example.warehouse.features.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.example.warehouse.core.di.AppContainer
import org.example.warehouse.data.repository.AuthRepository
import org.example.warehouse.data.repository.LoginResult
import org.example.warehouse.data.session.UserSession

class LoginViewModel : ViewModel() {

    private val authRepository: AuthRepository = AppContainer.authRepository

    data class State(
        val username: String = "",
        val password: String = "",
        val usernameError: String? = null,
        val passwordError: String? = null,
        val formError: String? = null,
        val loading: Boolean = false,
        val loggedInUser: UserSession? = null,
    )

    private val _state = MutableStateFlow(State())
    val state = _state.asStateFlow()

    fun onUsernameChange(value: String) {
        _state.value = _state.value.copy(username = value, usernameError = null, formError = null)
    }

    fun onPasswordChange(value: String) {
        _state.value = _state.value.copy(password = value, passwordError = null, formError = null)
    }

    fun submit() {
        val s = _state.value

        val usernameError = if (s.username.isBlank()) "Введите логин" else null
        val passwordError = if (s.password.isBlank()) "Введите пароль" else null
        if (usernameError != null || passwordError != null) {
            _state.value = s.copy(usernameError = usernameError, passwordError = passwordError)
            return
        }
        _state.value = s.copy(loading = true, formError = null)
        viewModelScope.launch {
            when (val result = authRepository.login(s.username.trim(), s.password)) {
                is LoginResult.Success ->
                    _state.value = _state.value.copy(loading = false, loggedInUser = result.user)
                is LoginResult.OfflineAvailable -> {

                    _state.value = _state.value.copy(loading = false, loggedInUser = result.user)
                }
                is LoginResult.Error ->
                    _state.value = _state.value.copy(loading = false, formError = result.message)
            }
        }
    }
}
