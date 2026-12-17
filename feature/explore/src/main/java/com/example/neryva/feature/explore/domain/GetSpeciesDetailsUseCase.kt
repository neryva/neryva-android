package com.example.neryva.feature.explore.domain

class GetSpeciesDetailsUseCase(
    private val repository: ExploreRepository
) {
    suspend operator fun invoke(id: String) = repository.getSpeciesById(id)
}
