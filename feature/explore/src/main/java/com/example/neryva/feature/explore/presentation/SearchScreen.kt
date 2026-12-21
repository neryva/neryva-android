package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaInternalHeader
import com.example.neryva.core.designsystem.component.NeryvaSearchField
import com.example.neryva.core.designsystem.component.NeryvaSearchResultItem
import com.example.neryva.core.designsystem.theme.ActionBlue
import com.example.neryva.core.model.MarineSpecies
import com.example.neryva.feature.explore.R

@Composable
fun SearchScreen(
    species: List<MarineSpecies>,
    onBackClick: () -> Unit,
    onSpeciesClick: (MarineSpecies) -> Unit,
    onFiltersClick: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query, species) {
        if (query.isBlank()) species else species.filter {
            it.commonName.contains(query, ignoreCase = true) ||
                it.scientificName.contains(query, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp)
    ) {
        NeryvaInternalHeader(
            title = "Pesquisa",
            backDescription = "Voltar",
            onBack = onBackClick,
            backIcon = {
                Icon(painterResource(R.drawable.ic_chevron_right), null, tint = Color(0xFFF5FBFF))
            }
        )

        NeryvaSearchField(
            value = query,
            onValueChange = { query = it },
            placeholder = "Pesquisar animais",
            leadingContent = {
                Icon(painterResource(R.drawable.ic_explore), null, tint = ActionBlue)
            },
            trailingContent = {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.clickableNoRipple(onFiltersClick)
                ) {
                    Icon(painterResource(R.drawable.ic_map), null, tint = ActionBlue)
                }
            }
        )

        Text(
            text = if (query.isBlank()) "ENCONTRO DO ANIMAL" else "RESULTADOS",
            color = ActionBlue,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(top = 20.dp, bottom = 8.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    text = if (query.isBlank()) "Sugestões" else "Pesquisa atual",
                    color = Color(0xFFF5FBFF),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            items(filtered) { item ->
                NeryvaSearchResultItem(
                    image = painterResource(
                        when (item.id) {
                            "green-turtle" -> R.drawable.ocean_background3
                            "oceanic-manta-ray" -> R.drawable.ocean_background5
                            else -> R.drawable.ocean_background4
                        }
                    ),
                    imageDescription = item.commonName,
                    title = item.commonName,
                    subtitle = item.scientificName,
                    onClick = { onSpeciesClick(item) }
                )
            }
        }
    }
}

private fun Modifier.clickableNoRipple(onClick: () -> Unit): Modifier =
    this.clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = onClick)
