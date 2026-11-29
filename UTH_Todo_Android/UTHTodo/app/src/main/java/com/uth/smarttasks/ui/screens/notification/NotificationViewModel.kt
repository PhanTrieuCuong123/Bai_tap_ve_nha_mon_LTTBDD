package com.uth.smarttasks.ui.screens.notification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uth.smarttasks.data.model.AppNotification
import com.uth.smarttasks.data.model.NotificationType
import com.uth.smarttasks.data.model.Task
import com.uth.smarttasks.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * Thông báo được SINH RA từ chính danh sách công việc (TaskRepository),
 * không phải dữ liệu tĩnh — nên khi bạn thêm / tick xong / xoá việc ở
 * màn Trang chủ hay Danh sách, màn Thông báo tự cập nhật theo.
 */
class NotificationViewModel : ViewModel() {

    private val readIds = MutableStateFlow<Set<String>>(emptySet())

    val notifications: StateFlow<List<AppNotification>> = combine(
        TaskRepository.tasks, readIds
    ) { tasks, read ->
        buildNotifications(tasks).map { it.copy(read = it.id in read) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun markAllRead() {
        val all = notifications.value.map { it.id }.toSet()
        readIds.update { it + all }
    }

    private fun buildNotifications(tasks: List<Task>): List<AppNotification> {
        val now = LocalDateTime.now()
        val today = LocalDate.now()
        val result = mutableListOf<AppNotification>()

        tasks.forEach { task ->
            val dueAt = LocalDateTime.of(task.date, task.time)
            when {
                task.done -> Unit
                dueAt.isBefore(now) -> result += AppNotification(
                    id = "overdue_${task.id}",
                    type = NotificationType.OVERDUE,
                    title = "Đã quá hạn",
                    message = "${task.title} chưa hoàn thành.",
                    timeLabel = relativeLabel(dueAt, now)
                )
                dueAt.isBefore(now.plusHours(6)) -> result += AppNotification(
                    id = "upcoming_${task.id}",
                    type = NotificationType.UPCOMING,
                    title = "Sắp đến hạn",
                    message = "${task.title} lúc ${task.time.format(DateTimeFormatter.ofPattern("HH:mm"))}.",
                    timeLabel = relativeLabel(dueAt, now)
                )
            }
            if (task.remindMinutesBefore != null && !task.done) {
                val remindAt = dueAt.minusMinutes(task.remindMinutesBefore.toLong())
                if (remindAt.isAfter(now) && remindAt.isBefore(now.plusHours(1))) {
                    result += AppNotification(
                        id = "remind_${task.id}",
                        type = NotificationType.REMINDER,
                        title = "Nhắc việc",
                        message = "${task.title} sắp tới trong ${task.remindMinutesBefore} phút nữa.",
                        timeLabel = "Sắp tới"
                    )
                }
            }
        }

        val doneToday = tasks.count { it.done && it.date == today }
        if (doneToday > 0) {
            result += AppNotification(
                id = "done_today",
                type = NotificationType.DONE,
                title = "Làm tốt lắm!",
                message = "Bạn đã xong $doneToday việc trong hôm nay.",
                timeLabel = "Hôm nay"
            )
        }

        return result
    }

    private fun relativeLabel(target: LocalDateTime, now: LocalDateTime): String {
        val minutes = ChronoUnit.MINUTES.between(target, now)
        return when {
            minutes in 0..59 -> "$minutes phút trước"
            target.toLocalDate() == now.toLocalDate() -> target.format(DateTimeFormatter.ofPattern("HH:mm"))
            target.toLocalDate() == now.toLocalDate().minusDays(1) -> "Hôm qua"
            else -> target.format(DateTimeFormatter.ofPattern("dd/MM"))
        }
    }
}
