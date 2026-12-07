package com.example.storagelab

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.SharedPreferencesMigration

val Context.dataStore: DataStore<Preferences>
        by preferencesDataStore(
            name = "settings",
            produceMigrations = { ctx ->
                listOf(
                    SharedPreferencesMigration(ctx, "app_prefs")
                )
            }
        )

object Keys {
    val NAME = stringPreferencesKey("name")
    val AGE = intPreferencesKey("age")
    val DARK = booleanPreferencesKey("dark")
    val FONT_SIZE = intPreferencesKey("font_size")
}