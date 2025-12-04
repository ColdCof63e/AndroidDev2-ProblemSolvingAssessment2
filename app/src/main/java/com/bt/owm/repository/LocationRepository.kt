package com.bt.owm.repository

import android.content.Context
import androidx.core.content.edit
import com.bt.owm.models.FavouriteLocation
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class LocationsRepository(context: Context) {
    private val prefs = context.getSharedPreferences("fav_locations", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val KEY = "saved_places"

    fun getFavourites(): List<FavouriteLocation> {
        val json = prefs.getString(KEY, null) ?: return emptyList()
        val type = object : TypeToken<List<FavouriteLocation>>() {}.type
        return gson.fromJson(json, type)
    }

    fun addOrUpdateFavourite(location: FavouriteLocation) {
        val currentList = getFavourites().toMutableList()

        currentList.removeAll { it.id == location.id }

        currentList.add(location)
        saveList(currentList)
    }

    fun deleteFavourite(location: FavouriteLocation) {
        val currentList = getFavourites().toMutableList()
        currentList.removeAll { it.id == location.id }
        saveList(currentList)
    }

    private fun saveList(list: List<FavouriteLocation>) {
        val json = gson.toJson(list)
        prefs.edit { putString(KEY, json) }
    }
}