package com.bt.owm

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL = "https://maps.googleapis.com/"

    fun create(): GeocodingApiService {
        val retrofit = Retrofit.Builder().baseUrl(BASE_URL).
        addConverterFactory(GsonConverterFactory.create()).build()

        return retrofit.create(GeocodingApiService::class.java)
    }
}

object OpenWeatherMapClient {
    private const val BASE_URL = "https://api.openweathermap.org/"

    fun create(): OpenWeatherMapService {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        return retrofit.create(OpenWeatherMapService::class.java)
    }
}