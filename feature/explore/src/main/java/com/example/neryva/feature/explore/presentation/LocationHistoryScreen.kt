package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaInternalHeader
import com.example.neryva.core.designsystem.component.NeryvaTimeline
import com.example.neryva.core.designsystem.component.NeryvaTimelineEntry
import com.example.neryva.feature.explore.R

@Composable
fun LocationHistoryScreen(onBackClick: () -> Unit) {
    val entries = listOf(
        NeryvaTimelineEntry("16 MAI", "Localização atual • Observatório Subaquático"),
        NeryvaTimelineEntry("05 JAN", "Baía do Baleia • Recife costeiro"),
        NeryvaTimelineEntry("27 SET", "Atlântico Equatorial"),
        NeryvaTimelineEntry("12 AGO", "Costa da Amazônia Azul"),
        NeryvaTimelineEntry("21 JUN", "Atlântico Norte")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07111E))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp)
    ) {
        NeryvaInternalHeader(
            title = "Histórico de localizações",
            subtitle = "Rastros observados",
            backDescription = "Voltar",
            onBack = onBackClick,
            backIcon = { Icon(painterResource(R.drawable.ic_arrow_back), null, tint = Color(0xFFF5FBFF)) }
        )
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 12.dp)) {
            entries.forEachIndexed { index, entry ->
                NeryvaTimeline(
                    entries = entries,
                    currentIndex = index,
                    modifier = Modifier
                )
            }
        }
    }
}
