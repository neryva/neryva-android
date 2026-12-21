package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.Image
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
import com.example.neryva.core.designsystem.component.NeryvaInternalHeader
import com.example.neryva.core.designsystem.theme.ActionBlue
import com.example.neryva.feature.explore.R

@Composable
fun DiscoveryDetailsScreen(title: String, onBackClick: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFF07111E)).windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        item {
            NeryvaInternalHeader(
                title = "Detalhes da descoberta",
                backDescription = "Voltar",
                onBack = onBackClick,
                backIcon = { Icon(painterResource(R.drawable.ic_arrow_back), null, tint = Color(0xFFF5FBFF)) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        item {
            Box(Modifier.padding(16.dp).fillMaxWidth().height(250.dp).clip(RoundedCornerShape(22.dp))) {
                Image(painterResource(R.drawable.ocean_background4), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC07111E)))))
                Text(title, color = Color(0xFFF5FBFF), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.BottomStart).padding(16.dp))
            }
        }
        item {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text("CONHECIMENTO RECENTE", color = ActionBlue, style = MaterialTheme.typography.labelSmall)
                Text("As rotas oceânicas ligam espécies, correntes e habitats em todo o planeta.", color = Color(0xFFA9C3D8), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 12.dp))
                Text("Pesquisadores registram como temperatura, correntes e disponibilidade de alimento influenciam os deslocamentos da vida marinha.", color = Color(0xFFA9C3D8), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 16.dp))
            }
        }
    }
}
