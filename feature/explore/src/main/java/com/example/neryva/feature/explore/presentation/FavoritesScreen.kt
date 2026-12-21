package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.sp
import com.example.neryva.core.designsystem.component.NeryvaBottomNavigation
import com.example.neryva.core.designsystem.component.NeryvaNavigationItem
import com.example.neryva.core.designsystem.component.NeryvaSearchResultItem
import com.example.neryva.core.designsystem.theme.ActionBlue
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.core.model.MarineSpecies
import com.example.neryva.feature.explore.R

@Composable
fun FavoritesScreen(
    species: List<MarineSpecies>,
    onSpeciesClick: (MarineSpecies) -> Unit,
    onHomeClick: () -> Unit,
    onExploreClick: () -> Unit,
    onMapClick: () -> Unit,
    onDiscoveriesClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().background(Abyss).windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(R.drawable.logo), null, Modifier.size(28.dp))
                    Text("NERYVA", color = Color(0xFFF5FBFF), fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp), letterSpacing = 2.sp)
                    Spacer(Modifier.weight(1f))
                    Icon(painterResource(R.drawable.ic_notifications), null, tint = ActionBlue)
                }
            }
            item {
                Column(Modifier.padding(top = 18.dp, bottom = 4.dp)) {
                    Text("ÁREA DE SALVAS", color = ActionBlue, style = MaterialTheme.typography.labelSmall)
                    Text("Meus favoritos", color = Color(0xFFF5FBFF), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
                    Text("2 espécies que você escolheu acompanhar", color = Color(0xFFA9C3D8), style = MaterialTheme.typography.bodyMedium)
                }
            }
            items(species.take(2)) { item ->
                NeryvaSearchResultItem(
                    image = painterResource(if (item.id == "green-turtle") R.drawable.ocean_background3 else R.drawable.ocean_background4),
                    imageDescription = item.commonName,
                    title = item.commonName,
                    subtitle = item.scientificName,
                    onClick = { onSpeciesClick(item) },
                    trailingContent = { Icon(painterResource(R.drawable.ic_favorite), null, tint = ActionBlue) }
                )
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
            selectedIndex = 3,
            onItemSelected = {
                when (it) { 0 -> onHomeClick(); 1 -> onExploreClick(); 2 -> onMapClick(); 4 -> onProfileClick() }
            },
            modifier = Modifier.align(Alignment.BottomCenter).padding(start = 10.dp, end = 10.dp, bottom = 8.dp)
        )
    }
}
