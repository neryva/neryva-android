package com.example.neryva.feature.explore.presentation

import android.content.Context
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.provider.Settings
import android.view.Surface
import android.view.TextureView
import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState

@Composable
internal fun rememberReducedMotion(): Boolean = rememberSystemReducedMotion() || LocalAppSettings.current.reduceMotion

@Composable
internal fun rememberSystemReducedMotion(): Boolean {
    val context = LocalContext.current
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    return remember(lifecycleState) {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) == 0f
    }
}

/** Muted looping video. The poster stays visible until the first frame, on error, or with reduced motion. */
@Composable
internal fun LoopingVideo(
    @RawRes video: Int,
    @DrawableRes poster: Int,
    modifier: Modifier = Modifier,
    playing: Boolean = true
) {
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val active = playing && lifecycleState.isAtLeast(Lifecycle.State.RESUMED)
    Box(modifier.clipToBounds()) {
        Image(
            painter = painterResource(poster),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        if (!rememberReducedMotion() && LocalAppSettings.current.playVideos) {
            key(video) {
                val context = LocalContext.current
                val controller = remember { VideoController(context.applicationContext, video) }
                LaunchedEffect(active) { controller.setPlaying(active) }
                DisposableEffect(Unit) { onDispose { controller.release() } }
                AndroidView(
                    factory = { TextureView(it).also(controller::attach) },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

private class VideoController(
    private val context: Context,
    private val video: Int
) : TextureView.SurfaceTextureListener {
    private var view: TextureView? = null
    private var player: MediaPlayer? = null
    private var surface: Surface? = null
    private var prepared = false
    private var playing = false

    fun attach(textureView: TextureView) {
        view = textureView
        textureView.alpha = 0f
        textureView.surfaceTextureListener = this
    }

    fun setPlaying(value: Boolean) {
        playing = value
        val current = player ?: return
        if (!prepared) return
        if (value) current.start() else if (current.isPlaying) current.pause()
    }

    override fun onSurfaceTextureAvailable(texture: SurfaceTexture, width: Int, height: Int) {
        val target = Surface(texture)
        surface = target
        player = MediaPlayer().apply {
            context.resources.openRawResourceFd(video).use {
                setDataSource(it.fileDescriptor, it.startOffset, it.length)
            }
            setSurface(target)
            isLooping = true
            setVolume(0f, 0f)
            setOnPreparedListener {
                prepared = true
                cropToFill()
                if (playing) it.start()
            }
            setOnInfoListener { _, what, _ ->
                if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) view?.alpha = 1f
                false
            }
            setOnErrorListener { _, _, _ ->
                prepared = false
                view?.alpha = 0f
                true
            }
            prepareAsync()
        }
    }

    override fun onSurfaceTextureSizeChanged(texture: SurfaceTexture, width: Int, height: Int) = cropToFill()

    override fun onSurfaceTextureUpdated(texture: SurfaceTexture) = Unit

    override fun onSurfaceTextureDestroyed(texture: SurfaceTexture): Boolean {
        release()
        return true
    }

    fun release() {
        prepared = false
        player?.release()
        player = null
        surface?.release()
        surface = null
        view?.alpha = 0f
    }

    private fun cropToFill() {
        val target = view ?: return
        val source = player?.takeIf { prepared } ?: return
        if (source.videoWidth == 0 || source.videoHeight == 0 || target.width == 0 || target.height == 0) return
        val widthRatio = target.width.toFloat() / source.videoWidth
        val heightRatio = target.height.toFloat() / source.videoHeight
        val scale = maxOf(widthRatio, heightRatio)
        target.setTransform(Matrix().apply {
            setScale(scale / widthRatio, scale / heightRatio, target.width / 2f, target.height / 2f)
        })
    }
}
