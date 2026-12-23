package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaButton
import com.example.neryva.core.designsystem.component.NeryvaIconButton
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.core.designsystem.theme.BrandCyan
import com.example.neryva.core.designsystem.theme.Coral
import com.example.neryva.core.designsystem.theme.PrimaryText
import com.example.neryva.core.designsystem.theme.SecondaryText
import com.example.neryva.core.model.MarineSpecies
import com.example.neryva.feature.explore.R
import kotlinx.coroutines.launch

internal val PosterShape = RoundedCornerShape(topStart = 6.dp, topEnd = 64.dp, bottomEnd = 6.dp, bottomStart = 6.dp)

private const val DiverMeters = 1.8f
private val MinimumTouch = 48.dp
private val LineupGap = 6.dp

@Composable
fun ExploreCatalogScreen(
    species: List<MarineSpecies>,
    favoriteIds: Set<String>,
    onFavoriteToggle: (String) -> Unit,
    onSpeciesClick: (MarineSpecies) -> Unit,
    onSearchClick: () -> Unit,
    onFiltersClick: () -> Unit,
    onTabSelected: (Int) -> Unit
) {
    var group by rememberSaveable { mutableStateOf("Todos") }
    val visible = species.filter { group == "Todos" || speciesProfile(it.id).group == group }
    val pager = rememberPagerState { visible.size }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().background(Abyss)) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            HorizontalPager(
                state = pager,
                modifier = Modifier.fillMaxSize(),
                key = { visible[it].id },
                beyondViewportPageCount = 1,
                flingBehavior = PagerDefaults.flingBehavior(pager, snapPositionalThreshold = 0.2f)
            ) { page ->
                val item = visible[page]
                SpeciesPage(
                    species = item,
                    favorite = item.id in favoriteIds,
                    pageOffset = { pager.getOffsetDistanceInPages(page.coerceAtMost(pager.pageCount - 1)) },
                    onFavoriteToggle = { onFavoriteToggle(item.id) },
                    onClick = { onSpeciesClick(item) }
                )
            }

            Box(
                Modifier.fillMaxWidth().height(260.dp).background(
                    Brush.verticalGradient(0f to Abyss.copy(alpha = 0.85f), 0.65f to Abyss.copy(alpha = 0.6f), 1f to Color.Transparent)
                )
            )
            Column(Modifier.statusBarsPadding().padding(top = 14.dp)) {
                Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 16.dp)) {
                    Text(
                        "Quem vive\naqui embaixo",
                        color = PrimaryText,
                        style = MaterialTheme.typography.headlineLarge,
                        modifier = Modifier.weight(1f)
                    )
                    NeryvaIconButton("Buscar por nome", onSearchClick, size = 48.dp) {
                        Icon(painterResource(R.drawable.ic_search), null, tint = PrimaryText, modifier = Modifier.size(24.dp))
                    }
                    NeryvaIconButton("Filtros", onFiltersClick, Modifier.padding(start = 8.dp), size = 48.dp) {
                        Icon(painterResource(R.drawable.ic_tune), null, tint = PrimaryText, modifier = Modifier.size(24.dp))
                    }
                }
                Row(
                    Modifier
                        .padding(top = 6.dp)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp)
                        .selectableGroup()
                ) {
                    listOf("Todos", "Peixes", "Répteis", "Raias").forEach { label ->
                        GroupTab(label, group == label) {
                            group = label
                            pager.requestScrollToPage(0)
                        }
                    }
                }
            }

            ScaleLineup(
                all = species,
                visible = visible,
                selectedId = visible.getOrNull(pager.targetPage)?.id,
                onSelect = { index -> scope.launch { pager.animateScrollToPage(index) } },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
        ExploreTabBar(selectedIndex = 1, onTabSelected = onTabSelected)
    }
}

@Composable
private fun SpeciesPage(
    species: MarineSpecies,
    favorite: Boolean,
    pageOffset: () -> Float,
    onFavoriteToggle: () -> Unit,
    onClick: () -> Unit
) {
    Box(
        Modifier
            .fillMaxSize()
            .clipToBounds()
            .clickable(role = Role.Button, onClickLabel = "Conhecer ${species.commonName}", onClick = onClick)
    ) {
        SpeciesVisual(
            species.id,
            null,
            Modifier.fillMaxSize().graphicsLayer { translationX = pageOffset() * size.width * 0.35f }
        )
        DepthScrim()
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 20.dp, end = 16.dp, bottom = LineupHeight + 8.dp)
        ) {
            Text(species.commonName, color = PrimaryText, style = MaterialTheme.typography.headlineLarge)
            Row(Modifier.padding(top = 4.dp)) {
                Text(
                    species.scientificName,
                    color = PrimaryText.copy(alpha = 0.84f),
                    style = MaterialTheme.typography.bodyLarge,
                    fontStyle = FontStyle.Italic
                )
                Text(
                    species.conservationStatus,
                    color = Coral,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
            Row(Modifier.fillMaxWidth().padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                NeryvaButton("Chegar mais perto", onClick)
                Box(Modifier.weight(1f))
                FavoriteButton(favorite, species.commonName, onFavoriteToggle)
            }
        }
    }
}

