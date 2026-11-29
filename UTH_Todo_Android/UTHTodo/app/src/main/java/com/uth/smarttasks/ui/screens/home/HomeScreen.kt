package com.uth.smarttasks.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.House
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.School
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
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.uth.smarttasks.ui.components.LoadStateBanner
import com.uth.smarttasks.ui.components.TaskCard
import com.uth.smarttasks.ui.theme.*

@Composable
fun HomeScreen(
    padding: PaddingValues,
    onOpenTask: (String) -> Unit,
    onSeeAll: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenNotifications: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val progress = if (state.totalCount == 0) 0f else state.doneCount / state.totalCount.toFloat()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .background(Background),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(BlueSoft)
                        .clickable { onOpenProfile() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        state.displayName.take(2).uppercase(),
                        color = BluePrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(state.dateLabel, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Text("Chào ${state.displayName}!", style = MaterialTheme.typography.titleLarge)
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SurfaceWhite)
                        .clickable { onOpenNotifications() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Notifications, contentDescription = "Thông báo", tint = TextSecondary)
                }
            }
        }

        item { LoadStateBanner(state = state.loadState, onRetry = viewModel::retry) }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = BluePrimary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Tiến độ hôm nay", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${state.doneCount}/${state.totalCount} việc",
                            color = Color.White,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (progress >= 1f && state.totalCount > 0) "Tuyệt vời! Bạn đã hoàn thành hết."
                            else state.motivation,
                            color = Color.White.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(56.dp)) {
                        CircularProgressIndicator(
                            progress = { progress },
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.3f),
                            strokeWidth = 5.dp,
                            modifier = Modifier.fillMaxSize()
                        )
                        Text("${(progress * 100).toInt()}%", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.School,
                    bg = StudySoftBg,
                    tint = StudyOrange,
                    title = "Học tập",
                    subtitle = "${state.studyRemaining} việc còn lại"
                )
                StatTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.House,
                    bg = LifeSoftBg,
                    tint = LifeTeal,
                    title = "Cuộc sống",
                    subtitle = "${state.lifeRemaining} việc còn lại"
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Việc hôm nay", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = onSeeAll) { Text("Xem tất cả", color = BluePrimary) }
            }
        }

        if (state.todayTasks.isEmpty()) {
            item {
                Text(
                    "Hôm nay bạn chưa có việc nào. Nhấn nút + để thêm việc mới nhé!",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        items(state.todayTasks, key = { it.id }) { task ->
            TaskCard(
                task = task,
                onClick = { onOpenTask(task.id) },
                onToggleDone = { viewModel.toggleDone(task.id, task.done) }
            )
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun StatTile(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    bg: Color,
    tint: Color,
    title: String,
    subtitle: String
) {
    Surface(shape = RoundedCornerShape(16.dp), color = SurfaceWhite, modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
        }
    }
}