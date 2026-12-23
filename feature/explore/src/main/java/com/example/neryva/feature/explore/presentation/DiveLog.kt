package com.example.neryva.feature.explore.presentation

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/** Íris only exists in a discovery story, so she has no species entry. */
internal const val IrisId = "iris"

/** Remembers which animals the user has opened and how deep they went on the home dive. */
internal class DiveLogStore(context: Context) {
    private val preferences = context.getSharedPreferences("neryva_dive_log", Context.MODE_PRIVATE)

    var metIds by mutableStateOf(preferences.getStringSet("met", null).orEmpty().toSet())
        private set

    var maxDepth by mutableIntStateOf(preferences.getInt("maxDepth", 0))
        private set

    fun meet(id: String) {
        if (id in metIds) return
        metIds = metIds + id
        preferences.edit().putStringSet("met", metIds).apply()
    }

    fun reach(depth: Int) {
        if (depth <= maxDepth) return
        maxDepth = depth
        preferences.edit().putInt("maxDepth", depth).apply()
    }
}

@Composable
internal fun rememberDiveLogStore(): DiveLogStore {
    val context = LocalContext.current.applicationContext
    return remember { DiveLogStore(context) }
}
