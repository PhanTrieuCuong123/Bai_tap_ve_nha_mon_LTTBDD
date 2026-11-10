package com.example.bai_2

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat

private class PermStep(
    val permissions: Array<String>,
    val emoji: String,
    val title: String,
    val message: String,
    val allow: String
)

@Composable
fun PermissionIntroFlow(onFinished: () -> Unit) {
    val context = LocalContext.current

    // Chỉ hỏi những quyền chưa được cấp
    val pending = remember {
        val all = buildList {
            add(
                PermStep(
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                    "📍", "Vị trí", "Cho phép UTH Todo truy cập vị trí của bạn khi đang dùng ứng dụng?", "Cho phép"
                )
            )
            if (Build.VERSION.SDK_INT >= 33) {
                add(
                    PermStep(
                        arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                        "🔔", "Thông báo", "Hãy bật thông báo để nhận cập nhật và nhắc việc.", "Bật"
                    )
                )
            }
            add(
                PermStep(
                    arrayOf(Manifest.permission.CAMERA),
                    "📷", "Máy ảnh", "Chúng tôi cần quyền truy cập máy ảnh để quét mã QR.", "Bật"
                )
            )
        }
        all.filter { s ->
            s.permissions.any {
                ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
            }
        }
    }

    var index by remember { mutableIntStateOf(0) }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { index++ }

    if (index >= pending.size) {
        LaunchedEffect(Unit) { onFinished() }
        return
    }

    val step = pending[index]
    Dialog(onDismissRequest = { index++ }) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(84.dp).clip(CircleShape).background(BlueSoft),
                    contentAlignment = Alignment.Center
                ) { Text(step.emoji, fontSize = 38.sp) }
                Spacer(Modifier.height(16.dp))
                Text(step.title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextMain)
                Spacer(Modifier.height(8.dp))
                Text(step.message, fontSize = 14.sp, color = TextSub, textAlign = TextAlign.Center)
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = { launcher.launch(step.permissions) },
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) { Text(step.allow) }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { index++ },
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) { Text("Để sau") }
            }
        }
    }
}