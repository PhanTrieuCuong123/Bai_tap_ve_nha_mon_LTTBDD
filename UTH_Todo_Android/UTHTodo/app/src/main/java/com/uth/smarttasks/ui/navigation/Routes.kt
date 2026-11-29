package com.uth.smarttasks.ui.navigation

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val LIST = "list"
    const val NOTIFICATIONS = "notifications"
    const val PROFILE = "profile"
    const val ADD_TASK = "add_task"
    const val DETAIL = "detail/{taskId}"

    fun detail(taskId: String) = "detail/$taskId"
}
