package com.example.drawingapplication.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.launch
import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.text.font.FontWeight

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit
) {
    val auth = Firebase.auth
    val scope = rememberCoroutineScope()

    var email by remember { mutableStateOf("")}
    var password by remember { mutableStateOf("") }
    var user by remember { mutableStateOf(auth.currentUser) }
    var message by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Drawing App",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Text(
                text = "Login",
                fontSize = 24.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (user == null) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (isLoading) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = {
                            scope.launch {
                                if (email.isNotBlank() && password.isNotBlank()) {
                                    isLoading = true
                                    message = ""
                                    try {
                                        auth.signInWithEmailAndPassword(email, password).await()
                                        user = auth.currentUser
                                        message = "Login successful"
                                        // Add small delay to ensure state is updated
                                        kotlinx.coroutines.delay(500)
                                        onLoginSuccess()
                                    } catch (e: Exception) {
                                        Log.e("Login", "Failed", e)
                                        message = "Login failed: ${e.localizedMessage}"
                                    } finally {
                                        isLoading = false
                                    }
                                } else {
                                    message = "Email and password cannot be empty"
                                }
                            }
                        },
                        enabled = !isLoading
                    ) {
                        Text("Sign In")
                    }

                    Button(
                        onClick = {
                            scope.launch {
                                if (email.isNotBlank() && password.isNotBlank()) {
                                    isLoading = true
                                    message = ""
                                    try {
                                        auth.createUserWithEmailAndPassword(email, password).await()
                                        user = auth.currentUser
                                        message = "Sign-up successful"
                                        // Add small delay to ensure state is updated
                                        kotlinx.coroutines.delay(500)
                                        onLoginSuccess()
                                    } catch (e: Exception) {
                                        Log.e("SignUp", "Failed", e)
                                        message = "Sign-up failed: ${e.localizedMessage}"
                                    } finally {
                                        isLoading = false
                                    }
                                } else {
                                    message = "Email and password cannot be empty"
                                }
                            }
                        },
                        enabled = !isLoading
                    ) {
                        Text("Sign up")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                if (message.isNotBlank()) {
                    Text(
                        text = message,
                        color = if (message.contains("successful", ignoreCase = true)) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            } else {
                Text("Welcome back, ${user!!.email ?: "User"}", fontSize = 20.sp)
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(onClick = {
                        // Add small delay for smoother transition
                        scope.launch {
                            kotlinx.coroutines.delay(300)
                            onLoginSuccess()
                        }
                    }) {
                        Text("Continue to App")
                    }

                    Button(onClick = {
                        auth.signOut()
                        user = null
                        email = ""
                        password = ""
                        message = ""
                    }) {
                        Text("Change User")
                    }
                }
            }
        }
    }
}