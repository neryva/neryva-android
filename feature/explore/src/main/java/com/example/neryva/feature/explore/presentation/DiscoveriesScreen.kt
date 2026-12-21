package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neryva.core.designsystem.component.NeryvaBottomNavigation
import com.example.neryva.core.designsystem.component.NeryvaFilterChip
import com.example.neryva.core.designsystem.component.NeryvaNavigationItem
import com.example.neryva.core.designsystem.theme.ActionBlue
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.feature.explore.R

@Composable
fun DiscoveriesScreen(
    onDiscoveryClick: (String) -> Unit,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit = {},
    onExploreClick: () -> Unit = {},
    onMapClick: () -> Unit = {},
    onFavoritesClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    Box(Modifier.fillMaxSize().background(Abyss).windowInsetsPadding(WindowInsets.safeDrawing)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                NeryvaDiscoveriesHeader(onBackClick)
            }
            item {
                Text("CONHECIMENTO", color = ActionBlue, style = MaterialTheme.typography.labelSmall)
                Text("Descobertas", color = Color(0xFFF5FBFF), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
                Text("Navegue pelas histórias da vida marinha", color = Color(0xFFA9C3D8), style = MaterialTheme.typography.bodyMedium)
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { NeryvaFilterChip("Todas", true, {}) }
                    item { NeryvaFilterChip("Migrar", false, {}) }
                    item { NeryvaFilterChip("Pesquisa", false, {}) }
                    item { NeryvaFilterChip("Espécies", false, {}) }
                }
            }
            item { DiscoveryCard("Migração / 6 min", "Como as baleias migram?", R.drawable.ocean_background2) { onDiscoveryClick("Como as baleias migram?") } }
            item { DiscoveryCard("Pesquisa / 3 min", "Navegadoras do oceano", R.drawable.ocean_background3) { onDiscoveryClick("Navegadoras do oceano") } }
            item { DiscoveryCard("Espécies / 5 min", "A vida nas profundezas", R.drawable.ocean_background5) { onDiscoveryClick("A vida nas profundezas") } }
        }

        NeryvaBottomNavigation(
            items = listOf(
                NeryvaNavigationItem("Início") { Icon(painterResource(R.drawable.ic_home), null, tint = if (it) ActionBlue else Color(0xFFA9C3D8), modifier = Modifier.size(21.dp)) },
                NeryvaNavigationItem("Explorar") { Icon(painterResource(R.drawable.ic_explore), null, tint = if (it) ActionBlue else Color(0xFFA9C3D8), modifier = Modifier.size(21.dp)) },
                NeryvaNavigationItem("Mapa") { Icon(painterResource(R.drawable.ic_map), null, tint = if (it) ActionBlue else Color(0xFFA9C3D8), modifier = Modifier.size(21.dp)) },
                NeryvaNavigationItem("Favoritos") { Icon(painterResource(R.drawable.ic_favorite), null, tint = if (it) ActionBlue else Color(0xFFA9C3D8), modifier = Modifier.size(21.dp)) },
                NeryvaNavigationItem("Perfil") { Icon(painterResource(R.drawable.ic_person), null, tint = if (it) ActionBlue else Color(0xFFA9C3D8), modifier = Modifier.size(21.dp)) }
            ),
            selectedIndex = 1,
            onItemSelected = {
                when (it) {
                    0 -> onHomeClick()
                    1 -> onExploreClick()
                    2 -> onMapClick()
                    3 -> onFavoritesClick()
                    4 -> onProfileClick()
                }
            },
            modifier = Modifier.align(Alignment.BottomCenter).padding(start = 10.dp, end = 10.dp, bottom = 8.dp)
        )
    }
}

@Composable
private fun NeryvaDiscoveriesHeader(onBackClick: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.size(42.dp).background(Color(0xFF142638), RoundedCornerShape(21.dp)).clickable(role = Role.Button, onClick = onBackClick),
            contentAlignment = Alignment.Center
        ) { Icon(painterResource(R.drawable.ic_arrow_back), null, tint = Color(0xFFF5FBFF)) }
        Spacer(Modifier.weight(1f))
        Image(painterResource(R.drawable.logo), null, Modifier.size(38.dp))
    }
}

@Composable
private fun DiscoveryCard(meta: String, title: String, image: Int, onClick: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth().height(145.dp).clip(RoundedCornerShape(20.dp)).clickable(role = Role.Button, onClick = onClick)
    ) {
        Image(painterResource(image), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xE607111E)))))
        Column(Modifier.align(Alignment.BottomStart).padding(14.dp)) {
            Text(meta, color = ActionBlue, style = MaterialTheme.typography.labelSmall)
            Text(title, color = Color(0xFFF5FBFF), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}
