package com.uth.smarttasks.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uth.smarttasks.data.firebase.FirebaseServices
import com.uth.smarttasks.data.model.Category
import com.uth.smarttasks.data.model.Task
import com.uth.smarttasks.data.repository.AuthRepository
import com.uth.smarttasks.data.repository.LoadState
import com.uth.smarttasks.data.repository.TaskRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class HomeUiState(
    val displayName: String = "bạn",
    val dateLabel: String = "",
    val todayTasks: List<Task> = emptyList(),
    val doneCount: Int = 0,
    val totalCount: Int = 0,
    val studyRemaining: Int = 0,
    val lifeRemaining: Int = 0,
    val motivation: String = "",
    val loadState: LoadState = LoadState.Loading
)

class HomeViewModel : ViewModel() {

    private val today = LocalDate.now()

    val uiState: StateFlow<HomeUiState> = combine(
        TaskRepository.tasks,
        AuthRepository.currentUser,
        AuthRepository.isGuest,
        TaskRepository.loadState,
        FirebaseServices.homeMessage
    ) { tasks, user, guest, load, message ->
        val todayTasks = tasks.filter { it.date == today }
        val study = todayTasks.count { it.category == Category.STUDY && !it.done }
        val life = todayTasks.count { it.category == Category.LIFE && !it.done }
        HomeUiState(
            displayName = when {
                guest -> "bạn"
                else -> user?.displayName?.takeIf { it.isNotBlank() }
                    ?: user?.email?.substringBefore("@")
                    ?: user?.phoneNumber
                    ?: "bạn"
            },
            dateLabel = today.dayOfWeekVi() + ", " + today.toVnString(),
            todayTasks = todayTasks.sortedBy { it.time },
            doneCount = todayTasks.count { it.done },
            totalCount = todayTasks.size,
            studyRemaining = study,
            lifeRemaining = life,
            motivation = message,
            loadState = load
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    fun toggleDone(taskId: String, currentDone: Boolean) {
        TaskRepository.setDone(taskId, !currentDone)
    }

    fun retry() {
        TaskRepository.refresh()
    }
}

private fun LocalDate.dayOfWeekVi(): String = when (dayOfWeek.value) {
    1 -> "Thứ Hai"
    2 -> "Thứ Ba"
    3 -> "Thứ Tư"
    4 -> "Thứ Năm"
    5 -> "Thứ Sáu"
    6 -> "Thứ Bảy"
    else -> "Chủ Nhật"
}

private fun LocalDate.toVnString(): String = "ngày $dayOfMonth tháng $monthValue"