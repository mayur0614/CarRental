package com.csmayur.carrental.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.csmayur.carrental.viewmodel.BookingViewModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerHomeScreen(navController: NavController, ownerEmail: String) {

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val bookingViewModel = androidx.lifecycle.viewmodel.compose.viewModel<BookingViewModel>()
    val bookingList by bookingViewModel.bookings.collectAsState()

    LaunchedEffect(Unit) {
        bookingViewModel.loadPendingBookings(ownerEmail)
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {

                Text(
                    "Menu",
                    fontSize = 22.sp,
                    modifier = Modifier.padding(16.dp),
                    fontWeight = FontWeight.Bold
                )

                // ⭐ REQUESTS (HOME)
                NavigationDrawerItem(
                    label = { Text("Requests") },
                    selected = true,
                    onClick = {
                        scope.launch {
                            drawerState.close()
                            kotlinx.coroutines.delay(120)
                            navController.navigate("ownerHome/$ownerEmail") {
                                launchSingleTop = true
                            }
                        }
                    },
                    icon = { Icon(Icons.Default.Notifications, contentDescription = null) }
                )

                // PROFILE
                NavigationDrawerItem(
                    label = { Text("Profile") },
                    selected = false,
                    onClick = {
                        navController.navigate("ownerProfile/$ownerEmail")
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Person, contentDescription = null) }
                )

                // MY CARS
                NavigationDrawerItem(
                    label = { Text("My Cars") },
                    selected = false,
                    onClick = {
                        navController.navigate("myCars/$ownerEmail") {
                            launchSingleTop = true
                        }
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.DirectionsCar, contentDescription = null) }
                )

                // LOGOUT
                NavigationDrawerItem(
                    label = { Text("Logout") },
                    selected = false,
                    onClick = {
                        navController.navigate("logoutScreen")
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.ExitToApp, contentDescription = null) }
                )
            }
        }
    ) {

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Car Owner Dashboard") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF0D47A1),
                        titleContentColor = Color.White
                    ),
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.White)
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



                Spacer(modifier = Modifier.height(16.dp))

                if (bookingList.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No pending requests", fontSize = 18.sp, color = Color.Gray)
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(bookingList) { booking ->
                            BookingItemCard(
                                bookingId = booking.bookingId,
                                carId = booking.carId,
                                userEmail = booking.userEmail,
                                onAccept = {
                                    bookingViewModel.updateStatus(booking.bookingId, "approved", ownerEmail)
                                },
                                onReject = {
                                    bookingViewModel.updateStatus(booking.bookingId, "rejected", ownerEmail)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BookingItemCard(
    bookingId: String,
    carId: String,
    userEmail: String,
    onAccept: () -> Unit,
    onReject: () -> Unit
) {

    var carName by remember { mutableStateOf("Loading...") }

    LaunchedEffect(carId) {
        FirebaseFirestore.getInstance()
            .collection("cars")
            .document(carId)
            .get()
            .addOnSuccessListener { doc ->
                carName = doc.getString("carName") ?: "Unknown Car"
            }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text("Car: $carName", fontSize = 20.sp, color = Color(0xFF0D47A1))
            Text("Requested by: $userEmail", fontSize = 16.sp)

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Button(
                    onClick = onAccept,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) { Text("Approve") }

                Spacer(Modifier.width(12.dp))

                Button(
                    onClick = onReject,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                ) { Text("Reject") }
            }
        }
    }
}
