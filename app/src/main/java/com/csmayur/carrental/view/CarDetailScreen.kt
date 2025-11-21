package com.csmayur.carrental.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.csmayur.carrental.viewmodel.CarDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarDetailScreen(
    navController: NavController,
    carId: String,
    viewModel: CarDetailViewModel = viewModel(),
    isOwner: Boolean = false
) {

    val context = LocalContext.current
    val car by viewModel.car.collectAsState()
    val owner by viewModel.owner.collectAsState()
    val bookingStatus by viewModel.currentStatus.collectAsState()  // <-- IMPORTANT
    val userEmail = UserPrefs.getEmail(context)

    LaunchedEffect(true) {
        viewModel.loadCarDetails(carId)
        viewModel.checkBookingStatus(carId, userEmail)
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Car Details") }) },
        bottomBar = {
            AnimatedVisibility(visible = !isOwner && car != null) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {

                    when (bookingStatus) {

                        "none" -> {
                            Button(
                                onClick = { viewModel.sendBookingRequest(carId, userEmail) },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = car?.isAvailable == true
                            ) {
                                Text("Request to Book")
                            }
                        }

                        "pending" -> BookingTimeline(
                            title = "Waiting for Approval",
                            color = Color(0xFFFF9800),
                            progress = 0.4f,
                            subtitle = "Owner is reviewing your request"
                        )

                        "approved" -> BookingTimeline(
                            title = "Booking Approved",
                            color = Color(0xFF4CAF50),
                            progress = 1f,
                            subtitle = "You can now proceed"
                        )

                        "rejected" -> BookingTimeline(
                            title = "Request Rejected",
                            color = Color.Red,
                            progress = 1f,
                            subtitle = "Try booking another car"
                        )
                    }
                }
            }
        }
    ) { padding ->

        if (car == null || owner == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {

                // Car Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Text(car!!.carName, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        Text("Company: ${car!!.company}", fontSize = 18.sp)
                        Text("Model: ${car!!.model}", fontSize = 18.sp)
                        Text("Price Per Day: ₹${car!!.price}", fontSize = 18.sp)

                        Spacer(Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .background(
                                    if (car!!.isAvailable) Color(0xFF4CAF50) else Color.Gray,
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                if (car!!.isAvailable) "Available" else "Booked / Unavailable",
                                color = Color.White,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                // Owner Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Owner Details", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text("Name: ${owner!!.name}", fontSize = 18.sp)
                        Text("Email: ${owner!!.email}", fontSize = 18.sp)
                        Text("Phone: ${owner!!.phone}", fontSize = 18.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun BookingTimeline(title: String, color: Color, progress: Float, subtitle: String) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {

        // Car icon circle
        Box(
            modifier = Modifier
                .size(70.dp)
                .background(color, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("🚗", fontSize = 32.sp)
        }

        Spacer(Modifier.height(10.dp))

        Text(title, color = color, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, fontSize = 14.sp, color = Color.Gray)

        Spacer(Modifier.height(20.dp))

        Box(
            Modifier
                .width(240.dp)
                .height(8.dp)
                .background(Color.LightGray, RoundedCornerShape(20.dp))
        ) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .width((240 * progress).dp)
                    .background(color, RoundedCornerShape(20.dp))
            )
        }
    }
}
