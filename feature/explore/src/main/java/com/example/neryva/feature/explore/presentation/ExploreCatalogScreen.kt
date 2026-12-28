package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaButton
import com.example.neryva.core.designsystem.component.NeryvaIconButton
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.core.designsystem.theme.Coral
import com.example.neryva.core.designsystem.theme.PrimaryText
import com.example.neryva.feature.explore.R
import com.example.neryva.feature.explore.data.Animal
import com.example.neryva.feature.explore.data.conservationLabel
import kotlin.math.abs
import kotlinx.coroutines.launch

internal val PosterShape = RoundedCornerShape(topStart = 6.dp, topEnd = 64.dp, bottomEnd = 6.dp, bottomStart = 6.dp)

private val StripHeight = 84.dp

@Composable
internal fun ExploreCatalogScreen(
    animals: List<Animal>,
    filter: AnimalFilter,
    onFilterChange: (AnimalFilter) -> Unit,
    favoriteIds: Set<String>,
    onFavoriteToggle: (String) -> Unit,
    onAnimalClick: (Animal) -> Unit,
    onSearchClick: () -> Unit,
    onFiltersClick: () -> Unit,
    onTabSelected: (Int) -> Unit
) {
    // A new filter starts from its first animal; coming back from an animal keeps the page.
    val pager = key(filter.toString()) { rememberPagerState { animals.size } }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().background(Abyss)) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            // The whole pager is replaced with the list, so it never asks for a page the new list does not have.
            if (animals.isEmpty()) {
                NoMatches(onClearClick = { onFilterChange(AnimalFilter()) }, Modifier.align(Alignment.Center))
            } else key(filter.toString()) {
                HorizontalPager(
                    state = pager,
                    modifier = Modifier.fillMaxSize(),
                    key = { animals[it].id },
                    beyondViewportPageCount = 1,
                    flingBehavior = PagerDefaults.flingBehavior(pager, snapPositionalThreshold = 0.2f),
                    userScrollEnabled = animals.size > 1
                ) { page ->
                    val item = animals[page]
                    AnimalPage(
                        animal = item,
                        favorite = animalKey(item.id) in favoriteIds,
                        pageOffset = { pager.getOffsetDistanceInPages(page.coerceAtMost(pager.pageCount - 1)) },
                        onFavoriteToggle = { onFavoriteToggle(animalKey(item.id)) },
                        onClick = { onAnimalClick(item) }
                    )
                }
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
                    FiltersButton(filter, onFiltersClick, Modifier.padding(start = 8.dp))
                }
                Row(
                    Modifier
                        .padding(top = 6.dp)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp)
                        .selectableGroup()
                ) {
                    OceanGroup.entries.forEach { option ->
                        GroupTab(if (option == OceanGroup.All) "Todos" else option.label, filter.group == option) {
                            onFilterChange(filter.copy(group = option))
                        }
                    }
                }
                if (filter.ocean != null || filter.threat != null) {
                    FilterSummary(animals.size, filter, onClearClick = { onFilterChange(AnimalFilter(filter.group)) })
                }
            }

            if (animals.isNotEmpty()) PhotoStrip(
                animals = animals,
                selected = pager.targetPage,
                onSelect = { index ->
                    scope.launch {
                        // Sliding past dozens of pages would load every photo on the way.
                        if (abs(index - pager.currentPage) > 3) pager.scrollToPage(index) else pager.animateScrollToPage(index)
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
        ExploreTabBar(selectedIndex = 1, onTabSelected = onTabSelected)
    }
}

/** What is limiting the list, with a quick way out. */
@Composable
internal fun FilterSummary(count: Int, filter: AnimalFilter, onClearClick: () -> Unit, showGroup: Boolean = false) {
    val group = filter.group.label.takeIf { showGroup && filter.group != OceanGroup.All }
    Row(
        Modifier.padding(horizontal = 12.dp).clip(CircleShape).background(Abyss.copy(alpha = 0.62f)).padding(start = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            countAnimals(count) + listOfNotNull(group, filter.ocean?.label, filter.threat?.label).joinToString("") { ", $it" },
            color = PrimaryText,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f, fill = false)
        )
        Box(
            Modifier.heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onClearClick).padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) { Text("Limpar", color = Coral, style = MaterialTheme.typography.labelLarge) }
    }
}

