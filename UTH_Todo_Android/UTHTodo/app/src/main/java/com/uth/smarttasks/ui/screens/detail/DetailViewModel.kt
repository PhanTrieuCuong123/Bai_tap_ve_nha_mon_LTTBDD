package com.uth.smarttasks.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uth.smarttasks.data.model.SubTask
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

    init {
        TaskRepository.fetchDetail(taskId)
    }

    fun toggleDone() {
        task.value?.let { TaskRepository.setDone(it.id, !it.done) }
    }

    fun toggleSubtask(subtaskId: String) {
        TaskRepository.toggleSubtask(taskId, subtaskId)
    }

    fun addSubtask(title: String) {
        val current = task.value ?: return
        if (title.isBlank()) return
        TaskRepository.update(current.copy(subtasks = current.subtasks + SubTask(title = title.trim())))
    }

    fun editTask(title: String, note: String) {
        val current = task.value ?: return
        if (title.isBlank()) return
        TaskRepository.update(current.copy(title = title.trim(), note = note.trim()))
    }

    fun editSubtask(subtaskId: String, title: String) {
        val current = task.value ?: return
        if (title.isBlank()) return
        TaskRepository.update(current.copy(subtasks = current.subtasks.map {
            if (it.id == subtaskId) it.copy(title = title.trim()) else it
        }))
    }

    fun deleteSubtask(subtaskId: String) {
        val current = task.value ?: return
        TaskRepository.update(current.copy(subtasks = current.subtasks.filterNot { it.id == subtaskId }))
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