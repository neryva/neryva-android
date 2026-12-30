package com.example.neryva.feature.explore.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaButton
import com.example.neryva.core.designsystem.component.NeryvaFilterChip
import com.example.neryva.core.designsystem.component.NeryvaIconButton
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.core.designsystem.theme.Coral
import com.example.neryva.core.designsystem.theme.PrimaryText
import com.example.neryva.core.designsystem.theme.SecondaryText
import com.example.neryva.feature.explore.data.OceanSpecies
import com.example.neryva.feature.explore.data.OceanStats

@Composable
internal fun GlobalMapScreen(
    state: OceanMapState,
    showHint: Boolean,
    onHintDismiss: () -> Unit,
    onStart: () -> Unit,
    onGroupClick: (OceanGroup) -> Unit,
    onSpeciesClick: (OceanSpecies) -> Unit,
    onClearSpecies: () -> Unit,
    onPlaceClick: (Int, Int) -> Unit,
    onPlaceClose: () -> Unit,
    onChooseClick: () -> Unit,
    onAnimalClick: (OceanSpecies) -> Unit,
    onRetry: () -> Unit,
    onTabSelected: (Int) -> Unit
) {
    val camera = rememberWorldCamera()
    val title = state.species?.let { it.name ?: it.scientificName } ?: state.group.label

    val repository = LocalAnimals.current
    val shown = remember(state.species, state.group, state.spots) {
        val species = state.species
        if (species != null) {
            listOf(MapAnimal(species.id, species.scientificName, repository.find(species.id)?.spots ?: state.spots))
        } else {
            repository.catalog
                .filter { state.group == OceanGroup.All || it.group == state.group.name }
                .map { MapAnimal(it.id, it.scientificName, it.spots) }
        }
    }

    // Each animal is brought into view once, so the map does not jump back while the user explores it.
    var revealedId by rememberSaveable { mutableStateOf<Int?>(null) }
    val speciesId = state.species?.id
    LaunchedEffect(speciesId, shown, camera.size) {
        val spots = shown.firstOrNull()?.spots.orEmpty()
        when {
            speciesId == null -> revealedId = null
            speciesId != revealedId && spots.isNotEmpty() && camera.size != Size.Zero -> {
                camera.revealAny(spots)
                revealedId = speciesId
            }
        }
    }

    LaunchedEffect(Unit) { onStart() }
    BackHandler(state.place != null) { onPlaceClose() }

    Column(Modifier.fillMaxSize().background(Abyss)) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            WorldMap(
                camera = camera,
                heat = state.heat,
                marker = state.place?.let { Offset(it.longitude.toFloat(), it.latitude.toFloat()) },
                photos = rememberMapPhotos(shown, camera),
                onPhotoClick = { id ->
                    onHintDismiss()
                    if (state.species != null) onAnimalClick(state.species)
                    else repository.find(id)?.let { onSpeciesClick(it.toSpecies()) }
                },
                onPlaceClick = { longitude, latitude ->
                    onHintDismiss()
                    onPlaceClick(longitude, latitude)
                },
                modifier = Modifier.fillMaxSize().semantics {
                    contentDescription = "Mapa-múndi com os registros de $title. " +
                        "Toque em uma foto para conhecer o animal, ou no mar para ver quem foi visto ali."
                }
            )
            Box(
                Modifier.fillMaxWidth().height(140.dp).background(
                    Brush.verticalGradient(listOf(Abyss.copy(alpha = 0.92f), Color.Transparent))
                )
            )
            Text(
                "Quem já foi visto no mar",
                color = PrimaryText,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier
                    .onSizeChanged { camera.topInset = it.height.toFloat() }
                    .statusBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 6.dp)
            )
            Column(
                Modifier.align(Alignment.BottomEnd).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SymbolButton("Aproximar", "+") { camera.zoomBy(1.7f) }
                SymbolButton("Afastar", "−") { camera.zoomBy(1 / 1.7f) }
            }
            if (showHint && state.species == null && state.place == null) {
                MapHint(onHintDismiss, Modifier.align(Alignment.BottomStart).padding(start = 16.dp, end = 80.dp, bottom = 16.dp))
            }
            if (state.loading) {
                CircularProgressIndicator(
                    Modifier.align(Alignment.Center).size(36.dp).semantics { contentDescription = "Carregando registros" },
                    color = Coral,
                    strokeWidth = 3.dp
                )
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(OceanGroup.entries) { group ->
                NeryvaFilterChip(group.label, state.group == group, { onGroupClick(group) })
            }
        }
        if (state.place != null) {
            PlacePanel(
                state.place,
                onSpeciesClick,
                onPlaceClose,
                onRetry = { onPlaceClick(state.place.longitude, state.place.latitude) }
            )
        } else {
            SummaryPanel(state, title, onClearSpecies, onChooseClick, onAnimalClick, onRetry)
        }
        ExploreTabBar(selectedIndex = 2, onTabSelected = onTabSelected)
    }
}

