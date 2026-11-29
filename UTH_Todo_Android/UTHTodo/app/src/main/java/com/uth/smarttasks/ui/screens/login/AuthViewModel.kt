package com.uth.smarttasks.ui.screens.login

import android.app.Activity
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
    val navigateToHome: Boolean = false,
    // đăng nhập số điện thoại
    val showPhoneDialog: Boolean = false,
    val phone: String = "",
    val otp: String = "",
    val verificationId: String? = null,
    val phoneMessage: String? = null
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
            handleResult(AuthRepository.signInWithGoogle(idToken))
        }
    }

    fun onGoogleSignInFailed(message: String) {
        _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = message)
    }

    // ---------- Số điện thoại ----------
    fun openPhoneDialog() {
        _uiState.value = _uiState.value.copy(
            showPhoneDialog = true, otp = "", verificationId = null, phoneMessage = null
        )
    }

    fun closePhoneDialog() {
        _uiState.value = _uiState.value.copy(showPhoneDialog = false, isLoading = false)
    }

    fun onPhoneChange(v: String) {
        _uiState.value = _uiState.value.copy(phone = v.filter { it.isDigit() || it == '+' }, phoneMessage = null)
    }

    fun onOtpChange(v: String) {
        _uiState.value = _uiState.value.copy(otp = v.filter { it.isDigit() }.take(6), phoneMessage = null)
    }

    fun sendOtp(activity: Activity) {
        val phone = normalizePhone(_uiState.value.phone)
        if (phone == null) {
            _uiState.value = _uiState.value.copy(phoneMessage = "Số điện thoại không hợp lệ.")
            return
        }
        _uiState.value = _uiState.value.copy(isLoading = true, phoneMessage = null)
        AuthRepository.startPhoneVerification(
            activity = activity,
            phoneE164 = phone,
            onSent = { id ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false, verificationId = id,
                    phoneMessage = "Đã gửi mã OTP tới $phone."
                )
            },
            onDone = { handleResult(AuthResult.Success) },
            onFail = { msg ->
                _uiState.value = _uiState.value.copy(isLoading = false, phoneMessage = msg)
            }
        )
    }

    fun verifyOtp() {
        val state = _uiState.value
        val id = state.verificationId ?: return
        if (state.otp.length < 6) {
            _uiState.value = state.copy(phoneMessage = "Nhập đủ 6 số của mã OTP.")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, phoneMessage = null)
            val result = AuthRepository.verifyPhoneCode(id, state.otp)
            if (result is AuthResult.Error) {
                _uiState.value = _uiState.value.copy(isLoading = false, phoneMessage = result.message)
            } else {
                handleResult(result)
            }
        }
    }

    private fun normalizePhone(raw: String): String? {
        val s = raw.trim()
        val p = when {
            s.startsWith("+") -> s
            s.startsWith("0") -> "+84" + s.drop(1)
            else -> "+84$s"
        }
        return if (p.length in 10..16 && p.drop(1).all { it.isDigit() }) p else null
    }

    // ---------- Khách ----------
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
                showPhoneDialog = false,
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