package com.weathersnap.app.data.remote.dto

import com.weathersnap.app.domain.model.City

data class GeocodingResponse(
    val results: List<GeocodingResult>?
)

data class GeocodingResult(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String?,
    val admin1: String?
) {
    fun toCity() = City(
        name = name,
        country = country ?: "",
        region = admin1 ?: "",
        latitude = latitude,
        longitude = longitude
    )
}
