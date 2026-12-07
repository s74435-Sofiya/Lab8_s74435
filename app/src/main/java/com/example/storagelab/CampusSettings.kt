package com.example.storagelab

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.campusDataStore by preferencesDataStore(
    name = "campus_settings"
)

class CampusSettings(private val context: Context) {

    companion object {
        val NAME = stringPreferencesKey("display_name")
        val DARK = booleanPreferencesKey("dark_mode")
    }

    val settings = context.campusDataStore.data.map {
        Pair(
            it[NAME] ?: "",
            it[DARK] ?: false
        )
    }

    suspend fun save(name: String, dark: Boolean) {

        context.campusDataStore.edit {
            it[NAME] = name
            it[DARK] = dark
        }
    }
}