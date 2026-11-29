package com.uth.smarttasks

import android.app.Application
import com.uth.smarttasks.data.firebase.FirebaseServices
import com.uth.smarttasks.data.repository.TaskRepository

class UthApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseServices.init(this)
        TaskRepository.refresh()
    }
}