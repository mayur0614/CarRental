package com.csmayur.carrental.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.csmayur.carrental.viewmodel.BookingViewModel
import kotlinx.coroutines.launch
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerHomeScreen(navController: NavController, ownerEmail: String = "owner@gmail.com") {

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val bookingViewModel = androidx.lifecycle.viewmodel.compose.viewModel<BookingViewModel>()
    val bookingList by bookingViewModel.bookings.collectAsState()

    // Load bookings on screen start
    LaunchedEffect(Unit) {
        bookingViewModel.loadPendingBookings(ownerEmail)
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text("Menu", modifier = Modifier.padding(16.dp), fontSize = 22.sp)

                NavigationDrawerItem(
                    label = { Text("Profile") },
                    selected = false,
                    onClick = { /* TODO */ }
                )
                NavigationDrawerItem(
                    label = { Text("My Cars") },
                    selected = false,
                    onClick = { navController.navigate("myCars/$ownerEmail") }
                )
                NavigationDrawerItem(
                    label = { Text("Notifications") },
                    selected = false,
                    onClick = { /* TODO */ }
                )
                NavigationDrawerItem(
                    label = { Text("Logout") },
                    selected = false,
                    onClick = { navController.navigate("login") }
                )
            }
        }
    ) {

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Car Owner Dashboard") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    }
                )
            }
        ) { paddingValues ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                Text("Pending Booking Requests", fontSize = 20.sp)

                Spacer(modifier = Modifier.height(20.dp))

                if (bookingList.isEmpty()) {
                    Text("No pending requests", fontSize = 16.sp)
                } else {
                    LazyColumn {
                        items(bookingList) { booking ->

                            BookingItem(
                                name = booking.userEmail,
                                carName = booking.carId, // or fetch actual car name
                                onAccept = {
                                    bookingViewModel.updateStatus(
                                        booking.bookingId,
                                        "approved",
                                        ownerEmail
                                    )
                                },
                                onReject = {
                                    bookingViewModel.updateStatus(
                                        booking.bookingId,
                                        "rejected",
                                        ownerEmail
                                    )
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
fun BookingItem(
    name: String,
    carName: String,
    onAccept: () -> Unit,
    onReject: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp)
    ) {
        Text("User: $name", fontSize = 18.sp)
        Text("Car: $carName", fontSize = 16.sp)

        Row {
            OutlinedButton(
                onClick = onAccept,
                modifier = Modifier.weight(1f)
            ) {
                Text("Approve")
            }

            Spacer(modifier = Modifier.width(8.dp))

            OutlinedButton(
                onClick = onReject,
                modifier = Modifier.weight(1f)
            ) {
                Text("Reject")
            }
        }
    }
}