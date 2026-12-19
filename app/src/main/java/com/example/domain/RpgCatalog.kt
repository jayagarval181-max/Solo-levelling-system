package com.example.domain

import com.example.data.local.InventoryItemEntity
import com.example.data.local.RankThresholdEntity
import kotlin.random.Random

enum class ItemRarity(val label: String) {
    COMMON("Common"),
    UNCOMMON("Uncommon"),
    RARE("Rare"),
    EPIC("Epic"),
    LEGENDARY("Legendary")
}

enum class ShopCategory(val title: String) {
    REST("Rest Shop"),
    EXTRA_EXERCISE("Extra Exercise"),
    FOOD_SHOP("Food Shop"),
    MOBILE_TIME("Mobile Time"),
    WORKOUT_REDUCTION("Workout Reduction"),
    WORKOUT_PROTECTION("Workout Protection"),
    SPECIAL_ITEMS("Special Items"),
    SELL("Sell Items")
}

enum class ExerciseCategory(val label: String) {
    CHEST("Chest"),
    BACK("Back"),
    LEGS("Legs"),
    BICEPS("Biceps"),
    FOREARMS("Forearms"),
    CORE("Core")
}

data class ShopProduct(
    val id: String,
    val name: String,
    val description: String,
    val price: Int,
    val category: ShopCategory,
    val durationMinutes: Int = 0,
    val mobileMinutes: Int = 0,
    val exerciseCategory: ExerciseCategory? = null,
    val extraExerciseKey: String? = null,
    val extraExerciseInstructions: String? = null,
    val extraExerciseTarget: String? = null,
    val extraExerciseExp: Int = 22,
    val rewardItemTemplate: InventoryItemEntity? = null,
    val bonusItemTemplate: InventoryItemEntity? = null
)

data class CoreExerciseTemplate(
    val key: String,
    val name: String,
    val details: String,
    val expReward: Int,
    val sortOrder: Int
)

data class RandomMissionTemplate(
    val title: String,
    val description: String,
    val coinReward: Int,
    val expReward: Int
)

data class LevelRewardTemplate(
    val itemId: String?,
    val name: String,
    val rarity: ItemRarity,
    val description: String,
    val valueText: String,
    val coinBonus: Int = 0,
    val itemTemplate: InventoryItemEntity? = null
)

data class DailyLoginRewardDay(
    val dayNumber: Int,
    val title: String,
    val isLootBox: Boolean,
    val coinReward: Int = 0,
    val lootBoxItem: InventoryItemEntity? = null
)

data class RarityProbability(
    val rarity: ItemRarity,
    val percent: Int
)

data class LootBoxOutcome(
    val boxName: String,
    val rarity: ItemRarity,
    val rewardName: String,
    val rewardDescription: String,
    val item: InventoryItemEntity?,
    val bonusCoins: Int = 0
)

data class HunterRankSpec(
    val code: String,
    val title: String,
    val subtitle: String,
    val sortOrder: Int,
    val defaultMinLevel: Int,
    val defaultMinTotalExp: Int,
    val defaultMinMissions: Int,
    val rewardName: String,
    val rewardItem: InventoryItemEntity?,
    val rewardCoins: Int
)

object RpgCatalog {

    val coreDailyExercises = listOf(
        CoreExerciseTemplate(
            key = "push_ups",
            name = "Push-ups",
            details = "3 sets × 12–15 reps • Steady controlled pace",
            expReward = 25,
            sortOrder = 1
        ),
        CoreExerciseTemplate(
            key = "squats",
            name = "Squats",
            details = "3 sets × 15–20 reps • Full controlled depth",
            expReward = 25,
            sortOrder = 2
        ),
        CoreExerciseTemplate(
            key = "leg_raises",
            name = "Leg Raises",
            details = "3 sets × 12 reps • Core engaged, slow lower",
            expReward = 25,
            sortOrder = 3
        ),
        CoreExerciseTemplate(
            key = "mountain_climbers",
            name = "Mountain Climbers",
            details = "3 sets × 30 sec • Rhythmic cadence, neutral spine",
            expReward = 25,
            sortOrder = 4
        ),
        CoreExerciseTemplate(
            key = "plank",
            name = "Plank",
            details = "60 seconds • Tight core, calm steady breathing",
            expReward = 25,
            sortOrder = 5
        )
    )

    val randomMissions = listOf(
        RandomMissionTemplate(
            title = "Agility Sprint",
            description = "Run or jog in place for 1 minute at a comfortable, energized pace.",
            coinReward = 8,
            expReward = 15
        ),
        RandomMissionTemplate(
            title = "Hydration Check",
            description = "Drink a glass of water if you feel thirsty and take three deep breaths.",
            coinReward = 5,
            expReward = 10
        ),
        RandomMissionTemplate(
            title = "Digital Clarity",
            description = "Keep your phone aside for 5 minutes and let your mind recharge.",
            coinReward = 7,
            expReward = 15
        ),
        RandomMissionTemplate(
            title = "Gatekeeping Tidiness",
            description = "Organize your study desk, nightstand, or immediate workspace.",
            coinReward = 9,
            expReward = 18
        ),
        RandomMissionTemplate(
            title = "Reconnaissance Walk",
            description = "Take a short 5-minute walk indoors or outdoors to loosen stiffness.",
            coinReward = 8,
            expReward = 15
        ),
        RandomMissionTemplate(
            title = "Mobility Calibration",
            description = "Spend 2 minutes gently rolling your shoulders, neck, and wrists.",
            coinReward = 6,
            expReward = 12
        ),
        RandomMissionTemplate(
            title = "Quick Useful Quest",
            description = "Complete one small lingering 3-minute task you have been postponing.",
            coinReward = 10,
            expReward = 20
        )
    )

    // --- V2.0 Collectible & Utility Items (All 12 Required Items + Core Gear) ---
    val itemCrystalTool = InventoryItemEntity(
        itemId = "tool_crystal",
        name = "Crystal Tool",
        description = "Precision mana resonator. Use to gain +40 EXP and +15 SL Coins.",
        category = "TOOL",
        rarity = ItemRarity.RARE.name,
        quantity = 1,
        baseValue = 160,
        minSellPrice = 95,
        maxSellPrice = 140,
        isUsable = true,
        isSellable = true,
        effectTag = "CRYSTAL_TOOL_BOOST",
        iconKey = "TOOL"
    )

    val itemManaCrystal = InventoryItemEntity(
        itemId = "crystal_mana",
        name = "Mana Crystal",
        description = "Condensed blue dungeon essence. Use to channel +50 EXP immediately.",
        category = "CRYSTAL",
        rarity = ItemRarity.RARE.name,
        quantity = 1,
        baseValue = 110,
        minSellPrice = 65,
        maxSellPrice = 95,
        isUsable = true,
        isSellable = true,
        effectTag = "GRANT_EXP_50",
        iconKey = "CRYSTAL"
    )

    val itemInstantTeleportStone = InventoryItemEntity(
        itemId = "stone_teleport",
        name = "Instant Teleport Stone",
        description = "Spatial escape relic. Use to immediately clear 1 active penalty safely or gain +35 EXP.",
        category = "SPECIAL",
        rarity = ItemRarity.EPIC.name,
        quantity = 1,
        baseValue = 260,
        minSellPrice = 150,
        maxSellPrice = 225,
        isUsable = true,
        isSellable = true,
        effectTag = "TELEPORT_ESCAPE",
        iconKey = "TELEPORT"
    )

    val itemFireBow = InventoryItemEntity(
        itemId = "weapon_fire_bow",
        name = "Fire Bow",
        description = "Ember-forged Hunter recurve bow humming with crimson mana. Equip in Weapon slot.",
        category = "WEAPON",
        rarity = ItemRarity.EPIC.name,
        quantity = 1,
        baseValue = 360,
        minSellPrice = 210,
        maxSellPrice = 310,
        equipSlot = "WEAPON",
        isUsable = false,
        isSellable = true,
        effectTag = "EQUIP_WEAPON",
        iconKey = "BOW"
    )

    val itemShield = InventoryItemEntity(
        itemId = "equip_shield",
        name = "Shield",
        description = "Tempered mana-forged Hunter buckler. Equip in Shield slot.",
        category = "EQUIPMENT",
        rarity = ItemRarity.RARE.name,
        quantity = 1,
        baseValue = 230,
        minSellPrice = 135,
        maxSellPrice = 200,
        equipSlot = "SHIELD",
        isUsable = false,
        isSellable = true,
        effectTag = "EQUIP_SHIELD",
        iconKey = "SHIELD"
    )

    val itemSilverKey = InventoryItemEntity(
        itemId = "key_silver",
        name = "Silver Key",
        description = "Silver dungeon gate key. Use to unlock +45 SL Coins & +20 EXP.",
        category = "KEY",
        rarity = ItemRarity.UNCOMMON.name,
        quantity = 1,
        baseValue = 75,
        minSellPrice = 42,
        maxSellPrice = 65,
        isUsable = true,
        isSellable = true,
        effectTag = "KEY_SILVER",
        iconKey = "KEY"
    )

