package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.model.ClockStyle
import com.example.model.CornerStyle
import com.example.model.FontStyle
import com.example.model.IconStyle
import com.example.model.SceneType
import com.example.model.ThemeSpec
import com.example.model.WallpaperConfig
import com.example.model.WallpaperSourceType
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "wallpaper_presets")
data class WallpaperPresetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val sceneId: String,
    val paletteId: String,
    val speed: Float,
    val intensity: Float,
    val glow: Float,
    val touchEnabled: Boolean,
    val parallaxEnabled: Boolean,
    val vignetteEnabled: Boolean,
    val particlesEnabled: Boolean,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toConfig(): WallpaperConfig = WallpaperConfig(
        scene = SceneType.fromId(sceneId),
        paletteId = paletteId,
        speed = speed,
        intensity = intensity,
        glow = glow,
        touchEnabled = touchEnabled,
        parallaxEnabled = parallaxEnabled,
        vignetteEnabled = vignetteEnabled,
        particlesEnabled = particlesEnabled
    )

    companion object {
        fun fromConfig(name: String, config: WallpaperConfig): WallpaperPresetEntity =
            WallpaperPresetEntity(
                name = name.trim(),
                sceneId = config.scene.id,
                paletteId = config.paletteId,
                speed = config.speed,
                intensity = config.intensity,
                glow = config.glow,
                touchEnabled = config.touchEnabled,
                parallaxEnabled = config.parallaxEnabled,
                vignetteEnabled = config.vignetteEnabled,
                particlesEnabled = config.particlesEnabled
            )
    }
}

@Entity(tableName = "saved_themes")
data class SavedThemeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val paletteId: String,
    val isDark: Boolean,
    val iconStyle: String,
    val cornerStyle: String,
    val fontStyle: String,
    val clockStyle: String,
    val wallpaperSource: String,
    val artWallpaperId: String,
    val sceneId: String,
    val speed: Float,
    val intensity: Float,
    val glow: Float,
    val touchEnabled: Boolean,
    val parallaxEnabled: Boolean,
    val vignetteEnabled: Boolean,
    val particlesEnabled: Boolean,
    val userPhotoPath: String?,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toThemeSpec(): ThemeSpec = ThemeSpec(
        id = "custom_$id",
        customName = name,
        paletteId = paletteId,
        isDark = isDark,
        iconStyle = IconStyle.fromName(iconStyle),
        cornerStyle = CornerStyle.fromName(cornerStyle),
        fontStyle = FontStyle.fromName(fontStyle),
        clockStyle = ClockStyle.fromName(clockStyle),
        wallpaperSource = WallpaperSourceType.fromName(wallpaperSource),
        artWallpaperId = artWallpaperId,
        liveConfig = WallpaperConfig(
            scene = SceneType.fromId(sceneId),
            paletteId = paletteId,
            speed = speed,
            intensity = intensity,
            glow = glow,
            touchEnabled = touchEnabled,
            parallaxEnabled = parallaxEnabled,
            vignetteEnabled = vignetteEnabled,
            particlesEnabled = particlesEnabled
        ),
        userPhotoPath = userPhotoPath
    )

    companion object {
        fun fromSpec(name: String, spec: ThemeSpec): SavedThemeEntity =
            SavedThemeEntity(
                name = name.trim(),
                paletteId = spec.paletteId,
                isDark = spec.isDark,
                iconStyle = spec.iconStyle.name,
                cornerStyle = spec.cornerStyle.name,
                fontStyle = spec.fontStyle.name,
                clockStyle = spec.clockStyle.name,
                wallpaperSource = spec.wallpaperSource.name,
                artWallpaperId = spec.artWallpaperId,
                sceneId = spec.liveConfig.scene.id,
                speed = spec.liveConfig.speed,
                intensity = spec.liveConfig.intensity,
                glow = spec.liveConfig.glow,
                touchEnabled = spec.liveConfig.touchEnabled,
                parallaxEnabled = spec.liveConfig.parallaxEnabled,
                vignetteEnabled = spec.liveConfig.vignetteEnabled,
                particlesEnabled = spec.liveConfig.particlesEnabled,
                userPhotoPath = spec.userPhotoPath
            )
    }
}

