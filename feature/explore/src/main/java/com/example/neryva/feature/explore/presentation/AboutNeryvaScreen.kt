package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.neryva.core.designsystem.component.NeryvaIconButton
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.core.designsystem.theme.PrimaryText
import com.example.neryva.feature.explore.R

@Composable
fun AboutNeryvaScreen(onBackClick: () -> Unit, onScientificSourcesClick: () -> Unit) {
    val context = LocalContext.current
    val version = remember { context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty() }

    Box(Modifier.fillMaxSize().background(Abyss)) {
        LazyColumn(Modifier.fillMaxSize().navigationBarsPadding(), contentPadding = PaddingValues(bottom = 32.dp)) {
            item {
                Box(Modifier.fillMaxWidth().height(400.dp)) {
                    Image(
                        painterResource(R.drawable.dive_whale),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    DepthScrim()
                    ScreenTitle(
                        "O oceano\nestá vivo",
                        "Conheça o projeto Neryva.",
                        Modifier.align(Alignment.BottomStart).padding(horizontal = 20.dp)
                    )
                }
            }
            item {
                SettingsSection("Nossa missão")
                SettingsParagraph("Aproximar as pessoas da vida marinha por meio da exploração e da ciência.")
            }
            item {
                SettingsSection("O projeto")
                Column(Modifier.padding(horizontal = 20.dp)) {
                    FactRow("Tipo", "Projeto conceitual de educação oceânica")
                    FactRow("Tecnologia", "Android nativo, com Kotlin e Jetpack Compose")
                    FactRow("Mapas", "Registros reais do OBIS e rotas simuladas")
                    FactRow("Versão", version)
                }
                SettingsDivider()
                SettingsLink("Fontes científicas", "Referências e limites dos dados", onScientificSourcesClick)
            }
        }
        Box(Modifier.statusBarsPadding().padding(start = 16.dp, top = 8.dp)) {
            NeryvaIconButton("Voltar", onBackClick, size = 48.dp) {
                Icon(painterResource(R.drawable.ic_arrow_back), null, tint = PrimaryText, modifier = Modifier.size(24.dp))
            }
        }
    }
}