    val itemGoldKey = InventoryItemEntity(
        itemId = "key_gold",
        name = "Gold Key",
        description = "Metallic gold dungeon key. Use to unlock +90 SL Coins & +35 EXP.",
        category = "KEY",
        rarity = ItemRarity.RARE.name,
        quantity = 1,
        baseValue = 150,
        minSellPrice = 90,
        maxSellPrice = 135,
        isUsable = true,
        isSellable = true,
        effectTag = "KEY_GOLD",
        iconKey = "KEY"
    )

    val itemDiamondKey = InventoryItemEntity(
        itemId = "key_diamond",
        name = "Diamond Key",
        description = "Prismatic diamond vault key. Use to unlock +140 SL Coins & +50 EXP.",
        category = "KEY",
        rarity = ItemRarity.EPIC.name,
        quantity = 1,
        baseValue = 240,
        minSellPrice = 145,
        maxSellPrice = 215,
        isUsable = true,
        isSellable = true,
        effectTag = "KEY_DIAMOND",
        iconKey = "KEY"
    )

    val itemCrystalKey = InventoryItemEntity(
        itemId = "key_crystal",
        name = "Crystal Key",
        description = "Sovereign crystal resonance key. Use to unlock +220 SL Coins & +80 EXP.",
        category = "KEY",
        rarity = ItemRarity.LEGENDARY.name,
        quantity = 1,
        baseValue = 380,
        minSellPrice = 230,
        maxSellPrice = 340,
        isUsable = true,
        isSellable = true,
        effectTag = "KEY_CRYSTAL",
        iconKey = "KEY"
    )

    val itemSupremeArmor = InventoryItemEntity(
        itemId = "armor_supreme",
        name = "Supreme Armor",
        description = "Obsidian-gold plate forged for apex Hunters. Equip in Armor slot.",
        category = "EQUIPMENT",
        rarity = ItemRarity.LEGENDARY.name,
        quantity = 1,
        baseValue = 580,
        minSellPrice = 350,
        maxSellPrice = 500,
        equipSlot = "ARMOR",
        isUsable = false,
        isSellable = true,
        effectTag = "EQUIP_ARMOR",
        iconKey = "ARMOR"
    )

    val itemSilverLootBox = InventoryItemEntity(
        itemId = "box_silver",
        name = "Silver Loot Box",
        description = "Holographic silver supply chest. Open for a randomized item roll.",
        category = "LOOT_BOX",
        rarity = ItemRarity.RARE.name,
        quantity = 1,
        baseValue = 120,
        minSellPrice = 70,
        maxSellPrice = 105,
        isUsable = true,
        isSellable = true,
        effectTag = "OPEN_SILVER_BOX",
        iconKey = "BOX_SILVER"
    )

    val itemGoldLootBox = InventoryItemEntity(
        itemId = "box_gold",
        name = "Gold Loot Box",
        description = "Radiant metallic gold chest containing high-rarity Hunter gear & relics.",
        category = "LOOT_BOX",
        rarity = ItemRarity.LEGENDARY.name,
        quantity = 1,
        baseValue = 280,
        minSellPrice = 165,
        maxSellPrice = 245,
        isUsable = true,
        isSellable = true,
        effectTag = "OPEN_GOLD_BOX",
        iconKey = "BOX_GOLD"
    )

    val itemHealingPotion = InventoryItemEntity(
        itemId = "potion_healing_minor",
        name = "Healing Potion",
        description = "Restores Hunter vitality. Use to gain +25 EXP immediately.",
        category = "POTION",
        rarity = ItemRarity.COMMON.name,
        quantity = 1,
        baseValue = 40,
        minSellPrice = 20,
        maxSellPrice = 34,
        isUsable = true,
        isSellable = true,
        effectTag = "GRANT_EXP_25",
        iconKey = "POTION"
    )

    val itemMysteryCrystal = InventoryItemEntity(
        itemId = "crystal_mystery",
        name = "Mystery Crystal",
        description = "Unstable dimensional shard. Open for 40–100 SL Coins & +15 EXP.",
        category = "CRYSTAL",
        rarity = ItemRarity.EPIC.name,
        quantity = 1,
        baseValue = 150,
        minSellPrice = 85,
        maxSellPrice = 135,
        isUsable = true,
        isSellable = true,
        effectTag = "MYSTERY_BOX",
        iconKey = "MYSTERY"
    )

    val itemKasakaFang = InventoryItemEntity(
        itemId = "weapon_kasaka_fang",
        name = "Kasaka's Venom Fang",
        description = "Sleek cobalt-edged Hunter dagger. Equip in Weapon slot.",
        category = "WEAPON",
        rarity = ItemRarity.RARE.name,
        quantity = 1,
        baseValue = 240,
        minSellPrice = 135,
        maxSellPrice = 205,
        equipSlot = "WEAPON",
        isUsable = false,
        isSellable = true,
        effectTag = "EQUIP_WEAPON",
        iconKey = "DAGGER"
    )

    val itemShadowCloak = InventoryItemEntity(
        itemId = "armor_shadow_cloak",
        name = "Shadow Vanguard Cloak",
        description = "Dark navy battle mantle woven with holographic threads.",
        category = "EQUIPMENT",
        rarity = ItemRarity.EPIC.name,
        quantity = 1,
        baseValue = 320,
        minSellPrice = 180,
        maxSellPrice = 275,
        equipSlot = "ARMOR",
        isUsable = false,
        isSellable = true,
        effectTag = "EQUIP_ARMOR",
        iconKey = "ARMOR"
    )

    val itemMonarchRing = InventoryItemEntity(
        itemId = "acc_monarch_ring",
        name = "Ring of Resonance",
        description = "Prestigious signet ring worn by high-ranking Hunters.",
        category = "EQUIPMENT",
        rarity = ItemRarity.LEGENDARY.name,
        quantity = 1,
        baseValue = 480,
        minSellPrice = 280,
        maxSellPrice = 420,
        equipSlot = "ACCESSORY",
        isUsable = false,
        isSellable = true,
        effectTag = "EQUIP_ACCESSORY",
        iconKey = "RING"
    )

    val itemKnightKiller = InventoryItemEntity(
        itemId = "weapon_knight_killer",
        name = "Knight Killer Edge",
        description = "Masterwork twin-bevel Hunter blade forged for S-Rank trials.",
        category = "WEAPON",
        rarity = ItemRarity.LEGENDARY.name,
        quantity = 1,
        baseValue = 520,
        minSellPrice = 310,
        maxSellPrice = 450,
        equipSlot = "WEAPON",
        isUsable = false,
        isSellable = true,
        effectTag = "EQUIP_WEAPON",
        iconKey = "SWORD"
    )

    val starterInventory = listOf(
        itemHealingPotion,
        InventoryItemEntity(
            itemId = "weapon_bronze_dagger",
            name = "Trainee's Steel Dagger",
            description = "Standard Hunter sidearm issued upon Awakening. Equip in Weapon slot.",
            category = "WEAPON",
            rarity = ItemRarity.COMMON.name,
            quantity = 1,
            baseValue = 80,
            minSellPrice = 42,
            maxSellPrice = 68,
            equipSlot = "WEAPON",
            isEquipped = true,
            isUsable = false,
            isSellable = true,
            effectTag = "EQUIP_WEAPON",
            iconKey = "DAGGER"
        )
    )

    // --- Part 3: 7-Day Daily Login Reward Schedule ---
    val weeklyLoginRewards = listOf(
        DailyLoginRewardDay(1, "20 SL Coins", isLootBox = false, coinReward = 20),
        DailyLoginRewardDay(2, "30 SL Coins", isLootBox = false, coinReward = 30),
        DailyLoginRewardDay(3, "40 SL Coins", isLootBox = false, coinReward = 40),
        DailyLoginRewardDay(4, "50 SL Coins", isLootBox = false, coinReward = 50),
        DailyLoginRewardDay(5, "70 SL Coins", isLootBox = false, coinReward = 70),
        DailyLoginRewardDay(6, "Silver Loot Box", isLootBox = true, lootBoxItem = itemSilverLootBox),
        DailyLoginRewardDay(7, "Gold Loot Box", isLootBox = true, lootBoxItem = itemGoldLootBox)
    )

    // --- Part 4: Configurable Loot Box Probabilities & Pools ---
    val silverBoxProbabilities = listOf(
        RarityProbability(ItemRarity.COMMON, 45),
        RarityProbability(ItemRarity.UNCOMMON, 30),
        RarityProbability(ItemRarity.RARE, 18),
        RarityProbability(ItemRarity.EPIC, 6),
        RarityProbability(ItemRarity.LEGENDARY, 1)
    )

    val goldBoxProbabilities = listOf(
        RarityProbability(ItemRarity.UNCOMMON, 25),
        RarityProbability(ItemRarity.RARE, 38),
        RarityProbability(ItemRarity.EPIC, 25),
        RarityProbability(ItemRarity.LEGENDARY, 12)
    )

