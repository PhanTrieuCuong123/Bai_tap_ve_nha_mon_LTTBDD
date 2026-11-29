package com.uth.smarttasks.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.uth.smarttasks.data.repository.LoadState
import com.uth.smarttasks.ui.theme.BluePrimary
import com.uth.smarttasks.ui.theme.TextSecondary
import com.uth.smarttasks.ui.theme.WarnRed
import com.uth.smarttasks.ui.theme.WarnSoftBg

@Composable
fun LoadStateBanner(state: LoadState, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    when (state) {
        LoadState.Loading -> Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp), color = BluePrimary)
            Spacer(Modifier.width(10.dp))
            Text("Đang tải dữ liệu từ API…", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
        }
        is LoadState.Error -> Surface(
            shape = RoundedCornerShape(12.dp),
            color = WarnSoftBg,
            modifier = modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    state.message,
                    color = WarnRed,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onRetry) { Text("Thử lại", color = BluePrimary) }
            }
        }
        LoadState.Success -> Unit
    }
}