package com.csmayur.carrental.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.csmayur.carrental.model.UserPrefs
import com.google.firebase.firestore.FirebaseFirestore

data class NotificationItem(
    val id: String,
    val message: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(navController: NavController) {

    val context = LocalContext.current
    val userEmail = UserPrefs.getEmail(context)

    var notifications by remember { mutableStateOf(listOf<NotificationItem>()) }

    // 🔥 REAL-TIME LISTENER FOR MESSAGES
    LaunchedEffect(Unit) {
        FirebaseFirestore.getInstance().collection("messages")
            .orderBy("timestamp")
            .addSnapshotListener { snapshot, error ->

                if (error != null || snapshot == null) return@addSnapshotListener

                val list = snapshot.documents
                    .filter { it.getString("to") == userEmail }
                    .map { doc ->
                        NotificationItem(
                            id = doc.id,
                            message = doc.getString("message") ?: ""
                        )
                    }

                notifications = list
            }
    }

    // 🔥 DELETE MESSAGE FROM FIRESTORE
    fun deleteMessage(id: String) {
        FirebaseFirestore.getInstance()
            .collection("messages")
            .document(id)
            .delete()
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Notifications") })
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {

            if (notifications.isEmpty()) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No notifications", fontSize = 18.sp)
                }

            } else {

                LazyColumn {

                    items(notifications, key = { it.id }) { item ->

                        val dismissState = rememberSwipeToDismissBoxState(
                            confirmValueChange = { value ->

                                // If swiped left or right
                                if (value == SwipeToDismissBoxValue.EndToStart ||
                                    value == SwipeToDismissBoxValue.StartToEnd
                                ) {
                                    deleteMessage(item.id)
                                }
                                true
                            }
                        )

                        SwipeToDismissBox(
                            state = dismissState,
                            backgroundContent = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Red.copy(alpha = 0.3f))
                                        .padding(20.dp),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    Text("Delete", color = Color.Red)
                                }
                            },
                            content = {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        item.message,
                                        modifier = Modifier.padding(16.dp),
                                        fontSize = 16.sp
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
