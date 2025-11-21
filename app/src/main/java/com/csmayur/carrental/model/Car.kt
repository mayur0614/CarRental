package com.csmayur.carrental.model

data class Car(
    val carId: String = "",
    val ownerEmail: String = "",
    val carName: String = "",
    val company: String = "",
    val model: String = "",
    val price: String = "",
    val isAvailable: Boolean = true,

    val seats: Int = 4,
    val transmission: String = "Manual",
    val manufactureYear: Int = 2020,
    val fuelType: String = "Petrol",
    val pickupLocation: String = "",

    val latitude: Double = 0.0,
    val longitude: Double = 0.0
)
