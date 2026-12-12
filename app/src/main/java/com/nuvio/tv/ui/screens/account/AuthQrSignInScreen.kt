@file:OptIn(ExperimentalTvMaterial3Api::class)

package com.nuvio.tv.ui.screens.account

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.nuvio.tv.domain.model.AuthState
import com.nuvio.tv.ui.components.BrandWordmark
import com.nuvio.tv.ui.screens.detail.requestFocusAfterFrames

@Composable
fun AuthQrSignInScreen(
    onBackPress: () -> Unit = {},
    onContinue: (() -> Unit)? = null,
    viewModel: AccountViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    val isSignedIn =
        uiState.authState is AuthState.FullAccount

    var username by rememberSaveable {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var transitionHandled by remember {
        mutableStateOf(false)
    }

    var showSignOutConfirmation by remember {
        mutableStateOf(false)
    }

    val loginFocusRequester = remember {
        FocusRequester()
    }

    val canSignIn =
        username.isNotBlank() &&
        password.isNotBlank() &&
        !uiState.isLoading

    val submit: () -> Unit = {
        if (canSignIn) {
            viewModel.signIn(
                username.trim(),
                password
            )
        }
    }

    BackHandler {
        if (onContinue == null) {
            onBackPress()
        }
    }

    LaunchedEffect(isSignedIn) {
        if (
            isSignedIn &&
            onContinue != null &&
            !transitionHandled
        ) {
            transitionHandled = true
            password = ""
            onContinue.invoke()
        }
    }

    LaunchedEffect(isSignedIn) {
        if (!isSignedIn) {
            loginFocusRequester.requestFocusAfterFrames(
                frames = 3
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF142744),
                        Color(0xFF080F1D),
                        Color(0xFF030609)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 28.dp,
                    vertical = 24.dp
                ),
            horizontalAlignment =
                Alignment.CenterHorizontally,
            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            BrandWordmark(
                contentDescription = "Nuvio",
                modifier = Modifier
                    .height(65.dp)
                    .fillMaxWidth(),
                contentScale = ContentScale.Fit
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = if (isSignedIn) {
                    "Account connected"
                } else {
                    "Welcome to Nuvio"
                },
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = if (isSignedIn) {
                    "Your account is authenticated."
                } else {
                    "Sign in using your account details"
                },
                color = Color(0xFF9CAFC7),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            if (!isSignedIn) {

                InputField(
                    value = username,
                    onValueChange = {
                        username = it
                    },
                    placeholder = "Username",
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(
                            loginFocusRequester
                        )
                )

                InputField(
                    value = password,
                    onValueChange = {
                        password = it
                    },
                    placeholder = "Password",
                    keyboardType =
                        KeyboardType.Password,
                    isPassword = true,
                    imeAction = ImeAction.Done,
                    onImeAction = submit,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = submit,
                    enabled = canSignIn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.colors(
                        containerColor =
                            Color(0xFF1769D2),
                        focusedContainerColor =
                            Color(0xFF438FFF),
                        contentColor = Color.White,
                        focusedContentColor =
                            Color.White,
                        disabledContainerColor =
                            Color(0xFF263448),
                        disabledContentColor =
                            Color(0xFF8493A8)
                    ),
                    shape = ButtonDefaults.shape(
                        RoundedCornerShape(12.dp)
                    )
                ) {
                    Box(
                        modifier =
                            Modifier.fillMaxWidth(),
                        contentAlignment =
                            Alignment.Center
                    ) {
                        Text(
                            text = if (
                                uiState.isLoading
                            ) {
                                "Signing in..."
                            } else {
                                "SIGN IN"
                            },
                            fontWeight =
                                FontWeight.Bold
                        )
                    }
                }

                uiState.error
                    ?.takeIf { it.isNotBlank() }
                    ?.let { error ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Color(0xFF391B25),
                                    RoundedCornerShape(
                                        10.dp
                                    )
                                )
                                .padding(12.dp)
                        ) {
                            Text(
                                text = error,
                                color =
                                    Color(0xFFFF8585),
                                textAlign =
                                    TextAlign.Center,
                                modifier =
                                    Modifier.fillMaxWidth()
                            )
                        }
                    }

                Text(
                    text =
                        "Contact your provider for account assistance.",
                    color = Color(0xFF8392A8),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )

            } else {

                val account =
                    uiState.authState
                        as? AuthState.FullAccount

                Text(
                    text = account?.email.orEmpty(),
                    color = Color(0xFF76DDA0),
                    textAlign = TextAlign.Center
                )

                Button(
                    onClick = {
                        showSignOutConfirmation = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Sign out")
                }
            }

            if (onContinue == null) {
                Button(
                    onClick = onBackPress,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Back")
                }
            }

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = "NUVIO | SECURE ACCESS",
                color = Color(0xFF65758C),
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }

    if (showSignOutConfirmation) {
        AccountSignOutConfirmationDialog(
            onConfirm = {
                viewModel.signOut()
                password = ""
                showSignOutConfirmation = false
            },
            onDismiss = {
                showSignOutConfirmation = false
            }
        )
    }
}
