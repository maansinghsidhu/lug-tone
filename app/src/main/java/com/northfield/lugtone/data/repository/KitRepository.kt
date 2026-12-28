package com.northfield.lugtone.data.repository

import com.northfield.lugtone.data.local.DrumKitEntity
import com.northfield.lugtone.data.local.DrumShellEntity
import com.northfield.lugtone.data.local.HeadDriftLogEntity
import com.northfield.lugtone.data.local.LugToneDao
import com.northfield.lugtone.domain.model.DrumKit
import com.northfield.lugtone.domain.model.DrumShell
import com.northfield.lugtone.domain.model.GenrePreset
import com.northfield.lugtone.domain.model.HeadDriftLog
import com.northfield.lugtone.domain.model.HeadSide
import com.northfield.lugtone.domain.model.LugToneBackupPayload
import com.northfield.lugtone.domain.model.ShellType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import java.util.UUID

class KitRepository(private val dao: LugToneDao) {

    private val listSerializer = ListSerializer(Double.serializer().nullable)

    val kitsFlow: Flow<List<DrumKit>> = combine(
        dao.observeKits(),
        dao.observeShells(),
    ) { kits, shells ->
        val shellsByKit = shells.groupBy { it.kitId }
        kits.map { k ->
            DrumKit(
                id = k.id,
                name = k.name,
                genre = k.genre,
                venue = k.venue,
                isDefault = k.isDefault,
                shells = shellsByKit[k.id].orEmpty().map { it.toDomain() },
                updatedAt = k.updatedAt,
            )
        }
    }

    val driftLogsFlow: Flow<List<HeadDriftLog>> = dao.observeDriftLogs().map { rows ->
        rows.map {
            HeadDriftLog(
                id = it.id,
                shellId = it.shellId,
                shellName = it.shellName,
                headBrandModel = it.headBrandModel,
                avgDeltaHz = it.avgDeltaHz,
                notes = it.notes,
                loggedAt = it.loggedAt,
            )
        }
    }

    suspend fun ensureDefaultKitSeeded() {
        withContext(Dispatchers.IO) {
            if (dao.countKits() == 0) {
                val now = System.currentTimeMillis()
                val defaultKit = DrumKitEntity(
                    id = DEFAULT_KIT_ID,
                    name = "Studio Maple 5-Piece",
                    genre = GenrePreset.MODERN_ROCK.displayName,
                    venue = "Room A Live Booth",
                    isDefault = true,
                    updatedAt = now,
                )
                val shells = buildStandardShellEntities(DEFAULT_KIT_ID, GenrePreset.MODERN_ROCK, now)
                dao.upsertKit(defaultKit)
                dao.upsertShells(shells)
            }
        }
    }

    suspend fun updateLugMeasurement(
        shell: DrumShell,
        side: HeadSide,
        lugIndex: Int,
        hz: Double?,
    ) {
        withContext(Dispatchers.IO) {
            if (lugIndex !in 0 until shell.lugCount) return@withContext
            val updatedList = shell.lugsFor(side).toMutableList()
            while (updatedList.size < shell.lugCount) updatedList.add(null)
            updatedList[lugIndex] = hz

            val updatedShell = if (side == HeadSide.BATTER) {
                shell.copy(batterLugsHz = updatedList, updatedAt = System.currentTimeMillis())
            } else {
                shell.copy(resoLugsHz = updatedList, updatedAt = System.currentTimeMillis())
            }
            dao.upsertShell(updatedShell.toEntity())
        }
    }

    suspend fun clearLugs(shell: DrumShell, side: HeadSide) {
        withContext(Dispatchers.IO) {
            val empty = List<Double?>(shell.lugCount) { null }
            val updated = if (side == HeadSide.BATTER) {
                shell.copy(batterLugsHz = empty, updatedAt = System.currentTimeMillis())
            } else {
                shell.copy(resoLugsHz = empty, updatedAt = System.currentTimeMillis())
            }
            dao.upsertShell(updated.toEntity())
        }
    }

