package com.example.bai_2

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Red = Color(0xFFD64545)
private val RedSoft = Color(0xFFFFE3E3)

// ====================== THÀNH PHẦN DÙNG CHUNG ======================

@Composable
private fun StatusBlock(loading: Boolean, error: String?, hasData: Boolean, onRetry: () -> Unit) {
    if (loading && !hasData) {
        Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }
    if (error != null) {
        Surface(
            color = RedSoft, shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            Column(Modifier.padding(14.dp)) {
                Text(error, color = Red, fontSize = 13.sp)
                TextButton(onClick = onRetry) { Text("Thử lại", color = Blue) }
            }
        }
    }
}

@Composable
private fun TaskRow(t: TodoTask, showUrgent: Boolean, onOpen: () -> Unit, onToggle: () -> Unit) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth().clickable { onOpen() }
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(28.dp).clip(CircleShape).clickable { onToggle() },
                contentAlignment = Alignment.Center
            ) {
                if (t.done) {
                    Box(
                        Modifier.size(24.dp).clip(CircleShape).background(Blue),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(15.dp)) }
                } else {
                    Box(Modifier.size(24.dp).border(2.dp, Color(0xFFD9DCEA), CircleShape))
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    t.title, fontSize = 14.sp, fontWeight = FontWeight.Medium,
                    color = if (t.done) TextSub else TextMain,
                    textDecoration = if (t.done) TextDecoration.LineThrough else null
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val (bg, fg) = if (t.isStudy) BlueSoft to Blue else Orange to OrangeText
                    Surface(color = bg, shape = RoundedCornerShape(6.dp)) {
                        Text(
                            t.categoryLabel, color = fg, fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(t.whenText(), fontSize = 12.sp, color = TextSub)
                }
            }
            if (showUrgent && t.priority == "high" && !t.done) {
                Surface(color = RedSoft, shape = RoundedCornerShape(6.dp)) {
                    Text(
                        "Gấp", color = Red, fontSize = 11.sp, fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            } else {
                Text("›", color = TextSub, fontSize = 20.sp)
            }
        }
    }
}

@Composable
fun BottomBar(
    current: String,
    onHome: () -> Unit,
    onList: () -> Unit,
    onAdd: () -> Unit,
    onSettings: () -> Unit
) {
    Surface(color = Color.White, shadowElevation = 8.dp) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            NavItem("Trang chủ", Icons.Default.Home, current == "home", onHome)
            NavItem("Danh sách", Icons.Default.Menu, current == "list", onList)
            FloatingActionButton(
                onClick = onAdd,
                containerColor = Blue, contentColor = Color.White,
                shape = CircleShape, modifier = Modifier.size(52.dp)
            ) { Icon(Icons.Default.Add, null) }
            NavItem("Thông báo", Icons.Default.Notifications, false) {}
            NavItem("Cài đặt", Icons.Default.Settings, false, onSettings)
        }
    }
}

@Composable
private fun NavItem(label: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    val c = if (selected) Blue else TextSub
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }.padding(horizontal = 6.dp)
    ) {
        Icon(icon, null, tint = c, modifier = Modifier.size(22.dp))
        Text(label, fontSize = 10.sp, color = c)
    }
}

@Composable
fun AddTaskDialog(onDismiss: () -> Unit, onConfirm: (String, String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("09:00") }
    var tag by remember { mutableStateOf("Học tập") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Thêm việc mới") },
        text = {
            Column {
                OutlinedTextField(
                    value = title, onValueChange = { title = it },
                    label = { Text("Tên công việc") }, singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = time, onValueChange = { time = it },
                    label = { Text("Giờ (ví dụ 14:00)") }, singleLine = true
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = tag == "Học tập", onClick = { tag = "Học tập" }, label = { Text("Học tập") })
                    FilterChip(selected = tag == "Cuộc sống", onClick = { tag = "Cuộc sống" }, label = { Text("Cuộc sống") })
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (title.isNotBlank()) onConfirm(title.trim(), tag, time.trim()) },
                enabled = title.isNotBlank()
            ) { Text("Thêm") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } }
    )
}

