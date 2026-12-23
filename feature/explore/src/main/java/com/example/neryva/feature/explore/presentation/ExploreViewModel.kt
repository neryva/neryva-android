package com.example.neryva.feature.explore.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.neryva.feature.explore.data.ExploreRepositoryImpl
import com.example.neryva.feature.explore.data.LocalSpeciesDataSource
import com.example.neryva.feature.explore.domain.GetSpeciesDetailsUseCase
import com.example.neryva.feature.explore.domain.GetSpeciesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ExploreViewModel(
    private val getSpeciesUseCase: GetSpeciesUseCase,
    private val getSpeciesDetailsUseCase: GetSpeciesDetailsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExploreUiState())
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    init {
        loadSpecies()
    }

    fun loadSpecies() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val species = getSpeciesUseCase()
            _uiState.update { current ->
                current.copy(
                    isLoading = false,
                    species = species
                )
            }
        }
    }

    fun selectSpecies(speciesId: String) {
        viewModelScope.launch {
            val species = getSpeciesDetailsUseCase(speciesId)
            _uiState.update { current ->
                if (species == null) {
                    current.copy(
                        selectedSpecies = null,
                        errorMessage = "Esp\u00e9cie n\u00e3o encontrada."
                    )
                } else {
                    current.copy(
                        selectedSpecies = species,
                        errorMessage = null
                    )
                }
            }
        }
    }

    fun toggleFavorite(speciesId: String) {
        _uiState.update { current ->
            val ids = current.favoriteIds
            current.copy(favoriteIds = if (speciesId in ids) ids - speciesId else ids + speciesId)
        }
    }

    companion object {
        val Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repository = ExploreRepositoryImpl(LocalSpeciesDataSource())
                return ExploreViewModel(
                    getSpeciesUseCase = GetSpeciesUseCase(repository),
                    getSpeciesDetailsUseCase = GetSpeciesDetailsUseCase(repository)
                ) as T
            }
        }
    }
}
