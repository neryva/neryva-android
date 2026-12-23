package com.example.neryva.feature.explore.presentation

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaMenuItem
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.core.designsystem.theme.PrimaryText
import com.example.neryva.core.designsystem.theme.SecondaryText
import com.example.neryva.core.model.MarineSpecies
import com.example.neryva.feature.explore.R

@Composable
fun ProfileScreen(
    species: List<MarineSpecies>,
    favoriteCount: Int,
    onSpeciesClick: (MarineSpecies) -> Unit,
    onWhaleStoryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onTabSelected: (Int) -> Unit
) {
    val named = species.filter { speciesProfile(it.id).individual != null }

    Column(Modifier.fillMaxSize().background(Abyss)) {
        LazyColumn(
            modifier = Modifier.weight(1f).statusBarsPadding(),
            contentPadding = PaddingValues(top = 22.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                ScreenTitle(
                    "Minha exploração",
                    "Retorne aos animais e espécies que você conhece.",
                    Modifier.padding(horizontal = 20.dp)
                )
            }
            item {
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                    Counter(species.size, "espécies no catálogo", Modifier.weight(1f))
                    Counter(favoriteCount, "nos seus favoritos", Modifier.weight(1f))
                }
            }
            item {
                Text(
                    "Animais com nome",
                    color = PrimaryText,
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                LazyRow(
                    modifier = Modifier.padding(top = 12.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(named, key = { it.id }) { item ->
                        AnimalCard(speciesProfile(item.id).individual.orEmpty(), item.commonName, { onSpeciesClick(item) }) {
                            SpeciesVisual(item.id, null, Modifier.fillMaxSize())
                        }
                    }
                    item {
                        AnimalCard("Íris", "Baleia-azul", onWhaleStoryClick) {
                            Image(
                                painterResource(R.drawable.dive_whale),
                                null,
                                Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }
            item {
                Box(Modifier.padding(horizontal = 20.dp)) {
                    NeryvaMenuItem(
                        title = "Configurações",
                        description = "Idioma, acessibilidade e notificações",
                        onClick = onSettingsClick,
                        trailingContent = {
                            Icon(
                                painterResource(R.drawable.ic_chevron_right),
                                contentDescription = null,
                                tint = SecondaryText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    )
                }
            }
        }
        ExploreTabBar(selectedIndex = 4, onTabSelected = onTabSelected)
    }
}

@Composable
private fun Counter(value: Int, label: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text("$value", color = PrimaryText, style = MaterialTheme.typography.headlineLarge)
        Text(label, color = SecondaryText, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun AnimalCard(name: String, species: String, onClick: () -> Unit, visual: @Composable () -> Unit) {
    Box(
        Modifier
            .width(210.dp)
            .height(270.dp)
            .clip(PosterShape)
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        visual()
        DepthScrim()
        Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
            Text(name, color = PrimaryText, style = MaterialTheme.typography.headlineMedium)
            Text(species, color = PrimaryText.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyMedium)
        }
    }
}
