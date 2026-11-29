package com.uth.smarttasks.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uth.smarttasks.data.repository.AuthRepository
import com.uth.smarttasks.data.repository.AuthResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class AuthMode { SIGN_IN, SIGN_UP }

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val mode: AuthMode = AuthMode.SIGN_IN,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val navigateToHome: Boolean = false
)

class AuthViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    val currentUser = AuthRepository.currentUser
    val isGuest = AuthRepository.isGuest

    fun onEmailChange(value: String) {
        _uiState.value = _uiState.value.copy(email = value, errorMessage = null)
    }

    fun onPasswordChange(value: String) {
        _uiState.value = _uiState.value.copy(password = value, errorMessage = null)
    }

    fun toggleMode() {
        _uiState.value = _uiState.value.copy(
            mode = if (_uiState.value.mode == AuthMode.SIGN_IN) AuthMode.SIGN_UP else AuthMode.SIGN_IN,
            errorMessage = null
        )
    }

    fun submitEmailAuth() {
        val state = _uiState.value
        if (state.email.isBlank() || state.password.isBlank()) {
            _uiState.value = state.copy(errorMessage = "Vui lòng nhập đầy đủ email và mật khẩu.")
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(state.email).matches()) {
            _uiState.value = state.copy(errorMessage = "Email không hợp lệ.")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val result = if (state.mode == AuthMode.SIGN_IN) {
                AuthRepository.signInWithEmail(state.email.trim(), state.password)
            } else {
                AuthRepository.registerWithEmail(state.email.trim(), state.password)
            }
            handleResult(result)
        }
    }

    fun submitGoogleIdToken(idToken: String?) {
        if (idToken == null) {
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                errorMessage = "Đăng nhập Google thất bại. Vui lòng thử lại."
            )
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val result = AuthRepository.signInWithGoogle(idToken)
            handleResult(result)
        }
    }

    fun onGoogleSignInFailed(message: String) {
        _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = message)
    }

    fun continueAsGuest() {
        AuthRepository.continueAsGuest()
        _uiState.value = _uiState.value.copy(
            successMessage = "Đang dùng thử ở chế độ khách.",
            navigateToHome = true
        )
    }

    private fun handleResult(result: AuthResult) {
        _uiState.value = when (result) {
            is AuthResult.Success -> _uiState.value.copy(
                isLoading = false,
                successMessage = "Đăng nhập thành công! Chào mừng bạn quay lại.",
                navigateToHome = true
            )
            is AuthResult.Error -> _uiState.value.copy(
                isLoading = false,
                errorMessage = result.message
            )
        }
    }

    fun consumeMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }

    fun consumeNavigation() {
        _uiState.value = _uiState.value.copy(navigateToHome = false)
    }
}
