package com.csmayur.carrental.view

import android.widget.Space
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.csmayur.carrental.model.UserPrefs
import com.csmayur.carrental.utils.FirestoreRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun LoginScreen(navController: NavController) {

    val repo = FirestoreRepository()

    var selectedRole by remember { mutableStateOf("user") }  // user / owner
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(text = "Login", fontSize = 26.sp)

        Spacer(modifier = Modifier.height(20.dp))

        // Role Toggle
        Row(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                modifier = Modifier.weight(1f),
                onClick = { selectedRole = "user" }) {
                Text("User")
            }

            Spacer(modifier = Modifier.width(10.dp))

            OutlinedButton(
                modifier = Modifier.weight(1f),
                onClick = { selectedRole = "owner" }) {
                Text("Owner")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedButton(
            modifier = Modifier.fillMaxWidth().height(50.dp),
            onClick = {
                CoroutineScope(Dispatchers.IO).launch {
                    val success = repo.loginUser(email, password, selectedRole)

                    withContext(Dispatchers.Main) {
                        if (success) {
                            UserPrefs.saveEmail(context = navController.context, email = email)
                            if (selectedRole == "owner") {
                                navController.navigate("ownerHome/$email")
                            } else {
                                navController.navigate("userHome")
                            }
                        } else {
                            errorMessage = "Invalid email or password!"
                        }
                    }
                }
            }
        ) {
            Text("Login")
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (errorMessage.isNotEmpty()) {
            Text(errorMessage, color = Color.Red)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Don't have an account? Register",
            modifier = Modifier.clickable {
                navController.navigate("registerScreen")
            }
        )
    }
}
