package com.uth.smarttasks.ui.screens.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uth.smarttasks.data.firebase.FirebaseServices
import com.uth.smarttasks.data.repository.AuthRepository
import com.uth.smarttasks.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val displayName: String = "Khách",
    val email: String = "",
    val isGoogleLinked: Boolean = false,
    val isGuest: Boolean = false,
    val doneCount: Int = 0,
    val totalCount: Int = 0,
    val completionRate: Int = 0,
    val avatarUrl: String? = null,
    val isUploading: Boolean = false,
    val fcmToken: String? = null,
    val message: String? = null
)

class ProfileViewModel : ViewModel() {

    private data class Extra(
        val avatarUrl: String? = null,
        val uploading: Boolean = false,
        val message: String? = null
    )

    private val extra = MutableStateFlow(Extra())

    init {
        viewModelScope.launch {
            FirebaseServices.avatarUrlOrNull()?.let { url -> extra.update { it.copy(avatarUrl = url) } }
        }
    }

    val uiState: StateFlow<ProfileUiState> = combine(
        AuthRepository.currentUser,
        AuthRepository.isGuest,
        TaskRepository.tasks,
        extra,
        FirebaseServices.fcmToken
    ) { user, guest, tasks, ex, token ->
        val done = tasks.count { it.done }
        val total = tasks.size
        ProfileUiState(
            displayName = when {
                guest -> "Khách"
                else -> user?.displayName?.takeIf { it.isNotBlank() }
                    ?: user?.email?.substringBefore("@")
                    ?: user?.phoneNumber
                    ?: "Người dùng"
            },
            email = user?.email ?: user?.phoneNumber ?: if (guest) "Chế độ dùng thử – chưa đăng nhập" else "",
            isGoogleLinked = user?.providerData?.any { it.providerId == "google.com" } == true,
            isGuest = guest,
            doneCount = done,
            totalCount = total,
            completionRate = if (total == 0) 0 else (done * 100 / total),
            avatarUrl = ex.avatarUrl ?: user?.photoUrl?.toString(),
            isUploading = ex.uploading,
            fcmToken = token,
            message = ex.message
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProfileUiState())

    fun uploadAvatar(uri: Uri) {
        viewModelScope.launch {
            extra.update { it.copy(uploading = true) }
            try {
                val url = FirebaseServices.uploadAvatar(uri)
                extra.update { it.copy(avatarUrl = url, uploading = false, message = "Đã cập nhật ảnh đại diện.") }
            } catch (e: Exception) {
                extra.update { it.copy(uploading = false, message = "Tải ảnh thất bại: ${e.message}") }
            }
        }
    }

    fun sendTestCrashReport() {
        FirebaseServices.recordNonFatal("Lỗi thử nghiệm (non-fatal) từ màn Hồ sơ")
        extra.update { it.copy(message = "Đã gửi báo cáo lỗi thử nghiệm lên Crashlytics.") }
    }

    fun showMessage(text: String) {
        extra.update { it.copy(message = text) }
    }

    fun consumeMessage() {
        extra.update { it.copy(message = null) }
    }

    fun signOut() {
        AuthRepository.signOut()
    }

    fun resetSampleData() {
        TaskRepository.resetSampleData()
    }
}