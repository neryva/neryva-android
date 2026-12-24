package com.example.neryva.feature.explore.data

import android.content.Context
import android.net.Uri
import android.util.JsonReader
import androidx.compose.ui.geometry.Offset
import com.example.neryva.feature.explore.R
import java.io.File
import java.io.InputStream
import java.text.Normalizer
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** [name] is the Portuguese name when one is known. [records] is null when the source does not report it. */
internal data class OceanSpecies(val id: Int, val scientificName: String, val name: String?, val records: Long?)

/** [conservation] is the IUCN code (VU, EN, CR), present only for threatened species. */
internal data class OceanTaxon(val species: OceanSpecies, val family: String?, val conservation: String?)

internal data class OceanStats(val records: Long, val species: Int, val firstYear: Int?, val lastYear: Int?)

/** World grid of record counts, row by row from the north-west corner. */
internal class RecordGrid(val counts: IntArray) {
    /** Up to [limit] places with many records, far from each other. Points are (longitude, latitude). */
    fun hotspots(limit: Int = 5): List<Offset> {
        val busiest = counts.indices.filter { counts[it] > 0 }.sortedByDescending { counts[it] }
        val minimum = (busiest.firstOrNull()?.let(counts::get) ?: 0) * 0.02
        val found = mutableListOf<Offset>()
        for (index in busiest) {
            if (found.size == limit || counts[index] < minimum) break
            val point = Offset(
                (-180 + (index % Columns + 0.5) * CellDegrees).toFloat(),
                (90 - (index / Columns + 0.5) * CellDegrees).toFloat()
            )
            // Records without coordinates are often stored at 0, 0.
            if (abs(point.x) + abs(point.y) > 12 && found.all { (it - point).getDistance() > 20 }) found += point
        }
        return found
    }

    companion object {
        const val Columns = 256
        const val Rows = 128
        const val CellDegrees = 360.0 / Columns
    }
}

/** Reads animal records from OBIS (https://obis.org). Responses stay on disk, so visited maps open offline. */
internal class ObisRepository(private val context: Context) {
    private val cache = HttpCache(File(context.cacheDir, "obis"), "https://api.obis.org/v3/")

    private val portugueseNames: Map<Int, Pair<String, String>> by lazy {
        context.resources.openRawResource(R.raw.animal_names_pt).bufferedReader().useLines { lines ->
            lines.map { it.split('|') }.filter { it.size == 3 }.associate { it[0].toInt() to (it[1] to it[2]) }
        }
    }

    suspend fun grid(taxon: String): RecordGrid = cache.load("occurrence/grid/3?$taxon", ::parseGrid)

    suspend fun stats(taxon: String): OceanStats = cache.load("statistics?$taxon") { input ->
        val json = JSONObject(input.bufferedReader().readText())
        val years = json.optJSONArray("yearrange")
        OceanStats(
            records = json.getLong("records"),
            species = json.getInt("species"),
            firstYear = years?.optInt(0)?.takeIf { it > 0 },
            lastYear = years?.optInt(1)?.takeIf { it > 0 }
        )
    }

    /** Pages hold taxa of any rank, so a page can return fewer species than [PageSize]; null means the end. */
    suspend fun speciesPage(taxon: String, page: Int): List<OceanSpecies>? =
        cache.load("checklist?$taxon&skip=${page * PageSize}&size=$PageSize", ::parseChecklist)

    suspend fun speciesNear(taxon: String, longitude: Int, latitude: Int): List<OceanSpecies> {
        val west = (longitude - 2).coerceAtLeast(-180)
        val east = (longitude + 2).coerceAtMost(180)
        val south = (latitude - 2).coerceAtLeast(-90)
        val north = (latitude + 2).coerceAtMost(90)
        val area = "POLYGON(($west $south,$east $south,$east $north,$west $north,$west $south))"
        return cache.load("checklist?$taxon&geometry=${Uri.encode(area)}&size=60", ::parseChecklist).orEmpty()
    }

