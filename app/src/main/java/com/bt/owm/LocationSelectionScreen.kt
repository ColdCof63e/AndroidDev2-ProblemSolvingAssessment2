package com.bt.owm

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.bt.owm.models.FavouriteLocation
import com.bt.owm.models.LocationData
import com.bt.owm.viewModel.LocationViewModel
import com.google.android.gms.maps.model.CameraPosition.fromLatLngZoom
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap // Correct Maps Compose import
import com.google.maps.android.compose.Marker // Correct Maps Compose import
import com.google.maps.android.compose.MarkerState // Correct Maps Compose import
import com.google.maps.android.compose.rememberCameraPositionState // Correct Maps Compose import
import com.google.maps.android.compose.rememberMarkerState // Correct Maps Compose import
import java.util.Locale // Correct import for Locale

@Composable
fun LocationSelectionScreen(
    viewModel: LocationViewModel,
    navigateToForecast: (LocationData) -> Unit
) {
    val context = LocalContext.current
    // Assuming MyLocationUtils exists and is correctly implemented for location updates
    val utils = remember { MyLocationUtils(context) }

    val favouriteLocations = viewModel.favouriteLocations.value
    val userLocation by viewModel.userLocation

    val currentWeather by viewModel.currentWeather
    val currentWeatherLocation by viewModel.currentWeatherLocation

    var locationToEdit by remember { mutableStateOf<FavouriteLocation?>(null) }
    var newLocationLatLng by remember { mutableStateOf<LatLng?>(null) }
    val showDialog = locationToEdit != null || newLocationLatLng != null

    val initialLatLng = userLocation?.let { LatLng(it.latitude, it.longitude) } ?: LatLng(43.65, -79.38)

    // FIX 1: Unresolved reference 'rememberCameraPositionState' and FIX 2: Assignment type mismatch
    // 'rememberCameraPositionState' is from com.google.maps.android.compose
    val cameraPositionState = rememberCameraPositionState {
        position = fromLatLngZoom(initialLatLng, 10f)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            // FIX 3: Argument type mismatch: actual type is 'Context', but 'LocationViewModel' was expected.
            // Assuming requestLocationUpdates on utils should take a ViewModel to update its state
            utils.requestLocationUpdates(viewModel)
        }
    }

    LaunchedEffect(Unit) {
        // val utils = MyLocationUtils(context) // Moved 'utils' to be remembered above
        if (utils.hasLocationPermission(context))
        // FIX 4: Argument type mismatch: actual type is 'Context', but 'LocationViewModel' was expected.
            utils.requestLocationUpdates(viewModel)
        else
            permissionLauncher.launch(arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ))
    }

    Column(modifier= Modifier.fillMaxSize()) {
        // FIX 5, 6, 7: Named arguments are prohibited, No parameter with name 'modifier', 'cameraPositionState', 'onMapClick' found.
        // GoogleMap from maps-compose uses standard Composable arguments.
        GoogleMap(
            modifier= Modifier.weight(1f),
            cameraPositionState = cameraPositionState,
            onMapClick = { latLng ->
                locationToEdit = null
                newLocationLatLng = null

                // FIX 8 & 9: Unresolved reference 'latitude' and 'longitude' (LatLng has these properties)
                val locationData = LocationData(latLng.latitude, latLng.longitude)
                viewModel.fetchCurrentWeather(locationData)
            }
        ) {
            favouriteLocations.forEach { fav ->
                // FIX 10 & 11: Unresolved reference 'Marker' and 'MarkerState'
                Marker(
                    state = MarkerState(position = LatLng(fav.latitude, fav.longitude)),
                    title = fav.title,
                    snippet = "${fav.rating} Stars: ${fav.description}",
                    onInfoWindowClick = {
                        viewModel.clearCurrentWeather()
                        locationToEdit = fav
                        newLocationLatLng = null
                    }
                )
            }

            currentWeather?.let { weather ->
                currentWeatherLocation?.let { loc ->
                    val weatherLatLng = LatLng(loc.latitude, loc.longitude)

                    // FIX 12: Unresolved reference 'Locale'.
                    val weatherDesc = weather.weather.firstOrNull()?.description?.replaceFirstChar {
                        if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
                    } ?: "N/A"

                    val weatherTitle = weather.name?: "Current Weather"
                    val weatherSnippet = "$weatherDesc\n" +
                            "Temp: ${String.format("%.1f", weather.main.temp.toDouble())}°C\n" +
                            "Humidity: ${String.format("%.1f", weather.main.humidity.toDouble())}%"

                    // FIX 13 & 14: Unresolved reference 'rememberMarkerState'. @Composable invocations can only happen from the context of a @Composable function
                    val weatherMarkerState = rememberMarkerState(position = weatherLatLng)

                    LaunchedEffect(weatherMarkerState.position) {
                        weatherMarkerState.showInfoWindow()
                    }

                    Marker(
                        state = weatherMarkerState,
                        title = weatherTitle,
                        snippet = weatherSnippet,
                        alpha = 0.8f
                    )
                }
            }
        }

        userLocation?.let {
                loc -> Button(
            onClick = {
                viewModel.clearCurrentWeather()
                navigateToForecast(loc)
            },
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Text("Show 5 day predicted weather for the current location")
        }
        }
    }

    if(showDialog) {
        val latLng = locationToEdit?.let {
            LatLng(it.latitude, it.longitude)
        }?: newLocationLatLng!!

        // Assuming AddLocationDialog is a Composable function defined elsewhere
        AddLocationDialog(
            latLng = latLng,
            existingLocation = locationToEdit,
            onDismiss = {
                locationToEdit = null
                newLocationLatLng = null
            },
            onSave = {
                    title, desc, rating -> viewModel.addOrUpdateFavourite(
                id = locationToEdit?.id,
                title = title,
                desc = desc,
                rating = rating,
                location = LocationData(latLng.latitude, latLng.longitude)
            )
                locationToEdit = null
                newLocationLatLng = null
            },
            onDelete = {
                locationToEdit?.let {
                    viewModel.deleteFavourite(it)
                }
                locationToEdit = null
                newLocationLatLng = null
            }
        )
    }
}