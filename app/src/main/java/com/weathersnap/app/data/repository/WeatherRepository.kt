package com.weathersnap.app.data.repository

import com.weathersnap.app.data.remote.GeocodingApi
import com.weathersnap.app.data.remote.WeatherApi
import com.weathersnap.app.domain.model.City
import com.weathersnap.app.domain.model.Weather
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherRepository @Inject constructor(
    private val geocodingApi: GeocodingApi,
    private val weatherApi: WeatherApi
) {
    private val cityCache = mutableMapOf<String, List<City>>()
    private val weatherCache = mutableMapOf<Pair<Double, Double>, Weather>()

    suspend fun searchCities(query: String): Result<List<City>> {
        val key = query.lowercase().trim()
        cityCache[key]?.let { return Result.success(it) }

        return try {
            val response = geocodingApi.searchCities(query)
            val cities = response.results?.map { it.toCity() } ?: emptyList()
            cityCache[key] = cities
            Result.success(cities)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getWeather(city: City): Result<Weather> {
        val cacheKey = Pair(city.latitude, city.longitude)
        weatherCache[cacheKey]?.let { return Result.success(it) }

        return try {
            val response = weatherApi.getWeather(city.latitude, city.longitude)
            val current = response.current ?: throw Exception("No weather data available")

            val weather = Weather(
                cityName = city.name,
                country = city.country,
                temperature = current.temperature,
                condition = weatherCodeToCondition(current.weatherCode),
                humidity = current.humidity,
                windSpeed = current.windSpeed,
                pressure = current.pressure,
                latitude = city.latitude,
                longitude = city.longitude
            )
            weatherCache[cacheKey] = weather
            Result.success(weather)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun weatherCodeToCondition(code: Int): String = when (code) {
        0 -> "Clear Sky"
        in 1..3 -> "Partly Cloudy"
        in 45..48 -> "Foggy"
        in 51..55 -> "Drizzle"
        in 61..65 -> "Rainy"
        in 71..75 -> "Snowy"
        95 -> "Thunderstorm"
        else -> "Overcast"
    }
}
