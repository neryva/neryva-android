package com.example.neryva.feature.explore.presentation

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import com.example.neryva.feature.explore.data.Animal
import com.example.neryva.feature.explore.data.conservationLabel

/** The names are also the ones used in the app's animal list. */
internal enum class Ocean(val label: String) {
    Atlantic("Atlântico"),
    Pacific("Pacífico"),
    Indian("Índico"),
    Arctic("Ártico"),
    Southern("Antártico")
}

internal enum class Threat(val label: String, private val codes: Set<String>) {
    Any("Qualquer ameaça", setOf("VU", "EN", "CR")),
    Vulnerable(conservationLabel("VU").orEmpty(), setOf("VU")),
    Endangered(conservationLabel("EN").orEmpty(), setOf("EN")),
    Critical(conservationLabel("CR").orEmpty(), setOf("CR"));

    fun matches(code: String?) = code in codes
}

/** Null means any ocean or any conservation status. */
internal data class AnimalFilter(
    val group: OceanGroup = OceanGroup.All,
    val ocean: Ocean? = null,
    val threat: Threat? = null
) {
    val isActive get() = this != AnimalFilter()

    fun matches(animal: Animal) = (group == OceanGroup.All || animal.group == group.name) &&
        (ocean == null || ocean.name in animal.oceans) &&
        (threat == null || threat.matches(animal.conservation))

    companion object {
        val Saver: Saver<AnimalFilter, kotlin.Any> = listSaver(
            save = { listOf(it.group.name, it.ocean?.name, it.threat?.name) },
            restore = { (group, ocean, threat) ->
                AnimalFilter(OceanGroup.valueOf(group!!), ocean?.let(Ocean::valueOf), threat?.let(Threat::valueOf))
            }
        )
    }
}

internal fun countAnimals(count: Int) = when (count) {
    0 -> "Nenhum animal"
    1 -> "1 animal"
    else -> "$count animais"
}
