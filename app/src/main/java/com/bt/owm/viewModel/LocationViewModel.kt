package com.bt.owm.viewModel

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bt.owm.models.CurrentWeatherResponse
import com.bt.owm.models.FavouriteLocation
import com.bt.owm.models.ForecastResponse
import com.bt.owm.models.LocationData
import com.bt.owm.repository.LocationsRepository
import com.bt.owm.repository.WeatherRepository
import kotlinx.coroutines.launch

class LocationViewModel(application: Application) : AndroidViewModel(application) {

    // --- Data Layer Dependencies ---
    private val locationsRepository = LocationsRepository(application)
    private val weatherRepository = WeatherRepository() // Inject the new repository

    // --- State: Location and Favorites ---
    private val _favouriteLocations = mutableStateOf<List<FavouriteLocation>>(emptyList())
    val favouriteLocations: State<List<FavouriteLocation>> = _favouriteLocations
    private val _userLocation = mutableStateOf<LocationData?>(null)
    val userLocation: State<LocationData?> = _userLocation

    // --- State: Weather (Current and Forecast) ---
    private val _currentWeather = mutableStateOf<CurrentWeatherResponse?>(null)
    val currentWeather: State<CurrentWeatherResponse?> = _currentWeather
    private val _currentWeatherLocation = mutableStateOf<LocationData?>(null)
    val currentWeatherLocation: State<LocationData?> = _currentWeatherLocation
    private val _forecast = mutableStateOf<ForecastResponse?>(null)
    val forecast: State<ForecastResponse?> = _forecast

    init {
        loadFavourites()
    }

    private fun loadFavourites() {
        _favouriteLocations.value = locationsRepository.getFavourites()
    }

    fun addOrUpdateFavourite(id: String?, title: String, desc: String, rating: Float, location: LocationData) {
        val newFav = FavouriteLocation(
            id = id ?: java.util.UUID.randomUUID().toString(),
            title = title,
            description = desc,
            rating = rating,
            latitude = location.latitude,
            longitude = location.longitude
        )
        locationsRepository.addOrUpdateFavourite(newFav)
        loadFavourites()
    }

    fun deleteFavourite(favLocation: FavouriteLocation) {
        locationsRepository.deleteFavourite(favLocation)
        loadFavourites()
    }

    fun updateLocation(newLocation: LocationData) {
        _userLocation.value = newLocation
    }

    fun fetchCurrentWeather(location: LocationData) {
        viewModelScope.launch {
            try {
                val response = weatherRepository.getCurrentWeather(
                    lat = location.latitude,
                    lon = location.longitude
                )
                _currentWeather.value = response
                _currentWeatherLocation.value = location
            } catch (e: Exception) {
                println("Error fetching current weather: ${e.message}")
                _currentWeather.value = null
                _currentWeatherLocation.value = null
            }
        }
    }

    fun fetchForecast(location: LocationData) {
        _forecast.value = null
        viewModelScope.launch {
            try {
                val response = weatherRepository.getFiveDayForecast(
                    lat = location.latitude,
                    lon = location.longitude
                )
                _forecast.value = response
            } catch (e: Exception) {
                println("Error fetching forecast: ${e.message}")
                _forecast.value = null
            }
        }
    }

    fun clearCurrentWeather() {
        _currentWeather.value = null
        _currentWeatherLocation.value = null
    }
}