package com.example.homepageproject.model

data class User(
    val userId: Int,
    val username: String,
    val passwordHash: String,
    val phoneNumber: String
)
