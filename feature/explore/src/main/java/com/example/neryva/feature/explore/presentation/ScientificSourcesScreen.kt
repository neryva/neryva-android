package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaInternalHeader
import com.example.neryva.core.designsystem.theme.ActionBlue
import com.example.neryva.feature.explore.R

@Composable
fun ScientificSourcesScreen(onBackClick: () -> Unit) {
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
                title = "Fontes científicas",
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
            Text("TRANSPARÊNCIA DOS DADOS", color = ActionBlue, style = MaterialTheme.typography.labelSmall)
            Text(
                text = "Fontes científicas",
                color = Color(0xFFF5FBFF),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = "Entenda a diferença entre referência científica e simulação.",
                color = Color(0xFFA9C3D8),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        item { SourceCard("AS COORDENADAS", "As coordenadas de protótipo não são dados de campo.") }
        item { SourceCard("ORIGEM DOS REGISTROS", "A base demonstrativa foi criada para testar trajetórias, datas e interações.") }
        item { SourceCard("INSTITUIÇÕES DE REFERÊNCIA", "NOAA Fisheries e IUCN são referências de educação e conservação marinha.") }
        item { SourceCard("ATUALIZAÇÕES", "As datas exibidas nos trajetórios fazem parte de simulação.") }
        item { SourceCard("LIMITAÇÕES", "Mesmo quando reais, registros históricos podem ter lacunas e não indicar posição em tempo real.") }
    }
}

@Composable
private fun SourceCard(title: String, description: String) {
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
