package com.csmayur.carrental.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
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
        topBar = {
            TopAppBar(
                title = { Text("Add Car", color = White) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0D47A1),
                    titleContentColor = White
                ),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = White
                        )
                    }
                }
            )
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {



            // MAIN CONTENT
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // CARD CONTAINER FOR ALL INPUTS
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(6.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {

                            OutlinedTextField(
                                value = carName,
                                onValueChange = { carName = it },
                                label = { Text("Car Name") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = company,
                                onValueChange = { company = it },
                                label = { Text("Company") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = model,
                                onValueChange = { model = it },
                                label = { Text("Model") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = price,
                                onValueChange = { price = it },
                                label = { Text("Price Per Day") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            // SEATS
                            OutlinedTextField(
                                value = seats,
                                onValueChange = { seats = it },
                                label = { Text("Number of Seats") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            // TRANSMISSION
                            DropdownField(
                                label = "Transmission Type",
                                value = transmission,
                                options = listOf("Manual", "Automatic"),
                                onSelect = { transmission = it }
                            )

                            // FUEL TYPE
                            DropdownField(
                                label = "Fuel Type",
                                value = fuelType,
                                options = listOf("Petrol", "Diesel", "CNG", "EV", "Hybrid"),
                                onSelect = { fuelType = it }
                            )

                            OutlinedTextField(
                                value = manufactureYear,
                                onValueChange = { manufactureYear = it },
                                label = { Text("Manufacture Year") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = pickupLocation,
                                onValueChange = { pickupLocation = it },
                                label = { Text("Pickup Location") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                OutlinedTextField(
                                    value = latitude,
                                    onValueChange = { latitude = it },
                                    label = { Text("Latitude") },
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(10.dp))
                                OutlinedTextField(
                                    value = longitude,
                                    onValueChange = { longitude = it },
                                    label = { Text("Longitude") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // ADD CAR BUTTON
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1976D2)
                        )
                    ) {
                        Text("Add Car", color = White)
                    }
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

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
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
