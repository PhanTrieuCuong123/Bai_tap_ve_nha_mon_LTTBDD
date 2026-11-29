package com.uth.smarttasks.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.uth.smarttasks.ui.theme.*

@Composable
fun ProfileScreen(
    padding: PaddingValues,
    onSignedOut: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .background(Background)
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
                    Text(
                        state.displayName.take(2).uppercase(),
                        color = BluePrimary,
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(state.displayName, style = MaterialTheme.typography.titleLarge)
                if (state.email.isNotBlank()) {
                    Text(state.email, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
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
            StatBox(modifier = Modifier.weight(1f), value = "${state.totalCount}", label = "Đang chờ")
            StatBox(modifier = Modifier.weight(1f), value = "${state.completionRate}%", label = "Hoàn thành")
        }

        Surface(shape = RoundedCornerShape(16.dp), color = SurfaceWhite, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth()) {
                SettingRow(icon = Icons.Filled.Refresh, label = "Đặt lại dữ liệu mẫu") {
                    viewModel.resetSampleData()
                }
                HorizontalDivider()
                SettingRow(icon = Icons.Filled.Logout, label = "Đăng xuất", danger = true) {
                    viewModel.signOut()
                    onSignedOut()
                }
            }
        }

        Spacer(Modifier.weight(1f))
        Text(
            "UTH SmartTasks · Base on InClassProject",
            color = TextSecondary,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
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
