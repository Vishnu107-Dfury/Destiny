package com.viznu.destiny.feature.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.viznu.destiny.data.auth.AuthService
import com.viznu.destiny.ui.components.DestinyBirdLogo
import com.viznu.destiny.ui.components.DestinyPrimaryButton
import com.viznu.destiny.ui.components.DestinySecondaryButton
import com.viznu.destiny.ui.components.DestinySignatureWordmark
import com.viznu.destiny.ui.theme.DestinyThemeTokens
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onRegisterClick: () -> Unit,
    prefillEmail: String = "",
    initialStatusMessage: String? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var email by remember(prefillEmail) { mutableStateOf(prefillEmail) }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var statusMessage by remember(initialStatusMessage) { mutableStateOf(initialStatusMessage) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = androidx.compose.ui.graphics.Color.Transparent
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(28.dp))

            // Block 1: Redesigned Destiny Logo + Signature Wordmark
            DestinyBirdLogo(size = 96.dp)

            Spacer(modifier = Modifier.height(14.dp))

            DestinySignatureWordmark()

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Sign in to your India travel companion",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Transparent Foggy Raindrop Glass Box for Sign-In Form (blurred mist + droplets scoped strictly to the box)
            val fogShape = RoundedCornerShape(28.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(fogShape)
            ) {
                // Soft neutral translucent fog mist backdrop (no bluish tint)
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .blur(26.dp)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.11f),
                                    Color.White.copy(alpha = 0.05f),
                                    Color.Black.copy(alpha = 0.16f)
                                )
                            )
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.13f),
                                        Color.White.copy(alpha = 0.03f),
                                        Color.Transparent
                                    ),
                                    center = Offset(240f, 160f),
                                    radius = 680f
                                )
                            )
                    )
                }

                // Transparent condensation & raindrops overlay on frosted glass
                Canvas(modifier = Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height

                    // Raindrop streaks gently sliding down the misty pane
                    val streaks = listOf(
                        Triple(0.14f, 0.10f, 0.11f),
                        Triple(0.84f, 0.14f, 0.14f),
                        Triple(0.28f, 0.44f, 0.09f),
                        Triple(0.73f, 0.56f, 0.12f),
                        Triple(0.49f, 0.72f, 0.10f)
                    )
                    streaks.forEach { (fx, fy, lenFrac) ->
                        val x = w * fx
                        val yStart = h * fy
                        val yEnd = yStart + h * lenFrac
                        drawLine(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.22f),
                                    Color.White.copy(alpha = 0.34f)
                                ),
                                startY = yStart,
                                endY = yEnd
                            ),
                            start = Offset(x, yStart),
                            end = Offset(x, yEnd),
                            strokeWidth = 2.2f,
                            cap = StrokeCap.Round
                        )
                    }

                    // Translucent water droplets with top specular reflection & soft drop shadow
                    val drops = listOf(
                        Triple(0.14f, 0.21f, 8.5f),
                        Triple(0.84f, 0.28f, 10.0f),
                        Triple(0.28f, 0.53f, 7.5f),
                        Triple(0.73f, 0.68f, 9.0f),
                        Triple(0.49f, 0.82f, 8.0f),
                        Triple(0.08f, 0.38f, 4.5f),
                        Triple(0.21f, 0.08f, 5.0f),
                        Triple(0.39f, 0.13f, 4.0f),
                        Triple(0.62f, 0.09f, 5.5f),
                        Triple(0.91f, 0.43f, 4.5f),
                        Triple(0.16f, 0.76f, 5.0f),
                        Triple(0.88f, 0.86f, 5.5f),
                        Triple(0.60f, 0.41f, 4.0f),
                        Triple(0.43f, 0.29f, 3.8f),
                        Triple(0.93f, 0.12f, 3.8f),
                        Triple(0.06f, 0.64f, 4.2f),
                        Triple(0.67f, 0.90f, 4.2f),
                        Triple(0.33f, 0.89f, 3.6f)
                    )
                    drops.forEach { (fx, fy, r) ->
                        val cx = w * fx
                        val cy = h * fy
                        val rx = r * 0.9f
                        val ry = r * 1.15f
                        // Subtle shadow under droplet
                        drawOval(
                            color = Color.Black.copy(alpha = 0.20f),
                            topLeft = Offset(cx - rx + 1.2f, cy - ry + 2.0f),
                            size = Size(rx * 2f, ry * 2f)
                        )
                        // Clear droplet body
                        drawOval(
                            color = Color.White.copy(alpha = 0.10f),
                            topLeft = Offset(cx - rx, cy - ry),
                            size = Size(rx * 2f, ry * 2f)
                        )
                        // Delicate rim
                        drawOval(
                            color = Color.White.copy(alpha = 0.28f),
                            topLeft = Offset(cx - rx, cy - ry),
                            size = Size(rx * 2f, ry * 2f),
                            style = Stroke(width = 1.0f)
                        )
                        // Top-left specular catchlight
                        drawCircle(
                            color = Color.White.copy(alpha = 0.52f),
                            radius = r * 0.28f,
                            center = Offset(cx - rx * 0.32f, cy - ry * 0.34f)
                        )
                    }
                }

                // Neutral frosted rim border
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .border(
                            border = BorderStroke(
                                width = 1.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.34f),
                                        Color.White.copy(alpha = 0.10f),
                                        Color.White.copy(alpha = 0.24f)
                                    )
                                )
                            ),
                            shape = fogShape
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp)
                ) {
                    // Block 3: Inputs Form
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email address") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Email, contentDescription = null)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.32f),
                            focusedContainerColor = Color.White.copy(alpha = 0.08f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.04f)
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Lock, contentDescription = null)
                },
                trailingIcon = {
                    IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                        Icon(
                            imageVector = if (isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (isPasswordVisible) "Hide password" else "Show password"
                        )
                    }
                },
                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.32f),
                    focusedContainerColor = Color.White.copy(alpha = 0.08f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.04f)
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onRegisterClick
                ) {
                    Text(
                        text = "Register",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                TextButton(
                    onClick = {
                        if (!AuthService.isValidRealEmail(email)) {
                            errorMessage = "Enter a valid email address first to reset password."
                        } else {
                            scope.launch {
                                isLoading = true
                                errorMessage = null
                                statusMessage = null
                                AuthService.sendPasswordReset(email)
                                    .onSuccess { statusMessage = "Password reset email sent." }
                                    .onFailure { errorMessage = it.localizedMessage ?: "Could not send reset email." }
                                isLoading = false
                            }
                        }
                    }
                ) {
                    Text(
                        text = "Forgot password?",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (statusMessage != null) {
                Text(
                    text = statusMessage!!,
                    color = DestinyThemeTokens.extendedColors.settledGreen,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Block 4: Actions (Sign In + Google button; single active session per email)
            DestinyPrimaryButton(
                text = "Sign In",
                onClick = {
                    if (!AuthService.isValidRealEmail(email)) {
                        errorMessage = "Please enter a valid email address (no random words or invalid domains)."
                        return@DestinyPrimaryButton
                    }
                    if (password.length < 6) {
                        errorMessage = "Password must be at least 6 characters."
                        return@DestinyPrimaryButton
                    }
                    scope.launch {
                        isLoading = true
                        errorMessage = null
                        statusMessage = null
                        val result = AuthService.signInWithEmail(context, email, password)
                        isLoading = false
                        result
                            .onSuccess { onAuthSuccess() }
                            .onFailure { errorMessage = it.localizedMessage ?: "Sign in failed." }
                    }
                },
                isLoading = isLoading
            )

            Spacer(modifier = Modifier.height(12.dp))

            DestinySecondaryButton(
                text = "Continue with Google",
                onClick = {
                    if (isLoading) return@DestinySecondaryButton
                    scope.launch {
                        isLoading = true
                        errorMessage = null
                        statusMessage = null
                        val result = AuthService.signInWithGoogle(context)
                        isLoading = false
                        result
                            .onSuccess { onAuthSuccess() }
                            .onFailure { errorMessage = it.localizedMessage ?: "Google Sign-In failed." }
                    }
                }
            )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
