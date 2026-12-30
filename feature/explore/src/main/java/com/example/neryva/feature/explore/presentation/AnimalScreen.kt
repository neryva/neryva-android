package com.example.neryva.feature.explore.presentation

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.example.neryva.core.designsystem.component.NeryvaButton
import com.example.neryva.core.designsystem.component.NeryvaIconButton
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.core.designsystem.theme.Coral
import com.example.neryva.core.designsystem.theme.PrimaryText
import com.example.neryva.core.designsystem.theme.SecondaryText
import com.example.neryva.feature.explore.R
import com.example.neryva.feature.explore.data.AnimalRepository
import com.example.neryva.feature.explore.data.Article
import com.example.neryva.feature.explore.data.OceanStats
import com.example.neryva.feature.explore.data.PhotoCredit
import com.example.neryva.feature.explore.data.conservationLabel
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Starts with what the app already knows and fills in the rest from OBIS and Wikipedia. */
private class AnimalFacts(private val animal: SavedAnimal, private val repository: AnimalRepository) {
    private val bundled = repository.find(animal.id)

    val group = bundled?.let { known -> OceanGroup.entries.find { it.name == known.group } }
    var family by mutableStateOf(bundled?.family)
        private set
    var conservation by mutableStateOf(bundled?.conservation ?: animal.conservation)
        private set
    var article by mutableStateOf(bundled?.article)
        private set
    var credit by mutableStateOf(bundled?.credit)
        private set
    var spots by mutableStateOf(bundled?.spots.orEmpty())
        private set
    var stats by mutableStateOf<OceanStats?>(null)
        private set
    var heat by mutableStateOf<ImageBitmap?>(null)
        private set
    var loading by mutableStateOf(true)
        private set
    var failed by mutableStateOf(false)
        private set

    suspend fun load() {
        loading = true
        failed = false
        coroutineScope {
            attempt { article = repository.article(animal.id, animal.scientificName) }
            attempt { credit = repository.credit(animal.id, animal.scientificName) }
            attempt { stats = repository.obis.stats("taxonid=${animal.id}") }
            attempt {
                val grid = repository.obis.grid("taxonid=${animal.id}")
                if (bundled == null) spots = grid.hotspots()
                heat = withContext(Dispatchers.Default) { grid.toHeatMap() }
            }
            if (bundled == null) {
                attempt {
                    val taxon = repository.obis.taxon(animal.id)
                    family = taxon.family
                    conservation = taxon.conservation
                }
            }
        }
        loading = false
    }

    private fun CoroutineScope.attempt(block: suspend () -> Unit) = launch {
        try {
            block()
        } catch (_: IOException) {
            failed = true
        }
    }
}

