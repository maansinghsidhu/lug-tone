package com.northfield.lugtone.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface LugToneDao {

    @Query("SELECT * FROM drum_kits ORDER BY isDefault DESC, updatedAt DESC")
    fun observeKits(): Flow<List<DrumKitEntity>>

    @Query("SELECT * FROM drum_shells ORDER BY sortOrder ASC")
    fun observeShells(): Flow<List<DrumShellEntity>>

    @Query("SELECT * FROM head_drift_logs ORDER BY loggedAt DESC")
    fun observeDriftLogs(): Flow<List<HeadDriftLogEntity>>

    @Query("SELECT COUNT(*) FROM drum_kits")
    suspend fun countKits(): Int

    @Upsert
    suspend fun upsertKit(kit: DrumKitEntity)

    @Upsert
    suspend fun upsertShells(shells: List<DrumShellEntity>)

    @Upsert
    suspend fun upsertShell(shell: DrumShellEntity)

    @Upsert
    suspend fun upsertDriftLog(log: HeadDriftLogEntity)

    @Query("DELETE FROM drum_kits WHERE id = :kitId")
    suspend fun deleteKitById(kitId: String)

    @Query("DELETE FROM drum_kits")
    suspend fun clearAllKits()
}