@Composable
private fun GroupTab(label: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        Modifier
            .height(48.dp)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            label,
            color = PrimaryText.copy(alpha = if (selected) 1f else 0.86f),
            style = MaterialTheme.typography.titleMedium
        )
        Box(
            Modifier.padding(top = 5.dp).width(22.dp).height(3.dp).background(if (selected) Coral else Color.Transparent)
        )
    }
}

private val LineupHeight = 132.dp

/** Every species drawn at the same scale beside a diver. Tapping one brings it to the screen. */
@Composable
private fun ScaleLineup(
    all: List<MarineSpecies>,
    visible: List<MarineSpecies>,
    selectedId: String?,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxWidth().height(LineupHeight).padding(horizontal = 20.dp)) {
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
            val meters = all.map { speciesProfile(it.id).outlineMeters } + DiverMeters
            val unit = dpPerMeter(meters, maxWidth - LineupGap * (meters.size - 1))
            Row(
                Modifier.fillMaxSize().selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(LineupGap),
                verticalAlignment = Alignment.CenterVertically
            ) {
                visible.forEachIndexed { index, item ->
                    val profile = speciesProfile(item.id)
                    val selected = item.id == selectedId
                    LineupFigure(
                        outline = profile.outline,
                        width = unit * profile.outlineMeters,
                        label = "${profile.sizeMeters.toString().removeSuffix(".0").replace('.', ',')} m",
                        color = if (selected) Coral else SecondaryText,
                        modifier = Modifier
                            .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(index) })
                            .semantics { contentDescription = item.commonName }
                    )
                }
                LineupFigure(
                    outline = R.drawable.sil_diver,
                    width = unit * DiverMeters,
                    label = "1,8 m",
                    color = BrandCyan,
                    modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = "Mergulhador" }
                )
            }
        }
        Text(
            "Em escala com um mergulhador (tartaruga: só o casco)",
            color = PrimaryText.copy(alpha = 0.72f),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(bottom = 12.dp)
        )
    }
}

@Composable
private fun LineupFigure(outline: Int, width: Dp, label: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier.width(maxOf(width, MinimumTouch)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Image(
                painterResource(outline),
                contentDescription = null,
                modifier = Modifier.width(width),
                contentScale = ContentScale.FillWidth,
                colorFilter = ColorFilter.tint(color)
            )
        }
        Text(label, color = color, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(bottom = 4.dp))
    }
}

/** Largest shared scale that fits [available] while small figures keep a full touch target. */
private fun dpPerMeter(meters: List<Float>, available: Dp): Dp {
    var small = emptySet<Int>()
    while (true) {
        val large = meters.indices - small
        if (large.isEmpty()) return MinimumTouch / meters.max()
        val unit = ((available - MinimumTouch * small.size) / large.sumOf { meters[it].toDouble() }.toFloat()).coerceAtLeast(1.dp)
        val next = small + large.filter { unit * meters[it] < MinimumTouch }
        if (next == small) return unit
        small = next
    }
}
@Composable
internal fun SpeciesPoster(
    species: MarineSpecies,
    favorite: Boolean,
    onFavoriteToggle: () -> Unit,
    onClick: () -> Unit
) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(320.dp)
            .clip(PosterShape)
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        SpeciesVisual(species.id, null, Modifier.fillMaxSize())
        DepthScrim()
        Row(
            Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(start = 18.dp, end = 12.dp, bottom = 14.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Column(Modifier.weight(1f)) {
                Text(species.commonName, color = PrimaryText, style = MaterialTheme.typography.headlineSmall)
                Text(
                    species.scientificName,
                    color = PrimaryText.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = FontStyle.Italic
                )
                Text(
                    species.conservationStatus,
                    color = Coral,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            FavoriteButton(favorite, species.commonName, onFavoriteToggle)
        }
    }
}
