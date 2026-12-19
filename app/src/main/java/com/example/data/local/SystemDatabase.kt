package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        PlayerProfileEntity::class,
        DailyExerciseEntity::class,
        DailyLogEntity::class,
        PenaltyEntity::class,
        InventoryItemEntity::class,
        ActiveMissionEntity::class,
        UnlockedExtraExerciseEntity::class,
        RewardHistoryEntity::class,
        ShopPurchaseEntity::class,
        DailyLoginClaimEntity::class,
        RankHistoryEntity::class,
        RankThresholdEntity::class,
        BodyPartStateEntity::class,
        WorkoutRegionMappingEntity::class,
        BodyProgressEventEntity::class,
        BodyDailySnapshotEntity::class,
        OverallProgressEventEntity::class,
        BodyMilestoneEntity::class,
        CustomWorkoutItemEntity::class,
        HabitEntity::class,
        HabitOccurrenceEntity::class,
        MarketPriceStateEntity::class,
        MarketPriceHistoryEntity::class,
        AdvancedPenaltyEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class SystemDatabase : RoomDatabase() {
    abstract fun playerProfileDao(): PlayerProfileDao
    abstract fun dailyExerciseDao(): DailyExerciseDao
    abstract fun dailyLogDao(): DailyLogDao
    abstract fun penaltyDao(): PenaltyDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun activeMissionDao(): ActiveMissionDao
    abstract fun unlockedExtraExerciseDao(): UnlockedExtraExerciseDao
    abstract fun rewardHistoryDao(): RewardHistoryDao
    abstract fun shopPurchaseDao(): ShopPurchaseDao
    abstract fun dailyLoginClaimDao(): DailyLoginClaimDao
    abstract fun rankHistoryDao(): RankHistoryDao
    abstract fun rankThresholdDao(): RankThresholdDao
    abstract fun bodyPartStateDao(): BodyPartStateDao
    abstract fun workoutRegionMappingDao(): WorkoutRegionMappingDao
    abstract fun bodyProgressEventDao(): BodyProgressEventDao
    abstract fun bodyDailySnapshotDao(): BodyDailySnapshotDao
    abstract fun overallProgressEventDao(): OverallProgressEventDao
    abstract fun bodyMilestoneDao(): BodyMilestoneDao
    abstract fun customWorkoutDao(): CustomWorkoutDao
    abstract fun habitDao(): HabitDao
    abstract fun habitOccurrenceDao(): HabitOccurrenceDao
    abstract fun marketPriceStateDao(): MarketPriceStateDao
    abstract fun marketPriceHistoryDao(): MarketPriceHistoryDao
    abstract fun advancedPenaltyDao(): AdvancedPenaltyDao

    companion object {
        @Volatile
        private var INSTANCE: SystemDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Upgrade player_profile while preserving all V1.0 player stats
                db.execSQL("ALTER TABLE player_profile ADD COLUMN playerUid TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN firstName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN surname TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN dateOfBirth TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN isRegistered INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN isLoggedIn INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN showDobPrivacyMasked INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN totalExpEarned INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN currentRankCode TEXT NOT NULL DEFAULT 'E'")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN mobileTimeBalanceMinutes INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN activeMobileEndEpochMs INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN workoutReductionActiveDate TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN workoutReductionCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN workoutProtectionActiveDate TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN notificationsEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN themeAccent TEXT NOT NULL DEFAULT 'CYAN_OBSIDIAN'")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN dailyMissionAutoEvalHours INTEGER NOT NULL DEFAULT 24")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN loginCycleNumber INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN loginCycleDayIndex INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE player_profile ADD COLUMN lastLoginRewardDate TEXT NOT NULL DEFAULT ''")

                // Upgrade daily_logs
                db.execSQL("ALTER TABLE daily_logs ADD COLUMN workoutReducedBy INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE daily_logs ADD COLUMN isWorkoutProtected INTEGER NOT NULL DEFAULT 0")

                // Upgrade penalties
                db.execSQL("ALTER TABLE penalties ADD COLUMN penaltyType TEXT NOT NULL DEFAULT 'TASK'")
                db.execSQL("ALTER TABLE penalties ADD COLUMN coinCost INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE penalties ADD COLUMN requiredItemId TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE penalties ADD COLUMN requiredItemName TEXT NOT NULL DEFAULT ''")

                // Upgrade unlocked_extra_exercises
                db.execSQL("ALTER TABLE unlocked_extra_exercises ADD COLUMN category TEXT NOT NULL DEFAULT 'CORE'")
                db.execSQL("ALTER TABLE unlocked_extra_exercises ADD COLUMN instructions TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE unlocked_extra_exercises ADD COLUMN suggestedTarget TEXT NOT NULL DEFAULT ''")

                // Create new V2.0 tables
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS daily_login_claims (
                        id TEXT NOT NULL PRIMARY KEY,
                        cycleNumber INTEGER NOT NULL,
                        dayNumber INTEGER NOT NULL,
                        claimedDate TEXT NOT NULL,
                        rewardTitle TEXT NOT NULL,
                        timestampEpochMs INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS rank_history (
                        id TEXT NOT NULL PRIMARY KEY,
                        rankCode TEXT NOT NULL,
                        rankTitle TEXT NOT NULL,
                        rewardName TEXT NOT NULL,
                        achievedDate TEXT NOT NULL,
                        timestampEpochMs INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS rank_thresholds (
                        rankCode TEXT NOT NULL PRIMARY KEY,
                        sortOrder INTEGER NOT NULL,
                        minLevel INTEGER NOT NULL,
                        minTotalExp INTEGER NOT NULL,
                        minMissionsCompleted INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS body_part_states (
                        regionCode TEXT NOT NULL PRIMARY KEY,
                        currentScore INTEGER NOT NULL,
                        previousScore INTEGER NOT NULL,
                        lastScoreDelta INTEGER NOT NULL,
                        hasHistory INTEGER NOT NULL,
                        completedWorkoutsCount INTEGER NOT NULL,
                        missedWorkoutsCount INTEGER NOT NULL,
                        totalExpFromWorkouts INTEGER NOT NULL,
                        lastUpdatedDate TEXT NOT NULL,
                        lastProtectionNote TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS workout_region_mappings (
                        exerciseKey TEXT NOT NULL PRIMARY KEY,
                        exerciseName TEXT NOT NULL,
                        isExtra INTEGER NOT NULL,
                        mappedRegionsCsv TEXT NOT NULL,
                        updatedAtEpochMs INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS body_progress_events (
                        eventId TEXT NOT NULL PRIMARY KEY,
                        date TEXT NOT NULL,
                        regionCode TEXT NOT NULL,
                        exerciseKey TEXT NOT NULL,
                        exerciseName TEXT NOT NULL,
                        scoreDelta INTEGER NOT NULL,
                        expEarned INTEGER NOT NULL,
                        isMissed INTEGER NOT NULL,
                        protectionNote TEXT NOT NULL,
                        reason TEXT NOT NULL,
                        timestampEpochMs INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS body_daily_snapshots (
                        date TEXT NOT NULL PRIMARY KEY,
                        regionScoresCsv TEXT NOT NULL,
                        regionDeltasCsv TEXT NOT NULL,
                        completedRelevantWorkouts INTEGER NOT NULL,
                        missedRelevantWorkouts INTEGER NOT NULL,
                        expGained INTEGER NOT NULL,
                        protectionSummary TEXT NOT NULL,
                        updatedAtEpochMs INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS overall_progress_events (
                        eventId TEXT NOT NULL PRIMARY KEY,
                        date TEXT NOT NULL,
                        category TEXT NOT NULL,
                        points INTEGER NOT NULL,
                        title TEXT NOT NULL,
                        description TEXT NOT NULL,
                        timestampEpochMs INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS body_milestones (
                        milestoneValue INTEGER NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        achievedDate TEXT NOT NULL,
                        achievedAtEpochMs INTEGER NOT NULL,
                        rewardCoins INTEGER NOT NULL,
                        rewardItemId TEXT NOT NULL,
                        rewardItemName TEXT NOT NULL,
                        rewardDescription TEXT NOT NULL,
                        isClaimed INTEGER NOT NULL,
                        claimedDate TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS custom_workout_items (
                        exerciseKey TEXT NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL,
                        category TEXT NOT NULL,
                        isExtra INTEGER NOT NULL,
                        sets INTEGER NOT NULL,
                        reps INTEGER NOT NULL,
                        durationSeconds INTEGER NOT NULL,
                        restSeconds INTEGER NOT NULL,
                        expReward INTEGER NOT NULL,
                        instructions TEXT NOT NULL,
                        isActive INTEGER NOT NULL,
                        sortOrder INTEGER NOT NULL,
                        applyFromDate TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS habits (
                        habitId TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        description TEXT NOT NULL,
                        type TEXT NOT NULL,
                        scoreImpact INTEGER NOT NULL,
                        expReward INTEGER NOT NULL,
                        penaltyPoints INTEGER NOT NULL,
                        isArchived INTEGER NOT NULL,
                        createdAtEpochMs INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS habit_occurrences (
                        occurrenceId TEXT NOT NULL PRIMARY KEY,
                        habitId TEXT NOT NULL,
                        habitTitle TEXT NOT NULL,
                        habitType TEXT NOT NULL,
                        date TEXT NOT NULL,
                        note TEXT NOT NULL,
                        scoreDelta INTEGER NOT NULL,
                        expDelta INTEGER NOT NULL,
                        penaltyPoints INTEGER NOT NULL,
                        appliedPenaltyId TEXT NOT NULL,
                        timestampEpochMs INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS market_price_state (
                        id INTEGER NOT NULL PRIMARY KEY,
                        normalBadHabitRatePercent INTEGER NOT NULL,
                        highBadHabitRatePercent INTEGER NOT NULL,
                        maxCapPercent INTEGER NOT NULL,
                        currentIncreasePercent INTEGER NOT NULL,
                        lastEvaluationPeriodKey TEXT NOT NULL,
                        lastEvaluatedEpochMs INTEGER NOT NULL,
                        lastReason TEXT NOT NULL,
                        storeLockUntilEpochMs INTEGER NOT NULL,
                        storeLockReason TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS market_price_history (
                        periodKey TEXT NOT NULL PRIMARY KEY,
                        normalBadCount INTEGER NOT NULL,
                        highBadCount INTEGER NOT NULL,
                        previousPercent INTEGER NOT NULL,
                        newPercent INTEGER NOT NULL,
                        deltaPercent INTEGER NOT NULL,
                        reason TEXT NOT NULL,
                        evaluatedAtEpochMs INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS advanced_penalties (
                        penaltyId TEXT NOT NULL PRIMARY KEY,
                        sourceEventKey TEXT NOT NULL,
                        title TEXT NOT NULL,
                        category TEXT NOT NULL,
                        triggerType TEXT NOT NULL,
                        triggerSummary TEXT NOT NULL,
                        reason TEXT NOT NULL,
                        appliedDate TEXT NOT NULL,
                        durationMinutes INTEGER NOT NULL,
                        expiresAtEpochMs INTEGER NOT NULL,
                        affectedSystem TEXT NOT NULL,
                        deductionAmount INTEGER NOT NULL,
                        beforeValue INTEGER NOT NULL,
                        afterValue INTEGER NOT NULL,
                        status TEXT NOT NULL,
                        createdAtEpochMs INTEGER NOT NULL,
                        resolvedAtEpochMs INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): SystemDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SystemDatabase::class.java,
                    "hunter_system.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
