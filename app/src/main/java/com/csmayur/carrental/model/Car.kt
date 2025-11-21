package com.csmayur.carrental.model

data class Car(
    val carId: String = "",
    val ownerEmail: String = "",
    val carName: String = "",
    val company: String = "",
    val model: String = "",
    val price: String = "",
    val isAvailable: Boolean = true,

    val seats: Int = 4,                         // total seats
    val transmission: String = "Manual",        // Auto / Manual
    val manufactureYear: Int = 2020,            // manufacturing year
    val fuelType: String = "Petrol",            // Petrol / Diesel / CNG / EV etc.
    val pickupLocation: String = "",            // address or landmark

    val latitude: Double = 0.0,                 // pickup point latitude
    val longitude: Double = 0.0                 // pickup point longitude
)
