package com.uth.smarttasks.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.uth.smarttasks.ui.theme.BluePrimary
import com.uth.smarttasks.ui.theme.TextSecondary

private data class PermissionStep(
    val permission: String,
    val title: String,
    val message: String,
    val allowLabel: String
)

private const val PREFS = "uth_prefs"
private const val KEY_DONE = "permission_flow_done"

/** Lần lượt hiện dialog xin quyền: Vị trí -> Thông báo -> Camera. Mỗi dialog có "Để sau". */
@Composable
fun PermissionOnboarding() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    var finished by remember { mutableStateOf(prefs.getBoolean(KEY_DONE, false)) }
    var step by remember { mutableIntStateOf(0) }

    val steps = remember {
        buildList<PermissionStep> {
            add(PermissionStep(
                Manifest.permission.ACCESS_COARSE_LOCATION,
                "Cho phép truy cập vị trí",
                "UTH Todo dùng vị trí để gợi ý nhắc việc theo nơi bạn đang ở.",
                "Cho phép"
            ))
            if (Build.VERSION.SDK_INT >= 33) {
                add(PermissionStep(
                    Manifest.permission.POST_NOTIFICATIONS,
                    "Bật thông báo",
                    "Nhận nhắc việc khi công việc sắp đến hạn hoặc quá hạn.",
                    "Bật thông báo"
                ))
            }
            add(PermissionStep(
                Manifest.permission.CAMERA,
                "Cho phép dùng camera",
                "Chụp ảnh để đính kèm vào công việc của bạn.",
                "Cho phép"
            ))
        }
    }

    fun isGranted(p: String) =
        ContextCompat.checkSelfPermission(context, p) == PackageManager.PERMISSION_GRANTED

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        step++
    }

    LaunchedEffect(step, finished) {
        if (finished) return@LaunchedEffect
        while (step < steps.size && isGranted(steps[step].permission)) step++
        if (step >= steps.size) {
            prefs.edit().putBoolean(KEY_DONE, true).apply()
            finished = true
        }
    }

    val current = steps.getOrNull(step)
    if (!finished && current != null && !isGranted(current.permission)) {
        AlertDialog(
            onDismissRequest = { step++ },
            title = { Text(current.title) },
            text = { Text(current.message, color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = { launcher.launch(current.permission) }) {
                    Text(current.allowLabel, color = BluePrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { step++ }) { Text("Để sau") }
            }
        )
    }
}