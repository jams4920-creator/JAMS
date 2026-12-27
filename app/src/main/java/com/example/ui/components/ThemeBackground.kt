package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.model.ThemeSpec
import com.example.model.WallpaperSourceType
import java.io.File

/**
 * Asynchronously renders a bundled `res/drawable/` art wallpaper with a
 * `LocalInspectionMode`-safe preview fallback.
 */
@Composable
fun ArtWallpaperImage(
    @DrawableRes drawableRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(drawableRes)
    } else {
        null
    }

    AsyncImage(
        model = drawableRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier
    )
}

/**
 * Unified wallpaper canvas that displays the theme's active static art image,
 * imported user photo, or interactive live procedural shader.
 */
@Composable
fun ThemeWallpaperBackground(
    spec: ThemeSpec,
    modifier: Modifier = Modifier,
    interactive: Boolean = false,
    useTiltSensor: Boolean = false,
    isThumbnail: Boolean = false,
    contentDescription: String? = null
) {
    Box(modifier = modifier) {
        when (spec.wallpaperSource) {
            WallpaperSourceType.STATIC_ART -> {
                ArtWallpaperImage(
                    drawableRes = spec.artWallpaper.drawableRes,
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize()
                )
            }

            WallpaperSourceType.USER_PHOTO -> {
                val photoFile = spec.userPhotoPath?.let { File(it) }
                if (photoFile != null && photoFile.exists()) {
                    AsyncImage(
                        model = photoFile,
                        contentDescription = contentDescription,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    ArtWallpaperImage(
                        drawableRes = spec.artWallpaper.drawableRes,
                        contentDescription = contentDescription,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            WallpaperSourceType.LIVE_SCENE -> {
                LiveWallpaperPreview(
                    config = spec.liveConfig.copy(paletteId = spec.paletteId),
                    interactive = interactive,
                    useTiltSensor = useTiltSensor,
                    isThumbnail = isThumbnail,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
