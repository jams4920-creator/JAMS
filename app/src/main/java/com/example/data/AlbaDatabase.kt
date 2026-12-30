package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        AlarmEntity::class,
        CalendarEventEntity::class,
        WorldClockEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AlbaDatabase : RoomDatabase() {
    abstract fun alarmDao(): AlarmDao
    abstract fun calendarEventDao(): CalendarEventDao
    abstract fun worldClockDao(): WorldClockDao

    companion object {
        @Volatile
        private var INSTANCE: AlbaDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE alarms ADD COLUMN dismissChallenge TEXT NOT NULL DEFAULT 'none'"
                )
            }
        }

        fun getInstance(context: Context): AlbaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AlbaDatabase::class.java,
                    "alba_reloj.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
