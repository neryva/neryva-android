package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaInternalHeader
import com.example.neryva.core.designsystem.component.NeryvaMenuItem
import com.example.neryva.core.designsystem.theme.ActionBlue
import com.example.neryva.feature.explore.R

@Composable
fun AboutNeryvaScreen(
    onBackClick: () -> Unit,
    onScientificSourcesClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07111E))
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            NeryvaInternalHeader(
                title = "Sobre o Neryva",
                backDescription = "Voltar",
                onBack = onBackClick,
                backIcon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = null,
                        tint = Color(0xFFF5FBFF)
                    )
                }
            )
        }
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(18.dp))
            ) {
                Image(
                    painter = painterResource(R.drawable.ocean_background),
                    contentDescription = "Sobre o projeto Neryva",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0xCC07111E))
                            )
                        )
                )
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("SOBRE O PROJETO", color = ActionBlue, style = MaterialTheme.typography.labelSmall)
                    Text(
                        text = "NERYVA",
                        color = Color(0xFFF5FBFF),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    Text(
                        text = "O oceano está vivo.",
                        color = Color(0xFFA9C3D8),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        item { AboutCard("NOSSA MISSÃO", "Aproximar as pessoas da vida marinha por meio da exploração e da ciência.") }
        item { AboutCard("TECNOLOGIAS", "Protótipo Android com mapas simulados, catálogo e visualização de trajetórias.") }
        item { AboutCard("CRÉDITOS", "Neryva - projeto conceitual de educação oceânica.") }
        item {
            NeryvaMenuItem(
                title = "Fontes científicas",
                description = "Veja as referências e avisos de limites",
                onClick = onScientificSourcesClick,
                trailingContent = {
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron_right),
                        contentDescription = null,
                        tint = Color(0xFFA9C3D8),
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
        }
    }
}

@Composable
private fun AboutCard(title: String, description: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF142638).copy(alpha = 0.55f), RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(title, color = ActionBlue, style = MaterialTheme.typography.labelSmall)
        Text(description, color = Color(0xFFF5FBFF), style = MaterialTheme.typography.bodyMedium)
    }
}
