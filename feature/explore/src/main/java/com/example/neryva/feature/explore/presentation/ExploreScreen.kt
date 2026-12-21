package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.neryva.core.designsystem.component.NeryvaDiscoveryCard
import com.example.neryva.core.designsystem.component.NeryvaFilterChip
import com.example.neryva.core.designsystem.component.NeryvaIconButton
import com.example.neryva.core.designsystem.component.NeryvaNavigationItem
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.core.designsystem.theme.ActionBlue
import com.example.neryva.core.designsystem.theme.ElevatedSurface
import com.example.neryva.core.model.MarineSpecies
import com.example.neryva.feature.explore.R

@Composable
fun ExploreScreen(
    uiState: ExploreUiState,
    onSpeciesClick: (MarineSpecies) -> Unit,
    onExploreClick: () -> Unit = {},
    onMapClick: () -> Unit = {},
    onDiscoveriesClick: () -> Unit = {},
    onFavoritesClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Abyss)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        when {
            uiState.isLoading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            uiState.errorMessage != null -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = uiState.errorMessage)
            }

            else -> HomeContent(
                species = uiState.species,
                onSpeciesClick = onSpeciesClick,
                onExploreClick = onExploreClick,
                onMapClick = onMapClick,
                onDiscoveriesClick = onDiscoveriesClick,
                onFavoritesClick = onFavoritesClick,
                onProfileClick = onProfileClick,
                onNotificationsClick = onNotificationsClick
            )
        }
    }
}

@Composable
private fun HomeContent(
    species: List<MarineSpecies>,
    onSpeciesClick: (MarineSpecies) -> Unit,
    onExploreClick: () -> Unit,
    onMapClick: () -> Unit,
    onDiscoveriesClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onProfileClick: () -> Unit,
    onNotificationsClick: () -> Unit
) {
    var selectedFilter by remember { mutableIntStateOf(0) }
    var selectedNavigation by remember { mutableIntStateOf(0) }
    val filters = listOf("Todos", "Tubarões", "Baleias", "Tartarugas")

    Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = "Neryva",
                    modifier = Modifier.size(38.dp),
                    contentScale = ContentScale.Fit
                )
                Text(
                    text = "NERYVA",
                    color = Color(0xFFF5FBFF),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    modifier = Modifier.padding(start = 10.dp)
                )
                Spacer(modifier = Modifier.weight(1f))
                NeryvaIconButton(
                    contentDescription = "Notificações",
                    onClick = onNotificationsClick,
                    size = 42.dp
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_notifications),
                        contentDescription = null,
                        tint = ActionBlue,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }

        item {
            Column(modifier = Modifier.padding(top = 22.dp)) {
                Text(
                    text = "BEM-VINDO AO NERYVA",
                    color = ActionBlue,
                    style = MaterialTheme.typography.labelMedium,
                    letterSpacing = 1.3.sp
                )
                Text(
                    text = "Descubra o que acontece\nsob a superfície.",
                    color = Color(0xFFF5FBFF),
                    fontSize = 29.sp,
                    lineHeight = 34.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }
        }

        item {
            val featured = species.firstOrNull()
            NeryvaDiscoveryCard(
                image = painterResource(R.drawable.ocean_background2),
                imageDescription = "Exploração marinha",
                category = "EXPLORAÇÃO MARINHA",
                duration = "",
                title = "Explore o oceano",
                onClick = { featured?.let(onSpeciesClick) },
                height = 184.dp
            )
        }

        item {
            Text(
                text = "Animais em destaque",
                color = Color(0xFFF5FBFF),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = 10.dp)
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filters.indices.toList()) { index ->
                    NeryvaFilterChip(
                        label = filters[index],
                        selected = selectedFilter == index,
                        onClick = { selectedFilter = index }
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(species.take(3)) { item ->
                    Box(
                        modifier = Modifier
                            .width(188.dp)
                            .height(196.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(role = Role.Button, onClick = { onSpeciesClick(item) })
                    ) {
                        Image(
                            painter = painterResource(
                                when (item.id) {
                                    "whale-shark" -> R.drawable.ocean_background4
                                    "green-turtle" -> R.drawable.ocean_background3
                                    else -> R.drawable.ocean_background5
                                }
                            ),
                            contentDescription = item.commonName,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .height(74.dp)
                                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC07111E))))
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(10.dp)
                        ) {
                            Text(item.commonName, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(item.conservationStatus, color = ActionBlue, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        item { MenuLink("Mapa oceânico", "Veja as rotas registradas", R.drawable.ic_map, onMapClick) }
        item { MenuLink("Descobertas científicas", "Conheça as histórias do oceano", R.drawable.ic_book, onDiscoveriesClick) }
    }

    NeryvaBottomNavigation(
        items = listOf(
            NeryvaNavigationItem("Início") { selected -> Icon(painterResource(R.drawable.ic_home), null, tint = if (selected) ActionBlue else Color(0xFFA9C3D8), modifier = Modifier.size(21.dp)) },
            NeryvaNavigationItem("Explorar") { selected -> Icon(painterResource(R.drawable.ic_explore), null, tint = if (selected) ActionBlue else Color(0xFFA9C3D8), modifier = Modifier.size(21.dp)) },
            NeryvaNavigationItem("Mapa") { selected -> Icon(painterResource(R.drawable.ic_map), null, tint = if (selected) ActionBlue else Color(0xFFA9C3D8), modifier = Modifier.size(21.dp)) },
            NeryvaNavigationItem("Favoritos") { selected -> Icon(painterResource(R.drawable.ic_favorite), null, tint = if (selected) ActionBlue else Color(0xFFA9C3D8), modifier = Modifier.size(21.dp)) },
            NeryvaNavigationItem("Perfil") { selected -> Icon(painterResource(R.drawable.ic_person), null, tint = if (selected) ActionBlue else Color(0xFFA9C3D8), modifier = Modifier.size(21.dp)) }
        ),
        selectedIndex = selectedNavigation,
        onItemSelected = {
            selectedNavigation = it
            when (it) {
                1 -> onExploreClick()
                2 -> onMapClick()
                3 -> onFavoritesClick()
                4 -> onProfileClick()
            }
        },
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(start = 10.dp, end = 10.dp, bottom = 8.dp)
    )
    }
}

@Composable
private fun MenuLink(title: String, subtitle: String, iconResource: Int, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(62.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(ElevatedSurface.copy(alpha = 0.45f))
            .border(1.dp, Color(0x33263A54), RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color(0xFF12384C)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(iconResource),
                contentDescription = null,
                tint = ActionBlue,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.padding(start = 12.dp)) {
            Text(title, color = Color(0xFFF5FBFF), fontWeight = FontWeight.Bold)
            Text(subtitle, color = Color(0xFFA9C3D8), fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.weight(1f))
        Icon(
            painter = painterResource(R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = Color(0xFFB7C9D8),
            modifier = Modifier.size(22.dp)
        )
    }
}
