package com.uth.smarttasks.ui.screens.login

import android.app.Activity
import android.app.Activity.RESULT_OK
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.uth.smarttasks.R
import com.uth.smarttasks.ui.theme.BluePrimary
import com.uth.smarttasks.ui.theme.TextSecondary

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    viewModel: AuthViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val snackbarHostState = remember { SnackbarHostState() }

    val googleSignInClient = remember {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(context.getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        GoogleSignIn.getClient(context, gso)
    }

    val googleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                viewModel.submitGoogleIdToken(account.idToken)
            } catch (e: ApiException) {
                viewModel.onGoogleSignInFailed("Đăng nhập Google thất bại (${e.statusCode}).")
            }
        } else {
            viewModel.onGoogleSignInFailed("Bạn đã huỷ đăng nhập Google.")
        }
    }

    LaunchedEffect(state.errorMessage, state.successMessage) {
        state.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeMessages()
        }
        state.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeMessages()
        }
    }

    LaunchedEffect(state.navigateToHome) {
        if (state.navigateToHome) {
            viewModel.consumeNavigation()
            onLoginSuccess()
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(48.dp))

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(BluePrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp))
            }

            Spacer(Modifier.height(24.dp))
            Text(
                "Chào mừng đến với\nUTH Todo",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Đăng nhập để lưu công việc và đồng bộ trên mọi thiết bị của bạn.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(28.dp))

            OutlinedTextField(
                value = state.email,
                onValueChange = viewModel::onEmailChange,
                label = { Text("Email") },
                leadingIcon = { Icon(Icons.Filled.Mail, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                label = { Text("Mật khẩu") },
                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(20.dp))

            Button(
                onClick = { viewModel.submitEmailAuth() },
                enabled = !state.isLoading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                if (state.isLoading && !state.showPhoneDialog) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                } else {
                    Text(
                        if (state.mode == AuthMode.SIGN_IN) "Đăng nhập" else "Đăng ký",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            TextButton(onClick = { viewModel.toggleMode() }) {
                Text(
                    if (state.mode == AuthMode.SIGN_IN) "Chưa có tài khoản? Đăng ký ngay"
                    else "Đã có tài khoản? Đăng nhập",
                    color = BluePrimary, fontSize = 13.sp
                )
            }

            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(modifier = Modifier.weight(1f))
                Text("  hoặc  ", color = TextSecondary, fontSize = 13.sp)
                HorizontalDivider(modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = {
                    viewModel.consumeMessages()
                    googleLauncher.launch(googleSignInClient.signInIntent)
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("G", fontWeight = FontWeight.Bold, color = BluePrimary)
                Spacer(Modifier.width(10.dp))
                Text("Tiếp tục với Google")
            }

            Spacer(Modifier.height(10.dp))

            OutlinedButton(
                onClick = { viewModel.openPhoneDialog() },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("Tiếp tục với số điện thoại")
            }

            Spacer(Modifier.height(12.dp))
            TextButton(onClick = { viewModel.continueAsGuest() }) {
                Text("Dùng thử không cần tài khoản", color = BluePrimary, fontWeight = FontWeight.Medium)
            }

            Spacer(Modifier.height(8.dp))
            Text(
                "Khi tiếp tục, bạn đồng ý với Điều khoản sử dụng và\nChính sách quyền riêng tư của UTH Todo.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
        }
    }

    if (state.showPhoneDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.closePhoneDialog() },
            title = { Text("Đăng nhập bằng số điện thoại") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = state.phone,
                        onValueChange = viewModel::onPhoneChange,
                        label = { Text("Số điện thoại (VD: 0912345678)") },
                        singleLine = true,
                        enabled = state.verificationId == null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (state.verificationId != null) {
                        OutlinedTextField(
                            value = state.otp,
                            onValueChange = viewModel::onOtpChange,
                            label = { Text("Mã OTP (6 số)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    state.phoneMessage?.let { Text(it, color = TextSecondary, fontSize = 12.sp) }
                    if (state.isLoading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !state.isLoading,
                    onClick = {
                        if (state.verificationId == null) {
                            activity?.let { viewModel.sendOtp(it) }
                        } else {
                            viewModel.verifyOtp()
                        }
                    }
                ) {
                    Text(if (state.verificationId == null) "Gửi mã OTP" else "Xác nhận", color = BluePrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.closePhoneDialog() }) { Text("Huỷ") }
            }
        )
    }
}