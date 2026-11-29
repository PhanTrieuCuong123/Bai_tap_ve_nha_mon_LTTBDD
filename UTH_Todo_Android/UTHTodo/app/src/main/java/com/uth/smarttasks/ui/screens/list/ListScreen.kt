package com.uth.smarttasks.ui.screens.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.uth.smarttasks.ui.components.LoadStateBanner
import com.uth.smarttasks.ui.components.TaskCard
import com.uth.smarttasks.ui.theme.Background
import com.uth.smarttasks.ui.theme.BluePrimary
import com.uth.smarttasks.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(
    padding: PaddingValues,
    onOpenTask: (String) -> Unit,
    viewModel: ListViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val loadState by viewModel.loadState.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .background(Background),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Danh sách", style = MaterialTheme.typography.headlineSmall)
                Text("${state.pendingCount} việc chưa xong", color = TextSecondary)
            }
        }

        item { LoadStateBanner(state = loadState, onRetry = viewModel::retry) }

        item {
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                placeholder = { Text("Tìm công việc") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ListFilter.entries.forEach { f ->
                    FilterChip(
                        selected = state.filter == f,
                        onClick = { viewModel.onFilterChange(f) },
                        label = { Text(f.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BluePrimary,
                            selectedLabelColor = androidx.compose.ui.graphics.Color.White
                        )
                    )
                }
            }
        }

        if (state.pending.isNotEmpty()) {
            item {
                Text("CẦN LÀM", color = TextSecondary, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium)
            }
            items(state.pending, key = { it.id }) { task ->
                TaskCard(task = task, onClick = { onOpenTask(task.id) }, onToggleDone = { viewModel.toggleDone(task.id, task.done) })
            }
        }

        if (state.completed.isNotEmpty()) {
            item {
                Spacer(Modifier.height(4.dp))
                Text("ĐÃ XONG", color = TextSecondary, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium)
            }
            items(state.completed, key = { it.id }) { task ->
                TaskCard(task = task, onClick = { onOpenTask(task.id) }, onToggleDone = { viewModel.toggleDone(task.id, task.done) })
            }
        }

        if (state.pending.isEmpty() && state.completed.isEmpty()) {
            item { Text("Không tìm thấy công việc nào.", color = TextSecondary) }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}