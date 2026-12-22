package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaFilterChip
import com.example.neryva.core.designsystem.component.NeryvaInternalHeader
import com.example.neryva.core.designsystem.component.NeryvaOceanMap
import com.example.neryva.core.designsystem.component.NeryvaBottomNavigation
import com.example.neryva.core.designsystem.component.NeryvaNavigationItem
import com.example.neryva.feature.explore.R

@Composable
fun GlobalMapScreen(
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onExploreClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val route = listOf(
        Offset(0.18f, 0.72f), Offset(0.31f, 0.64f), Offset(0.46f, 0.53f),
        Offset(0.58f, 0.43f), Offset(0.72f, 0.36f), Offset(0.84f, 0.29f)
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07111E))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp)
    ) {
        NeryvaInternalHeader(
            title = "Mapa global",
            backDescription = "Voltar",
            onBack = onBackClick,
            backIcon = { Icon(painterResource(R.drawable.ic_arrow_back), null, tint = Color(0xFFF5FBFF)) }
        )
        LazyRow {
            item { NeryvaFilterChip("Todos", true, {}) }
            item { androidx.compose.foundation.layout.Spacer(Modifier.padding(4.dp)); NeryvaFilterChip("Tubarão", false, {}) }
            item { androidx.compose.foundation.layout.Spacer(Modifier.padding(4.dp)); NeryvaFilterChip("Baleia", false, {}) }
            item { androidx.compose.foundation.layout.Spacer(Modifier.padding(4.dp)); NeryvaFilterChip("Tartaruga", false, {}) }
        }
        NeryvaOceanMap(
            routePoints = route,
            modifier = Modifier.padding(top = 14.dp),
            height = 310.dp
        )
        androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
        NeryvaBottomNavigation(
            items = listOf(
                NeryvaNavigationItem("Início") { Icon(painterResource(R.drawable.ic_home), null, tint = if (it) androidx.compose.ui.graphics.Color(0xFF41CFF4) else androidx.compose.ui.graphics.Color(0xFFA9C3D8), modifier = Modifier.size(21.dp)) },
                NeryvaNavigationItem("Explorar") { Icon(painterResource(R.drawable.ic_explore), null, tint = if (it) androidx.compose.ui.graphics.Color(0xFF41CFF4) else androidx.compose.ui.graphics.Color(0xFFA9C3D8), modifier = Modifier.size(21.dp)) },
                NeryvaNavigationItem("Mapa") { Icon(painterResource(R.drawable.ic_map), null, tint = if (it) androidx.compose.ui.graphics.Color(0xFF41CFF4) else androidx.compose.ui.graphics.Color(0xFFA9C3D8), modifier = Modifier.size(21.dp)) },
                NeryvaNavigationItem("Favoritos") { Icon(painterResource(R.drawable.ic_favorite), null, tint = if (it) androidx.compose.ui.graphics.Color(0xFF41CFF4) else androidx.compose.ui.graphics.Color(0xFFA9C3D8), modifier = Modifier.size(21.dp)) },
                NeryvaNavigationItem("Perfil") { Icon(painterResource(R.drawable.ic_person), null, tint = if (it) androidx.compose.ui.graphics.Color(0xFF41CFF4) else androidx.compose.ui.graphics.Color(0xFFA9C3D8), modifier = Modifier.size(21.dp)) }
            ),
            selectedIndex = 2,
            onItemSelected = {
                when (it) {
                    0 -> onHomeClick()
                    1 -> onExploreClick()
                    3 -> onFavoritesClick()
                    4 -> onProfileClick()
                }
            },
            modifier = Modifier.padding(bottom = 8.dp)
        )
    }
}
