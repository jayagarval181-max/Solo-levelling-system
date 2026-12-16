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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.DailyExerciseEntity
import com.example.domain.RpgCalculations
import com.example.ui.HunterSystemUiState
import com.example.ui.components.HoloPanel
import com.example.ui.components.HoloPrimaryButton
import com.example.ui.components.SystemHeaderBar
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.HoloBorder
import com.example.ui.theme.HoloBorderDim
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PanelNavyElevated
import com.example.ui.theme.PenaltyCrimson
import com.example.ui.theme.SystemCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber
import com.example.util.DateUtils

@Composable
fun DailyMissionScreen(
    state: HunterSystemUiState,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleExercise: (String) -> Unit,
    onAdjustWater: (Int) -> Unit,
    onAdjustWaterTarget: (Int) -> Unit,
    onUpdateHabit: (String, String) -> Unit,
    onRequestSubmit: () -> Unit
) {
    val log = state.todayLog
    val isSubmitted = log.isSubmitted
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
                borderColor = if (isSubmitted) EmeraldSuccess else HoloBorder,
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
                            color = SystemCyan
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
            }

            // 1. Workout Exercises
            SectionTitle(
                icon = Icons.Rounded.FitnessCenter,
                title = "PHYSICAL TRAINING",
                subtitle = "${state.todayExercises.count { it.isCompleted }} / ${state.todayExercises.size} Completed"
            )

            HoloPanel(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.todayExercises.forEach { exercise ->
                        ExerciseCheckRow(
                            exercise = exercise,
                            enabled = !isSubmitted,
                            onToggle = { onToggleExercise(exercise.id) }
                        )
                    }
                }
            }

            // 2. Water Tracking
            SectionTitle(
                icon = Icons.Rounded.WaterDrop,
                title = "HYDRATION TRACKER",
                subtitle = "${String.format("%.2f", log.waterIntakeMl / 1000f)} L / ${String.format("%.2f", log.waterTargetMl / 1000f)} L"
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
                            color = SystemCyan
                        )
                    }
                    // Safe target adjuster
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onAdjustWaterTarget(-250) },
                            enabled = !isSubmitted && log.waterTargetMl > RpgCalculations.MIN_WATER_TARGET_ML,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(PanelNavyElevated)
                                .testTag("decrease_water_target")
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease water target", tint = SystemCyan)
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
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(PanelNavyElevated)
                                .testTag("increase_water_target")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase water target", tint = SystemCyan)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LinearProgressIndicator(
                    progress = { animatedWater },
                    color = if (log.waterIntakeMl >= log.waterTargetMl) EmeraldSuccess else SystemCyan,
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
                        modifier = Modifier.weight(1f),
                        testTag = "water_plus_250"
                    )
                    HoloPrimaryButton(
                        text = "+500 ml",
                        onClick = { onAdjustWater(500) },
                        enabled = !isSubmitted,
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

            // 3. Habit Tracking
            SectionTitle(
                icon = Icons.Rounded.Psychology,
                title = "DAILY HABIT CHECK",
                subtitle = if (log.habitStatus == "UNRECORDED") "Pending" else log.habitStatus
            )

            HoloPanel(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp)
            ) {
                Text(
                    text = "How did your day and personal habits go?",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HabitOptionChip(
                        label = "GOOD",
                        selected = log.habitStatus == "GOOD",
                        accent = EmeraldSuccess,
                        enabled = !isSubmitted,
                        onClick = { onUpdateHabit("GOOD", log.habitNote) },
                        modifier = Modifier.weight(1f),
                        testTag = "habit_good_chip"
                    )
                    HabitOptionChip(
                        label = "MIXED",
                        selected = log.habitStatus == "MIXED",
                        accent = WarningAmber,
                        enabled = !isSubmitted,
                        onClick = { onUpdateHabit("MIXED", log.habitNote) },
                        modifier = Modifier.weight(1f),
                        testTag = "habit_mixed_chip"
                    )
                    HabitOptionChip(
                        label = "MISSED",
                        selected = log.habitStatus == "MISSED",
                        accent = PenaltyCrimson,
                        enabled = !isSubmitted,
                        onClick = { onUpdateHabit("MISSED", log.habitNote) },
                        modifier = Modifier.weight(1f),
                        testTag = "habit_missed_chip"
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = log.habitNote,
                    onValueChange = { if (!isSubmitted) onUpdateHabit(log.habitStatus, it.take(140)) },
                    enabled = !isSubmitted,
                    label = { Text("Optional reflection note") },
                    placeholder = { Text("E.g., Slept well, focused work session, low sugar") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SystemCyan,
                        unfocusedBorderColor = HoloBorderDim,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        disabledTextColor = TextSecondary,
                        focusedLabelColor = SystemCyan,
                        unfocusedLabelColor = TextSecondary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("habit_note_input")
                )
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
                    accentColor = SystemCyan,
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
    subtitle: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = SystemCyan, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = title, style = MaterialTheme.typography.labelLarge, color = SystemCyan)
        }
        Text(text = subtitle, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
    }
}

@Composable
private fun ExerciseCheckRow(
    exercise: DailyExerciseEntity,
    enabled: Boolean,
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
                checkedColor = SystemCyan,
                uncheckedColor = SystemCyan.copy(alpha = 0.7f),
                checkmarkColor = ObsidianVoid
            ),
            modifier = Modifier.testTag("exercise_checkbox_${exercise.exerciseKey}")
        )
    }
}

@Composable
private fun HabitOptionChip(
    label: String,
    selected: Boolean,
    accent: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) accent.copy(alpha = 0.2f) else PanelNavyElevated)
            .border(1.2.dp, if (selected) accent else HoloBorderDim, RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 10.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) accent else TextSecondary
        )
    }
}
