package com.example.neryva.feature.explore.presentation

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext

/** Íris only exists in a discovery story, so she has no species entry. */
internal const val IrisId = "iris"

/** Remembers the animals the user has opened or saved, and how deep they went on the home dive. */
internal class DiveLogStore(context: Context) {
    private val preferences = context.getSharedPreferences("neryva_dive_log", Context.MODE_PRIVATE)

    var metIds by mutableStateOf(preferences.getStringSet("met", null).orEmpty().toSet())
        private set

    var maxDepth by mutableIntStateOf(preferences.getInt("maxDepth", 0))
        private set

    var mapHintSeen by mutableStateOf(preferences.getBoolean("mapHintSeen", false))
        private set

    /** In the order they were saved. */
    var favoriteIds by mutableStateOf(
        preferences.getString("favorites", "whale-shark,green-turtle").orEmpty().split(',').filter { it.isNotEmpty() }.toSet()
    )
        private set

    /** Animals found through OBIS, which are not part of the app's own collection. */
    var found by mutableStateOf(
        preferences.getStringSet("found", null).orEmpty().mapNotNull(::parseAnimal).associateBy { it.id }
    )
        private set

    fun toggleFavorite(key: String) {
        favoriteIds = if (key in favoriteIds) favoriteIds - key else favoriteIds + key
        preferences.edit().putString("favorites", favoriteIds.joinToString(",")).apply()
    }

    fun remember(animal: SavedAnimal) {
        if (found[animal.id] == animal) return
        found = found + (animal.id to animal)
        preferences.edit().putStringSet("found", found.values.map(::formatAnimal).toSet()).apply()
    }

    fun meet(id: String) {
        if (id in metIds) return
        metIds = metIds + id
        preferences.edit().putStringSet("met", metIds).apply()
    }

    fun dismissMapHint() {
        if (mapHintSeen) return
        mapHintSeen = true
        preferences.edit().putBoolean("mapHintSeen", true).apply()
    }

    fun reach(depth: Int) {
        if (depth <= maxDepth) return
        maxDepth = depth
        preferences.edit().putInt("maxDepth", depth).apply()
    }
}

private fun formatAnimal(animal: SavedAnimal) = listOf(
    animal.id,
    animal.scientificName,
    animal.name.orEmpty(),
    animal.conservation.orEmpty(),
    animal.spot?.let { "${it.x},${it.y}" }.orEmpty()
).joinToString("|")

private fun parseAnimal(line: String): SavedAnimal? {
    val field = line.split('|')
    if (field.size != 5) return null
    return SavedAnimal(
        id = field[0].toIntOrNull() ?: return null,
        scientificName = field[1],
        name = field[2].ifEmpty { null },
        conservation = field[3].ifEmpty { null },
        spot = field[4].ifEmpty { null }?.split(',')?.map(String::toFloat)?.let { (x, y) -> Offset(x, y) }
    )
}

@Composable
internal fun rememberDiveLogStore(): DiveLogStore {
    val context = LocalContext.current.applicationContext
    return remember { DiveLogStore(context) }
}
