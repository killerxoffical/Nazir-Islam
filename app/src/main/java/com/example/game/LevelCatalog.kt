package com.example.game

object LevelCatalog {
    private val FULL_BOARD = List(BOARD_SIZE) { "########" }

    private val ROUNDED_COVE = listOf(
        ".######.",
        "########",
        "########",
        "########",
        "########",
        "########",
        "########",
        ".######.",
    )

    private val TWIN_LAGOON = listOf(
        "########",
        "########",
        "###..###",
        "###..###",
        "########",
        "########",
        ".######.",
        "..####..",
    )

    private val SUNSET_ARCH = listOf(
        ".######.",
        "########",
        "##....##",
        "########",
        "########",
        "########",
        "########",
        ".######.",
    )

    private val REEF_HOURGLASS = listOf(
        "########",
        ".######.",
        "..####..",
        ".######.",
        ".######.",
        "..####..",
        ".######.",
        "########",
    )

    private val ISLAND_RING = listOf(
        ".######.",
        "########",
        "########",
        "###..###",
        "###..###",
        "########",
        "########",
        ".######.",
    )

    private val VOLCANO_CROWN = listOf(
        "#..##..#",
        "##.##.##",
        "########",
        "########",
        "########",
        "########",
        ".######.",
        "..####..",
    )

    private val OASIS_CROSS = listOf(
        "..####..",
        ".######.",
        "########",
        "########",
        "########",
        "########",
        ".######.",
        "..####..",
    )

    private val PARADISE_STAR = listOf(
        "...##...",
        "..####..",
        "########",
        ".######.",
        ".######.",
        "########",
        "..####..",
        "...##...",
    )

