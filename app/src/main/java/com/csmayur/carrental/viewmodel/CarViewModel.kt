package com.csmayur.carrental.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.csmayur.carrental.model.Car
import com.csmayur.carrental.utils.FirestoreRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CarViewModel : ViewModel() {

    val repo = FirestoreRepository()

    private val _cars = MutableStateFlow<List<Car>>(emptyList())
    val cars: StateFlow<List<Car>> = _cars

    private var currentOwnerEmail: String? = null


    /** Load only cars owned by a specific owner **/
    fun loadOwnerCars(ownerEmail: String) {
        currentOwnerEmail = ownerEmail

        viewModelScope.launch {
            val snap = repo.getOwnerCars(ownerEmail)

            val list = snap.documents.map { doc ->
                Car(
                    carId = doc.id,
                    ownerEmail = doc.getString("ownerEmail") ?: "",
                    carName = doc.getString("carName") ?: "",
                    company = doc.getString("company") ?: "",
                    model = doc.getString("model") ?: "",
                    price = doc.getString("price") ?: "",
                    isAvailable = doc.getBoolean("isAvailable") ?: true,

                    // NEW FIELDS
                    latitude = doc.getDouble("latitude") ?: 0.0,
                    longitude = doc.getDouble("longitude") ?: 0.0,
                    pickupLocation = doc.getString("pickupLocation") ?: "",
                    transmission = doc.getString("transmission") ?: "",
                    fuelType = doc.getString("fuelType") ?: "",
                    manufactureYear = doc.getLong("manufactureYear")?.toInt() ?: 0,
                    seats = doc.getLong("seats")?.toInt() ?: 0
                )
            }

            _cars.value = list
        }
    }


    /** 🔥 Load all cars for home screen **/
    fun loadAllCars() {
        viewModelScope.launch {
            val snap = repo.getAllCars()

            val list = snap.documents.map { doc ->
                Car(
                    carId = doc.id,
                    ownerEmail = doc.getString("ownerEmail") ?: "",
                    carName = doc.getString("carName") ?: "",
                    company = doc.getString("company") ?: "",
                    model = doc.getString("model") ?: "",
                    price = doc.getString("price") ?: "",
                    isAvailable = doc.getBoolean("isAvailable") ?: true,

                    // NEW FIELDS
                    latitude = doc.getDouble("latitude") ?: 0.0,
                    longitude = doc.getDouble("longitude") ?: 0.0,
                    pickupLocation = doc.getString("pickupLocation") ?: "",
                    transmission = doc.getString("transmission") ?: "",
                    fuelType = doc.getString("fuelType") ?: "",
                    manufactureYear = doc.getLong("manufactureYear")?.toInt() ?: 0,
                    seats = doc.getLong("seats")?.toInt() ?: 0
                )
            }


            _cars.value = list

        }
    }

    fun deleteCar(carId: String) {
        viewModelScope.launch {
            repo.deleteCar(carId)

            currentOwnerEmail?.let {
                loadOwnerCars(it)
            }
        }
    }

    fun updateCar(
        carId: String,
        name: String,
        company: String,
        model: String,
        price: String,
        isAvailable: Boolean
    ) {
        val updateData = mapOf(
            "carName" to name,
            "company" to company,
            "model" to model,
            "price" to price,
            "isAvailable" to isAvailable
        )

        viewModelScope.launch {
            repo.updateCar(carId, updateData)

            currentOwnerEmail?.let {
                loadOwnerCars(it)
            }
        }
    }
}
