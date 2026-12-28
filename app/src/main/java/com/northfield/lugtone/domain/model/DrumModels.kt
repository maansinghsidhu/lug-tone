package com.northfield.lugtone.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class ShellType {
    SNARE,
    RACK_TOM,
    FLOOR_TOM,
    KICK,
}

@Serializable
enum class HeadSide {
    BATTER,
    RESONANT,
}

@Serializable
enum class GenrePreset(
    val id: String,
    val displayName: String,
    val snareBatterHz: Double,
    val snareResoHz: Double,
    val tomBatterBaseHz: Double,
    val tomResoRatio: Double,
    val kickBatterHz: Double,
    val kickResoHz: Double,
) {
    MODERN_ROCK("modern_rock", "Modern Rock", 215.0, 290.0, 148.0, 1.12, 62.0, 74.0),
    BEBOP_JAZZ("bebop_jazz", "Bebop Jazz", 248.0, 312.0, 185.0, 1.00, 86.0, 92.0),
    DRY_STUDIO("dry_studio", "Dry Studio", 198.0, 268.0, 134.0, 1.06, 56.0, 68.0),
    NEO_SOUL("neo_soul", "Neo-Soul", 172.0, 252.0, 118.0, 1.18, 52.0, 64.0),
    METAL_PUNCH("metal_punch", "Metal Punch", 232.0, 324.0, 126.0, 1.15, 58.0, 72.0),
}

@Serializable
data class DrumShell(
    val id: String,
    val kitId: String,
    val sortOrder: Int,
    val name: String,
    val shellType: ShellType,
    val diameterInches: Int,
    val lugCount: Int,
    val batterTargetHz: Double,
    val resoTargetHz: Double,
    val batterLugsHz: List<Double?>,
    val resoLugsHz: List<Double?>,
    val bandLockEnabled: Boolean = true,
    val bandHalfWidthHz: Double = 35.0,
    val updatedAt: Long = 0L,
) {
    fun targetHzFor(side: HeadSide): Double =
        if (side == HeadSide.BATTER) batterTargetHz else resoTargetHz

    fun lugsFor(side: HeadSide): List<Double?> =
        if (side == HeadSide.BATTER) batterLugsHz else resoLugsHz
}

@Serializable
data class DrumKit(
    val id: String,
    val name: String,
    val genre: String,
    val venue: String,
    val isDefault: Boolean,
    val shells: List<DrumShell>,
    val updatedAt: Long = 0L,
)

@Serializable
data class HeadDriftLog(
    val id: String,
    val shellId: String,
    val shellName: String,
    val headBrandModel: String,
    val avgDeltaHz: Double,
    val notes: String,
    val loggedAt: Long,
)

@Serializable
data class LugToneBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAt: Long,
    val kits: List<DrumKit>,
    val driftLogs: List<HeadDriftLog>,
)

data class BesselAnalysisResult(
    val fundamentalHz: Double,
    val lugEdgeHz: Double,
    val detectedPitchHz: Double,
    val confidence: Double,
    val modeRatio: Double,
    val isSignalPresent: Boolean,
    val bandLocked: Boolean,
)

data class AcousticRatioAssessment(
    val ratio: Double,
    val semitones: Double,
    val characterKey: RatioCharacter,
)

enum class RatioCharacter {
    CHOKED_TIGHT,
    SNAPPY_PUNCH,
    BALANCED_FUNDAMENTAL,
    OPEN_RESONANT,
    PITCH_DROP,
}

data class KitIntervalRow(
    val shellId: String,
    val shellName: String,
    val diameterInches: Int,
    val batterHz: Double,
    val resoHz: Double,
    val nearestNote: String,
    val centsOffset: Int,
    val ratioAssessment: AcousticRatioAssessment,
    val intervalFromPrevious: String?,
    val semitonesFromPrevious: Double?,
)
