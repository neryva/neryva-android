package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaFilterChip
import com.example.neryva.core.designsystem.component.NeryvaIconButton
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.core.designsystem.theme.PrimaryText
import com.example.neryva.feature.explore.R

internal class Discovery(val title: String, val topic: String, val minutes: Int, val image: Int, val video: Int? = null)

internal const val WhaleStoryTitle = "Como as baleias migram?"

internal val Discoveries = listOf(
    Discovery("A vida nas profundezas", "Espécies", 5, R.drawable.poster_jelly, R.raw.video_4),
    Discovery(WhaleStoryTitle, "Migração", 6, R.drawable.dive_whale),
    Discovery("Navegadoras do oceano", "Pesquisa", 3, R.drawable.poster_shoal, R.raw.video_3)
)

@Composable
fun DiscoveriesScreen(
    onDiscoveryClick: (String) -> Unit,
    onBackClick: () -> Unit,
    onTabSelected: (Int) -> Unit
) {
    var topic by rememberSaveable { mutableStateOf("Todas") }
    val visible = Discoveries.filter { topic == "Todas" || it.topic == topic }

    Column(Modifier.fillMaxSize().background(Abyss)) {
        LazyColumn(
            modifier = Modifier.weight(1f).statusBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                NeryvaIconButton("Voltar", onBackClick, size = 48.dp) {
                    Icon(painterResource(R.drawable.ic_arrow_back), null, tint = PrimaryText, modifier = Modifier.size(24.dp))
                }
            }
            item { ScreenTitle("Histórias que\nvieram do fundo", "Leituras curtas sobre a vida marinha.") }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("Todas", "Migração", "Pesquisa", "Espécies")) {
                        NeryvaFilterChip(it, topic == it, { topic = it })
                    }
                }
            }
            items(visible, key = { it.title }) { story ->
                val featured = story == visible.first()
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(if (featured) 390.dp else 210.dp)
                        .clip(PosterShape)
                        .clickable(role = Role.Button, onClick = { onDiscoveryClick(story.title) })
                ) {
                    if (featured && story.video != null) {
                        LoopingVideo(story.video, story.image, Modifier.fillMaxSize())
                    } else {
                        Image(painterResource(story.image), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    }
                    DepthScrim()
                    Column(Modifier.align(Alignment.BottomStart).padding(18.dp)) {
                        Text(story.title, color = PrimaryText, style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "${story.topic}, ${story.minutes} min de leitura",
                            color = PrimaryText.copy(alpha = 0.8f),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
        ExploreTabBar(selectedIndex = -1, onTabSelected = onTabSelected)
    }
}
