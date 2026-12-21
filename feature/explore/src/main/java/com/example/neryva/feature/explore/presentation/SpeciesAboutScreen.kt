package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import com.example.neryva.core.designsystem.component.NeryvaInternalHeader
import com.example.neryva.core.designsystem.theme.ActionBlue
import com.example.neryva.core.model.MarineSpecies
import com.example.neryva.feature.explore.R

@Composable
fun SpeciesAboutScreen(species: MarineSpecies, onBackClick: () -> Unit) {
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
                text = "GRANDES CETÁCEOS",
                color = ActionBlue,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(start = 20.dp, top = 10.dp)
            )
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
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(R.drawable.ocean_background4),
                    contentDescription = species.commonName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC07111E)))))
            }
        }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AboutItem("HÁBITAT", "Águas tropicais e temperadas dos oceanos.")
                AboutItem("ALIMENTAÇÃO", "Espécie filtradora que se alimenta de plâncton e pequenos organismos.")
                AboutItem("COMPORTAMENTO", "Rotas migratórias ligadas à temperatura das águas.")
                AboutItem("CONSERVAÇÃO", species.conservationStatus)
                Text(species.summary, color = Color(0xFFA9C3D8), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun AboutItem(title: String, value: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF142638).copy(alpha = 0.55f))
            .padding(14.dp)
    ) {
        Text(title, color = ActionBlue, style = MaterialTheme.typography.labelSmall)
        Text(value, color = Color(0xFFF5FBFF), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 5.dp))
    }
}
