package com.uth.smarttasks.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uth.smarttasks.data.model.Task
import com.uth.smarttasks.data.repository.TaskRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class DetailViewModel(private val taskId: String) : ViewModel() {

    val task: StateFlow<Task?> = TaskRepository.tasks
        .map { list -> list.firstOrNull { it.id == taskId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TaskRepository.getById(taskId))

    fun toggleDone() {
        task.value?.let { TaskRepository.setDone(it.id, !it.done) }
    }

    fun toggleSubtask(subtaskId: String) {
        TaskRepository.toggleSubtask(taskId, subtaskId)
    }

    fun addSubtask(title: String) {
        val current = task.value ?: return
        if (title.isBlank()) return
        TaskRepository.update(
            current.copy(subtasks = current.subtasks + com.uth.smarttasks.data.model.SubTask(title = title.trim()))
        )
    }

    fun deleteTask() {
        TaskRepository.delete(taskId)
    }
}

class DetailViewModelFactory(private val taskId: String) : androidx.lifecycle.ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        return DetailViewModel(taskId) as T
    }
}
