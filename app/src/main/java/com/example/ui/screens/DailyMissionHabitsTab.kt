package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.HabitEntity
import com.example.domain.HabitType
import com.example.domain.Phase2Rules
import com.example.ui.HunterSystemUiState
import com.example.ui.components.HoloPanel
import com.example.ui.components.HoloPrimaryButton
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.HoloBorderDim
import com.example.ui.theme.LocalSystemAccent
import com.example.ui.theme.PanelNavy
import com.example.ui.theme.PanelNavyElevated
import com.example.ui.theme.PenaltyCrimson
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber

@Composable
fun DailyMissionHabitsTab(
    state: HunterSystemUiState,
    onUpdateHabit: (String, String) -> Unit,
    onSaveHabit: (String?, String, String, HabitType, Int, Int, Int) -> Unit,
    onArchiveHabit: (String) -> Unit,
    onCompleteGoodHabit: (String, String) -> Unit,
    onRecordBadHabit: (String, String) -> Unit,
    onUpdateMarketRules: (Int, Int, Int) -> Unit
) {
    val accent = LocalSystemAccent.current
    val log = state.todayLog
    val isSubmitted = log.isSubmitted
    val today = state.todayDateKey

    val goodHabits = remember(state.habits) {
        state.habits.filter { it.type == HabitType.GOOD.code }
    }
    val normalBadHabits = remember(state.habits) {
        state.habits.filter { it.type == HabitType.BAD_NORMAL.code }
    }
    val highBadHabits = remember(state.habits) {
        state.habits.filter { it.type == HabitType.BAD_HIGH.code }
    }
    val todayCompletedGoodIds = remember(state.habitOccurrences, today) {
        state.habitOccurrences
            .filter { it.date == today && it.habitType == HabitType.GOOD.code }
            .map { it.habitId }
            .toSet()
    }
    val totalNormalBad = remember(state.habitOccurrences) {
        state.habitOccurrences.count { it.habitType == HabitType.BAD_NORMAL.code }
    }
    val totalHighBad = remember(state.habitOccurrences) {
        state.habitOccurrences.count { it.habitType == HabitType.BAD_HIGH.code }
    }

    var habitDialogState by remember { mutableStateOf<Pair<HabitType, HabitEntity?>?>(null) }
    var recordBadHabitTarget by remember { mutableStateOf<HabitEntity?>(null) }
    var showMarketRulesDialog by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Overview & Market Impact Card
        HoloPanel(
            modifier = Modifier.fillMaxWidth(),
            borderColor = if (state.marketPriceState.currentIncreasePercent > 0) WarningAmber else accent.copy(alpha = 0.6f),
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Psychology, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("HABIT & MARKET STATUS", style = MaterialTheme.typography.labelLarge, color = accent)
                }
                IconButton(
                    onClick = { showMarketRulesDialog = true },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("market_rules_settings_button")
                ) {
                    Icon(Icons.Rounded.Settings, contentDescription = "Market price rules", tint = GoldCoin)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HabitKpiTile("Good Today", "${todayCompletedGoodIds.size}/${goodHabits.size}", EmeraldSuccess, Modifier.weight(1f))
                HabitKpiTile("Normal Bad", "$totalNormalBad", WarningAmber, Modifier.weight(1f))
                HabitKpiTile("High Bad", "$totalHighBad", PenaltyCrimson, Modifier.weight(1f))
                HabitKpiTile("Market +%", "+${state.marketPriceState.currentIncreasePercent}%", GoldCoin, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "24h Market Rate: +${state.marketPriceState.normalBadHabitRatePercent}% Normal / +${state.marketPriceState.highBadHabitRatePercent}% High (max +${state.marketPriceState.maxCapPercent}% cap). High Bad Habits also trigger a ${Phase2Rules.STORE_LOCK_HOURS_PER_HIGH_BAD}h Store Lock.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            if (state.marketPriceState.lastReason.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = state.marketPriceState.lastReason,
                    style = MaterialTheme.typography.labelSmall,
                    color = WarningAmber
                )
            }
        }

        // Daily Reflection Status (preserved from V1/V2)
        HoloPanel(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
            Text(
                text = "Daily Mission Habit Summary: ${if (log.habitStatus == "UNRECORDED") "Pending" else log.habitStatus}",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickHabitChip("GOOD", log.habitStatus == "GOOD" || log.habitStatus == "COMPLETED", EmeraldSuccess, !isSubmitted, { onUpdateHabit("GOOD", log.habitNote) }, Modifier.weight(1f), "habit_good_chip")
                QuickHabitChip("MIXED", log.habitStatus == "MIXED", WarningAmber, !isSubmitted, { onUpdateHabit("MIXED", log.habitNote) }, Modifier.weight(1f), "habit_mixed_chip")
                QuickHabitChip("MISSED", log.habitStatus == "MISSED", PenaltyCrimson, !isSubmitted, { onUpdateHabit("MISSED", log.habitNote) }, Modifier.weight(1f), "habit_missed_chip")
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = log.habitNote,
                onValueChange = { if (!isSubmitted) onUpdateHabit(log.habitStatus, it.take(140)) },
                enabled = !isSubmitted,
                label = { Text("Optional reflection note") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent,
                    unfocusedBorderColor = HoloBorderDim,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    disabledTextColor = TextSecondary,
                    focusedLabelColor = accent,
                    unfocusedLabelColor = TextSecondary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("habit_note_input")
            )
        }

        // GOOD HABITS SECTION
        HabitSectionHeader(
            title = "GOOD HABITS",
            accent = EmeraldSuccess,
            onAdd = { habitDialogState = HabitType.GOOD to null },
            addTag = "add_good_habit_button"
        )
        goodHabits.forEach { habit ->
            val completedToday = habit.habitId in todayCompletedGoodIds
            val streakCount = state.habitOccurrences
                .filter { it.habitId == habit.habitId && it.habitType == HabitType.GOOD.code }
                .map { it.date }
                .distinct()
                .size
            GoodHabitCard(
                habit = habit,
                completedToday = completedToday,
                streakDays = streakCount,
                onComplete = { onCompleteGoodHabit(habit.habitId, "") },
                onEdit = { habitDialogState = HabitType.GOOD to habit },
                onArchive = { onArchiveHabit(habit.habitId) }
            )
        }

        // NORMAL BAD HABITS SECTION
        HabitSectionHeader(
            title = "NORMAL BAD HABITS (+${state.marketPriceState.normalBadHabitRatePercent}% / 24h)",
            accent = WarningAmber,
            onAdd = { habitDialogState = HabitType.BAD_NORMAL to null },
            addTag = "add_normal_bad_habit_button"
        )
        normalBadHabits.forEach { habit ->
            val count = state.habitOccurrences.count { it.habitId == habit.habitId }
            BadHabitCard(
                habit = habit,
                totalCount = count,
                accent = WarningAmber,
                onRecord = { recordBadHabitTarget = habit },
                onEdit = { habitDialogState = HabitType.BAD_NORMAL to habit },
                onArchive = { onArchiveHabit(habit.habitId) }
            )
        }

        // HIGH BAD HABITS SECTION
        HabitSectionHeader(
            title = "HIGH BAD HABITS (+${state.marketPriceState.highBadHabitRatePercent}% / ${Phase2Rules.STORE_LOCK_HOURS_PER_HIGH_BAD}h Lock)",
            accent = PenaltyCrimson,
            onAdd = { habitDialogState = HabitType.BAD_HIGH to null },
            addTag = "add_high_bad_habit_button"
        )
        highBadHabits.forEach { habit ->
            val count = state.habitOccurrences.count { it.habitId == habit.habitId }
            BadHabitCard(
                habit = habit,
                totalCount = count,
                accent = PenaltyCrimson,
                onRecord = { recordBadHabitTarget = habit },
                onEdit = { habitDialogState = HabitType.BAD_HIGH to habit },
                onArchive = { onArchiveHabit(habit.habitId) }
            )
        }

        // Recent Habit History
        if (state.habitOccurrences.isNotEmpty()) {
            HoloPanel(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.History, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("RECENT HABIT HISTORY", style = MaterialTheme.typography.labelLarge, color = accent)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.habitOccurrences.take(8).forEach { occ ->
                        val color = when (HabitType.fromCode(occ.habitType)) {
                            HabitType.GOOD -> EmeraldSuccess
                            HabitType.BAD_NORMAL -> WarningAmber
                            HabitType.BAD_HIGH -> PenaltyCrimson
                        }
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
                                Text(occ.habitTitle, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                Text(
                                    text = "${occ.date} • ${HabitType.fromCode(occ.habitType).label}" +
                                        if (occ.note.isNotBlank()) " — ${occ.note}" else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                            Text(
                                text = if (occ.scoreDelta >= 0) "+${occ.scoreDelta}" else "${occ.scoreDelta}",
                                style = MaterialTheme.typography.labelLarge,
                                color = color
                            )
                        }
                    }
                }
            }
        }

        // Market Price 24h Adjustment Log
        if (state.marketPriceHistory.isNotEmpty()) {
            HoloPanel(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("24H MARKET PRICE HISTORY", style = MaterialTheme.typography.labelLarge, color = GoldCoin)
                }
                Spacer(modifier = Modifier.height(8.dp))
                state.marketPriceHistory.take(6).forEach { entry ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(PanelNavyElevated)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "${entry.periodKey}: ${entry.previousPercent}% → ${entry.newPercent}% (+${entry.deltaPercent}%)",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldCoin
                        )
                        Text(entry.reason, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        }
    }

    habitDialogState?.let { (type, existing) ->
        AddEditHabitDialog(
            initialType = type,
            existing = existing,
            onDismiss = { habitDialogState = null },
            onSave = { title, desc, selectedType, score, exp, penalty ->
                onSaveHabit(existing?.habitId, title, desc, selectedType, score, exp, penalty)
                habitDialogState = null
            }
        )
    }

    recordBadHabitTarget?.let { habit ->
        RecordBadHabitConfirmDialog(
            habit = habit,
            isProtected = log.isRecoveryDay || log.isPenaltyProtected,
            onDismiss = { recordBadHabitTarget = null },
            onConfirm = { note ->
                onRecordBadHabit(habit.habitId, note)
                recordBadHabitTarget = null
            }
        )
    }

    if (showMarketRulesDialog) {
        MarketRulesDialog(
            normalRate = state.marketPriceState.normalBadHabitRatePercent,
            highRate = state.marketPriceState.highBadHabitRatePercent,
            maxCap = state.marketPriceState.maxCapPercent,
            onDismiss = { showMarketRulesDialog = false },
            onSave = { normal, high, cap ->
                onUpdateMarketRules(normal, high, cap)
                showMarketRulesDialog = false
            }
        )
    }
}

