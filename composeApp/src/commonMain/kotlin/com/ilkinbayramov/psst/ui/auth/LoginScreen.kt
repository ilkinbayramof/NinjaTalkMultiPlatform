package com.ilkinbayramov.psst.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilkinbayramov.psst.presentation.auth.login.*
import com.ilkinbayramov.psst.ui.theme.*
import com.ilkinbayramov.psst.localization.LocalAppStrings
import kotlinx.coroutines.flow.collectLatest

@Composable
fun LoginScreen(
        viewModel: LoginViewModel,
        onNavigateToRegister: () -> Unit,
        onNavigateToHome: () -> Unit
) {
    val strings = LocalAppStrings.current
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    var forgotPasswordEmail by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is LoginUiEffect.ShowErrorMessage -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
                LoginUiEffect.ShowAccountSuspended -> {
                    snackbarHostState.showSnackbar(strings.accountSuspended)
                }
                is LoginUiEffect.ShowSuccessMessage -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
                LoginUiEffect.NavigateToHome -> onNavigateToHome()
                LoginUiEffect.NavigateToRegister -> onNavigateToRegister()
            }
        }
    }

    Scaffold(
            containerColor = NinjaBackground,
            snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LoginScreenContent(
                state = state,
                onEmailChanged = { viewModel.onEvent(LoginUiEvent.EmailChanged(it)) },
                onPasswordChanged = { viewModel.onEvent(LoginUiEvent.PasswordChanged(it)) },
                onTogglePasswordVisibility = {
                    viewModel.onEvent(LoginUiEvent.TogglePasswordVisibility)
                },
                onLoginClick = { viewModel.onEvent(LoginUiEvent.LoginClick) },
                onNavigateToRegister = { viewModel.onEvent(LoginUiEvent.RegisterClick) },
                onForgotPasswordClick = { showForgotPasswordDialog = true },
                modifier = Modifier.padding(padding)
        )

        if (showForgotPasswordDialog) {
            AlertDialog(
                onDismissRequest = { showForgotPasswordDialog = false },
                containerColor = NinjaSurface,
                title = { Text(strings.forgotPassword, color = Color.White) },
                text = {
                    Column {
                        Text(
                            text = strings.forgotPasswordDesc,
                            color = NinjaTextSecondary,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        NinjaTextField(
                            label = strings.email,
                            placeholder = strings.email,
                            value = forgotPasswordEmail,
                            onValueChange = { forgotPasswordEmail = it },
                            errorText = null,
                            keyboardType = KeyboardType.Email
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.onEvent(LoginUiEvent.ForgotPasswordClick(forgotPasswordEmail))
                            showForgotPasswordDialog = false
                            forgotPasswordEmail = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NinjaPrimary)
                    ) {
                        Text(strings.send, color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showForgotPasswordDialog = false }) {
                        Text(strings.cancel, color = Color.White)
                    }
                }
            )
        }
    }
}

@Composable
private fun LoginScreenContent(
        state: LoginUiState,
        onEmailChanged: (String) -> Unit,
        onPasswordChanged: (String) -> Unit,
        onTogglePasswordVisibility: () -> Unit,
        onLoginClick: () -> Unit,
        onNavigateToRegister: () -> Unit,
        onForgotPasswordClick: () -> Unit,
        modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Column(
            modifier =
                    modifier.fillMaxSize().background(NinjaBackground).padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(50.dp))

        Box(
                modifier = Modifier.size(90.dp).background(NinjaSurface, CircleShape),
                contentAlignment = Alignment.Center
        ) { Text("💬", fontSize = 34.sp) }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
                text = strings.discoverRealYou,
                style =
                        MaterialTheme.typography.headlineSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                        )
        )

        Spacer(modifier = Modifier.height(28.dp))

        NinjaTextField(
                label = strings.email,
                placeholder = strings.emailPlaceholder,
                value = state.email,
                onValueChange = onEmailChanged,
                errorText = state.emailError,
                keyboardType = KeyboardType.Email
        )

        Spacer(modifier = Modifier.height(16.dp))

        NinjaTextField(
                label = strings.password,
                placeholder = strings.passwordPlaceholder,
                value = state.password,
                onValueChange = onPasswordChanged,
                errorText = state.passwordError,
                isPassword = true,
                isPasswordVisible = state.isPasswordVisible,
                onTogglePasswordVisibility = onTogglePasswordVisibility,
                keyboardType = KeyboardType.Password
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Text(
                    text = strings.forgotPasswordQuestion,
                    color = NinjaPrimary,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier =
                            Modifier.clickable {
                                onForgotPasswordClick()
                            }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
                onClick = onLoginClick,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(50),
                colors =
                        ButtonDefaults.buttonColors(
                                containerColor = NinjaPrimary,
                                disabledContainerColor = NinjaPrimary.copy(alpha = 0.4f)
                        )
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                )
            } else {
                Text(text = strings.login, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row {
            Text(text = strings.dontHaveAccountText, color = NinjaTextSecondary)
            Text(
                    text = strings.signUpText,
                    color = NinjaPrimary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onNavigateToRegister() }
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        Text(
                text = strings.footerText,
                color = NinjaTextSecondary,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
        )
    }
}
