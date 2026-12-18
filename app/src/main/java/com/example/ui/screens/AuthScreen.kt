package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ui.components.CenteredAdaptiveColumn
import com.example.ui.components.CreatorSignatureFooter
import com.example.ui.components.GlowingCrimsonButton
import com.example.ui.components.ImposterBackdrop
import com.example.ui.components.ImposterTopBar
import com.example.ui.components.TacticalCard
import com.example.ui.components.rememberInputDismissHandler
import com.example.ui.theme.CrimsonOutline
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ScarletGlow

@Composable
fun AuthScreen(
    initialSignUpMode: Boolean,
    errorMessage: String?,
    onClearError: () -> Unit,
    onSignUp: (username: String, password: String, confirm: String) -> Unit,
    onLogIn: (username: String, password: String) -> Unit,
    onBack: () -> Unit,
) {
    var isSignUp by remember(initialSignUpMode) { mutableStateOf(initialSignUpMode) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    val dismissInputs = rememberInputDismissHandler()

    DisposableEffect(Unit) {
        onDispose { dismissInputs() }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ScarletGlow,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        focusedLabelColor = ScarletGlow,
        cursorColor = ScarletGlow,
    )

    ImposterBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            ImposterTopBar(
                title = if (isSignUp) "CREATE PROFILE" else "LOG IN",
                onBack = onBack,
            )

            CenteredAdaptiveColumn(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                TacticalCard(borderColor = CrimsonOutline) {
                    Text(
                        text = if (isSignUp) "NEW OFFLINE PROFILE" else "ACCESS LOCAL PROFILE",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Local offline profile stored only on this device. No internet or external cloud account is required.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = username,
                        onValueChange = {
                            username = it
                            onClearError()
                        },
                        label = { Text("Username") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_username_input"),
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            onClearError()
                        },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showPassword) "Hide password" else "Show password",
                                )
                            }
                        },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_password_input"),
                    )

                    if (isSignUp) {
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it
                                onClearError()
                            },
                            label = { Text("Confirm Password") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_confirm_password_input"),
                        )
                    }

                    if (!errorMessage.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = CrimsonPrimary.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ScarletGlow),
                        ) {
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ScarletGlow,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    GlowingCrimsonButton(
                        text = if (isSignUp) "CREATE ACCOUNT" else "LOG IN",
                        icon = if (isSignUp) Icons.Default.PersonAdd else Icons.AutoMirrored.Filled.Login,
                        onClick = {
                            if (isSignUp) {
                                onSignUp(username, password, confirmPassword)
                            } else {
                                onLogIn(username, password)
                            }
                        },
                        modifier = Modifier.testTag("auth_submit_button"),
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (isSignUp) "Already have a profile?" else "Need a new profile?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        TextButton(
                            onClick = {
                                dismissInputs()
                                isSignUp = !isSignUp
                                onClearError()
                            },
                            modifier = Modifier.testTag("auth_toggle_mode_button"),
                        ) {
                            Text(
                                text = if (isSignUp) "LOG IN" else "SIGN UP",
                                color = ScarletGlow,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                CreatorSignatureFooter()
            }
        }
    }
}
