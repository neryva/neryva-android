package com.example.neryva.feature.explore.data

import android.content.Context
import android.net.Uri
import android.util.JsonReader
import com.example.neryva.feature.explore.R
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.text.Normalizer
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

/** [name] is the Portuguese name when one is known. [records] is null when the source does not report it. */
internal data class OceanSpecies(val id: Int, val scientificName: String, val name: String?, val records: Long?)

internal data class OceanStats(val records: Long, val species: Int, val firstYear: Int?, val lastYear: Int?)

/** World grid of record counts, row by row from the north-west corner. */
internal class RecordGrid(val counts: IntArray) {
    companion object {
        const val Columns = 256
        const val Rows = 128
        const val CellDegrees = 360.0 / Columns
    }
}

/** Reads animal records from OBIS (https://obis.org). Responses stay on disk, so visited maps open offline. */
internal class ObisRepository(private val context: Context) {
    private val cache = File(context.cacheDir, "obis")

    private val portugueseNames: Map<Int, Pair<String, String>> by lazy {
        context.resources.openRawResource(R.raw.animal_names_pt).bufferedReader().useLines { lines ->
            lines.map { it.split('|') }.filter { it.size == 3 }.associate { it[0].toInt() to (it[1] to it[2]) }
        }
    }

    suspend fun grid(taxon: String): RecordGrid = load("occurrence/grid/3?$taxon", ::parseGrid)

    suspend fun stats(taxon: String): OceanStats = load("statistics?$taxon") { input ->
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
        load("checklist?$taxon&skip=${page * PageSize}&size=$PageSize", ::parseChecklist)

    suspend fun speciesNear(taxon: String, longitude: Int, latitude: Int): List<OceanSpecies> {
        val west = (longitude - 2).coerceAtLeast(-180)
        val east = (longitude + 2).coerceAtMost(180)
        val south = (latitude - 2).coerceAtLeast(-90)
        val north = (latitude + 2).coerceAtMost(90)
        val area = "POLYGON(($west $south,$east $south,$east $north,$west $north,$west $south))"
        return load("checklist?$taxon&geometry=${Uri.encode(area)}&size=60", ::parseChecklist).orEmpty()
    }

    suspend fun searchPortuguese(query: String): List<OceanSpecies> = withContext(Dispatchers.IO) {
        val text = query.plain()
        portugueseNames.filter { (_, names) -> text in names.second.plain() || text in names.first.plain() }
            .map { (id, names) -> OceanSpecies(id, names.first, names.second, null) }
            .sortedBy { !it.name.orEmpty().plain().startsWith(text) }
    }

    suspend fun searchScientific(query: String): List<OceanSpecies> =
        load("taxon/complete/${Uri.encode(query.trim())}") { input ->
            val results = org.json.JSONArray(input.bufferedReader().readText())
            (0 until results.length()).map(results::getJSONObject)
                .filter {
                    it.optString("kingdom") == "Animalia" && it.optString("rank") == "Species" &&
                        it.optString("acceptedNameUsageID") == it.getInt("id").toString()
                }
                .map { species(it.getInt("id"), it.getString("scientificName"), null) }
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

    private suspend fun <T> load(path: String, parse: (InputStream) -> T): T = withContext(Dispatchers.IO) {
        val file = File(cache, path.sha256())
        val fresh = System.currentTimeMillis() - file.lastModified() < CacheMillis
        if (!file.exists() || !fresh) {
            try {
                download(path, file)
            } catch (error: IOException) {
                if (!file.exists()) throw error
            }
        }
        try {
            file.inputStream().use(parse)
        } catch (error: JSONException) {
            file.delete()
            throw IOException("Unexpected OBIS response", error)
        } catch (error: IllegalStateException) {
            file.delete()
            throw IOException("Unexpected OBIS response", error)
        } catch (error: IOException) {
            file.delete()
            throw error
        }
    }

    private fun download(path: String, target: File) {
        cache.mkdirs()
        val partial = File.createTempFile("download", null, cache)
        val connection = URL("https://api.obis.org/v3/$path").openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 15_000
            connection.readTimeout = 60_000
            connection.setRequestProperty("User-Agent", "Neryva-Android")
            if (connection.responseCode != HttpURLConnection.HTTP_OK) throw IOException("HTTP ${connection.responseCode}")
            connection.inputStream.use { input -> partial.outputStream().use(input::copyTo) }
            if (!partial.renameTo(target)) throw IOException("Could not store the response")
        } finally {
            connection.disconnect()
            partial.delete()
        }
    }

    private fun String.sha256() = MessageDigest.getInstance("SHA-256").digest(toByteArray())
        .joinToString("") { "%02x".format(it) }

    private fun String.plain() = Normalizer.normalize(trim().lowercase(), Normalizer.Form.NFD)
        .filter { it.isLetterOrDigit() }

    companion object {
        const val PageSize = 50
        private val CacheMillis = TimeUnit.DAYS.toMillis(7)
    }
}