    private val itemsByRarity: Map<ItemRarity, List<InventoryItemEntity>> = mapOf(
        ItemRarity.COMMON to listOf(itemHealingPotion),
        ItemRarity.UNCOMMON to listOf(itemSilverKey),
        ItemRarity.RARE to listOf(itemCrystalTool, itemManaCrystal, itemShield, itemGoldKey, itemKasakaFang),
        ItemRarity.EPIC to listOf(itemInstantTeleportStone, itemFireBow, itemDiamondKey, itemMysteryCrystal, itemShadowCloak),
        ItemRarity.LEGENDARY to listOf(itemCrystalKey, itemSupremeArmor, itemMonarchRing, itemKnightKiller)
    )

    fun rollLootBox(isGoldBox: Boolean, random: Random = Random.Default): LootBoxOutcome {
        val probs = if (isGoldBox) goldBoxProbabilities else silverBoxProbabilities
        val totalWeight = probs.sumOf { it.percent }
        var roll = random.nextInt(totalWeight)
        var chosenRarity = probs.last().rarity
        for (entry in probs) {
            if (roll < entry.percent) {
                chosenRarity = entry.rarity
                break
            }
            roll -= entry.percent
        }

        val candidates = itemsByRarity[chosenRarity].orEmpty()
        val chosenItem = candidates[random.nextInt(candidates.size)]
        val bonusCoins = if (isGoldBox) random.nextInt(15, 45) else random.nextInt(5, 20)

        return LootBoxOutcome(
            boxName = if (isGoldBox) "Gold Loot Box" else "Silver Loot Box",
            rarity = chosenRarity,
            rewardName = chosenItem.name,
            rewardDescription = "${chosenItem.description} (+$bonusCoins bonus SL Coins)",
            item = chosenItem,
            bonusCoins = bonusCoins
        )
    }

