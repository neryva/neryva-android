package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaInternalHeader
import com.example.neryva.core.designsystem.theme.ActionBlue
import com.example.neryva.feature.explore.R

@Composable
fun CompareScreen(onBackClick: () -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07111E))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp)
    ) {
        item {
            NeryvaInternalHeader(
                title = "Comparar trajetórias",
                backDescription = "Voltar",
                onBack = onBackClick,
                backIcon = { Icon(painterResource(R.drawable.ic_arrow_back), null, tint = Color(0xFFF5FBFF)) }
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 12.dp)) {
                CompareCard("Atlas", "Atlântico Norte", R.drawable.ocean_background4, Modifier.weight(1f))
                CompareCard("Iris", "Baía da Baleia", R.drawable.ocean_background2, Modifier.weight(1f))
            }
        }
        item {
            Column(
                modifier = Modifier
                    .padding(top = 14.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF142638).copy(alpha = 0.55f))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("TRAJETÓRIA COMPARADA", color = ActionBlue, style = MaterialTheme.typography.labelSmall)
                CompareRow("Distância", "1.280 km", "1.050 km")
                CompareRow("Velocidade média", "4 pontos", "3 pontos")
                CompareRow("Último registro", "16 mai", "05 jan")
            }
        }
        item {
            Box(
                modifier = Modifier
                    .padding(top = 14.dp)
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF0E2435)),
                contentAlignment = Alignment.Center
            ) {
                Text("Mapa comparativo", color = Color(0xFFA9C3D8), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun CompareCard(name: String, location: String, image: Int, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(18.dp)).background(Color(0xFF142638).copy(alpha = 0.55f))) {
        Image(painterResource(image), name, Modifier.fillMaxWidth().height(130.dp), contentScale = ContentScale.Crop)
        Text(name, color = Color(0xFFF5FBFF), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 12.dp, top = 8.dp))
        Text(location, color = Color(0xFFA9C3D8), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 12.dp, bottom = 10.dp))
    }
}

@Composable
private fun CompareRow(label: String, left: String, right: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color(0xFFA9C3D8), style = MaterialTheme.typography.bodySmall)
        Text(left, color = Color(0xFFF5FBFF), style = MaterialTheme.typography.labelMedium)
        Text(right, color = Color(0xFF41CFF4), style = MaterialTheme.typography.labelMedium)
    }
}
