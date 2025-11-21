package com.csmayur.carrental.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.csmayur.carrental.model.Car
import com.csmayur.carrental.utils.FirestoreRepository
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class OwnerInfo(
    val name: String = "",
    val email: String = "",
    val phone: String = ""
)

class CarDetailViewModel : ViewModel() {

    private val repo = FirestoreRepository()

    private val _car = MutableStateFlow<Car?>(null)
    val car: StateFlow<Car?> = _car

    private val _owner = MutableStateFlow<OwnerInfo?>(null)
    val owner: StateFlow<OwnerInfo?> = _owner
    var bookingStatus = MutableStateFlow("")
    val currentStatus = MutableStateFlow("none")

    fun checkBookingStatus(carId: String, userEmail: String) {

        FirebaseFirestore.getInstance().collection("booking_requests")
            .whereEqualTo("carId", carId)
            .whereEqualTo("userEmail", userEmail)
            .addSnapshotListener { snap, _ ->

                if (snap == null || snap.isEmpty) {
                    currentStatus.value = "none"
                    return@addSnapshotListener
                }

                val doc = snap.documents.first()
                currentStatus.value = doc.getString("status") ?: "none"
            }
    }

    fun sendBookingRequest(carId: String, userEmail: String) {

        val request = hashMapOf(
            "carId" to carId,
            "userEmail" to userEmail,
            "ownerEmail" to owner.value!!.email,
            "status" to "pending",
            "timestamp" to System.currentTimeMillis()
        )

        Firebase.firestore.collection("booking_requests")
            .add(request)
            .addOnSuccessListener {
                bookingStatus.value = "Booking request sent!"
            }
            .addOnFailureListener {
                bookingStatus.value = "Something went wrong!"
            }
    }

    fun loadCarDetails(carId: String) {
        viewModelScope.launch {
            val carDoc = repo.getCarById(carId)

            val carData = Car(
                carId = carDoc.id,
                ownerEmail = carDoc.getString("ownerEmail") ?: "",
                carName = carDoc.getString("carName") ?: "",
                company = carDoc.getString("company") ?: "",
                model = carDoc.getString("model") ?: "",
                price = carDoc.getString("price") ?: "",
                isAvailable = carDoc.getBoolean("isAvailable") ?: true,

                // ⭐ ADD THESE FIELDS ⭐
                latitude = carDoc.getDouble("latitude") ?: 0.0,
                longitude = carDoc.getDouble("longitude") ?: 0.0,
                pickupLocation = carDoc.getString("pickupLocation") ?: "",
                transmission = carDoc.getString("transmission") ?: "",
                fuelType = carDoc.getString("fuelType") ?: "",
                manufactureYear = carDoc.getLong("manufactureYear")?.toInt() ?: 0,
                seats = carDoc.getLong("seats")?.toInt() ?: 0
            )

            _car.value = carData

            // fetch owner details
            val ownerDoc = repo.getOwnerDetails(carData.ownerEmail)

            _owner.value = OwnerInfo(
                name = ownerDoc.getString("name") ?: "",
                email = ownerDoc.getString("email") ?: "",
                phone = ownerDoc.getString("phone") ?: ""
            )
        }
    }

}
