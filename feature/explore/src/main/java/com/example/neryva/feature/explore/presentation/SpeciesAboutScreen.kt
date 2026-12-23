package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaInternalHeader
import com.example.neryva.core.model.MarineSpecies
import com.example.neryva.feature.explore.R

@Composable
fun SpeciesAboutScreen(species: MarineSpecies, onBackClick: () -> Unit) {
    val profile = speciesProfile(species.id)
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .background(Color(0xFF07111E))
    ) {
        item {
            NeryvaInternalHeader(
                title = "Sobre a espécie",
                backDescription = "Voltar",
                onBack = onBackClick,
                backIcon = { Icon(painterResource(R.drawable.ic_arrow_back), null, tint = Color(0xFFF5FBFF)) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        item {
            Text(
                text = species.commonName,
                color = Color(0xFFF5FBFF),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 20.dp, top = 4.dp)
            )
        }
        item {
            Box(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(PosterShape)
            ) {
                SpeciesVisual(species.id, species.commonName, Modifier.fillMaxSize())
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC07111E)))))
            }
        }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                FactRow("Grupo", profile.group)
                FactRow("Tamanho", profile.sizeLabel)
                FactRow("Habitat", profile.habitat)
                FactRow("Alimentação", profile.diet)
                FactRow("Comportamento", profile.behavior)
                FactRow("Conservação", species.conservationStatus)
                Text(species.summary, color = Color(0xFFA9C3D8), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
