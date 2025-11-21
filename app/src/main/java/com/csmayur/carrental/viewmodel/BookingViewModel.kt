package com.csmayur.carrental.viewmodel

import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class BookingItemModel(
    val bookingId: String,
    val userEmail: String,
    val userName: String = "",
    val carId: String,
    val carName: String = "",
    val status: String
)

class BookingViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()

    private val _bookings = MutableStateFlow<List<BookingItemModel>>(emptyList())
    val bookings: StateFlow<List<BookingItemModel>> = _bookings

    // ----------------- FETCH PENDING REQUESTS -----------------
    fun loadPendingBookings(ownerEmail: String) {

        firestore.collection("booking_requests")
            .whereEqualTo("ownerEmail", ownerEmail)
            .whereEqualTo("status", "pending")
            .addSnapshotListener { snapshot, error ->

                if (error != null || snapshot == null) return@addSnapshotListener

                val bookingList = snapshot.documents.map { doc ->
                    BookingItemModel(
                        bookingId = doc.id,
                        userEmail = doc.getString("userEmail") ?: "",
                        carId = doc.getString("carId") ?: "",
                        status = doc.getString("status") ?: ""
                    )
                }

                _bookings.value = bookingList
            }
    }

    // ----------------- APPROVE / REJECT BOOKING -----------------
    fun updateStatus(bookingId: String, newStatus: String, ownerEmail: String) {

        firestore.collection("booking_requests")
            .document(bookingId)
            .get()
            .addOnSuccessListener { doc ->

                val userEmail = doc.getString("userEmail") ?: ""

                // 1. Update the booking status
                firestore.collection("booking_requests")
                    .document(bookingId)
                    .update("status", newStatus)

                // 2. Create a notification message in messages collection
                val messageText = if (newStatus == "approved") {
                    "Your booking request has been approved!"
                } else {
                    "Your booking request has been rejected!"
                }

                val messageData = hashMapOf(
                    "to" to userEmail,
                    "message" to messageText,
                    "timestamp" to System.currentTimeMillis()
                )

                firestore.collection("messages")   // <-- CREATE IF NOT EXISTS
                    .add(messageData)

                // 3. Refresh UI list
                loadPendingBookings(ownerEmail)
            }
    }

}
