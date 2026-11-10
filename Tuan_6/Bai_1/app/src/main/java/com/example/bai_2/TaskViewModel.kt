package com.example.bai_2

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

class TaskViewModel(private val repo: TaskRepository = TaskRepository()) : ViewModel() {

    private val _tasks = MutableStateFlow<List<TodoTask>>(emptyList())
    val tasks: StateFlow<List<TodoTask>> = _tasks

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _loadError = MutableStateFlow<String?>(null)
    val loadError: StateFlow<String?> = _loadError

    private val _detail = MutableStateFlow<TodoTask?>(null)
    val detail: StateFlow<TodoTask?> = _detail

    private val _detailLoading = MutableStateFlow(false)
    val detailLoading: StateFlow<Boolean> = _detailLoading

    private val _welcome = MutableStateFlow("")
    val welcome: StateFlow<String> = _welcome

    private val _errors = MutableSharedFlow<String>()
    val errors: SharedFlow<String> = _errors

    private var loadJob: Job? = null

    // id các việc đã bị sửa cục bộ (mock không lưu nên cục bộ mới là nguồn đúng)
    private val edited = mutableSetOf<Int>()

    init {
        viewModelScope.launch { _welcome.value = RemoteConfigHelper.load() }
    }

    // ---------- GET /mock/teach/tasks ----------
    fun start() = load()

    fun load() {
        if (_loading.value) return
        loadJob = viewModelScope.launch {
            _loading.value = true
            _loadError.value = null
            try {
                _tasks.value = repo.getTasks()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _loadError.value = apiErrorMessage(e)
            } finally {
                _loading.value = false
            }
        }
    }

    // Gọi khi đăng xuất
    fun stop() {
        loadJob?.cancel()
        _loading.value = false
        _loadError.value = null
        edited.clear()
        _tasks.value = emptyList()
        _detail.value = null
    }

    // ---------- GET /mock/teach/tasks/{id} ----------
    fun openDetail(id: Int) {
        val local = _tasks.value.find { it.id == id }
        _detail.value = local
        viewModelScope.launch {
            _detailLoading.value = true
            try {
                val remote = repo.getTask(id)
                // Mock trả cùng một mẫu cho mọi id -> chỉ tin remote khi đúng id
                val base = if (remote.id == id) remote else (local ?: remote)
                val cur = _tasks.value.find { it.id == id }
                _detail.value =
                    if (id in edited && cur != null) base.copy(done = cur.done, subtasks = cur.subtasks)
                    else base
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errors.emit("Không tải được chi tiết: ${apiErrorMessage(e)}")
            } finally {
                _detailLoading.value = false
            }
        }
    }

    private fun mutate(id: Int, f: (TodoTask) -> TodoTask) {
        edited.add(id)
        _tasks.update { list -> list.map { if (it.id == id) f(it) else it } }
        _detail.update { d -> if (d?.id == id) f(d) else d }
    }

    // ---------- PATCH /mock/teach/tasks/{id} ----------
    fun toggle(t: TodoTask) {
        val newDone = !t.done
        mutate(t.id) { it.copy(done = newDone) }
        viewModelScope.launch {
            try {
                repo.patch(t.id, TaskPatch(done = newDone))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mutate(t.id) { it.copy(done = t.done) }
                _errors.emit("Không cập nhật được: ${apiErrorMessage(e)}")
            }
        }
    }

    private fun updateSubtasks(taskId: Int, f: (List<SubTask>) -> List<SubTask>) {
        val current = _detail.value?.takeIf { it.id == taskId }
            ?: _tasks.value.find { it.id == taskId } ?: return
        val old = current.subtasks
        val new = f(old)
        mutate(taskId) { it.copy(subtasks = new) }
        viewModelScope.launch {
            try {
                repo.patch(taskId, TaskPatch(subtasks = new))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mutate(taskId) { it.copy(subtasks = old) }
                _errors.emit("Không cập nhật việc nhỏ: ${apiErrorMessage(e)}")
            }
        }
    }

    fun toggleSubtask(taskId: Int, index: Int) = updateSubtasks(taskId) { l ->
        l.mapIndexed { i, s -> if (i == index) s.copy(done = !s.done) else s }
    }

    fun deleteSubtask(taskId: Int, index: Int) = updateSubtasks(taskId) { l ->
        l.filterIndexed { i, _ -> i != index }
    }

    fun addSubtask(taskId: Int, title: String) = updateSubtasks(taskId) { l ->
        l + SubTask(title = title, done = false)
    }

    // ---------- DELETE /mock/teach/tasks/{id} ----------
    fun delete(id: Int, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                repo.delete(id)
                onDone()
                _tasks.update { l -> l.filterNot { it.id == id } }
                _detail.update { d -> if (d?.id == id) null else d }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errors.emit("Không xóa được: ${apiErrorMessage(e)}")
            }
        }
    }

    // Thêm việc mới: chỉ lưu cục bộ (chưa có slide mô tả API tạo mới)
    fun add(title: String, tag: String, time: String) {
        val id = (_tasks.value.maxOfOrNull { it.id } ?: 0) + 1
        val t = TodoTask(
            id = id, title = title,
            category = if (tag == "Cuộc sống") "life" else "study",
            date = LocalDate.now().toString(), time = time, priority = "medium"
        )
        edited.add(id)
        _tasks.update { it + t }
    }
}