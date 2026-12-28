package com.northfield.lugtone.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "drum_kits")
data class DrumKitEntity(
    @PrimaryKey val id: String,
    val name: String,
    val genre: String,
    val venue: String,
    val isDefault: Boolean,
    val updatedAt: Long,
)

@Entity(
    tableName = "drum_shells",
    foreignKeys = [
        ForeignKey(
            entity = DrumKitEntity::class,
            parentColumns = ["id"],
            childColumns = ["kitId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("kitId")],
)
data class DrumShellEntity(
    @PrimaryKey val id: String,
    val kitId: String,
    val sortOrder: Int,
    val name: String,
    val shellType: String,
    val diameterInches: Int,
    val lugCount: Int,
    val batterTargetHz: Double,
    val resoTargetHz: Double,
    val batterLugsJson: String,
    val resoLugsJson: String,
    val bandLockEnabled: Boolean,
    val bandHalfWidthHz: Double,
    val updatedAt: Long,
)

@Entity(
    tableName = "head_drift_logs",
    foreignKeys = [
        ForeignKey(
            entity = DrumShellEntity::class,
            parentColumns = ["id"],
            childColumns = ["shellId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("shellId")],
)
data class HeadDriftLogEntity(
    @PrimaryKey val id: String,
    val shellId: String,
    val shellName: String,
    val headBrandModel: String,
    val avgDeltaHz: Double,
    val notes: String,
    val loggedAt: Long,
)
