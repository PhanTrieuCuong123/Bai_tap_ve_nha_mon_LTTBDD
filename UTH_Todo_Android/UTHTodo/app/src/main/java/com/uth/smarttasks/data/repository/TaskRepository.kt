package com.uth.smarttasks.data.repository

import android.util.Log
import com.uth.smarttasks.data.firebase.FirebaseServices
import com.uth.smarttasks.data.model.Category
import com.uth.smarttasks.data.model.Priority
import com.uth.smarttasks.data.model.SubTask
import com.uth.smarttasks.data.model.Task
import com.uth.smarttasks.data.remote.ApiException
import com.uth.smarttasks.data.remote.MockApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import java.util.concurrent.ConcurrentHashMap

sealed class LoadState {
    data object Loading : LoadState()
    data object Success : LoadState()
    data class Error(val message: String) : LoadState()
}

/**
 * Nguồn dữ liệu duy nhất: tải từ mock API, ghi local ngay (optimistic),
 * đồng thời gửi API + đồng bộ Firestore. Mock API không lưu dữ liệu thật
 * nên KHÔNG ghi đè dữ liệu local bằng response của POST/PATCH.
 */
object TaskRepository {
    private const val TAG = "TaskRepository"

    /** Mock API trả ngày cố định (2026-10-20) -> dời về hôm nay để Trang chủ có dữ liệu. */
    private const val REBASE_DEMO_DATES = true

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val dirty: MutableSet<String> = ConcurrentHashMap.newKeySet()
    private var dateShift = 0L

    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    private val _loadState = MutableStateFlow<LoadState>(LoadState.Loading)
    val loadState: StateFlow<LoadState> = _loadState.asStateFlow()

    // ---------- Đọc từ API ----------
    fun refresh() {
        _loadState.value = LoadState.Loading
        scope.launch {
            try {
                val remote = MockApi.getTasks()
                dateShift = if (REBASE_DEMO_DATES && remote.isNotEmpty()) {
                    ChronoUnit.DAYS.between(remote.minOf { it.date }, LocalDate.now())
                } else 0L
                _tasks.value = remote.map { it.copy(date = it.date.plusDays(dateShift)) }
                _loadState.value = LoadState.Success
            } catch (e: Exception) {
                if (_tasks.value.isEmpty()) _tasks.value = sampleTasks()
                _loadState.value = LoadState.Error(describe(e) + " Đang dùng dữ liệu mẫu.")
            }
        }
    }

    /** GET /tasks/{id} khi mở màn Chi tiết (không ghi đè việc đã sửa local). */
    fun fetchDetail(id: String) {
        scope.launch {
            try {
                val remote = MockApi.getTask(id)
                if (remote.id == id && id !in dirty) {
                    val fixed = remote.copy(date = remote.date.plusDays(dateShift))
                    _tasks.update { list -> list.map { if (it.id == id) fixed else it } }
                }
            } catch (e: Exception) {
                Log.w(TAG, "GET detail lỗi: ${e.message}")
            }
        }
    }

    private fun describe(e: Exception): String = when {
        e is ApiException && (e.code == 401 || e.code == 403) ->
            "API từ chối truy cập (HTTP ${e.code}). Kiểm tra MOCK_API_TOKEN trong local.properties."
        e is ApiException -> "API trả lỗi (HTTP ${e.code})."
        e is IOException -> "Không kết nối được tới API."
        else -> "Không đọc được dữ liệu API (${e.message})."
    }

    fun getById(id: String): Task? = _tasks.value.firstOrNull { it.id == id }

    // ---------- Ghi ----------
    fun add(task: Task) {
        _tasks.update { it + task }
        FirebaseServices.syncTask(task)
        FirebaseServices.logEvent("task_add", "category" to task.category.name)
        background("POST") { MockApi.createTask(task) }
    }

    fun update(task: Task) {
        dirty += task.id
        _tasks.update { list -> list.map { if (it.id == task.id) task else it } }
        FirebaseServices.syncTask(task)
        background("PATCH") { MockApi.updateTask(task) }
    }

    fun delete(id: String) {
        _tasks.update { list -> list.filterNot { it.id == id } }
        FirebaseServices.deleteSyncedTask(id)
        FirebaseServices.logEvent("task_delete")
        background("DELETE") { MockApi.deleteTask(id) }
    }

    fun setDone(id: String, done: Boolean) {
        val task = getById(id) ?: return
        if (done) FirebaseServices.logEvent("task_complete", "category" to task.category.name)
        update(task.copy(done = done))
    }

    fun toggleSubtask(taskId: String, subtaskId: String) {
        val task = getById(taskId) ?: return
        update(task.copy(subtasks = task.subtasks.map {
            if (it.id == subtaskId) it.copy(done = !it.done) else it
        }))
    }

    fun resetSampleData() {
        dirty.clear()
        refresh()
    }

    private fun background(what: String, block: suspend () -> Unit) {
        scope.launch {
            try {
                block()
            } catch (e: Exception) {
                Log.w(TAG, "$what thất bại: ${e.message}")
            }
        }
    }

    // ---------- Dữ liệu mẫu dự phòng khi API lỗi ----------
    private fun sampleTasks(): List<Task> {
        val today = LocalDate.now()
        return listOf(
            Task(
                id = "1", title = "Nộp bài tập Lập trình di động",
                note = "Nộp file .zip lên hệ thống của trường. Nhớ kèm ảnh chụp màn hình app.",
                category = Category.STUDY, date = today, time = LocalTime.of(9, 0),
                priority = Priority.HIGH, done = true,
                subtasks = listOf(
                    SubTask(id = "1", title = "Hoàn thiện màn hình đăng nhập", done = true),
                    SubTask(id = "2", title = "Chụp ảnh màn hình app"),
                    SubTask(id = "3", title = "Nén file và nộp bài")
                )
            ),
            Task(
                id = "2", title = "Ôn chương 3 – Cấu trúc dữ liệu",
                note = "Tập trung phần cây nhị phân và bảng băm.",
                category = Category.STUDY, date = today, time = LocalTime.of(14, 0),
                priority = Priority.HIGH,
                subtasks = listOf(
                    SubTask(id = "1", title = "Đọc lại slide bài giảng", done = true),
                    SubTask(id = "2", title = "Làm 10 bài tập cuối chương")
                )
            ),
            Task(
                id = "3", title = "Đi chợ mua đồ cho tuần",
                category = Category.LIFE, date = today, time = LocalTime.of(17, 30),
                priority = Priority.LOW
            ),
            Task(
                id = "4", title = "Tập thể dục 30 phút",
                category = Category.LIFE, date = today, time = LocalTime.of(6, 30), done = true
            ),
            Task(
                id = "5", title = "Gọi điện về nhà",
                category = Category.LIFE, date = today.plusDays(1), time = LocalTime.of(21, 0),
                priority = Priority.LOW
            ),
            Task(
                id = "6", title = "Họp nhóm đồ án",
                category = Category.STUDY, date = today.plusDays(6), time = LocalTime.of(20, 0),
                priority = Priority.HIGH
            )
        )
    }
}