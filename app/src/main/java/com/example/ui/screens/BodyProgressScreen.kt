package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import com.example.data.local.BodyPartStateEntity
import com.example.domain.BodyProgressCalculations
import com.example.domain.BodyRegion
import com.example.domain.BodyViewSide
import com.example.ui.HunterSystemUiState
import com.example.ui.components.DailyChartPoint
import com.example.ui.components.HoloPanel
import com.example.ui.components.InteractiveBodyMapPanel
import com.example.ui.components.SystemHeaderBar
import com.example.ui.theme.LocalSystemAccent
import com.example.ui.theme.PenaltyCrimson
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.DateUtils

@Composable
fun BodyProgressScreen(
    state: HunterSystemUiState,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onSelectRegion: (BodyRegion) -> Unit,
    onToggleViewSide: (BodyViewSide) -> Unit,
    onUpdateMapping: (String, Set<BodyRegion>) -> Unit,
    onClaimMilestone: (Int) -> Unit,
    onDismissError: () -> Unit
) {
    val accent = LocalSystemAccent.current
    var showMappingEditor by remember { mutableStateOf(false) }

    val statesByRegion = remember(state.bodyPartStates) {
        state.bodyPartStates.associateBy { it.regionCode }
    }
    val selectedState = statesByRegion[state.selectedBodyRegion.code]
        ?: BodyPartStateEntity(regionCode = state.selectedBodyRegion.code)

    val mappedForSelected = remember(state.workoutMappings, state.selectedBodyRegion) {
        state.workoutMappings.filter { mapping ->
            state.selectedBodyRegion in BodyProgressCalculations.decodeRegions(mapping.mappedRegionsCsv)
        }
    }

    val eventsForSelected = remember(state.bodyProgressEvents, state.selectedBodyRegion) {
        state.bodyProgressEvents.filter { it.regionCode == state.selectedBodyRegion.code }
    }

    val activeProtectionLabel = when {
        state.todayLog.isRecoveryDay -> "Recovery Day Active — No missed-workout deductions today"
        state.todayLog.isPenaltyProtected -> "One Day No Penalty Shield Active today"
        state.todayLog.isWorkoutProtected -> "Workout Protection Active today"
        state.todayLog.workoutReducedBy > 0 -> "Workout Reduction Pass Active today (-${state.todayLog.workoutReducedBy} core target)"
        else -> ""
    }

    val todayMs = remember(state.todayDateKey) { System.currentTimeMillis() }
    val snapshotMap = remember(state.body30DaySnapshots) {
        state.body30DaySnapshots.associateBy { it.date }
    }
    val chartPoints = remember(state.body30DaySnapshots, state.selectedBodyRegion, state.todayDateKey) {
        // Chronological order: 29 days ago -> today
        (29 downTo 0).map { daysAgo ->
            val key = DateUtils.daysAgoKey(daysAgo, todayMs)
            val snap = snapshotMap[key]
            val score = snap?.let {
                BodyProgressCalculations.parseDailyScores(it.regionScoresCsv)[state.selectedBodyRegion.code]
            }
            val label = DateUtils.formatDisplayDate(key).substringBefore(",")
            DailyChartPoint(dateKey = key, shortLabel = label, score = score)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SystemHeaderBar(
            title = "BODY PROGRESS",
            slCoins = state.profile.slCoins,
            soundEnabled = state.profile.soundEnabled,
            onBack = onBack,
            onToggleSound = onToggleSound
        )

        if (!state.isLoaded) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = accent, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Synchronizing Body Progress...", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
            return
        }

        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            val isWide = maxWidth >= 820.dp

            Column(
                modifier = Modifier
                    .widthIn(max = if (isWide) 1080.dp else 760.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                state.bodyProgressError?.let { errorMsg ->
                    HoloPanel(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = PenaltyCrimson,
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.Warning, contentDescription = "Error", tint = PenaltyCrimson, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = errorMsg, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                            }
                            OutlinedButton(
                                onClick = onDismissError,
                                border = BorderStroke(1.dp, PenaltyCrimson)
                            ) {
                                Text("DISMISS", style = MaterialTheme.typography.labelSmall, color = PenaltyCrimson)
                            }
                        }
                    }
                }

                if (isWide) {
                    // Responsive Desktop / Tablet two-column layout
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        InteractiveBodyMapPanel(
                            viewSide = state.bodyViewSide,
                            selectedRegion = state.selectedBodyRegion,
                            statesByRegion = statesByRegion,
                            onToggleViewSide = onToggleViewSide,
                            onSelectRegion = onSelectRegion,
                            modifier = Modifier.weight(0.95f)
                        )
                        Column(
                            modifier = Modifier.weight(1.05f),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            SelectedBodyPartDashboardPanel(
                                region = state.selectedBodyRegion,
                                state = selectedState,
                                mappedExercises = mappedForSelected,
                                regionEvents = eventsForSelected,
                                chartPoints = chartPoints,
                                activeDailyProtectionLabel = activeProtectionLabel,
                                onOpenMappingEditor = { showMappingEditor = true }
                            )
                        }
                    }
                } else {
                    // Mobile vertical stack layout
                    InteractiveBodyMapPanel(
                        viewSide = state.bodyViewSide,
                        selectedRegion = state.selectedBodyRegion,
                        statesByRegion = statesByRegion,
                        onToggleViewSide = onToggleViewSide,
                        onSelectRegion = onSelectRegion
                    )
                    SelectedBodyPartDashboardPanel(
                        region = state.selectedBodyRegion,
                        state = selectedState,
                        mappedExercises = mappedForSelected,
                        regionEvents = eventsForSelected,
                        chartPoints = chartPoints,
                        activeDailyProtectionLabel = activeProtectionLabel,
                        onOpenMappingEditor = { showMappingEditor = true }
                    )
                }

                OverallHunterProgressPanel(
                    totalPoints = state.overallHunterPoints,
                    events = state.overallProgressEvents,
                    todayKey = state.todayDateKey
                )

                BodyMilestonesPanel(
                    totalOverallPoints = state.overallHunterPoints,
                    milestones = state.bodyMilestones,
                    onClaimMilestone = onClaimMilestone
                )

                BodyProgress30DayHistoryPanel(
                    selectedRegion = state.selectedBodyRegion,
                    snapshots = state.body30DaySnapshots,
                    chartPoints = chartPoints,
                    todayMs = todayMs
                )

                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }

    if (showMappingEditor) {
        WorkoutMappingEditorDialog(
            mappings = state.workoutMappings,
            onSaveMapping = onUpdateMapping,
            onDismiss = { showMappingEditor = false }
        )
    }
}
