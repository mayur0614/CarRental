package com.csmayur.carrental.utils

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirestoreRepository {

    private val db = FirebaseFirestore.getInstance()

    // ---------------- REGISTER USER ----------------
    suspend fun registerUser(
        name: String,
        email: String,
        password: String,
        phone: String
    ): Boolean {

        val data = hashMapOf(
            "name" to name,
            "email" to email,
            "password" to password,
            "phone" to phone,
            "role" to "user"
        )

        return try {
            db.collection("users").document(email).set(data).await()
            true
        } catch (e: Exception) {
            false
        }
    }


    // ---------------- REGISTER CAR OWNER ----------------
    suspend fun registerOwner(
        name: String,
        email: String,
        password: String,
        phone: String
    ): Boolean {

        val data = hashMapOf(
            "name" to name,
            "email" to email,
            "password" to password,
            "phone" to phone,
            "role" to "owner"
        )

        return try {
            db.collection("carOwners").document(email).set(data).await()
            true
        } catch (e: Exception) {
            false
        }
    }


    // ---------------- FETCH PENDING BOOKINGS OF OWNER ----------------
    suspend fun getPendingBookings(ownerEmail: String) =
        db.collection("bookings")
            .whereEqualTo("ownerEmail", ownerEmail)
            .whereEqualTo("status", "pending")
            .get()
            .await()

    // ---------------- UPDATE BOOKING STATUS ----------------
    suspend fun updateBookingStatus(bookingId: String, newStatus: String): Boolean {
        return try {
            db.collection("bookings")
                .document(bookingId)
                .update("status", newStatus)
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }


    // ---------------- FETCH OWNER CARS ----------------
    suspend fun getOwnerCars(ownerEmail: String) =
        db.collection("cars")
            .whereEqualTo("ownerEmail", ownerEmail)
            .get()
            .await()


    // ---------------- LOGIN ----------------
    suspend fun loginUser(email: String, password: String, role: String): Boolean {
        val collectionName = if (role == "owner") "carOwners" else "users"

        return try {
            val doc = db.collection(collectionName).document(email).get().await()
            doc.exists() && doc.getString("password") == password
        } catch (e: Exception) {
            false
        }
    }


    // ---------------- FETCH ALL CARS (USER HOME) ----------------
    suspend fun getAllCars() =
        db.collection("cars")
            .get()
            .await()

    // ---------------- FETCH CAR BY ID ----------------
    suspend fun getCarById(carId: String) =
        db.collection("cars")
            .document(carId)
            .get()
            .await()


    // ---------------- FETCH OWNER DETAILS ----------------
    suspend fun getOwnerDetails(ownerEmail: String) =
        db.collection("carOwners")
            .document(ownerEmail)
            .get()
            .await()


    // ---------------- ADD CAR ----------------
    suspend fun addCar(
        ownerEmail: String,
        carName: String,
        company: String,
        model: String,
        price: String
    ): Boolean {

        val data = hashMapOf(
            "ownerEmail" to ownerEmail,
            "carName" to carName,
            "company" to company,
            "model" to model,
            "price" to price,
            "isAvailable" to true
        )

        return try {
            db.collection("cars").add(data).await()
            true
        } catch (e: Exception) {
            false
        }
    }


    // ---------------- DELETE CAR ----------------
    suspend fun deleteCar(carId: String): Boolean {
        return try {
            db.collection("cars")
                .document(carId)
                .delete()
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }


    // ---------------- UPDATE CAR (NEW) ----------------
    suspend fun updateCar(carId: String, data: Map<String, Any>): Boolean {
        return try {
            db.collection("cars")
                .document(carId)
                .update(data)
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }
}
