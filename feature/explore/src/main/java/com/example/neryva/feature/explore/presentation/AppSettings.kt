package com.example.neryva.feature.explore.presentation

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

internal enum class TextSize(val label: String, val scale: Float) {
    Default("Padrão", 1f),
    Large("Grande", 1.15f),
    Larger("Maior", 1.3f)
}

/** Languages the app is translated to. Each new entry shows up in the language screen. */
internal enum class AppLanguage(val label: String, val region: String) {
    Portuguese("Português", "Brasil")
}

internal data class AppSettings(
    val language: AppLanguage = AppLanguage.Portuguese,
    val textSize: TextSize = TextSize.Default,
    val reduceMotion: Boolean = false,
    val playVideos: Boolean = true,
    val notifyRecords: Boolean = true,
    val notifyFavorites: Boolean = true,
    val notifyDiscoveries: Boolean = true
)

internal val LocalAppSettings = staticCompositionLocalOf { AppSettings() }

internal class AppSettingsStore(context: Context) {
    private val preferences = context.getSharedPreferences("neryva_settings", Context.MODE_PRIVATE)

    var settings by mutableStateOf(load())
        private set

    fun update(value: AppSettings) {
        settings = value
        preferences.edit()
            .putString("language", value.language.name)
            .putString("textSize", value.textSize.name)
            .putBoolean("reduceMotion", value.reduceMotion)
            .putBoolean("playVideos", value.playVideos)
            .putBoolean("notifyRecords", value.notifyRecords)
            .putBoolean("notifyFavorites", value.notifyFavorites)
            .putBoolean("notifyDiscoveries", value.notifyDiscoveries)
            .apply()
    }

    private fun load(): AppSettings {
        val default = AppSettings()
        val language = preferences.getString("language", null)
        val textSize = preferences.getString("textSize", null)
        return AppSettings(
            language = AppLanguage.entries.find { it.name == language } ?: default.language,
            textSize = TextSize.entries.find { it.name == textSize } ?: default.textSize,
            reduceMotion = preferences.getBoolean("reduceMotion", default.reduceMotion),
            playVideos = preferences.getBoolean("playVideos", default.playVideos),
            notifyRecords = preferences.getBoolean("notifyRecords", default.notifyRecords),
            notifyFavorites = preferences.getBoolean("notifyFavorites", default.notifyFavorites),
            notifyDiscoveries = preferences.getBoolean("notifyDiscoveries", default.notifyDiscoveries)
        )
    }
}

@Composable
internal fun rememberAppSettingsStore(): AppSettingsStore {
    val context = LocalContext.current.applicationContext
    return remember { AppSettingsStore(context) }
}
