package com.uth.smarttasks.data.firebase

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.util.Log
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.google.firebase.storage.FirebaseStorage
import com.uth.smarttasks.BuildConfig
import com.uth.smarttasks.data.model.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

/** Gom toàn bộ dịch vụ Firebase (BT02) vào một chỗ. */
object FirebaseServices {
    const val CHANNEL_ID = "uth_tasks"
    private const val TAG = "FirebaseServices"
    private const val KEY_HOME_MESSAGE = "home_message"

    private var analytics: FirebaseAnalytics? = null

    private val _homeMessage = MutableStateFlow("Đã hơn nửa chặng, cố lên!")
    val homeMessage: StateFlow<String> = _homeMessage.asStateFlow()

    private val _fcmToken = MutableStateFlow<String?>(null)
    val fcmToken: StateFlow<String?> = _fcmToken.asStateFlow()

    fun init(context: Context) {
        analytics = FirebaseAnalytics.getInstance(context)
        createNotificationChannel(context)
        setupRemoteConfig()
        setupMessaging()
    }

    // ---------- Cloud Messaging ----------
    private fun createNotificationChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID, "Công việc & nhắc việc", NotificationManager.IMPORTANCE_DEFAULT
        )
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun setupMessaging() {
        val fm = FirebaseMessaging.getInstance()
        fm.token.addOnSuccessListener { _fcmToken.value = it }
        fm.subscribeToTopic("all_users")
    }

    fun onNewToken(token: String) {
        _fcmToken.value = token
    }

    // ---------- Remote Config ----------
    private fun setupRemoteConfig() {
        val rc = FirebaseRemoteConfig.getInstance()
        val settings = FirebaseRemoteConfigSettings.Builder()
            .setMinimumFetchIntervalInSeconds(if (BuildConfig.DEBUG) 0L else 3600L)
            .build()
        rc.setConfigSettingsAsync(settings)
        rc.setDefaultsAsync(mapOf<String, Any>(KEY_HOME_MESSAGE to _homeMessage.value))
        rc.fetchAndActivate().addOnCompleteListener {
            val msg = rc.getString(KEY_HOME_MESSAGE)
            if (msg.isNotBlank()) _homeMessage.value = msg
        }
    }

    // ---------- Analytics + Crashlytics ----------
    fun logEvent(name: String, vararg params: Pair<String, String>) {
        val bundle = Bundle()
        params.forEach { (k, v) -> bundle.putString(k, v) }
        analytics?.logEvent(name, bundle)
    }

    fun recordNonFatal(message: String) {
        FirebaseCrashlytics.getInstance().recordException(RuntimeException(message))
    }

    fun onUserChanged(user: FirebaseUser?) {
        analytics?.setUserId(user?.uid)
        FirebaseCrashlytics.getInstance().setUserId(user?.uid ?: "")
        if (user != null && !user.isAnonymous) {
            val data = hashMapOf<String, Any?>(
                "email" to user.email,
                "displayName" to user.displayName,
                "phone" to user.phoneNumber,
                "lastLoginAt" to System.currentTimeMillis()
            )
            FirebaseFirestore.getInstance().collection("users").document(user.uid)
                .set(data, SetOptions.merge())
                .addOnFailureListener { Log.w(TAG, "Lưu hồ sơ Firestore lỗi: ${it.message}") }
        }
    }

    // ---------- Firestore: đồng bộ công việc theo từng user ----------
    private fun tasksCollection() =
        FirebaseAuth.getInstance().currentUser?.let {
            FirebaseFirestore.getInstance().collection("users").document(it.uid).collection("tasks")
        }

    fun syncTask(task: Task) {
        val col = tasksCollection() ?: return
        val data = hashMapOf<String, Any>(
            "title" to task.title,
            "note" to task.note,
            "category" to task.category.name,
            "date" to task.date.toString(),
            "time" to task.time.toString(),
            "priority" to task.priority.name,
            "done" to task.done,
            "subtasks" to task.subtasks.map {
                mapOf("id" to it.id, "title" to it.title, "done" to it.done)
            }
        )
        col.document(task.id).set(data)
            .addOnFailureListener { Log.w(TAG, "Sync Firestore lỗi: ${it.message}") }
    }

    fun deleteSyncedTask(id: String) {
        tasksCollection()?.document(id)?.delete()
    }

    // ---------- Storage: ảnh đại diện ----------
    suspend fun uploadAvatar(uri: Uri): String {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
            ?: error("Bạn cần đăng nhập để đổi ảnh đại diện.")
        val ref = FirebaseStorage.getInstance().reference.child("avatars/$uid.jpg")
        ref.putFile(uri).await()
        return ref.downloadUrl.await().toString()
    }

    suspend fun avatarUrlOrNull(): String? {
        val uid = FirebaseAuth.getInstance().currentUser?.takeIf { !it.isAnonymous }?.uid ?: return null
        return try {
            FirebaseStorage.getInstance().reference.child("avatars/$uid.jpg").downloadUrl.await().toString()
        } catch (e: Exception) {
            null
        }
    }
}