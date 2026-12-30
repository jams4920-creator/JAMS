package com.example

import android.app.Application
import com.example.alarm.AlarmNotificationHelper
import com.example.alarm.AlarmScheduler
import com.example.data.AlbaDatabase
import com.example.data.AlbaPreferences
import com.example.data.AlbaRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AlbaApplication : Application() {
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var database: AlbaDatabase
        private set
    lateinit var preferences: AlbaPreferences
        private set
    lateinit var scheduler: AlarmScheduler
        private set
    lateinit var repository: AlbaRepository
        private set

    override fun onCreate() {
        super.onCreate()
        AlarmNotificationHelper.ensureChannels(this)
        database = AlbaDatabase.getInstance(this)
        preferences = AlbaPreferences(this)
        scheduler = AlarmScheduler(this)
        repository = AlbaRepository(
            alarmDao = database.alarmDao(),
            eventDao = database.calendarEventDao(),
            worldClockDao = database.worldClockDao(),
            preferences = preferences,
            scheduler = scheduler
        )
        applicationScope.launch {
            repository.ensureSeedWorldClocks()
        }
    }
}
