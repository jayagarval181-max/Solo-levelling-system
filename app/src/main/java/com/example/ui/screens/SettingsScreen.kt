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
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.RpgCalculations
import com.example.ui.HunterSystemUiState
import com.example.ui.components.HoloPanel
import com.example.ui.components.HoloPrimaryButton
import com.example.ui.components.RankBadge
import com.example.ui.components.SystemConfirmDialog
import com.example.ui.components.SystemHeaderBar
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.HoloBorderDim
import com.example.ui.theme.LocalSystemAccent
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.PanelNavyElevated
import com.example.ui.theme.PenaltyCrimson
import com.example.ui.theme.SystemThemeAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    state: HunterSystemUiState,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onUpdateProfileNames: (String, String) -> Unit,
    onToggleDobPrivacy: (Boolean) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onSelectThemeAccent: (String) -> Unit,
    onAdjustWaterTarget: (Int) -> Unit,
    onSetAutoEvalHours: (Int) -> Unit,
    onLogout: () -> Unit
) {
    val accent = LocalSystemAccent.current
    val profile = state.profile
    var firstNameInput by remember(profile.firstName) { mutableStateOf(profile.firstName) }
    var surnameInput by remember(profile.surname) { mutableStateOf(profile.surname) }
    var confirmLogout by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SystemHeaderBar(
            title = "SYSTEM SETTINGS",
            slCoins = profile.slCoins,
            soundEnabled = profile.soundEnabled,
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
            // Player Profile & Identity
            HoloPanel(
                modifier = Modifier.fillMaxWidth(),
                borderColor = accent.copy(alpha = 0.65f),
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RankBadge(rankCode = profile.currentRankCode, size = 44.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("PLAYER PROFILE", style = MaterialTheme.typography.labelLarge, color = accent)
                        Text(
                            text = "Hunter ID: ${profile.playerUid.ifBlank { "LOCAL" }} • Level ${profile.level}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = firstNameInput,
                        onValueChange = { if (it.length <= 24) firstNameInput = it },
                        label = { Text("First Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accent, unfocusedBorderColor = HoloBorderDim, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                        modifier = Modifier.weight(1f).testTag("settings_first_name_input")
                    )
                    OutlinedTextField(
                        value = surnameInput,
                        onValueChange = { if (it.length <= 24) surnameInput = it },
                        label = { Text("Surname") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accent, unfocusedBorderColor = HoloBorderDim, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                        modifier = Modifier.weight(1f).testTag("settings_surname_input")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                HoloPrimaryButton(
                    text = "SAVE PROFILE NAME",
                    onClick = { onUpdateProfileNames(firstNameInput, surnameInput) },
                    accentColor = accent,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "save_profile_names_button"
                )
            }

            // Privacy Settings (DOB)
            HoloPanel(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp)
            ) {
                Text("PRIVACY & LOCAL ACCOUNT", style = MaterialTheme.typography.labelLarge, color = accent)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Mask Date of Birth", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            text = if (profile.showDobPrivacyMasked) {
                                "DOB Protected: ${RpgCalculations.maskDob(profile.dateOfBirth)}"
                            } else {
                                "DOB: ${profile.dateOfBirth.ifBlank { "Not set" }}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Switch(
                        checked = profile.showDobPrivacyMasked,
                        onCheckedChange = onToggleDobPrivacy,
                        colors = SwitchDefaults.colors(checkedThumbColor = MidnightBlack, checkedTrackColor = accent)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Storage Mode: Persistent On-Device Database. Personal data remains on this device only.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            // Audio & Notification Preferences
            HoloPanel(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp)
            ) {
                Text("AUDIO & NOTIFICATIONS", style = MaterialTheme.typography.labelLarge, color = accent)
                Spacer(modifier = Modifier.height(8.dp))
                SettingsToggleRow(
                    title = "System Sound Effects",
                    subtitle = if (profile.soundEnabled) "Futuristic RPG SFX enabled" else "Muted",
                    checked = profile.soundEnabled,
                    onCheckedChange = { onToggleSound() },
                    testTag = "settings_sound_switch"
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingsToggleRow(
                    title = "System Notifications",
                    subtitle = if (profile.notificationsEnabled) "Holographic toast alerts ON" else "Alerts suppressed (except penalties)",
                    checked = profile.notificationsEnabled,
                    onCheckedChange = onToggleNotifications,
                    testTag = "settings_notifications_switch"
                )
            }

            // Theme Preferences
            HoloPanel(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp)
            ) {
                Text("SYSTEM THEME ACCENT", style = MaterialTheme.typography.labelLarge, color = accent)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SystemThemeAccent.entries.forEach { option ->
                        val selected = profile.themeAccent == option.key
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) option.primary.copy(alpha = 0.2f) else PanelNavyElevated)
                                .border(1.2.dp, if (selected) option.primary else HoloBorderDim, RoundedCornerShape(10.dp))
                                .clickable { onSelectThemeAccent(option.key) }
                                .padding(horizontal = 8.dp, vertical = 10.dp)
                                .testTag("theme_option_${option.key}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) option.primary else TextSecondary
                            )
                        }
                    }
                }
            }

            // Hydration & Daily Mission Preferences
            HoloPanel(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp)
            ) {
                Text("DAILY MISSION & HYDRATION", style = MaterialTheme.typography.labelLarge, color = accent)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Daily Hydration Target", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            text = "${profile.waterTargetMl} ml (${String.format("%.2f", profile.waterTargetMl / 1000f)} L)",
                            style = MaterialTheme.typography.bodySmall,
                            color = accent
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onAdjustWaterTarget(-250) },
                            enabled = profile.waterTargetMl > RpgCalculations.MIN_WATER_TARGET_ML,
                            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)).background(PanelNavyElevated)
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease target", tint = accent)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = { onAdjustWaterTarget(250) },
                            enabled = profile.waterTargetMl < RpgCalculations.MAX_WATER_TARGET_ML,
                            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)).background(PanelNavyElevated)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase target", tint = accent)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Auto-Evaluation Window", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(24, 36, 48).forEach { hrs ->
                        val selected = profile.dailyMissionAutoEvalHours == hrs
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minWidth = 48.dp, minHeight = 44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) accent.copy(alpha = 0.2f) else PanelNavyElevated)
                                .border(1.dp, if (selected) accent else HoloBorderDim, RoundedCornerShape(8.dp))
                                .clickable { onSetAutoEvalHours(hrs) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${hrs}h", style = MaterialTheme.typography.labelMedium, color = if (selected) accent else TextSecondary)
                        }
                    }
                }
            }

            // Account Logout
            OutlinedButton(
                onClick = { confirmLogout = true },
                border = BorderStroke(1.dp, PenaltyCrimson.copy(alpha = 0.8f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
                    .testTag("settings_logout_button")
            ) {
                Text("LOGOUT OF HUNTER PROFILE", style = MaterialTheme.typography.labelLarge, color = PenaltyCrimson)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (confirmLogout) {
        SystemConfirmDialog(
            title = "Log Out?",
            message = "Your Hunter Level, EXP, SL Coins, Rank, Inventory, and 15-day History remain safely saved on this device.",
            accentColor = GoldCoin,
            onConfirm = {
                confirmLogout = false
                onLogout()
            },
            onDismiss = { confirmLogout = false }
        )
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val accent = LocalSystemAccent.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(PanelNavyElevated)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = MidnightBlack, checkedTrackColor = accent),
            modifier = Modifier.testTag(testTag)
        )
    }
}
