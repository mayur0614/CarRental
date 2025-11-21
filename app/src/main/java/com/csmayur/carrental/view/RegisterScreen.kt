package com.csmayur.carrental.view


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.RadioButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.csmayur.carrental.utils.FirestoreRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun RegisterScreen(navController: NavController) {

    val repo = FirestoreRepository()

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("user") }

    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("Register", fontSize = 26.sp)

        Spacer(modifier = Modifier.height(20.dp))

        // ------------------ Name ------------------
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Full Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        // ------------------ Email ------------------
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        // ------------------ Phone ------------------
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone Number") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        // ------------------ Password ------------------
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(15.dp))

        // ------------------ Role Selection ------------------
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = selectedRole == "user", onClick = { selectedRole = "user" })
                Text("User")
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = selectedRole == "owner", onClick = { selectedRole = "owner" })
                Text("Car Owner")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ------------------ Register Button ------------------
        OutlinedButton(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(10.dp),
            onClick = {
                if (name.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty()) {

                    CoroutineScope(Dispatchers.IO).launch {
                        val success = if (selectedRole == "owner") {
                            repo.registerOwner(name, email, password, phone)
                        } else {
                            repo.registerUser(name, email, password, phone)
                        }

                        withContext(Dispatchers.Main) {
                            if (success) {
                                message = "Registration Successful!"
                                navController.navigate("loginScreen")  // go back to login
                            } else {
                                message = "Registration Failed!"
                            }
                        }
                    }
                }
            }
        ) {
            Text("Register")
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (message.isNotEmpty()) {
            Text(message, color = Color.Green)
        }

        Spacer(modifier = Modifier.height(15.dp))

        Text(
            text = "Already have an account? Login",
            color = Color.Blue,
            modifier = Modifier.clickable {
                navController.navigate("login")
            }
        )
    }
}
