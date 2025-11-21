package com.csmayur.carrental.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import java.text.SimpleDateFormat
import java.util.*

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
                .padding(16.dp)
                .fillMaxSize()
        ) {

            // No taluka or date filter now —
            // because your Car model does NOT contain those fields anymore.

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
                            showActions = false,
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
