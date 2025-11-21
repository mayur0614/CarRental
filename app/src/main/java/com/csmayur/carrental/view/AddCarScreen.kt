package com.csmayur.carrental.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore
import com.csmayur.carrental.model.Car

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCarScreen(navController: NavController, ownerEmail: String) {

    var carName by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }

    var seats by remember { mutableStateOf("4") }
    var transmission by remember { mutableStateOf("Manual") }
    var manufactureYear by remember { mutableStateOf("2020") }
    var fuelType by remember { mutableStateOf("Petrol") }

    var pickupLocation by remember { mutableStateOf("") }
    var latitude by remember { mutableStateOf("") }
    var longitude by remember { mutableStateOf("") }

    val firestore = FirebaseFirestore.getInstance()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Add New Car") }) }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            item {
                OutlinedTextField(
                    value = carName, onValueChange = { carName = it },
                    label = { Text("Car Name") }, modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = company, onValueChange = { company = it },
                    label = { Text("Company") }, modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = model, onValueChange = { model = it },
                    label = { Text("Model") }, modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = price, onValueChange = { price = it },
                    label = { Text("Price Per Day") }, modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = seats, onValueChange = { seats = it },
                    label = { Text("Number of Seats") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                DropdownField(
                    label = "Transmission Type",
                    value = transmission,
                    options = listOf("Manual", "Automatic"),
                    onSelect = { transmission = it }
                )
            }

            item {
                DropdownField(
                    label = "Fuel Type",
                    value = fuelType,
                    options = listOf("Petrol", "Diesel", "CNG", "EV", "Hybrid"),
                    onSelect = { fuelType = it }
                )
            }

            item {
                OutlinedTextField(
                    value = manufactureYear, onValueChange = { manufactureYear = it },
                    label = { Text("Manufacture Year (e.g., 2019)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = pickupLocation, onValueChange = { pickupLocation = it },
                    label = { Text("Pickup Location") }, modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedTextField(
                        value = latitude, onValueChange = { latitude = it },
                        label = { Text("Latitude") },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(10.dp))
                    OutlinedTextField(
                        value = longitude, onValueChange = { longitude = it },
                        label = { Text("Longitude") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Spacer(Modifier.height(20.dp))
            }

            item {
                Button(
                    onClick = {

                        val carData = Car(
                            carId = firestore.collection("cars").document().id,
                            ownerEmail = ownerEmail,
                            carName = carName,
                            company = company,
                            model = model,
                            price = price,
                            seats = seats.toIntOrNull() ?: 4,
                            transmission = transmission,
                            manufactureYear = manufactureYear.toIntOrNull() ?: 2020,
                            fuelType = fuelType,
                            pickupLocation = pickupLocation,
                            latitude = latitude.toDoubleOrNull() ?: 0.0,
                            longitude = longitude.toDoubleOrNull() ?: 0.0
                        )

                        firestore.collection("cars")
                            .document(carData.carId)
                            .set(carData)
                            .addOnSuccessListener {
                                navController.popBackStack()
                            }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Add Car")
                }
            }
        }
    }
}

@Composable
fun DropdownField(
    label: String,
    value: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            label = { Text(label) },
            modifier = Modifier.fillMaxWidth(),
            readOnly = true,
            trailingIcon = {
                IconButton(onClick = { expanded = true }) {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                }
            }
        )

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach {
                DropdownMenuItem(
                    text = { Text(it) },
                    onClick = {
                        expanded = false
                        onSelect(it)
                    }
                )
            }
        }
    }
}
