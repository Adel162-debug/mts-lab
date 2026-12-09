package com.example.homepageproject.model

data class Rental(
    val id: Int,
    val vehicleName: String,
    val brand: String,
    val rentalDate: String,
    val durationDays: Int,
    val totalPrice: Int,
    val status: String,
    val imageUrl: String
)
