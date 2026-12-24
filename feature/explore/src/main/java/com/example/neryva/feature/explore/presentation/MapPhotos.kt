package com.example.neryva.feature.explore.presentation

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import java.io.IOException
import kotlin.math.floor
import kotlin.math.log2
import kotlin.math.pow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal val MapPhotoSize = 56.dp
private val MapPhotoSpacing = 74.dp
private const val MedallionPixels = 200

/** An animal and the places, as (longitude, latitude), where its photo can appear on the map. */
internal data class MapAnimal(val id: Int, val scientificName: String, val spots: List<Offset>)

internal class MapPhoto(val id: Int, val point: Offset, val image: ImageBitmap)

/** Picks photos that do not overlap. Zooming in makes room for more of them. */
@Composable
internal fun rememberMapPhotos(animals: List<MapAnimal>, camera: WorldCamera): List<MapPhoto> {
    val repository = LocalAnimals.current
    val images = remember { mutableStateMapOf<Int, ImageBitmap>() }
    LaunchedEffect(animals) {
        animals.forEach { animal ->
            if (animal.id in images) return@forEach
            val photo = try {
                repository.photo(animal.id, animal.scientificName, SmallPhoto)
            } catch (_: IOException) {
                null
            }
            if (photo != null) images[animal.id] = withContext(Dispatchers.Default) { photo.toMedallion() }
        }
    }

    // Half steps of zoom, so photos stay put while the map moves and change only now and then.
    val zoomStep by remember(camera) { derivedStateOf { floor(log2(camera.zoom) * 2).toInt() } }
    val spacing = with(LocalDensity.current) { MapPhotoSpacing.toPx() } / (camera.baseScale * 2f.pow(zoomStep / 2f))
    val places = remember(animals, spacing) { place(animals, spacing) }
    return places.mapNotNull { (animal, point) -> images[animal.id]?.let { MapPhoto(animal.id, point, it) } }
}

private fun place(animals: List<MapAnimal>, spacing: Float): List<Pair<MapAnimal, Offset>> {
    val placed = mutableListOf<Pair<MapAnimal, Offset>>()
    // One place per animal before any animal gets a second one.
    for (round in 0 until (animals.maxOfOrNull { it.spots.size } ?: 0)) {
        for (animal in animals) {
            val point = animal.spots.getOrNull(round) ?: continue
            if (placed.all { (_, other) -> (other - point).getDistance() >= spacing }) placed += animal to point
        }
    }
    return placed
}

private fun Bitmap.toMedallion(): ImageBitmap {
    val result = Bitmap.createBitmap(MedallionPixels, MedallionPixels, Bitmap.Config.ARGB_8888)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    val side = minOf(width, height)
    val left = (width - side) / 2
    val top = (height - side) / 2
    Canvas(result).apply {
        drawCircle(MedallionPixels / 2f, MedallionPixels / 2f, MedallionPixels / 2f, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        drawBitmap(
            this@toMedallion,
            Rect(left, top, left + side, top + side),
            Rect(0, 0, MedallionPixels, MedallionPixels),
            paint
        )
    }
    return result.asImageBitmap()
}
