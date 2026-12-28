package com.northfield.lugtone.domain.tuning

import kotlin.math.abs

enum class LugAction {
    UNMEASURED,
    LOCKED,
    TIGHTEN,
    LOOSEN,
}

data class StarSequenceStatus(
    val order: List<Int>,
    val currentStepIndex: Int,
    val activeLugIndex: Int,
    val nextLugIndex: Int,
    val spreadHz: Double?,
    val measuredCount: Int,
    val lockedCount: Int,
    val isAllBalanced: Boolean,
)

/**
 * Generates cross-drumhead star-pattern torque sequences for 4, 6, 8, 10, and 12 lugs
 * and tracks per-lug lock state (+/- 0.5 Hz tolerance).
 */
object StarPatternSequencer {

    const val LOCK_TOLERANCE_HZ = 0.5

    val SUPPORTED_LUG_COUNTS = listOf(4, 6, 8, 10, 12)

    fun sequenceFor(lugCount: Int): List<Int> = when (lugCount) {
        4 -> listOf(0, 2, 1, 3)
        6 -> listOf(0, 3, 1, 4, 2, 5)
        8 -> listOf(0, 4, 2, 6, 1, 5, 3, 7)
        10 -> listOf(0, 5, 2, 7, 4, 9, 1, 6, 3, 8)
        12 -> listOf(0, 6, 3, 9, 1, 7, 4, 10, 2, 8, 5, 11)
        else -> (0 until lugCount.coerceAtLeast(4)).toList()
    }

    fun isWithinLockTolerance(
        measuredHz: Double?,
        targetHz: Double,
        toleranceHz: Double = LOCK_TOLERANCE_HZ,
    ): Boolean {
        if (measuredHz == null || measuredHz <= 0.0) return false
        return abs(measuredHz - targetHz) <= toleranceHz
    }

    fun classifyLug(
        measuredHz: Double?,
        targetHz: Double,
        toleranceHz: Double = LOCK_TOLERANCE_HZ,
    ): LugAction = when {
        measuredHz == null || measuredHz <= 0.0 -> LugAction.UNMEASURED
        abs(measuredHz - targetHz) <= toleranceHz -> LugAction.LOCKED
        measuredHz < targetHz -> LugAction.TIGHTEN
        else -> LugAction.LOOSEN
    }

    fun evaluate(
        lugsHz: List<Double?>,
        targetHz: Double,
        currentStep: Int,
    ): StarSequenceStatus {
        val count = lugsHz.size.coerceAtLeast(4)
        val order = sequenceFor(count)
        val normalizedStep = ((currentStep % order.size) + order.size) % order.size
        val activeLug = order[normalizedStep]
        val nextLug = order[(normalizedStep + 1) % order.size]

        val nonNull = lugsHz.filterNotNull().filter { it > 0.0 }
        val spread = if (nonNull.size >= 2) {
            (nonNull.maxOrNull() ?: 0.0) - (nonNull.minOrNull() ?: 0.0)
        } else {
            null
        }
        val lockedCount = lugsHz.count { isWithinLockTolerance(it, targetHz) }
        val isAllBalanced = lugsHz.isNotEmpty() && lockedCount == lugsHz.size

        return StarSequenceStatus(
            order = order,
            currentStepIndex = normalizedStep,
            activeLugIndex = activeLug,
            nextLugIndex = nextLug,
            spreadHz = spread,
            measuredCount = nonNull.size,
            lockedCount = lockedCount,
            isAllBalanced = isAllBalanced,
        )
    }

    fun nextRecommendedStep(
        lugsHz: List<Double?>,
        targetHz: Double,
        currentStep: Int,
    ): Int {
        val order = sequenceFor(lugsHz.size.coerceAtLeast(4))
        for (offset in 1..order.size) {
            val candidateStep = (currentStep + offset) % order.size
            val lugIdx = order[candidateStep]
            if (!isWithinLockTolerance(lugsHz.getOrNull(lugIdx), targetHz)) {
                return candidateStep
            }
        }
        return (currentStep + 1) % order.size
    }
}
