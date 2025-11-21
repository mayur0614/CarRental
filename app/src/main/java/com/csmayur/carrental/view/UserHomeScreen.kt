package com.csmayur.carrental.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

    val carList by viewModel.cars.collectAsState()   // FIX 1: use cars

    LaunchedEffect(true) {
        viewModel.loadAllCars()     // load all cars from Firebase
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Available Cars") },
                actions = {

                    val context = LocalContext.current
                    val userEmail = UserPrefs.getEmail(context)
                    var unreadCount by remember { mutableStateOf(0) }

                    // Listen for unread messages
                    LaunchedEffect(Unit) {
                        FirebaseFirestore.getInstance().collection("messages")
                            .whereEqualTo("to", userEmail)
                            .addSnapshotListener { snapshot, _ ->
                                unreadCount = snapshot?.size() ?: 0
                            }
                    }

                    Box {
                        IconButton(onClick = {
                            navController.navigate("notifications")
                        }) {
                            Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                        }

                        if (unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .align(Alignment.TopEnd)
                                    .padding(end = 4.dp)
                                    .background(
                                        Color.Red,
                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                }
            )

        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxSize()
        ) {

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
                LazyColumn {
                    items(carList) { car ->
                        CarItem(
                            car = car,
                            showActions = false,   // user: no edit/delete
                            onClick = {
                                navController.navigate("carDetails/${car.carId}")
                            }
                        )
                    }
                }
            }
        }
    }
}

