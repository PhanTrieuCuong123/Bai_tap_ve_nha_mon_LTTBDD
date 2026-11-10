package com.example.bai_2

import com.google.gson.annotations.SerializedName
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class SubTask(
    @SerializedName(value = "title", alternate = ["text", "name", "label"])
    val title: String = "",
    val done: Boolean = false
)

/** Khớp JSON của API: id, title, note, category, date, time, priority, remind, done, subtasks */
data class TodoTask(
    val id: Int = 0,
    val title: String = "",
    val note: String? = "",
    val category: String = "study",   // "study" | "life"
    val date: String = "",            // yyyy-MM-dd
    val time: String = "",            // HH:mm
    val priority: String = "medium",  // "high" | "medium" | "low"
    val remind: Boolean = false,
    val done: Boolean = false,
    val subtasks: List<SubTask> = emptyList()
) {
    val isStudy: Boolean get() = category != "life"
    val categoryLabel: String get() = if (isStudy) "Học tập" else "Cuộc sống"

    val priorityLabel: String
        get() = when (priority) {
            "high" -> "Ưu tiên cao"
            "low" -> "Ưu tiên thấp"
            else -> "Ưu tiên vừa"
        }

    private fun dayLabel(): String {
        val d = runCatching { LocalDate.parse(date) }.getOrNull() ?: return ""
        val diff = ChronoUnit.DAYS.between(LocalDate.now(), d)
        return when {
            diff == 0L -> "Hôm nay"
            diff == 1L -> "Ngày mai"
            diff in 2L..7L -> "Tuần này"
            else -> "%02d/%02d".format(d.dayOfMonth, d.monthValue)
        }
    }

    fun whenText(): String = listOf(dayLabel(), time).filter { it.isNotBlank() }.joinToString(", ")
}