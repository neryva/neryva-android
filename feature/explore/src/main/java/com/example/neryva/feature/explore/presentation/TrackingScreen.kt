package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaButton
import com.example.neryva.core.designsystem.component.NeryvaInternalHeader
import com.example.neryva.core.designsystem.component.NeryvaOceanMap
import com.example.neryva.core.designsystem.component.NeryvaSimulationNotice
import com.example.neryva.core.designsystem.theme.ActionBlue
import com.example.neryva.feature.explore.R

@Composable
fun TrackingScreen(onBackClick: () -> Unit, onHistoryClick: () -> Unit = {}) {
    val route = listOf(
        Offset(0.18f, 0.68f), Offset(0.28f, 0.60f), Offset(0.39f, 0.55f),
        Offset(0.49f, 0.46f), Offset(0.62f, 0.38f), Offset(0.72f, 0.30f)
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07111E))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp)
    ) {
        NeryvaInternalHeader(
            title = "Rastreamento",
            subtitle = "REGISTRO DE LOCALIZAÇÃO",
            backDescription = "Voltar",
            onBack = onBackClick,
            backIcon = { Icon(painterResource(R.drawable.ic_arrow_back), null, tint = Color(0xFFF5FBFF)) }
        )
        NeryvaOceanMap(routePoints = route, height = 260.dp)
        NeryvaSimulationNotice(
            message = "Localização simulada. 16 mai 2025",
            icon = { Icon(painterResource(R.drawable.ic_map), null, tint = ActionBlue) },
            modifier = Modifier.padding(top = 14.dp)
        )
        androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
        NeryvaButton(
            label = "Ver histórico de locais",
            onClick = onHistoryClick,
            modifier = Modifier.padding(bottom = 20.dp)
        )
    }
}