    suspend fun searchPortuguese(query: String): List<OceanSpecies> = withContext(Dispatchers.IO) {
        val text = query.plain()
        portugueseNames.filter { (_, names) -> text in names.second.plain() || text in names.first.plain() }
            .map { (id, names) -> OceanSpecies(id, names.first, names.second, null) }
            .sortedBy { !it.name.orEmpty().plain().startsWith(text) }
    }

    suspend fun searchScientific(query: String): List<OceanSpecies> =
        cache.load("taxon/complete/${Uri.encode(query.trim())}") { input ->
            val results = org.json.JSONArray(input.bufferedReader().readText())
            (0 until results.length()).map(results::getJSONObject)
                .filter {
                    it.optString("kingdom") == "Animalia" && it.optString("rank") == "Species" &&
                        it.optString("acceptedNameUsageID") == it.getInt("id").toString()
                }
                .map { species(it.getInt("id"), it.getString("scientificName"), null) }
        }

    suspend fun taxon(id: Int): OceanTaxon = cache.load("taxon/$id") { input ->
        val json = JSONObject(input.bufferedReader().readText()).getJSONArray("results").getJSONObject(0)
        OceanTaxon(
            species = species(id, json.getString("scientificName"), null),
            family = json.optString("family").ifBlank { null },
            conservation = json.optString("category").ifBlank { null }
        )
    }

    private fun species(id: Int, scientificName: String, records: Long?) =
        OceanSpecies(id, scientificName, portugueseNames[id]?.second, records)

    private fun parseChecklist(input: InputStream): List<OceanSpecies>? {
        val results = JSONObject(input.bufferedReader().readText()).getJSONArray("results")
        if (results.length() == 0) return null
        return (0 until results.length()).map(results::getJSONObject)
            .filter { it.optString("taxonRank") == "Species" && it.optBoolean("is_marine", true) }
            .map { species(it.getInt("taxonID"), it.getString("scientificName"), it.optLong("records")) }
    }

    /** Streams the file, since the grid for all animals has about 5 MB of JSON. */
    private fun parseGrid(input: InputStream): RecordGrid {
        val counts = IntArray(RecordGrid.Columns * RecordGrid.Rows)
        JsonReader(input.bufferedReader()).use { json ->
            json.readObject { key ->
                if (key != "features") return@readObject json.skipValue()
                json.beginArray()
                while (json.hasNext()) {
                    var west = 0.0
                    var south = 0.0
                    var records = 0L
                    json.readObject { field ->
                        when (field) {
                            "geometry" -> json.readObject { part ->
                                if (part == "coordinates") {
                                    repeat(3) { json.beginArray() }
                                    west = json.nextDouble()
                                    south = json.nextDouble()
                                    json.endArray()
                                    while (json.hasNext()) json.skipValue()
                                    repeat(2) { json.endArray() }
                                } else {
                                    json.skipValue()
                                }
                            }
                            "properties" -> json.readObject { part ->
                                if (part == "n") records = json.nextLong() else json.skipValue()
                            }
                            else -> json.skipValue()
                        }
                    }
                    val column = ((west + 180) / RecordGrid.CellDegrees + 0.5).toInt()
                    val row = RecordGrid.Rows - 1 - ((south + 90) / RecordGrid.CellDegrees + 0.5).toInt()
                    if (column in 0 until RecordGrid.Columns && row in 0 until RecordGrid.Rows) {
                        counts[row * RecordGrid.Columns + column] = records.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                    }
                }
                json.endArray()
            }
        }
        return RecordGrid(counts)
    }

    private inline fun JsonReader.readObject(onField: (String) -> Unit) {
        beginObject()
        while (hasNext()) onField(nextName())
        endObject()
    }

    private fun String.plain() = Normalizer.normalize(trim().lowercase(), Normalizer.Form.NFD)
        .filter { it.isLetterOrDigit() }

    companion object {
        const val PageSize = 50
    }
}
