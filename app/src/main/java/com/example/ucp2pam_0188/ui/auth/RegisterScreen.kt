package com.example.ucp2pam_0188.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ucp2pam_0188.ui.components.BannerTone
import com.example.ucp2pam_0188.ui.components.FeedbackBanner
import com.example.ucp2pam_0188.ui.components.TernakWordmark
import com.example.ucp2pam_0188.ui.components.ThemeToggleButton
import com.example.ucp2pam_0188.ui.theme.TernakKUTheme
import com.example.ucp2pam_0188.ui.theme.TernakShapes

@Composable
fun RegisterScreen(
    state: RegisterUiState,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onUsernameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onToggleConfirmPasswordVisibility: () -> Unit,
    onSubmit: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Scaffold(
        containerColor = colors.background,
        modifier = modifier
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        enabled = !state.isLoading,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Kembali ke halaman masuk",
                            tint = colors.onBackground
                        )
                    }
                    TernakWordmark(fontSize = 20.sp, showRule = false)
                    ThemeToggleButton(
                        isDarkTheme = isDarkTheme,
                        onToggle = onToggleTheme
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Buat akun baru",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onBackground
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Daftarkan kredensial operator untuk mengakses katalog ternak.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(20.dp))

                Surface(
                    color = colors.surface,
                    shape = TernakShapes.Card,
                    border = BorderStroke(1.dp, colors.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        FeedbackBanner(
                            message = state.errorMessage,
                            tone = BannerTone.Error,
                            modifier = Modifier.padding(bottom = if (state.errorMessage != null) 16.dp else 0.dp)
                        )

                        FieldLabel("Username")
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = state.username,
                            onValueChange = onUsernameChange,
                            placeholder = { Text("Minimal 3 karakter, tanpa spasi") },
                            singleLine = true,
                            enabled = !state.isLoading,
                            isError = state.usernameError != null,
                            supportingText = state.usernameError?.let { err -> { Text(err) } },
                            shape = TernakShapes.Input,
                            colors = fieldColors(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Ascii,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        FieldLabel("Email")
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = state.email,
                            onValueChange = onEmailChange,
                            placeholder = { Text("email@contoh.com") },
                            singleLine = true,
                            enabled = !state.isLoading,
                            isError = state.emailError != null,
                            supportingText = state.emailError?.let { err -> { Text(err) } },
                            shape = TernakShapes.Input,
                            colors = fieldColors(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        FieldLabel("Password")
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = state.password,
                            onValueChange = onPasswordChange,
                            placeholder = { Text("Minimal 8 karakter") },
                            singleLine = true,
                            enabled = !state.isLoading,
                            isError = state.passwordError != null,
                            supportingText = state.passwordError?.let { err -> { Text(err) } },
                            shape = TernakShapes.Input,
                            colors = fieldColors(),
                            visualTransformation = if (state.passwordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            trailingIcon = {
                                IconButton(onClick = onTogglePasswordVisibility) {
                                    Icon(
                                        imageVector = if (state.passwordVisible) {
                                            Icons.Outlined.VisibilityOff
                                        } else {
                                            Icons.Outlined.Visibility
                                        },
                                        contentDescription = if (state.passwordVisible) {
                                            "Sembunyikan password"
                                        } else {
                                            "Tampilkan password"
                                        }
                                    )
                                }
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        FieldLabel("Konfirmasi Password")
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = state.confirmPassword,
                            onValueChange = onConfirmPasswordChange,
                            placeholder = { Text("Ulangi password") },
                            singleLine = true,
                            enabled = !state.isLoading,
                            isError = state.confirmPasswordError != null,
                            supportingText = state.confirmPasswordError?.let { err -> { Text(err) } },
                            shape = TernakShapes.Input,
                            colors = fieldColors(),
                            visualTransformation = if (state.confirmPasswordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            trailingIcon = {
                                IconButton(onClick = onToggleConfirmPasswordVisibility) {
                                    Icon(
                                        imageVector = if (state.confirmPasswordVisible) {
                                            Icons.Outlined.VisibilityOff
                                        } else {
                                            Icons.Outlined.Visibility
                                        },
                                        contentDescription = if (state.confirmPasswordVisible) {
                                            "Sembunyikan konfirmasi password"
                                        } else {
                                            "Tampilkan konfirmasi password"
                                        }
                                    )
                                }
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    keyboardController?.hide()
                                    onSubmit()
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(22.dp))

                        Button(
                            onClick = {
                                keyboardController?.hide()
                                onSubmit()
                            },
                            enabled = !state.isLoading,
                            shape = TernakShapes.Button,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primary,
                                contentColor = colors.onPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            if (state.isLoading) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = colors.onPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Mendaftarkan...", style = MaterialTheme.typography.labelLarge)
                            } else {
                                Text("Buat Akun", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Sudah punya akun?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                    TextButton(
                        onClick = onNavigateBack,
                        enabled = !state.isLoading,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = "Masuk",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.tertiary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RegisterScreenPreview() {
    TernakKUTheme(darkTheme = false) {
        RegisterScreen(
            state = RegisterUiState(),
            isDarkTheme = false,
            onToggleTheme = {},
            onUsernameChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onTogglePasswordVisibility = {},
            onToggleConfirmPasswordVisibility = {},
            onSubmit = {},
            onNavigateBack = {}
        )
    }
}
