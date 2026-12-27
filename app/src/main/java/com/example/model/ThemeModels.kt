package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.R

enum class ThemeCategory(@param:StringRes val labelRes: Int) {
    ALL(R.string.theme_cat_all),
    DARK(R.string.theme_cat_dark),
    LIGHT(R.string.theme_cat_light),
    VIBRANT(R.string.theme_cat_vibrant),
    MINIMAL(R.string.theme_cat_minimal),
    EDITORIAL(R.string.theme_cat_editorial)
}

enum class IconStyle(@param:StringRes val labelRes: Int) {
    SQUIRCLE(R.string.icon_squircle),
    GLASS(R.string.icon_glass),
    OUTLINE(R.string.icon_outline),
    PILL(R.string.icon_pill),
    MATERIAL(R.string.icon_material),
    MONO(R.string.icon_mono);

    companion object {
        fun fromName(name: String?): IconStyle = entries.firstOrNull { it.name == name } ?: SQUIRCLE
    }
}

enum class CornerStyle(@param:StringRes val labelRes: Int, val cardDp: Int, val buttonDp: Int, val iconDp: Int) {
    ROUNDED(R.string.corner_rounded, 24, 16, 18),
    MODERN(R.string.corner_modern, 14, 10, 12),
    SHARP(R.string.corner_sharp, 6, 4, 6),
    CAPSULE(R.string.corner_capsule, 28, 26, 28);

    companion object {
        fun fromName(name: String?): CornerStyle = entries.firstOrNull { it.name == name } ?: ROUNDED
    }
}

enum class FontStyle(@param:StringRes val labelRes: Int) {
    GEOMETRIC(R.string.font_geometric),
    EDITORIAL(R.string.font_editorial),
    TECHNICAL(R.string.font_technical);

    companion object {
        fun fromName(name: String?): FontStyle = entries.firstOrNull { it.name == name } ?: GEOMETRIC
    }
}

enum class ClockStyle(@param:StringRes val labelRes: Int) {
    BOLD_STACK(R.string.clock_bold),
    MINIMAL_CLEAN(R.string.clock_minimal),
    EDITORIAL_SERIF(R.string.clock_serif),
    MONO_GRID(R.string.clock_mono);

    companion object {
        fun fromName(name: String?): ClockStyle = entries.firstOrNull { it.name == name } ?: BOLD_STACK
    }
}

enum class WallpaperSourceType {
    STATIC_ART,
    LIVE_SCENE,
    USER_PHOTO;

    companion object {
        fun fromName(name: String?): WallpaperSourceType = entries.firstOrNull { it.name == name } ?: STATIC_ART
    }
}

enum class ArtWallpaper(
    val id: String,
    @param:StringRes val titleRes: Int,
    @param:StringRes val descRes: Int,
    @param:DrawableRes val drawableRes: Int,
    val defaultPaletteId: String,
    val isLight: Boolean
) {
    PRISM(
        id = "prism",
        titleRes = R.string.art_prism_title,
        descRes = R.string.art_prism_desc,
        drawableRes = R.drawable.img_wall_prism_1798404891751,
        defaultPaletteId = "aurora",
        isLight = false
    ),
    DUNE(
        id = "dune",
        titleRes = R.string.art_dune_title,
        descRes = R.string.art_dune_desc,
        drawableRes = R.drawable.img_wall_dune_1798404891154,
        defaultPaletteId = "terracotta",
        isLight = false
    ),
    BOTANICAL(
        id = "botanical",
        titleRes = R.string.art_botanical_title,
        descRes = R.string.art_botanical_desc,
        drawableRes = R.drawable.img_wall_botanical_1798404891423,
        defaultPaletteId = "olive",
        isLight = true
    ),
    KYOTO(
        id = "kyoto",
        titleRes = R.string.art_kyoto_title,
        descRes = R.string.art_kyoto_desc,
        drawableRes = R.drawable.img_wall_kyoto_1798404892729,
        defaultPaletteId = "indigo",
        isLight = false
    ),
    SAKURA(
        id = "sakura",
        titleRes = R.string.art_sakura_title,
        descRes = R.string.art_sakura_desc,
        drawableRes = R.drawable.img_wall_sakura_1798404903605,
        defaultPaletteId = "rose_pearl",
        isLight = true
    );

    companion object {
        fun fromId(id: String?): ArtWallpaper = entries.firstOrNull { it.id == id } ?: PRISM
    }
}

