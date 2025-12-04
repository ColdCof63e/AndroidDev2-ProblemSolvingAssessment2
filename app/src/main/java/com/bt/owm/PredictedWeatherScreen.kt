package com.bt.owm

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bt.owm.models.ForecastItem
import com.bt.owm.models.LocationData
import com.bt.owm.viewModel.LocationViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PredictedWeatherScreen(
    viewModel: LocationViewModel,
    currentLocation: LocationData
) {
    val forecast by viewModel.forecast
    val isLoading = forecast == null

    LaunchedEffect(currentLocation) {
        viewModel.fetchForecast(currentLocation)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("5-Day / 3-Hour Forecast") },
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isLoading) {
                CircularProgressIndicator(Modifier.padding(24.dp))
                Text("Fetching weather predictions...")
            } else if (forecast?.list.isNullOrEmpty()) {
                Text("Could not load forecast data.")
            } else {
                Text(
                    text = "Forecast for ${forecast!!.city.name}, ${forecast!!.city.country}",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    // FIX: This now resolves because 'androidx.compose.foundation.lazy.items' is imported.
                    // It correctly accepts a List<ForecastItem> and gives you individual 'item' ForecastItem objects.
                    items(forecast!!.list) { item ->
                        ForecastItemCard(item = item)
                        Divider()
                    }
                }
            }
        }
    }
}

@Composable
fun ForecastItemCard(item: ForecastItem) {
    val sdf = SimpleDateFormat("EEE, h:mm a", Locale.getDefault())

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // NOTE: The Modifier.weight(1f) extension function is now properly imported
            // from androidx.compose.foundation.layout.* (implicitly included in the base set or explicitly imported above).
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = sdf.format(Date(item.dt * 1000L)),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = item.weather.firstOrNull()?.description?.replaceFirstChar {
                        if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
                    } ?: "N/A",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${String.format("%.1f", item.main.temp)}°C",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Feels: ${String.format("%.1f", item.main.feels_like)}°C",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}