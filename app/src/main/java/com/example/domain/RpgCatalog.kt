package com.example.domain

import com.example.data.local.InventoryItemEntity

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
    FOOD_DRINK("Food & Drink"),
    SPECIAL("Special Shop"),
    SELL("Sell Items")
}

data class ShopProduct(
    val id: String,
    val name: String,
    val description: String,
    val price: Int,
    val category: ShopCategory,
    val durationMinutes: Int = 0,
    val extraExerciseKey: String? = null,
    val extraExerciseDetails: String? = null,
    val extraExerciseExp: Int = 20,
    val rewardItemTemplate: InventoryItemEntity? = null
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
    val itemId: String?, // null means pure SL Coin bonus
    val name: String,
    val rarity: ItemRarity,
    val description: String,
    val valueText: String,
    val coinBonus: Int = 0,
    val itemTemplate: InventoryItemEntity? = null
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

    val shopProducts = listOf(
        // A. REST SHOP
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

        // B. EXTRA EXERCISE SHOP
        ShopProduct(
            id = "extra_dead_hang",
            name = "Dead Hang",
            description = "Unlock Dead Hang (2 × 30s grip & shoulder decompression) in Daily Missions.",
            price = 45,
            category = ShopCategory.EXTRA_EXERCISE,
            extraExerciseKey = "dead_hang",
            extraExerciseDetails = "2 sets × 30 sec • Relaxed shoulders, firm grip",
            extraExerciseExp = 20
        ),
        ShopProduct(
            id = "extra_situps",
            name = "Sit-ups",
            description = "Unlock Sit-ups (3 × 15 controlled reps) in Daily Missions.",
            price = 40,
            category = ShopCategory.EXTRA_EXERCISE,
            extraExerciseKey = "sit_ups",
            extraExerciseDetails = "3 sets × 15 reps • Smooth core curl",
            extraExerciseExp = 20
        ),
        ShopProduct(
            id = "extra_crunches",
            name = "Crunches",
            description = "Unlock Crunches (3 × 20 reps) in Daily Missions.",
            price = 40,
            category = ShopCategory.EXTRA_EXERCISE,
            extraExerciseKey = "crunches",
            extraExerciseDetails = "3 sets × 20 reps • Controlled upper-ab contraction",
            extraExerciseExp = 20
        ),
        ShopProduct(
            id = "extra_glute_bridges",
            name = "Glute Bridges",
            description = "Unlock Glute Bridges (3 × 15 reps) for posterior chain strength.",
            price = 50,
            category = ShopCategory.EXTRA_EXERCISE,
            extraExerciseKey = "glute_bridges",
            extraExerciseDetails = "3 sets × 15 reps • 2-second hold at top",
            extraExerciseExp = 22
        ),
        ShopProduct(
            id = "extra_calf_raises",
            name = "Calf Raises",
            description = "Unlock Calf Raises (3 × 20 reps) for ankle & lower-leg stability.",
            price = 35,
            category = ShopCategory.EXTRA_EXERCISE,
            extraExerciseKey = "calf_raises",
            extraExerciseDetails = "3 sets × 20 reps • Full pause at peak",
            extraExerciseExp = 18
        ),

        // C. FOOD AND DRINK REWARDS
        ShopProduct(
            id = "treat_tea",
            name = "One-Time Tea Reward",
            description = "Optional warm tea break voucher. Stored in Inventory until redeemed.",
            price = 30,
            category = ShopCategory.FOOD_DRINK,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "treat_tea",
                name = "One-Time Tea Reward",
                description = "A calm cup of tea earned through consistent effort. Optional treat.",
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
            id = "treat_sweet",
            name = "One-Time Sweet Reward",
            description = "Optional sweet treat token. Guilt-free reward stored in Inventory.",
            price = 45,
            category = ShopCategory.FOOD_DRINK,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "treat_sweet",
                name = "One-Time Sweet Reward",
                description = "Enjoy a favorite snack or dessert mindfully as a milestone treat.",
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
            id = "treat_coffee",
            name = "Artisan Brew Token",
            description = "Optional specialty coffee or cocoa reward voucher.",
            price = 35,
            category = ShopCategory.FOOD_DRINK,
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

        // D. SPECIAL SHOP
        ShopProduct(
            id = "special_no_penalty",
            name = "One Day No Penalty",
            description = "Shields today's mission record from generating any penalty.",
            price = 999,
            category = ShopCategory.SPECIAL,
            rewardItemTemplate = InventoryItemEntity(
                itemId = "special_no_penalty",
                name = "One Day No Penalty",
                description = "Use from Inventory to protect today from penalties.",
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
        ),
        ShopProduct(
            id = "special_short_penalty",
            name = "Short Penalty",
            description = "Replaces an active penalty with a shorter 5-minute safe reset.",
            price = 500,
            category = ShopCategory.SPECIAL,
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
            id = "special_recovery_day",
            name = "Recovery Day",
            description = "Designate a restorative recovery day with no mandatory workout or penalty.",
            price = 350,
            category = ShopCategory.SPECIAL,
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
        )
    )

    val starterInventory = listOf(
        InventoryItemEntity(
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
        ),
        InventoryItemEntity(
            itemId = "weapon_bronze_dagger",
            name = "Trainee's Steel Dagger",
            description = "Standard Hunter sidearm issued upon Awakening. Equip to boost rank presence.",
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
            itemId = "potion_healing_minor",
            name = "Healing Potion",
            rarity = ItemRarity.UNCOMMON,
            description = "Infused mana elixir. Grants +25 EXP when consumed.",
            valueText = "40 SL Coins",
            itemTemplate = InventoryItemEntity(
                itemId = "potion_healing_minor",
                name = "Healing Potion",
                description = "Restores Hunter vitality. Use to gain +25 EXP immediately.",
                category = "POTION",
                rarity = ItemRarity.UNCOMMON.name,
                quantity = 1,
                baseValue = 40,
                minSellPrice = 22,
                maxSellPrice = 36,
                isUsable = true,
                isSellable = true,
                effectTag = "GRANT_EXP_25",
                iconKey = "POTION"
            )
        ),
        LevelRewardTemplate(
            itemId = "crystal_mana",
            name = "Mana Crystal",
            rarity = ItemRarity.RARE,
            description = "Condensed blue dungeon essence. Grants +50 EXP when used.",
            valueText = "95 SL Coins",
            itemTemplate = InventoryItemEntity(
                itemId = "crystal_mana",
                name = "Mana Crystal",
                description = "Absorb to channel +50 EXP directly into your status.",
                category = "CRYSTAL",
                rarity = ItemRarity.RARE.name,
                quantity = 1,
                baseValue = 95,
                minSellPrice = 55,
                maxSellPrice = 85,
                isUsable = true,
                isSellable = true,
                effectTag = "GRANT_EXP_50",
                iconKey = "CRYSTAL"
            )
        ),
        LevelRewardTemplate(
            itemId = "crystal_mystery",
            name = "Mystery Crystal",
            rarity = ItemRarity.EPIC,
            description = "Unstable dimensional shard. Open for a surprise SL Coin or Relic yield.",
            valueText = "150 SL Coins",
            itemTemplate = InventoryItemEntity(
                itemId = "crystal_mystery",
                name = "Mystery Crystal",
                description = "Crack open to receive 40–100 SL Coins or a bonus crystal.",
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
        ),
        LevelRewardTemplate(
            itemId = "weapon_kasaka_fang",
            name = "Kasaka's Venom Fang",
            rarity = ItemRarity.RARE,
            description = "Fictional RPG collectible dagger carved with cyan mana veins.",
            valueText = "240 SL Coins",
            itemTemplate = InventoryItemEntity(
                itemId = "weapon_kasaka_fang",
                name = "Kasaka's Venom Fang",
                description = "Sleek cobalt-edged Hunter dagger. Equip in your Weapon slot.",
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
        ),
        LevelRewardTemplate(
            itemId = "armor_shadow_cloak",
            name = "Shadow Vanguard Cloak",
            rarity = ItemRarity.EPIC,
            description = "Dark navy battle mantle woven with holographic threads.",
            valueText = "320 SL Coins",
            itemTemplate = InventoryItemEntity(
                itemId = "armor_shadow_cloak",
                name = "Shadow Vanguard Cloak",
                description = "Lightweight defensive cloak for seasoned Hunters.",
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
        ),
        LevelRewardTemplate(
            itemId = "acc_monarch_ring",
            name = "Ring of Resonance",
            rarity = ItemRarity.LEGENDARY,
            description = "Radiant cyan signet marking extraordinary real-life consistency.",
            valueText = "480 SL Coins",
            itemTemplate = InventoryItemEntity(
                itemId = "acc_monarch_ring",
                name = "Ring of Resonance",
                description = "Prestigious accessory worn by high-ranking Hunters.",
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
        ),
        LevelRewardTemplate(
            itemId = "weapon_knight_killer",
            name = "Knight Killer Edge",
            rarity = ItemRarity.LEGENDARY,
            description = "Masterwork twin-bevel Hunter blade forged for S-Rank trials.",
            valueText = "520 SL Coins",
            itemTemplate = InventoryItemEntity(
                itemId = "weapon_knight_killer",
                name = "Knight Killer Edge",
                description = "Legendary Hunter weapon collectible. Equip to display mastery.",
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
        )
    )
}
