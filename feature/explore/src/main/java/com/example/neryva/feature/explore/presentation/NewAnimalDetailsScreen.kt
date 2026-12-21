package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neryva.core.designsystem.component.NeryvaButton
import com.example.neryva.core.designsystem.component.NeryvaInternalHeader
import com.example.neryva.core.designsystem.theme.ActionBlue
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.core.model.MarineSpecies
import com.example.neryva.feature.explore.R

@Composable
fun NewAnimalDetailsScreen(
    species: MarineSpecies,
    onBackClick: () -> Unit,
    onTrackingClick: () -> Unit,
    onDiscoveriesClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Abyss)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                NeryvaInternalHeader(
                    title = "Detalhes do animal",
                    backDescription = "Voltar",
                    onBack = onBackClick,
                    backIcon = {
                        Icon(painterResource(R.drawable.ic_chevron_right), null, tint = Color(0xFFF5FBFF))
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(270.dp)
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    Image(
                        painter = painterResource(
                            when (species.id) {
                                "green-turtle" -> R.drawable.ocean_background3
                                "oceanic-manta-ray" -> R.drawable.ocean_background5
                                else -> R.drawable.ocean_background4
                            }
                        ),
                        contentDescription = species.commonName,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC07111E))))
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp)
                    ) {
                        Text("ANIMAL MONITORADO", color = ActionBlue, style = MaterialTheme.typography.labelSmall)
                        Text(species.commonName, color = Color(0xFFF5FBFF), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(species.scientificName, color = Color(0xFFB7C9D8), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    DetailInfo("Atlas", "Atlântico Norte • Atlântico Equatorial")
                    DetailInfo("Último monitoramento", if (species.id == "green-turtle") "Localização registrada" else "Recife próximo")

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.weight(1f)) { DetailInfo("Espécie", species.commonName) }
                        Box(modifier = Modifier.weight(1f)) { DetailInfo("Conservação", species.conservationStatus) }
                    }

                    Text(species.summary, color = Color(0xFFB7C9D8), style = MaterialTheme.typography.bodyMedium)

                    NeryvaButton(label = "Rastrear animal", onClick = onTrackingClick, modifier = Modifier.fillMaxWidth())
                    NeryvaButton(label = "Salvar espécie", onClick = onDiscoveriesClick, modifier = Modifier.fillMaxWidth(), secondary = true)
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun DetailInfo(title: String, value: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF142638).copy(alpha = 0.55f))
            .padding(14.dp)
    ) {
        Text(title, color = ActionBlue, style = MaterialTheme.typography.labelSmall)
        Text(value, color = Color(0xFFF5FBFF), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
    }
}
