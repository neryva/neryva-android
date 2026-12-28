package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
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

private const val DiverMeters = 1.8f

@Composable
fun NewAnimalDetailsScreen(
    species: MarineSpecies,
    favorite: Boolean,
    onFavoriteToggle: () -> Unit,
    onBackClick: () -> Unit,
    onTrackingClick: () -> Unit,
    onMapClick: () -> Unit,
    onCompareClick: () -> Unit,
    onAboutClick: () -> Unit
) {
    val profile = speciesProfile(species.id)
    val scroll = rememberScrollState()

    Box(Modifier.fillMaxSize().background(Abyss)) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
            Box(Modifier.fillMaxWidth().height(500.dp).clipToBounds()) {
                SpeciesVisual(
                    species.id,
                    species.commonName,
                    Modifier.fillMaxSize().graphicsLayer { translationY = scroll.value * 0.45f }
                )
                DepthScrim()
                BubbleLayer(Modifier.fillMaxSize())
                Column(Modifier.align(Alignment.BottomStart).padding(20.dp)) {
                    Text(species.commonName, color = PrimaryText, style = MaterialTheme.typography.headlineLarge)
                    Text(
                        species.scientificName,
                        color = PrimaryText.copy(alpha = 0.82f),
                        style = MaterialTheme.typography.bodyLarge,
                        fontStyle = FontStyle.Italic
                    )
                }
            }
            Column(Modifier.padding(horizontal = 20.dp).navigationBarsPadding()) {
                Text(
                    species.summary,
                    color = PrimaryText,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(top = 6.dp, bottom = 28.dp)
                )

                Text("Perto de um mergulhador", color = PrimaryText, style = MaterialTheme.typography.headlineMedium)
                val longest = maxOf(profile.sizeMeters, DiverMeters)
                SizeBar(species.commonName, profile.sizeLabel, profile.sizeMeters / longest, Coral)
                SizeBar("Mergulhador", "1,8 m", DiverMeters / longest, BrandCyan)

                NeryvaButton("Comparar com outro animal", onCompareClick, Modifier.padding(top = 18.dp), secondary = true)

                Spacer(Modifier.height(30.dp))
                profile.individual?.let { FactRow("Acompanhado", it) }
                FactRow("Conservação", species.conservationStatus)
                FactRow("Habitat", profile.habitat)
                FactRow("Alimentação", profile.diet)

                NeryvaButton("Ver trajetória", onTrackingClick, Modifier.fillMaxWidth().padding(top = 14.dp))
                NeryvaButton(
                    "Registros no mapa",
                    onMapClick,
                    Modifier.fillMaxWidth().padding(top = 10.dp),
                    secondary = true
                )
                NeryvaButton(
                    "Sobre a espécie",
                    onAboutClick,
                    Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 28.dp),
                    secondary = true
                )
            }
        }
        Row(Modifier.fillMaxWidth().topBarFade(scroll).statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp)) {
            NeryvaIconButton("Voltar", onBackClick, size = 48.dp) {
                Icon(painterResource(R.drawable.ic_arrow_back), null, tint = PrimaryText, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.weight(1f))
            FavoriteButton(favorite, species.commonName, onFavoriteToggle)
        }
    }
}

@Composable
private fun SizeBar(name: String, size: String, fraction: Float, color: Color) {
    Column(Modifier.fillMaxWidth().padding(top = 14.dp)) {
        Row(Modifier.fillMaxWidth()) {
            Text(name, color = PrimaryText, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
            Text(size, color = SecondaryText, style = MaterialTheme.typography.bodyMedium)
        }
        Box(Modifier.padding(top = 6.dp).fillMaxWidth(fraction).height(8.dp).background(color))
    }
}
