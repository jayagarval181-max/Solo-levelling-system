package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.DailyExerciseEntity
import com.example.domain.HabitType
import com.example.domain.RpgCalculations
import com.example.ui.HunterSystemUiState
import com.example.ui.components.HoloPanel
import com.example.ui.components.HoloPrimaryButton
import com.example.ui.components.SystemHeaderBar
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.HoloBorderDim
import com.example.ui.theme.LocalSystemAccent
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PanelNavyElevated
import com.example.ui.theme.PenaltyCrimson
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber
import com.example.util.DateUtils

private enum class DailyMissionTab(val label: String) {
    WORKOUT("Workout"),
    HYDRATION("Hydration"),
    HABITS("Habits")
}

@Composable
fun DailyMissionScreen(
    state: HunterSystemUiState,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleExercise: (String) -> Unit,
    onAdjustWater: (Int) -> Unit,
    onAdjustWaterTarget: (Int) -> Unit,
    onUpdateHabit: (String, String) -> Unit,
    onRequestSubmit: () -> Unit,
    onOpenCustomizeWorkout: () -> Unit,
    onSaveHabit: (String?, String, String, HabitType, Int, Int, Int) -> Unit,
    onArchiveHabit: (String) -> Unit,
    onCompleteGoodHabit: (String, String) -> Unit,
    onRecordBadHabit: (String, String) -> Unit,
    onUpdateMarketRules: (Int, Int, Int) -> Unit
) {
    val accent = LocalSystemAccent.current
    val log = state.todayLog
    val isSubmitted = log.isSubmitted
    val coreExercises = state.todayExercises.filter { !it.isExtra }
    val completedCoreCount = coreExercises.count { it.isCompleted }
    val requiredCore = RpgCalculations.requiredCoreWorkouts(coreExercises.size, log.workoutReducedBy)
    var selectedTab by remember { mutableStateOf(DailyMissionTab.WORKOUT) }

    val waterProgressRaw = (log.waterIntakeMl.toFloat() / log.waterTargetMl.coerceAtLeast(1).toFloat())
        .coerceIn(0f, 1f)
    val animatedWater by animateFloatAsState(
        targetValue = waterProgressRaw,
        animationSpec = tween(450),
        label = "water_progress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SystemHeaderBar(
            title = "DAILY MISSION",
            slCoins = state.profile.slCoins,
            soundEnabled = state.profile.soundEnabled,
            onBack = onBack,
            onToggleSound = onToggleSound
        )

        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Daily Header Banner
            HoloPanel(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (isSubmitted) EmeraldSuccess else accent.copy(alpha = 0.65f),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "QUEST DATE: ${DateUtils.formatDisplayDate(state.todayDateKey)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                        Text(
                            text = if (isSubmitted) "Daily Report Submitted" else "Goal: Strength & Consistency",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                    }
                    if (isSubmitted) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(EmeraldSuccess.copy(alpha = 0.16f))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Submitted",
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("LOCKED", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                        }
                    }
                }

                if (log.isRecoveryDay || log.isPenaltyProtected) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Protection active",
                            tint = if (log.isRecoveryDay) EmeraldSuccess else GoldCoin,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (log.isRecoveryDay) {
                                "Recovery Day Active — No mandatory workout or penalty today."
                            } else {
                                "One Day No Penalty Shield Active — Protected from penalties today."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (log.isRecoveryDay) EmeraldSuccess else GoldCoin
                        )
                    }
                }

                if (log.workoutReducedBy > 0) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.TrendingDown,
                            contentDescription = "Workout Reduction Active",
                            tint = ElectricBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Workout Reduction Pass Active — Core requirement revised to $requiredCore / ${coreExercises.size} exercises.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ElectricBlue
                        )
                    }
                }

                if (log.isWorkoutProtected) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Workout Protection Active",
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Workout Protection Active — Shielded from workout-incomplete penalties today.",
                            style = MaterialTheme.typography.bodySmall,
                            color = accent
                        )
                    }
                }
            }

            // Top Tabs: Workout | Hydration | Habits
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DailyMissionTab.entries.forEach { tab ->
                    val isActive = selectedTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isActive) accent.copy(alpha = 0.2f) else PanelNavyElevated)
                            .border(1.2.dp, if (isActive) accent else HoloBorderDim, RoundedCornerShape(10.dp))
                            .clickable { selectedTab = tab }
                            .testTag("daily_tab_${tab.name}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isActive) accent else TextSecondary
                        )
                    }
                }
            }

            when (selectedTab) {
                DailyMissionTab.WORKOUT -> {
                    // 1. Workout Exercises
                    val trainingSubtitle = if (log.workoutReducedBy > 0) {
                        "$completedCoreCount / $requiredCore Core Target (${state.todayExercises.count { it.isCompleted }}/${state.todayExercises.size} Total)"
                    } else {
                        "${state.todayExercises.count { it.isCompleted }} / ${state.todayExercises.size} Completed"
                    }

                    SectionTitle(
                        icon = Icons.Rounded.FitnessCenter,
                        title = "PHYSICAL TRAINING",
                        subtitle = trainingSubtitle,
                        accent = accent
                    )

                    OutlinedButton(
                        onClick = onOpenCustomizeWorkout,
                        border = BorderStroke(1.dp, accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("customize_workout_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Customize workout",
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CUSTOMIZE WORKOUT",
                            style = MaterialTheme.typography.labelLarge,
                            color = accent
                        )
                    }

                    if (state.customWorkouts.any { it.applyFromDate.isNotBlank() }) {
                        Text(
                            text = "Custom workout change scheduled for tomorrow.",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldCoin
                        )
                    }

                    HoloPanel(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.todayExercises.forEach { exercise ->
                                ExerciseCheckRow(
                                    exercise = exercise,
                                    enabled = !isSubmitted,
                                    accent = accent,
                                    onToggle = { onToggleExercise(exercise.id) }
                                )
                            }
                        }
                    }
                }

                DailyMissionTab.HYDRATION -> {
                    // 2. Water Tracking
                    SectionTitle(
                        icon = Icons.Rounded.WaterDrop,
                        title = "HYDRATION TRACKER",
                        subtitle = "${String.format("%.2f", log.waterIntakeMl / 1000f)} L / ${String.format("%.2f", log.waterTargetMl / 1000f)} L",
                        accent = accent
                    )

            HoloPanel(
                modifier = Modifier.fillMaxWidth(),
                borderColor = ElectricBlue,
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "DAILY HYDRATION GOAL",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "${log.waterIntakeMl} ml / ${log.waterTargetMl} ml",
                            style = MaterialTheme.typography.titleLarge,
                            color = accent
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onAdjustWaterTarget(-250) },
                            enabled = !isSubmitted && log.waterTargetMl > RpgCalculations.MIN_WATER_TARGET_ML,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(PanelNavyElevated)
                                .testTag("decrease_water_target")
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease water target", tint = accent)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Target",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(
                            onClick = { onAdjustWaterTarget(250) },
                            enabled = !isSubmitted && log.waterTargetMl < RpgCalculations.MAX_WATER_TARGET_ML,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(PanelNavyElevated)
                                .testTag("increase_water_target")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase water target", tint = accent)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LinearProgressIndicator(
                    progress = { animatedWater },
                    color = if (log.waterIntakeMl >= log.waterTargetMl) EmeraldSuccess else accent,
                    trackColor = PanelNavyElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onAdjustWater(-250) },
                        enabled = !isSubmitted && log.waterIntakeMl > 0,
                        border = BorderStroke(1.dp, TextMuted),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("water_minus_250")
                    ) {
                        Text("-250 ml", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    }
                    HoloPrimaryButton(
                        text = "+250 ml",
                        onClick = { onAdjustWater(250) },
                        enabled = !isSubmitted,
                        accentColor = accent,
                        modifier = Modifier.weight(1f),
                        testTag = "water_plus_250"
                    )
                    HoloPrimaryButton(
                        text = "+500 ml",
                        onClick = { onAdjustWater(500) },
                        enabled = !isSubmitted,
                        accentColor = accent,
                        modifier = Modifier.weight(1f),
                        testTag = "water_plus_500"
                    )
                }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Sip comfortably throughout the day. Adjust your target (1.5 L – 4.5 L) to match your personal needs.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                }

                DailyMissionTab.HABITS -> {
                    DailyMissionHabitsTab(
                        state = state,
                        onUpdateHabit = onUpdateHabit,
                        onSaveHabit = onSaveHabit,
                        onArchiveHabit = onArchiveHabit,
                        onCompleteGoodHabit = onCompleteGoodHabit,
                        onRecordBadHabit = onRecordBadHabit,
                        onUpdateMarketRules = onUpdateMarketRules
                    )
                }
            }

            // 4. Submit Button
            if (isSubmitted) {
                HoloPanel(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = EmeraldSuccess,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Submitted",
                            tint = EmeraldSuccess,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "DAILY MISSION SUBMITTED",
                                style = MaterialTheme.typography.titleMedium,
                                color = EmeraldSuccess
                            )
                            Text(
                                text = "Earned +${log.dailyExpEarned} EXP & +${log.dailyCoinsEarned} SL Coins today.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else {
                HoloPrimaryButton(
                    text = "SUBMIT DAILY MISSION",
                    onClick = onRequestSubmit,
                    accentColor = accent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    testTag = "submit_daily_mission_button"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SectionTitle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    accent: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = title, style = MaterialTheme.typography.labelLarge, color = accent)
        }
        Text(text = subtitle, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
    }
}

