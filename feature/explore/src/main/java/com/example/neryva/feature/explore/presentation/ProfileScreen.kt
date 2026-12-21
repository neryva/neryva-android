package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaBottomNavigation
import com.example.neryva.core.designsystem.component.NeryvaMenuItem
import com.example.neryva.core.designsystem.component.NeryvaNavigationItem
import com.example.neryva.core.designsystem.component.NeryvaProfileIndicator
import com.example.neryva.core.designsystem.theme.ActionBlue
import com.example.neryva.feature.explore.R

@Composable
fun ProfileScreen(onHomeClick: () -> Unit, onExploreClick: () -> Unit, onMapClick: () -> Unit, onFavoritesClick: () -> Unit) {
    androidx.compose.foundation.layout.Box(
        Modifier.fillMaxSize().background(Color(0xFF07111E)).windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.foundation.Image(painterResource(R.drawable.logo), null, Modifier.size(30.dp))
                    Text("NERYVA", color = Color(0xFFF5FBFF), fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
                }
            }
            item {
                Text("MEU PERFIL", color = ActionBlue, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 18.dp))
                Text("Explorador do oceano", color = Color(0xFFF5FBFF), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    NeryvaProfileIndicator("02", "espécies favoritas", Modifier.weight(1f))
                    NeryvaProfileIndicator("03", "mapas visitados", Modifier.weight(1f))
                    NeryvaProfileIndicator("03", "descobertas", Modifier.weight(1f))
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                    NeryvaMenuItem("Minha coleção", "Animais, mapas e descobertas", {})
                    NeryvaMenuItem("Configurações", "Preferências e notificações", {})
                    NeryvaMenuItem("Sobre o Neryva", "Versão da plataforma", {})
                }
            }
        }

        NeryvaBottomNavigation(
            items = listOf(
                NeryvaNavigationItem("Início") { Icon(painterResource(R.drawable.ic_home), null, tint = if (it) ActionBlue else Color(0xFFA9C3D8), modifier = Modifier.size(21.dp)) },
                NeryvaNavigationItem("Explorar") { Icon(painterResource(R.drawable.ic_explore), null, tint = if (it) ActionBlue else Color(0xFFA9C3D8), modifier = Modifier.size(21.dp)) },
                NeryvaNavigationItem("Mapa") { Icon(painterResource(R.drawable.ic_map), null, tint = if (it) ActionBlue else Color(0xFFA9C3D8), modifier = Modifier.size(21.dp)) },
                NeryvaNavigationItem("Favoritos") { Icon(painterResource(R.drawable.ic_favorite), null, tint = if (it) ActionBlue else Color(0xFFA9C3D8), modifier = Modifier.size(21.dp)) },
                NeryvaNavigationItem("Perfil") { Icon(painterResource(R.drawable.ic_person), null, tint = if (it) ActionBlue else Color(0xFFA9C3D8), modifier = Modifier.size(21.dp)) }
            ),
            selectedIndex = 4,
            onItemSelected = { when (it) { 0 -> onHomeClick(); 1 -> onExploreClick(); 2 -> onMapClick(); 3 -> onFavoritesClick() } },
            modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter).padding(start = 10.dp, end = 10.dp, bottom = 8.dp)
        )
    }
}
