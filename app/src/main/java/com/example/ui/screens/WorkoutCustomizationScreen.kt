package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Preview
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CustomWorkoutItemEntity
import com.example.domain.Phase2Rules
import com.example.domain.WorkoutCatalogEntry
import com.example.domain.WorkoutCategory
import com.example.ui.HunterSystemUiState
import com.example.ui.components.HoloPanel
import com.example.ui.components.HoloPrimaryButton
import com.example.ui.components.SystemHeaderBar
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.HoloBorderDim
import com.example.ui.theme.LocalSystemAccent
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PanelNavy
import com.example.ui.theme.PanelNavyElevated
import com.example.ui.theme.PenaltyCrimson
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber

@Composable
fun WorkoutCustomizationScreen(
    state: HunterSystemUiState,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenShop: () -> Unit,
    onSaveWorkout: (List<CustomWorkoutItemEntity>, Boolean) -> Unit,
    onResetDefault: (Boolean) -> Unit
) {
    BackHandler(onBack = onBack)

    val accent = LocalSystemAccent.current
    val catalog = remember { Phase2Rules.fullWorkoutCatalog() }
    val unlockedKeys = remember(state.unlockedExtras) {
        state.unlockedExtras.map { it.exerciseKey }.toSet()
    }
    val todaySubmitted = state.todayLog.isSubmitted

    val draftSelection = remember { mutableStateMapOf<String, CustomWorkoutItemEntity>() }
    var initializedFromDb by remember { mutableStateOf(false) }

    LaunchedEffect(state.customWorkouts) {
        if (!initializedFromDb) {
            if (state.customWorkouts.isNotEmpty()) {
                draftSelection.clear()
                state.customWorkouts.filter { it.isActive }.forEach { item ->
                    draftSelection[item.exerciseKey] = item
                }
            } else {
                draftSelection.clear()
                Phase2Rules.defaultCustomWorkoutEntities().forEach { item ->
                    draftSelection[item.exerciseKey] = item
                }
            }
            initializedFromDb = true
        }
    }

    var selectedCategory by remember { mutableStateOf<WorkoutCategory?>(null) }
    var editingEntry by remember { mutableStateOf<CustomWorkoutItemEntity?>(null) }
    var showPreviewDialog by remember { mutableStateOf(false) }
    var showApplyTimingDialog by remember { mutableStateOf(false) }
    var pendingResetAction by remember { mutableStateOf(false) }

    val visibleCatalog = remember(selectedCategory, catalog) {
        if (selectedCategory == null) catalog else catalog.filter { it.category == selectedCategory }
    }
    val orderedSelected = remember(draftSelection.values.toList()) {
        draftSelection.values.sortedWith(compareBy({ it.sortOrder }, { it.name }))
    }

    val pendingTomorrow = remember(state.customWorkouts) {
        state.customWorkouts.any { it.applyFromDate.isNotBlank() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SystemHeaderBar(
            title = "CUSTOMIZE WORKOUT",
            slCoins = state.profile.slCoins,
            soundEnabled = state.profile.soundEnabled,
            onBack = onBack,
            onToggleSound = onToggleSound
        )

        Column(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Summary Banner
            HoloPanel(
                modifier = Modifier.fillMaxWidth(),
                borderColor = accent.copy(alpha = 0.65f),
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${draftSelection.size} Exercises Selected",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = when {
                                todaySubmitted -> "Today's mission is locked. Changes apply starting tomorrow."
                                pendingTomorrow -> "A pending workout change is scheduled for tomorrow."
                                else -> "Customize sets, reps, duration & rest across 10 categories."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (todaySubmitted) WarningAmber else TextSecondary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = { showPreviewDialog = true },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(PanelNavyElevated)
                                .testTag("workout_preview_button")
                        ) {
                            Icon(Icons.Rounded.Preview, contentDescription = "Preview workout", tint = accent)
                        }
                        IconButton(
                            onClick = {
                                pendingResetAction = true
                                showApplyTimingDialog = true
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(PanelNavyElevated)
                                .testTag("workout_reset_default_button")
                        ) {
                            Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset to default", tint = GoldCoin)
                        }
                    }
                }
            }

            // 10 Category Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CategoryFilterChip(
                    label = "All (${catalog.size})",
                    selected = selectedCategory == null,
                    accent = accent,
                    onClick = { selectedCategory = null },
                    testTag = "workout_cat_ALL"
                )
                WorkoutCategory.entries.forEach { cat ->
                    val count = catalog.count { it.category == cat }
                    if (count > 0) {
                        CategoryFilterChip(
                            label = "${cat.label} ($count)",
                            selected = selectedCategory == cat,
                            accent = accent,
                            onClick = { selectedCategory = cat },
                            testTag = "workout_cat_${cat.code}"
                        )
                    }
                }
            }

            // Exercise Selection List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                items(visibleCatalog, key = { it.exerciseKey }) { entry ->
                    val isUnlocked = !entry.requiresStorePurchase || entry.exerciseKey in unlockedKeys
                    val selectedConfig = draftSelection[entry.exerciseKey]
                    val isSelected = selectedConfig != null
                    CatalogExerciseRow(
                        entry = entry,
                        isUnlocked = isUnlocked,
                        isSelected = isSelected,
                        selectedConfig = selectedConfig,
                        accent = accent,
                        onToggle = {
                            if (!isUnlocked) return@CatalogExerciseRow
                            if (isSelected) {
                                draftSelection.remove(entry.exerciseKey)
                            } else {
                                draftSelection[entry.exerciseKey] = CustomWorkoutItemEntity(
                                    exerciseKey = entry.exerciseKey,
                                    name = entry.name,
                                    category = entry.category.code,
                                    isExtra = entry.requiresStorePurchase,
                                    sets = entry.defaultSets,
                                    reps = entry.defaultReps,
                                    durationSeconds = entry.defaultDurationSeconds,
                                    restSeconds = entry.defaultRestSeconds,
                                    expReward = entry.expReward,
                                    instructions = entry.instructions,
                                    isActive = true,
                                    sortOrder = draftSelection.size + 1
                                )
                            }
                        },
                        onEdit = {
                            selectedConfig?.let { editingEntry = it }
                        },
                        onOpenShop = onOpenShop
                    )
                }
            }

            // Bottom Action Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { showPreviewDialog = true },
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
                        .testTag("workout_preview_cta")
                ) {
                    Icon(Icons.Rounded.Preview, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("PREVIEW", color = accent, style = MaterialTheme.typography.labelLarge)
                }
                HoloPrimaryButton(
                    text = "SAVE WORKOUT",
                    onClick = {
                        pendingResetAction = false
                        showApplyTimingDialog = true
                    },
                    enabled = draftSelection.isNotEmpty(),
                    accentColor = accent,
                    modifier = Modifier
                        .weight(1.3f)
                        .height(52.dp),
                    testTag = "workout_save_button"
                )
            }
        }
    }

    // Edit Sets / Reps / Duration / Rest Dialog
    editingEntry?.let { item ->
        EditWorkoutConfigDialog(
            item = item,
            onDismiss = { editingEntry = null },
            onConfirm = { updated ->
                draftSelection[updated.exerciseKey] = updated
                editingEntry = null
            }
        )
    }

    // Preview Dialog
    if (showPreviewDialog) {
        AlertDialog(
            onDismissRequest = { showPreviewDialog = false },
            containerColor = PanelNavy,
            title = {
                Text(
                    text = "Workout Preview (${orderedSelected.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = accent
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (orderedSelected.isEmpty()) {
                        Text("No exercises selected.", color = TextSecondary)
                    } else {
                        orderedSelected.forEachIndexed { idx, ex ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(PanelNavyElevated)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = "${idx + 1}. ${ex.name} (${WorkoutCategory.fromCode(ex.category).label})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = Phase2Rules.formatWorkoutDetails(
                                        sets = ex.sets,
                                        reps = ex.reps,
                                        durationSeconds = ex.durationSeconds,
                                        restSeconds = ex.restSeconds
                                    ) + " • +${ex.expReward} EXP",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldSuccess
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showPreviewDialog = false },
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Text("CLOSE", color = accent)
                }
            }
        )
    }

    // Apply Today vs Start Tomorrow Dialog
    if (showApplyTimingDialog) {
        val actionTitle = if (pendingResetAction) "Reset to Default Workout" else "Apply Custom Workout"
        val bodyText = if (todaySubmitted) {
            "Today's Daily Mission report is already submitted, so changes will safely take effect starting tomorrow."
        } else {
            "When should this workout lineup take effect? Completed exercises for today are always preserved."
        }

        AlertDialog(
            onDismissRequest = { showApplyTimingDialog = false },
            containerColor = PanelNavy,
            title = {
                Text(actionTitle, color = accent, style = MaterialTheme.typography.titleLarge)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(bodyText, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                    if (!todaySubmitted) {
                        HoloPrimaryButton(
                            text = "APPLY TODAY",
                            onClick = {
                                showApplyTimingDialog = false
                                if (pendingResetAction) {
                                    draftSelection.clear()
                                    Phase2Rules.defaultCustomWorkoutEntities().forEach { draftSelection[it.exerciseKey] = it }
                                    onResetDefault(true)
                                } else {
                                    onSaveWorkout(orderedSelected, true)
                                }
                            },
                            accentColor = EmeraldSuccess,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "workout_apply_today_button"
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            showApplyTimingDialog = false
                            if (pendingResetAction) {
                                draftSelection.clear()
                                Phase2Rules.defaultCustomWorkoutEntities().forEach { draftSelection[it.exerciseKey] = it }
                                onResetDefault(false)
                            } else {
                                onSaveWorkout(orderedSelected, false)
                            }
                        },
                        border = BorderStroke(1.dp, accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("workout_apply_tomorrow_button")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("START TOMORROW", color = accent, style = MaterialTheme.typography.labelLarge)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showApplyTimingDialog = false },
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Text("CANCEL", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun CategoryFilterChip(
    label: String,
    selected: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) accent.copy(alpha = 0.22f) else PanelNavyElevated)
            .border(1.dp, if (selected) accent else HoloBorderDim, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) accent else TextSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun CatalogExerciseRow(
    entry: WorkoutCatalogEntry,
    isUnlocked: Boolean,
    isSelected: Boolean,
    selectedConfig: CustomWorkoutItemEntity?,
    accent: androidx.compose.ui.graphics.Color,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onOpenShop: () -> Unit
) {
    val borderColor = when {
        !isUnlocked -> TextMuted.copy(alpha = 0.35f)
        isSelected -> EmeraldSuccess.copy(alpha = 0.8f)
        else -> HoloBorderDim
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                when {
                    !isUnlocked -> PanelNavy.copy(alpha = 0.6f)
                    isSelected -> EmeraldSuccess.copy(alpha = 0.08f)
                    else -> PanelNavyElevated
                }
            )
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(enabled = isUnlocked, onClick = onToggle)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("custom_ex_row_${entry.exerciseKey}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isUnlocked) {
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = EmeraldSuccess,
                    uncheckedColor = accent.copy(alpha = 0.6f),
                    checkmarkColor = ObsidianVoid
                ),
                modifier = Modifier.testTag("custom_ex_check_${entry.exerciseKey}")
            )
        } else {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = "Locked in Store", tint = TextMuted)
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = entry.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isUnlocked) TextPrimary else TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val badge = when {
                    entry.isDefaultCore -> "CORE"
                    entry.requiresStorePurchase && isUnlocked -> "OWNED"
                    entry.requiresStorePurchase -> "SHOP"
                    else -> "FREE"
                }
                val badgeColor = when (badge) {
                    "CORE" -> accent
                    "OWNED" -> EmeraldSuccess
                    "SHOP" -> GoldCoin
                    else -> TextSecondary
                }
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeColor,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(badgeColor.copy(alpha = 0.14f))
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                )
            }
            Text(
                text = if (selectedConfig != null) {
                    "${entry.category.label} • " + Phase2Rules.formatWorkoutDetails(
                        selectedConfig.sets,
                        selectedConfig.reps,
                        selectedConfig.durationSeconds,
                        selectedConfig.restSeconds
                    )
                } else {
                    "${entry.category.label} • " + Phase2Rules.formatWorkoutDetails(
                        entry.defaultSets,
                        entry.defaultReps,
                        entry.defaultDurationSeconds,
                        entry.defaultRestSeconds
                    )
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (isSelected) EmeraldSuccess else TextSecondary
            )
        }

        if (isUnlocked && isSelected) {
            IconButton(
                onClick = onEdit,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("custom_ex_edit_${entry.exerciseKey}")
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = "Edit sets and reps", tint = accent)
            }
        } else if (!isUnlocked) {
            TextButton(
                onClick = onOpenShop,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Text("UNLOCK", style = MaterialTheme.typography.labelSmall, color = GoldCoin)
            }
        } else {
            Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = TextMuted, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun EditWorkoutConfigDialog(
    item: CustomWorkoutItemEntity,
    onDismiss: () -> Unit,
    onConfirm: (CustomWorkoutItemEntity) -> Unit
) {
    val accent = LocalSystemAccent.current
    var setsText by remember { mutableStateOf(item.sets.toString()) }
    var repsText by remember { mutableStateOf(item.reps.toString()) }
    var durationText by remember { mutableStateOf(item.durationSeconds.toString()) }
    var restText by remember { mutableStateOf(item.restSeconds.toString()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelNavy,
        title = {
            Text("Edit ${item.name}", color = accent, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumericConfigField(
                        value = setsText,
                        onValueChange = { setsText = it.filter(Char::isDigit).take(2); errorMsg = null },
                        label = "Sets (1-10)",
                        modifier = Modifier.weight(1f),
                        accent = accent
                    )
                    NumericConfigField(
                        value = repsText,
                        onValueChange = { repsText = it.filter(Char::isDigit).take(3); errorMsg = null },
                        label = "Reps (0-100)",
                        modifier = Modifier.weight(1f),
                        accent = accent
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumericConfigField(
                        value = durationText,
                        onValueChange = { durationText = it.filter(Char::isDigit).take(3); errorMsg = null },
                        label = "Duration (s)",
                        modifier = Modifier.weight(1f),
                        accent = accent
                    )
                    NumericConfigField(
                        value = restText,
                        onValueChange = { restText = it.filter(Char::isDigit).take(3); errorMsg = null },
                        label = "Rest (s)",
                        modifier = Modifier.weight(1f),
                        accent = accent
                    )
                }
                if (errorMsg != null) {
                    Text(errorMsg!!, color = PenaltyCrimson, style = MaterialTheme.typography.bodySmall)
                } else {
                    Text(
                        text = "Tip: Enter reps, duration, or both. Rest is optional (0-300s).",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val sets = setsText.toIntOrNull() ?: -1
                    val reps = repsText.toIntOrNull() ?: -1
                    val dur = durationText.toIntOrNull() ?: -1
                    val rest = restText.toIntOrNull() ?: -1
                    val validation = Phase2Rules.validateWorkoutConfig(sets, reps, dur, rest)
                    if (validation != null) {
                        errorMsg = validation
                    } else {
                        onConfirm(
                            item.copy(
                                sets = sets,
                                reps = reps,
                                durationSeconds = dur,
                                restSeconds = rest
                            )
                        )
                    }
                },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("APPLY", color = EmeraldSuccess)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Text("CANCEL", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun NumericConfigField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    accent: androidx.compose.ui.graphics.Color
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accent,
            unfocusedBorderColor = HoloBorderDim,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            focusedLabelColor = accent,
            unfocusedLabelColor = TextSecondary
        ),
        modifier = modifier
    )
}
