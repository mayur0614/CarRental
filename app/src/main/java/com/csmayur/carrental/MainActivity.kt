package com.csmayur.carrental

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.csmayur.carrental.navigation.AppNavGraph
import com.csmayur.carrental.ui.theme.CarRentalTheme
import com.csmayur.carrental.utils.network.ConnectivityObserver
import com.csmayur.carrental.utils.network.NetworkConnectivityObserver
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {

            val connectivityObserver = remember { NetworkConnectivityObserver(this) }
            var isDisconnected by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                connectivityObserver.observe().collect { status ->
                    isDisconnected = status == ConnectivityObserver.Status.Lost ||
                            status == ConnectivityObserver.Status.Unavailable
                }
            }

            CarRentalTheme {

                if (isDisconnected) {
                    NoInternetDialog()
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    AppNavGraph(innerPadding)
                }
            }
        }
    }
}
@Composable
fun NoInternetDialog() {
    AlertDialog(
        onDismissRequest = {},
        title = { Text("No Internet Connection") },
        text = { Text("Please check your internet connection and try again.") },
        confirmButton = {
            Button(onClick = {}) {
                Text("OK")
            }
        }
    )
}
