package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.local.AdvancedPenaltyEntity
import com.example.data.local.PenaltyEntity
import com.example.domain.AdvancedPenaltyCategory
import com.example.domain.AdvancedPenaltyStatus
import com.example.domain.Phase2Rules
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.LocalSystemAccent
import com.example.ui.theme.PanelNavy
import com.example.ui.theme.PanelNavyElevated
import com.example.ui.theme.PenaltyCrimson
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber
import com.example.util.DateUtils

@Composable
fun AdvancedPenaltyDetailsDialog(
    penalty: AdvancedPenaltyEntity,
    nowMs: Long = System.currentTimeMillis(),
    onDismiss: () -> Unit,
    onMarkCompleted: (() -> Unit)? = null
) {
    val accent = LocalSystemAccent.current
    val category = AdvancedPenaltyCategory.fromCode(penalty.category)
    val status = AdvancedPenaltyStatus.fromCode(penalty.status)
    val statusColor = when (status) {
        AdvancedPenaltyStatus.ACTIVE -> PenaltyCrimson
        AdvancedPenaltyStatus.COMPLETED -> EmeraldSuccess
        AdvancedPenaltyStatus.EXPIRED -> WarningAmber
        AdvancedPenaltyStatus.PROTECTED -> accent
    }
    val remainingText = if (penalty.expiresAtEpochMs > 0L) {
        Phase2Rules.formatRemainingDuration(penalty.expiresAtEpochMs - nowMs)
    } else {
        "N/A"
    }
    val deductionText = when (category) {
        AdvancedPenaltyCategory.STORE_LOCK -> "${penalty.deductionAmount}h Store Lock"
        AdvancedPenaltyCategory.LEVEL_PROGRESS -> "-${penalty.deductionAmount} EXP (${penalty.beforeValue} → ${penalty.afterValue})"
        AdvancedPenaltyCategory.GROWTH_SCORE -> "-${penalty.deductionAmount} Growth (${penalty.beforeValue} → ${penalty.afterValue})"
        AdvancedPenaltyCategory.BODY_PROGRESS -> "-${penalty.deductionAmount} pts (${penalty.beforeValue} → ${penalty.afterValue})"
        AdvancedPenaltyCategory.ACTIVITY -> "-${penalty.deductionAmount} activity pts"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelNavy,
        title = {
            Text(penalty.title, style = MaterialTheme.typography.titleLarge, color = statusColor)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                DetailRow("Category", category.label, accent)
                DetailRow("Status", status.label.uppercase(), statusColor)
                DetailRow("Reason", penalty.reason, TextPrimary)
                DetailRow("Trigger Event", penalty.triggerSummary, TextSecondary)
                DetailRow("Applied Date", DateUtils.formatDisplayDate(penalty.appliedDate), TextPrimary)
                DetailRow("Duration", if (penalty.durationMinutes > 0) "${penalty.durationMinutes} min ($remainingText)" else "Instant", GoldCoin)
                DetailRow("Affected System", penalty.affectedSystem, TextPrimary)
                DetailRow("Deduction", deductionText, if (penalty.deductionAmount > 0) PenaltyCrimson else EmeraldSuccess)
                DetailRow(
                    "Resolution",
                    when {
                        status == AdvancedPenaltyStatus.ACTIVE && category == AdvancedPenaltyCategory.STORE_LOCK ->
                            "Unlocks automatically when timer reaches 0."
                        status == AdvancedPenaltyStatus.ACTIVE -> "Pending acknowledgement / completion."
                        penalty.resolvedAtEpochMs > 0L -> "${status.label} on ${DateUtils.formatDisplayDate(DateUtils.todayKey(penalty.resolvedAtEpochMs))}"
                        else -> status.label
                    },
                    TextSecondary
                )
            }
        },
        confirmButton = {
            if (onMarkCompleted != null && status == AdvancedPenaltyStatus.ACTIVE && category != AdvancedPenaltyCategory.STORE_LOCK) {
                TextButton(
                    onClick = onMarkCompleted,
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Text("MARK COMPLETED", color = EmeraldSuccess)
                }
            } else {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Text("CLOSE", color = accent)
                }
            }
        },
        dismissButton = {
            if (onMarkCompleted != null && status == AdvancedPenaltyStatus.ACTIVE && category != AdvancedPenaltyCategory.STORE_LOCK) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Text("CLOSE", color = TextSecondary)
                }
            }
        }
    )
}

@Composable
fun ClassicPenaltyDetailsDialog(
    penalty: PenaltyEntity,
    onDismiss: () -> Unit
) {
    val accent = LocalSystemAccent.current
    val statusColor = if (penalty.isCompleted) EmeraldSuccess else PenaltyCrimson
    val costText = when (penalty.penaltyType) {
        "COINS" -> "${penalty.coinCost} SL Coins"
        "ITEM" -> penalty.requiredItemName
        else -> "Safe Reset Task (+${penalty.expReward} EXP)"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelNavy,
        title = {
            Text(penalty.title, style = MaterialTheme.typography.titleLarge, color = statusColor)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                DetailRow("Category", "Daily Mission Penalty (${penalty.penaltyType})", accent)
                DetailRow("Status", if (penalty.isCompleted) "COMPLETED" else "ACTIVE", statusColor)
                DetailRow("Reason", penalty.description, TextPrimary)
                DetailRow("Trigger Event", penalty.situationCode.replace("_", " "), TextSecondary)
                DetailRow("Applied Date", DateUtils.formatDisplayDate(penalty.dateReceived), TextPrimary)
                DetailRow("Affected System", "Daily Mission & Penalty System", TextPrimary)
                DetailRow("Deduction / Task", costText, GoldCoin)
                DetailRow(
                    "Completion",
                    if (penalty.isCompleted) "Cleared ${DateUtils.formatDisplayDate(penalty.completedDate)}" else "Pending completion",
                    TextSecondary
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Text("CLOSE", color = accent)
            }
        }
    )
}

@Composable
private fun DetailRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(PanelNavyElevated)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Spacer(modifier = Modifier.height(0.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = valueColor,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}
