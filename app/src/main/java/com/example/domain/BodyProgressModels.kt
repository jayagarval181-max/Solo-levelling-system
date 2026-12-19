package com.example.domain

import com.example.data.local.InventoryItemEntity

enum class BodyViewSide(val label: String) {
    FRONT("Front View"),
    BACK("Back View")
}

enum class BodyRegion(
    val code: String,
    val displayName: String,
    val sortOrder: Int,
    val shownOnFront: Boolean,
    val shownOnBack: Boolean,
    val roleSummary: String
) {
    BICEPS(
        code = "BICEPS",
        displayName = "Biceps",
        sortOrder = 1,
        shownOnFront = true,
        shownOnBack = true,
        roleSummary = "Upper-arm pulling & isometric arm control missions"
    ),
    FOREARMS(
        code = "FOREARMS",
        displayName = "Forearms",
        sortOrder = 2,
        shownOnFront = true,
        shownOnBack = true,
        roleSummary = "Grip hold, wrist curl & hanging stability missions"
    ),
    CHEST(
        code = "CHEST",
        displayName = "Chest",
        sortOrder = 3,
        shownOnFront = true,
        shownOnBack = false,
        roleSummary = "Push-ups & upper-body pressing missions"
    ),
    CORE_ABS(
        code = "CORE_ABS",
        displayName = "Core / Abs",
        sortOrder = 4,
        shownOnFront = true,
        shownOnBack = false,
        roleSummary = "Plank, leg raises, crunches & trunk stability missions"
    ),
    SHOULDERS(
        code = "SHOULDERS",
        displayName = "Shoulders",
        sortOrder = 5,
        shownOnFront = true,
        shownOnBack = true,
        roleSummary = "Shoulder stability during planks, push-ups & climbers"
    ),
    BACK(
        code = "BACK",
        displayName = "Back",
        sortOrder = 6,
        shownOnFront = false,
        shownOnBack = true,
        roleSummary = "Posterior chain, spine posture & back stabilizer missions"
    ),
    LEGS(
        code = "LEGS",
        displayName = "Legs",
        sortOrder = 7,
        shownOnFront = true,
        shownOnBack = true,
        roleSummary = "Squats, lunges, bridges & lower-body power missions"
    ),
    CALVES(
        code = "CALVES",
        displayName = "Calves",
        sortOrder = 8,
        shownOnFront = true,
        shownOnBack = true,
        roleSummary = "Calf raises & lower-leg resilience missions"
    );

    companion object {
        fun fromCode(code: String): BodyRegion =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: CHEST

        val ordered: List<BodyRegion> = entries.sortedBy { it.sortOrder }
    }
}

enum class OverallProgressCategory(val code: String, val label: String) {
    WORKOUT("WORKOUT", "Workouts"),
    HYDRATION("HYDRATION", "Hydration"),
    HABITS("HABITS", "Daily Habits"),
    MISSIONS("MISSIONS", "Bonus Quests");

    companion object {
        fun fromCode(code: String): OverallProgressCategory =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: WORKOUT
    }
}

data class BodyMilestoneRewardSpec(
    val milestoneValue: Int,
    val title: String,
    val rewardCoins: Int,
    val rewardItem: InventoryItemEntity,
    val rewardSummary: String
)

object BodyProgressCalculations {
    const val MIN_REGION_SCORE = 0
    const val MAX_REGION_SCORE = 100

    // Transparent, consistent scoring rules
    const val POINTS_PER_COMPLETED_EXERCISE = 4
    const val POINTS_DEDUCTED_MISSED_CORE = 4

    // Overall Hunter Progress point rules (separate 1-1000+ unbounded scale)
    const val OVERALL_POINTS_EXERCISE = 15
    const val OVERALL_POINTS_WATER_TARGET = 30
    const val OVERALL_POINTS_HABIT_GOOD = 35
    const val OVERALL_POINTS_HABIT_MIXED = 15
    const val OVERALL_POINTS_DAILY_CLEAR_BONUS = 25
    const val OVERALL_POINTS_RECOVERY_DAY = 20
    const val OVERALL_POINTS_RANDOM_MISSION = 15

    const val FIRST_MILESTONE = 1000
    const val MILESTONE_STEP = 500
    const val ROLLING_HISTORY_DAYS = 30

    fun clampScore(score: Int): Int = score.coerceIn(MIN_REGION_SCORE, MAX_REGION_SCORE)

