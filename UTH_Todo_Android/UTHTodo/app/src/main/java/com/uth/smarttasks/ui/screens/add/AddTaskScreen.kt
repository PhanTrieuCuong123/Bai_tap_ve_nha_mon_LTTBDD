package com.uth.smarttasks.ui.screens.add

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.uth.smarttasks.data.model.Category
import com.uth.smarttasks.data.model.Priority
import com.uth.smarttasks.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(
    onCancel: () -> Unit,
    onSaved: () -> Unit,
    viewModel: AddTaskViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var showTimePicker by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.saved) {
        if (state.saved) {
            viewModel.consumeSaved()
            onSaved()
        }
    }
    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Việc mới") },
                navigationIcon = {
                    TextButton(onClick = onCancel) { Text("Huỷ", color = BluePrimary) }
                },
                actions = {
                    TextButton(onClick = { viewModel.save() }, enabled = state.canSave) {
                        Text("Lưu", color = if (state.canSave) BluePrimary else TextSecondary, fontWeight = FontWeight.SemiBold)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Background)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Surface(shape = RoundedCornerShape(16.dp), color = SurfaceWhite, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Tên công việc", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        value = state.title,
                        onValueChange = viewModel::onTitleChange,
                        placeholder = { Text("Ví dụ: Ôn chương 4 – Giải thuật") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    HorizontalDivider()
                    Spacer(Modifier.height(8.dp))
                    Text("Ghi chú", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        value = state.note,
                        onValueChange = viewModel::onNoteChange,
                        placeholder = { Text("Thêm ghi chú (không bắt buộc)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            SectionLabel("Nhóm")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SelectableTile(
                    label = Category.STUDY.label,
                    selected = state.category == Category.STUDY,
                    modifier = Modifier.weight(1f)
                ) { viewModel.onCategoryChange(Category.STUDY) }
                SelectableTile(
                    label = Category.LIFE.label,
                    selected = state.category == Category.LIFE,
                    modifier = Modifier.weight(1f)
                ) { viewModel.onCategoryChange(Category.LIFE) }
            }

            SectionLabel("Ngày")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DateOption.entries.forEach { opt ->
                    SelectableTile(
                        label = opt.label,
                        selected = state.dateOption == opt,
                        modifier = Modifier.weight(1f)
                    ) { viewModel.onDateOptionChange(opt) }
                }
            }

            Surface(shape = RoundedCornerShape(16.dp), color = SurfaceWhite, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickableNoRipple { showTimePicker = true }
                    ) {
                        Icon(Icons.Filled.AccessTime, contentDescription = null, tint = BluePrimary)
                        Spacer(Modifier.width(10.dp))
                        Text("Giờ", modifier = Modifier.weight(1f))
                        Surface(shape = RoundedCornerShape(10.dp), color = BlueSoft) {
                            Text(
                                "%02d:%02d".format(state.timeHour, state.timeMinute),
                                color = BluePrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = BluePrimary)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Nhắc tôi")
                            Text("Trước 15 phút", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                        }
                        Switch(
                            checked = state.remindEnabled,
                            onCheckedChange = viewModel::onRemindToggle,
                            colors = SwitchDefaults.colors(checkedTrackColor = BluePrimary)
                        )
                    }
                }
            }

            SectionLabel("Mức ưu tiên")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Priority.entries.forEach { p ->
                    SelectableTile(
                        label = p.label,
                        selected = state.priority == p,
                        modifier = Modifier.weight(1f)
                    ) { viewModel.onPriorityChange(p) }
                }
            }

            Button(
                onClick = { viewModel.save() },
                enabled = state.canSave,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("Lưu công việc", fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = state.timeHour,
            initialMinute = state.timeMinute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.onTimeChange(timePickerState.hour, timePickerState.minute)
                    showTimePicker = false
                }) { Text("Chọn") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Huỷ") }
            },
            text = { TimePicker(state = timePickerState) }
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
}

@Composable
private fun SelectableTile(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) BlueSoft else SurfaceWhite,
        border = if (selected) androidx.compose.foundation.BorderStroke(1.dp, BluePrimary) else null,
        modifier = modifier.clickableNoRipple(onClick)
    ) {
        Text(
            label,
            color = if (selected) BluePrimary else TextPrimary,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        )
    }
}

@Composable
private fun Modifier.clickableNoRipple(onClick: () -> Unit): Modifier {
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    return this.then(
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
    )
}
