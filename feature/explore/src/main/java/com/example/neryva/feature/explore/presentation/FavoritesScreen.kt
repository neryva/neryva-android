package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaButton
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.core.designsystem.theme.Coral
import com.example.neryva.core.designsystem.theme.ElevatedSurface
import com.example.neryva.core.designsystem.theme.PrimaryText
import com.example.neryva.core.designsystem.theme.SecondaryText
import com.example.neryva.feature.explore.R
import com.example.neryva.feature.explore.data.conservationLabel
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val PortholeSize = 256.dp
private val PortholeVisible = 208.dp

@Composable
internal fun FavoritesScreen(
    favorites: List<SavedAnimal>,
    find: (String) -> SavedAnimal?,
    onFavoriteToggle: (String) -> Unit,
    onAnimalClick: (SavedAnimal) -> Unit,
    onTrackingClick: (SavedAnimal) -> Unit,
    onMapClick: (SavedAnimal) -> Unit,
    onTabSelected: (Int) -> Unit
) {
    var removedId by rememberSaveable { mutableStateOf<String?>(null) }
    val removed = removedId?.takeIf { key -> favorites.none { it.key == key } }?.let(find)

    Column(Modifier.fillMaxSize().background(Abyss)) {
        LazyColumn(
            modifier = Modifier.weight(1f).statusBarsPadding(),
            contentPadding = PaddingValues(top = 22.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                ScreenTitle(
                    "Da sua\nescotilha",
                    when (favorites.size) {
                        0 -> "Nenhum animal salvo ainda."
                        1 -> "1 animal que você acompanha."
                        else -> "${favorites.size} animais que você acompanha."
                    },
                    Modifier.padding(start = 20.dp, end = 20.dp, bottom = 14.dp)
                )
            }
            if (favorites.isEmpty()) {
                item { EmptyPorthole { onTabSelected(1) } }
            }
            itemsIndexed(favorites, key = { _, item -> item.key }) { index, item ->
                FavoriteWindow(
                    animal = item,
                    windowOnLeft = index % 2 == 0,
                    onClick = { onAnimalClick(item) },
                    onTrackingClick = { onTrackingClick(item) },
                    onMapClick = { onMapClick(item) },
                    onRemove = {
                        removedId = item.key
                        onFavoriteToggle(item.key)
                    }
                )
            }
            if (favorites.isNotEmpty()) {
                item {
                    Text(
                        listOfNotNull(
                            "Última posição e rota são simuladas.".takeIf { favorites.any { hasStory(it.id) } },
                            "“Já visto em” vem de registros reais do OBIS.".takeIf { favorites.any { !hasStory(it.id) } }
                        ).joinToString(" "),
                        color = SecondaryText,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp)
                    )
                }
            }
        }
        if (removed != null) {
            UndoBar(removed.title) {
                onFavoriteToggle(removed.key)
                removedId = null
            }
        }
        ExploreTabBar(selectedIndex = 3, onTabSelected = onTabSelected)
    }
}

@Composable
private fun FavoriteWindow(
    animal: SavedAnimal,
    windowOnLeft: Boolean,
    onClick: () -> Unit,
    onTrackingClick: () -> Unit,
    onMapClick: () -> Unit,
    onRemove: () -> Unit
) {
    val window: @Composable () -> Unit = {
        // The window is wider than its slot, so it runs off the edge of the screen.
        Box(
            Modifier
                .size(PortholeVisible, PortholeSize)
                .wrapContentSize(if (windowOnLeft) Alignment.CenterEnd else Alignment.CenterStart, unbounded = true)
        ) {
            Porthole(
                Modifier
                    .clickable(role = Role.Button, onClick = onClick)
                    .semantics { contentDescription = "Abrir ${animal.title}" }
            ) { AnimalVisual(animal.id, animal.scientificName, Modifier.fillMaxSize()) }
        }
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (windowOnLeft) window()
        Column(
            Modifier
                .weight(1f)
                .padding(start = if (windowOnLeft) 16.dp else 20.dp, end = if (windowOnLeft) 16.dp else 12.dp)
        ) {
            Text(
                animal.title.breakable(),
                color = PrimaryText,
                style = MaterialTheme.typography.headlineMedium
            )
            conservationLabel(animal.conservation)?.let {
                Text(it, color = Coral, style = MaterialTheme.typography.bodyMedium)
            }
            val story = hasStory(animal.id)
            val place = if (story) trackFor(animal.key).stops.last().place else animal.spot?.let(::formatPosition)
            if (place != null) {
                Text(
                    if (story) "Última posição" else "Já visto em",
                    color = SecondaryText,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 12.dp)
                )
                Text(place, color = PrimaryText, style = MaterialTheme.typography.titleMedium)
            }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clickable(role = Role.Button, onClick = if (story) onTrackingClick else onMapClick),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(if (story) "Ver rota" else "Ver no mapa", color = Coral, style = MaterialTheme.typography.titleMedium)
                }
                FavoriteButton(true, animal.title, onRemove)
            }
        }
        if (!windowOnLeft) window()
    }
}

@Composable
private fun Porthole(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(Modifier.size(PortholeSize).clip(CircleShape).then(modifier)) {
        content()
        Canvas(Modifier.fillMaxSize()) {
            val rim = 20.dp.toPx()
            val middle = size.minDimension / 2 - rim / 2
            drawCircle(Color(0xFF1B3543), middle, style = Stroke(rim))
            drawCircle(Color(0xFF3E6678), size.minDimension / 2 - 1.dp.toPx(), style = Stroke(2.dp.toPx()))
            drawCircle(Color(0xFF07111E), middle - rim / 2, style = Stroke(5.dp.toPx()))
            repeat(12) { bolt ->
                val angle = (bolt + 0.5) * PI / 6
                val position = center + Offset(cos(angle).toFloat(), sin(angle).toFloat()) * middle
                drawCircle(Color(0xFF0C1E2A), 4.5.dp.toPx(), position)
                drawCircle(Color(0xFF5F8A9C), 3.dp.toPx(), position)
            }
        }
    }
}

@Composable
private fun EmptyPorthole(onExploreClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Porthole {
            Image(painterResource(R.drawable.dive_water), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            BubbleLayer(Modifier.fillMaxSize())
        }
        Text(
            "Só água por enquanto. Toque no coração de um animal e ele aparece nesta janela.",
            color = PrimaryText,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp)
        )
        NeryvaButton("Encontrar animais", onExploreClick, Modifier.fillMaxWidth().padding(top = 18.dp))
    }
}

@Composable
private fun UndoBar(name: String, onUndo: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(ElevatedSurface)
            .padding(start = 20.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "$name saiu dos favoritos.",
            color = PrimaryText,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f).padding(vertical = 14.dp)
        )
        Box(
            Modifier.heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onUndo).padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) { Text("Desfazer", color = Coral, style = MaterialTheme.typography.labelLarge) }
    }
}
