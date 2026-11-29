package com.uth.smarttasks.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await

sealed class AuthResult {
    data object Success : AuthResult()
    data class Error(val message: String) : AuthResult()
}

/**
 * Bọc FirebaseAuth lại thành 1 nơi duy nhất để ViewModel gọi.
 * Hỗ trợ: Email/Password, Google Sign-In, và "Dùng thử không cần tài khoản"
 * (chế độ khách - chỉ lưu local, không đẩy lên Firebase).
 */
object AuthRepository {

    private val firebaseAuth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    private val _currentUser = MutableStateFlow(firebaseAuth.currentUser)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser

    private val _isGuest = MutableStateFlow(false)
    val isGuest: StateFlow<Boolean> = _isGuest

    init {
        firebaseAuth.addAuthStateListener { auth ->
            _currentUser.value = auth.currentUser
        }
    }

    suspend fun signInWithEmail(email: String, password: String): AuthResult {
        return try {
            firebaseAuth.signInWithEmailAndPassword(email, password).await()
            _isGuest.value = false
            AuthResult.Success
        } catch (e: Exception) {
            AuthResult.Error(mapError(e))
        }
    }

    suspend fun registerWithEmail(email: String, password: String): AuthResult {
        return try {
            firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            _isGuest.value = false
            AuthResult.Success
        } catch (e: Exception) {
            AuthResult.Error(mapError(e))
        }
    }

    suspend fun signInWithGoogle(idToken: String): AuthResult {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            firebaseAuth.signInWithCredential(credential).await()
            _isGuest.value = false
            AuthResult.Success
        } catch (e: Exception) {
            AuthResult.Error(mapError(e))
        }
    }

    fun continueAsGuest() {
        _isGuest.value = true
    }

    fun signOut() {
        firebaseAuth.signOut()
        _isGuest.value = false
    }

    private fun mapError(e: Exception): String {
        val raw = e.message ?: return "Đăng nhập thất bại. Vui lòng thử lại."
        return when {
            raw.contains("password is invalid", true) ||
                raw.contains("no user record", true) ||
                raw.contains("INVALID_LOGIN_CREDENTIALS", true) ->
                "Email hoặc mật khẩu không đúng. Vui lòng kiểm tra lại."
            raw.contains("badly formatted", true) -> "Email không hợp lệ."
            raw.contains("already in use", true) -> "Email này đã được đăng ký."
            raw.contains("network", true) -> "Không có kết nối mạng. Vui lòng kiểm tra lại."
            raw.contains("weak password", true) -> "Mật khẩu quá yếu (tối thiểu 6 ký tự)."
            else -> "Đăng nhập thất bại: $raw"
        }
    }
}
