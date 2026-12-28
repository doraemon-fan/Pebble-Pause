package com.pebblepause.app.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        MonitoredAppEntity::class,
        AppGroupEntity::class,
        FocusWindowEntity::class,
        SessionJournalEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PebbleDatabase : RoomDatabase() {
    abstract fun monitoredAppDao(): MonitoredAppDao
    abstract fun appGroupDao(): AppGroupDao
    abstract fun focusWindowDao(): FocusWindowDao
    abstract fun sessionJournalDao(): SessionJournalDao

    companion object {
        @Volatile
        private var INSTANCE: PebbleDatabase? = null

        fun getInstance(context: Context): PebbleDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PebbleDatabase::class.java,
                    "pebble_pause.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