data class ThemeSpec(
    val id: String = "theme_prism",
    val customName: String = "",
    val paletteId: String = "aurora",
    val isDark: Boolean = true,
    val iconStyle: IconStyle = IconStyle.GLASS,
    val cornerStyle: CornerStyle = CornerStyle.ROUNDED,
    val fontStyle: FontStyle = FontStyle.GEOMETRIC,
    val clockStyle: ClockStyle = ClockStyle.BOLD_STACK,
    val wallpaperSource: WallpaperSourceType = WallpaperSourceType.STATIC_ART,
    val artWallpaperId: String = ArtWallpaper.PRISM.id,
    val liveConfig: WallpaperConfig = WallpaperConfig(),
    val userPhotoPath: String? = null
) {
    val palette: WallpaperPalette
        get() = WallpaperPalettes.byId(paletteId)

    val artWallpaper: ArtWallpaper
        get() = ArtWallpaper.fromId(artWallpaperId)
}

data class CuratedTheme(
    val id: String,
    @param:StringRes val nameRes: Int,
    @param:StringRes val descRes: Int,
    val categories: Set<ThemeCategory>,
    val spec: ThemeSpec
)

object CuratedThemes {
    val all: List<CuratedTheme> = listOf(
        CuratedTheme(
            id = "theme_prism",
            nameRes = R.string.theme_prism_name,
            descRes = R.string.theme_prism_desc,
            categories = setOf(ThemeCategory.DARK, ThemeCategory.VIBRANT),
            spec = ThemeSpec(
                id = "theme_prism",
                paletteId = "aurora",
                isDark = true,
                iconStyle = IconStyle.GLASS,
                cornerStyle = CornerStyle.ROUNDED,
                fontStyle = FontStyle.GEOMETRIC,
                clockStyle = ClockStyle.BOLD_STACK,
                wallpaperSource = WallpaperSourceType.STATIC_ART,
                artWallpaperId = ArtWallpaper.PRISM.id
            )
        ),
        CuratedTheme(
            id = "theme_dune",
            nameRes = R.string.theme_dune_name,
            descRes = R.string.theme_dune_desc,
            categories = setOf(ThemeCategory.DARK, ThemeCategory.EDITORIAL, ThemeCategory.MINIMAL),
            spec = ThemeSpec(
                id = "theme_dune",
                paletteId = "terracotta",
                isDark = true,
                iconStyle = IconStyle.MONO,
                cornerStyle = CornerStyle.MODERN,
                fontStyle = FontStyle.EDITORIAL,
                clockStyle = ClockStyle.EDITORIAL_SERIF,
                wallpaperSource = WallpaperSourceType.STATIC_ART,
                artWallpaperId = ArtWallpaper.DUNE.id
            )
        ),
        CuratedTheme(
            id = "theme_botanical",
            nameRes = R.string.theme_botanical_name,
            descRes = R.string.theme_botanical_desc,
            categories = setOf(ThemeCategory.LIGHT, ThemeCategory.MINIMAL, ThemeCategory.EDITORIAL),
            spec = ThemeSpec(
                id = "theme_botanical",
                paletteId = "olive",
                isDark = false,
                iconStyle = IconStyle.MATERIAL,
                cornerStyle = CornerStyle.ROUNDED,
                fontStyle = FontStyle.EDITORIAL,
                clockStyle = ClockStyle.MINIMAL_CLEAN,
                wallpaperSource = WallpaperSourceType.STATIC_ART,
                artWallpaperId = ArtWallpaper.BOTANICAL.id
            )
        ),
        CuratedTheme(
            id = "theme_kyoto",
            nameRes = R.string.theme_kyoto_name,
            descRes = R.string.theme_kyoto_desc,
            categories = setOf(ThemeCategory.DARK, ThemeCategory.MINIMAL, ThemeCategory.EDITORIAL),
            spec = ThemeSpec(
                id = "theme_kyoto",
                paletteId = "indigo",
                isDark = true,
                iconStyle = IconStyle.OUTLINE,
                cornerStyle = CornerStyle.SHARP,
                fontStyle = FontStyle.EDITORIAL,
                clockStyle = ClockStyle.MINIMAL_CLEAN,
                wallpaperSource = WallpaperSourceType.STATIC_ART,
                artWallpaperId = ArtWallpaper.KYOTO.id
            )
        ),
        CuratedTheme(
            id = "theme_sakura",
            nameRes = R.string.theme_sakura_name,
            descRes = R.string.theme_sakura_desc,
            categories = setOf(ThemeCategory.LIGHT, ThemeCategory.VIBRANT, ThemeCategory.MINIMAL),
            spec = ThemeSpec(
                id = "theme_sakura",
                paletteId = "rose_pearl",
                isDark = false,
                iconStyle = IconStyle.PILL,
                cornerStyle = CornerStyle.CAPSULE,
                fontStyle = FontStyle.GEOMETRIC,
                clockStyle = ClockStyle.BOLD_STACK,
                wallpaperSource = WallpaperSourceType.STATIC_ART,
                artWallpaperId = ArtWallpaper.SAKURA.id
            )
        ),
        CuratedTheme(
            id = "theme_aurora",
            nameRes = R.string.theme_aurora_name,
            descRes = R.string.theme_aurora_desc,
            categories = setOf(ThemeCategory.DARK, ThemeCategory.VIBRANT),
            spec = ThemeSpec(
                id = "theme_aurora",
                paletteId = "emerald",
                isDark = true,
                iconStyle = IconStyle.GLASS,
                cornerStyle = CornerStyle.CAPSULE,
                fontStyle = FontStyle.GEOMETRIC,
                clockStyle = ClockStyle.BOLD_STACK,
                wallpaperSource = WallpaperSourceType.LIVE_SCENE,
                liveConfig = WallpaperConfig(scene = SceneType.AURORA, paletteId = "emerald")
            )
        ),
        CuratedTheme(
            id = "theme_cyber",
            nameRes = R.string.theme_cyber_name,
            descRes = R.string.theme_cyber_desc,
            categories = setOf(ThemeCategory.DARK, ThemeCategory.VIBRANT),
            spec = ThemeSpec(
                id = "theme_cyber",
                paletteId = "cyber",
                isDark = true,
                iconStyle = IconStyle.OUTLINE,
                cornerStyle = CornerStyle.SHARP,
                fontStyle = FontStyle.TECHNICAL,
                clockStyle = ClockStyle.MONO_GRID,
                wallpaperSource = WallpaperSourceType.LIVE_SCENE,
                liveConfig = WallpaperConfig(scene = SceneType.QUANTUM_GRID, paletteId = "cyber")
            )
        ),
        CuratedTheme(
            id = "theme_ember",
            nameRes = R.string.theme_ember_name,
            descRes = R.string.theme_ember_desc,
            categories = setOf(ThemeCategory.DARK, ThemeCategory.VIBRANT, ThemeCategory.EDITORIAL),
            spec = ThemeSpec(
                id = "theme_ember",
                paletteId = "sunset",
                isDark = true,
                iconStyle = IconStyle.SQUIRCLE,
                cornerStyle = CornerStyle.MODERN,
                fontStyle = FontStyle.GEOMETRIC,
                clockStyle = ClockStyle.BOLD_STACK,
                wallpaperSource = WallpaperSourceType.LIVE_SCENE,
                liveConfig = WallpaperConfig(scene = SceneType.EMBER_RAIN, paletteId = "sunset")
            )
        )
    )

    fun byId(id: String?): CuratedTheme? = all.firstOrNull { it.id == id }
}

enum class WallFilter(@param:StringRes val labelRes: Int) {
    ALL(R.string.wall_filter_all),
    ART(R.string.wall_filter_art),
    LIVE(R.string.wall_filter_live)
}
