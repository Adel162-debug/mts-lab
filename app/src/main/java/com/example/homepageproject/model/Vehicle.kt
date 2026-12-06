package com.example.homepageproject.model

data class Vehicle(
    val vehicleId: Int,
    val modelName: String,
    val brand: String,
    val transmission: String,
    val pricePerDay: Int,
    val imageUrl: String,
    var isRented: Boolean
)
