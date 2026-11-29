package com.uth.smarttasks.data.repository

import com.uth.smarttasks.data.model.Category
import com.uth.smarttasks.data.model.Priority
import com.uth.smarttasks.data.model.SubTask
import com.uth.smarttasks.data.model.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.LocalTime

/**
 * Nguồn dữ liệu DUY NHẤT cho toàn bộ app (giống 1 "API mock" dùng chung).
 * Mọi màn hình (Trang chủ, Danh sách, Chi tiết, Thêm mới, Thông báo) đều
 * đọc / ghi qua đây nên dữ liệu luôn đồng bộ real-time giữa các màn hình.
 *
 * Trong thực tế đây là nơi bạn thay bằng Firestore / Room, logic ViewModel
 * ở các màn hình sẽ không cần đổi gì.
 */
object TaskRepository {

    private val today = LocalDate.now()

    private val _tasks = MutableStateFlow(sampleTasks())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    private fun sampleTasks(): List<Task> = listOf(
        Task(
            title = "Tập thể dục 30 phút",
            category = Category.LIFE,
            date = today,
            time = LocalTime.of(6, 30),
            priority = Priority.MEDIUM,
            done = true
        ),
        Task(
            title = "Nộp bài tập Lập trình di động",
            note = "Nộp file .zip lên hệ thống của trường. Nhớ kèm ảnh chụp màn hình app.",
            category = Category.STUDY,
            date = today,
            time = LocalTime.of(9, 0),
            priority = Priority.HIGH,
            done = true,
            subtasks = listOf(
                SubTask(title = "Hoàn thiện màn hình đăng nhập", done = true),
                SubTask(title = "Chụp ảnh màn hình app"),
                SubTask(title = "Nén file và nộp bài")
            )
        ),
        Task(
            title = "Ôn chương 3 – Cấu trúc dữ liệu",
            note = "Tập trung phần cây nhị phân và bảng băm.",
            category = Category.STUDY,
            date = today,
            time = LocalTime.of(14, 0),
            priority = Priority.HIGH,
            remindMinutesBefore = 15,
            done = false,
            subtasks = listOf(
                SubTask(title = "Đọc lại slide bài giảng", done = true),
                SubTask(title = "Làm 10 bài tập cuối chương")
            )
        ),
        Task(
            title = "Đi chợ mua đồ cho tuần",
            category = Category.LIFE,
            date = today,
            time = LocalTime.of(17, 30),
            priority = Priority.LOW,
            done = false
        ),
        Task(
            title = "Gọi điện về nhà",
            category = Category.LIFE,
            date = today.plusDays(1),
            time = LocalTime.of(21, 0),
            priority = Priority.LOW,
            done = false
        ),
        Task(
            title = "Họp nhóm đồ án",
            category = Category.STUDY,
            date = today.plusDays(6),
            time = LocalTime.of(20, 0),
            priority = Priority.HIGH,
            done = false
        )
    )

    fun getById(id: String): Task? = _tasks.value.firstOrNull { it.id == id }

    fun add(task: Task) {
        _tasks.update { it + task }
    }

    fun update(task: Task) {
        _tasks.update { list -> list.map { if (it.id == task.id) task else it } }
    }

    fun delete(id: String) {
        _tasks.update { list -> list.filterNot { it.id == id } }
    }

    fun setDone(id: String, done: Boolean) {
        _tasks.update { list ->
            list.map { if (it.id == id) it.copy(done = done) else it }
        }
    }

    fun toggleSubtask(taskId: String, subtaskId: String) {
        _tasks.update { list ->
            list.map { task ->
                if (task.id != taskId) return@map task
                task.copy(
                    subtasks = task.subtasks.map {
                        if (it.id == subtaskId) it.copy(done = !it.done) else it
                    }
                )
            }
        }
    }

    fun resetSampleData() {
        _tasks.value = sampleTasks()
    }
}
