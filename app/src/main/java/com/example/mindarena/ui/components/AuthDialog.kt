package com.example.mindarena.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.mindarena.ui.theme.DmSansFontFamily
import com.example.mindarena.ui.theme.DmSerifDisplayFontFamily
import com.example.mindarena.ui.theme.Espresso
import com.example.mindarena.ui.theme.MutedTaupe
import com.example.mindarena.ui.theme.PaperWhite
import com.example.mindarena.ui.theme.SandBorder
import com.example.mindarena.ui.theme.TagBackground
import com.example.mindarena.ui.theme.Terracotta
import com.example.mindarena.ui.theme.WarmCream

@Composable
fun AuthDialog(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    successMessage: String? = null,
    onSignIn: (email: String, pass: String) -> Unit,
    onSignUp: (name: String, email: String, pass: String) -> Unit,
    onForgotPassword: (email: String) -> Unit
) {
    if (!isOpen) return

    var isRegisterMode by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(PaperWhite)
                .border(1.dp, SandBorder, RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            // Header with Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isRegisterMode) "Join MindArena" else "Welcome Back",
                    color = Espresso,
                    fontSize = 24.sp,
                    fontFamily = DmSerifDisplayFontFamily
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close",
                        tint = MutedTaupe
                    )
                }
            }

            Text(
                text = if (isRegisterMode) "Create your account to sync scores and challenge the world." else "Sign in to access your cloud-saved challenges and stats.",
                color = MutedTaupe,
                fontSize = 12.sp,
                fontFamily = DmSansFontFamily,
                modifier = Modifier.padding(top = 4.dp, bottom = 18.dp)
            )

            // Alert Messages
            if (errorMessage != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Terracotta.copy(alpha = 0.12f))
                        .padding(10.dp)
                ) {
                    Text(
                        text = errorMessage,
                        color = Terracotta,
                        fontSize = 12.sp,
                        fontFamily = DmSansFontFamily
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (successMessage != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(WarmCream)
                        .padding(10.dp)
                ) {
                    Text(
                        text = successMessage,
                        color = Espresso,
                        fontSize = 12.sp,
                        fontFamily = DmSansFontFamily
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Input Fields
            if (isRegisterMode) {
                AuthInputField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = "Full Name",
                    icon = Icons.Outlined.Person
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            AuthInputField(
                value = email,
                onValueChange = { email = it },
                placeholder = "Email Address",
                icon = Icons.Outlined.Email,
                keyboardType = KeyboardType.Email
            )

            Spacer(modifier = Modifier.height(12.dp))

            AuthInputField(
                value = password,
                onValueChange = { password = it },
                placeholder = "Password (min 6 chars)",
                icon = Icons.Outlined.Lock,
                isPassword = true
            )

            if (!isRegisterMode) {
                Box(
                    modifier = Modifier
                        .align(Alignment.End)
                        .clickable { onForgotPassword(email) }
                        .padding(vertical = 8.dp)
                ) {
                    Text(
                        text = "Forgot password?",
                        color = Terracotta,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = DmSansFontFamily
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Action Button
            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Terracotta, modifier = Modifier.size(24.dp))
                }
            } else {
                PrimaryTerracottaButton(
                    text = if (isRegisterMode) "Create Account" else "Sign In",
                    onClick = {
                        if (isRegisterMode) {
                            onSignUp(name, email, password)
                        } else {
                            onSignIn(email, password)
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Toggle Mode Link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isRegisterMode) "Already have an account? " else "Don't have an account? ",
                    color = MutedTaupe,
                    fontSize = 13.sp,
                    fontFamily = DmSansFontFamily
                )
                Text(
                    text = if (isRegisterMode) "Sign In" else "Register",
                    color = Terracotta,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = DmSansFontFamily,
                    modifier = Modifier.clickable {
                        isRegisterMode = !isRegisterMode
                    }
                )
            }
        }
    }
}

@Composable
private fun AuthInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(TagBackground)
            .border(1.dp, SandBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MutedTaupe,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.size(10.dp))
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                cursorBrush = SolidColor(Espresso),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
                textStyle = TextStyle(
                    color = Espresso,
                    fontSize = 14.sp,
                    fontFamily = DmSansFontFamily,
                    fontWeight = FontWeight.Medium
                ),
                decorationBox = { innerTextField ->
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = MutedTaupe,
                            fontSize = 14.sp,
                            fontFamily = DmSansFontFamily
                        )
                    }
                    innerTextField()
                }
            )
        }
    }
}
