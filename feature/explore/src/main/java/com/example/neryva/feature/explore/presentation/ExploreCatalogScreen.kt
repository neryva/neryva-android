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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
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
fun ExploreCatalogScreen(
    species: List<MarineSpecies>,
    onSpeciesClick: (MarineSpecies) -> Unit,
    onSearchClick: () -> Unit,
    onFiltersClick: () -> Unit,
    onHomeClick: () -> Unit,
    onMapClick: () -> Unit = {},
    onFavoritesClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Abyss)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.logo),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "NERYVA",
                        color = androidx.compose.ui.graphics.Color(0xFFF5FBFF),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                    Spacer(Modifier.weight(1f))
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(androidx.compose.ui.graphics.Color(0xFF142638))
                            .clickable(role = Role.Button, onClick = onSearchClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(painterResource(R.drawable.ic_explore), null, tint = ActionBlue)
                    }
                }
            }

            item {
                Column(modifier = Modifier.padding(top = 18.dp, bottom = 4.dp)) {
                    Text("EM FOCO NO APP", color = ActionBlue, style = MaterialTheme.typography.labelMedium)
                    Text(
                        text = "Explore a vida marinha",
                        color = androidx.compose.ui.graphics.Color(0xFFF5FBFF),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Text(
                        text = "Conheça espécies únicas pelo planeta.",
                        color = androidx.compose.ui.graphics.Color(0xFFA9C3D8),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CatalogLink("Buscar animais", R.drawable.ic_explore, onSearchClick, Modifier.weight(1f))
                    CatalogLink("Filtrar resultados", R.drawable.ic_map, onFiltersClick, Modifier.weight(1f))
                }
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(20.dp))
                ) {
                    Image(
                        painter = painterResource(R.drawable.ocean_background2),
                        contentDescription = "Vida marinha",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Text(
                        text = "Atlas",
                        color = androidx.compose.ui.graphics.Color(0xFFF5FBFF),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp)
                    )
                }
            }

            item {
                Text(
                    text = "Iris",
                    color = androidx.compose.ui.graphics.Color(0xFFF5FBFF),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    "Baía do Baleia • Atlântico Equatorial", color = androidx.compose.ui.graphics.Color(0xFFA9C3D8), style = MaterialTheme.typography.bodySmall)
            }

            item {
                Text("Espécies", color = androidx.compose.ui.graphics.Color(0xFFF5FBFF), style = MaterialTheme.typography.titleLarge)
            }

            items(species) { item ->
                NeryvaSearchResultItem(
                    image = painterResource(
                        when (item.id) {
                            "green-turtle" -> R.drawable.ocean_background3
                            "oceanic-manta-ray" -> R.drawable.ocean_background5
                            else -> R.drawable.ocean_background4
                        }
                    ),
                    imageDescription = item.commonName,
                    title = item.commonName,
                    subtitle = item.scientificName,
                    onClick = { onSpeciesClick(item) }
                )
            }
        }

        NeryvaBottomNavigation(
            items = listOf(
                NeryvaNavigationItem("Início") { Icon(painterResource(R.drawable.ic_home), null, tint = if (it) ActionBlue else androidx.compose.ui.graphics.Color(0xFFA9C3D8), modifier = Modifier.size(21.dp)) },
                NeryvaNavigationItem("Explorar") { Icon(painterResource(R.drawable.ic_explore), null, tint = if (it) ActionBlue else androidx.compose.ui.graphics.Color(0xFFA9C3D8), modifier = Modifier.size(21.dp)) },
                NeryvaNavigationItem("Mapa") { Icon(painterResource(R.drawable.ic_map), null, tint = if (it) ActionBlue else androidx.compose.ui.graphics.Color(0xFFA9C3D8), modifier = Modifier.size(21.dp)) },
                NeryvaNavigationItem("Favoritos") { Icon(painterResource(R.drawable.ic_favorite), null, tint = if (it) ActionBlue else androidx.compose.ui.graphics.Color(0xFFA9C3D8), modifier = Modifier.size(21.dp)) },
                NeryvaNavigationItem("Perfil") { Icon(painterResource(R.drawable.ic_person), null, tint = if (it) ActionBlue else androidx.compose.ui.graphics.Color(0xFFA9C3D8), modifier = Modifier.size(21.dp)) }
            ),
            selectedIndex = 1,
            onItemSelected = {
                when (it) {
                    0 -> onHomeClick()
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
private fun CatalogLink(title: String, icon: Int, onClick: () -> Unit, modifier: Modifier) {
    Row(
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(androidx.compose.ui.graphics.Color(0xFF142638).copy(alpha = 0.55f))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(painterResource(icon), null, tint = ActionBlue, modifier = Modifier.size(20.dp))
        Text(title, color = androidx.compose.ui.graphics.Color(0xFFF5FBFF), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(start = 8.dp))
    }
}
