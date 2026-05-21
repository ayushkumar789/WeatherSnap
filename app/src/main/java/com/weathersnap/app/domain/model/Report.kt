package com.weathersnap.app.domain.model

data class Report(
    val id: Long,
    val cityName: String,
    val temperature: Double,
    val condition: String,
    val humidity: Int,
    val windSpeed: Double,
    val pressure: Double,
    val latitude: Double,
    val longitude: Double,
    val imagePath: String,
    val originalImageSize: Long,
    val compressedImageSize: Long,
    val notes: String,
    val timestamp: Long
)
