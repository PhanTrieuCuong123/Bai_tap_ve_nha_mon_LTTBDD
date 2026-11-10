package com.example.bai_2

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics

// ---------- Màu sắc (dùng chung cho các file trong package) ----------
internal val Blue = Color(0xFF3B5BDB)
internal val BlueSoft = Color(0xFFE7ECFF)
internal val Bg = Color(0xFFF5F6FA)
internal val TextMain = Color(0xFF1B1F3B)
internal val TextSub = Color(0xFF7A7F9A)
internal val Orange = Color(0xFFFFEBD6)
internal val OrangeText = Color(0xFFD9822B)
internal val GreenSoft = Color(0xFFE3F6EA)
internal val GreenText = Color(0xFF2E9E5B)

internal fun initials(name: String): String {
    val parts = name.trim().split(" ").filter { it.isNotEmpty() }
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> (parts.first().take(1) + parts.last().take(1)).uppercase()
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppNotifications.ensureChannel(this)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(primary = Blue, background = Bg, surface = Color.White)
            ) {
                AppRoot()
            }
        }
    }
}

@Composable
fun AppRoot(
    vm: AuthViewModel = viewModel(),
    tvm: TaskViewModel = viewModel(),
    pvm: ProfileViewModel = viewModel()
) {
    val context = LocalContext.current
    val analytics = remember { FirebaseAnalytics.getInstance(context) }
    val nav = rememberNavController()
    val user by vm.user.collectAsState()
    val tasks by tvm.tasks.collectAsState()
    val loading by tvm.loading.collectAsState()
    val loadError by tvm.loadError.collectAsState()
    val welcome by tvm.welcome.collectAsState()
    val photo by pvm.photoUrl.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val backEntry by nav.currentBackStackEntryAsState()
    val route = backEntry?.destination?.route ?: ""
    var showAdd by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vm.events.collect { e ->
            when (e) {
                is AuthEvent.Success -> {
                    analytics.logEvent(FirebaseAnalytics.Event.LOGIN, null)
                    snackbar.showSnackbar(e.message)
                }
                is AuthEvent.Error -> snackbar.showSnackbar(e.message)
            }
        }
    }
    LaunchedEffect(Unit) {
        tvm.errors.collect { snackbar.showSnackbar(it) }
    }
    LaunchedEffect(Unit) {
        pvm.messages.collect { snackbar.showSnackbar(it) }
    }

    // Slide 90: hộp thoại xin quyền Vị trí / Thông báo / Camera (chỉ hiện 1 lần sau khi đăng nhập)
    val prefs = remember { context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE) }
    var showPerms by remember { mutableStateOf(false) }
    LaunchedEffect(user) {
        if (user != null && !prefs.getBoolean("perm_intro_done", false)) showPerms = true
    }
    if (showPerms && user != null) {
        PermissionIntroFlow(onFinished = {
            prefs.edit().putBoolean("perm_intro_done", true).apply()
            showPerms = false
        })
    }

    if (showAdd) {
        AddTaskDialog(
            onDismiss = { showAdd = false },
            onConfirm = { title, tag, time ->
                tvm.add(title, tag, time)
                analytics.logEvent("add_task", null)
                showAdd = false
            }
        )
    }

    // Tự điều hướng + tải API theo trạng thái đăng nhập
    LaunchedEffect(user) {
        if (user != null) tvm.start() else tvm.stop()
        pvm.onUserChanged(user != null)
        FirebaseCrashlytics.getInstance().setUserId(user?.uid ?: "")
        val target = if (user != null) "home" else "login"
        nav.navigate(target) { popUpTo(nav.graph.id) { inclusive = true } }
    }

    Scaffold(
        containerColor = Bg,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (route == "home" || route == "list") {
                BottomBar(
                    current = route,
                    onHome = { nav.navigate("home") { popUpTo("home") { inclusive = false }; launchSingleTop = true } },
                    onList = { nav.navigate("list") { popUpTo("home") { inclusive = false }; launchSingleTop = true } },
                    onAdd = { showAdd = true },
                    onSettings = { nav.navigate("profile") }
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = if (user != null) "home" else "login",
            modifier = Modifier.padding(padding)
        ) {
            composable("login") { LoginScreen(vm) }
            composable("home") {
                HomeScreen(
                    vm = vm, tasks = tasks, loading = loading, error = loadError,
                    welcome = welcome, photoUrl = photo,
                    onRetry = { tvm.load() },
                    onProfile = { nav.navigate("profile") },
                    onOpenList = { nav.navigate("list") { popUpTo("home") { inclusive = false }; launchSingleTop = true } },
                    onOpenTask = { nav.navigate("detail/$it") },
                    onToggle = { t ->
                        tvm.toggle(t)
                        if (!t.done) analytics.logEvent("complete_task", null)
                    }
                )
            }
            composable("list") {
                ListScreen(
                    tasks = tasks, loading = loading, error = loadError,
                    onRetry = { tvm.load() },
                    onOpenTask = { nav.navigate("detail/$it") },
                    onToggle = { t ->
                        tvm.toggle(t)
                        if (!t.done) analytics.logEvent("complete_task", null)
                    }
                )
            }
            composable(
                "detail/{id}",
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { entry ->
                val id = entry.arguments?.getInt("id") ?: 0
                DetailScreen(id = id, tvm = tvm, onBack = { nav.popBackStack() })
            }
            composable("profile") { ProfileScreen(vm, pvm, tasks, onBack = { nav.popBackStack() }) }
        }
    }
}

// ====================== ĐĂNG NHẬP ======================
@Composable
fun LoginScreen(vm: AuthViewModel) {
    val context = LocalContext.current
    val loading by vm.loading.collectAsState()
    val webClientId = context.getString(R.string.default_web_client_id)

    Column(Modifier.fillMaxSize().background(Color.White).padding(24.dp)) {
        Spacer(Modifier.weight(1f))
        Box(
            Modifier.size(64.dp).clip(RoundedCornerShape(18.dp)).background(Blue),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(32.dp)) }
        Spacer(Modifier.height(20.dp))
        Text(
            "Chào mừng đến với\nUTH Todo",
            fontSize = 28.sp, fontWeight = FontWeight.Bold, color = TextMain, lineHeight = 34.sp
        )
        Spacer(Modifier.height(8.dp))
        Text("Đăng nhập để lưu công việc và đồng bộ trên mọi thiết bị của bạn.", fontSize = 14.sp, color = TextSub)
        Spacer(Modifier.weight(1.2f))

        OutlinedButton(
            onClick = { vm.signInWithGoogle(context, webClientId) },
            enabled = !loading,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0xFFDDE0EE)),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Box(
                Modifier.size(24.dp).clip(CircleShape).background(Color(0xFFF1F2F7)),
                contentAlignment = Alignment.Center
            ) { Text("G", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextSub) }
            Spacer(Modifier.width(10.dp))
            Text("Tiếp tục với Google", color = TextMain, fontWeight = FontWeight.Medium)
        }

        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            HorizontalDivider(Modifier.weight(1f), color = Color(0xFFE6E8F2))
            Text("  hoặc  ", fontSize = 12.sp, color = TextSub)
            HorizontalDivider(Modifier.weight(1f), color = Color(0xFFE6E8F2))
        }
        Spacer(Modifier.height(6.dp))
        TextButton(
            onClick = { vm.signInAnonymously() },
            enabled = !loading,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) { Text("Dùng thử không cần tài khoản", color = Blue, fontWeight = FontWeight.SemiBold) }

        if (loading) {
            Spacer(Modifier.height(8.dp))
            CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally).size(28.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Khi tiếp tục, bạn đồng ý với Điều khoản sử dụng và Chính sách quyền riêng tư của UTH Todo.",
            fontSize = 11.sp, color = TextSub, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
internal fun Avatar(name: String, size: Int, photoUrl: String? = null, onClick: (() -> Unit)? = null) {
    Box(
        Modifier.size(size.dp).clip(CircleShape).background(BlueSoft)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (!photoUrl.isNullOrBlank()) {
            AsyncImage(
                model = photoUrl, contentDescription = "Ảnh đại diện",
                contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(initials(name), color = Blue, fontWeight = FontWeight.Bold, fontSize = (size / 3).sp)
        }
    }
}

// ====================== HỒ SƠ ======================
@Composable
fun ProfileScreen(vm: AuthViewModel, pvm: ProfileViewModel, tasks: List<TodoTask>, onBack: () -> Unit) {
    val user by vm.user.collectAsState()
    val photo by pvm.photoUrl.collectAsState()
    val note by pvm.note.collectAsState()
    val token by pvm.token.collectAsState()
    val uploading by pvm.uploading.collectAsState()
    val isAnon = user?.isAnonymous != false
    val name = user?.displayName?.takeIf { it.isNotBlank() } ?: "Khách"
    val email = user?.email?.takeIf { it.isNotBlank() } ?: "Chưa liên kết tài khoản"
    val done = tasks.count { it.done }
    val pending = tasks.size - done
    val percent = if (tasks.isEmpty()) 0 else done * 100 / tasks.size
    var noteText by remember(note) { mutableStateOf(note) }

    // Storage: chọn ảnh từ thư viện rồi upload
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) pvm.uploadAvatar(uri)
    }

    Column(Modifier.fillMaxSize().background(Bg).padding(20.dp)) {
        Box(Modifier.fillMaxWidth()) {
            Text(
                "‹ Cài đặt", color = Blue, fontSize = 14.sp,
                modifier = Modifier.align(Alignment.CenterStart).clickable { onBack() }.padding(vertical = 8.dp)
            )
            Text("Hồ sơ", fontWeight = FontWeight.Bold, color = TextMain, modifier = Modifier.align(Alignment.Center))
        }

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(16.dp))
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Avatar(name = name, size = 84, photoUrl = photo)
                Spacer(Modifier.height(6.dp))
                TextButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    enabled = !uploading
                ) { Text(if (uploading) "Đang tải ảnh lên..." else "Đổi ảnh đại diện", color = Blue) }
                Text(name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextMain)
                Text(email, fontSize = 13.sp, color = TextSub)
                Spacer(Modifier.height(8.dp))
                Surface(color = if (isAnon) Orange else GreenSoft, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        if (isAnon) "Tài khoản dùng thử (ẩn danh)" else "✓ Đã liên kết tài khoản Google",
                        color = if (isAnon) OrangeText else GreenText,
                        fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatBox("$done", "Việc đã xong", Modifier.weight(1f))
                StatBox("$pending", "Đang chờ", Modifier.weight(1f))
                StatBox("$percent%", "Hoàn thành", Modifier.weight(1f))
            }

            // Realtime Database: ghi chú nhanh
            Spacer(Modifier.height(20.dp))
            Text("Ghi chú nhanh (Realtime Database)", fontWeight = FontWeight.Bold, color = TextMain, fontSize = 14.sp)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = noteText, onValueChange = { noteText = it },
                modifier = Modifier.fillMaxWidth(), minLines = 2,
                placeholder = { Text("Nhập ghi chú...") },
                keyboardOptions = KeyboardOptions.Default
            )
            TextButton(onClick = { pvm.saveNote(noteText) }) { Text("Lưu ghi chú", color = Blue) }

            // Cloud Messaging: lấy token để gửi thử từ Firebase Console
            Spacer(Modifier.height(8.dp))
            Text("Thông báo đẩy (Cloud Messaging)", fontWeight = FontWeight.Bold, color = TextMain, fontSize = 14.sp)
            TextButton(onClick = { pvm.loadToken() }) { Text("Lấy FCM token", color = Blue) }
            if (token.isNotBlank()) {
                SelectionContainer { Text(token, fontSize = 11.sp, color = TextSub) }
            }

            // Crashlytics: gây lỗi có chủ đích để báo cáo lên Firebase
            Spacer(Modifier.height(8.dp))
            Text("Báo lỗi (Crashlytics)", fontWeight = FontWeight.Bold, color = TextMain, fontSize = 14.sp)
            TextButton(onClick = {
                FirebaseCrashlytics.getInstance().log("Người dùng bấm nút Test crash")
                throw RuntimeException("Test crash từ UTH Todo")
            }) { Text("Test crash", color = Color(0xFFD64545)) }
            Spacer(Modifier.height(12.dp))
        }

        OutlinedButton(
            onClick = { vm.signOut() },
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(0.dp, Color.Transparent),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) { Text("Đăng xuất", color = Blue, fontWeight = FontWeight.SemiBold) }
    }
}

@Composable
private fun StatBox(value: String, label: String, modifier: Modifier) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = modifier
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextMain)
            Text(label, fontSize = 11.sp, color = TextSub)
        }
    }
}