package com.example.neryva.feature.explore.presentation

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri

private class Source(val title: String, val description: String, val url: String)

private val MapSources = listOf(
    Source("OBIS", "Registros de animais marinhos, enviados por instituições do mundo todo", "https://obis.org/"),
    Source("Wikipédia", "Textos dos animais, com licença CC BY-SA 4.0", "https://pt.wikipedia.org/"),
    Source("Wikimedia Commons", "Fotos dos animais. Autor e licença aparecem na página de cada um", "https://commons.wikimedia.org/"),
    Source("Wikidata", "Parte dos nomes em português", "https://www.wikidata.org/"),
    Source("Natural Earth", "Contorno dos continentes", "https://www.naturalearthdata.com/")
)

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
            SettingsSection("O que é real")
            SettingsParagraph(
                "O Mapa mostra registros do OBIS, o sistema da UNESCO que reúne observações de vida marinha. " +
                    "São dados históricos, não posições ao vivo. As fotos no mapa marcam lugares com muitos registros de cada animal."
            )
            SourceLinks(MapSources)
        }
        item {
            SettingsSection("O que é simulado")
            SettingsParagraph(
                "No Rastreamento, no Histórico e nos Favoritos, posições, rotas, datas e distâncias foram criadas para demonstrar o app. " +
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
                "Registros mostram onde o animal foi visto, não onde ele está agora. " +
                    "Áreas mais claras também podem ter sido mais pesquisadas, e áreas vazias podem só não ter sido estudadas."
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
