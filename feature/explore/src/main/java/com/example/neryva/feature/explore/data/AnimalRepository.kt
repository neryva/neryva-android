package com.example.neryva.feature.explore.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import androidx.compose.ui.geometry.Offset
import androidx.core.text.HtmlCompat
import com.example.neryva.feature.explore.R
import java.io.File
import java.io.InputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * An animal that comes with the app: photo in assets, text and places where it was really recorded.
 * [group] is the name of an OceanGroup. [spots] are (longitude, latitude).
 */
internal data class Animal(
    val id: Int,
    val scientificName: String,
    val name: String,
    val group: String,
    val family: String,
    val conservation: String?,
    val spots: List<Offset>,
    val credit: PhotoCredit,
    val article: Article,
    /** One short curiosity. */
    val fact: String,
    /** Names of the Ocean entries where OBIS has a meaningful share of the records. */
    val oceans: List<String>,
    val size: AnimalSize,
    /** How deep it can be found, in meters, or null when no source was found. */
    val depth: Int?
)

/** About how big a large adult gets. [measure] says what was measured, such as "comprimento" or "envergadura". */
internal data class AnimalSize(val meters: Float, val measure: String)

internal data class PhotoCredit(val file: String, val author: String, val license: String) {
    val url get() = "https://commons.wikimedia.org/wiki/File:" + Uri.encode(file.replace(' ', '_'))
}

/** [text] is in Portuguese, or null when only another language has it. [url] is null for texts written for the app. */
internal data class Article(val text: String?, val url: String?)

private class WikiPage(val title: String, val text: String, val language: String, val photo: String?, val photoUrl: String?) {
    val url get() = "https://$language.wikipedia.org/wiki/" + Uri.encode(title.replace(' ', '_'))
    val isJpeg get() = photo != null && Regex("\\.jpe?g$", RegexOption.IGNORE_CASE).containsMatchIn(photo)
}

/** Photos and texts of animals. Species outside [catalog] are looked up on Wikipedia and Wikimedia Commons. */
internal class AnimalRepository(private val context: Context, val obis: ObisRepository) {
    private val cache = HttpCache(File(context.cacheDir, "animals"))
    private val downloads = Semaphore(3)
    private val bitmaps = object : LruCache<String, Bitmap>(40 * 1024) {
        override fun sizeOf(key: String, value: Bitmap) = value.byteCount / 1024
    }

    val catalog: List<Animal> by lazy {
        context.resources.openRawResource(R.raw.map_animals).bufferedReader().useLines { lines ->
            lines.filter { it.isNotBlank() }.map { parseAnimal(it.split('|')) }.toList()
        }
    }

    private val byId by lazy { catalog.associateBy { it.id } }

    fun find(id: Int): Animal? = byId[id]

    fun isBundled(id: Int) = id in byId

    fun cachedPhoto(id: Int, pixels: Int): Bitmap? = bitmaps["$id/${step(pixels)}"]

    /** Photo whose shorter side has about [pixels], or null when none is known. */
    suspend fun photo(id: Int, scientificName: String, pixels: Int): Bitmap? {
        val size = step(pixels)
        cachedPhoto(id, size)?.let { return it }
        val bitmap = if (isBundled(id)) {
            withContext(Dispatchers.IO) { decode(size) { context.assets.open("animals/$id.webp") } }
        } else {
            downloads.withPermit {
                val url = photoPage(scientificName)?.photoUrl ?: return null
                val sized = if (size <= SmallPhoto && "/thumb/" in url) url.replace(ThumbWidth, "/330px-") else url
                cache.load(sized) { input ->
                    val bytes = input.readBytes()
                    decode(size) { bytes.inputStream() }
                }
            }
        }
        return bitmap?.also { bitmaps.put("$id/$size", it) }
    }

    suspend fun article(id: Int, scientificName: String): Article? {
        find(id)?.let { return it.article }
        page("pt", scientificName)?.let { return Article(it.text, it.url) }
        return page("en", scientificName)?.let { Article(null, it.url) }
    }

    suspend fun credit(id: Int, scientificName: String): PhotoCredit? {
        find(id)?.let { return it.credit }
        val file = photoPage(scientificName)?.photo ?: return null
        val query = "action=query&format=json&formatversion=2&prop=imageinfo&iiprop=extmetadata" +
            "&iiextmetadatafilter=Artist%7CLicenseShortName&titles=" + Uri.encode("File:$file")
        return cache.load("https://commons.wikimedia.org/w/api.php?$query") { input ->
            val data = pageOf(input)?.optJSONArray("imageinfo")?.optJSONObject(0)?.optJSONObject("extmetadata")
            fun field(name: String) = data?.optJSONObject(name)?.optString("value").orEmpty()
            val author = HtmlCompat.fromHtml(field("Artist"), HtmlCompat.FROM_HTML_MODE_COMPACT).toString()
            PhotoCredit(file, author.replace(Regex("\\s+"), " ").trim().take(70), field("LicenseShortName"))
        }
    }

