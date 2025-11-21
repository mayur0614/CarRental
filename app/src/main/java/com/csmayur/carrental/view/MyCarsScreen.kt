package com.csmayur.carrental.view

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.csmayur.carrental.model.Car
import com.csmayur.carrental.viewmodel.CarViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyCarsScreen(navController: NavController, ownerEmail: String) {

    val viewModel = androidx.lifecycle.viewmodel.compose.viewModel<CarViewModel>()
    val carList by viewModel.cars.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadOwnerCars(ownerEmail)
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("My Cars") })
        },

        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    navController.navigate("addCar/$ownerEmail")
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Car")
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            if (carList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No cars added yet.\nClick + to add your first car.",
                        fontSize = 18.sp
                    )
                }
            } else {
                LazyColumn {
                    items(carList) { car ->
                        CarItem(car = car)
                    }
                }
            }
        }
    }
}
@Composable
fun CarItem(
    car: Car,
    showActions: Boolean = true,    // NEW
    onClick: () -> Unit = {},
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {}
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Text(car.carName, fontSize = 20.sp)
            Text("Company: ${car.company}")
            Text("Model: ${car.model}")
            Text("Price/Day: ₹${car.price}")
            Text("Available: ${if (car.isAvailable) "Yes" else "No"}")

            // --------- SHOW BUTTONS ONLY IF OWNER ----------
            if (showActions) {
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(onClick = onEdit) {
                        Text("Edit")
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    OutlinedButton(onClick = onDelete) {
                        Text("Delete")
                    }
                }
            }
        }
    }
}


