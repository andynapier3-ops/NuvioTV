package com.nuvio.tv.ui.screens.account

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.tv.material3.Text
import com.nuvio.tv.domain.model.AuthState
import com.nuvio.tv.ui.components.BrandWordmark

@Composable
fun AuthQrSignInScreen(
    onBackPress: () -> Unit = {},
    onContinue: (() -> Unit)? = null,
    viewModel: AccountViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var username by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var focused by remember { mutableStateOf(false) }
    var pinMode by rememberSaveable { mutableStateOf(false) }
    var modeFocused by remember { mutableStateOf(false) }
    val keyboard = LocalSoftwareKeyboardController.current
    val signedIn = state.authState is AuthState.FullAccount
    val enabled = !state.isLoading && (if (pinMode) password.length == 6 && password.all { it in '0'..'9' } else username.isNotBlank() && password.isNotEmpty())
    val submit: () -> Unit = {
        if (enabled) {
            keyboard?.hide()
            viewModel.signIn(if (pinMode) "pin-login@panel.invalid" else username.trim(), password)
        }
    }
    LaunchedEffect(signedIn) {
        if (signedIn && onContinue != null) onContinue()
    }
    BackHandler { onBackPress() }
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF10294B), Color(0xFF05080F)))).imePadding()) {
        Column(
            Modifier.align(Alignment.Center).widthIn(max = 440.dp).fillMaxWidth()
                .verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BrandWordmark(contentDescription = "Nuvio", modifier = Modifier.height(64.dp), contentScale = ContentScale.Fit)
            Text("Welcome to Nuvio", color = Color.White, fontSize = 26.sp)
            if (!signedIn) {
                Text("Sign in with your subscription details", color = Color(0xFFB7C9E2))
                Box(Modifier.fillMaxWidth().onFocusChanged { modeFocused = it.isFocused }
                    .background(if (modeFocused) Color.White else Color(0xFF253A58), RoundedCornerShape(12.dp))
                    .clickable(enabled = !state.isLoading, role = Role.Button) {
                        pinMode = !pinMode
                        username = ""
                        password = ""
                    }.padding(12.dp), contentAlignment = Alignment.Center) {
                    Text(if (pinMode) "Use username & password" else "Use six-digit PIN", color = if (modeFocused) Color.Black else Color.White)
                }
                if (!pinMode) {
                    InputField(username, { username = it }, "Username", keyboardType = KeyboardType.Text, imeAction = ImeAction.Next)
                }
                InputField(password, { password = if (pinMode) it.filter { c -> c in '0'..'9' }.take(6) else it },
                    if (pinMode) "Six-digit PIN" else "Password",
                    keyboardType = if (pinMode) KeyboardType.NumberPassword else KeyboardType.Password,
                    isPassword = true, imeAction = ImeAction.Done, onImeAction = submit)
                Box(Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused }
                    .background(if (!enabled) Color(0xFF39465A) else if (focused) Color.White else Color(0xFF2469D8), RoundedCornerShape(12.dp))
                    .clickable(enabled = enabled, role = Role.Button, onClick = submit).padding(16.dp), contentAlignment = Alignment.Center) {
                    Text(if (state.isLoading) "Signing in…" else "Sign in", color = if (focused && enabled) Color.Black else Color.White)
                }
                state.error?.let { Text(it, color = Color(0xFFFF9999)) }
            } else {
                Text("Signed in", color = Color.White)
                Box(Modifier.clickable(role = Role.Button) { onContinue?.invoke() ?: onBackPress() }.padding(16.dp)) { Text("Continue", color = Color.White) }
            }
        }
    }
}