    val levels: List<LevelConfig> = listOf(
        // ZONE 1: LAGOON COVE (Levels 1 - 5)
        LevelConfig(
            levelNumber = 1,
            name = "Mango Shore",
            biome = IslandBiome.LAGOON_COVE,
            moves = 18,
            starThresholds = Triple(1200, 2400, 4000),
            objectives = listOf(
                LevelObjective.ScoreTarget(1200),
                LevelObjective.CollectFruit(FruitType.MANGO, 12),
            ),
            fruitVarietyCount = 5,
            coinReward = 60,
            mask = FULL_BOARD,
        ),
        LevelConfig(
            levelNumber = 2,
            name = "Kiwi Tidepool",
            biome = IslandBiome.LAGOON_COVE,
            moves = 20,
            starThresholds = Triple(1600, 3000, 4800),
            objectives = listOf(
                LevelObjective.CollectFruit(FruitType.KIWI, 16),
                LevelObjective.CollectFruit(FruitType.DRAGONFRUIT, 14),
            ),
            fruitVarietyCount = 5,
            coinReward = 70,
            mask = ROUNDED_COVE,
        ),
        LevelConfig(
            levelNumber = 3,
            name = "Striped Surf",
            biome = IslandBiome.LAGOON_COVE,
            moves = 22,
            starThresholds = Triple(2200, 3800, 5800),
            objectives = listOf(
                LevelObjective.CreateSpecials(2),
                LevelObjective.CollectFruit(FruitType.PASSIONBERRY, 18),
            ),
            fruitVarietyCount = 5,
            coinReward = 80,
            mask = FULL_BOARD,
        ),
        LevelConfig(
            levelNumber = 4,
            name = "Coral Shallows",
            biome = IslandBiome.LAGOON_COVE,
            moves = 22,
            starThresholds = Triple(2600, 4400, 6600),
            objectives = listOf(
                LevelObjective.CollectFruit(FruitType.STRAWBERRY, 20),
                LevelObjective.CollectFruit(FruitType.MANGO, 20),
            ),
            fruitVarietyCount = 5,
            coinReward = 90,
            mask = TWIN_LAGOON,
        ),
        LevelConfig(
            levelNumber = 5,
            name = "Lagoon Finale",
            biome = IslandBiome.LAGOON_COVE,
            moves = 24,
            starThresholds = Triple(3400, 5600, 8200),
            objectives = listOf(
                LevelObjective.ScoreTarget(3400),
                LevelObjective.CreateSpecials(3),
            ),
            fruitVarietyCount = 6,
            coinReward = 120,
            mask = ROUNDED_COVE,
        ),

        // ZONE 2: SUNSET REEF (Levels 6 - 10)
        LevelConfig(
            levelNumber = 6,
            name = "Hibiscus Arch",
            biome = IslandBiome.SUNSET_REEF,
            moves = 23,
            starThresholds = Triple(3200, 5400, 8000),
            objectives = listOf(
                LevelObjective.CollectFruit(FruitType.DRAGONFRUIT, 22),
                LevelObjective.CollectFruit(FruitType.PINEAPPLE, 18),
            ),
            fruitVarietyCount = 6,
            coinReward = 100,
            mask = SUNSET_ARCH,
        ),
        LevelConfig(
            levelNumber = 7,
            name = "Amber Sands",
            biome = IslandBiome.SUNSET_REEF,
            moves = 24,
            starThresholds = Triple(3800, 6200, 9000),
            objectives = listOf(
                LevelObjective.CreateSpecials(4),
                LevelObjective.ScoreTarget(3800),
            ),
            fruitVarietyCount = 5,
            coinReward = 110,
            mask = FULL_BOARD,
        ),
        LevelConfig(
            levelNumber = 8,
            name = "Reef Hourglass",
            biome = IslandBiome.SUNSET_REEF,
            moves = 25,
            starThresholds = Triple(4000, 6600, 9600),
            objectives = listOf(
                LevelObjective.CollectFruit(FruitType.PASSIONBERRY, 22),
                LevelObjective.CollectFruit(FruitType.KIWI, 22),
            ),
            fruitVarietyCount = 6,
            coinReward = 115,
            mask = REEF_HOURGLASS,
        ),
        LevelConfig(
            levelNumber = 9,
            name = "Atoll Ring",
            biome = IslandBiome.SUNSET_REEF,
            moves = 25,
            starThresholds = Triple(4400, 7200, 10500),
            objectives = listOf(
                LevelObjective.CollectFruit(FruitType.STRAWBERRY, 24),
                LevelObjective.CreateSpecials(4),
            ),
            fruitVarietyCount = 6,
            coinReward = 125,
            mask = ISLAND_RING,
        ),
        LevelConfig(
            levelNumber = 10,
            name = "Sunset Cascade",
            biome = IslandBiome.SUNSET_REEF,
            moves = 26,
            starThresholds = Triple(5200, 8200, 12000),
            objectives = listOf(
                LevelObjective.ScoreTarget(5200),
                LevelObjective.CollectFruit(FruitType.PINEAPPLE, 24),
                LevelObjective.CreateSpecials(4),
            ),
            fruitVarietyCount = 6,
            coinReward = 160,
            mask = ROUNDED_COVE,
        ),

        // ZONE 3: VOLCANO OASIS (Levels 11 - 15)
        LevelConfig(
            levelNumber = 11,
            name = "Emerald Crown",
            biome = IslandBiome.VOLCANO_OASIS,
            moves = 25,
            starThresholds = Triple(4800, 7800, 11500),
            objectives = listOf(
                LevelObjective.CollectFruit(FruitType.MANGO, 26),
                LevelObjective.CollectFruit(FruitType.DRAGONFRUIT, 24),
            ),
            fruitVarietyCount = 6,
            coinReward = 135,
            mask = VOLCANO_CROWN,
        ),
        LevelConfig(
            levelNumber = 12,
            name = "Waterfall Oasis",
            biome = IslandBiome.VOLCANO_OASIS,
            moves = 26,
            starThresholds = Triple(5500, 8800, 12800),
            objectives = listOf(
                LevelObjective.CreateSpecials(5),
                LevelObjective.CollectFruit(FruitType.KIWI, 26),
            ),
            fruitVarietyCount = 5,
            coinReward = 145,
            mask = OASIS_CROSS,
        ),
        LevelConfig(
            levelNumber = 13,
            name = "Starfruit Peak",
            biome = IslandBiome.VOLCANO_OASIS,
            moves = 27,
            starThresholds = Triple(6000, 9500, 13800),
            objectives = listOf(
                LevelObjective.CollectFruit(FruitType.PINEAPPLE, 25),
                LevelObjective.CollectFruit(FruitType.PASSIONBERRY, 25),
                LevelObjective.CreateSpecials(4),
            ),
            fruitVarietyCount = 6,
            coinReward = 155,
            mask = PARADISE_STAR,
        ),
        LevelConfig(
            levelNumber = 14,
            name = "Molten Nectar",
            biome = IslandBiome.VOLCANO_OASIS,
            moves = 28,
            starThresholds = Triple(6800, 10800, 15500),
            objectives = listOf(
                LevelObjective.ScoreTarget(6800),
                LevelObjective.CreateSpecials(6),
            ),
            fruitVarietyCount = 6,
            coinReward = 175,
            mask = ISLAND_RING,
        ),
        LevelConfig(
            levelNumber = 15,
            name = "Paradise Summit",
            biome = IslandBiome.VOLCANO_OASIS,
            moves = 30,
            starThresholds = Triple(8000, 12500, 18000),
            objectives = listOf(
                LevelObjective.ScoreTarget(8000),
                LevelObjective.CollectFruit(FruitType.MANGO, 28),
                LevelObjective.CreateSpecials(6),
            ),
            fruitVarietyCount = 6,
            coinReward = 250,
            mask = FULL_BOARD,
        ),
    )

    fun getLevel(levelNumber: Int): LevelConfig =
        levels.firstOrNull { it.levelNumber == levelNumber } ?: levels.first()
}
