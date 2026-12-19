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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TrendingUp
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.local.BodyDailySnapshotEntity
import com.example.data.local.BodyMilestoneEntity
import com.example.data.local.BodyPartStateEntity
import com.example.data.local.BodyProgressEventEntity
import com.example.data.local.OverallProgressEventEntity
import com.example.data.local.WorkoutRegionMappingEntity
import com.example.domain.BodyProgressCalculations
import com.example.domain.BodyRegion
import com.example.domain.OverallProgressCategory
import com.example.ui.components.BodyScoreTrendChart
import com.example.ui.components.DailyChartPoint
import com.example.ui.components.HoloPanel
import com.example.ui.components.HoloPrimaryButton
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.HoloBorderDim
import com.example.ui.theme.LocalSystemAccent
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PanelNavyElevated
import com.example.ui.theme.PenaltyCrimson
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.DateUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SelectedBodyPartDashboardPanel(
    region: BodyRegion,
    state: BodyPartStateEntity,
    mappedExercises: List<WorkoutRegionMappingEntity>,
    regionEvents: List<BodyProgressEventEntity>,
    chartPoints: List<DailyChartPoint>,
    activeDailyProtectionLabel: String,
    onOpenMappingEditor: () -> Unit
) {
    val accent = LocalSystemAccent.current
    val scoreFraction by animateFloatAsState(
        targetValue = (state.currentScore / 100f).coerceIn(0f, 1f),
        animationSpec = tween(450),
        label = "body_part_score_bar"
    )

    val deltaText = when {
        !state.hasHistory || state.previousScore < 0 -> "No previous data"
        state.lastScoreDelta > 0 -> "+${state.lastScoreDelta} pts"
        state.lastScoreDelta < 0 -> "${state.lastScoreDelta} pts"
        else -> "0 pts (No change)"
    }
    val deltaColor = when {
        !state.hasHistory || state.previousScore < 0 -> TextMuted
        state.lastScoreDelta > 0 -> EmeraldSuccess
        state.lastScoreDelta < 0 -> PenaltyCrimson
        else -> TextMuted
    }
    val prevText = if (!state.hasHistory || state.previousScore < 0) {
        "No previous data"
    } else {
        "${state.previousScore} / 100"
    }

    HoloPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = accent.copy(alpha = 0.65f),
        contentPadding = PaddingValues(16.dp),
        testTag = "body_part_dashboard_${region.code}"
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "BODY-PART PROGRESS • ${region.displayName.uppercase()}",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent
                )
                Text(
                    text = region.roleSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "${state.currentScore} / 100",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                modifier = Modifier.testTag("selected_region_score")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        LinearProgressIndicator(
            progress = { scoreFraction },
            color = accent,
            trackColor = PanelNavyElevated,
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(6.dp))
        )

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Game activity indicator only • Period: Rolling 30-Day Window" +
                if (state.lastUpdatedDate.isNotBlank()) " • Last update: ${DateUtils.formatDisplayDate(state.lastUpdatedDate)}" else "",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Previous / Current / Change Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(PanelNavyElevated)
                .border(1.dp, HoloBorderDim, RoundedCornerShape(10.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MetricCell(label = "Previous", value = prevText, valueColor = TextSecondary)
            MetricCell(label = "Current", value = "${state.currentScore} / 100", valueColor = TextPrimary)
            MetricCell(label = "Change", value = deltaText, valueColor = deltaColor)
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Completed / Missed / EXP Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(PanelNavyElevated)
                .border(1.dp, HoloBorderDim, RoundedCornerShape(10.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MetricCell(label = "Completed", value = "${state.completedWorkoutsCount} workouts", valueColor = EmeraldSuccess)
            MetricCell(
                label = "Missed Core",
                value = "${state.missedWorkoutsCount}",
                valueColor = if (state.missedWorkoutsCount > 0) PenaltyCrimson else TextSecondary
            )
            MetricCell(label = "Relevant EXP", value = "+${state.totalExpFromWorkouts}", valueColor = GoldCoin)
        }

        val effProtection = activeDailyProtectionLabel.ifBlank { state.lastProtectionNote }
        if (effProtection.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(EmeraldSuccess.copy(alpha = 0.12f))
                    .border(1.dp, EmeraldSuccess.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Shield, contentDescription = "Protection active", tint = EmeraldSuccess, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = effProtection, style = MaterialTheme.typography.bodySmall, color = EmeraldSuccess)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Mapped Exercises & Edit Mappings Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "MAPPED EXERCISES (${mappedExercises.size})",
                style = MaterialTheme.typography.labelMedium,
                color = accent
            )
            OutlinedButton(
                onClick = onOpenMappingEditor,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
                    .testTag("edit_mappings_button")
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("EDIT MAPPINGS", style = MaterialTheme.typography.labelSmall, color = accent)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        if (mappedExercises.isEmpty()) {
            Text(
                text = "No exercises are currently mapped to ${region.displayName}. Tap Edit Mappings to assign exercises.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                mappedExercises.forEach { mapping ->
                    Text(
                        text = mapping.exerciseName,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (mapping.isExtra) GoldCoin else TextPrimary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(PanelNavyElevated)
                            .border(1.dp, HoloBorderDim, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "${region.displayName.uppercase()} SCORE GRAPH (UP TO 30 DAYS)",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))
        BodyScoreTrendChart(
            points = chartPoints,
            lineColor = accent,
            emptyMessage = "No chart history yet for ${region.displayName}. Complete or submit mapped Daily Missions to record points."
        )

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "RECENT ${region.displayName.uppercase()} ACTIVITY",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))
        if (regionEvents.isEmpty()) {
            Text(
                text = "No activity events recorded yet for ${region.displayName}.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                regionEvents.take(6).forEach { ev ->
                    val evColor = when {
                        ev.scoreDelta > 0 -> EmeraldSuccess
                        ev.scoreDelta < 0 -> PenaltyCrimson
                        else -> TextMuted
                    }
                    val deltaSign = if (ev.scoreDelta > 0) "+${ev.scoreDelta}" else "${ev.scoreDelta}"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(PanelNavyElevated)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = ev.reason, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                            Text(
                                text = DateUtils.formatDisplayDate(ev.date) +
                                    if (ev.expEarned > 0) " • +${ev.expEarned} EXP" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        Text(
                            text = "$deltaSign pts",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = evColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OverallHunterProgressPanel(
    totalPoints: Int,
    events: List<OverallProgressEventEntity>,
    todayKey: String
) {
    val accent = LocalSystemAccent.current
    val nextMilestone = BodyProgressCalculations.nextMilestoneTarget(totalPoints)
    val prevMilestoneFloor = if (nextMilestone <= BodyProgressCalculations.FIRST_MILESTONE) 0 else nextMilestone - BodyProgressCalculations.MILESTONE_STEP
    val progressIntoBand = ((totalPoints - prevMilestoneFloor).toFloat() / (nextMilestone - prevMilestoneFloor).coerceAtLeast(1).toFloat())
        .coerceIn(0f, 1f)
    val animatedMeter by animateFloatAsState(
        targetValue = progressIntoBand,
        animationSpec = tween(550),
        label = "overall_meter"
    )

    val todayGained = events.filter { it.date == todayKey }.sumOf { it.points }
    val workoutTotal = events.filter { it.category == OverallProgressCategory.WORKOUT.code }.sumOf { it.points }
    val hydrationTotal = events.filter { it.category == OverallProgressCategory.HYDRATION.code }.sumOf { it.points }
    val habitTotal = events.filter { it.category == OverallProgressCategory.HABITS.code }.sumOf { it.points }
    val questTotal = events.filter { it.category == OverallProgressCategory.MISSIONS.code }.sumOf { it.points }

    HoloPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = GoldCoin.copy(alpha = 0.72f),
        contentPadding = PaddingValues(16.dp),
        testTag = "overall_hunter_progress_panel"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "OVERALL HUNTER PROGRESS",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldCoin
                    )
                    Text(
                        text = "Unbounded 1–1000+ scale • Separate from 0–100 region scores",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = "$totalPoints / $nextMilestone",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                modifier = Modifier.testTag("overall_progress_total_text")
            )
            Text(
                text = if (todayGained > 0) "+$todayGained today" else "Next Milestone: $nextMilestone",
                style = MaterialTheme.typography.labelMedium,
                color = if (todayGained > 0) EmeraldSuccess else GoldCoin
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { animatedMeter },
            color = GoldCoin,
            trackColor = PanelNavyElevated,
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
        )

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "CATEGORY CONTRIBUTION BREAKDOWN",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(PanelNavyElevated)
                .border(1.dp, HoloBorderDim, RoundedCornerShape(10.dp))
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MetricCell("Workouts", "+$workoutTotal", accent)
            MetricCell("Hydration", "+$hydrationTotal", Color(0xFF38BDF8))
            MetricCell("Habits", "+$habitTotal", RoyalPurple)
            MetricCell("Quests", "+$questTotal", GoldCoin)
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "RECENT PROGRESS EVENTS",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))
        if (events.isEmpty()) {
            Text(
                text = "Complete Daily Mission exercises (+15), hit your hydration target (+30), or log habits (+15 to +35) to build Overall Hunter Progress.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                events.take(5).forEach { ev ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(PanelNavyElevated)
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = ev.title, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                            Text(
                                text = "${OverallProgressCategory.fromCode(ev.category).label} • ${DateUtils.formatDisplayDate(ev.date)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        Text(
                            text = "+${ev.points}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = EmeraldSuccess
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BodyProgress30DayHistoryPanel(
    selectedRegion: BodyRegion,
    snapshots: List<BodyDailySnapshotEntity>,
    chartPoints: List<DailyChartPoint>,
    todayMs: Long
) {
    val accent = LocalSystemAccent.current
    val snapshotMap = snapshots.associateBy { it.date }
    var showAllEmptyDays by remember { mutableStateOf(false) }

    HoloPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = accent.copy(alpha = 0.55f),
        contentPadding = PaddingValues(16.dp),
        testTag = "body_progress_30_day_history_panel"
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = "30-DAY BODY PROGRESS HISTORY",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent
                )
                Text(
                    text = if (snapshots.size < 30) {
                        "Collecting history: ${snapshots.size} / 30 days recorded (separate from 15-day log)"
                    } else {
                        "Full 30-day rolling archive active (separate from 15-day log)"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        BodyScoreTrendChart(
            points = chartPoints,
            lineColor = accent,
            emptyMessage = "Collecting daily Body Progress history. Recorded days will chart here without fabricating missing days."
        )

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "DAILY SNAPSHOTS (${selectedRegion.displayName.uppercase()})",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
            OutlinedButton(
                onClick = { showAllEmptyDays = !showAllEmptyDays },
                border = BorderStroke(1.dp, HoloBorderDim),
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
            ) {
                Text(
                    text = if (showAllEmptyDays) "RECORDED ONLY" else "SHOW 30 DAYS",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        val dayKeys = (0 until 30).map { DateUtils.daysAgoKey(it, todayMs) }
        val displayedKeys = if (showAllEmptyDays) {
            dayKeys
        } else {
            dayKeys.filter { snapshotMap.containsKey(it) }
        }

        if (displayedKeys.isEmpty()) {
            Text(
                text = "No daily Body Progress snapshots saved yet. Complete or submit a Daily Mission to record today's snapshot.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                displayedKeys.take(30).forEach { dateKey ->
                    val snap = snapshotMap[dateKey]
                    if (snap == null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(PanelNavyElevated.copy(alpha = 0.55f))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = DateUtils.formatDisplayDate(dateKey),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "No data",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    } else {
                        val dayScore = BodyProgressCalculations.parseDailyScores(snap.regionScoresCsv)[selectedRegion.code] ?: 0
                        val dayDelta = BodyProgressCalculations.parseDailyDeltas(snap.regionDeltasCsv)[selectedRegion.code] ?: 0
                        val deltaTxt = when {
                            dayDelta > 0 -> "+$dayDelta"
                            dayDelta < 0 -> "$dayDelta"
                            else -> "0"
                        }
                        val deltaClr = when {
                            dayDelta > 0 -> EmeraldSuccess
                            dayDelta < 0 -> PenaltyCrimson
                            else -> TextMuted
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(PanelNavyElevated)
                                .border(1.dp, HoloBorderDim, RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = DateUtils.formatDisplayDate(snap.date),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${selectedRegion.displayName}: $dayScore/100 ($deltaTxt)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = deltaClr
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Done: ${snap.completedRelevantWorkouts} • Missed: ${snap.missedRelevantWorkouts} • EXP: +${snap.expGained}" +
                                    if (snap.protectionSummary.isNotBlank()) " • ${snap.protectionSummary}" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BodyMilestonesPanel(
    totalOverallPoints: Int,
    milestones: List<BodyMilestoneEntity>,
    onClaimMilestone: (Int) -> Unit
) {
    val nextTarget = BodyProgressCalculations.nextMilestoneTarget(totalOverallPoints)
    val nextSpec = BodyProgressCalculations.milestoneRewardFor(nextTarget)

    HoloPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = GoldCoin.copy(alpha = 0.7f),
        contentPadding = PaddingValues(16.dp),
        testTag = "body_milestones_panel"
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "ACHIEVEMENT MILESTONES",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldCoin
                )
                Text(
                    text = "Permanent achievements at 1000, 1500, 2000+ (never reset on 30-day roll)",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Next upcoming milestone preview
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(PanelNavyElevated)
                .border(1.dp, GoldCoin.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "NEXT MILESTONE: $nextTarget PTS",
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldCoin
                )
                Text(
                    text = "Reward: ${nextSpec.rewardSummary}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )
            }
            Text(
                text = "${(nextTarget - totalOverallPoints).coerceAtLeast(0)} left",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (milestones.isEmpty()) {
            Text(
                text = "Reach 1,000 Overall Hunter Progress points to unlock your first permanent milestone achievement & reward chest.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                milestones.forEach { m ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(PanelNavyElevated)
                            .border(
                                1.dp,
                                if (m.isClaimed) EmeraldSuccess.copy(alpha = 0.55f) else GoldCoin,
                                RoundedCornerShape(10.dp)
                            )
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = m.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (m.isClaimed) EmeraldSuccess else GoldCoin
                            )
                            Text(
                                text = "Unlocked: ${DateUtils.formatDisplayDate(m.achievedDate)} • Reward: ${m.rewardDescription}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        if (m.isClaimed) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(EmeraldSuccess.copy(alpha = 0.16f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Claimed", tint = EmeraldSuccess, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("CLAIMED", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                            }
                        } else {
                            HoloPrimaryButton(
                                text = "CLAIM",
                                onClick = { onClaimMilestone(m.milestoneValue) },
                                accentColor = GoldCoin,
                                testTag = "claim_milestone_${m.milestoneValue}"
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkoutMappingEditorDialog(
    mappings: List<WorkoutRegionMappingEntity>,
    onSaveMapping: (String, Set<BodyRegion>) -> Unit,
    onDismiss: () -> Unit
) {
    val accent = LocalSystemAccent.current
    Dialog(onDismissRequest = onDismiss) {
        HoloPanel(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            borderColor = accent,
            backgroundColor = ObsidianVoid,
            contentPadding = PaddingValues(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoGraph, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WORKOUT-TO-BODY MAPPINGS", style = MaterialTheme.typography.titleMedium, color = accent)
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = TextSecondary)
                }
            }

            Text(
                text = "Tap body regions for each exercise. Changes apply going forward without rewriting past snapshots.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(mappings, key = { it.exerciseKey }) { mapping ->
                    val currentRegions = remember(mapping.mappedRegionsCsv) {
                        BodyProgressCalculations.decodeRegions(mapping.mappedRegionsCsv)
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(PanelNavyElevated)
                            .border(1.dp, HoloBorderDim, RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = mapping.exerciseName + if (mapping.isExtra) " (Extra)" else "",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            BodyRegion.ordered.forEach { region ->
                                val active = region in currentRegions
                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) accent.copy(alpha = 0.22f) else ObsidianVoid)
                                        .border(1.dp, if (active) accent else HoloBorderDim, RoundedCornerShape(8.dp))
                                        .clickable {
                                            val updated = if (active) currentRegions - region else currentRegions + region
                                            onSaveMapping(mapping.exerciseKey, updated)
                                        }
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = region.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (active) accent else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HoloPrimaryButton(
                text = "DONE",
                onClick = onDismiss,
                accentColor = accent,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun MetricCell(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Text(text = value, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = valueColor)
    }
}
