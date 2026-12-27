package com.example.model

import androidx.annotation.StringRes
import com.example.R

enum class SceneCategory(@param:StringRes val labelRes: Int) {
    ALL(R.string.category_all),
    FLUID(R.string.category_fluid),
    COSMIC(R.string.category_cosmic),
    GEOMETRIC(R.string.category_geometric),
    NATURE(R.string.category_nature)
}

enum class SceneType(
    val id: String,
    @param:StringRes val titleRes: Int,
    @param:StringRes val descRes: Int,
    val category: SceneCategory,
    val defaultPaletteId: String
) {
    AURORA(
        id = "aurora",
        titleRes = R.string.scene_aurora_name,
        descRes = R.string.scene_aurora_desc,
        category = SceneCategory.NATURE,
        defaultPaletteId = "aurora"
    ),
    NEBULA(
        id = "nebula",
        titleRes = R.string.scene_nebula_name,
        descRes = R.string.scene_nebula_desc,
        category = SceneCategory.COSMIC,
        defaultPaletteId = "plasma"
    ),
    LIQUID(
        id = "liquid",
        titleRes = R.string.scene_liquid_name,
        descRes = R.string.scene_liquid_desc,
        category = SceneCategory.FLUID,
        defaultPaletteId = "ocean"
    ),
    SILK_WAVES(
        id = "silk_waves",
        titleRes = R.string.scene_silk_name,
        descRes = R.string.scene_silk_desc,
        category = SceneCategory.FLUID,
        defaultPaletteId = "sakura"
    ),
    QUANTUM_GRID(
        id = "quantum_grid",
        titleRes = R.string.scene_quantum_name,
        descRes = R.string.scene_quantum_desc,
        category = SceneCategory.GEOMETRIC,
        defaultPaletteId = "cyber"
    ),
    EMBER_RAIN(
        id = "ember_rain",
        titleRes = R.string.scene_ember_name,
        descRes = R.string.scene_ember_desc,
        category = SceneCategory.NATURE,
        defaultPaletteId = "sunset"
    ),
    NEON_STORM(
        id = "neon_storm",
        titleRes = R.string.scene_neon_name,
        descRes = R.string.scene_neon_desc,
        category = SceneCategory.COSMIC,
        defaultPaletteId = "emerald"
    ),
    PRISM_TUNNEL(
        id = "prism_tunnel",
        titleRes = R.string.scene_prism_name,
        descRes = R.string.scene_prism_desc,
        category = SceneCategory.GEOMETRIC,
        defaultPaletteId = "obsidian"
    );

    companion object {
        fun fromId(id: String?): SceneType = entries.firstOrNull { it.id == id } ?: AURORA
    }
}

data class WallpaperPalette(
    val id: String,
    @param:StringRes val nameRes: Int,
    val bgTop: Int,
    val bgBottom: Int,
    val primary: Int,
    val secondary: Int,
    val accent: Int
)

