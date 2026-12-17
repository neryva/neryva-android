package com.example.neryva.feature.explore.data

import com.example.neryva.core.model.MarineSpecies
import com.example.neryva.feature.explore.domain.ExploreRepository

class ExploreRepositoryImpl(
    private val dataSource: LocalSpeciesDataSource
) : ExploreRepository {
    override suspend fun getSpecies(): List<MarineSpecies> = dataSource.species()

    override suspend fun getSpeciesById(id: String): MarineSpecies? {
        return dataSource.species().firstOrNull { it.id == id }
    }
}
