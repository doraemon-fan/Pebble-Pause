package com.pebblepause.app.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MonitoredAppDao {
    @Query("SELECT * FROM monitored_apps ORDER BY displayName ASC")
    fun observeAll(): Flow<List<MonitoredAppEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: MonitoredAppEntity)

    @Query("DELETE FROM monitored_apps WHERE packageName = :packageName")
    suspend fun deleteByPackage(packageName: String)
}

@Dao
interface AppGroupDao {
    @Query("SELECT * FROM app_groups ORDER BY name ASC")
    fun observeAll(): Flow<List<AppGroupEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: AppGroupEntity)

    @Query("DELETE FROM app_groups WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface FocusWindowDao {
    @Query("SELECT * FROM focus_windows ORDER BY startHour, startMinute")
    fun observeAll(): Flow<List<FocusWindowEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: FocusWindowEntity)

    @Query("DELETE FROM focus_windows WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface SessionJournalDao {
    @Query("SELECT * FROM session_journal ORDER BY startedAtMillis DESC")
    fun observeAll(): Flow<List<SessionJournalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SessionJournalEntity): Long

    @Query("DELETE FROM session_journal")
    suspend fun clearAll()
}
