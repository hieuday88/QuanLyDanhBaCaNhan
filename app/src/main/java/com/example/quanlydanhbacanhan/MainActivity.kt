package com.example.quanlydanhbacanhan

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.lifecycleScope
import com.example.quanlydanhbacanhan.data.preferences.AppPreferences
import com.example.quanlydanhbacanhan.ui.navigation.AppNavGraph
import com.example.quanlydanhbacanhan.ui.screens.settings.AppLanguage
import com.example.quanlydanhbacanhan.ui.theme.QuanLyDanhBaCaNhanTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val preferences = AppPreferences(applicationContext)
        val initialLanguageCode = runBlocking {
            preferences.language.first()
        }
        AppCompatDelegate.setApplicationLocales(
            LocaleListCompat.forLanguageTags(initialLanguageCode)
        )

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val darkModeEnabled by preferences.isDarkMode.collectAsState(initial = false)
            val selectedLanguageCode by
                preferences.language.collectAsState(initial = initialLanguageCode)
            val selectedLanguage = remember(selectedLanguageCode) {
                AppLanguage.fromCode(selectedLanguageCode)
            }
            val versionName = remember {
                packageManager.getPackageInfo(packageName, 0).versionName ?: "1.0"
            }

            LaunchedEffect(selectedLanguageCode) {
                val locales = LocaleListCompat.forLanguageTags(selectedLanguageCode)
                if (AppCompatDelegate.getApplicationLocales().toLanguageTags() != locales.toLanguageTags()) {
                    AppCompatDelegate.setApplicationLocales(locales)
                }
            }

            QuanLyDanhBaCaNhanTheme(
                darkTheme = darkModeEnabled,
                dynamicColor = false
            ) {
                AppNavGraph(
                    darkModeEnabled = darkModeEnabled,
                    selectedLanguage = selectedLanguage,
                    versionName = versionName,
                    onDarkModeChange = { enabled ->
                        lifecycleScope.launch { preferences.setDarkMode(enabled) }
                    },
                    onLanguageChange = { language ->
                        lifecycleScope.launch { preferences.setLanguage(language.code) }
                    }
                )
            }
        }
    }
}
