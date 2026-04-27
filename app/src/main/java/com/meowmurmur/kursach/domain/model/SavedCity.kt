package com.meowmurmur.kursach.domain.model

data class SavedCity(
    val id: String,
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
)
