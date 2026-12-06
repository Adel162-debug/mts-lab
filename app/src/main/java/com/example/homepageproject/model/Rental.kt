package com.example.homepageproject.model

data class Rental(
    val rentalId: Int,
    val userId: Int,
    val vehicleId: Int,
    val modelName: String,
    val brand: String,
    val imageUrl: String,
    var durationDays: Int,
    val startTimestamp: Long,
    var status: String
)
