package com.uth.smarttasks.ui.screens.profile

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.uth.smarttasks.ui.theme.*

@Composable
fun ProfileScreen(
    padding: PaddingValues,
    onSignedOut: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.uploadAvatar(uri)
    }

    LaunchedEffect(state.message) {
        state.message?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.consumeMessage()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Hồ sơ", style = MaterialTheme.typography.headlineSmall)

        Surface(shape = RoundedCornerShape(18.dp), color = SurfaceWhite, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(BlueSoft),
                    contentAlignment = Alignment.Center
                ) {
                    if (state.avatarUrl != null) {
                        AsyncImage(
                            model = state.avatarUrl,
                            contentDescription = "Ảnh đại diện",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            state.displayName.take(2).uppercase(),
                            color = BluePrimary,
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                    if (state.isUploading) {
                        CircularProgressIndicator(strokeWidth = 3.dp, modifier = Modifier.size(28.dp), color = BluePrimary)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(state.displayName, style = MaterialTheme.typography.titleLarge)
                if (state.email.isNotBlank()) {
                    Text(state.email, color = TextSecondary, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                }
                if (state.isGoogleLinked) {
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Đã liên kết tài khoản Google", color = SuccessGreen, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatBox(modifier = Modifier.weight(1f), value = "${state.doneCount}", label = "Việc đã xong")
            StatBox(modifier = Modifier.weight(1f), value = "${state.totalCount - state.doneCount}", label = "Đang chờ")
            StatBox(modifier = Modifier.weight(1f), value = "${state.completionRate}%", label = "Hoàn thành")
        }

        Surface(shape = RoundedCornerShape(16.dp), color = SurfaceWhite, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth()) {
                SettingRow(icon = Icons.Filled.PhotoCamera, label = "Đổi ảnh đại diện (Storage)") {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
                HorizontalDivider()
                SettingRow(icon = Icons.Filled.ContentCopy, label = "Sao chép FCM token (Cloud Messaging)") {
                    val token = state.fcmToken
                    if (token != null) {
                        clipboard.setText(AnnotatedString(token))
                        viewModel.showMessage("Đã sao chép FCM token.")
                    } else {
                        viewModel.showMessage("Chưa có FCM token, thử lại sau ít giây.")
                    }
                }
                HorizontalDivider()
                SettingRow(icon = Icons.Filled.BugReport, label = "Gửi lỗi thử nghiệm (Crashlytics)") {
                    viewModel.sendTestCrashReport()
                }
                HorizontalDivider()
                SettingRow(icon = Icons.Filled.Refresh, label = "Tải lại dữ liệu từ API") {
                    viewModel.resetSampleData()
                }
                HorizontalDivider()
                SettingRow(icon = Icons.Filled.Logout, label = "Đăng xuất", danger = true) {
                    viewModel.signOut()
                    onSignedOut()
                }
            }
        }

        Text(
            "UTH SmartTasks · Base on InClassProject",
            color = TextSecondary,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun StatBox(modifier: Modifier = Modifier, value: String, label: String) {
    Surface(shape = RoundedCornerShape(14.dp), color = SurfaceWhite, modifier = modifier) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge, color = BluePrimary)
            Text(label, color = TextSecondary, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun SettingRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    danger: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = if (danger) WarnRed else BluePrimary)
        Spacer(Modifier.width(12.dp))
        Text(label, color = if (danger) WarnRed else TextPrimary, modifier = Modifier.weight(1f))
    }
}