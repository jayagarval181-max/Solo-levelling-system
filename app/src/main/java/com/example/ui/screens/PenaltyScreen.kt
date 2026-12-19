package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.data.local.AdvancedPenaltyEntity
import com.example.data.local.InventoryItemEntity
import com.example.data.local.PenaltyEntity
import com.example.domain.AdvancedPenaltyCategory
import com.example.domain.AdvancedPenaltyStatus
import com.example.domain.Phase2Rules
import com.example.ui.HunterSystemUiState
import com.example.ui.components.HoloPanel
import com.example.ui.components.HoloPrimaryButton
import com.example.ui.components.SystemHeaderBar
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.HoloBorderDim
import com.example.ui.theme.HoloDangerBorder
import com.example.ui.theme.LocalSystemAccent
import com.example.ui.theme.PanelNavyElevated
import com.example.ui.theme.PenaltyCrimson
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber
import com.example.util.DateUtils

private enum class PenaltyScreenTab(val label: String) {
    ACTIVE("Active"),
    HISTORY("History")
}

@Composable
fun PenaltyScreen(
    state: HunterSystemUiState,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onCompletePenalty: (PenaltyEntity, Boolean) -> Unit,
    onCompleteAdvancedPenalty: (String) -> Unit
) {
    val accent = LocalSystemAccent.current
    var selectedTab by remember { mutableStateOf(PenaltyScreenTab.ACTIVE) }
    var historyFilter by remember { mutableStateOf<AdvancedPenaltyStatus?>(null) }
    var selectedAdvancedDetails by remember { mutableStateOf<AdvancedPenaltyEntity?>(null) }
    var selectedClassicDetails by remember { mutableStateOf<PenaltyEntity?>(null) }

    val activePenalties = state.penalties.filter { !it.isCompleted }
    val completedPenalties = state.penalties.filter { it.isCompleted }
    val activeAdvanced = state.advancedPenalties.filter { it.status == AdvancedPenaltyStatus.ACTIVE.code }
    val historyAdvanced = state.advancedPenalties.filter { it.status != AdvancedPenaltyStatus.ACTIVE.code }
    val filteredHistoryAdvanced = remember(historyAdvanced, historyFilter) {
        if (historyFilter == null) historyAdvanced else historyAdvanced.filter { it.status == historyFilter!!.code }
    }
    val totalGenerated = state.penalties.size + state.advancedPenalties.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SystemHeaderBar(
            title = "PENALTY SYSTEM",
            slCoins = state.profile.slCoins,
            soundEnabled = state.profile.soundEnabled,
            onBack = onBack,
            onToggleSound = onToggleSound
        )

        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Evaluation Rules Info Card
            item {
                HoloPanel(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = HoloBorderDim,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Safe Penalty Protocol",
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "V2.0 SAFE PENALTY PROTOCOL",
                            style = MaterialTheme.typography.labelLarge,
                            color = accent
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Penalties trigger based on incomplete daily targets or after the configured auto-evaluation window (${state.profile.dailyMissionAutoEvalHours}h). Penalties may require SL Coins, an unequipped Item, or a Safe Reset Task.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Respects Recovery Day, Workout Protection, Workout Reduction Pass, and One Day No Penalty.",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldSuccess
                    )
                }
            }

            // Active / History Tabs
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PenaltyScreenTab.entries.forEach { tab ->
                        val isActive = selectedTab == tab
                        val count = if (tab == PenaltyScreenTab.ACTIVE) {
                            activePenalties.size + activeAdvanced.size
                        } else {
                            completedPenalties.size + historyAdvanced.size
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isActive) accent.copy(alpha = 0.2f) else PanelNavyElevated)
                                .border(1.2.dp, if (isActive) accent else HoloBorderDim, RoundedCornerShape(10.dp))
                                .clickable { selectedTab = tab }
                                .testTag("penalty_tab_${tab.name}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${tab.label.uppercase()} ($count)",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isActive) accent else TextSecondary
                            )
                        }
                    }
                }
            }

            if (selectedTab == PenaltyScreenTab.ACTIVE) {
                if (activeAdvanced.isNotEmpty()) {
                    item {
                        Text(
                            text = "INTERCONNECTED & SYSTEM PENALTIES (${activeAdvanced.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = WarningAmber
                        )
                    }
                    items(activeAdvanced, key = { it.penaltyId }) { adv ->
                        AdvancedPenaltyCard(
                            penalty = adv,
                            storeLockRemainingMs = state.storeLockRemainingMs,
                            onOpenDetails = { selectedAdvancedDetails = adv },
                            onMarkCompleted = if (adv.category != AdvancedPenaltyCategory.STORE_LOCK.code) {
                                { onCompleteAdvancedPenalty(adv.penaltyId) }
                            } else null
                        )
                    }
                }

                item {
                    Text(
                        text = "MISSION PENALTIES (${activePenalties.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (activePenalties.isNotEmpty()) PenaltyCrimson else EmeraldSuccess
                    )
                }

                if (activePenalties.isEmpty() && activeAdvanced.isEmpty()) {
                    item {
                        HoloPanel(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = EmeraldSuccess,
                            contentPadding = PaddingValues(18.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "No active penalties",
                                    tint = EmeraldSuccess,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "NO ACTIVE PENALTY QUESTS",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = EmeraldSuccess
                                    )
                                    Text(
                                        text = "Complete your Daily Mission & Good Habits consistently to stay penalty-free.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                } else {
                    items(activePenalties, key = { it.id }) { penalty ->
                        ActivePenaltyCard(
                            penalty = penalty,
                            currentCoins = state.profile.slCoins,
                            inventory = state.inventory,
                            onCompletePrimary = { onCompletePenalty(penalty, false) },
                            onCompleteSafeTask = { onCompletePenalty(penalty, true) },
                            onOpenDetails = { selectedClassicDetails = penalty }
                        )
                    }
                }
            } else {
                // History Tab with total generated count & status filter chips
                item {
                    HoloPanel(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = HoloBorderDim,
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Text(
                            text = "TOTAL PENALTIES GENERATED: $totalGenerated",
                            style = MaterialTheme.typography.labelLarge,
                            color = accent
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PenaltyHistoryChip("All", historyFilter == null, accent) { historyFilter = null }
                            PenaltyHistoryChip("Completed", historyFilter == AdvancedPenaltyStatus.COMPLETED, EmeraldSuccess) { historyFilter = AdvancedPenaltyStatus.COMPLETED }
                            PenaltyHistoryChip("Expired", historyFilter == AdvancedPenaltyStatus.EXPIRED, WarningAmber) { historyFilter = AdvancedPenaltyStatus.EXPIRED }
                            PenaltyHistoryChip("Protected", historyFilter == AdvancedPenaltyStatus.PROTECTED, accent) { historyFilter = AdvancedPenaltyStatus.PROTECTED }
                        }
                    }
                }

                if (filteredHistoryAdvanced.isNotEmpty()) {
                    items(filteredHistoryAdvanced, key = { it.penaltyId }) { adv ->
                        AdvancedPenaltyCard(
                            penalty = adv,
                            storeLockRemainingMs = 0L,
                            onOpenDetails = { selectedAdvancedDetails = adv },
                            onMarkCompleted = null
                        )
                    }
                }

                if (completedPenalties.isNotEmpty() && (historyFilter == null || historyFilter == AdvancedPenaltyStatus.COMPLETED)) {
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "COMPLETED MISSION PENALTIES (${completedPenalties.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = accent
                        )
                    }
                    items(completedPenalties, key = { it.id }) { penalty ->
                        CompletedPenaltyCard(
                            penalty = penalty,
                            onClick = { selectedClassicDetails = penalty }
                        )
                    }
                }

                if (filteredHistoryAdvanced.isEmpty() && (historyFilter != null && historyFilter != AdvancedPenaltyStatus.COMPLETED || completedPenalties.isEmpty())) {
                    item {
                        Text(
                            text = "No penalty history entries match this filter yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    selectedAdvancedDetails?.let { adv ->
        AdvancedPenaltyDetailsDialog(
            penalty = adv,
            onDismiss = { selectedAdvancedDetails = null },
            onMarkCompleted = if (adv.status == AdvancedPenaltyStatus.ACTIVE.code && adv.category != AdvancedPenaltyCategory.STORE_LOCK.code) {
                {
                    onCompleteAdvancedPenalty(adv.penaltyId)
                    selectedAdvancedDetails = null
                }
            } else null
        )
    }

    selectedClassicDetails?.let { classic ->
        ClassicPenaltyDetailsDialog(
            penalty = classic,
            onDismiss = { selectedClassicDetails = null }
        )
    }
}

@Composable
private fun ActivePenaltyCard(
    penalty: PenaltyEntity,
    currentCoins: Int,
    inventory: List<InventoryItemEntity>,
    onCompletePrimary: () -> Unit,
    onCompleteSafeTask: () -> Unit,
    onOpenDetails: () -> Unit
) {
    val typeAccent = when (penalty.penaltyType) {
        "COINS" -> GoldCoin
        "ITEM" -> RoyalPurple
        else -> PenaltyCrimson
    }
    val hasRequiredItem = penalty.penaltyType != "ITEM" || inventory.any {
        it.itemId == penalty.requiredItemId && it.quantity > 0 && !it.isEquipped
    }
    val hasEnoughCoins = penalty.penaltyType != "COINS" || currentCoins >= penalty.coinCost
    val needsFallbackOption = (penalty.penaltyType == "COINS" && !hasEnoughCoins) ||
        (penalty.penaltyType == "ITEM" && !hasRequiredItem)

    HoloPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = HoloDangerBorder,
        animateBorder = true,
        contentPadding = PaddingValues(16.dp),
        testTag = "active_penalty_${penalty.id}"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = "Active penalty",
                    tint = PenaltyCrimson,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = penalty.situationCode.replace("_", " "),
                    style = MaterialTheme.typography.labelMedium,
                    color = PenaltyCrimson
                )
                Text(
                    text = penalty.penaltyType,
                    style = MaterialTheme.typography.labelSmall,
                    color = typeAccent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(typeAccent.copy(alpha = 0.16f))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }
            Text(
                text = "STATUS: ACTIVE",
                style = MaterialTheme.typography.labelSmall,
                color = PenaltyCrimson,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(PenaltyCrimson.copy(alpha = 0.16f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = penalty.title,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = penalty.description,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(PanelNavyElevated)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            when (penalty.penaltyType) {
                "COINS" -> {
                    Text(
                        text = "Penalty Cost: ${penalty.coinCost} SL Coins (Your Balance: $currentCoins)",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (hasEnoughCoins) GoldCoin else PenaltyCrimson
                    )
                }
                "ITEM" -> {
                    Text(
                        text = "Required Item: ${penalty.requiredItemName} (${if (hasRequiredItem) "Ready in Bag" else "Missing or Equipped"})",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (hasRequiredItem) RoyalPurple else PenaltyCrimson
                    )
                }
                else -> {
                    Text(
                        text = "Trial Type: Safe Reset Task",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Issued: ${DateUtils.formatDisplayDate(penalty.dateReceived)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Text(
                    text = if (penalty.penaltyType == "TASK") {
                        "REWARD: +${penalty.expReward} EXP • +10 COINS"
                    } else {
                        "CLEAR EXP: +${penalty.expReward} EXP"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldCoin
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val primaryLabel = when (penalty.penaltyType) {
            "COINS" -> "PAY ${penalty.coinCost} SL COINS"
            "ITEM" -> "SUBMIT ${penalty.requiredItemName.uppercase()}"
            else -> "COMPLETE PENALTY"
        }

        HoloPrimaryButton(
            text = primaryLabel,
            onClick = onCompletePrimary,
            enabled = !needsFallbackOption,
            accentColor = typeAccent,
            modifier = Modifier.fillMaxWidth(),
            testTag = "complete_penalty_button_${penalty.id}"
        )

        if (needsFallbackOption) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onCompleteSafeTask,
                border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.8f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag("complete_penalty_fallback_${penalty.id}")
            ) {
                Text(
                    text = "COMPLETE SAFE TASK INSTEAD (+10 COINS)",
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldSuccess
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedButton(
            onClick = onOpenDetails,
            border = BorderStroke(1.dp, HoloBorderDim),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .testTag("penalty_details_${penalty.id}")
        ) {
            Icon(Icons.Rounded.Info, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("VIEW DETAILS", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        }
    }
}

@Composable
private fun CompletedPenaltyCard(
    penalty: PenaltyEntity,
    onClick: () -> Unit
) {
    HoloPanel(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        borderColor = EmeraldSuccess.copy(alpha = 0.55f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = penalty.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Received ${DateUtils.formatDisplayDate(penalty.dateReceived)} • Cleared ${DateUtils.formatDisplayDate(penalty.completedDate)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "CLEARED +${penalty.expReward} EXP",
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldSuccess
            )
        }
    }
}

@Composable
private fun AdvancedPenaltyCard(
    penalty: AdvancedPenaltyEntity,
    storeLockRemainingMs: Long,
    onOpenDetails: () -> Unit,
    onMarkCompleted: (() -> Unit)?
) {
    val accent = LocalSystemAccent.current
    val category = AdvancedPenaltyCategory.fromCode(penalty.category)
    val status = AdvancedPenaltyStatus.fromCode(penalty.status)
    val borderColor = when (status) {
        AdvancedPenaltyStatus.ACTIVE -> if (category == AdvancedPenaltyCategory.STORE_LOCK) PenaltyCrimson else WarningAmber
        AdvancedPenaltyStatus.COMPLETED -> EmeraldSuccess.copy(alpha = 0.65f)
        AdvancedPenaltyStatus.EXPIRED -> WarningAmber.copy(alpha = 0.5f)
        AdvancedPenaltyStatus.PROTECTED -> accent.copy(alpha = 0.65f)
    }

    HoloPanel(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetails),
        borderColor = borderColor,
        contentPadding = PaddingValues(14.dp),
        testTag = "advanced_penalty_${penalty.penaltyId}"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = if (category == AdvancedPenaltyCategory.STORE_LOCK) Icons.Rounded.Lock else Icons.Rounded.Warning,
                    contentDescription = category.label,
                    tint = borderColor,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(penalty.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Text("${category.label} • ${DateUtils.formatDisplayDate(penalty.appliedDate)}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
            IconButton(onClick = onOpenDetails, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Rounded.Info, contentDescription = "View penalty details", tint = accent)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(penalty.reason, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (category == AdvancedPenaltyCategory.STORE_LOCK && status == AdvancedPenaltyStatus.ACTIVE && storeLockRemainingMs > 0L) {
                    "LOCKED • ${Phase2Rules.formatRemainingDuration(storeLockRemainingMs)} remaining"
                } else {
                    "STATUS: ${status.label.uppercase()}"
                },
                style = MaterialTheme.typography.labelSmall,
                color = borderColor
            )
            if (onMarkCompleted != null) {
                OutlinedButton(
                    onClick = onMarkCompleted,
                    border = BorderStroke(1.dp, EmeraldSuccess),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Text("ACKNOWLEDGE", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                }
            }
        }
    }
}

@Composable
private fun PenaltyHistoryChip(
    label: String,
    selected: Boolean,
    color: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) color.copy(alpha = 0.2f) else PanelNavyElevated)
            .border(1.dp, if (selected) color else HoloBorderDim, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = if (selected) color else TextSecondary)
    }
}
