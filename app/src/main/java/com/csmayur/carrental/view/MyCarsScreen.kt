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
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.csmayur.carrental.model.Car
import com.csmayur.carrental.viewmodel.CarViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyCarsScreen(navController: NavController, ownerEmail: String) {

    val viewModel = androidx.lifecycle.viewmodel.compose.viewModel<CarViewModel>()
    val carList by viewModel.cars.collectAsState()

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var showDeleteDialog by remember { mutableStateOf(false) }
    var selectedCarId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadOwnerCars(ownerEmail)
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

                NavigationDrawerItem(
                    label = { Text("Profile") },
                    selected = false,
                    onClick = {
                        navController.navigate("ownerProfile/$ownerEmail")
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Person, contentDescription = null) }
                )
                NavigationDrawerItem(
                    label = { Text("Requests") },    // or "Home"
                    selected = false,
                    onClick = {
                        navController.navigate("ownerHome/$ownerEmail") {
                            launchSingleTop = true
                            popUpTo("ownerHome/$ownerEmail") { inclusive = false }
                        }
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Notifications, contentDescription = null) }
                )
                NavigationDrawerItem(
                    label = { Text("My Cars") },
                    selected = true,
                    onClick = { scope.launch { drawerState.close() } },
                    icon = { Icon(Icons.Default.DirectionsCar, contentDescription = null) }
                )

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
                    title = { Text("My Cars") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF0D47A1),
                        titleContentColor = Color.White
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } }
                        ) {
                            Icon(
                                Icons.Default.Menu,
                                contentDescription = "Menu",
                                tint = Color.White
                            )
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { navController.navigate("addCar/$ownerEmail") },
                    containerColor = Color(0xFF1976D2)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Car", tint = Color.White)
                }
            }
        ) { padding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {



                Spacer(Modifier.height(10.dp))

                if (carList.isEmpty()) {
                    Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No cars added yet.\nTap + to add your first car.",
                            fontSize = 18.sp,
                            color = Color.Gray
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(carList) { car ->

                            CarItem(
                                car = car,
                                showActions = true,

                                onEdit = {
                                    navController.navigate("editCar/${car.carId}")
                                },

                                onDelete = {
                                    selectedCarId = car.carId
                                    showDeleteDialog = true
                                }
                            )
                        }
                    }
                }
            }

            // DELETE CAR DIALOG
            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },

                    title = { Text("Delete Car?") },

                    text = {
                        Text("Are you sure you want to permanently delete this car?")
                    },

                    confirmButton = {
                        TextButton(
                            onClick = {
                                selectedCarId?.let { viewModel.deleteCar(it) }
                                showDeleteDialog = false
                            }
                        ) {
                            Text("Delete", color = Color.Red)
                        }
                    },

                    dismissButton = {
                        TextButton(
                            onClick = { showDeleteDialog = false }
                        ) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun CarItem(
    car: Car,
    showActions: Boolean = true,
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {}
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {

        Column(modifier = Modifier.padding(16.dp)) {

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    car.carName,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0D47A1)
                )

                Badge(
                    containerColor = if (car.isAvailable) Color(0xFF4CAF50) else Color.Red,
                    contentColor = Color.White
                ) {
                    Text(if (car.isAvailable) "Available" else "Booked")
                }
            }

            Spacer(Modifier.height(10.dp))

            DetailRow(Icons.Default.CarRental, "Company", car.company)
            DetailRow(Icons.Default.Settings, "Model", car.model)
            DetailRow(Icons.Default.Build, "Variant", car.model)
            DetailRow(Icons.Default.Money, "Price/Day", "₹${car.price}")

            if (showActions) {
                Spacer(Modifier.height(14.dp))

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = onEdit,
                        modifier = Modifier.weight(1f)
                    ) { Text("Edit") }

                    Spacer(Modifier.width(12.dp))

                    OutlinedButton(
                        onClick = onDelete,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                    ) { Text("Delete") }
                }
            }
        }
    }
}

@Composable
fun DetailRow(icon: ImageVector, title: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color(0xFF1976D2))
        Spacer(Modifier.width(12.dp))
        Text("$title: ", fontWeight = FontWeight.SemiBold)
        Text(value)
    }
}