@Composable
internal fun FiltersButton(filter: AnimalFilter, onClick: () -> Unit, modifier: Modifier = Modifier) {
    NeryvaIconButton(if (filter.isActive) "Filtros, ativos" else "Filtros", onClick, modifier, size = 48.dp) {
        Icon(
            painterResource(R.drawable.ic_tune),
            contentDescription = null,
            tint = if (filter.isActive) Coral else PrimaryText,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun NoMatches(onClearClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.padding(horizontal = 20.dp)) {
        Text("Ninguém por aqui", color = PrimaryText, style = MaterialTheme.typography.headlineMedium)
        Text(
            "Nenhum animal da coleção combina com esses filtros.",
            color = PrimaryText.copy(alpha = 0.84f),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 6.dp, bottom = 18.dp)
        )
        NeryvaButton("Limpar filtros", onClearClick)
    }
}

@Composable
private fun AnimalPage(
    animal: Animal,
    favorite: Boolean,
    pageOffset: () -> Float,
    onFavoriteToggle: () -> Unit,
    onClick: () -> Unit
) {
    Box(
        Modifier
            .fillMaxSize()
            .clipToBounds()
            .clickable(role = Role.Button, onClickLabel = "Conhecer ${animal.name}", onClick = onClick)
    ) {
        AnimalBackdrop(
            animal.id,
            animal.scientificName,
            Modifier.fillMaxSize().graphicsLayer { translationX = pageOffset() * size.width * 0.35f }
        )
        DepthScrim()
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 20.dp, end = 16.dp, bottom = StripHeight + 12.dp)
        ) {
            Text(animal.name.breakable(), color = PrimaryText, style = MaterialTheme.typography.headlineLarge)
            FlowRow(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    animal.scientificName,
                    color = PrimaryText.copy(alpha = 0.84f),
                    style = MaterialTheme.typography.bodyLarge,
                    fontStyle = FontStyle.Italic
                )
                conservationLabel(animal.conservation)?.let {
                    Text(it, color = Coral, style = MaterialTheme.typography.bodyLarge)
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                NeryvaButton("Chegar mais perto", onClick)
                Box(Modifier.weight(1f))
                FavoriteButton(favorite, animal.name, onFavoriteToggle)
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

/** Every animal of the group. The one on screen stays in the middle. */
@Composable
private fun PhotoStrip(animals: List<Animal>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val list = rememberLazyListState()
    LaunchedEffect(animals, selected) {
        val item = list.layoutInfo.visibleItemsInfo.firstOrNull()?.size ?: 0
        list.animateScrollToItem(selected, -(list.layoutInfo.viewportSize.width - item) / 2 + list.layoutInfo.beforeContentPadding)
    }
    LazyRow(
        modifier.fillMaxWidth().height(StripHeight).selectableGroup(),
        state = list,
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        itemsIndexed(animals, key = { _, item -> item.id }) { index, item ->
            Box(
                Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .selectable(selected = index == selected, role = Role.Tab, onClick = { onSelect(index) })
                    .semantics { contentDescription = item.name },
                contentAlignment = Alignment.Center
            ) {
                AnimalPhoto(
                    item.id,
                    item.scientificName,
                    SmallPhoto,
                    Modifier
                        .size(if (index == selected) 56.dp else 46.dp)
                        .clip(CircleShape)
                        .border(if (index == selected) 3.dp else 1.dp, if (index == selected) Coral else PrimaryText.copy(alpha = 0.5f), CircleShape)
                )
            }
        }
    }
}