@Composable
private fun ExerciseCheckRow(
    exercise: DailyExerciseEntity,
    enabled: Boolean,
    accent: Color,
    onToggle: () -> Unit
) {
    val border = if (exercise.isCompleted) EmeraldSuccess.copy(alpha = 0.7f) else HoloBorderDim
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (exercise.isCompleted) EmeraldSuccess.copy(alpha = 0.08f) else PanelNavyElevated)
            .border(1.dp, border, RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onToggle)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("exercise_row_${exercise.exerciseKey}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (exercise.isCompleted) EmeraldSuccess else TextPrimary
                )
                if (exercise.isExtra) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "EXTRA",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldCoin,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(GoldCoin.copy(alpha = 0.16f))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = exercise.details,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (exercise.isCompleted) "COMPLETED • +${exercise.expReward} EXP" else "PENDING • +${exercise.expReward} EXP",
                style = MaterialTheme.typography.labelSmall,
                color = if (exercise.isCompleted) EmeraldSuccess else TextMuted
            )
        }
        Checkbox(
            checked = exercise.isCompleted,
            onCheckedChange = { if (enabled) onToggle() },
            enabled = enabled,
            colors = CheckboxDefaults.colors(
                checkedColor = accent,
                uncheckedColor = accent.copy(alpha = 0.7f),
                checkmarkColor = ObsidianVoid
            ),
            modifier = Modifier.testTag("exercise_checkbox_${exercise.exerciseKey}")
        )
    }
}