    fun defaultRegionsForExercise(
        exerciseKey: String,
        exerciseName: String = "",
        categoryHint: String = ""
    ): Set<BodyRegion> {
        return when (exerciseKey.lowercase()) {
            "push_ups", "extra_standard_pushups", "wide_pushups", "incline_pushups" ->
                linkedSetOf(BodyRegion.CHEST, BodyRegion.SHOULDERS)
            "squats", "sumo_squats", "lunges", "glute_bridges" ->
                linkedSetOf(BodyRegion.LEGS)
            "calf_raises" ->
                linkedSetOf(BodyRegion.CALVES)
            "leg_raises", "crunches", "sit_ups", "bicycle_crunches" ->
                linkedSetOf(BodyRegion.CORE_ABS)
            "mountain_climbers" ->
                linkedSetOf(BodyRegion.CORE_ABS, BodyRegion.LEGS, BodyRegion.SHOULDERS)
            "plank" ->
                linkedSetOf(BodyRegion.CORE_ABS, BodyRegion.SHOULDERS)
            "superman_exercise", "bird_dog" ->
                linkedSetOf(BodyRegion.BACK, BodyRegion.CORE_ABS)
            "bicep_resistance_curls", "isometric_bicep_holds" ->
                linkedSetOf(BodyRegion.BICEPS)
            "wrist_curls", "farmer_holds" ->
                linkedSetOf(BodyRegion.FOREARMS)
            "dead_hang" ->
                linkedSetOf(BodyRegion.FOREARMS, BodyRegion.BACK, BodyRegion.SHOULDERS)
            else -> {
                val hint = categoryHint.uppercase()
                val lowerName = exerciseName.lowercase()
                when {
                    lowerName.contains("calf") -> linkedSetOf(BodyRegion.CALVES)
                    lowerName.contains("shoulder") || lowerName.contains("pike") -> linkedSetOf(BodyRegion.SHOULDERS)
                    hint == "CHEST" || lowerName.contains("push") || lowerName.contains("chest") ->
                        linkedSetOf(BodyRegion.CHEST, BodyRegion.SHOULDERS)
                    hint == "BACK" || lowerName.contains("back") || lowerName.contains("row") ->
                        linkedSetOf(BodyRegion.BACK)
                    hint == "LEGS" || lowerName.contains("squat") || lowerName.contains("lunge") || lowerName.contains("leg") ->
                        linkedSetOf(BodyRegion.LEGS)
                    hint == "BICEPS" || lowerName.contains("bicep") || lowerName.contains("curl") ->
                        linkedSetOf(BodyRegion.BICEPS)
                    hint == "FOREARMS" || lowerName.contains("forearm") || lowerName.contains("wrist") || lowerName.contains("grip") ->
                        linkedSetOf(BodyRegion.FOREARMS)
                    else -> linkedSetOf(BodyRegion.CORE_ABS)
                }
            }
        }
    }

    fun encodeRegions(regions: Collection<BodyRegion>): String =
        regions.distinct().sortedBy { it.sortOrder }.joinToString(",") { it.code }

    fun decodeRegions(csv: String): Set<BodyRegion> {
        if (csv.isBlank()) return emptySet()
        return csv.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .mapNotNull { token -> BodyRegion.entries.firstOrNull { it.code.equals(token, ignoreCase = true) } }
            .toCollection(LinkedHashSet())
    }

    fun serializeDailyScores(scores: Map<String, Int>): String =
        BodyRegion.ordered.joinToString(",") { region ->
            "${region.code}:${clampScore(scores[region.code] ?: 0)}"
        }

    fun parseDailyScores(serialized: String): Map<String, Int> {
        if (serialized.isBlank()) return emptyMap()
        val result = linkedMapOf<String, Int>()
        serialized.split(",").forEach { pair ->
            val parts = pair.split(":")
            if (parts.size == 2) {
                val regionCode = parts[0].trim().uppercase()
                val value = parts[1].trim().toIntOrNull()
                if (value != null && BodyRegion.entries.any { it.code == regionCode }) {
                    result[regionCode] = clampScore(value)
                }
            }
        }
        return result
    }

    fun serializeDailyDeltas(deltas: Map<String, Int>): String =
        BodyRegion.ordered.joinToString(",") { region ->
            "${region.code}:${deltas[region.code] ?: 0}"
        }

    fun parseDailyDeltas(serialized: String): Map<String, Int> {
        if (serialized.isBlank()) return emptyMap()
        val result = linkedMapOf<String, Int>()
        serialized.split(",").forEach { pair ->
            val parts = pair.split(":")
            if (parts.size == 2) {
                val regionCode = parts[0].trim().uppercase()
                val value = parts[1].trim().toIntOrNull()
                if (value != null && BodyRegion.entries.any { it.code == regionCode }) {
                    result[regionCode] = value
                }
            }
        }
        return result
    }

    fun nextMilestoneTarget(totalPoints: Int): Int {
        val safe = totalPoints.coerceAtLeast(0)
        return if (safe < FIRST_MILESTONE) {
            FIRST_MILESTONE
        } else {
            ((safe / MILESTONE_STEP) + 1) * MILESTONE_STEP
        }
    }

    fun milestonesCrossed(previousTotal: Int, newTotal: Int): List<Int> {
        if (newTotal < FIRST_MILESTONE || newTotal <= previousTotal) return emptyList()
        val crossed = mutableListOf<Int>()
        var target = FIRST_MILESTONE
        while (target <= newTotal) {
            if (previousTotal < target) {
                crossed.add(target)
            }
            target += MILESTONE_STEP
        }
        return crossed
    }

    fun milestoneRewardFor(milestoneValue: Int): BodyMilestoneRewardSpec {
        val tierIndex = ((milestoneValue - FIRST_MILESTONE) / MILESTONE_STEP).coerceAtLeast(0)
        val itemPool = listOf(
            RpgCatalog.itemSilverKey,
            RpgCatalog.itemManaCrystal,
            RpgCatalog.itemCrystalTool,
            RpgCatalog.itemGoldKey,
            RpgCatalog.itemInstantTeleportStone,
            RpgCatalog.itemMysteryCrystal,
            RpgCatalog.itemDiamondKey,
            RpgCatalog.itemCrystalKey
        )
        val item = itemPool[tierIndex % itemPool.size]
        val coins = 80 + (tierIndex * 40).coerceAtMost(320)
        val rankTag = when (tierIndex) {
            0 -> "Awakened Milestone"
            1 -> "Vanguard Milestone"
            2 -> "Cobalt Milestone"
            3 -> "Phantom Milestone"
            4 -> "Sovereign Milestone"
            else -> "Apex Milestone Tier ${tierIndex + 1}"
        }
        return BodyMilestoneRewardSpec(
            milestoneValue = milestoneValue,
            title = "$milestoneValue Hunter Progress ($rankTag)",
            rewardCoins = coins,
            rewardItem = item,
            rewardSummary = "$coins SL Coins + ${item.name}"
        )
    }
}
