package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.FruitBerryMid
import com.example.ui.theme.FruitDragonMid
import com.example.ui.theme.FruitKiwiMid
import com.example.ui.theme.FruitMangoMid
import com.example.ui.theme.FruitPineappleMid
import com.example.ui.theme.FruitStrawberryMid

const val BOARD_SIZE = 8

enum class FruitType(val displayName: String, val splashColor: Color) {
    MANGO("Sun Mango", FruitMangoMid),
    DRAGONFRUIT("Dragonfruit", FruitDragonMid),
    KIWI("Island Kiwi", FruitKiwiMid),
    PASSIONBERRY("Passionberry", FruitBerryMid),
    STRAWBERRY("Coral Berry", FruitStrawberryMid),
    PINEAPPLE("Pineapple", FruitPineappleMid),
}

enum class SpecialType {
    NONE,
    STRIPED_H,
    STRIPED_V,
    WRAPPED,
    COLOR_BOMB,
}

data class GridPos(val row: Int, val col: Int)

data class Tile(
    val id: Long,
    val fruit: FruitType,
    val special: SpecialType = SpecialType.NONE,
    val row: Int,
    val col: Int,
    val fromRow: Int = row,
    val fromCol: Int = col,
    val isNew: Boolean = false,
)

enum class IslandBiome(
    val title: String,
    val badgeColor: Color,
    val secondaryColor: Color,
) {
    LAGOON_COVE("Lagoon Cove", Color(0xFF00C9B7), Color(0xFF007F8C)),
    SUNSET_REEF("Sunset Reef", Color(0xFFFF6B35), Color(0xFFFF2E7E)),
    VOLCANO_OASIS("Volcano Oasis", Color(0xFF2ED573), Color(0xFFFFC107)),
}

sealed interface LevelObjective {
    data class ScoreTarget(val targetScore: Int) : LevelObjective
    data class CollectFruit(val fruit: FruitType, val targetCount: Int) : LevelObjective
    data class CreateSpecials(val targetCount: Int) : LevelObjective
}

data class LevelConfig(
    val levelNumber: Int,
    val name: String,
    val biome: IslandBiome,
    val moves: Int,
    val starThresholds: Triple<Int, Int, Int>,
    val objectives: List<LevelObjective>,
    val fruitVarietyCount: Int,
    val coinReward: Int,
    val mask: List<String>,
) {
    fun isPlayable(row: Int, col: Int): Boolean {
        if (row !in 0 until BOARD_SIZE || col !in 0 until BOARD_SIZE) return false
        return mask[row][col] == '#'
    }
}

enum class GamePhase {
    IDLE,
    SWAPPING,
    REVERTING,
    RESOLVING,
    FALLING,
    BONUS_CASCADE,
    VICTORY,
    OUT_OF_MOVES,
}

data class ActiveSwap(
    val first: GridPos,
    val second: GridPos,
    val isReverting: Boolean = false,
)

data class BeamVfx(
    val id: Long,
    val isHorizontal: Boolean,
    val index: Int,
    val color: Color,
)

data class ShockwaveVfx(
    val id: Long,
    val row: Int,
    val col: Int,
    val radiusCells: Float,
    val color: Color,
)

data class LightningVfx(
    val id: Long,
    val from: GridPos,
    val targets: List<GridPos>,
    val color: Color,
)

data class SplashParticle(
    val id: Long,
    val row: Float,
    val col: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val sizeDp: Float,
)

data class FloatingCallout(
    val id: Long,
    val text: String,
    val subtext: String = "",
    val accentColor: Color,
)
