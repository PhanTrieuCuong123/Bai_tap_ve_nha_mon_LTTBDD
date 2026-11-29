package com.uth.smarttasks.ui.screens.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uth.smarttasks.data.model.Category
import com.uth.smarttasks.data.model.Task
import com.uth.smarttasks.data.repository.LoadState
import com.uth.smarttasks.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class ListFilter(val label: String) {
    ALL("Tất cả"),
    STUDY("Học tập"),
    LIFE("Cuộc sống")
}

data class ListUiState(
    val query: String = "",
    val filter: ListFilter = ListFilter.ALL,
    val pending: List<Task> = emptyList(),
    val completed: List<Task> = emptyList(),
    val pendingCount: Int = 0
)

class ListViewModel : ViewModel() {

    private val _query = MutableStateFlow("")
    private val _filter = MutableStateFlow(ListFilter.ALL)

    val loadState: StateFlow<LoadState> = TaskRepository.loadState

    val uiState: StateFlow<ListUiState> = combine(
        TaskRepository.tasks, _query, _filter
    ) { tasks, query, filter ->
        val filtered = tasks.filter { task ->
            val matchesQuery = query.isBlank() || task.title.contains(query, ignoreCase = true)
            val matchesFilter = when (filter) {
                ListFilter.ALL -> true
                ListFilter.STUDY -> task.category == Category.STUDY
                ListFilter.LIFE -> task.category == Category.LIFE
            }
            matchesQuery && matchesFilter
        }
        ListUiState(
            query = query,
            filter = filter,
            pending = filtered.filter { !it.done }.sortedBy { it.date.toEpochDay() * 24 + it.time.hour },
            completed = filtered.filter { it.done },
            pendingCount = filtered.count { !it.done }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ListUiState())

    fun onQueryChange(value: String) { _query.value = value }

    fun onFilterChange(filter: ListFilter) { _filter.value = filter }

    fun toggleDone(taskId: String, currentDone: Boolean) {
        TaskRepository.setDone(taskId, !currentDone)
    }

    fun retry() {
        TaskRepository.refresh()
    }
}