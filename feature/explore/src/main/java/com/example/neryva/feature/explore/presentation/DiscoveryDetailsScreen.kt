package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaIconButton
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.core.designsystem.theme.PrimaryText
import com.example.neryva.core.designsystem.theme.SecondaryText
import com.example.neryva.feature.explore.R

@Composable
fun DiscoveryDetailsScreen(title: String, onBackClick: () -> Unit) {
    val story = Discoveries.find { it.title == title } ?: Discoveries.first()
    val scroll = rememberScrollState()
    Box(Modifier.fillMaxSize().background(Abyss)) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
            Box(Modifier.fillMaxWidth().height(520.dp).clipToBounds()) {
                val media = Modifier.fillMaxSize().graphicsLayer { translationY = scroll.value * 0.45f }
                if (story.video != null) {
                    LoopingVideo(story.video, story.image, media)
                } else {
                    Image(painterResource(story.image), null, media, contentScale = ContentScale.Crop)
                }
                DepthScrim()
                Column(Modifier.align(Alignment.BottomStart).padding(20.dp)) {
                    Text(title, color = PrimaryText, style = MaterialTheme.typography.headlineLarge)
                    Text(
                        "${story.topic}, ${story.minutes} min de leitura",
                        color = PrimaryText.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
            Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp).navigationBarsPadding()) {
                Text(
                    "As rotas oceânicas ligam espécies, correntes e habitats em todo o planeta.",
                    color = PrimaryText,
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    "Pesquisadores registram como temperatura, correntes e disponibilidade de alimento influenciam os deslocamentos da vida marinha.",
                    color = SecondaryText,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(top = 18.dp, bottom = 32.dp)
                )
            }
        }
        NeryvaIconButton(
            "Voltar",
            onBackClick,
            Modifier.statusBarsPadding().padding(start = 16.dp, top = 8.dp),
            size = 48.dp
        ) {
            Icon(painterResource(R.drawable.ic_arrow_back), null, tint = PrimaryText, modifier = Modifier.size(24.dp))
        }
    }
}
