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
import com.example.neryva.core.model.MarineSpecies
import com.example.neryva.feature.explore.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val PortholeSize = 256.dp
private val PortholeVisible = 208.dp

@Composable
fun FavoritesScreen(
    species: List<MarineSpecies>,
    favoriteIds: Set<String>,
    onFavoriteToggle: (String) -> Unit,
    onSpeciesClick: (MarineSpecies) -> Unit,
    onTrackingClick: (MarineSpecies) -> Unit,
    onTabSelected: (Int) -> Unit
) {
    val favorites = species.filter { it.id in favoriteIds }
    var removedId by rememberSaveable { mutableStateOf<String?>(null) }
    val removed = species.find { it.id == removedId && it.id !in favoriteIds }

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
            itemsIndexed(favorites, key = { _, item -> item.id }) { index, item ->
                FavoriteWindow(
                    species = item,
                    windowOnLeft = index % 2 == 0,
                    onClick = { onSpeciesClick(item) },
                    onTrackingClick = { onTrackingClick(item) },
                    onRemove = {
                        removedId = item.id
                        onFavoriteToggle(item.id)
                    }
                )
            }
            if (favorites.isNotEmpty()) {
                item {
                    Text(
                        "Posições simuladas.",
                        color = SecondaryText,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(start = 20.dp, top = 12.dp)
                    )
                }
            }
        }
        if (removed != null) {
            UndoBar(removed.commonName) {
                onFavoriteToggle(removed.id)
                removedId = null
            }
        }
        ExploreTabBar(selectedIndex = 3, onTabSelected = onTabSelected)
    }
}

@Composable
private fun FavoriteWindow(
    species: MarineSpecies,
    windowOnLeft: Boolean,
    onClick: () -> Unit,
    onTrackingClick: () -> Unit,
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
                    .semantics { contentDescription = "Abrir ${species.commonName}" }
            ) { SpeciesVisual(species.id, null, Modifier.fillMaxSize()) }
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
                // Lets long names wrap after the hyphen instead of mid-word.
                species.commonName.replace("-", "-\u200B"),
                color = PrimaryText,
                style = MaterialTheme.typography.headlineMedium
            )
            Text(species.conservationStatus, color = Coral, style = MaterialTheme.typography.bodyMedium)
            Text(
                "Última posição",
                color = SecondaryText,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 12.dp)
            )
            Text(
                trackFor(species.id).stops.last().place,
                color = PrimaryText,
                style = MaterialTheme.typography.titleMedium
            )
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clickable(role = Role.Button, onClick = onTrackingClick),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text("Ver rota", color = Coral, style = MaterialTheme.typography.titleMedium)
                }
                FavoriteButton(true, species.commonName, onRemove)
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
