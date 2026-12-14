 package com.linkforwarder.data

import android.content.Context

/** Contenedor simple de dependencias (singleton por proceso). */
object AppGraph {
    lateinit var settings: SettingsRepository
        private set
    lateinit var history: HistoryRepository
        private set

    @Synchronized
    fun init(context: Context) {
        if (!::settings.isInitialized) {
            val app = context.applicationContext
            settings = SettingsRepository(app)
            history = HistoryRepository(app)
        }
    }
}
