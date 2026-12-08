package com.example.homepageproject

data class RentalHistoryItem(
    val rentalId: Int,
    val modelName: String,
    val brand: String,
    val startDate: String,
    val durationDays: Int,
    val status: String,
    val imageKey: String = ""
)
