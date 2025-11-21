package com.csmayur.carrental.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.csmayur.carrental.model.UserPrefs
import com.csmayur.carrental.viewmodel.CarViewModel
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserHomeScreen(
    navController: NavController,
    viewModel: CarViewModel = viewModel()
) {

    val carList by viewModel.cars.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadAllCars()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Available Cars") },
                actions = {

                    val context = LocalContext.current
                    val userEmail = UserPrefs.getEmail(context)
                    var unreadCount by remember { mutableStateOf(0) }

                    LaunchedEffect(Unit) {
                        FirebaseFirestore.getInstance()
                            .collection("messages")
                            .whereEqualTo("to", userEmail)
                            .addSnapshotListener { snapshot, _ ->
                                unreadCount = snapshot?.size() ?: 0
                            }
                    }

                    Box {
                        IconButton(onClick = {
                            navController.navigate("notifications")
                        }) {
                            Icon(
                                Icons.Default.Notifications,
                                contentDescription = "Notifications"
                            )
                        }

                        if (unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .align(Alignment.TopEnd)
                                    .padding(end = 4.dp)
                                    .background(Color.Red, CircleShape)
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
        ) {

            // ---------------- HEADER ----------------
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF0D47A1), Color(0xFF1976D2))
                        )
                    )
            ) {
                Text(
                    "Find Your Perfect Ride",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (carList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No cars available!",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(carList) { car ->
                        Card(
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    navController.navigate("carDetails/${car.carId}")
                                },
                            elevation = CardDefaults.cardElevation(8.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    car.carName,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text("Company: ${car.company}", fontSize = 16.sp)
                                Text("Model: ${car.model}", fontSize = 16.sp)
                                Text("Price/Day: ₹${car.price}", fontSize = 16.sp)
                                Text("Seats: ${car.seats}", fontSize = 16.sp)

                                Spacer(modifier = Modifier.height(12.dp))

                                Button(
                                    onClick = {
                                        navController.navigate("carDetails/${car.carId}")
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("View Details")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