@Entity(tableName = "favorite_themes")
data class FavoriteThemeEntity(
    @PrimaryKey val themeId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Dao
interface PresetDao {
    @Query("SELECT * FROM wallpaper_presets ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<WallpaperPresetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(preset: WallpaperPresetEntity): Long

    @Query("DELETE FROM wallpaper_presets WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface SavedThemeDao {
    @Query("SELECT * FROM saved_themes ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<SavedThemeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(theme: SavedThemeEntity): Long

    @Query("DELETE FROM saved_themes WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM saved_themes")
    suspend fun deleteAll()
}

@Dao
interface FavoriteThemeDao {
    @Query("SELECT themeId FROM favorite_themes ORDER BY addedAt DESC")
    fun observeIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun add(entity: FavoriteThemeEntity)

    @Query("DELETE FROM favorite_themes WHERE themeId = :themeId")
    suspend fun remove(themeId: String)
}

private val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS saved_themes (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                paletteId TEXT NOT NULL,
                isDark INTEGER NOT NULL,
                iconStyle TEXT NOT NULL,
                cornerStyle TEXT NOT NULL,
                fontStyle TEXT NOT NULL,
                clockStyle TEXT NOT NULL,
                wallpaperSource TEXT NOT NULL,
                artWallpaperId TEXT NOT NULL,
                sceneId TEXT NOT NULL,
                speed REAL NOT NULL,
                intensity REAL NOT NULL,
                glow REAL NOT NULL,
                touchEnabled INTEGER NOT NULL,
                parallaxEnabled INTEGER NOT NULL,
                vignetteEnabled INTEGER NOT NULL,
                particlesEnabled INTEGER NOT NULL,
                userPhotoPath TEXT,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS favorite_themes (
                themeId TEXT PRIMARY KEY NOT NULL,
                addedAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }
}

@Database(
    entities = [WallpaperPresetEntity::class, SavedThemeEntity::class, FavoriteThemeEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AetherDatabase : RoomDatabase() {
    abstract fun presetDao(): PresetDao
    abstract fun savedThemeDao(): SavedThemeDao
    abstract fun favoriteThemeDao(): FavoriteThemeDao

    companion object {
        @Volatile
        private var INSTANCE: AetherDatabase? = null

        fun getInstance(context: Context): AetherDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AetherDatabase::class.java,
                    "aether_presets.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}

class PresetRepository(private val dao: PresetDao) {
    val allPresets: Flow<List<WallpaperPresetEntity>> = dao.observeAll()

    suspend fun savePreset(name: String, config: WallpaperConfig): Long =
        dao.insert(WallpaperPresetEntity.fromConfig(name, config))

    suspend fun deletePreset(id: Long) = dao.deleteById(id)
}

class ThemeRepository(
    private val savedDao: SavedThemeDao,
    private val favoriteDao: FavoriteThemeDao
) {
    val savedThemes: Flow<List<SavedThemeEntity>> = savedDao.observeAll()
    val favoriteIds: Flow<List<String>> = favoriteDao.observeIds()

    suspend fun saveTheme(name: String, spec: ThemeSpec): Long =
        savedDao.insert(SavedThemeEntity.fromSpec(name, spec))

    suspend fun deleteTheme(id: Long) = savedDao.deleteById(id)

    suspend fun deleteAllThemes() = savedDao.deleteAll()

    suspend fun setFavorite(themeId: String, favorite: Boolean) {
        if (favorite) favoriteDao.add(FavoriteThemeEntity(themeId)) else favoriteDao.remove(themeId)
    }
}
