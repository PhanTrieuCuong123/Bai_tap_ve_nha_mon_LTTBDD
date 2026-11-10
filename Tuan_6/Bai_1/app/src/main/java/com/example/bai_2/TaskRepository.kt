package com.example.bai_2

import retrofit2.HttpException
import java.io.IOException

class TaskRepository(private val api: TaskApi = ApiClient.api) {

    suspend fun getTasks(): List<TodoTask> = api.getTasks()

    suspend fun getTask(id: Int): TodoTask = api.getTask(id)

    suspend fun patch(id: Int, body: TaskPatch) {
        val r = api.patchTask(id, body)
        if (!r.isSuccessful) throw HttpException(r)
    }

    suspend fun delete(id: Int) {
        val r = api.deleteTask(id)
        if (!r.isSuccessful) throw HttpException(r)
    }
}

fun apiErrorMessage(e: Throwable): String = when (e) {
    is HttpException -> when (e.code()) {
        401, 403 -> "Token không hợp lệ (HTTP ${e.code()}). Kiểm tra MOCK_API_TOKEN trong local.properties."
        404 -> "Không tìm thấy dữ liệu (HTTP 404)."
        else -> "Server báo lỗi (HTTP ${e.code()}). Thử lại sau."
    }
    is IOException -> "Không kết nối được tới server. Kiểm tra mạng."
    else -> e.localizedMessage ?: "Lỗi không xác định"
}