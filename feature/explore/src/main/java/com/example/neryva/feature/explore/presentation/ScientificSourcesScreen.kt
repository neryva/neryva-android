package com.example.neryva.feature.explore.presentation

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri

private class Source(val title: String, val description: String, val url: String)

private val Institutions = listOf(
    Source("NOAA Fisheries", "Agência dos Estados Unidos para a vida marinha", "https://www.fisheries.noaa.gov/"),
    Source("Lista Vermelha da IUCN", "Estado de conservação das espécies", "https://www.iucnredlist.org/")
)

private val SpeciesPages = listOf(
    Source(
        "Tubarão-baleia",
        "Museu da Flórida, em inglês",
        "https://www.floridamuseum.ufl.edu/discover-fish/species-profiles/whale-shark/"
    ),
    Source("Tartaruga-verde", "NOAA Fisheries, em inglês", "https://www.fisheries.noaa.gov/species/green-turtle"),
    Source("Jamanta-oceânica", "NOAA Fisheries, em inglês", "https://www.fisheries.noaa.gov/species/giant-manta-ray")
)

@Composable
fun ScientificSourcesScreen(onBackClick: () -> Unit) {
    SettingsPage("Fontes científicas", "O que é referência e o que é simulação.", onBackClick) {
        item {
            SettingsSection("O que é simulado")
            SettingsParagraph(
                "Posições, rotas, datas e distâncias foram criadas para demonstrar o app. " +
                    "Atlas, Maré e Íris são personagens, não animais monitorados."
            )
        }
        item {
            SettingsSection("Instituições de referência")
            SourceLinks(Institutions)
        }
        item {
            SettingsSection("Saiba mais sobre cada espécie")
            SourceLinks(SpeciesPages)
        }
        item {
            SettingsSection("Limites dos dados")
            SettingsParagraph(
                "Mesmo registros reais têm lacunas e mostram onde o animal esteve, não onde ele está agora."
            )
        }
    }
}

@Composable
private fun SourceLinks(sources: List<Source>) {
    val context = LocalContext.current
    sources.forEachIndexed { index, source ->
        if (index > 0) SettingsDivider()
        SettingsLink(
            source.title,
            source.description,
            onClick = {
                context.openOrExplain(
                    Intent(Intent.ACTION_VIEW, source.url.toUri()),
                    "Não foi possível abrir o navegador."
                )
            }
        )
    }
}
