package com.example.neryva.feature.explore.presentation

import com.example.neryva.core.model.MarineSpecies

data class ExploreUiState(
    val isLoading: Boolean = true,
    val species: List<MarineSpecies> = emptyList(),
    val selectedSpecies: MarineSpecies? = null,
    val favoriteIds: Set<String> = setOf("whale-shark", "green-turtle"),
    val errorMessage: String? = null
)