    // --- Part 5: Updated Shop Catalog ---
    val shopProducts = listOf(
        // 1. REST SHOP (10 varieties — 5 min to 3 hours)
        ShopProduct(
            id = "rest_5",
            name = "5-Minute Rest",
            description = "Activate a 5-minute System-sanctioned recovery timer.",
            price = 15,
            category = ShopCategory.REST,
            durationMinutes = 5
        ),
        ShopProduct(
            id = "rest_10",
            name = "10-Minute Rest",
            description = "Activate a 10-minute deep breath & cooldown timer.",
            price = 25,
            category = ShopCategory.REST,
            durationMinutes = 10
        ),
        ShopProduct(
            id = "rest_15",
            name = "15-Minute Rest",
            description = "Activate a 15-minute full stamina restoration timer.",
            price = 35,
            category = ShopCategory.REST,
            durationMinutes = 15
        ),
        ShopProduct(
            id = "rest_20",
            name = "20-Minute Rest",
            description = "Activate a 20-minute balanced recovery break between focus blocks.",
            price = 45,
            category = ShopCategory.REST,
            durationMinutes = 20
        ),
        ShopProduct(
            id = "rest_30",
            name = "30-Minute Rest",
            description = "Activate a 30-minute recharge timer for calm rest or light stretching.",
            price = 65,
            category = ShopCategory.REST,
            durationMinutes = 30
        ),
        ShopProduct(
            id = "rest_45",
            name = "45-Minute Rest",
            description = "Activate a 45-minute restorative break timer for steady recovery.",
            price = 90,
            category = ShopCategory.REST,
            durationMinutes = 45
        ),
        ShopProduct(
            id = "rest_60",
            name = "1-Hour Rest",
            description = "Activate a 60-minute deep recovery block to reset energy and focus.",
            price = 115,
            category = ShopCategory.REST,
            durationMinutes = 60
        ),
        ShopProduct(
            id = "rest_90",
            name = "1.5-Hour Rest",
            description = "Activate a 90-minute extended recovery timer after demanding days.",
            price = 165,
            category = ShopCategory.REST,
            durationMinutes = 90
        ),
        ShopProduct(
            id = "rest_120",
            name = "2-Hour Rest",
            description = "Activate a 2-hour restorative pause to recover comfortably.",
            price = 210,
            category = ShopCategory.REST,
            durationMinutes = 120
        ),
        ShopProduct(
            id = "rest_180",
            name = "3-Hour Rest",
            description = "Activate a 3-hour major recovery session for complete personal rest.",
            price = 295,
            category = ShopCategory.REST,
            durationMinutes = 180
        ),

        // 2. MOBILE TIME SHOP (11 varieties — 10 min to 5 hours, preserving existing IDs/prices)
        ShopProduct(
            id = "mobile_10",
            name = "Mobile Time – 10 Minutes",
            description = "Add 10 minutes to your personal Mobile Time allowance timer.",
            price = 22,
            category = ShopCategory.MOBILE_TIME,
            mobileMinutes = 10
        ),
        ShopProduct(
            id = "mobile_15",
            name = "Mobile Time – 15 Minutes",
            description = "Add 15 minutes to your personal Mobile Time allowance timer.",
            price = 30,
            category = ShopCategory.MOBILE_TIME,
            mobileMinutes = 15
        ),
        ShopProduct(
            id = "mobile_20",
            name = "Mobile Time – 20 Minutes",
            description = "Add 20 minutes to your personal Mobile Time allowance timer.",
            price = 38,
            category = ShopCategory.MOBILE_TIME,
            mobileMinutes = 20
        ),
        ShopProduct(
            id = "mobile_30",
            name = "Mobile Time – 30 Minutes",
            description = "Add 30 minutes to your personal Mobile Time allowance timer.",
            price = 55,
            category = ShopCategory.MOBILE_TIME,
            mobileMinutes = 30
        ),
        ShopProduct(
            id = "mobile_60",
            name = "Mobile Time – 60 Minutes",
            description = "Add 60 minutes (1 hour) to your personal Mobile Time allowance timer.",
            price = 95,
            category = ShopCategory.MOBILE_TIME,
            mobileMinutes = 60
        ),
        ShopProduct(
            id = "mobile_90",
            name = "Mobile Time – 1.5 Hours",
            description = "Add 90 minutes (1.5 hours) to your personal Mobile Time allowance timer.",
            price = 135,
            category = ShopCategory.MOBILE_TIME,
            mobileMinutes = 90
        ),
        ShopProduct(
            id = "mobile_120",
            name = "Mobile Time – 2 Hours",
            description = "Add 120 minutes (2 hours) to your personal Mobile Time allowance timer.",
            price = 175,
            category = ShopCategory.MOBILE_TIME,
            mobileMinutes = 120
        ),
        ShopProduct(
            id = "mobile_150",
            name = "Mobile Time – 2.5 Hours",
            description = "Add 150 minutes (2.5 hours) to your personal Mobile Time allowance timer.",
            price = 215,
            category = ShopCategory.MOBILE_TIME,
            mobileMinutes = 150
        ),
        ShopProduct(
            id = "mobile_180",
            name = "Mobile Time – 3 Hours",
            description = "Add 180 minutes (3 hours) to your personal Mobile Time allowance timer.",
            price = 250,
            category = ShopCategory.MOBILE_TIME,
            mobileMinutes = 180
        ),
        ShopProduct(
            id = "mobile_240",
            name = "Mobile Time – 4 Hours",
            description = "Add 240 minutes (4 hours) to your personal Mobile Time allowance timer.",
            price = 320,
            category = ShopCategory.MOBILE_TIME,
            mobileMinutes = 240
        ),
        ShopProduct(
            id = "mobile_300",
            name = "Mobile Time – 5 Hours",
            description = "Add 300 minutes (5 hours) to your personal Mobile Time allowance timer.",
            price = 385,
            category = ShopCategory.MOBILE_TIME,
            mobileMinutes = 300
        ),

        // 3. FOOD SHOP (12 optional real-life reward coupons — zero mandatory diet rules)
        ShopProduct(
            id = "treat_tea",
            name = "One-Time Tea Reward",
            description = "Optional warm tea break voucher. Stored in Inventory until redeemed.",
            price = 30,
            category = ShopCategory.FOOD_SHOP,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "treat_tea",
                name = "One-Time Tea Reward",
                description = "A calm cup of tea earned through consistent effort. Optional one-time treat.",
                category = "REWARD_TREAT",
                rarity = ItemRarity.COMMON.name,
                quantity = 1,
                baseValue = 30,
                minSellPrice = 15,
                maxSellPrice = 24,
                isUsable = true,
                isSellable = true,
                effectTag = "TEA_TREAT",
                iconKey = "TEA"
            )
        ),
        ShopProduct(
            id = "treat_favorite_drink",
            name = "Favorite Drink Reward",
            description = "Optional one-time voucher for any favorite juice, smoothie, or cold drink.",
            price = 32,
            category = ShopCategory.FOOD_SHOP,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "treat_favorite_drink",
                name = "Favorite Drink Reward",
                description = "Redeem optionally for your preferred refreshing beverage.",
                category = "REWARD_TREAT",
                rarity = ItemRarity.COMMON.name,
                quantity = 1,
                baseValue = 32,
                minSellPrice = 16,
                maxSellPrice = 25,
                isUsable = true,
                isSellable = true,
                effectTag = "DRINK_TREAT",
                iconKey = "POTION"
            )
        ),
        ShopProduct(
            id = "treat_coffee",
            name = "Artisan Brew Token",
            description = "Optional specialty coffee, matcha, or cocoa reward voucher.",
            price = 35,
            category = ShopCategory.FOOD_SHOP,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "treat_coffee",
                name = "Artisan Brew Token",
                description = "Redeem anytime for a favorite warm beverage.",
                category = "REWARD_TREAT",
                rarity = ItemRarity.COMMON.name,
                quantity = 1,
                baseValue = 35,
                minSellPrice = 18,
                maxSellPrice = 28,
                isUsable = true,
                isSellable = true,
                effectTag = "BREW_TREAT",
                iconKey = "COFFEE"
            )
        ),
        ShopProduct(
            id = "treat_snack",
            name = "Favorite Snack Reward",
            description = "Optional one-time coupon for a small favorite snack between tasks.",
            price = 40,
            category = ShopCategory.FOOD_SHOP,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "treat_snack",
                name = "Favorite Snack Reward",
                description = "Enjoy a favorite light snack as a mindful reward coupon.",
                category = "REWARD_TREAT",
                rarity = ItemRarity.COMMON.name,
                quantity = 1,
                baseValue = 40,
                minSellPrice = 20,
                maxSellPrice = 32,
                isUsable = true,
                isSellable = true,
                effectTag = "SNACK_TREAT",
                iconKey = "FOOD"
            )
        ),
        ShopProduct(
            id = "treat_sweet",
            name = "One-Time Sweet Reward",
            description = "Optional sweet treat token. Guilt-free reward stored in Inventory.",
            price = 45,
            category = ShopCategory.FOOD_SHOP,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "treat_sweet",
                name = "One-Time Sweet Reward",
                description = "Enjoy a favorite snack or sweet mindfully as a milestone treat.",
                category = "REWARD_TREAT",
                rarity = ItemRarity.UNCOMMON.name,
                quantity = 1,
                baseValue = 45,
                minSellPrice = 22,
                maxSellPrice = 36,
                isUsable = true,
                isSellable = true,
                effectTag = "SWEET_TREAT",
                iconKey = "SWEET"
            )
        ),
        ShopProduct(
            id = "treat_ice_cream",
            name = "Ice Cream Reward",
            description = "Optional one-time coupon for a chilled scoop, bar, or frozen treat.",
            price = 50,
            category = ShopCategory.FOOD_SHOP,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "treat_ice_cream",
                name = "Ice Cream Reward",
                description = "Redeem optionally for your favorite ice cream or gelato treat.",
                category = "REWARD_TREAT",
                rarity = ItemRarity.UNCOMMON.name,
                quantity = 1,
                baseValue = 50,
                minSellPrice = 25,
                maxSellPrice = 40,
                isUsable = true,
                isSellable = true,
                effectTag = "ICE_CREAM_TREAT",
                iconKey = "SWEET"
            )
        ),
        ShopProduct(
            id = "treat_junk_food",
            name = "One-Time Junk Food Reward",
            description = "Optional savory cheat-snack voucher. No restrictions on normal meals.",
            price = 60,
            category = ShopCategory.FOOD_SHOP,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "treat_junk_food",
                name = "One-Time Junk Food Reward",
                description = "Optional enjoyment treat voucher for your favorite savory snack or burger.",
                category = "REWARD_TREAT",
                rarity = ItemRarity.UNCOMMON.name,
                quantity = 1,
                baseValue = 60,
                minSellPrice = 30,
                maxSellPrice = 48,
                isUsable = true,
                isSellable = true,
                effectTag = "JUNK_TREAT",
                iconKey = "FOOD"
            )
        ),
        ShopProduct(
            id = "treat_dessert",
            name = "Dessert Reward",
            description = "Optional one-time voucher for cake, pastry, or a favorite plated dessert.",
            price = 65,
            category = ShopCategory.FOOD_SHOP,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "treat_dessert",
                name = "Dessert Reward",
                description = "Celebrate progress with one optional dessert coupon of your choice.",
                category = "REWARD_TREAT",
                rarity = ItemRarity.RARE.name,
                quantity = 1,
                baseValue = 65,
                minSellPrice = 32,
                maxSellPrice = 52,
                isUsable = true,
                isSellable = true,
                effectTag = "DESSERT_TREAT",
                iconKey = "SWEET"
            )
        ),
        ShopProduct(
            id = "treat_mystery_food",
            name = "Mystery Food Reward",
            description = "Surprise coupon! Use from Inventory to roll a random Food Shop reward voucher.",
            price = 70,
            category = ShopCategory.FOOD_SHOP,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "treat_mystery_food",
                name = "Mystery Food Reward",
                description = "Open from Inventory to receive 1 random optional treat coupon plus +10 EXP.",
                category = "REWARD_TREAT",
                rarity = ItemRarity.RARE.name,
                quantity = 1,
                baseValue = 70,
                minSellPrice = 35,
                maxSellPrice = 56,
                isUsable = true,
                isSellable = true,
                effectTag = "MYSTERY_FOOD_TREAT",
                iconKey = "MYSTERY"
            )
        ),
        ShopProduct(
            id = "treat_breakfast",
            name = "Breakfast Reward",
            description = "Optional one-time coupon for a special morning breakfast treat.",
            price = 75,
            category = ShopCategory.FOOD_SHOP,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "treat_breakfast",
                name = "Breakfast Reward",
                description = "Enjoy a relaxed, upgraded breakfast of your choice as a Hunter reward.",
                category = "REWARD_TREAT",
                rarity = ItemRarity.RARE.name,
                quantity = 1,
                baseValue = 75,
                minSellPrice = 38,
                maxSellPrice = 60,
                isUsable = true,
                isSellable = true,
                effectTag = "BREAKFAST_TREAT",
                iconKey = "COFFEE"
            )
        ),
        ShopProduct(
            id = "treat_special_meal",
            name = "Special Meal Reward",
            description = "Optional one-time voucher for a favorite home-cooked or takeout meal.",
            price = 95,
            category = ShopCategory.FOOD_SHOP,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "treat_special_meal",
                name = "Special Meal Reward",
                description = "Redeem for one memorable meal earned through consistent discipline.",
                category = "REWARD_TREAT",
                rarity = ItemRarity.EPIC.name,
                quantity = 1,
                baseValue = 95,
                minSellPrice = 48,
                maxSellPrice = 76,
                isUsable = true,
                isSellable = true,
                effectTag = "SPECIAL_MEAL_TREAT",
                iconKey = "FOOD"
            )
        ),
        ShopProduct(
            id = "treat_premium_food",
            name = "Premium Food Reward",
            description = "Optional grand reward coupon for a special restaurant or celebration feast.",
            price = 130,
            category = ShopCategory.FOOD_SHOP,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "treat_premium_food",
                name = "Premium Food Reward",
                description = "Top-tier optional culinary reward coupon earned by dedicated Hunters.",
                category = "REWARD_TREAT",
                rarity = ItemRarity.LEGENDARY.name,
                quantity = 1,
                baseValue = 130,
                minSellPrice = 65,
                maxSellPrice = 104,
                isUsable = true,
                isSellable = true,
                effectTag = "PREMIUM_FOOD_TREAT",
                iconKey = "RING"
            )
        ),

        // 4. EXTRA EXERCISE SHOP — CHEST
        ShopProduct(
            id = "extra_standard_pushups",
            name = "Standard Push-ups (Bonus Set)",
            description = "Extra chest volume set to sharpen upper-body pressing strength.",
            price = 55,
            category = ShopCategory.EXTRA_EXERCISE,
            exerciseCategory = ExerciseCategory.CHEST,
            extraExerciseKey = "extra_standard_pushups",
            extraExerciseInstructions = "Hands shoulder-width apart, body rigid, lower chest smoothly near floor.",
            extraExerciseTarget = "3 sets × 12 reps",
            extraExerciseExp = 24
        ),
        ShopProduct(
            id = "extra_wide_pushups",
            name = "Wide Push-ups",
            description = "Wider hand placement emphasizing outer pectoral engagement.",
            price = 65,
            category = ShopCategory.EXTRA_EXERCISE,
            exerciseCategory = ExerciseCategory.CHEST,
            extraExerciseKey = "wide_pushups",
            extraExerciseInstructions = "Place hands wider than shoulders, keep elbows at ~45°, press steadily.",
            extraExerciseTarget = "3 sets × 12 reps",
            extraExerciseExp = 26
        ),
        ShopProduct(
            id = "extra_incline_pushups",
            name = "Incline Push-ups",
            description = "Elevated-hand push-up variation great for clean form & endurance.",
            price = 50,
            category = ShopCategory.EXTRA_EXERCISE,
            exerciseCategory = ExerciseCategory.CHEST,
            extraExerciseKey = "incline_pushups",
            extraExerciseInstructions = "Hands on sturdy bench or counter, brace core, lower chest to edge.",
            extraExerciseTarget = "3 sets × 15 reps",
            extraExerciseExp = 22
        ),

        // EXTRA EXERCISE SHOP — BACK
        ShopProduct(
            id = "extra_superman",
            name = "Superman Exercise",
            description = "Posterior chain & lower-back stabilizer drill.",
            price = 60,
            category = ShopCategory.EXTRA_EXERCISE,
            exerciseCategory = ExerciseCategory.BACK,
            extraExerciseKey = "superman_exercise",
            extraExerciseInstructions = "Lie prone, gently lift chest and legs together for 2 seconds, lower slowly.",
            extraExerciseTarget = "3 sets × 12 reps",
            extraExerciseExp = 24
        ),
        ShopProduct(
            id = "extra_bird_dog",
            name = "Bird Dog",
            description = "Spine stability and anti-rotation back control exercise.",
            price = 55,
            category = ShopCategory.EXTRA_EXERCISE,
            exerciseCategory = ExerciseCategory.BACK,
            extraExerciseKey = "bird_dog",
            extraExerciseInstructions = "On all fours, extend opposite arm and leg smoothly while keeping hips level.",
            extraExerciseTarget = "3 sets × 10 reps/side",
            extraExerciseExp = 22
        ),

        // EXTRA EXERCISE SHOP — LEGS
        ShopProduct(
            id = "extra_bonus_squats",
            name = "Sumo Squats",
            description = "Wide-stance squat variation targeting quads, glutes, and adductors.",
            price = 60,
            category = ShopCategory.EXTRA_EXERCISE,
            exerciseCategory = ExerciseCategory.LEGS,
            extraExerciseKey = "sumo_squats",
            extraExerciseInstructions = "Feet wider than shoulders, toes slightly out, track knees over toes.",
            extraExerciseTarget = "3 sets × 15 reps",
            extraExerciseExp = 25
        ),
        ShopProduct(
            id = "extra_lunges",
            name = "Lunges",
            description = "Single-leg balance and lower-body strength builder.",
            price = 65,
            category = ShopCategory.EXTRA_EXERCISE,
            exerciseCategory = ExerciseCategory.LEGS,
            extraExerciseKey = "lunges",
            extraExerciseInstructions = "Step forward with upright torso, lower back knee softly, push through front heel.",
            extraExerciseTarget = "3 sets × 10 reps/leg",
            extraExerciseExp = 26
        ),
        ShopProduct(
            id = "extra_calf_raises",
            name = "Calf Raises",
            description = "Lower-leg and ankle resilience exercise.",
            price = 50,
            category = ShopCategory.EXTRA_EXERCISE,
            exerciseCategory = ExerciseCategory.LEGS,
            extraExerciseKey = "calf_raises",
            extraExerciseInstructions = "Rise slowly onto balls of feet, pause 1 second at top, lower with control.",
            extraExerciseTarget = "3 sets × 20 reps",
            extraExerciseExp = 20
        ),
        ShopProduct(
            id = "extra_glute_bridges",
            name = "Glute Bridges",
            description = "Hip extension and posterior chain activation drill.",
            price = 60,
            category = ShopCategory.EXTRA_EXERCISE,
            exerciseCategory = ExerciseCategory.LEGS,
            extraExerciseKey = "glute_bridges",
            extraExerciseInstructions = "Lie supine with knees bent, drive through heels, squeeze glutes at top.",
            extraExerciseTarget = "3 sets × 15 reps",
            extraExerciseExp = 24
        ),

        // EXTRA EXERCISE SHOP — BICEPS
        ShopProduct(
            id = "extra_towel_curls",
            name = "Resistance Towel / Band Curls",
            description = "Controlled resistance curl using an exercise band or isometric towel.",
            price = 65,
            category = ShopCategory.EXTRA_EXERCISE,
            exerciseCategory = ExerciseCategory.BICEPS,
            extraExerciseKey = "bicep_resistance_curls",
            extraExerciseInstructions = "Keep elbows pinned to sides, curl smoothly with steady tension.",
            extraExerciseTarget = "3 sets × 12 reps",
            extraExerciseExp = 24
        ),
        ShopProduct(
            id = "extra_isometric_bicep",
            name = "Isometric Bicep Holds",
            description = "Peak-contraction arm strength builder requiring zero weights.",
            price = 55,
            category = ShopCategory.EXTRA_EXERCISE,
            exerciseCategory = ExerciseCategory.BICEPS,
            extraExerciseKey = "isometric_bicep_holds",
            extraExerciseInstructions = "Flex elbows to 90° against steady self-resistance or band tension.",
            extraExerciseTarget = "3 sets × 25 sec",
            extraExerciseExp = 22
        ),

        // EXTRA EXERCISE SHOP — FOREARMS
        ShopProduct(
            id = "extra_wrist_curls",
            name = "Wrist Curls",
            description = "Targeted wrist flexor and forearm grip conditioning.",
            price = 55,
            category = ShopCategory.EXTRA_EXERCISE,
            exerciseCategory = ExerciseCategory.FOREARMS,
            extraExerciseKey = "wrist_curls",
            extraExerciseInstructions = "Rest forearms on thighs, curl light water bottles or band through full wrist range.",
            extraExerciseTarget = "3 sets × 15 reps",
            extraExerciseExp = 22
        ),
        ShopProduct(
            id = "extra_farmer_holds",
            name = "Farmer Holds",
            description = "Grip endurance and posture hold using household bags or light weights.",
            price = 65,
            category = ShopCategory.EXTRA_EXERCISE,
            exerciseCategory = ExerciseCategory.FOREARMS,
            extraExerciseKey = "farmer_holds",
            extraExerciseInstructions = "Stand tall, shoulders back, hold balanced bags firmly at sides.",
            extraExerciseTarget = "3 sets × 35 sec",
            extraExerciseExp = 25
        ),
        ShopProduct(
            id = "extra_dead_hang",
            name = "Dead Hang",
            description = "Shoulder decompression and hanging grip stamina.",
            price = 70,
            category = ShopCategory.EXTRA_EXERCISE,
            exerciseCategory = ExerciseCategory.FOREARMS,
            extraExerciseKey = "dead_hang",
            extraExerciseInstructions = "Grip pull-up bar firmly, keep shoulders gently engaged, breathe steadily.",
            extraExerciseTarget = "2 sets × 30 sec",
            extraExerciseExp = 26
        ),

        // EXTRA EXERCISE SHOP — CORE
        ShopProduct(
            id = "extra_crunches",
            name = "Crunches",
            description = "Focused upper-abdominal contraction exercise.",
            price = 55,
            category = ShopCategory.EXTRA_EXERCISE,
            exerciseCategory = ExerciseCategory.CORE,
            extraExerciseKey = "crunches",
            extraExerciseInstructions = "Knees bent, curl shoulder blades gently off floor without pulling neck.",
            extraExerciseTarget = "3 sets × 20 reps",
            extraExerciseExp = 22
        ),
        ShopProduct(
            id = "extra_situps",
            name = "Sit-ups",
            description = "Full-range core flexion exercise.",
            price = 60,
            category = ShopCategory.EXTRA_EXERCISE,
            exerciseCategory = ExerciseCategory.CORE,
            extraExerciseKey = "sit_ups",
            extraExerciseInstructions = "Anchor feet lightly, engage abs to sit upright with smooth control.",
            extraExerciseTarget = "3 sets × 15 reps",
            extraExerciseExp = 24
        ),
        ShopProduct(
            id = "extra_bicycle_crunches",
            name = "Bicycle Crunches",
            description = "Oblique and deep-core rotational endurance drill.",
            price = 65,
            category = ShopCategory.EXTRA_EXERCISE,
            exerciseCategory = ExerciseCategory.CORE,
            extraExerciseKey = "bicycle_crunches",
            extraExerciseInstructions = "Alternate opposite elbow toward knee slowly while extending other leg.",
            extraExerciseTarget = "3 sets × 16 reps",
            extraExerciseExp = 25
        ),

        // 5. WORKOUT REDUCTION PASS (10 varieties — single-use tiers, bundles & perk passes)
        ShopProduct(
            id = "pass_workout_reduction_light",
            name = "Light Reduction Pass",
            description = "Reduces today's required core workout exercises by 1 (safe min 3/5).",
            price = 130,
            category = ShopCategory.WORKOUT_REDUCTION,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "pass_workout_reduction_light",
                name = "Light Reduction Pass",
                description = "Activate from Inventory to reduce today's core workout target by 1.",
                category = "PASS",
                rarity = ItemRarity.UNCOMMON.name,
                quantity = 1,
                baseValue = 130,
                minSellPrice = 65,
                maxSellPrice = 104,
                isUsable = true,
                isSellable = true,
                effectTag = "WORKOUT_REDUCTION_1",
                iconKey = "REDUCTION"
            )
        ),
        ShopProduct(
            id = "pass_workout_reduction",
            name = "Workout Reduction Pass",
            description = "Reduces today's required core workout exercises by 2 (down to safe min 3/5).",
            price = 220,
            category = ShopCategory.WORKOUT_REDUCTION,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "pass_workout_reduction",
                name = "Workout Reduction Pass",
                description = "Activate from Inventory to reduce today's mandatory core workout target by 2.",
                category = "PASS",
                rarity = ItemRarity.RARE.name,
                quantity = 1,
                baseValue = 220,
                minSellPrice = 110,
                maxSellPrice = 175,
                isUsable = true,
                isSellable = true,
                effectTag = "WORKOUT_REDUCTION",
                iconKey = "REDUCTION"
            )
        ),
        ShopProduct(
            id = "pack_reduction_light_2",
            name = "Duo Light Reduction Pack",
            description = "Bundle of 2 Light Reduction Passes (-1 exercise each, saved in Inventory).",
            price = 240,
            category = ShopCategory.WORKOUT_REDUCTION,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "pass_workout_reduction_light",
                name = "Light Reduction Pass",
                description = "Activate from Inventory to reduce today's core workout target by 1.",
                category = "PASS",
                rarity = ItemRarity.UNCOMMON.name,
                quantity = 2,
                baseValue = 130,
                minSellPrice = 65,
                maxSellPrice = 104,
                isUsable = true,
                isSellable = true,
                effectTag = "WORKOUT_REDUCTION_1",
                iconKey = "REDUCTION"
            )
        ),
        ShopProduct(
            id = "pass_reduction_focus_trim",
            name = "Focus Trim Pass",
            description = "Reduces today's core workout target by 2 and grants +15 bonus EXP when activated.",
            price = 245,
            category = ShopCategory.WORKOUT_REDUCTION,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "pass_reduction_focus_trim",
                name = "Focus Trim Pass",
                description = "Reduces today's core target by 2 (safe min 3/5) and awards +15 EXP.",
                category = "PASS",
                rarity = ItemRarity.RARE.name,
                quantity = 1,
                baseValue = 245,
                minSellPrice = 120,
                maxSellPrice = 190,
                isUsable = true,
                isSellable = true,
                effectTag = "WORKOUT_REDUCTION_EXP",
                iconKey = "REDUCTION"
            )
        ),
        ShopProduct(
            id = "pass_reduction_recovery_edge",
            name = "Rebate Reduction Pass",
            description = "Reduces today's core workout target by 2 and refunds +25 SL Coins upon use.",
            price = 260,
            category = ShopCategory.WORKOUT_REDUCTION,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "pass_reduction_recovery_edge",
                name = "Rebate Reduction Pass",
                description = "Reduces today's core target by 2 (safe min 3/5) and refunds +25 SL Coins.",
                category = "PASS",
                rarity = ItemRarity.RARE.name,
                quantity = 1,
                baseValue = 260,
                minSellPrice = 130,
                maxSellPrice = 200,
                isUsable = true,
                isSellable = true,
                effectTag = "WORKOUT_REDUCTION_COIN",
                iconKey = "REDUCTION"
            )
        ),
        ShopProduct(
            id = "pack_reduction_light_3",
            name = "Trio Light Reduction Pack",
            description = "Bundle of 3 Light Reduction Passes (-1 exercise each) at a bulk discount.",
            price = 345,
            category = ShopCategory.WORKOUT_REDUCTION,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "pass_workout_reduction_light",
                name = "Light Reduction Pass",
                description = "Activate from Inventory to reduce today's core workout target by 1.",
                category = "PASS",
                rarity = ItemRarity.RARE.name,
                quantity = 3,
                baseValue = 130,
                minSellPrice = 65,
                maxSellPrice = 104,
                isUsable = true,
                isSellable = true,
                effectTag = "WORKOUT_REDUCTION_1",
                iconKey = "REDUCTION"
            )
        ),
        ShopProduct(
            id = "pack_reduction_core_2",
            name = "Duo Core Reduction Pack",
            description = "Bundle of 2 Workout Reduction Passes (-2 exercises each, saved in Inventory).",
            price = 400,
            category = ShopCategory.WORKOUT_REDUCTION,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "pass_workout_reduction",
                name = "Workout Reduction Pass",
                description = "Activate from Inventory to reduce today's mandatory core workout target by 2.",
                category = "PASS",
                rarity = ItemRarity.EPIC.name,
                quantity = 2,
                baseValue = 220,
                minSellPrice = 110,
                maxSellPrice = 175,
                isUsable = true,
                isSellable = true,
                effectTag = "WORKOUT_REDUCTION",
                iconKey = "REDUCTION"
            )
        ),
        ShopProduct(
            id = "pack_reduction_light_5",
            name = "Weekly Flex Bundle",
            description = "Stockpile 5 Light Reduction Passes (-1 exercise each) for busy weeks.",
            price = 550,
            category = ShopCategory.WORKOUT_REDUCTION,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "pass_workout_reduction_light",
                name = "Light Reduction Pass",
                description = "Activate from Inventory to reduce today's core workout target by 1.",
                category = "PASS",
                rarity = ItemRarity.EPIC.name,
                quantity = 5,
                baseValue = 130,
                minSellPrice = 65,
                maxSellPrice = 104,
                isUsable = true,
                isSellable = true,
                effectTag = "WORKOUT_REDUCTION_1",
                iconKey = "REDUCTION"
            )
        ),
        ShopProduct(
            id = "pack_reduction_core_3",
            name = "Trio Core Reduction Pack",
            description = "Bundle of 3 Workout Reduction Passes (-2 exercises each) at a discounted rate.",
            price = 570,
            category = ShopCategory.WORKOUT_REDUCTION,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "pass_workout_reduction",
                name = "Workout Reduction Pass",
                description = "Activate from Inventory to reduce today's mandatory core workout target by 2.",
                category = "PASS",
                rarity = ItemRarity.EPIC.name,
                quantity = 3,
                baseValue = 220,
                minSellPrice = 110,
                maxSellPrice = 175,
                isUsable = true,
                isSellable = true,
                effectTag = "WORKOUT_REDUCTION",
                iconKey = "REDUCTION"
            )
        ),
        ShopProduct(
            id = "pack_reduction_core_5",
            name = "Sovereign Reduction Crate",
            description = "Major stockpile of 5 Workout Reduction Passes (-2 exercises each).",
            price = 920,
            category = ShopCategory.WORKOUT_REDUCTION,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "pass_workout_reduction",
                name = "Workout Reduction Pass",
                description = "Activate from Inventory to reduce today's mandatory core workout target by 2.",
                category = "PASS",
                rarity = ItemRarity.LEGENDARY.name,
                quantity = 5,
                baseValue = 220,
                minSellPrice = 110,
                maxSellPrice = 175,
                isUsable = true,
                isSellable = true,
                effectTag = "WORKOUT_REDUCTION",
                iconKey = "REDUCTION"
            )
        ),

        // 6. WORKOUT PROTECTION (10 varieties — single-use tiers, perk shields & multi-day bundles)
        ShopProduct(
            id = "pass_workout_protection",
            name = "Workout Protection",
            description = "Shields today against any workout-incomplete penalty if you cannot finish.",
            price = 280,
            category = ShopCategory.WORKOUT_PROTECTION,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "pass_workout_protection",
                name = "Workout Protection",
                description = "Activate for today to protect against workout-incomplete penalties.",
                category = "PROTECTION",
                rarity = ItemRarity.EPIC.name,
                quantity = 1,
                baseValue = 280,
                minSellPrice = 140,
                maxSellPrice = 215,
                isUsable = true,
                isSellable = true,
                effectTag = "WORKOUT_PROTECTION",
                iconKey = "SHIELD"
            )
        ),
        ShopProduct(
            id = "pass_protection_coin_guard",
            name = "Safeguard Shield",
            description = "Activates today's Workout Protection and refunds +20 SL Coins when used.",
            price = 305,
            category = ShopCategory.WORKOUT_PROTECTION,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "pass_protection_coin_guard",
                name = "Safeguard Shield",
                description = "Shields today against workout penalties and grants +20 SL Coins.",
                category = "PROTECTION",
                rarity = ItemRarity.RARE.name,
                quantity = 1,
                baseValue = 305,
                minSellPrice = 150,
                maxSellPrice = 230,
                isUsable = true,
                isSellable = true,
                effectTag = "WORKOUT_PROTECTION_COIN",
                iconKey = "SHIELD"
            )
        ),
        ShopProduct(
            id = "pass_protection_vitality",
            name = "Vitality Shield",
            description = "Activates today's Workout Protection and channels +25 EXP upon use.",
            price = 310,
            category = ShopCategory.WORKOUT_PROTECTION,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "pass_protection_vitality",
                name = "Vitality Shield",
                description = "Shields today against workout penalties and awards +25 EXP.",
                category = "PROTECTION",
                rarity = ItemRarity.EPIC.name,
                quantity = 1,
                baseValue = 310,
                minSellPrice = 155,
                maxSellPrice = 235,
                isUsable = true,
                isSellable = true,
                effectTag = "WORKOUT_PROTECTION_EXP",
                iconKey = "SHIELD"
            )
        ),
        ShopProduct(
            id = "pass_protection_surge",
            name = "Surge Shield",
            description = "Activates today's Workout Protection and delivers +40 EXP momentum.",
            price = 335,
            category = ShopCategory.WORKOUT_PROTECTION,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "pass_protection_surge",
                name = "Surge Shield",
                description = "Shields today against workout penalties and awards +40 EXP.",
                category = "PROTECTION",
                rarity = ItemRarity.EPIC.name,
                quantity = 1,
                baseValue = 335,
                minSellPrice = 165,
                maxSellPrice = 255,
                isUsable = true,
                isSellable = true,
                effectTag = "WORKOUT_PROTECTION_EXP_40",
                iconKey = "SHIELD"
            )
        ),
        ShopProduct(
            id = "pack_protection_duo",
            name = "Duo Shield Pack",
            description = "Bundle of 2 Workout Protection Shields stored safely in Inventory.",
            price = 520,
            category = ShopCategory.WORKOUT_PROTECTION,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "pass_workout_protection",
                name = "Workout Protection",
                description = "Activate for today to protect against workout-incomplete penalties.",
                category = "PROTECTION",
                rarity = ItemRarity.EPIC.name,
                quantity = 2,
                baseValue = 280,
                minSellPrice = 140,
                maxSellPrice = 215,
                isUsable = true,
                isSellable = true,
                effectTag = "WORKOUT_PROTECTION",
                iconKey = "SHIELD"
            )
        ),
        ShopProduct(
            id = "pack_protection_trio",
            name = "Trio Shield Pack",
            description = "Bundle of 3 Workout Protection Shields at a discounted Hunter rate.",
            price = 740,
            category = ShopCategory.WORKOUT_PROTECTION,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "pass_workout_protection",
                name = "Workout Protection",
                description = "Activate for today to protect against workout-incomplete penalties.",
                category = "PROTECTION",
                rarity = ItemRarity.EPIC.name,
                quantity = 3,
                baseValue = 280,
                minSellPrice = 140,
                maxSellPrice = 215,
                isUsable = true,
                isSellable = true,
                effectTag = "WORKOUT_PROTECTION",
                iconKey = "SHIELD"
            )
        ),
        ShopProduct(
            id = "bundle_guardian_cache",
            name = "Guardian Cache",
            description = "Premium protection bundle: 2× Workout Protection Shields + 1× Recovery Day Pass.",
            price = 820,
            category = ShopCategory.WORKOUT_PROTECTION,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "pass_workout_protection",
                name = "Workout Protection",
                description = "Activate for today to protect against workout-incomplete penalties.",
                category = "PROTECTION",
                rarity = ItemRarity.LEGENDARY.name,
                quantity = 2,
                baseValue = 280,
                minSellPrice = 140,
                maxSellPrice = 215,
                isUsable = true,
                isSellable = true,
                effectTag = "WORKOUT_PROTECTION",
                iconKey = "SHIELD"
            ),
            bonusItemTemplate = InventoryItemEntity(
                itemId = "special_recovery_day",
                name = "Recovery Day Pass",
                description = "Use to designate today as an official Recovery Day with zero penalty.",
                category = "SPECIAL",
                rarity = ItemRarity.RARE.name,
                quantity = 1,
                baseValue = 350,
                minSellPrice = 175,
                maxSellPrice = 260,
                isUsable = true,
                isSellable = true,
                effectTag = "RECOVERY_DAY",
                iconKey = "RECOVERY"
            )
        ),
        ShopProduct(
            id = "pack_protection_quad",
            name = "Veteran Guard Pack",
            description = "Bundle of 4 Workout Protection Shields for uninterrupted streaks.",
            price = 960,
            category = ShopCategory.WORKOUT_PROTECTION,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "pass_workout_protection",
                name = "Workout Protection",
                description = "Activate for today to protect against workout-incomplete penalties.",
                category = "PROTECTION",
                rarity = ItemRarity.LEGENDARY.name,
                quantity = 4,
                baseValue = 280,
                minSellPrice = 140,
                maxSellPrice = 215,
                isUsable = true,
                isSellable = true,
                effectTag = "WORKOUT_PROTECTION",
                iconKey = "SHIELD"
            )
        ),
        ShopProduct(
            id = "pack_protection_weekly",
            name = "Weekly Shield Bundle",
            description = "Bundle of 5 Workout Protection Shields for full travel or exam weeks.",
            price = 1150,
            category = ShopCategory.WORKOUT_PROTECTION,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "pass_workout_protection",
                name = "Workout Protection",
                description = "Activate for today to protect against workout-incomplete penalties.",
                category = "PROTECTION",
                rarity = ItemRarity.LEGENDARY.name,
                quantity = 5,
                baseValue = 280,
                minSellPrice = 140,
                maxSellPrice = 215,
                isUsable = true,
                isSellable = true,
                effectTag = "WORKOUT_PROTECTION",
                iconKey = "SHIELD"
            )
        ),
        ShopProduct(
            id = "pack_protection_vanguard",
            name = "Vanguard Fortitude Bundle",
            description = "Elite stockpile of 7 Workout Protection Shields at maximum bundle savings.",
            price = 1550,
            category = ShopCategory.WORKOUT_PROTECTION,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "pass_workout_protection",
                name = "Workout Protection",
                description = "Activate for today to protect against workout-incomplete penalties.",
                category = "PROTECTION",
                rarity = ItemRarity.LEGENDARY.name,
                quantity = 7,
                baseValue = 280,
                minSellPrice = 140,
                maxSellPrice = 215,
                isUsable = true,
                isSellable = true,
                effectTag = "WORKOUT_PROTECTION",
                iconKey = "SHIELD"
            )
        ),

        // 7. SPECIAL ITEMS (14 real working Keys, Crystals, Tools, Loot Boxes & Passes)
        ShopProduct(
            id = "shop_healing_potion",
            name = "Healing Potion",
            description = "Restores Hunter vitality. Use from Inventory for +25 EXP immediately.",
            price = 40,
            category = ShopCategory.SPECIAL_ITEMS,
            rewardItemTemplate = itemHealingPotion
        ),
        ShopProduct(
            id = "shop_silver_key",
            name = "Silver Key",
            description = "Silver dungeon gate key. Use from Inventory for +45 SL Coins & +20 EXP.",
            price = 75,
            category = ShopCategory.SPECIAL_ITEMS,
            rewardItemTemplate = itemSilverKey
        ),
        ShopProduct(
            id = "shop_mana_crystal",
            name = "Mana Crystal",
            description = "Condensed blue dungeon essence. Use from Inventory for +50 EXP immediately.",
            price = 110,
            category = ShopCategory.SPECIAL_ITEMS,
            rewardItemTemplate = itemManaCrystal
        ),
        ShopProduct(
            id = "shop_silver_loot_box",
            name = "Silver Loot Box",
            description = "Holographic silver supply chest. Open in Inventory for a randomized item roll.",
            price = 120,
            category = ShopCategory.SPECIAL_ITEMS,
            rewardItemTemplate = itemSilverLootBox
        ),
        ShopProduct(
            id = "shop_gold_key",
            name = "Gold Key",
            description = "Metallic gold dungeon key. Use from Inventory for +90 SL Coins & +35 EXP.",
            price = 150,
            category = ShopCategory.SPECIAL_ITEMS,
            rewardItemTemplate = itemGoldKey
        ),
        ShopProduct(
            id = "shop_mystery_crystal",
            name = "Mystery Crystal",
            description = "Unstable dimensional shard. Use in Inventory for 40–100 SL Coins & +15 EXP.",
            price = 150,
            category = ShopCategory.SPECIAL_ITEMS,
            rewardItemTemplate = itemMysteryCrystal
        ),
        ShopProduct(
            id = "shop_crystal_tool",
            name = "Crystal Tool",
            description = "Precision mana resonator. Use in Inventory for +40 EXP and +15 SL Coins.",
            price = 160,
            category = ShopCategory.SPECIAL_ITEMS,
            rewardItemTemplate = itemCrystalTool
        ),
        ShopProduct(
            id = "shop_diamond_key",
            name = "Diamond Key",
            description = "Prismatic diamond vault key. Use in Inventory for +140 SL Coins & +50 EXP.",
            price = 240,
            category = ShopCategory.SPECIAL_ITEMS,
            rewardItemTemplate = itemDiamondKey
        ),
        ShopProduct(
            id = "shop_teleport_stone",
            name = "Instant Teleport Stone",
            description = "Spatial escape relic. Clears 1 active penalty safely or grants +35 EXP.",
            price = 260,
            category = ShopCategory.SPECIAL_ITEMS,
            rewardItemTemplate = itemInstantTeleportStone
        ),
        ShopProduct(
            id = "shop_gold_loot_box",
            name = "Gold Loot Box",
            description = "Radiant metallic gold chest containing high-rarity Hunter gear & relics.",
            price = 280,
            category = ShopCategory.SPECIAL_ITEMS,
            rewardItemTemplate = itemGoldLootBox
        ),
        ShopProduct(
            id = "special_recovery_day",
            name = "Recovery Day",
            description = "Designate a restorative recovery day with no mandatory workout or penalty.",
            price = 350,
            category = ShopCategory.SPECIAL_ITEMS,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "special_recovery_day",
                name = "Recovery Day Pass",
                description = "Use to designate today as an official Recovery Day with zero penalty.",
                category = "SPECIAL",
                rarity = ItemRarity.RARE.name,
                quantity = 1,
                baseValue = 350,
                minSellPrice = 175,
                maxSellPrice = 260,
                isUsable = true,
                isSellable = true,
                effectTag = "RECOVERY_DAY",
                iconKey = "RECOVERY"
            )
        ),
        ShopProduct(
            id = "shop_crystal_key",
            name = "Crystal Key",
            description = "Sovereign crystal resonance key. Unlocks +220 SL Coins & +80 EXP.",
            price = 380,
            category = ShopCategory.SPECIAL_ITEMS,
            rewardItemTemplate = itemCrystalKey
        ),
        ShopProduct(
            id = "special_short_penalty",
            name = "Short Penalty",
            description = "Replaces an active penalty with a shorter 5-minute safe reset.",
            price = 500,
            category = ShopCategory.SPECIAL_ITEMS,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "special_short_penalty",
                name = "Short Penalty",
                description = "Use when you have an active penalty to replace it with a smaller safe reset.",
                category = "SPECIAL",
                rarity = ItemRarity.EPIC.name,
                quantity = 1,
                baseValue = 500,
                minSellPrice = 240,
                maxSellPrice = 360,
                isUsable = true,
                isSellable = true,
                effectTag = "SHORT_PENALTY",
                iconKey = "HOURGLASS"
            )
        ),
        ShopProduct(
            id = "special_no_penalty",
            name = "One Day No Penalty",
            description = "Shields today's entire mission record from generating any penalty.",
            price = 999,
            category = ShopCategory.SPECIAL_ITEMS,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "special_no_penalty",
                name = "One Day No Penalty",
                description = "Use from Inventory to protect today from all penalties.",
                category = "SPECIAL",
                rarity = ItemRarity.LEGENDARY.name,
                quantity = 1,
                baseValue = 999,
                minSellPrice = 480,
                maxSellPrice = 700,
                isUsable = true,
                isSellable = true,
                effectTag = "NO_PENALTY_TODAY",
                iconKey = "SHIELD"
            )
        )
    )

    // --- Level-Up Rewards Pool (Now includes V2.0 items & Loot Boxes!) ---
    val levelUpRewardPool = listOf(
        LevelRewardTemplate(
            itemId = null,
            name = "SL Coin Cache",
            rarity = ItemRarity.COMMON,
            description = "System-issued currency grant for advancing a Hunter Level.",
            valueText = "65 SL Coins",
            coinBonus = 65
        ),
        LevelRewardTemplate(
            itemId = itemHealingPotion.itemId,
            name = itemHealingPotion.name,
            rarity = ItemRarity.COMMON,
            description = itemHealingPotion.description,
            valueText = "40 SL Coins",
            itemTemplate = itemHealingPotion
        ),
        LevelRewardTemplate(
            itemId = itemSilverKey.itemId,
            name = itemSilverKey.name,
            rarity = ItemRarity.UNCOMMON,
            description = itemSilverKey.description,
            valueText = "75 SL Coins",
            itemTemplate = itemSilverKey
        ),
        LevelRewardTemplate(
            itemId = itemManaCrystal.itemId,
            name = itemManaCrystal.name,
            rarity = ItemRarity.RARE,
            description = itemManaCrystal.description,
            valueText = "110 SL Coins",
            itemTemplate = itemManaCrystal
        ),
        LevelRewardTemplate(
            itemId = itemCrystalTool.itemId,
            name = itemCrystalTool.name,
            rarity = ItemRarity.RARE,
            description = itemCrystalTool.description,
            valueText = "160 SL Coins",
            itemTemplate = itemCrystalTool
        ),
        LevelRewardTemplate(
            itemId = itemSilverLootBox.itemId,
            name = itemSilverLootBox.name,
            rarity = ItemRarity.RARE,
            description = itemSilverLootBox.description,
            valueText = "120 SL Coins",
            itemTemplate = itemSilverLootBox
        ),
        LevelRewardTemplate(
            itemId = itemInstantTeleportStone.itemId,
            name = itemInstantTeleportStone.name,
            rarity = ItemRarity.EPIC,
            description = itemInstantTeleportStone.description,
            valueText = "260 SL Coins",
            itemTemplate = itemInstantTeleportStone
        ),
        LevelRewardTemplate(
            itemId = itemFireBow.itemId,
            name = itemFireBow.name,
            rarity = ItemRarity.EPIC,
            description = itemFireBow.description,
            valueText = "360 SL Coins",
            itemTemplate = itemFireBow
        ),
        LevelRewardTemplate(
            itemId = itemGoldLootBox.itemId,
            name = itemGoldLootBox.name,
            rarity = ItemRarity.LEGENDARY,
            description = itemGoldLootBox.description,
            valueText = "280 SL Coins",
            itemTemplate = itemGoldLootBox
        ),
        LevelRewardTemplate(
            itemId = itemSupremeArmor.itemId,
            name = itemSupremeArmor.name,
            rarity = ItemRarity.LEGENDARY,
            description = itemSupremeArmor.description,
            valueText = "580 SL Coins",
            itemTemplate = itemSupremeArmor
        )
    )

    // --- Part 7: Exact 10-Rank Hunter System (E -> D -> C -> B -> A -> S -> K -> R -> W -> V) ---
    val hunterRanks = listOf(
        HunterRankSpec(
            code = "E",
            title = "Awakened Initiate",
            subtitle = "First step inside the System",
            sortOrder = 1,
            defaultMinLevel = 1,
            defaultMinTotalExp = 0,
            defaultMinMissions = 0,
            rewardName = "Starter Awakening Gear",
            rewardItem = null,
            rewardCoins = 0
        ),
        HunterRankSpec(
            code = "D",
            title = "Iron Vanguard",
            subtitle = "Consistent daily momentum",
            sortOrder = 2,
            defaultMinLevel = 2,
            defaultMinTotalExp = 120,
            defaultMinMissions = 1,
            rewardName = "Silver Key + 40 SL Coins",
            rewardItem = itemSilverKey,
            rewardCoins = 40
        ),
        HunterRankSpec(
            code = "C",
            title = "Cobalt Striker",
            subtitle = "Forged through steady discipline",
            sortOrder = 3,
            defaultMinLevel = 4,
            defaultMinTotalExp = 350,
            defaultMinMissions = 3,
            rewardName = "Silver Loot Box + 60 SL Coins",
            rewardItem = itemSilverLootBox,
            rewardCoins = 60
        ),
        HunterRankSpec(
            code = "B",
            title = "Phantom Ranger",
            subtitle = "High-efficiency gate clearer",
            sortOrder = 4,
            defaultMinLevel = 6,
            defaultMinTotalExp = 700,
            defaultMinMissions = 6,
            rewardName = "Shield + 90 SL Coins",
            rewardItem = itemShield,
            rewardCoins = 90
        ),
        HunterRankSpec(
            code = "A",
            title = "Sovereign Knight",
            subtitle = "Elite physical & habit mastery",
            sortOrder = 5,
            defaultMinLevel = 9,
            defaultMinTotalExp = 1250,
            defaultMinMissions = 10,
            rewardName = "Gold Key + 120 SL Coins",
            rewardItem = itemGoldKey,
            rewardCoins = 120
        ),
        HunterRankSpec(
            code = "S",
            title = "Shadow Monarch",
            subtitle = "Unbroken command over daily trials",
            sortOrder = 6,
            defaultMinLevel = 12,
            defaultMinTotalExp = 2000,
            defaultMinMissions = 15,
            rewardName = "Fire Bow + 180 SL Coins",
            rewardItem = itemFireBow,
            rewardCoins = 180
        ),
        HunterRankSpec(
            code = "K",
            title = "King of Ashes",
            subtitle = "Transcending ordinary limits",
            sortOrder = 7,
            defaultMinLevel = 16,
            defaultMinTotalExp = 3200,
            defaultMinMissions = 22,
            rewardName = "Diamond Key + 250 SL Coins",
            rewardItem = itemDiamondKey,
            rewardCoins = 250
        ),
        HunterRankSpec(
            code = "R",
            title = "Radiant Sovereign",
            subtitle = "Master of endurance and clarity",
            sortOrder = 8,
            defaultMinLevel = 20,
            defaultMinTotalExp = 4800,
            defaultMinMissions = 30,
            rewardName = "Gold Loot Box + 320 SL Coins",
            rewardItem = itemGoldLootBox,
            rewardCoins = 320
        ),
        HunterRankSpec(
            code = "W",
            title = "Worldbreaker",
            subtitle = "Relentless real-life progression",
            sortOrder = 9,
            defaultMinLevel = 25,
            defaultMinTotalExp = 7000,
            defaultMinMissions = 40,
            rewardName = "Crystal Key + 450 SL Coins",
            rewardItem = itemCrystalKey,
            rewardCoins = 450
        ),
        HunterRankSpec(
            code = "V",
            title = "Void Apex",
            subtitle = "Pinnacle of the Hunter System",
            sortOrder = 10,
            defaultMinLevel = 30,
            defaultMinTotalExp = 10000,
            defaultMinMissions = 55,
            rewardName = "Supreme Armor + 750 SL Coins",
            rewardItem = itemSupremeArmor,
            rewardCoins = 750
        )
    )

    fun defaultRankThresholds(): List<RankThresholdEntity> =
        hunterRanks.map {
            RankThresholdEntity(
                rankCode = it.code,
                sortOrder = it.sortOrder,
                minLevel = it.defaultMinLevel,
                minTotalExp = it.defaultMinTotalExp,
                minMissionsCompleted = it.defaultMinMissions
            )
        }

    fun rankSpecForCode(code: String): HunterRankSpec =
        hunterRanks.firstOrNull { it.code == code } ?: hunterRanks.first()
}
