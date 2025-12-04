package com.bt.owm

import androidx.lifecycle.viewmodel.compose.viewModel
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.bt.owm.ui.theme.OwmTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OwmTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    LocationSelectionScreen(
                        viewModel = viewModel(),
                        navigateToForecast = { locationData ->
                            val intent = Intent(this, PredictedWeatherActivity::class.java).apply {
                                putExtra("latitude", locationData.latitude)
                                putExtra("longitude", locationData.longitude)
                            }
                            startActivity(intent)
                        }
                    )
                }
            }
        }
    }
}