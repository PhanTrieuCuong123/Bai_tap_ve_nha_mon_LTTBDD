package com.uth.smarttasks.data.remote

import com.uth.smarttasks.BuildConfig
import com.uth.smarttasks.data.model.Category
import com.uth.smarttasks.data.model.Priority
import com.uth.smarttasks.data.model.SubTask
import com.uth.smarttasks.data.model.Task
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.UUID
import java.util.concurrent.TimeUnit

class ApiException(message: String, val code: Int) : Exception(message)

/** Gọi mock API trong slide: https://share.tryapps.store/mock/teach/tasks */
object MockApi {
    private const val BASE = "https://share.tryapps.store/mock/teach/tasks"
    private val JSON_TYPE = "application/json; charset=utf-8".toMediaType()

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun getTasks(): List<Task> = withContext(Dispatchers.IO) {
        val arr = JSONArray(call("GET", BASE))
        (0 until arr.length()).map { parseTask(arr.getJSONObject(it)) }
    }

    suspend fun getTask(id: String): Task = withContext(Dispatchers.IO) {
        parseTask(JSONObject(call("GET", "$BASE/$id")))
    }

    suspend fun createTask(task: Task) {
        withContext(Dispatchers.IO) { call("POST", BASE, toJson(task)) }
    }

    suspend fun updateTask(task: Task) {
        withContext(Dispatchers.IO) { call("PATCH", "$BASE/${task.id}", toJson(task)) }
    }

    suspend fun deleteTask(id: String) {
        withContext(Dispatchers.IO) { call("DELETE", "$BASE/$id") }
    }

    private fun call(method: String, url: String, json: String? = null): String {
        val builder = Request.Builder().url(url).header("Accept", "application/json")
        if (BuildConfig.MOCK_API_TOKEN.isNotBlank()) {
            builder.header("Authorization", "Bearer ${BuildConfig.MOCK_API_TOKEN}")
        }
        val body = (json ?: "{}").toRequestBody(JSON_TYPE)
        when (method) {
            "POST" -> builder.post(body)
            "PATCH" -> builder.patch(body)
            "DELETE" -> builder.delete()
            else -> builder.get()
        }
        return client.newCall(builder.build()).execute().use { resp ->
            val text = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) throw ApiException("HTTP ${resp.code}", resp.code)
            text
        }
    }

    private fun parseTime(raw: String): LocalTime = try {
        val p = raw.split(":")
        LocalTime.of(p[0].trim().toInt(), p[1].trim().toInt())
    } catch (e: Exception) {
        LocalTime.of(9, 0)
    }

    private fun parseTask(o: JSONObject): Task {
        val subs = o.optJSONArray("subtasks")
        val subtasks = if (subs == null) emptyList() else (0 until subs.length()).map { i ->
            val s = subs.getJSONObject(i)
            SubTask(
                id = s.opt("id")?.toString() ?: UUID.randomUUID().toString(),
                title = s.optString("title"),
                done = s.optBoolean("done", false)
            )
        }
        return Task(
            id = o.opt("id")?.toString() ?: UUID.randomUUID().toString(),
            title = o.optString("title"),
            note = o.optString("note"),
            category = if (o.optString("category").equals("life", true)) Category.LIFE else Category.STUDY,
            date = try { LocalDate.parse(o.optString("date")) } catch (e: Exception) { LocalDate.now() },
            time = parseTime(o.optString("time")),
            priority = when (o.optString("priority").lowercase()) {
                "high" -> Priority.HIGH
                "low" -> Priority.LOW
                else -> Priority.MEDIUM
            },
            remindMinutesBefore = if (o.optBoolean("remind", false)) 15 else null,
            done = o.optBoolean("done", false),
            subtasks = subtasks
        )
    }

    private fun toJson(t: Task): String = JSONObject().apply {
        put("title", t.title)
        put("note", t.note)
        put("category", t.category.name.lowercase())
        put("date", t.date.toString())
        put("time", t.time.format(DateTimeFormatter.ofPattern("HH:mm")))
        put("priority", t.priority.name.lowercase())
        put("remind", t.remindMinutesBefore != null)
        put("done", t.done)
        put("subtasks", JSONArray().apply {
            t.subtasks.forEach { s ->
                put(JSONObject().put("id", s.id).put("title", s.title).put("done", s.done))
            }
        })
    }.toString()
}