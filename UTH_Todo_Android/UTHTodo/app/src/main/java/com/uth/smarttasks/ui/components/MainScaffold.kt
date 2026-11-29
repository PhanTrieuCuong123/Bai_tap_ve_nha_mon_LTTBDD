package com.uth.smarttasks.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.uth.smarttasks.ui.navigation.Routes
import com.uth.smarttasks.ui.theme.BluePrimary

data class BottomTab(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

val bottomTabs = listOf(
    BottomTab(Routes.HOME, "Trang chủ", Icons.Filled.Home),
    BottomTab(Routes.LIST, "Danh sách", Icons.Filled.List),
    BottomTab(Routes.NOTIFICATIONS, "Thông báo", Icons.Filled.Notifications),
    BottomTab(Routes.PROFILE, "Cài đặt", Icons.Filled.Settings)
)

@Composable
fun MainScaffold(
    currentRoute: String,
    onTabSelected: (String) -> Unit,
    onAddClick: () -> Unit,
    content: @Composable (androidx.compose.foundation.layout.PaddingValues) -> Unit
) {
    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 4.dp) {
                NavigationBarItem(
                    selected = currentRoute == bottomTabs[0].route,
                    onClick = { onTabSelected(bottomTabs[0].route) },
                    icon = { Icon(bottomTabs[0].icon, contentDescription = bottomTabs[0].label) },
                    label = { Text(bottomTabs[0].label) },
                    colors = navColors()
                )
                NavigationBarItem(
                    selected = currentRoute == bottomTabs[1].route,
                    onClick = { onTabSelected(bottomTabs[1].route) },
                    icon = { Icon(bottomTabs[1].icon, contentDescription = bottomTabs[1].label) },
                    label = { Text(bottomTabs[1].label) },
                    colors = navColors()
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onAddClick,
                    icon = {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(BluePrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Thêm việc", tint = Color.White)
                        }
                    },
                    label = null,
                    colors = navColors()
                )
                NavigationBarItem(
                    selected = currentRoute == bottomTabs[2].route,
                    onClick = { onTabSelected(bottomTabs[2].route) },
                    icon = { Icon(bottomTabs[2].icon, contentDescription = bottomTabs[2].label) },
                    label = { Text(bottomTabs[2].label) },
                    colors = navColors()
                )
                NavigationBarItem(
                    selected = currentRoute == bottomTabs[3].route,
                    onClick = { onTabSelected(bottomTabs[3].route) },
                    icon = { Icon(bottomTabs[3].icon, contentDescription = bottomTabs[3].label) },
                    label = { Text(bottomTabs[3].label) },
                    colors = navColors()
                )
            }
        }
    ) { padding -> content(padding) }
}

@Composable
private fun navColors() = androidx.compose.material3.NavigationBarItemDefaults.colors(
    selectedIconColor = BluePrimary,
    selectedTextColor = BluePrimary,
    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
    unselectedIconColor = Color(0xFF9AA0B4),
    unselectedTextColor = Color(0xFF9AA0B4)
)
