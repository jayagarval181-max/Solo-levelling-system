package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.local.RankThresholdEntity
import com.example.domain.HunterRankSpec
import com.example.domain.RpgCatalog
import com.example.ui.HunterSystemUiState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.rounded.Close
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import com.example.ui.components.CelebrationRaysBackground
import com.example.ui.components.HoloPanel
import com.example.ui.components.HoloPrimaryButton
import com.example.ui.components.RankBadge
import com.example.ui.components.SystemHeaderBar
import com.example.ui.components.rankColor
import com.example.ui.components.rankVisualTheme
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.HoloBorderDim
import com.example.ui.theme.LocalSystemAccent
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PanelNavy
import com.example.ui.theme.PanelNavyElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HunterRankScreen(
    state: HunterSystemUiState,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onUpdateThreshold: (RankThresholdEntity) -> Unit,
    onResetThresholds: () -> Unit
) {
    val currentSpec = state.currentRankSpec
    val nextSpec = state.nextRankSpec
    val currentTheme = rankVisualTheme(currentSpec.code)
    val currentColor = currentTheme.primary
    val thresholdsMap = state.rankThresholds.associateBy { it.rankCode }
    val nextThreshold = nextSpec?.let { thresholdsMap[it.code] }

    var editingThreshold by remember { mutableStateOf<RankThresholdEntity?>(null) }
    var spotlightRank by remember { mutableStateOf<Triple<HunterRankSpec, RankThresholdEntity, RankUnlockState>?>(null) }

    val expProgressRaw = if (nextThreshold != null && nextThreshold.minTotalExp > 0) {
        (state.profile.totalExpEarned.toFloat() / nextThreshold.minTotalExp.toFloat()).coerceIn(0f, 1f)
    } else {
        1f
    }
    val animatedRankBar by animateFloatAsState(
        targetValue = expProgressRaw,
        animationSpec = tween(550),
        label = "rank_bar"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SystemHeaderBar(
            title = "HUNTER RANK STATUS",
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
            // Hero Rank Card
            item {
                HoloPanel(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = currentColor,
                    animateBorder = true,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RankBadge(rankCode = currentSpec.code, size = 72.dp, animated = true)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = state.displayFullName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "${currentSpec.code}-RANK • ${currentSpec.title}",
                                style = MaterialTheme.typography.titleMedium,
                                color = currentColor
                            )
                            Text(
                                text = "Crest: ${currentTheme.emblemTitle}",
                                style = MaterialTheme.typography.labelMedium,
                                color = currentTheme.secondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Level ${state.profile.level} • ${state.profile.totalExpEarned} Total EXP • ${state.profile.slCoins} SL Coins",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (nextSpec != null && nextThreshold != null) {
                        val expNeeded = (nextThreshold.minTotalExp - state.profile.totalExpEarned).coerceAtLeast(0)
                        val levelsNeeded = (nextThreshold.minLevel - state.profile.level).coerceAtLeast(0)
                        val missionsNeeded = (nextThreshold.minMissionsCompleted - state.profile.totalMissionsCompleted).coerceAtLeast(0)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "NEXT RANK: ${nextSpec.code}-RANK (${nextSpec.title})",
                                style = MaterialTheme.typography.labelMedium,
                                color = rankColor(nextSpec.code)
                            )
                            Text(
                                text = "${state.profile.totalExpEarned} / ${nextThreshold.minTotalExp} EXP",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { animatedRankBar },
                            color = rankColor(nextSpec.code),
                            trackColor = PanelNavyElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Requirements to unlock ${nextSpec.code}-Rank: " +
                                "Lv.${nextThreshold.minLevel} (${if (levelsNeeded == 0) "Ready" else "$levelsNeeded lvls left"}) • " +
                                "${nextThreshold.minTotalExp} Total EXP ($expNeeded left) • " +
                                "${nextThreshold.minMissionsCompleted} Missions ($missionsNeeded left)",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    } else {
                        Text(
                            text = "MAXIMUM RANK ACHIEVED — VOID APEX",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldCoin
                        )
                    }
                }
            }

            // Rank Progression Chain Header + Reset button
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "10 HUNTER RANKS (E → V)",
                        style = MaterialTheme.typography.labelLarge,
                        color = LocalSystemAccent.current
                    )
                    OutlinedButton(
                        onClick = onResetThresholds,
                        border = BorderStroke(1.dp, HoloBorderDim),
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
                    ) {
                        Text("RESET THRESHOLDS", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
            }

            items(RpgCatalog.hunterRanks, key = { it.code }) { spec ->
                val threshold = thresholdsMap[spec.code] ?: RankThresholdEntity(
                    rankCode = spec.code,
                    sortOrder = spec.sortOrder,
                    minLevel = spec.defaultMinLevel,
                    minTotalExp = spec.defaultMinTotalExp,
                    minMissionsCompleted = spec.defaultMinMissions
                )
                val status = when {
                    spec.sortOrder < currentSpec.sortOrder -> RankUnlockState.ACHIEVED
                    spec.sortOrder == currentSpec.sortOrder -> RankUnlockState.CURRENT
                    spec.sortOrder == currentSpec.sortOrder + 1 -> RankUnlockState.UPCOMING
                    else -> RankUnlockState.LOCKED
                }
                RankListCard(
                    spec = spec,
                    threshold = threshold,
                    status = status,
                    onClick = { spotlightRank = Triple(spec, threshold, status) },
                    onEditThreshold = { editingThreshold = threshold }
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    spotlightRank?.let { (spec, threshold, status) ->
        RankEmblemSpotlightDialog(
            spec = spec,
            threshold = threshold,
            status = status,
            onDismiss = { spotlightRank = null }
        )
    }

    editingThreshold?.let { target ->
        EditRankThresholdDialog(
            threshold = target,
            onSave = { updated ->
                onUpdateThreshold(updated)
                editingThreshold = null
            },
            onDismiss = { editingThreshold = null }
        )
    }
}

private enum class RankUnlockState { ACHIEVED, CURRENT, UPCOMING, LOCKED }

@Composable
private fun RankListCard(
    spec: HunterRankSpec,
    threshold: RankThresholdEntity,
    status: RankUnlockState,
    onClick: () -> Unit,
    onEditThreshold: () -> Unit
) {
    val rankTheme = rankVisualTheme(spec.code)
    val color = rankTheme.primary
    val border = when (status) {
        RankUnlockState.CURRENT -> color
        RankUnlockState.ACHIEVED -> EmeraldSuccess.copy(alpha = 0.65f)
        RankUnlockState.UPCOMING -> color.copy(alpha = 0.65f)
        RankUnlockState.LOCKED -> color.copy(alpha = 0.30f)
    }
    val cardBg = when (status) {
        RankUnlockState.CURRENT -> rankTheme.bgTint.copy(alpha = 0.55f)
        RankUnlockState.ACHIEVED -> rankTheme.bgTint.copy(alpha = 0.32f)
        RankUnlockState.UPCOMING -> rankTheme.bgTint.copy(alpha = 0.25f)
        RankUnlockState.LOCKED -> PanelNavy.copy(alpha = 0.78f)
    }

    HoloPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = border,
        backgroundColor = cardBg,
        animateBorder = status == RankUnlockState.CURRENT,
        onClick = onClick,
        contentPadding = PaddingValues(14.dp),
        testTag = "rank_card_${spec.code}"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RankBadge(
                rankCode = spec.code,
                size = 54.dp,
                animated = status != RankUnlockState.LOCKED
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${spec.code}-Rank: ${spec.title}",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (status == RankUnlockState.LOCKED) TextSecondary else TextPrimary
                )
                Text(
                    text = rankTheme.emblemTitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = rankTheme.secondary
                )
                Text(
                    text = spec.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Req: Lv.${threshold.minLevel} • ${threshold.minTotalExp} EXP • ${threshold.minMissionsCompleted} Missions",
                    style = MaterialTheme.typography.labelSmall,
                    color = color
                )
                Text(
                    text = "Reward: ${spec.rewardName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldCoin
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                when (status) {
                    RankUnlockState.ACHIEVED -> Icon(Icons.Rounded.CheckCircle, contentDescription = "Achieved", tint = EmeraldSuccess)
                    RankUnlockState.CURRENT -> Text(
                        "CURRENT",
                        style = MaterialTheme.typography.labelSmall,
                        color = color,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(color.copy(alpha = 0.16f))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                    RankUnlockState.UPCOMING -> Text("NEXT", style = MaterialTheme.typography.labelSmall, color = GoldCoin)
                    RankUnlockState.LOCKED -> Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = TextMuted)
                }
                if (spec.code != "E") {
                    IconButton(
                        onClick = onEditThreshold,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("edit_rank_${spec.code}")
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = "Configure threshold", tint = TextSecondary, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun RankEmblemSpotlightDialog(
    spec: HunterRankSpec,
    threshold: RankThresholdEntity,
    status: RankUnlockState,
    onDismiss: () -> Unit
) {
    val rankTheme = rankVisualTheme(spec.code)
    Dialog(onDismissRequest = onDismiss) {
        HoloPanel(
            modifier = Modifier.widthIn(max = 420.dp),
            borderColor = rankTheme.primary,
            backgroundColor = ObsidianVoid,
            animateBorder = true,
            contentPadding = PaddingValues(0.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                CelebrationRaysBackground(
                    primaryColor = rankTheme.primary,
                    secondaryColor = rankTheme.secondary,
                    modifier = Modifier.matchParentSize()
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "[RANK CREST // ${spec.code}-TIER]",
                            style = MaterialTheme.typography.labelMedium,
                            color = rankTheme.secondary
                        )
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close spotlight",
                                tint = TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    RankBadge(rankCode = spec.code, size = 112.dp, animated = true)
                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "${spec.code}-RANK: ${spec.title.uppercase()}",
                        style = MaterialTheme.typography.titleLarge,
                        color = rankTheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = rankTheme.emblemTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = rankTheme.secondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = spec.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(rankTheme.bgTint.copy(alpha = 0.65f), PanelNavyElevated.copy(alpha = 0.9f))
                                )
                            )
                            .border(1.dp, rankTheme.primary.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "STATUS: ${status.name}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (status == RankUnlockState.ACHIEVED || status == RankUnlockState.CURRENT) EmeraldSuccess else rankTheme.secondary
                        )
                        Text(
                            text = "Unlock Requirements: Lv.${threshold.minLevel} • ${threshold.minTotalExp} EXP • ${threshold.minMissionsCompleted} Missions",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                        Text(
                            text = "Rank-Up Reward: ${spec.rewardName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldCoin
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HoloPrimaryButton(
                        text = "CLOSE",
                        onClick = onDismiss,
                        accentColor = rankTheme.primary,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun EditRankThresholdDialog(
    threshold: RankThresholdEntity,
    onSave: (RankThresholdEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var minLevelStr by remember(threshold) { mutableStateOf(threshold.minLevel.toString()) }
    var minExpStr by remember(threshold) { mutableStateOf(threshold.minTotalExp.toString()) }
    var minMissionsStr by remember(threshold) { mutableStateOf(threshold.minMissionsCompleted.toString()) }
    val accent = rankColor(threshold.rankCode)

    Dialog(onDismissRequest = onDismiss) {
        HoloPanel(
            modifier = Modifier.widthIn(max = 420.dp),
            borderColor = accent,
            contentPadding = PaddingValues(20.dp)
        ) {
            Text(
                text = "CONFIGURE ${threshold.rankCode}-RANK THRESHOLD",
                style = MaterialTheme.typography.titleMedium,
                color = accent
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = minLevelStr,
                onValueChange = { minLevelStr = it.filter(Char::isDigit).take(3) },
                label = { Text("Minimum Level") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accent, unfocusedBorderColor = HoloBorderDim, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = minExpStr,
                onValueChange = { minExpStr = it.filter(Char::isDigit).take(6) },
                label = { Text("Minimum Total EXP") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accent, unfocusedBorderColor = HoloBorderDim, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = minMissionsStr,
                onValueChange = { minMissionsStr = it.filter(Char::isDigit).take(4) },
                label = { Text("Minimum Missions Completed") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accent, unfocusedBorderColor = HoloBorderDim, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Text("CANCEL", color = TextSecondary)
                }
                HoloPrimaryButton(
                    text = "SAVE",
                    onClick = {
                        onSave(
                            threshold.copy(
                                minLevel = minLevelStr.toIntOrNull()?.coerceAtLeast(1) ?: threshold.minLevel,
                                minTotalExp = minExpStr.toIntOrNull()?.coerceAtLeast(0) ?: threshold.minTotalExp,
                                minMissionsCompleted = minMissionsStr.toIntOrNull()?.coerceAtLeast(0) ?: threshold.minMissionsCompleted
                            )
                        )
                    },
                    accentColor = accent,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
