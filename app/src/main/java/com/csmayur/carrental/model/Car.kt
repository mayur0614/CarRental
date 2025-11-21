package com.csmayur.carrental.model


data class Car(
    val carId: String = "",
    val ownerEmail: String = "",
    val carName: String = "",
    val company: String = "",
    val model: String = "",
    val price: String = "",
    val isAvailable: Boolean = true
)
