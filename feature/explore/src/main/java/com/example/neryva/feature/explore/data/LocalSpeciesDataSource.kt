package com.example.neryva.feature.explore.data

import com.example.neryva.core.model.MarineSpecies

class LocalSpeciesDataSource {
    fun species(): List<MarineSpecies> = listOf(
        MarineSpecies(
            id = "whale-shark",
            commonName = "Tubar\u00e3o-baleia",
            scientificName = "Rhincodon typus",
            conservationStatus = "Em perigo",
            summary = "Maior esp\u00e9cie de peixe conhecida, encontrada em mares tropicais e temperados quentes."
        ),
        MarineSpecies(
            id = "green-turtle",
            commonName = "Tartaruga-verde",
            scientificName = "Chelonia mydas",
            conservationStatus = "Em perigo",
            summary = "Tartaruga marinha migrat\u00f3ria que faz ninhos em praias tropicais e subtropicais."
        ),
        MarineSpecies(
            id = "oceanic-manta-ray",
            commonName = "Jamanta-oce\u00e2nica",
            scientificName = "Mobula birostris",
            conservationStatus = "Vulner\u00e1vel",
            summary = "Raia filtradora de grande porte, conhecida por deslocamentos sazonais de longa dist\u00e2ncia."
        )
    )
}
