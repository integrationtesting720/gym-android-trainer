package com.gymmis.trainer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview

@Composable
private fun AccountPage(
    title: String,
    description: String,
    button: String,
    onSubmit: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(Modifier.fillMaxSize().background(Forge.colors.background)
        .windowInsetsPadding(WindowInsets.safeDrawing.union(WindowInsets.ime))) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(Forge.spacing.gutter), verticalArrangement = Arrangement.spacedBy(Forge.spacing.md)) {
            ForgeIconTile(ForgeIcon.DUMBBELL, accent = true)
            ForgeEyebrow("Forge Coach")
            ForgeHeading(title)
            ForgeBody(description)
            Spacer(Modifier.height(Forge.spacing.xs))
            content()
            ForgePrimaryButton(button, busy = false, action = onSubmit)
        }
    }
}

@Composable
internal fun LoginScreen(onSignIn: () -> Unit, onForgotPassword: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    AccountPage("Sign in", "Enter your details to continue to Forge Coach.", "Sign in", onSignIn) {
        ForgeField("Email address", email, { email = it }, ForgeIcon.MAIL, KeyboardType.Email)
        ForgeField("Password", password, { password = it }, ForgeIcon.LOCK, KeyboardType.Password)
        TextButton(onClick = onForgotPassword) {
            Text("Forgot password?", color = Forge.colors.accent, fontSize = Forge.type.body)
        }
    }
}

@Composable
internal fun ForgotPasswordScreen(onSubmit: () -> Unit) {
    var email by remember { mutableStateOf("") }
    AccountPage("Forgot password", "Enter the email address for your Forge Coach account.", "Submit", onSubmit) {
        ForgeField("Email address", email, { email = it }, ForgeIcon.MAIL, KeyboardType.Email)
    }
}

@Composable
internal fun ResetPasswordScreen(onReset: () -> Unit) {
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    AccountPage("Reset password", "Enter and confirm your new password.", "Reset password", onReset) {
        ForgeField("New password", password, { password = it }, ForgeIcon.LOCK, KeyboardType.Password)
        ForgeField("Confirm password", confirmation, { confirmation = it }, ForgeIcon.LOCK, KeyboardType.Password)
    }
}

@Preview(name = "Login · narrow", widthDp = 320, heightDp = 640)
@Preview(name = "Login · phone", widthDp = 390, heightDp = 800)
@Composable
private fun LoginPreview() = ForgeTheme { LoginScreen({}, {}) }

@Preview(name = "Forgot password · narrow", widthDp = 320, heightDp = 640)
@Preview(name = "Forgot password · phone", widthDp = 390, heightDp = 800)
@Composable
private fun ForgotPasswordPreview() = ForgeTheme { ForgotPasswordScreen {} }

@Preview(name = "Reset password · narrow", widthDp = 320, heightDp = 640)
@Preview(name = "Reset password · phone", widthDp = 390, heightDp = 800)
@Composable
private fun ResetPasswordPreview() = ForgeTheme { ResetPasswordScreen {} }
