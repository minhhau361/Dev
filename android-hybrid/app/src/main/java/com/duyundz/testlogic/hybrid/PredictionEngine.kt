package com.duyundz.testlogic.hybrid

import kotlin.random.Random

enum class LogicMode(val key: String) {
    LEGACY("legacy"),
    FIXED("fixed");

    companion object {
        fun fromKey(key: String?): LogicMode = entries.firstOrNull { it.key == key } ?: LEGACY
    }
}

enum class LogicWindow(val key: String) {
    SLIDING("sliding"),
    EXPANDING("expanding");

    companion object {
        fun fromKey(key: String?): LogicWindow = entries.firstOrNull { it.key == key } ?: SLIDING
    }
}

data class LogicConfig(
    val mode: LogicMode = LogicMode.LEGACY,
    val window: LogicWindow = LogicWindow.SLIDING,
    val minSessions: Int = 10,
    val deterministicTie: Boolean = true
)

data class Prediction(
    val firstPercent: Int,
    val secondPercent: Int,
    val usedMode: LogicMode = LogicMode.LEGACY,
    val configKey: String = "Exp-10 (Gốc)"
) {
    val firstText: String get() = "$firstPercent%"
    val secondText: String get() = "$secondPercent%"
}

object PredictionEngine {
    const val MIN_SESSIONS = 10

    @JvmStatic
    fun roundHalfToEven(num: Int, den: Int): Int {
        val q = num / den
        val r = num % den
        val twiceR = r * 2
        if (twiceR < den) return q
        if (twiceR > den) return q + 1
        return if (q % 2 == 0) q else q + 1
    }

    @JvmStatic
    fun effectiveMinSessions(config: LogicConfig): Int =
        if (config.mode == LogicMode.LEGACY) MIN_SESSIONS else if (config.minSessions == 15) 15 else 10

    @JvmStatic
    fun predict(
        history: List<String>,
        nextBoolean: () -> Boolean = { Random.nextBoolean() }
    ): Prediction? {
        val total = history.size
        if (total < MIN_SESSIONS) return null

        var first = history.count { it == "L" } * 100 / total
        if (first == 50) {
            first = if (nextBoolean()) 53 else 47
        }

        return Prediction(
            firstPercent = first,
            secondPercent = 100 - first,
            usedMode = LogicMode.LEGACY,
            configKey = "Exp-10 (Gốc)"
        )
    }

    @JvmStatic
    fun predictFixed(
        history: List<String>,
        minSessions: Int = 10,
        windowMode: LogicWindow = LogicWindow.SLIDING,
        deterministicTie: Boolean = true,
        nextBoolean: () -> Boolean = { Random.nextBoolean() }
    ): Prediction? {
        val minN = if (minSessions == 15) 15 else 10
        if (history.size < minN) return null

        val sample = if (windowMode == LogicWindow.SLIDING) {
            history.subList(history.size - minN, history.size)
        } else {
            history
        }
        val total = sample.size
        val lowCount = sample.count { it == "L" }
        val diff = lowCount * 2 - total

        val first = when {
            diff > 0 -> maxOf(51, roundHalfToEven(lowCount * 100, total))
            diff < 0 -> minOf(49, roundHalfToEven(lowCount * 100, total))
            deterministicTie -> if (sample[total - 1] == "L") 53 else 47
            else -> if (nextBoolean()) 53 else 47
        }

        val configKey = if (windowMode == LogicWindow.SLIDING && minN == 15) {
            "S15 (Gốc = Fix)"
        } else {
            val prefix = if (windowMode == LogicWindow.EXPANDING) "Exp-$minN" else "S$minN"
            val suffix = if (deterministicTie) "Fix Full" else "Fix //"
            "$prefix ($suffix)"
        }

        return Prediction(
            firstPercent = first,
            secondPercent = 100 - first,
            usedMode = LogicMode.FIXED,
            configKey = configKey
        )
    }

    @JvmStatic
    fun predictWithConfig(
        history: List<String>,
        config: LogicConfig,
        nextBoolean: () -> Boolean = { Random.nextBoolean() }
    ): Prediction? {
        return if (config.mode == LogicMode.LEGACY) {
            predict(history, nextBoolean)
        } else {
            predictFixed(
                history = history,
                minSessions = config.minSessions,
                windowMode = config.window,
                deterministicTie = config.deterministicTie,
                nextBoolean = nextBoolean
            )
        }
    }
}
