package com.csmayur.carrental.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.csmayur.carrental.model.Car
import com.csmayur.carrental.utils.FirestoreRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CarViewModel : ViewModel() {

    private val repo = FirestoreRepository()

    private val _cars = MutableStateFlow<List<Car>>(emptyList())
    val cars: StateFlow<List<Car>> = _cars


    /** Load only cars owned by a specific owner **/
    fun loadOwnerCars(ownerEmail: String) {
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
                    isAvailable = doc.getBoolean("isAvailable") ?: true
                )
            }

            _cars.value = list
        }
    }


    /** 🔥 Load all cars for User Home Screen **/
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
                    isAvailable = doc.getBoolean("isAvailable") ?: true
                )
            }

            _cars.value = list
        }
    }

}
