package com.example.klspaint.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.klspaint.ui.theme.Background
import com.example.klspaint.ui.theme.Emphasis
import com.example.klspaint.ui.theme.Surface
import com.example.klspaint.ui.theme.onBackground
import com.example.klspaint.ui.theme.onEmphasis
import com.example.klspaint.viewmodel.AuthViewModel

@Composable
    fun LoginScreen(
        authViewModel: AuthViewModel,
        myNavController: NavHostController
    ) {
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }

        // Return to the main screen after successful authentication
        LaunchedEffect(authViewModel.currentUser) {
            if (authViewModel.currentUser != null) {
                myNavController.popBackStack()
            }
        }

        Scaffold(
            containerColor = Surface
        ) { innerPadding ->
            Column (
                modifier = Modifier
                    .fillMaxSize()
                    .background(Surface)
                    .padding(innerPadding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "KLSPaint",
                    style = MaterialTheme.typography.headlineLarge
                )
                Spacer(modifier = Modifier.height(24.dp))

                // email input
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                // password input
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),

                )

                Spacer(modifier = Modifier.height(24.dp))

                // Sign in
                Button(
                    onClick = {
                        authViewModel.signIn(email, password)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Background,
                        contentColor = onBackground
                    ),
                    enabled = !authViewModel.isLoading &&
                            email.isNotBlank() &&
                            password.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Sign In")
                }

                // Create account
                OutlinedButton(
                    onClick = {
                        authViewModel.signUp(email, password)
                    },
                    enabled = !authViewModel.isLoading &&
                            email.isNotBlank() &&
                            password.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Sign Up")
                }

                // Loading feedback
                if (authViewModel.isLoading) {
                    Spacer(modifier = Modifier.height(16.dp))
                    CircularProgressIndicator()
                }

                // Authentication error feedback
                if (authViewModel.errorMessage.isNotBlank()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = authViewModel.errorMessage,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                TextButton(
                    onClick = { myNavController.popBackStack() },
                    enabled = !authViewModel.isLoading
                ) {
                    Text("Back")
                }
            }
        }
}