package com.uth.smarttasks.data.model

import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

enum class Category(val label: String) {
    STUDY("Học tập"),
    LIFE("Cuộc sống")
}

enum class Priority(val label: String) {
    LOW("Thấp"),
    MEDIUM("Vừa"),
    HIGH("Cao")
}

data class SubTask(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val done: Boolean = false
)

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val note: String = "",
    val category: Category,
    val date: LocalDate,
    val time: LocalTime,
    val priority: Priority = Priority.MEDIUM,
    val remindMinutesBefore: Int? = 15,
    val done: Boolean = false,
    val subtasks: List<SubTask> = emptyList()
) {
    val subtaskProgress: Pair<Int, Int>
        get() = subtasks.count { it.done } to subtasks.size
}

enum class NotificationType { UPCOMING, OVERDUE, DONE, REMINDER }

data class AppNotification(
    val id: String = UUID.randomUUID().toString(),
    val type: NotificationType,
    val title: String,
    val message: String,
    val timeLabel: String,
    val read: Boolean = false
)