object WallpaperPalettes {
    val all: List<WallpaperPalette> = listOf(
        WallpaperPalette(
            id = "aurora",
            nameRes = R.string.palette_aurora,
            bgTop = 0xFF040914.toInt(),
            bgBottom = 0xFF091B29.toInt(),
            primary = 0xFF38F2D6.toInt(),
            secondary = 0xFF6B7CFF.toInt(),
            accent = 0xFF9DF8B8.toInt()
        ),
        WallpaperPalette(
            id = "cyber",
            nameRes = R.string.palette_cyber,
            bgTop = 0xFF080416.toInt(),
            bgBottom = 0xFF1A082E.toInt(),
            primary = 0xFF00F0FF.toInt(),
            secondary = 0xFFFF2E93.toInt(),
            accent = 0xFF8C52FF.toInt()
        ),
        WallpaperPalette(
            id = "sunset",
            nameRes = R.string.palette_sunset,
            bgTop = 0xFF130816.toInt(),
            bgBottom = 0xFF2B1018.toInt(),
            primary = 0xFFFF6E7F.toInt(),
            secondary = 0xFFFFB86B.toInt(),
            accent = 0xFFFFD97D.toInt()
        ),
        WallpaperPalette(
            id = "ocean",
            nameRes = R.string.palette_ocean,
            bgTop = 0xFF020B18.toInt(),
            bgBottom = 0xFF05243A.toInt(),
            primary = 0xFF00D4FF.toInt(),
            secondary = 0xFF1B7CFF.toInt(),
            accent = 0xFF6BF6FF.toInt()
        ),
        WallpaperPalette(
            id = "emerald",
            nameRes = R.string.palette_emerald,
            bgTop = 0xFF03110D.toInt(),
            bgBottom = 0xFF08241C.toInt(),
            primary = 0xFF26F596.toInt(),
            secondary = 0xFF04C4B2.toInt(),
            accent = 0xFFB8FF8E.toInt()
        ),
        WallpaperPalette(
            id = "plasma",
            nameRes = R.string.palette_plasma,
            bgTop = 0xFF0B0418.toInt(),
            bgBottom = 0xFF1F0C38.toInt(),
            primary = 0xFFB37BFF.toInt(),
            secondary = 0xFFFF5EC4.toInt(),
            accent = 0xFF47C5FF.toInt()
        ),
        WallpaperPalette(
            id = "sakura",
            nameRes = R.string.palette_sakura,
            bgTop = 0xFF140914.toInt(),
            bgBottom = 0xFF261224.toInt(),
            primary = 0xFFFF88B8.toInt(),
            secondary = 0xFFC59CFF.toInt(),
            accent = 0xFFFFD1E3.toInt()
        ),
        WallpaperPalette(
            id = "obsidian",
            nameRes = R.string.palette_obsidian,
            bgTop = 0xFF08080B.toInt(),
            bgBottom = 0xFF161310.toInt(),
            primary = 0xFFFFC86B.toInt(),
            secondary = 0xFFE58C45.toInt(),
            accent = 0xFFFFEBB0.toInt()
        ),
        WallpaperPalette(
            id = "terracotta",
            nameRes = R.string.palette_terracotta,
            bgTop = 0xFF160E0B.toInt(),
            bgBottom = 0xFF281912.toInt(),
            primary = 0xFFE89B63.toInt(),
            secondary = 0xFFC76E48.toInt(),
            accent = 0xFFF4CFA6.toInt()
        ),
        WallpaperPalette(
            id = "olive",
            nameRes = R.string.palette_olive,
            bgTop = 0xFFF7F4EC.toInt(),
            bgBottom = 0xFFECE7D9.toInt(),
            primary = 0xFF4F6445.toInt(),
            secondary = 0xFF8C7A5B.toInt(),
            accent = 0xFF7B946B.toInt()
        ),
        WallpaperPalette(
            id = "indigo",
            nameRes = R.string.palette_indigo,
            bgTop = 0xFF0A101D.toInt(),
            bgBottom = 0xFF162136.toInt(),
            primary = 0xFF7E9EF2.toInt(),
            secondary = 0xFFE5A462.toInt(),
            accent = 0xFFACC0F8.toInt()
        ),
        WallpaperPalette(
            id = "rose_pearl",
            nameRes = R.string.palette_rose_pearl,
            bgTop = 0xFFFAF2F5.toInt(),
            bgBottom = 0xFFF1E8F4.toInt(),
            primary = 0xFFB45B84.toInt(),
            secondary = 0xFF7E68B8.toInt(),
            accent = 0xFFD99BB6.toInt()
        )
    )

    fun byId(id: String?): WallpaperPalette = all.firstOrNull { it.id == id } ?: all.first()
}

data class WallpaperConfig(
    val scene: SceneType = SceneType.AURORA,
    val paletteId: String = scene.defaultPaletteId,
    val speed: Float = 1.0f,
    val intensity: Float = 0.72f,
    val glow: Float = 0.80f,
    val touchEnabled: Boolean = true,
    val parallaxEnabled: Boolean = true,
    val vignetteEnabled: Boolean = true,
    val particlesEnabled: Boolean = true
) {
    val palette: WallpaperPalette
        get() = WallpaperPalettes.byId(paletteId)
}