@Composable
internal fun AnimalScreen(
    animal: SavedAnimal,
    favorite: Boolean,
    onLoaded: (SavedAnimal) -> Unit,
    onFavoriteToggle: () -> Unit,
    onMapClick: () -> Unit,
    onCompareClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val repository = LocalAnimals.current
    val context = LocalContext.current
    val bundled = repository.find(animal.id)
    val facts = remember(animal.id) { AnimalFacts(animal, repository) }
    val scroll = rememberScrollState()
    var attempt by remember { mutableIntStateOf(0) }

    LaunchedEffect(facts, attempt) {
        facts.load()
        if (!facts.failed) onLoaded(animal.copy(conservation = facts.conservation, spot = facts.spots.firstOrNull()))
    }

    fun open(url: String) = context.openOrExplain(Intent(Intent.ACTION_VIEW, url.toUri()), "Não foi possível abrir o navegador.")

    Box(Modifier.fillMaxSize().background(Abyss)) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
            Box(Modifier.fillMaxWidth().aspectRatio(0.9f).clipToBounds()) {
                AnimalPhoto(
                    animal.id,
                    animal.scientificName,
                    LargePhoto,
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { translationY = scroll.value * 0.45f }
                        .semantics { contentDescription = "Foto de ${animal.title}" }
                )
                DepthScrim()
                Column(Modifier.align(Alignment.BottomStart).padding(horizontal = 20.dp, vertical = 12.dp)) {
                    Text(animal.title.breakable(), color = PrimaryText, style = MaterialTheme.typography.headlineLarge)
                    if (animal.name != null) {
                        Text(
                            animal.scientificName,
                            color = PrimaryText.copy(alpha = 0.82f),
                            style = MaterialTheme.typography.bodyLarge,
                            fontStyle = FontStyle.Italic
                        )
                    }
                }
            }
            Column(Modifier.padding(horizontal = 20.dp).navigationBarsPadding()) {
                facts.credit?.let { credit -> PhotoCreditLine(credit) { open(credit.url) } }
                AnimalText(facts.article, facts.loading)
                facts.article?.url?.let { url ->
                    TextLink("Ler na Wikipédia" + if (facts.article?.text == null) ", em inglês" else "") { open(url) }
                }

                Text(
                    "Onde já foi visto",
                    color = PrimaryText,
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(top = 26.dp, bottom = 12.dp)
                )
                WorldPreview(facts.heat, facts.spots, animal.title, onMapClick)
                if (facts.failed) {
                    RetryMessage(
                        "Parte das informações não carregou. Confira sua internet.",
                        onRetry = { attempt++ },
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
                NeryvaButton("Ver no mapa", onMapClick, Modifier.fillMaxWidth().padding(top = 16.dp))
                if (bundled != null) {
                    NeryvaButton("Comparar tamanho", onCompareClick, Modifier.fillMaxWidth().padding(top = 10.dp), secondary = true)
                }
                Spacer(Modifier.height(26.dp))

                facts.stats?.let { stats ->
                    FactRow("Registros", formatCount(stats.records))
                    if (stats.firstYear != null && stats.lastYear != null) {
                        FactRow("Período", if (stats.firstYear == stats.lastYear) "${stats.firstYear}" else "${stats.firstYear} a ${stats.lastYear}")
                    }
                }
                conservationLabel(facts.conservation)?.let { FactRow("Conservação", it) }
                facts.group?.let { FactRow("Grupo", it.label) }
                facts.family?.let { FactRow("Família", it) }
                bundled?.let { FactRow("Tamanho", it.size.describe()) }
                bundled?.depth?.let { FactRow("Profundidade", "até ${formatCount(it.toLong())} m") }
                Text(
                    "Registros e classificação: OBIS. São observações reunidas ao longo dos anos, não a posição atual do animal." +
                        if (facts.article?.url != null && facts.article?.text != null) " Texto: Wikipédia, CC BY-SA 4.0." else "",
                    color = SecondaryText,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 10.dp, bottom = 28.dp)
                )
            }
        }
        Row(Modifier.fillMaxWidth().topBarFade(scroll).statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp)) {
            NeryvaIconButton("Voltar", onBackClick, size = 48.dp) {
                Icon(painterResource(R.drawable.ic_arrow_back), null, tint = PrimaryText, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.weight(1f))
            FavoriteButton(favorite, animal.title, onFavoriteToggle)
        }
    }
}

@Composable
private fun AnimalText(article: Article?, loading: Boolean) {
    val text = article?.text
    if (text == null && loading) {
        Box(Modifier.fillMaxWidth().height(96.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                Modifier.size(28.dp).semantics { contentDescription = "Carregando texto" },
                color = Coral,
                strokeWidth = 3.dp
            )
        }
    } else {
        Text(
            text ?: "Ainda não encontramos um texto em português sobre este animal.",
            color = if (text != null) PrimaryText else SecondaryText,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 10.dp)
        )
    }
}

@Composable
private fun PhotoCreditLine(credit: PhotoCredit, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            listOf(credit.author, credit.license.replace("Public domain", "domínio público").replace("Copyrighted free use", "uso livre"))
                .filter { it.isNotBlank() }
                .joinToString(", ", prefix = "Foto: ", postfix = ", via Wikimedia Commons"),
            color = SecondaryText,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun TextLink(label: String, onClick: () -> Unit) {
    Box(
        Modifier.heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.CenterStart
    ) { Text(label, color = Coral, style = MaterialTheme.typography.labelLarge) }
}

@Composable
private fun WorldPreview(heat: ImageBitmap?, spots: List<Offset>, name: String, onClick: () -> Unit) {
    val land = rememberLand()
    Canvas(
        Modifier
            .fillMaxWidth()
            .aspectRatio(2.2f)
            .clip(RoundedCornerShape(6.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "Mapa com os lugares onde ${name.lowercase()} já foi visto" }
    ) {
        val projection = ChartProjection(Offset.Zero, center, size.width / 360f)
        drawWorld(projection, land, heat)
        spots.forEach { spot ->
            val point = projection.toScreen(spot)
            drawCircle(Abyss, 6.dp.toPx(), point)
            drawCircle(Coral, 4.dp.toPx(), point)
        }
    }
}
