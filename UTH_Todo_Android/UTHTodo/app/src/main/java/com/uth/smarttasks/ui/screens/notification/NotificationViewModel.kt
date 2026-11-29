package com.uth.smarttasks.ui.screens.notification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uth.smarttasks.data.model.AppNotification
import com.uth.smarttasks.data.model.NotificationType
import com.uth.smarttasks.data.model.Task
import com.uth.smarttasks.data.repository.TaskRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * Danh sách thông báo được tạo trong ViewModel (từ công việc, nếu không có thì dùng mẫu).
 * Sau 10 giây danh sách về rỗng -> màn hình hiển thị emptyView (theo slide Thực hành 1).
 */
class NotificationViewModel : ViewModel() {

    private val readIds = MutableStateFlow<Set<String>>(emptySet())
    private val expired = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            delay(10_000)
            expired.value = true
        }
    }

    val notifications: StateFlow<List<AppNotification>> = combine(
        TaskRepository.tasks, readIds, expired
    ) { tasks, read, isExpired ->
        if (isExpired) emptyList()
        else buildNotifications(tasks).ifEmpty { demoNotifications() }
            .map { it.copy(read = it.id in read) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun markAllRead() {
        val all = notifications.value.map { it.id }.toSet()
        readIds.update { it + all }
    }

    private fun demoNotifications() = listOf(
        AppNotification(id = "demo_upcoming", type = NotificationType.UPCOMING, title = "Sắp đến hạn",
            message = "Ôn chương 3 – Cấu trúc dữ liệu lúc 14:00.", timeLabel = "13:45"),
        AppNotification(id = "demo_overdue", type = NotificationType.OVERDUE, title = "Đã quá hạn",
            message = "Bài đọc tham khảo môn Mạng máy tính chưa xong.", timeLabel = "10:10"),
        AppNotification(id = "demo_done", type = NotificationType.DONE, title = "Làm tốt lắm!",
            message = "Bạn đã xong 2 việc trong sáng nay.", timeLabel = "11:30"),
        AppNotification(id = "demo_remind", type = NotificationType.REMINDER, title = "Nhắc việc",
            message = "Họp nhóm đồ án trong tuần này.", timeLabel = "Hôm qua")
    )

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