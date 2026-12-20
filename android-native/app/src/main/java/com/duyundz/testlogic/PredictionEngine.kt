package com.duyundz.testlogic

import kotlin.random.Random

enum class LogicMode(val key: String, val label: String) {
    LEGACY("legacy", "Logic gốc (Khuyên dùng)"),
    FIXED("fixed", "Logic đã fix (Thử nghiệm)");

    companion object {
        fun fromKey(key: String?): LogicMode = entries.firstOrNull { it.key == key } ?: LEGACY
    }
}

enum class LogicWindow(val key: String, val label: String) {
    SLIDING("sliding", "Cửa sổ trượt"),
    EXPANDING("expanding", "Tích lũy");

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

data class BenchmarkRow(
    val id: String,
    val label: String,
    val tiesPct: String,
    val asymBugs: Int,
    val predLPct: String,
    val accPct: String,
    val pValue: String,
    val fail6Pct: String,
    val maxLoseAvg: String,
    val bust28Pct: String,
    val bust100Pct: String,
    val isBaseline: Boolean = false,
    val isRecommended: Boolean = false,
    val isBestFail: Boolean = false,
    val targetMode: LogicMode? = null,
    val targetWindow: LogicWindow? = null,
    val targetMinSessions: Int? = null,
    val targetDeterministicTie: Boolean? = null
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

    val BENCHMARK_ROWS: List<BenchmarkRow> = listOf(
        BenchmarkRow(
            "exp-10-orig", "Exp-10 (Gốc)", "12,15%", 143, "44,69%", "48,77%", "0,29", "2,17%", "8,63", "45,96%", "88,90%",
            isRecommended = true, targetMode = LogicMode.LEGACY
        ),
        BenchmarkRow(
            "exp-10-fix-sym", "Exp-10 (Fix //)", "4,36%", 0, "48,58%", "48,59%", "0,23", "2,02%", "8,45", "43,48%", "86,97%",
            targetMode = LogicMode.FIXED, targetWindow = LogicWindow.EXPANDING, targetMinSessions = 10, targetDeterministicTie = false
        ),
        BenchmarkRow(
            "exp-10-fix-full", "Exp-10 (Fix Full)", "0,00%", 0, "48,97%", "48,42%", "0,18", "2,33%", "9,00", "48,26%", "90,49%",
            targetMode = LogicMode.FIXED, targetWindow = LogicWindow.EXPANDING, targetMinSessions = 10, targetDeterministicTie = true
        ),
        BenchmarkRow(
            "exp-15-orig", "Exp-15 (Gốc)", "12,13%", 143, "44,38%", "48,46%", "0,20", "2,22%", "8,63", "46,63%", "89,38%"
        ),
        BenchmarkRow(
            "exp-15-fix-sym", "Exp-15 (Fix //)", "4,21%", 0, "48,34%", "48,27%", "0,15", "2,06%", "8,46", "44,24%", "87,58%",
            targetMode = LogicMode.FIXED, targetWindow = LogicWindow.EXPANDING, targetMinSessions = 15, targetDeterministicTie = false
        ),
        BenchmarkRow(
            "exp-15-fix-full", "Exp-15 (Fix Full)", "0,00%", 0, "48,62%", "48,12%", "0,11", "2,36%", "9,00", "48,84%", "90,87%",
            targetMode = LogicMode.FIXED, targetWindow = LogicWindow.EXPANDING, targetMinSessions = 15, targetDeterministicTie = true
        ),
        BenchmarkRow(
            "s10-orig", "S10 (Gốc = Fix //)", "24,56%", 0, "50,68%", "50,03%", "0,98", "1,41%", "7,47", "32,88%", "75,93%",
            targetMode = LogicMode.FIXED, targetWindow = LogicWindow.SLIDING, targetMinSessions = 10, targetDeterministicTie = false
        ),
        BenchmarkRow(
            "s10-fix-full", "S10 (Fix Full)", "0,00%", 0, "50,49%", "50,38%", "0,76", "1,16%", "7,50", "27,93%", "68,95%",
            isBestFail = true, targetMode = LogicMode.FIXED, targetWindow = LogicWindow.SLIDING, targetMinSessions = 10, targetDeterministicTie = true
        ),
        BenchmarkRow(
            "s15-orig-fix", "S15 (Gốc = Fix)", "0,00%", 0, "49,89%", "50,17%", "0,91", "1,30%", "7,17", "30,58%", "72,84%",
            targetMode = LogicMode.FIXED, targetWindow = LogicWindow.SLIDING, targetMinSessions = 15, targetDeterministicTie = true
        ),
        BenchmarkRow(
            "baseline-50-50", "Chuẩn lý thuyết 50/50", "—", 0, "50,00%", "50,00%", "1,00", "1,56%", "—", "35,66%", "79,30%",
            isBaseline = true
        )
    )

    /** Exact integer banker's rounding (half-to-even), matching Python round() and TypeScript. */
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
    fun activeConfigKey(config: LogicConfig): String {
        if (config.mode == LogicMode.LEGACY) return "Exp-10 (Gốc)"
        val minN = if (config.minSessions == 15) 15 else 10
        if (config.window == LogicWindow.SLIDING && minN == 15) return "S15 (Gốc = Fix)"
        val prefix = if (config.window == LogicWindow.EXPANDING) "Exp-$minN" else "S$minN"
        val suffix = if (config.deterministicTie) "Fix Full" else "Fix //"
        return "$prefix ($suffix)"
    }

    @JvmStatic
    fun findBenchmarkRow(config: LogicConfig): BenchmarkRow? {
        if (config.mode == LogicMode.LEGACY) {
            return BENCHMARK_ROWS.firstOrNull { it.id == "exp-10-orig" }
        }
        val minN = if (config.minSessions == 15) 15 else 10
        if (config.window == LogicWindow.SLIDING && minN == 15) {
            return BENCHMARK_ROWS.firstOrNull { it.id == "s15-orig-fix" }
        }
        return BENCHMARK_ROWS.firstOrNull {
            it.targetMode == LogicMode.FIXED &&
                it.targetWindow == config.window &&
                it.targetMinSessions == minN &&
                it.targetDeterministicTie == config.deterministicTie
        }
    }

    /** Legacy original formula (Default / Recommended). */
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

    /** Expert-fixed formula (Experiment mode): exact integer comparison + optional deterministic tie-break. */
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