    suspend fun updateShellConfig(
        shell: DrumShell,
        lugCount: Int? = null,
        batterTargetHz: Double? = null,
        resoTargetHz: Double? = null,
        bandLockEnabled: Boolean? = null,
        bandHalfWidthHz: Double? = null,
    ) {
        withContext(Dispatchers.IO) {
            val newCount = (lugCount ?: shell.lugCount).coerceIn(4, 12)
            val resizedBatter = resizeLugs(shell.batterLugsHz, newCount)
            val resizedReso = resizeLugs(shell.resoLugsHz, newCount)
            val updated = shell.copy(
                lugCount = newCount,
                batterTargetHz = (batterTargetHz ?: shell.batterTargetHz).coerceIn(40.0, 480.0),
                resoTargetHz = (resoTargetHz ?: shell.resoTargetHz).coerceIn(40.0, 480.0),
                batterLugsHz = resizedBatter,
                resoLugsHz = resizedReso,
                bandLockEnabled = bandLockEnabled ?: shell.bandLockEnabled,
                bandHalfWidthHz = (bandHalfWidthHz ?: shell.bandHalfWidthHz).coerceIn(10.0, 80.0),
                updatedAt = System.currentTimeMillis(),
            )
            dao.upsertShell(updated.toEntity())
        }
    }

    suspend fun createKit(
        name: String,
        venue: String,
        genre: GenrePreset,
        isPro: Boolean,
    ): Result<String> = withContext(Dispatchers.IO) {
        if (!isPro && dao.countKits() >= 1) {
            return@withContext Result.failure(
                IllegalStateException("Free tier supports 1 kit. Unlock Pro for unlimited kits."),
            )
        }
        val kitId = "kit_${UUID.randomUUID().toString().take(8)}"
        val now = System.currentTimeMillis()
        dao.upsertKit(
            DrumKitEntity(
                id = kitId,
                name = name.trim().ifEmpty { "Custom Kit" },
                genre = genre.displayName,
                venue = venue.trim().ifEmpty { "Studio" },
                isDefault = false,
                updatedAt = now,
            ),
        )
        dao.upsertShells(buildStandardShellEntities(kitId, genre, now))
        Result.success(kitId)
    }

    suspend fun deleteKit(kitId: String) {
        withContext(Dispatchers.IO) {
            dao.deleteKitById(kitId)
        }
    }

