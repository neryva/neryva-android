package com.example.neryva.feature.explore.domain

import com.example.neryva.core.model.MarineSpecies

interface ExploreRepository {
    suspend fun getSpecies(): List<MarineSpecies>
    suspend fun getSpeciesById(id: String): MarineSpecies?
}
