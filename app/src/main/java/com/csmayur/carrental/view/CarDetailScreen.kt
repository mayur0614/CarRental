package com.csmayur.carrental.view

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.csmayur.carrental.model.Car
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
    val bookingStatus by viewModel.currentStatus.collectAsState()
    val userEmail = UserPrefs.getEmail(context)

    var showFeatures by remember { mutableStateOf(false) }
    var showOwnerDetails by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadCarDetails(carId)
        viewModel.checkBookingStatus(carId, userEmail)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Car Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->

        if (car == null || owner == null) {
            Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFF5F5F5)),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ---------------- HEADER ----------------
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .background(
                            brush = Brush.verticalGradient(
                                listOf(Color(0xFF0D47A1), Color(0xFF1976D2))
                            )
                        )
                ) {
                    Text(
                        car!!.carName,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    )
                }
            }

            // ---------------- BASIC INFO ----------------
            item {
                InfoCard(title = "Car Information") {
                    DetailIconRow(Icons.Default.DirectionsCar, "Company", car!!.company)
                    DetailIconRow(Icons.Default.Build, "Model", car!!.model)
                    DetailIconRow(Icons.Default.AttachMoney, "Price/Day", "₹${car!!.price}")
                    DetailIconRow(Icons.Default.Person, "Seats", "${car!!.seats}")
                }
            }

            // ---------------- FEATURES ----------------
            item {
                ExpandableCard(
                    title = "Car Features",
                    expanded = showFeatures,
                    onToggle = { showFeatures = !showFeatures }
                ) {
                    DetailIconRow(Icons.Default.Settings, "Transmission", car!!.transmission)
                    DetailIconRow(Icons.Default.LocalGasStation, "Fuel Type", car!!.fuelType)
                    DetailIconRow(Icons.Default.CalendarMonth, "Manufacture Year", "${car!!.manufactureYear}")
                }
            }

            // ---------------- OWNER ----------------
            item {
                ExpandableCard(
                    title = "Owner Details",
                    expanded = showOwnerDetails,
                    onToggle = { showOwnerDetails = !showOwnerDetails }
                ) {
                    DetailIconRow(Icons.Default.Person, "Name", owner!!.name)
                    DetailIconRow(Icons.Default.Email, "Email", owner!!.email)
                    DetailIconRow(Icons.Default.Phone, "Phone", owner!!.phone)
                }
            }

            // ---------------- LOCATION ----------------
            item {
                InfoCard(title = "Pickup Location") {
                    DetailIconRow(
                        icon = Icons.Default.LocationOn,
                        label = "Location",
                        value = car!!.pickupLocation,
                        onClick = {
                            openMap(context, car!!.latitude, car!!.longitude)
                        }
                    )
                    DetailIconRow(Icons.Default.Map, "Latitude", car!!.latitude.toString())
                    DetailIconRow(Icons.Default.Map, "Longitude", car!!.longitude.toString())
                }
            }

            // ---------------- BOOKING (SCROLLABLE) ----------------
            item {
                Spacer(Modifier.height(10.dp))

                CarBookingBar(
                    car = car,
                    bookingStatus = bookingStatus,
                    onRequest = { viewModel.sendBookingRequest(carId, userEmail) },
                    navController
                )

                Spacer(Modifier.height(30.dp))
            }
        }
    }
}

fun openMap(context: android.content.Context, latitude: Double, longitude: Double) {
    val uri = android.net.Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude")
    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, uri)
    intent.setPackage("com.google.android.apps.maps")

    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        val browserIntent = android.content.Intent(
            android.content.Intent.ACTION_VIEW,
            android.net.Uri.parse("https://www.google.com/maps/search/?api=1&query=$latitude,$longitude")
        )
        context.startActivity(browserIntent)
    }
}

/* ----------------------------- COMPONENTS ----------------------------- */

@Composable
fun DetailIconRow(
    icon: ImageVector,
    label: String,
    value: String,
    onClick: (() -> Unit)? = null
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .let {
                if (onClick != null) it.clickable { onClick() }
                else it
            },
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row {
            Icon(icon, contentDescription = null, tint = Color(0xFF1976D2))
            Spacer(Modifier.width(8.dp))
            Text(label, fontSize = 16.sp)
        }

        Text(
            value,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color = if (onClick != null) Color.Blue else Color.Unspecified
        )
    }
}

@Composable
fun InfoCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun ExpandableCard(title: String, expanded: Boolean, onToggle: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Card(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable { onToggle() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Icon(
                    if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column { content() }
            }
        }
    }
}

@Composable
fun CarBookingBar(
    car: Car?,
    bookingStatus: String,
    onRequest: () -> Unit,
    navController: NavController
) {
    if (car == null) return

    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(12.dp)
    ) {

        when (bookingStatus) {

            "none" -> {
                Button(
                    onClick = {
                        navController.navigate("bookingOptions/${car.carId}")
                    }
,
                            modifier = Modifier.fillMaxWidth(),
                    enabled = car.isAvailable
                ) {
                    Text("Request to Book")
                }
            }

            "pending" -> StatusBanner("⏳ Waiting for Approval", Color(0xFFFF9800))

            "approved" -> StatusBanner("✔ Booking Approved", Color(0xFF4CAF50))

            "rejected" -> StatusBanner("❌ Request Rejected", Color.Red)
        }
    }
}

@Composable
fun StatusBanner(text: String, color: Color) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.2f))
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = color, fontWeight = FontWeight.Bold)
    }
}
