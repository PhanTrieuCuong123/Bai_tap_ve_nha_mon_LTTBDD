package com.uth.smarttasks.ui.screens.add

import androidx.lifecycle.ViewModel
import com.uth.smarttasks.data.model.Category
import com.uth.smarttasks.data.model.Priority
import com.uth.smarttasks.data.model.Task
import com.uth.smarttasks.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import java.time.LocalTime

enum class DateOption(val label: String) { TODAY("Hôm nay"), TOMORROW("Ngày mai"), THIS_WEEK("Tuần này") }

data class AddTaskUiState(
    val title: String = "",
    val note: String = "",
    val category: Category = Category.STUDY,
    val dateOption: DateOption = DateOption.TODAY,
    val timeHour: Int = 19,
    val timeMinute: Int = 0,
    val remindEnabled: Boolean = true,
    val priority: Priority = Priority.MEDIUM,
    val errorMessage: String? = null,
    val saved: Boolean = false
) {
    val canSave: Boolean get() = title.isNotBlank()
}

class AddTaskViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AddTaskUiState())
    val uiState: StateFlow<AddTaskUiState> = _uiState.asStateFlow()

    fun onTitleChange(v: String) { _uiState.value = _uiState.value.copy(title = v, errorMessage = null) }
    fun onNoteChange(v: String) { _uiState.value = _uiState.value.copy(note = v) }
    fun onCategoryChange(c: Category) { _uiState.value = _uiState.value.copy(category = c) }
    fun onDateOptionChange(d: DateOption) { _uiState.value = _uiState.value.copy(dateOption = d) }
    fun onTimeChange(hour: Int, minute: Int) { _uiState.value = _uiState.value.copy(timeHour = hour, timeMinute = minute) }
    fun onRemindToggle(v: Boolean) { _uiState.value = _uiState.value.copy(remindEnabled = v) }
    fun onPriorityChange(p: Priority) { _uiState.value = _uiState.value.copy(priority = p) }

    fun save() {
        val s = _uiState.value
        if (s.title.isBlank()) {
            _uiState.value = s.copy(errorMessage = "Vui lòng nhập tên công việc.")
            return
        }
        val date = when (s.dateOption) {
            DateOption.TODAY -> LocalDate.now()
            DateOption.TOMORROW -> LocalDate.now().plusDays(1)
            DateOption.THIS_WEEK -> LocalDate.now().plusDays(3)
        }
        TaskRepository.add(
            Task(
                title = s.title.trim(),
                note = s.note.trim(),
                category = s.category,
                date = date,
                time = LocalTime.of(s.timeHour, s.timeMinute),
                priority = s.priority,
                remindMinutesBefore = if (s.remindEnabled) 15 else null
            )
        )
        _uiState.value = s.copy(saved = true)
    }

    fun consumeSaved() {
        _uiState.value = AddTaskUiState()
    }
}
