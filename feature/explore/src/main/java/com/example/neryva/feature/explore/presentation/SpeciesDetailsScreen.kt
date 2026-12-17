package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.neryva.core.model.MarineSpecies

@Composable
fun SpeciesDetailsScreen(
    species: MarineSpecies,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = species.commonName, style = MaterialTheme.typography.titleLarge)
        Text(text = species.scientificName, style = MaterialTheme.typography.bodyLarge)
        Text(text = "Status de conserva\u00e7\u00e3o: ${species.conservationStatus}", style = MaterialTheme.typography.bodyMedium)
        Text(text = species.summary, style = MaterialTheme.typography.bodyLarge)
        Button(onClick = onBackClick) {
            Text("Voltar para explorar")
        }
    }
}