// ====================== TRANG CHỦ ======================
@Composable
fun HomeScreen(
    vm: AuthViewModel,
    tasks: List<TodoTask>,
    loading: Boolean,
    error: String?,
    welcome: String,
    photoUrl: String?,
    onRetry: () -> Unit,
    onProfile: () -> Unit,
    onOpenList: () -> Unit,
    onOpenTask: (Int) -> Unit,
    onToggle: (TodoTask) -> Unit
) {
    val user by vm.user.collectAsState()
    val name = user?.displayName?.takeIf { it.isNotBlank() } ?: "bạn"
    val dateText = remember {
        SimpleDateFormat("EEEE, d 'tháng' M", Locale("vi")).format(Date())
            .replaceFirstChar { it.uppercase() }
    }

    val doneCount = tasks.count { it.done }
    val progress = if (tasks.isEmpty()) 0f else doneCount.toFloat() / tasks.size
    val studyLeft = tasks.count { it.isStudy && !it.done }
    val lifeLeft = tasks.count { !it.isStudy && !it.done }

    Column(
        Modifier.fillMaxSize().background(Bg)
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(name = name, size = 44, photoUrl = photoUrl, onClick = onProfile)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(dateText, fontSize = 12.sp, color = TextSub)
                Text("Chào $name!", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextMain)
            }
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(Color.White),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Default.Notifications, null, tint = TextSub, modifier = Modifier.size(20.dp)) }
        }

        // Lời chào lấy từ Remote Config
        if (welcome.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Surface(color = BlueSoft, shape = RoundedCornerShape(10.dp)) {
                Text(welcome, color = Blue, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
            }
        }

        Spacer(Modifier.height(16.dp))
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Blue),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Tiến độ hôm nay", fontSize = 12.sp, color = Color(0xCCFFFFFF))
                    Spacer(Modifier.height(4.dp))
                    Text("$doneCount/${tasks.size} việc", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (progress >= 0.5f) "Đã hơn nửa chặng, cố lên!" else "Bắt đầu thôi nào!",
                        fontSize = 12.sp, color = Color(0xCCFFFFFF)
                    )
                }
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.size(64.dp),
                        color = Color.White,
                        trackColor = Color(0x44FFFFFF),
                        strokeWidth = 6.dp
                    )
                    Text("${(progress * 100).toInt()}%", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CategoryCard("Học tập", "$studyLeft việc còn lại", Icons.Default.Star, BlueSoft, Blue, Modifier.weight(1f))
            CategoryCard("Cuộc sống", "$lifeLeft việc còn lại", Icons.Default.Home, Orange, OrangeText, Modifier.weight(1f))
        }

        Spacer(Modifier.height(22.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Việc hôm nay", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextMain, modifier = Modifier.weight(1f))
            Text(
                "Xem tất cả", fontSize = 13.sp, color = Blue, fontWeight = FontWeight.Medium,
                modifier = Modifier.clickable { onOpenList() }
            )
        }
        Spacer(Modifier.height(10.dp))

        StatusBlock(loading, error, tasks.isNotEmpty(), onRetry)

        if (!loading && error == null && tasks.isEmpty()) {
            Text(
                "Chưa có việc nào. Bấm nút + để thêm.",
                fontSize = 13.sp, color = TextSub,
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                textAlign = TextAlign.Center
            )
        }
        tasks.take(4).forEach { t ->
            TaskRow(t, showUrgent = false, onOpen = { onOpenTask(t.id) }, onToggle = { onToggle(t) })
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun CategoryCard(
    title: String, sub: String, icon: ImageVector,
    iconBg: Color, iconTint: Color, modifier: Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = modifier
    ) {
        Column(Modifier.padding(14.dp)) {
            Box(
                Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(iconBg),
                contentAlignment = Alignment.Center
            ) { Icon(icon, null, tint = iconTint, modifier = Modifier.size(18.dp)) }
            Spacer(Modifier.height(12.dp))
            Text(title, fontWeight = FontWeight.Bold, color = TextMain, fontSize = 15.sp)
            Text(sub, fontSize = 12.sp, color = TextSub)
        }
    }
}

// ====================== DANH SÁCH ======================
@Composable
fun ListScreen(
    tasks: List<TodoTask>,
    loading: Boolean,
    error: String?,
    onRetry: () -> Unit,
    onOpenTask: (Int) -> Unit,
    onToggle: (TodoTask) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("all") } // all | study | life

    val filtered = tasks.filter {
        (filter == "all" || (filter == "study" && it.isStudy) || (filter == "life" && !it.isStudy)) &&
                it.title.contains(query.trim(), ignoreCase = true)
    }
    val todo = filtered.filter { !it.done }
    val done = filtered.filter { it.done }

    Column(
        Modifier.fillMaxSize().background(Bg)
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text("Danh sách", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TextMain, modifier = Modifier.weight(1f))
            Text("${tasks.count { !it.done }} việc chưa xong", fontSize = 12.sp, color = TextSub)
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            placeholder = { Text("Tìm công việc") },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = TextSub) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = filter == "all", onClick = { filter = "all" }, label = { Text("Tất cả") })
            FilterChip(selected = filter == "study", onClick = { filter = "study" }, label = { Text("Học tập") })
            FilterChip(selected = filter == "life", onClick = { filter = "life" }, label = { Text("Cuộc sống") })
        }

        StatusBlock(loading, error, tasks.isNotEmpty(), onRetry)

        if (todo.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text("CẦN LÀM", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSub)
            Spacer(Modifier.height(8.dp))
            todo.forEach { t ->
                TaskRow(t, showUrgent = true, onOpen = { onOpenTask(t.id) }, onToggle = { onToggle(t) })
                Spacer(Modifier.height(10.dp))
            }
        }
        if (done.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text("ĐÃ XONG", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSub)
            Spacer(Modifier.height(8.dp))
            done.forEach { t ->
                TaskRow(t, showUrgent = true, onOpen = { onOpenTask(t.id) }, onToggle = { onToggle(t) })
                Spacer(Modifier.height(10.dp))
            }
        }
        if (!loading && error == null && filtered.isEmpty()) {
            Text(
                "Không có công việc nào phù hợp.",
                fontSize = 13.sp, color = TextSub,
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}

// ====================== CHI TIẾT ======================
@Composable
fun DetailScreen(id: Int, tvm: TaskViewModel, onBack: () -> Unit) {
    val detail by tvm.detail.collectAsState()
    val loading by tvm.detailLoading.collectAsState()
    var confirmDelete by remember { mutableStateOf(false) }
    var newSub by remember { mutableStateOf("") }

    LaunchedEffect(id) { tvm.openDetail(id) }
    val t = detail?.takeIf { it.id == id }

    if (confirmDelete && t != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Xóa công việc?") },
            text = { Text("“${t.title}” sẽ bị xóa.") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; tvm.delete(t.id, onBack) }) {
                    Text("Xóa", color = Red)
                }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Hủy") } }
        )
    }

    Column(Modifier.fillMaxSize().background(Bg).padding(horizontal = 20.dp)) {
        Text(
            "‹ Trang chủ", color = Blue, fontSize = 14.sp,
            modifier = Modifier.clickable { onBack() }.padding(vertical = 14.dp)
        )

        if (t == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (loading) CircularProgressIndicator()
                else Text("Không tìm thấy công việc.", color = TextSub)
            }
            return@Column
        }

        val subDone = t.subtasks.count { it.done }
        val subFrac = if (t.subtasks.isEmpty()) 0f else subDone.toFloat() / t.subtasks.size

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val (bg, fg) = if (t.isStudy) BlueSoft to Blue else Orange to OrangeText
                Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
                    Text(t.categoryLabel, color = fg, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
                }
                Surface(color = Color(0xFFEDEEF5), shape = RoundedCornerShape(8.dp)) {
                    Text(t.priorityLabel, color = TextSub, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
                }
                if (loading) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
            }
            Spacer(Modifier.height(10.dp))
            Text(t.title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextMain, lineHeight = 30.sp)

            Spacer(Modifier.height(14.dp))
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DateRange, null, tint = TextSub, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Hạn chót", color = TextSub, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        Text(t.whenText(), color = TextMain, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                    HorizontalDivider(Modifier.padding(vertical = 10.dp), color = Color(0xFFE6E8F2))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Notifications, null, tint = TextSub, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Nhắc nhở", color = TextSub, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        Text(
                            if (t.remind) "Trước 15 phút" else "Không nhắc",
                            color = TextMain, fontWeight = FontWeight.SemiBold, fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("Ghi chú", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextSub)
            Spacer(Modifier.height(6.dp))
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    t.note?.takeIf { it.isNotBlank() } ?: "Không có ghi chú.",
                    color = TextMain, fontSize = 14.sp, modifier = Modifier.padding(14.dp)
                )
            }

            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Việc nhỏ", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextSub, modifier = Modifier.weight(1f))
                Text("$subDone/${t.subtasks.size}", fontSize = 13.sp, color = TextSub)
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { subFrac },
                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                color = Blue, trackColor = BlueSoft
            )
            Spacer(Modifier.height(8.dp))
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                    t.subtasks.forEachIndexed { i, s ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = s.done, onCheckedChange = { tvm.toggleSubtask(t.id, i) })
                            Text(
                                s.title, fontSize = 14.sp, modifier = Modifier.weight(1f),
                                color = if (s.done) TextSub else TextMain,
                                textDecoration = if (s.done) TextDecoration.LineThrough else null
                            )
                            IconButton(onClick = { tvm.deleteSubtask(t.id, i) }) {
                                Icon(Icons.Default.Delete, "Xóa việc nhỏ", tint = Red, modifier = Modifier.size(20.dp))
                            }
                        }
                        HorizontalDivider(color = Color(0xFFF0F1F7))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newSub, onValueChange = { newSub = it },
                            placeholder = { Text("Thêm việc nhỏ") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).padding(vertical = 6.dp)
                        )
                        TextButton(
                            enabled = newSub.isNotBlank(),
                            onClick = { tvm.addSubtask(t.id, newSub.trim()); newSub = "" }
                        ) { Text("Thêm", color = Blue) }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        Button(
            onClick = { tvm.toggle(t) },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) { Text(if (t.done) "Đánh dấu chưa xong" else "Đánh dấu hoàn thành", fontWeight = FontWeight.SemiBold) }
        TextButton(
            onClick = { confirmDelete = true },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) { Text("Xóa công việc", color = Red) }
        Spacer(Modifier.height(8.dp))
    }
}