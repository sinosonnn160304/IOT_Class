package com.example.healthtracker.ui.screen

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.healthtracker.R
import com.example.healthtracker.viewmodel.SignupViewModel
import com.example.healthtracker.ui.theme.*

@SuppressLint("UnusedBoxWithConstraintsScope")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignupScreen(
    onBackToSplash: () -> Unit,       // quay lại SplashScreen
    onNavigateToLogin: () -> Unit,   // điều hướng sang LoginScreen
    signupViewModel: SignupViewModel = viewModel()
) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) } // Unused but kept for potential future use
    val context = LocalContext.current

    // Background is handled globally by AppBackground in MainActivity
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = ((screenWidth.value * 0.06f).coerceIn(16f, 32f)).dp)
    ) {
        val maxH = maxHeight

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // HEADER BACK + TITLE
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = ((maxH.value * 0.05f).coerceIn(24f, 48f)).dp,
                        bottom = ((maxH.value * 0.03f).coerceIn(16f, 32f)).dp
                    ),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = onBackToSplash,
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_back),
                        contentDescription = "Back",
                        tint = PrimaryMint
                    )
                }

                Text(
                    text = "Sign up",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
            }

            // EMAIL
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Email Address") },
                placeholder = { Text("Enter your email") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = PrimaryMint,
                    unfocusedBorderColor = CardBorder,
                    focusedLabelColor = PrimaryMint,
                    unfocusedLabelColor = TextSecondary,
                    cursorColor = PrimaryMint,
                    focusedContainerColor = SurfaceElevated,
                    unfocusedContainerColor = SurfaceElevated
                ),
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // PASSWORD
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Password") },
                placeholder = { Text("Enter your password") },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(onClick = { passwordVisible = !passwordVisible }) {
                        Text(if (passwordVisible) "Hide" else "Show", color = PrimaryMint)
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = PrimaryMint,
                    unfocusedBorderColor = CardBorder,
                    focusedLabelColor = PrimaryMint,
                    unfocusedLabelColor = TextSecondary,
                    cursorColor = PrimaryMint,
                    focusedContainerColor = SurfaceElevated,
                    unfocusedContainerColor = SurfaceElevated
                ),
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // CONFIRM PASSWORD
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Confirm Password") },
                placeholder = { Text("Confirm your password") },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(onClick = { passwordVisible = !passwordVisible }) {
                        Text(if (passwordVisible) "Hide" else "Show", color = PrimaryMint)
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = PrimaryMint,
                    unfocusedBorderColor = CardBorder,
                    focusedLabelColor = PrimaryMint,
                    unfocusedLabelColor = TextSecondary,
                    cursorColor = PrimaryMint,
                    focusedContainerColor = SurfaceElevated,
                    unfocusedContainerColor = SurfaceElevated
                ),
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // SIGN UP BUTTON
            Button(
                onClick = {
                    signupViewModel.signUpWithEmail(
                        email = email,
                        password = password,
                        onSuccess = {
                            Toast.makeText(context, "Sign up successful!", Toast.LENGTH_SHORT).show()
                            onNavigateToLogin()
                        },
                        onError = { message ->
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = email.isNotEmpty() && password.isNotEmpty() && password == confirmPassword,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryMint,
                    contentColor = OnPrimaryLight,
                    disabledContainerColor = SurfaceVariant,
                    disabledContentColor = TextTertiary
                ),
                shape = RoundedCornerShape(28.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Text(
                    "Sign Up",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // FOOTER
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Already have an account? ", color = TextSecondary)
                TextButton(
                    onClick = onNavigateToLogin,
                    modifier = Modifier.padding(0.dp)
                ) {
                    Text(
                        "Sign in now",
                        style = MaterialTheme.typography.labelLarge,
                        color = PrimaryMint
                    )
                }
            }
        }
    }
}
