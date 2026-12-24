package com.example.neryva.feature.explore.presentation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.neryva.feature.explore.data.ObisRepository
import com.example.neryva.feature.explore.data.OceanSpecies
import com.example.neryva.feature.explore.data.OceanStats
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal enum class OceanGroup(val label: String, scientificName: String) {
    All("Todos os animais", "Animalia"),
    Whales("Baleias e golfinhos", "Cetacea"),
    Sharks("Tubarões e raias", "Elasmobranchii"),
    Turtles("Tartarugas", "Chelonioidea"),
    Fish("Peixes ósseos", "Actinopterygii"),
    Seals("Focas e leões-marinhos", "Pinnipedia"),
    Manatees("Peixes-boi e dugongos", "Sirenia"),
    Birds("Aves", "Aves"),
    Octopuses("Polvos e lulas", "Cephalopoda"),
    Jellyfish("Águas-vivas", "Scyphozoa"),
    Corals("Corais e anêmonas", "Anthozoa"),
    Crustaceans("Crustáceos", "Crustacea"),
    Starfish("Estrelas e ouriços", "Echinodermata");

    val taxon = "scientificname=$scientificName"
}

internal data class OceanMapState(
    val group: OceanGroup = OceanGroup.All,
    val species: OceanSpecies? = null,
    val heat: ImageBitmap? = null,
    /** Places with many records, as (longitude, latitude). */
    val spots: List<Offset> = emptyList(),
    val stats: OceanStats? = null,
    val loading: Boolean = true,
    val failed: Boolean = false,
    val place: PlaceState? = null
) {
    val taxon get() = species?.let { "taxonid=${it.id}" } ?: group.taxon
}

/** [species] is null while loading. */
internal data class PlaceState(
    val longitude: Int,
    val latitude: Int,
    val species: List<OceanSpecies>? = null,
    val failed: Boolean = false
)

internal data class OceanListState(
    val query: String = "",
    val items: List<OceanSpecies> = emptyList(),
    val loading: Boolean = false,
    val failed: Boolean = false,
    val finished: Boolean = false
)

internal class OceanViewModel(private val repository: ObisRepository) : ViewModel() {
    private val _map = MutableStateFlow(OceanMapState())
    val map = _map.asStateFlow()

    private val _list = MutableStateFlow(OceanListState())
    val list = _list.asStateFlow()

    private var mapJob: Job? = null
    private var placeJob: Job? = null
    private var listJob: Job? = null
    private var nextPage = 0

    fun start() {
        if (mapJob == null) loadMap()
    }

    fun selectGroup(group: OceanGroup) {
        if (group == _map.value.group && _map.value.species == null) return
        show(OceanMapState(group = group))
        openList()
    }

    fun selectSpecies(species: OceanSpecies) = show(OceanMapState(group = _map.value.group, species = species))

    fun clearSpecies() = show(OceanMapState(group = _map.value.group))

    private fun show(state: OceanMapState) {
        placeJob?.cancel()
        _map.value = state
        loadMap()
    }

    fun loadMap() {
        mapJob?.cancel()
        _map.update { it.copy(loading = true, failed = false) }
        val taxon = _map.value.taxon
        mapJob = viewModelScope.launch {
            try {
                coroutineScope {
                    val stats = async { repository.stats(taxon) }
                    val grid = async { repository.grid(taxon) }
                    val total = stats.await()
                    _map.update { it.copy(stats = total) }
                    val records = grid.await()
                    val (heat, spots) = withContext(Dispatchers.Default) { records.toHeatMap() to records.hotspots() }
                    _map.update { it.copy(heat = heat, spots = spots, loading = false) }
                }
            } catch (_: IOException) {
                _map.update { it.copy(loading = false, failed = true) }
            }
        }
    }

    fun openPlace(longitude: Int, latitude: Int) {
        placeJob?.cancel()
        _map.update { it.copy(place = PlaceState(longitude, latitude)) }
        val taxon = _map.value.group.taxon
        placeJob = viewModelScope.launch {
            val result = try {
                PlaceState(longitude, latitude, repository.speciesNear(taxon, longitude, latitude))
            } catch (_: IOException) {
                PlaceState(longitude, latitude, failed = true)
            }
            _map.update { it.copy(place = result) }
        }
    }

    fun closePlace() {
        placeJob?.cancel()
        _map.update { it.copy(place = null) }
    }

    fun openList() {
        listJob?.cancel()
        nextPage = 0
        _list.value = OceanListState()
    }

    fun loadMore() {
        val state = _list.value
        if (state.loading || state.finished || state.query.isNotBlank()) return
        _list.update { it.copy(loading = true, failed = false) }
        val taxon = _map.value.group.taxon
        listJob = viewModelScope.launch {
            try {
                // The first results of a group can all be genera or families, so keep going until a species shows up.
                var found: List<OceanSpecies>?
                do {
                    found = repository.speciesPage(taxon, nextPage)
                    nextPage++
                } while (found != null && found.isEmpty())
                _list.update { current ->
                    current.copy(
                        items = (current.items + found.orEmpty()).distinctBy { it.id },
                        loading = false,
                        finished = found == null
                    )
                }
            } catch (_: IOException) {
                _list.update { it.copy(loading = false, failed = true) }
            }
        }
    }

    fun search(query: String) {
        listJob?.cancel()
        nextPage = 0
        _list.value = OceanListState(query = query, loading = query.isNotBlank())
        if (query.isBlank()) return
        listJob = viewModelScope.launch {
            val known = repository.searchPortuguese(query)
            _list.update { it.copy(items = known) }
            delay(350)
            try {
                val others = if (query.trim().length < 3) emptyList() else repository.searchScientific(query)
                _list.update { it.copy(items = (known + others).distinctBy { item -> item.id }, loading = false, finished = true) }
            } catch (_: IOException) {
                _list.update { it.copy(loading = false, failed = true) }
            }
        }
    }
}
