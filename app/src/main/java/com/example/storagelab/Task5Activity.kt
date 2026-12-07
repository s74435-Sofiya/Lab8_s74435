package com.example.storagelab

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.storagelab.databinding.ActivityTask5Binding
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.io.IOException

class Task5Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask5Binding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask5Binding.inflate(layoutInflater)
        setContentView(b.root)

        // SAVE SETTINGS
        b.btnSave.setOnClickListener {

            val name = b.etName.text.toString()
            val dark = b.swDark.isChecked

            val fontSize = when (
                b.rgFontSize.checkedRadioButtonId
            ) {
                R.id.rbSmall -> 0
                R.id.rbLarge -> 2
                else -> 1
            }

            lifecycleScope.launch {

                dataStore.edit { prefs ->
                    prefs[Keys.NAME] = name
                    prefs[Keys.DARK] = dark
                    prefs[Keys.FONT_SIZE] = fontSize
                }

                b.tvOutput.text = "Settings saved successfully"
                Log.d("LAB", "Settings saved successfully")
            }
        }

        // OBSERVE AND RESTORE SETTINGS
        lifecycleScope.launch {

            repeatOnLifecycle(Lifecycle.State.STARTED) {

                dataStore.data

                    .catch { e ->
                        if (e is IOException) {
                            emit(emptyPreferences())
                        } else {
                            throw e
                        }
                    }

                    .collect { prefs ->

                        val name = prefs[Keys.NAME] ?: ""
                        val dark = prefs[Keys.DARK] ?: false
                        val fontSize = prefs[Keys.FONT_SIZE] ?: 1

                        // RESTORE DISPLAY NAME
                        if (b.etName.text.toString() != name) {
                            b.etName.setText(name)
                        }

                        // RESTORE DARK MODE
                        b.swDark.isChecked = dark

                        // RESTORE FONT SIZE
                        when (fontSize) {
                            0 -> b.rgFontSize.check(R.id.rbSmall)
                            2 -> b.rgFontSize.check(R.id.rbLarge)
                            else -> b.rgFontSize.check(R.id.rbMedium)
                        }

                        val sizeName = when (fontSize) {
                            0 -> "Small"
                            2 -> "Large"
                            else -> "Medium"
                        }

                        // UPDATE PREVIEW
                        b.tvLive.textSize = when (fontSize) {
                            0 -> 14f
                            2 -> 24f
                            else -> 18f
                        }

                        b.tvLive.text =
                            "Display Name: $name\n" +
                                    "Dark Mode: $dark\n" +
                                    "Font Size: $sizeName"

                        // APPLY THEME
                        AppCompatDelegate.setDefaultNightMode(
                            if (dark)
                                AppCompatDelegate.MODE_NIGHT_YES
                            else
                                AppCompatDelegate.MODE_NIGHT_NO
                        )
                    }
            }
        }
    }
}