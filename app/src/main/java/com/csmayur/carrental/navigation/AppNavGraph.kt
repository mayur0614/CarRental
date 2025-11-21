package com.csmayur.carrental.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.csmayur.carrental.view.AddCarScreen
import com.csmayur.carrental.view.CarDetailScreen
import com.csmayur.carrental.view.LoginScreen
import com.csmayur.carrental.view.MyCarsScreen
import com.csmayur.carrental.view.NotificationScreen
import com.csmayur.carrental.view.OwnerHomeScreen
import com.csmayur.carrental.view.RegisterScreen
import com.csmayur.carrental.view.UserHomeScreen

@Composable
fun AppNavGraph(innerPadding: PaddingValues) {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "loginScreen"
    ) {
        composable("addCar/{email}") { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            AddCarScreen(navController, ownerEmail = email)
        }

        composable("loginScreen") {
            LoginScreen(navController)
        }
        composable("carDetails/{carId}") { backStackEntry ->
            val carId = backStackEntry.arguments?.getString("carId") ?: ""
            CarDetailScreen(navController, carId = carId, isOwner = false)
        }
        composable("ownerCarDetails/{carId}") { backStackEntry ->
            val carId = backStackEntry.arguments?.getString("carId") ?: ""
            CarDetailScreen(navController, carId = carId, isOwner = true)
        }
        composable("notifications") {
            NotificationScreen(navController)
        }


        composable("userHome") {
            UserHomeScreen(navController)
        }
        composable("myCars/{email}") { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            MyCarsScreen(navController, ownerEmail = email)
        }


        // OWNER HOME WITH EMAIL ARG
        composable("ownerHome/{email}") { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            OwnerHomeScreen(navController, ownerEmail = email)
        }

        composable("registerScreen") {
            RegisterScreen(navController)
        }
    }
}
