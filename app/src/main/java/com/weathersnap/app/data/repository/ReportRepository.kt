package com.weathersnap.app.data.repository

import com.weathersnap.app.data.local.ReportDao
import com.weathersnap.app.data.local.entity.ReportEntity
import com.weathersnap.app.domain.model.Report
import com.weathersnap.app.domain.model.Weather
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReportRepository @Inject constructor(
    private val reportDao: ReportDao
) {
    fun getAllReports(): Flow<List<Report>> =
        reportDao.getAllReports().map { entities -> entities.map { it.toReport() } }

    suspend fun deleteReport(id: Long) {
        reportDao.deleteById(id)
    }

    suspend fun saveReport(
        weather: Weather,
        imageUri: String,
        originalSize: Long,
        compressedSize: Long,
        notes: String
    ) {
        val entity = ReportEntity(
            cityName = weather.cityName,
            temperature = weather.temperature,
            condition = weather.condition,
            humidity = weather.humidity,
            windSpeed = weather.windSpeed,
            pressure = weather.pressure,
            latitude = weather.latitude,
            longitude = weather.longitude,
            imagePath = imageUri,
            originalImageSize = originalSize,
            compressedImageSize = compressedSize,
            notes = notes,
            timestamp = System.currentTimeMillis()
        )
        reportDao.insertReport(entity)
    }

    private fun ReportEntity.toReport() = Report(
        id = id,
        cityName = cityName,
        temperature = temperature,
        condition = condition,
        humidity = humidity,
        windSpeed = windSpeed,
        pressure = pressure,
        latitude = latitude,
        longitude = longitude,
        imagePath = imagePath,
        originalImageSize = originalImageSize,
        compressedImageSize = compressedImageSize,
        notes = notes,
        timestamp = timestamp
    )
}