@Composable
private fun HabitKpiTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(PanelNavyElevated)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.titleSmall, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

@Composable
private fun HabitSectionHeader(
    title: String,
    accent: Color,
    onAdd: () -> Unit,
    addTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = accent, modifier = Modifier.weight(1f))
        OutlinedButton(
            onClick = onAdd,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.7f)),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .testTag(addTag)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("ADD", color = accent, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun GoodHabitCard(
    habit: HabitEntity,
    completedToday: Boolean,
    streakDays: Int,
    onComplete: () -> Unit,
    onEdit: () -> Unit,
    onArchive: () -> Unit
) {
    HoloPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = if (completedToday) EmeraldSuccess else HoloBorderDim,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(habit.title, style = MaterialTheme.typography.titleSmall, color = if (completedToday) EmeraldSuccess else TextPrimary)
                if (habit.description.isNotBlank()) {
                    Text(habit.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "+${habit.scoreImpact} Growth • +${habit.expReward} EXP • $streakDays day(s) logged",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldSuccess
                )
            }
            IconButton(onClick = onEdit, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Rounded.Edit, contentDescription = "Edit habit", tint = TextSecondary)
            }
            IconButton(onClick = onArchive, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove habit", tint = TextMuted)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        HoloPrimaryButton(
            text = if (completedToday) "COMPLETED TODAY" else "MARK COMPLETED",
            onClick = onComplete,
            enabled = !completedToday,
            accentColor = EmeraldSuccess,
            modifier = Modifier.fillMaxWidth(),
            testTag = "complete_good_habit_${habit.habitId}"
        )
    }
}

