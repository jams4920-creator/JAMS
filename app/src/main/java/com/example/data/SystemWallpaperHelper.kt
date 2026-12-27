package com.example.data

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import com.example.model.ArtWallpaper
import com.example.model.WallpaperConfig
import com.example.wallpaper.AetherWallpaperService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

enum class WallpaperTarget {
    HOME,
    LOCK,
    BOTH
}

object SystemWallpaperHelper {

    suspend fun applyArtWallpaper(
        context: Context,
        art: ArtWallpaper,
        target: WallpaperTarget
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = BitmapFactory.decodeResource(context.resources, art.drawableRes)
                ?: return@runCatching false
            val applied = setBitmapForTarget(context, bitmap, target)
            bitmap.recycle()
            applied
        }.getOrDefault(false)
    }

    suspend fun applyPhotoFileWallpaper(
        context: Context,
        filePath: String,
        target: WallpaperTarget
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(filePath)
            if (!file.exists()) return@runCatching false
            val bitmap = decodeScaledBitmap(file.absolutePath, maxDim = 2400)
                ?: return@runCatching false
            val applied = setBitmapForTarget(context, bitmap, target)
            bitmap.recycle()
            applied
        }.getOrDefault(false)
    }

    private fun setBitmapForTarget(
        context: Context,
        bitmap: Bitmap,
        target: WallpaperTarget
    ): Boolean {
        val manager = WallpaperManager.getInstance(context.applicationContext)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val flags = when (target) {
                WallpaperTarget.HOME -> WallpaperManager.FLAG_SYSTEM
                WallpaperTarget.LOCK -> WallpaperManager.FLAG_LOCK
                WallpaperTarget.BOTH -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
            }
            manager.setBitmap(bitmap, null, true, flags) != 0
        } else {
            manager.setBitmap(bitmap)
            true
        }
    }

    fun launchLiveWallpaperChooser(
        context: Context,
        config: WallpaperConfig
    ): Boolean {
        WallpaperPreferences(context).saveConfig(config)
        val component = ComponentName(context, AetherWallpaperService::class.java)
        val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
            putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, component)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val started = runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
        if (started) return true

        val fallback = Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(fallback)
            true
        }.getOrDefault(false)
    }

    /**
     * Copies a zero-permission Photo Picker URI into internal app storage so
     * custom themes survive restarts without requiring storage permissions.
     */
    suspend fun copyPickedImageToInternal(
        context: Context,
        uri: Uri
    ): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.applicationContext.filesDir, "wallpapers")
            if (!dir.exists()) dir.mkdirs()
            val outFile = File(dir, "custom_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@runCatching null

            // Validate image decodability
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(outFile.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                outFile.delete()
                return@runCatching null
            }

            // Re-encode safely if oversized to keep storage light and decoding fast
            if (bounds.outWidth > 2600 || bounds.outHeight > 2600) {
                val scaled = decodeScaledBitmap(outFile.absolutePath, maxDim = 2200)
                if (scaled != null) {
                    FileOutputStream(outFile).use { out ->
                        scaled.compress(Bitmap.CompressFormat.JPEG, 92, out)
                    }
                    scaled.recycle()
                }
            }
            outFile.absolutePath
        }.getOrNull()
    }

    private fun decodeScaledBitmap(path: String, maxDim: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        val longest = maxOf(bounds.outWidth, bounds.outHeight)
        var sample = 1
        while (longest / sample > maxDim * 2) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        return BitmapFactory.decodeFile(path, opts)
    }
}
