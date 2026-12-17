package com.example.neryva.feature.explore.domain

class GetSpeciesUseCase(
    private val repository: ExploreRepository
) {
    suspend operator fun invoke() = repository.getSpecies()
}
