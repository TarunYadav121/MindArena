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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MarkEmailRead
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
import com.example.mindarena.ui.theme.BadgeEasyBg
import com.example.mindarena.ui.theme.BadgeEasyText
import com.example.mindarena.ui.theme.DmSansFontFamily
import com.example.mindarena.ui.theme.DmSerifDisplayFontFamily
import com.example.mindarena.ui.theme.Espresso
import com.example.mindarena.ui.theme.MutedTaupe
import com.example.mindarena.ui.theme.PaperWhite
import com.example.mindarena.ui.theme.SandBorder
import com.example.mindarena.ui.theme.SelectedBackground
import com.example.mindarena.ui.theme.TagBackground
import com.example.mindarena.ui.theme.Terracotta
import com.example.mindarena.ui.theme.WarmCream

enum class AuthStep {
    SIGN_IN,
    REGISTER_FORM,
    AWAITING_EMAIL_VERIFICATION,
    FORGOT_PASSWORD_REQUEST,
    FORGOT_PASSWORD_CONFIRMATION
}

@Composable
fun AuthDialog(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    successMessage: String? = null,
    onSignIn: (email: String, pass: String) -> Unit,
    onSignUpWithVerification: (name: String, email: String, pass: String, onEmailSent: () -> Unit) -> Unit,
    onCheckEmailVerified: (email: String, pass: String, onVerified: (Boolean, String?) -> Unit) -> Unit,
    onResendVerificationEmail: (onSent: (Boolean, String?) -> Unit) -> Unit,
    onSendPasswordResetEmail: (email: String, onSent: (Boolean, String?) -> Unit) -> Unit
) {
    if (!isOpen) return

    var currentStep by remember { mutableStateOf(AuthStep.SIGN_IN) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }
    var localSuccess by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(PaperWhite)
                .border(1.dp, SandBorder, RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            // Header with Back & Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentStep != AuthStep.SIGN_IN && currentStep != AuthStep.REGISTER_FORM) {
                    IconButton(
                        onClick = {
                            localError = null
                            localSuccess = null
                            currentStep = AuthStep.SIGN_IN
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = Espresso,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(28.dp))
                }

                Text(
                    text = when (currentStep) {
                        AuthStep.SIGN_IN -> "Welcome Back"
                        AuthStep.REGISTER_FORM -> "Join MindArena"
                        AuthStep.AWAITING_EMAIL_VERIFICATION -> "Verify Email"
                        AuthStep.FORGOT_PASSWORD_REQUEST -> "Reset Password"
                        AuthStep.FORGOT_PASSWORD_CONFIRMATION -> "Email Sent"
                    },
                    color = Espresso,
                    fontSize = 22.sp,
                    fontFamily = DmSerifDisplayFontFamily
                )

                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close",
                        tint = MutedTaupe,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text(
                text = when (currentStep) {
                    AuthStep.SIGN_IN -> "Sign in to access your quizzes, live rooms, and scores."
                    AuthStep.REGISTER_FORM -> "Create your account. A verification link will be sent to your real email."
                    AuthStep.AWAITING_EMAIL_VERIFICATION -> "We have sent a verification link to $email. Please check your inbox."
                    AuthStep.FORGOT_PASSWORD_REQUEST -> "Enter your email to receive a password reset link."
                    AuthStep.FORGOT_PASSWORD_CONFIRMATION -> "Check your inbox for instructions to set your new password."
                },
                color = MutedTaupe,
                fontSize = 12.sp,
                fontFamily = DmSansFontFamily,
                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
            )

            // Global Error Alert
            val activeError = localError ?: errorMessage
            if (activeError != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Terracotta.copy(alpha = 0.12f))
                        .padding(10.dp)
                ) {
                    Text(
                        text = activeError,
                        color = Terracotta,
                        fontSize = 12.sp,
                        fontFamily = DmSansFontFamily
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Global Success Alert
            val activeSuccess = localSuccess ?: successMessage
            if (activeSuccess != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SelectedBackground)
                        .padding(10.dp)
                ) {
                    Text(
                        text = activeSuccess,
                        color = Espresso,
                        fontSize = 12.sp,
                        fontFamily = DmSansFontFamily
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // DYNAMIC INPUT FIELDS BY STEP
            when (currentStep) {
                AuthStep.SIGN_IN -> {
                    AuthInputField(
                        value = email,
                        onValueChange = { email = it; localError = null },
                        placeholder = "Email Address",
                        icon = Icons.Outlined.Email,
                        keyboardType = KeyboardType.Email
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    AuthInputField(
                        value = password,
                        onValueChange = { password = it; localError = null },
                        placeholder = "Password",
                        icon = Icons.Outlined.Lock,
                        isPassword = true
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.End)
                            .clickable {
                                localError = null
                                localSuccess = null
                                currentStep = AuthStep.FORGOT_PASSWORD_REQUEST
                            }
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
                }

                AuthStep.REGISTER_FORM -> {
                    AuthInputField(
                        value = name,
                        onValueChange = { name = it; localError = null },
                        placeholder = "Full Name",
                        icon = Icons.Outlined.Person
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    AuthInputField(
                        value = email,
                        onValueChange = { email = it; localError = null },
                        placeholder = "Email Address (e.g. name@gmail.com)",
                        icon = Icons.Outlined.Email,
                        keyboardType = KeyboardType.Email
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    AuthInputField(
                        value = password,
                        onValueChange = { password = it; localError = null },
                        placeholder = "Password (min 6 characters)",
                        icon = Icons.Outlined.Lock,
                        isPassword = true
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                AuthStep.AWAITING_EMAIL_VERIFICATION -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(WarmCream)
                            .border(1.dp, SandBorder, RoundedCornerShape(14.dp))
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(SelectedBackground),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MarkEmailRead,
                                contentDescription = null,
                                tint = Terracotta,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Verification Email Sent",
                            color = Espresso,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = DmSansFontFamily
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Open the email sent to $email and tap the verification link to activate your account.",
                            color = MutedTaupe,
                            fontSize = 12.sp,
                            fontFamily = DmSansFontFamily
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                AuthStep.FORGOT_PASSWORD_REQUEST -> {
                    AuthInputField(
                        value = email,
                        onValueChange = { email = it; localError = null },
                        placeholder = "Enter Registered Email",
                        icon = Icons.Outlined.Email,
                        keyboardType = KeyboardType.Email
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                AuthStep.FORGOT_PASSWORD_CONFIRMATION -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(WarmCream)
                            .border(1.dp, SandBorder, RoundedCornerShape(14.dp))
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MarkEmailRead,
                            contentDescription = null,
                            tint = Terracotta,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Password Reset Link Sent",
                            color = Espresso,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = DmSansFontFamily
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Please check your inbox ($email) and click the link to reset your password.",
                            color = MutedTaupe,
                            fontSize = 12.sp,
                            fontFamily = DmSansFontFamily
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // ACTION BUTTONS
            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Terracotta, modifier = Modifier.size(24.dp))
                }
            } else {
                when (currentStep) {
                    AuthStep.SIGN_IN -> {
                        PrimaryTerracottaButton(
                            text = "Sign In",
                            onClick = { onSignIn(email, password) }
                        )
                    }

                    AuthStep.REGISTER_FORM -> {
                        PrimaryTerracottaButton(
                            text = "Register & Send Verification Email",
                            onClick = {
                                localError = null
                                onSignUpWithVerification(name, email, password) {
                                    currentStep = AuthStep.AWAITING_EMAIL_VERIFICATION
                                }
                            }
                        )
                    }

                    AuthStep.AWAITING_EMAIL_VERIFICATION -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            PrimaryTerracottaButton(
                                text = "I've Verified My Email",
                                onClick = {
                                    localError = null
                                    onCheckEmailVerified(email, password) { isVerified, err ->
                                        if (isVerified) {
                                            onDismiss()
                                        } else {
                                            localError = err ?: "Email not verified yet. Please check your inbox and tap the link."
                                        }
                                    }
                                }
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onResendVerificationEmail { success, err ->
                                            if (success) {
                                                localSuccess = "Verification email resent! Check your inbox."
                                            } else {
                                                localError = err
                                            }
                                        }
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Resend Verification Email",
                                    color = Terracotta,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = DmSansFontFamily
                                )
                            }
                        }
                    }

                    AuthStep.FORGOT_PASSWORD_REQUEST -> {
                        PrimaryTerracottaButton(
                            text = "Send Password Reset Link",
                            onClick = {
                                localError = null
                                onSendPasswordResetEmail(email) { success, err ->
                                    if (success) {
                                        currentStep = AuthStep.FORGOT_PASSWORD_CONFIRMATION
                                    } else {
                                        localError = err
                                    }
                                }
                            }
                        )
                    }

                    AuthStep.FORGOT_PASSWORD_CONFIRMATION -> {
                        PrimaryTerracottaButton(
                            text = "Return to Sign In",
                            onClick = {
                                currentStep = AuthStep.SIGN_IN
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Footer Switch Link
            if (currentStep == AuthStep.SIGN_IN || currentStep == AuthStep.REGISTER_FORM) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (currentStep == AuthStep.REGISTER_FORM) "Already have an account? " else "Don't have an account? ",
                        color = MutedTaupe,
                        fontSize = 13.sp,
                        fontFamily = DmSansFontFamily
                    )
                    Text(
                        text = if (currentStep == AuthStep.REGISTER_FORM) "Sign In" else "Register",
                        color = Terracotta,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = DmSansFontFamily,
                        modifier = Modifier.clickable {
                            localError = null
                            currentStep = if (currentStep == AuthStep.REGISTER_FORM) AuthStep.SIGN_IN else AuthStep.REGISTER_FORM
                        }
                    )
                }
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
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = MutedTaupe,
                        fontSize = 13.sp,
                        fontFamily = DmSansFontFamily
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    cursorBrush = SolidColor(Espresso),
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
                    textStyle = TextStyle(
                        color = Espresso,
                        fontSize = 14.sp,
                        fontFamily = DmSansFontFamily
                    )
                )
            }
        }
    }
}
