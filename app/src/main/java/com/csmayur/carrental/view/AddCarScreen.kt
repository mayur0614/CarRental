package com.csmayur.carrental.view


import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.csmayur.carrental.utils.FirestoreRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCarScreen(navController: NavController, ownerEmail: String) {

    var carName by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val repo = FirestoreRepository()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add New Car") }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            OutlinedTextField(
                value = carName,
                onValueChange = { carName = it },
                label = { Text("Car Name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = company,
                onValueChange = { company = it },
                label = { Text("Company") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = model,
                onValueChange = { model = it },
                label = { Text("Model") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = price,
                onValueChange = { price = it },
                label = { Text("Price per Day") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (isLoading) {
                CircularProgressIndicator()
            }

            OutlinedButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                onClick = {

                    if (carName.isNotEmpty() && company.isNotEmpty() &&
                        model.isNotEmpty() && price.isNotEmpty()
                    ) {
                        isLoading = true

                        CoroutineScope(Dispatchers.IO).launch {

                            val success = repo.addCar(
                                ownerEmail,
                                carName,
                                company,
                                model,
                                price
                            )

                            withContext(Dispatchers.Main) {
                                isLoading = false
                                if (success) {
                                    message = "Car added successfully!"
                                    navController.navigate("myCars/$ownerEmail")
                                } else {
                                    message = "Failed to add car!"
                                }
                            }
                        }
                    } else {
                        message = "Please fill all fields"
                    }
                }
            ) {
                Text("Add Car")
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (message.isNotEmpty()) {
                Text(message, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
