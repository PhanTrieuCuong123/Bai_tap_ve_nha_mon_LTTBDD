package com.uth.smarttasks.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uth.smarttasks.data.repository.AuthRepository
import com.uth.smarttasks.data.repository.TaskRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ProfileUiState(
    val displayName: String = "Khách",
    val email: String = "",
    val isGoogleLinked: Boolean = false,
    val isGuest: Boolean = false,
    val doneCount: Int = 0,
    val totalCount: Int = 0,
    val completionRate: Int = 0
)

class ProfileViewModel : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = combine(
        AuthRepository.currentUser, AuthRepository.isGuest, TaskRepository.tasks
    ) { user, guest, tasks ->
        val done = tasks.count { it.done }
        val total = tasks.size
        ProfileUiState(
            displayName = when {
                guest -> "Khách"
                else -> user?.displayName?.takeIf { it.isNotBlank() } ?: user?.email?.substringBefore("@") ?: "Người dùng"
            },
            email = user?.email ?: if (guest) "Chế độ dùng thử – chưa đăng nhập" else "",
            isGoogleLinked = user?.providerData?.any { it.providerId == "google.com" } == true,
            isGuest = guest,
            doneCount = done,
            totalCount = total,
            completionRate = if (total == 0) 0 else (done * 100 / total)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProfileUiState())

    fun signOut() {
        AuthRepository.signOut()
    }

    fun resetSampleData() {
        TaskRepository.resetSampleData()
    }
}
