package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// V2.0 Awakening Palette — Deep Midnight, Obsidian, Graphite, Electric Blue, Cyan, Royal Purple, Gold, Silver
val MidnightBlack = Color(0xFF020409)
val ObsidianVoid = Color(0xFF060911)
val GraphiteDark = Color(0xFF111622)
val GraphiteElevated = Color(0xFF161D2C)
val DeepNavy = Color(0xFF080F1E)
val PanelNavy = Color(0xFF0B1426)
val PanelNavyElevated = Color(0xFF101B32)
val PanelGlass = Color(0xE00A101E)

val SystemCyan = Color(0xFF00E5FF)
val ElectricBlue = Color(0xFF3B82F6)
val ManaGlow = Color(0xFF38BDF8)
val IceHolo = Color(0xFFD6F8FF)

val MonarchViolet = Color(0xFF8B5CF6)
val RoyalPurple = Color(0xFFA855F7)
val MetallicGold = Color(0xFFEAB308)
val GoldCoin = Color(0xFFFACC15)
val SubtleSilver = Color(0xFFCBD5E1)
val EmeraldSuccess = Color(0xFF10B981)
val WarningAmber = Color(0xFFF59E0B)
val PenaltyCrimson = Color(0xFFEF4444)

val TextPrimary = Color(0xFFF1F5F9)
val TextSecondary = Color(0xFF94A3B8)
val TextMuted = Color(0xFF64748B)

val HoloBorder = Color(0x6600E5FF)
val HoloBorderDim = Color(0x333B82F6)
val HoloDangerBorder = Color(0x88EF4444)
val HoloGoldBorder = Color(0x99EAB308)
val HoloSilverBorder = Color(0x88CBD5E1)
val HoloPurpleBorder = Color(0x888B5CF6)

// Rarity Colors
val RarityCommon = SubtleSilver
val RarityUncommon = Color(0xFF34D399)
val RarityRare = RoyalPurple
val RarityEpic = SystemCyan
val RarityLegendary = GoldCoin

enum class SystemThemeAccent(val key: String, val label: String, val primary: Color) {
    CYAN_OBSIDIAN("CYAN_OBSIDIAN", "Cyan Obsidian", SystemCyan),
    ROYAL_MONARCH("ROYAL_MONARCH", "Royal Monarch", RoyalPurple),
    GOLD_SOVEREIGN("GOLD_SOVEREIGN", "Gold Sovereign", GoldCoin);

    companion object {
        fun fromKey(key: String): SystemThemeAccent =
            entries.firstOrNull { it.key == key } ?: CYAN_OBSIDIAN
    }
}
