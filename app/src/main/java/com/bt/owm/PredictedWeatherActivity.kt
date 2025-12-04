package com.bt.owm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bt.owm.models.LocationData
import com.bt.owm.ui.theme.OwmTheme
import com.bt.owm.viewModel.LocationViewModel

class PredictedWeatherActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val latitude = intent.getDoubleExtra("latitude", 0.0)
        val longitude = intent.getDoubleExtra("longitude", 0.0)
        val location = LocationData(latitude, longitude)

        setContent {
            val viewModel: LocationViewModel = viewModel()
            OwmTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    PredictedWeatherScreen(
                        viewModel = viewModel,
                        currentLocation = location
                    )
                }
            }
        }
    }
}