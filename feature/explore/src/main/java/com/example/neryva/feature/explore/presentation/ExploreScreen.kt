package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.neryva.core.model.MarineSpecies

@Composable
fun ExploreScreen(
    uiState: ExploreUiState,
    onSpeciesClick: (MarineSpecies) -> Unit
) {
    when {
        uiState.isLoading -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(modifier = Modifier.padding(horizontal = 24.dp))
            }
        }

        uiState.errorMessage != null -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = uiState.errorMessage)
            }
        }

        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Explorar esp\u00e9cies",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                items(uiState.species) { item ->
                    SpeciesCard(
                        species = item,
                        onClick = { onSpeciesClick(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SpeciesCard(
    species: MarineSpecies,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = species.commonName, style = MaterialTheme.typography.titleLarge)
            Text(text = species.scientificName, style = MaterialTheme.typography.bodyMedium)
            Text(text = species.conservationStatus, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
