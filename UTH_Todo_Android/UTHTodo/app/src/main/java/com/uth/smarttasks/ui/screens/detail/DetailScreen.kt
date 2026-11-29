package com.uth.smarttasks.ui.screens.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.uth.smarttasks.data.model.SubTask
import com.uth.smarttasks.ui.components.CategoryChip
import com.uth.smarttasks.ui.theme.*
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    taskId: String,
    onBack: () -> Unit
) {
    val viewModel: DetailViewModel = viewModel(factory = DetailViewModelFactory(taskId))
    val task by viewModel.task.collectAsState()
    var newSubtask by remember { mutableStateOf("") }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showEditTask by remember { mutableStateOf(false) }
    var editingSub by remember { mutableStateOf<SubTask?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Trang chủ", color = BluePrimary, style = MaterialTheme.typography.bodyMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                actions = {
                    if (task != null) {
                        TextButton(onClick = { showEditTask = true }) {
                            Text("Sửa", color = BluePrimary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            )
        }
    ) { padding ->
        val current = task
        if (current == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Công việc không tồn tại hoặc đã bị xoá.", color = TextSecondary)
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Background),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CategoryChip(current.category)
                    Spacer(Modifier.width(8.dp))
                    PriorityChip(current.priority.label)
                }
            }
            item {
                Text(
                    text = current.title,
                    style = MaterialTheme.typography.headlineSmall,
                    textDecoration = if (current.done) TextDecoration.LineThrough else null
                )
            }
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = SurfaceWhite, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        InfoRow(
                            icon = Icons.Filled.CalendarMonth,
                            label = "Hạn chót",
                            value = current.date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ", " +
                                    current.time.format(DateTimeFormatter.ofPattern("HH:mm"))
                        )
                        Spacer(Modifier.height(10.dp))
                        InfoRow(
                            icon = Icons.Filled.NotificationsActive,
                            label = "Nhắc nhở",
                            value = current.remindMinutesBefore?.let { "Trước $it phút" } ?: "Không nhắc"
                        )
                    }
                }
            }
            if (current.note.isNotBlank()) {
                item {
                    Column {
                        Text("Ghi chú", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        Text(current.note, color = TextSecondary)
                    }
                }
            }

            item {
                val (doneSub, totalSub) = current.subtaskProgress
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Việc nhỏ", style = MaterialTheme.typography.titleMedium)
                        if (totalSub > 0) Text("$doneSub/$totalSub", color = TextSecondary)
                    }
                    if (totalSub > 0) {
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { doneSub / totalSub.toFloat() },
                            color = BluePrimary,
                            trackColor = Divider,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                    }
                }
            }

            items(current.subtasks, key = { it.id }) { sub ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.toggleSubtask(sub.id) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (sub.done) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                            contentDescription = null,
                            tint = if (sub.done) SuccessGreen else Color(0xFFC7CBDA)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            sub.title,
                            textDecoration = if (sub.done) TextDecoration.LineThrough else null,
                            color = if (sub.done) TextSecondary else TextPrimary
                        )
                    }
                    IconButton(onClick = { editingSub = sub }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Sửa việc nhỏ", tint = TextSecondary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { viewModel.deleteSubtask(sub.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Xoá việc nhỏ", tint = WarnRed, modifier = Modifier.size(18.dp))
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newSubtask,
                        onValueChange = { newSubtask = it },
                        placeholder = { Text("Thêm việc nhỏ") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = {
                        viewModel.addSubtask(newSubtask)
                        newSubtask = ""
                    }) { Text("Thêm", color = BluePrimary) }
                }
            }

            item {
                Button(
                    onClick = { viewModel.toggleDone() },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (current.done) Color(0xFFE6E8F0) else BluePrimary
                    ),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text(
                        if (current.done) "Đánh dấu chưa xong" else "Đánh dấu hoàn thành",
                        color = if (current.done) TextPrimary else Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            item {
                TextButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = null, tint = WarnRed, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Xoá công việc", color = WarnRed)
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }

        if (showDeleteConfirm) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirm = false },
                title = { Text("Xoá công việc?") },
                text = { Text("Bạn có chắc muốn xoá \"${current.title}\" không? Hành động này không thể hoàn tác.") },
                confirmButton = {
                    TextButton(onClick = {
                        showDeleteConfirm = false
                        viewModel.deleteTask()
                        onBack()
                    }) { Text("Xoá", color = WarnRed) }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirm = false }) { Text("Huỷ") }
                }
            )
        }

        if (showEditTask) {
            EditTextDialog(
                heading = "Sửa công việc",
                labels = listOf("Tên công việc", "Ghi chú"),
                initial = listOf(current.title, current.note),
                onDismiss = { showEditTask = false },
                onSave = { values ->
                    viewModel.editTask(values[0], values[1])
                    showEditTask = false
                }
            )
        }

        editingSub?.let { sub ->
            EditTextDialog(
                heading = "Sửa việc nhỏ",
                labels = listOf("Tên việc nhỏ"),
                initial = listOf(sub.title),
                onDismiss = { editingSub = null },
                onSave = { values ->
                    viewModel.editSubtask(sub.id, values[0])
                    editingSub = null
                }
            )
        }
    }
}

@Composable
private fun EditTextDialog(
    heading: String,
    labels: List<String>,
    initial: List<String>,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    val values = remember { mutableStateListOf(*initial.toTypedArray()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(heading) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                labels.forEachIndexed { i, label ->
                    OutlinedTextField(
                        value = values[i],
                        onValueChange = { values[i] = it },
                        label = { Text(label) },
                        singleLine = i == 0,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(values.toList()) }) { Text("Lưu", color = BluePrimary) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Huỷ") } }
    )
}

@Composable
private fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(label, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
            Text(value, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun PriorityChip(label: String) {
    Surface(shape = RoundedCornerShape(8.dp), color = WarnSoftBg) {
        Text(
            "Ưu tiên $label",
            color = WarnRed,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}