/** Shown until the user dismisses it or touches something on the map. */
@Composable
private fun MapHint(onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 28.dp, bottomEnd = 6.dp, bottomStart = 6.dp))
            .background(Abyss.copy(alpha = 0.94f))
            .padding(start = 16.dp, end = 16.dp, top = 14.dp)
    ) {
        Text("O mapa é todo seu", color = PrimaryText, style = MaterialTheme.typography.titleMedium)
        Text(
            "Arraste para viajar e afaste dois dedos para chegar perto. Depois, toque em um animal ou no mar.",
            color = PrimaryText.copy(alpha = 0.84f),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 4.dp)
        )
        Box(
            Modifier.heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onDismiss),
            contentAlignment = Alignment.CenterStart
        ) { Text("Entendi", color = Coral, style = MaterialTheme.typography.labelLarge) }
    }
}

@Composable
private fun SymbolButton(description: String, symbol: String, onClick: () -> Unit) {
    NeryvaIconButton(description, onClick, Modifier.background(Abyss, CircleShape), size = 48.dp) {
        Text(symbol, color = PrimaryText, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun SummaryPanel(
    state: OceanMapState,
    title: String,
    onClearSpecies: () -> Unit,
    onChooseClick: () -> Unit,
    onAnimalClick: (OceanSpecies) -> Unit,
    onRetry: () -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (state.species != null) {
                AnimalPhoto(
                    state.species.id,
                    state.species.scientificName,
                    LargePhoto,
                    Modifier
                        .padding(end = 14.dp)
                        .size(92.dp)
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 28.dp, bottomEnd = 6.dp, bottomStart = 6.dp))
                        .clickable(role = Role.Button) { onAnimalClick(state.species) }
                        .semantics { contentDescription = "Conhecer $title" }
                )
            }
            Column(Modifier.weight(1f)) {
                Text(title.breakable(), color = PrimaryText, style = MaterialTheme.typography.headlineMedium)
                if (state.species?.name != null) {
                    Text(
                        state.species.scientificName,
                        color = SecondaryText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = FontStyle.Italic
                    )
                }
            }
            if (state.species != null) SymbolButton("Voltar para ${state.group.label}", "×", onClearSpecies)
        }
        if (state.failed) {
            RetryMessage("Não foi possível carregar os registros. Confira sua internet.", onRetry, Modifier.padding(top = 6.dp))
        } else {
            Text(
                state.stats?.describe(state.species != null) ?: "Buscando registros…",
                color = PrimaryText,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                if (state.species != null) "As fotos marcam lugares com muitos registros. Dados reais do OBIS, não ao vivo."
                else "Toque em uma foto para conhecer o animal, ou no mar para ver quem passou por ali. Dados reais do OBIS.",
                color = SecondaryText,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        if (state.species != null) {
            FlowRow(
                Modifier.padding(top = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NeryvaButton("Conhecer", { onAnimalClick(state.species) })
                NeryvaButton("Escolher outro", onChooseClick, secondary = true)
            }
        } else {
            NeryvaButton("Escolher um animal", onChooseClick, Modifier.padding(top = 14.dp))
        }
    }
}

private fun OceanStats.describe(single: Boolean): String {
    val total = if (records == 1L) "1 registro" else "${formatCount(records)} registros"
    return when {
        !single -> "$total de ${formatCount(species)} espécies"
        firstYear == null || lastYear == null -> total
        firstYear == lastYear -> "$total, em $firstYear"
        else -> "$total, de $firstYear a $lastYear"
    }
}

@Composable
private fun PlacePanel(
    place: PlaceState,
    onSpeciesClick: (OceanSpecies) -> Unit,
    onClose: () -> Unit,
    onRetry: () -> Unit
) {
    Column(Modifier.fillMaxWidth().height(290.dp)) {
        Row(Modifier.padding(start = 20.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Vistos por aqui", color = PrimaryText, style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Perto de " + formatPosition(Offset(place.longitude.toFloat(), place.latitude.toFloat())),
                    color = SecondaryText,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            SymbolButton("Fechar lista", "×", onClose)
        }
        when {
            place.failed -> RetryMessage(
                "Não foi possível carregar este lugar. Confira sua internet.",
                onRetry,
                Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
            )
            place.species == null -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(Modifier.size(28.dp), color = Coral, strokeWidth = 3.dp)
            }
            place.species.isEmpty() -> SettingsParagraph(
                "Nenhuma espécie deste grupo foi registrada neste ponto. Tente uma área iluminada do mapa.",
                Modifier.padding(top = 16.dp)
            )
            else -> LazyColumn(Modifier.weight(1f).padding(top = 6.dp)) {
                items(place.species, key = { it.id }) { item ->
                    OceanSpeciesRow(item) { onSpeciesClick(item) }
                    SettingsDivider()
                }
            }
        }
    }
}
