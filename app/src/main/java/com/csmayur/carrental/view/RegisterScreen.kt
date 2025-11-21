package com.csmayur.carrental.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.csmayur.carrental.utils.FirestoreRepository
import kotlinx.coroutines.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(navController: NavController) {

    val repo = FirestoreRepository()

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("user") }

    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFF3F6FB), Color.White)
                    )
                )
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Card(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text("Register", fontSize = 28.sp, color = Color(0xFF0D47A1))

                    // ========= NAME =========
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // ========= EMAIL =========
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        modifier = Modifier.fillMaxWidth(),
                        isError = email.isNotBlank() &&
                                !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
                    )
                    if (email.isNotBlank() &&
                        !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
                    ) {
                        Text("Invalid Email", color = Color.Red, fontSize = 12.sp)
                    }

                    // ========= PHONE =========
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone Number") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // ========= PASSWORD =========
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        modifier = Modifier.fillMaxWidth(),
                        visualTransformation =
                            if (passwordVisible) VisualTransformation.None
                            else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = {
                                passwordVisible = !passwordVisible
                            }) {
                                Icon(
                                    if (passwordVisible) Icons.Default.Visibility
                                    else Icons.Default.VisibilityOff,
                                    contentDescription = null
                                )
                            }
                        }
                    )

                    // ========= ROLE TOGGLE =========
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RoleChip(
                            text = "User",
                            selected = selectedRole == "user"
                        ) { selectedRole = "user" }

                        RoleChip(
                            text = "Car Owner",
                            selected = selectedRole == "owner"
                        ) { selectedRole = "owner" }
                    }

                    Spacer(Modifier.height(10.dp))

                    // ========= REGISTER BUTTON =========
                    Button(
                        onClick = {
                            if (name.isBlank() ||
                                email.isBlank() ||
                                password.isBlank()
                            ) {
                                CoroutineScope(Dispatchers.Main).launch {
                                    snackbarHostState.showSnackbar("Please fill all required fields")
                                }
                                return@Button
                            }

                            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                                CoroutineScope(Dispatchers.Main).launch {
                                    snackbarHostState.showSnackbar("Enter a valid email")
                                }
                                return@Button
                            }

                            isLoading = true

                            CoroutineScope(Dispatchers.IO).launch {

                                val success = if (selectedRole == "owner") {
                                    repo.registerOwner(name, email, password, phone)
                                } else {
                                    repo.registerUser(name, email, password, phone)
                                }

                                withContext(Dispatchers.Main) {
                                    isLoading = false

                                    if (success) {
                                        snackbarHostState.showSnackbar("Registration Successful!")

                                        navController.navigate("loginScreen") {
                                            popUpTo(0) { inclusive = true }
                                        }

                                    } else {
                                        snackbarHostState.showSnackbar("Registration Failed!")
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        } else {
                            Text("Register", fontSize = 18.sp)
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // ========= LOGIN NAVIGATION =========
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text("Already have an account? ")
                        Text(
                            "Login",
                            color = Color.Blue,
                            modifier = Modifier.clickable {
                                navController.navigate("loginScreen")
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RowScope.RoleChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg = if (selected) Color(0xFF0D47A1) else Color(0xFFE3F2FD)
    val txtColor = if (selected) Color.White else Color(0xFF0D47A1)

    Button(
        onClick = onClick,
        modifier = Modifier.weight(1f),
        colors = ButtonDefaults.buttonColors(containerColor = bg),
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(text, color = txtColor)
    }
}

