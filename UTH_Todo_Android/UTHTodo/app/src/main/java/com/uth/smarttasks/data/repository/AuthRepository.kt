package com.uth.smarttasks.data.repository

import android.app.Activity
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.uth.smarttasks.data.firebase.FirebaseServices
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

sealed class AuthResult {
    data object Success : AuthResult()
    data class Error(val message: String) : AuthResult()
}

/** Email/Password, Google, Số điện thoại (OTP) và "Dùng thử" (anonymous). */
object AuthRepository {

    private val firebaseAuth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    private val _currentUser = MutableStateFlow(firebaseAuth.currentUser)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser

    private val _isGuest = MutableStateFlow(firebaseAuth.currentUser?.isAnonymous == true)
    val isGuest: StateFlow<Boolean> = _isGuest

    init {
        firebaseAuth.addAuthStateListener { auth ->
            val user = auth.currentUser
            _currentUser.value = user
            if (user != null) _isGuest.value = user.isAnonymous
            FirebaseServices.onUserChanged(user)
        }
    }

    suspend fun signInWithEmail(email: String, password: String): AuthResult = try {
        firebaseAuth.signInWithEmailAndPassword(email, password).await()
        _isGuest.value = false
        AuthResult.Success
    } catch (e: Exception) {
        AuthResult.Error(mapError(e))
    }

    suspend fun registerWithEmail(email: String, password: String): AuthResult = try {
        firebaseAuth.createUserWithEmailAndPassword(email, password).await()
        _isGuest.value = false
        AuthResult.Success
    } catch (e: Exception) {
        AuthResult.Error(mapError(e))
    }

    suspend fun signInWithGoogle(idToken: String): AuthResult = try {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        firebaseAuth.signInWithCredential(credential).await()
        _isGuest.value = false
        AuthResult.Success
    } catch (e: Exception) {
        AuthResult.Error(mapError(e))
    }

    // ---------- Số điện thoại ----------
    fun startPhoneVerification(
        activity: Activity,
        phoneE164: String,
        onSent: (verificationId: String) -> Unit,
        onDone: () -> Unit,
        onFail: (String) -> Unit
    ) {
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                firebaseAuth.signInWithCredential(credential)
                    .addOnSuccessListener { _isGuest.value = false; onDone() }
                    .addOnFailureListener { onFail(mapError(it)) }
            }

            override fun onVerificationFailed(e: FirebaseException) {
                onFail(mapError(e))
            }

            override fun onCodeSent(id: String, token: PhoneAuthProvider.ForceResendingToken) {
                onSent(id)
            }
        }
        val options = PhoneAuthOptions.newBuilder(firebaseAuth)
            .setPhoneNumber(phoneE164)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    suspend fun verifyPhoneCode(verificationId: String, code: String): AuthResult = try {
        val credential = PhoneAuthProvider.getCredential(verificationId, code)
        firebaseAuth.signInWithCredential(credential).await()
        _isGuest.value = false
        AuthResult.Success
    } catch (e: Exception) {
        AuthResult.Error(mapError(e))
    }

    // ---------- Khách ----------
    fun continueAsGuest() {
        _isGuest.value = true
        // Nếu chưa bật Anonymous trong Console thì vẫn dùng được ở chế độ khách local.
        firebaseAuth.signInAnonymously()
    }

    fun signOut() {
        firebaseAuth.signOut()
        _isGuest.value = false
    }

    private fun mapError(e: Exception): String {
        val raw = e.message ?: return "Đăng nhập thất bại. Vui lòng thử lại."
        return when {
            raw.contains("verification code", true) -> "Mã OTP không đúng hoặc đã hết hạn."
            raw.contains("too many", true) || raw.contains("blocked", true) ->
                "Thử quá nhiều lần. Vui lòng đợi một lúc rồi thử lại."
            raw.contains("password is invalid", true) ||
                    raw.contains("no user record", true) ||
                    raw.contains("INVALID_LOGIN_CREDENTIALS", true) ||
                    raw.contains("credential is incorrect", true) ->
                "Email hoặc mật khẩu không đúng. Vui lòng kiểm tra lại."
            raw.contains("badly formatted", true) -> "Email không hợp lệ."
            raw.contains("already in use", true) -> "Email này đã được đăng ký."
            raw.contains("network", true) -> "Không có kết nối mạng. Vui lòng kiểm tra lại."
            raw.contains("weak password", true) -> "Mật khẩu quá yếu (tối thiểu 6 ký tự)."
            else -> "Đăng nhập thất bại: $raw"
        }
    }
}