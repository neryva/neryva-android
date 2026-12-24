package com.example.neryva.feature.explore.data

import java.io.File
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException

/** Keeps responses on disk for a week, and longer when there is no connection to refresh them. */
internal class HttpCache(private val directory: File, private val baseUrl: String = "") {
    suspend fun <T> load(path: String, parse: (InputStream) -> T): T = withContext(Dispatchers.IO) {
        val file = File(directory, path.sha256())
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
            throw IOException("Unexpected response", error)
        } catch (error: IllegalStateException) {
            file.delete()
            throw IOException("Unexpected response", error)
        } catch (error: IOException) {
            file.delete()
            throw error
        }
    }

    private fun download(path: String, target: File) {
        directory.mkdirs()
        val partial = File.createTempFile("download", null, directory)
        val connection = URL(baseUrl + path).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 15_000
            connection.readTimeout = 60_000
            connection.setRequestProperty("User-Agent", "Neryva-Android/1.0 (https://github.com/neryva/neryva-android)")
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

    private companion object {
        val CacheMillis = TimeUnit.DAYS.toMillis(7)
    }
}