    suspend fun applyShellTargets(
        kit: DrumKit,
        targetsByShellId: Map<String, Pair<Double, Double>>,
    ) {
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val updated = kit.shells.map { shell ->
                val pair = targetsByShellId[shell.id]
                if (pair != null) {
                    shell.copy(
                        batterTargetHz = pair.first.coerceIn(40.0, 480.0),
                        resoTargetHz = pair.second.coerceIn(40.0, 480.0),
                        updatedAt = now,
                    ).toEntity()
                } else {
                    shell.toEntity()
                }
            }
            dao.upsertShells(updated)
        }
    }

    suspend fun addHeadDriftLog(
        shell: DrumShell,
        headBrandModel: String,
        avgDeltaHz: Double,
        notes: String,
    ) {
        withContext(Dispatchers.IO) {
            dao.upsertDriftLog(
                HeadDriftLogEntity(
                    id = "drift_${UUID.randomUUID().toString().take(8)}",
                    shellId = shell.id,
                    shellName = shell.name,
                    headBrandModel = headBrandModel.trim().ifEmpty { "Coated 1-Ply" },
                    avgDeltaHz = avgDeltaHz,
                    notes = notes.trim(),
                    loggedAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    suspend fun restoreFromBackup(payload: LugToneBackupPayload) {
        withContext(Dispatchers.IO) {
            dao.clearAllKits()
            payload.kits.forEach { kit ->
                dao.upsertKit(
                    DrumKitEntity(
                        id = kit.id,
                        name = kit.name,
                        genre = kit.genre,
                        venue = kit.venue,
                        isDefault = kit.isDefault,
                        updatedAt = kit.updatedAt,
                    ),
                )
                dao.upsertShells(kit.shells.map { it.toEntity() })
            }
            payload.driftLogs.forEach { log ->
                dao.upsertDriftLog(
                    HeadDriftLogEntity(
                        id = log.id,
                        shellId = log.shellId,
                        shellName = log.shellName,
                        headBrandModel = log.headBrandModel,
                        avgDeltaHz = log.avgDeltaHz,
                        notes = log.notes,
                        loggedAt = log.loggedAt,
                    ),
                )
            }
        }
    }

    private fun buildStandardShellEntities(
        kitId: String,
        genre: GenrePreset,
        now: Long,
    ): List<DrumShellEntity> {
        val prefix = if (kitId == DEFAULT_KIT_ID) "shell" else kitId
        val snareId = if (kitId == DEFAULT_KIT_ID) "shell_snare_14" else "${prefix}_snare"
        val tom10Id = if (kitId == DEFAULT_KIT_ID) "shell_tom_10" else "${prefix}_tom10"
        val tom12Id = if (kitId == DEFAULT_KIT_ID) "shell_tom_12" else "${prefix}_tom12"
        val tom16Id = if (kitId == DEFAULT_KIT_ID) "shell_floor_16" else "${prefix}_floor16"
        val kickId = if (kitId == DEFAULT_KIT_ID) "shell_kick_22" else "${prefix}_kick22"

        val tom10Hz = genre.tomBatterBaseHz * 1.26
        val tom12Hz = genre.tomBatterBaseHz
        val tom16Hz = genre.tomBatterBaseHz * 0.72

        return listOf(
            DrumShell(
                id = snareId,
                kitId = kitId,
                sortOrder = 0,
                name = "14\" Snare",
                shellType = ShellType.SNARE,
                diameterInches = 14,
                lugCount = 10,
                batterTargetHz = genre.snareBatterHz,
                resoTargetHz = genre.snareResoHz,
                batterLugsHz = List(10) { null },
                resoLugsHz = List(10) { null },
                updatedAt = now,
            ),
            DrumShell(
                id = tom10Id,
                kitId = kitId,
                sortOrder = 1,
                name = "10\" Rack Tom",
                shellType = ShellType.RACK_TOM,
                diameterInches = 10,
                lugCount = 6,
                batterTargetHz = tom10Hz,
                resoTargetHz = tom10Hz * genre.tomResoRatio,
                batterLugsHz = List(6) { null },
                resoLugsHz = List(6) { null },
                updatedAt = now,
            ),
            DrumShell(
                id = tom12Id,
                kitId = kitId,
                sortOrder = 2,
                name = "12\" Rack Tom",
                shellType = ShellType.RACK_TOM,
                diameterInches = 12,
                lugCount = 6,
                batterTargetHz = tom12Hz,
                resoTargetHz = tom12Hz * genre.tomResoRatio,
                batterLugsHz = List(6) { null },
                resoLugsHz = List(6) { null },
                updatedAt = now,
            ),
            DrumShell(
                id = tom16Id,
                kitId = kitId,
                sortOrder = 3,
                name = "16\" Floor Tom",
                shellType = ShellType.FLOOR_TOM,
                diameterInches = 16,
                lugCount = 8,
                batterTargetHz = tom16Hz,
                resoTargetHz = tom16Hz * genre.tomResoRatio,
                batterLugsHz = List(8) { null },
                resoLugsHz = List(8) { null },
                updatedAt = now,
            ),
            DrumShell(
                id = kickId,
                kitId = kitId,
                sortOrder = 4,
                name = "22\" Kick",
                shellType = ShellType.KICK,
                diameterInches = 22,
                lugCount = 10,
                batterTargetHz = genre.kickBatterHz,
                resoTargetHz = genre.kickResoHz,
                batterLugsHz = List(10) { null },
                resoLugsHz = List(10) { null },
                updatedAt = now,
            ),
        ).map { it.toEntity() }
    }

    private fun resizeLugs(existing: List<Double?>, newCount: Int): List<Double?> = List(newCount) { idx ->
        existing.getOrNull(idx)
    }

    private fun DrumShellEntity.toDomain(): DrumShell {
        val batter = runCatching { Json.decodeFromString(listSerializer, batterLugsJson) }
            .getOrDefault(List(lugCount) { null })
        val reso = runCatching { Json.decodeFromString(listSerializer, resoLugsJson) }
            .getOrDefault(List(lugCount) { null })
        val type = runCatching { ShellType.valueOf(shellType) }.getOrDefault(ShellType.RACK_TOM)
        return DrumShell(
            id = id,
            kitId = kitId,
            sortOrder = sortOrder,
            name = name,
            shellType = type,
            diameterInches = diameterInches,
            lugCount = lugCount,
            batterTargetHz = batterTargetHz,
            resoTargetHz = resoTargetHz,
            batterLugsHz = resizeLugs(batter, lugCount),
            resoLugsHz = resizeLugs(reso, lugCount),
            bandLockEnabled = bandLockEnabled,
            bandHalfWidthHz = bandHalfWidthHz,
            updatedAt = updatedAt,
        )
    }

    private fun DrumShell.toEntity(): DrumShellEntity = DrumShellEntity(
        id = id,
        kitId = kitId,
        sortOrder = sortOrder,
        name = name,
        shellType = shellType.name,
        diameterInches = diameterInches,
        lugCount = lugCount,
        batterTargetHz = batterTargetHz,
        resoTargetHz = resoTargetHz,
        batterLugsJson = Json.encodeToString(listSerializer, batterLugsHz),
        resoLugsJson = Json.encodeToString(listSerializer, resoLugsHz),
        bandLockEnabled = bandLockEnabled,
        bandHalfWidthHz = bandHalfWidthHz,
        updatedAt = updatedAt,
    )

    companion object {
        const val DEFAULT_KIT_ID = "kit_studio_maple"
    }
}
