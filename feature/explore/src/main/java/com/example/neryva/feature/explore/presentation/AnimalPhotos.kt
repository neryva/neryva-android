package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.core.graphics.scale
import com.example.neryva.core.designsystem.theme.Abyss
import com.example.neryva.feature.explore.R
import com.example.neryva.feature.explore.data.Animal
import com.example.neryva.feature.explore.data.AnimalRepository
import com.example.neryva.feature.explore.data.OceanSpecies
import java.io.IOException
import kotlinx.coroutines.delay

internal const val SmallPhoto = 200
internal const val LargePhoto = 960

internal val LocalAnimals = staticCompositionLocalOf<AnimalRepository> { error("AnimalRepository was not provided") }

/** Animals with their own pages, drawings and simulated routes. Every other animal is identified by its OBIS id. */
private val StoryKeys = mapOf(105847 to "whale-shark", 137206 to "green-turtle", 1026118 to "oceanic-manta-ray")

internal fun animalKey(id: Int): String = StoryKeys[id] ?: id.toString()

internal fun animalId(key: String): Int? = StoryKeys.entries.find { it.value == key }?.key ?: key.toIntOrNull()

internal fun hasStory(id: Int) = id in StoryKeys

internal fun Animal.toSpecies() = OceanSpecies(id, scientificName, name, null)

/** Lets long names wrap after the hyphen instead of mid-word. */
internal fun String.breakable() = replace("-", "-\u200B")

private class LoadedPhoto(val image: ImageBitmap?)

/** Null while the photo is loading. */
@Composable
private fun rememberPhoto(id: Int, scientificName: String, pixels: Int): LoadedPhoto? {
    val animals = LocalAnimals.current
    val cached = remember(id, pixels) { animals.cachedPhoto(id, pixels)?.let { LoadedPhoto(it.asImageBitmap()) } }
    val photo by produceState(cached, id, pixels) {
        value = cached
        if (cached != null) return@produceState
        // Rows that only pass by during a fast scroll should not trigger downloads.
        if (!animals.isBundled(id)) delay(250)
        value = try {
            LoadedPhoto(animals.photo(id, scientificName, pixels)?.asImageBitmap())
        } catch (_: IOException) {
            LoadedPhoto(null)
        }
    }
    return photo
}

@Composable
internal fun AnimalPhoto(
    id: Int,
    scientificName: String,
    pixels: Int,
    modifier: Modifier = Modifier,
    colorFilter: ColorFilter? = null
) {
    val photo = rememberPhoto(id, scientificName, pixels)
    Box(modifier.clipToBounds().background(Color(0xFF10303F))) {
        val image = photo?.image
        if (image != null) {
            Image(image, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop, colorFilter = colorFilter)
        } else if (photo != null) {
            Image(
                painterResource(R.drawable.dive_water),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                colorFilter = colorFilter
            )
        }
    }
}

/** The app drawing for the animals that have one, the photo for the others. */
@Composable
internal fun AnimalVisual(id: Int, scientificName: String, modifier: Modifier = Modifier) {
    if (hasStory(id)) {
        SpeciesVisual(animalKey(id), null, modifier)
    } else {
        AnimalPhoto(id, scientificName, LargePhoto, modifier)
    }
}

/** Fills a tall screen with a wide photo: the photo keeps its sharpness and its own colors spread behind it. */
@Composable
internal fun AnimalBackdrop(id: Int, scientificName: String, modifier: Modifier = Modifier) {
    if (hasStory(id)) return SpeciesVisual(animalKey(id), null, modifier)

    val image = rememberPhoto(id, scientificName, LargePhoto)?.image
    Box(modifier.clipToBounds().background(Color(0xFF10303F))) {
        if (image == null) return@Box
        val colors = remember(image) { image.toColorWash() }
        Image(colors, null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
        Box(Modifier.fillMaxSize().background(Abyss.copy(alpha = 0.35f)))
        Image(
            image,
            contentDescription = null,
            modifier = Modifier
                .align(BiasAlignment(0f, -0.3f))
                .fillMaxWidth()
                .aspectRatio(0.88f)
                .fadeEdges(),
            contentScale = ContentScale.Crop
        )
    }
}

private fun Modifier.fadeEdges() = graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.drawWithContent {
    drawContent()
    drawRect(
        Brush.verticalGradient(0f to Color.Transparent, 0.2f to Color.Black, 0.74f to Color.Black, 1f to Color.Transparent),
        blendMode = BlendMode.DstIn
    )
}

/** So small that stretching it leaves only soft color. */
private fun ImageBitmap.toColorWash(): ImageBitmap = asAndroidBitmap().scale(24, 24).scale(6, 8).asImageBitmap()

/** What the user's lists need to know about an animal. [spot] is a place where it was really recorded. */
internal data class SavedAnimal(
    val id: Int,
    val scientificName: String,
    val name: String?,
    val conservation: String? = null,
    val spot: Offset? = null
) {
    val key get() = animalKey(id)
    val title get() = name ?: scientificName
}

internal fun Animal.toSaved() = SavedAnimal(id, scientificName, name, conservation, spots.first())
