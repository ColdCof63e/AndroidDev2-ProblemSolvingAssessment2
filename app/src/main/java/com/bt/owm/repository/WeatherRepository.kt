package com.bt.owm.repository

import com.bt.owm.OpenWeatherMapClient
import com.bt.owm.models.CurrentWeatherResponse
import com.bt.owm.models.ForecastResponse

class WeatherRepository {
    private val weatherService = OpenWeatherMapClient.create()

    private val API_KEY = "18c0b5d0c0c97a5622a1419fb09dbe37" //"YOUR_OPENWEATHERMAP_API_KEY_HERE"

    /**
     * Fetches current weather data for the Maps Activity marker.
     */
    suspend fun getCurrentWeather(lat: Double, lon: Double): CurrentWeatherResponse {
        return weatherService.getCurrentWeather(
            lat = lat,
            lon = lon,
            apiKey = API_KEY
        )
    }

    /**
     * Fetches 5-day / 3-hour forecast data for the Predicted Weather Activity.
     */
    suspend fun getFiveDayForecast(lat: Double, lon: Double): ForecastResponse {
        return weatherService.getFiveDayForecast(
            lat = lat,
            lon = lon,
            apiKey = API_KEY
        )
    }
}