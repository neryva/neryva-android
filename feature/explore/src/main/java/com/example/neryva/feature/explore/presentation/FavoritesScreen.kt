package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaButton
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.core.model.MarineSpecies

@Composable
fun FavoritesScreen(
    species: List<MarineSpecies>,
    favoriteIds: Set<String>,
    onFavoriteToggle: (String) -> Unit,
    onSpeciesClick: (MarineSpecies) -> Unit,
    onTabSelected: (Int) -> Unit
) {
    val favorites = species.filter { it.id in favoriteIds }
    Column(Modifier.fillMaxSize().background(Abyss)) {
        LazyColumn(
            modifier = Modifier.weight(1f).statusBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ScreenTitle(
                    "Seus favoritos",
                    when (favorites.size) {
                        0 -> "Nada salvo ainda. Toque no coração de um animal para guardar aqui."
                        1 -> "1 animal que você acompanha."
                        else -> "${favorites.size} animais que você acompanha."
                    },
                    Modifier.padding(bottom = 6.dp)
                )
            }
            if (favorites.isEmpty()) {
                item { NeryvaButton("Encontrar animais", { onTabSelected(1) }) }
            }
            items(favorites, key = { it.id }) { item ->
                SpeciesPoster(item, true, { onFavoriteToggle(item.id) }, { onSpeciesClick(item) })
            }
        }
        ExploreTabBar(selectedIndex = 3, onTabSelected = onTabSelected)
    }
}