@Composable
private fun BadHabitCard(
    habit: HabitEntity,
    totalCount: Int,
    accent: Color,
    onRecord: () -> Unit,
    onEdit: () -> Unit,
    onArchive: () -> Unit
) {
    HoloPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = accent.copy(alpha = 0.7f),
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (habit.type == HabitType.BAD_HIGH.code) Icons.Rounded.ReportProblem else Icons.Rounded.Warning,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(habit.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                if (habit.description.isNotBlank()) {
                    Text(habit.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Spacer(modifier = Modifier.height(3.dp))
                val impactLine = if (habit.type == HabitType.BAD_HIGH.code) {
                    "-${habit.scoreImpact} Growth • -${Phase2Rules.DEFAULT_HIGH_BAD_EXP_DEDUCTION} EXP • ${Phase2Rules.STORE_LOCK_HOURS_PER_HIGH_BAD}h Store Lock • Logged $totalCount×"
                } else {
                    "-${habit.scoreImpact} Growth • Activity Penalty • Logged $totalCount×"
                }
                Text(impactLine, style = MaterialTheme.typography.labelSmall, color = accent)
            }
            IconButton(onClick = onEdit, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Rounded.Edit, contentDescription = "Edit bad habit", tint = TextSecondary)
            }
            IconButton(onClick = onArchive, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove bad habit", tint = TextMuted)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = onRecord,
            border = BorderStroke(1.dp, accent),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .testTag("record_bad_habit_${habit.habitId}")
        ) {
            Text("RECORD OCCURRENCE", color = accent, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun QuickHabitChip(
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
        Text(label, style = MaterialTheme.typography.labelLarge, color = if (selected) accent else TextSecondary)
    }
}

@Composable
private fun AddEditHabitDialog(
    initialType: HabitType,
    existing: HabitEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, HabitType, Int, Int, Int) -> Unit
) {
    val accent = LocalSystemAccent.current
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var description by remember { mutableStateOf(existing?.description ?: "") }
    var selectedType by remember { mutableStateOf(existing?.let { HabitType.fromCode(it.type) } ?: initialType) }
    var scoreText by remember { mutableStateOf((existing?.scoreImpact ?: if (initialType == HabitType.BAD_HIGH) 25 else 10).toString()) }
    var expText by remember { mutableStateOf((existing?.expReward ?: if (initialType == HabitType.GOOD) 12 else 0).toString()) }
    var penaltyText by remember { mutableStateOf((existing?.penaltyPoints ?: if (initialType == HabitType.BAD_HIGH) 25 else if (initialType == HabitType.BAD_NORMAL) 10 else 0).toString()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelNavy,
        title = { Text(if (existing == null) "Add Habit" else "Edit Habit", color = accent) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HabitType.entries.forEach { t ->
                        val active = selectedType == t
                        val chipColor = when (t) {
                            HabitType.GOOD -> EmeraldSuccess
                            HabitType.BAD_NORMAL -> WarningAmber
                            HabitType.BAD_HIGH -> PenaltyCrimson
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) chipColor.copy(alpha = 0.2f) else PanelNavyElevated)
                                .border(1.dp, if (active) chipColor else HoloBorderDim, RoundedCornerShape(8.dp))
                                .clickable { selectedType = t }
                                .padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when (t) {
                                    HabitType.GOOD -> "Good"
                                    HabitType.BAD_NORMAL -> "Normal"
                                    HabitType.BAD_HIGH -> "High"
                                },
                                color = if (active) chipColor else TextSecondary,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(50); errorMsg = null },
                    label = { Text("Title") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accent, unfocusedBorderColor = HoloBorderDim, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(160) },
                    label = { Text("Description (optional)") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accent, unfocusedBorderColor = HoloBorderDim, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = scoreText,
                        onValueChange = { scoreText = it.filter(Char::isDigit).take(3) },
                        label = { Text("Score Impact") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accent, unfocusedBorderColor = HoloBorderDim, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                        modifier = Modifier.weight(1f)
                    )
                    if (selectedType == HabitType.GOOD) {
                        OutlinedTextField(
                            value = expText,
                            onValueChange = { expText = it.filter(Char::isDigit).take(3) },
                            label = { Text("EXP") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accent, unfocusedBorderColor = HoloBorderDim, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        OutlinedTextField(
                            value = penaltyText,
                            onValueChange = { penaltyText = it.filter(Char::isDigit).take(3) },
                            label = { Text("Penalty Pts") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accent, unfocusedBorderColor = HoloBorderDim, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                if (errorMsg != null) {
                    Text(errorMsg!!, color = PenaltyCrimson, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (title.isBlank()) {
                        errorMsg = "Title is required."
                    } else {
                        onSave(
                            title,
                            description,
                            selectedType,
                            scoreText.toIntOrNull() ?: 10,
                            expText.toIntOrNull() ?: 12,
                            penaltyText.toIntOrNull() ?: 10
                        )
                    }
                },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("SAVE", color = EmeraldSuccess)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)) {
                Text("CANCEL", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun RecordBadHabitConfirmDialog(
    habit: HabitEntity,
    isProtected: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var note by remember { mutableStateOf("") }
    val isHigh = habit.type == HabitType.BAD_HIGH.code
    val color = if (isHigh) PenaltyCrimson else WarningAmber

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelNavy,
        title = { Text("Record ${habit.title}?", color = color) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isProtected) {
                        "Your active protection shield will block deductions, and this event will be logged as Protected."
                    } else if (isHigh) {
                        "This applies a ${Phase2Rules.STORE_LOCK_HOURS_PER_HIGH_BAD}h Store Lock, -${habit.scoreImpact} Growth Score, -${Phase2Rules.DEFAULT_HIGH_BAD_EXP_DEDUCTION} EXP (safe floor 0), and Body/Activity penalties."
                    } else {
                        "This applies -${habit.scoreImpact} Growth Score and an Activity penalty. Market prices adjust on the 24-hour cycle."
                    },
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(140) },
                    label = { Text("Optional note") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = color, unfocusedBorderColor = HoloBorderDim, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(note) },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Text("CONFIRM", color = color)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)) {
                Text("CANCEL", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun MarketRulesDialog(
    normalRate: Int,
    highRate: Int,
    maxCap: Int,
    onDismiss: () -> Unit,
    onSave: (Int, Int, Int) -> Unit
) {
    val accent = LocalSystemAccent.current
    var normalText by remember { mutableStateOf(normalRate.toString()) }
    var highText by remember { mutableStateOf(highRate.toString()) }
    var capText by remember { mutableStateOf(maxCap.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelNavy,
        title = { Text("24h Market Price Rules", color = GoldCoin) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Adjust how Bad Habits affect Store prices every 24 hours. Past purchase history is never changed.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                OutlinedTextField(
                    value = normalText,
                    onValueChange = { normalText = it.filter(Char::isDigit).take(2) },
                    label = { Text("Normal Bad Habit +% (0-50)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accent, unfocusedBorderColor = HoloBorderDim, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = highText,
                    onValueChange = { highText = it.filter(Char::isDigit).take(2) },
                    label = { Text("High Bad Habit +% (0-50)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accent, unfocusedBorderColor = HoloBorderDim, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = capText,
                    onValueChange = { capText = it.filter(Char::isDigit).take(3) },
                    label = { Text("Maximum Increase Cap % (0-200)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accent, unfocusedBorderColor = HoloBorderDim, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        normalText.toIntOrNull() ?: normalRate,
                        highText.toIntOrNull() ?: highRate,
                        capText.toIntOrNull() ?: maxCap
                    )
                },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Text("SAVE RULES", color = GoldCoin)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)) {
                Text("CANCEL", color = TextSecondary)
            }
        }
    )
}