    /** PNG files are often range maps or drawings, so they are used only when neither language has a JPEG. */
    private suspend fun photoPage(scientificName: String): WikiPage? {
        val portuguese = page("pt", scientificName)?.takeIf { it.photoUrl != null }
        if (portuguese?.isJpeg == true) return portuguese
        val english = page("en", scientificName)?.takeIf { it.photoUrl != null }
        return english?.takeIf { it.isJpeg } ?: portuguese ?: english
    }

    private suspend fun page(language: String, scientificName: String): WikiPage? {
        val query = "action=query&format=json&formatversion=2&redirects=1&prop=pageimages%7Cextracts" +
            "&piprop=name%7Cthumbnail&pithumbsize=960&pilicense=free&exintro=1&explaintext=1&titles=" + Uri.encode(scientificName)
        return cache.load("https://$language.wikipedia.org/w/api.php?$query") { input ->
            val page = pageOf(input) ?: return@load null
            val text = page.optString("extract").replace(Regex("\\s+"), " ").trim()
            // A redirect can lead to a genus or to something else entirely, so the text must be about this species.
            if (!text.take(400).contains(scientificName, ignoreCase = true)) return@load null
            val photo = page.optString("pageimage").takeIf { PhotoFile.containsMatchIn(it) && !Drawing.containsMatchIn(it) }
            WikiPage(
                title = page.getString("title"),
                text = text.shorten(),
                language = language,
                photo = photo,
                photoUrl = if (photo == null) null else page.optJSONObject("thumbnail")?.optString("source")?.substringBefore('?')
            )
        }
    }

    private fun pageOf(input: InputStream): JSONObject? =
        JSONObject(input.bufferedReader().readText()).optJSONObject("query")?.optJSONArray("pages")?.optJSONObject(0)

    private fun decode(pixels: Int, open: () -> InputStream): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        open().use { BitmapFactory.decodeStream(it, null, bounds) }
        val options = BitmapFactory.Options().apply {
            inSampleSize = 1
            while (minOf(bounds.outWidth, bounds.outHeight) / (inSampleSize * 2) >= pixels) inSampleSize *= 2
        }
        return open().use { BitmapFactory.decodeStream(it, null, options) }
    }

    private fun step(pixels: Int) = if (pixels <= SmallPhoto) SmallPhoto else LargePhoto

    private fun parseAnimal(field: List<String>) = Animal(
        id = field[0].toInt(),
        scientificName = field[1],
        name = field[2],
        group = field[3],
        conservation = field[4].ifBlank { null },
        family = field[5],
        spots = field[6].split(' ').map { pair -> pair.split(',').map(String::toFloat).let { (x, y) -> Offset(x, y) } },
        credit = PhotoCredit(field[7], field[8], field[9]),
        article = Article(
            text = field[11],
            url = field[10].ifBlank { null }?.let { "https://pt.wikipedia.org/wiki/" + Uri.encode(it.replace(' ', '_')) }
        ),
        fact = field[12],
        oceans = field[13].split(' '),
        size = field[14].split(' ').let { (meters, measure) -> AnimalSize(meters.toFloat(), measure) },
        depth = field[15].toIntOrNull()
    )

    private fun String.shorten(): String {
        if (length <= MaxText) return this
        val end = Regex("(?<![A-Z])[.!?](?= [A-ZÀ-Ý])").findAll(this).map { it.range.last + 1 }.lastOrNull { it <= MaxText }
        return if (end != null) take(end) else take(MaxText).substringBeforeLast(' ') + "…"
    }

    private companion object {
        const val SmallPhoto = 200
        const val LargePhoto = 960
        const val MaxText = 520
        val ThumbWidth = Regex("/\\d+px-")
        val PhotoFile = Regex("\\.(jpe?g|png|webp)$", RegexOption.IGNORE_CASE)
        val Drawing = Regex("(^|[^a-z])(map|range|distribution)([^a-z]|$)", RegexOption.IGNORE_CASE)
    }
}

/** Portuguese name of an IUCN code, or null when it does not mean a threat. */
internal fun conservationLabel(code: String?): String? = when (code) {
    "VU" -> "Vulnerável"
    "EN" -> "Em perigo"
    "CR" -> "Criticamente em perigo"
    "EW" -> "Extinta na natureza"
    "EX" -> "Extinta"
    else -> null
}
