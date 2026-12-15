package com.example.data

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.LagoonBoardBorder
import com.example.ui.theme.LagoonBoardFill
import com.example.ui.theme.SunsetBoardBorder
import com.example.ui.theme.SunsetBoardFill
import com.example.ui.theme.TikiBoardBorder
import com.example.ui.theme.TikiBoardFill
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    val userId: String = "",
    val displayName: String = "Island Explorer",
    val coins: Int = 250,
    val highestUnlockedLevel: Int = 1,
    val totalStars: Int = 0,
    val streakDay: Int = 0,
    val lastDailyClaimDate: String = "",
    val lastSpinDate: String = "",
    val selectedThemeId: String = "lagoon",
    val unlockedThemes: List<String> = listOf("lagoon"),
    val sfxEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class LevelRecord(
    @DocumentId val id: String = "",
    val levelNumber: Int = 1,
    val bestScore: Int = 0,
    val stars: Int = 0,
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

data class BoardThemeSpec(
    val id: String,
    val title: String,
    val subtitle: String,
    val priceCoins: Int,
    val borderColor: Color,
    val boardFillColor: Color,
    val cellDarkColor: Color,
    val cellLightColor: Color,
    val accentGlow: Color,
)

object BoardThemeCatalog {
    val themes: List<BoardThemeSpec> = listOf(
        BoardThemeSpec(
            id = "lagoon",
            title = "Coral Lagoon",
            subtitle = "Crystal turquoise waters & bamboo glass",
            priceCoins = 0,
            borderColor = LagoonBoardBorder,
            boardFillColor = LagoonBoardFill,
            cellDarkColor = Color(0x88042533),
            cellLightColor = Color(0x660B4C5E),
            accentGlow = Color(0xFF00E5D4),
        ),
        BoardThemeSpec(
            id = "sunset",
            title = "Golden Sunset",
            subtitle = "Warm hibiscus twilight & mango gold trim",
            priceCoins = 250,
            borderColor = SunsetBoardBorder,
            boardFillColor = SunsetBoardFill,
            cellDarkColor = Color(0x882E0F25),
            cellLightColor = Color(0x665E2242),
            accentGlow = Color(0xFFFFB703),
        ),
        BoardThemeSpec(
            id = "tiki",
            title = "Midnight Tiki",
            subtitle = "Bioluminescent reef glow & twilight amethyst",
            priceCoins = 450,
            borderColor = TikiBoardBorder,
            boardFillColor = TikiBoardFill,
            cellDarkColor = Color(0x990D0A24),
            cellLightColor = Color(0x66271C59),
            accentGlow = Color(0xFF38F9D7),
        ),
    )

    fun byId(id: String): BoardThemeSpec = themes.firstOrNull { it.id == id } ?: themes.first()
}

data class DailyStreakReward(
    val day: Int,
    val coins: Int,
    val label: String,
    val isGrandChest: Boolean = false,
)

object DailyRewardCatalog {
    val sevenDayStreak: List<DailyStreakReward> = listOf(
        DailyStreakReward(1, 75, "Day 1"),
        DailyStreakReward(2, 100, "Day 2"),
        DailyStreakReward(3, 150, "Day 3"),
        DailyStreakReward(4, 200, "Day 4"),
        DailyStreakReward(5, 275, "Day 5"),
        DailyStreakReward(6, 350, "Day 6"),
        DailyStreakReward(7, 600, "Grand Chest", isGrandChest = true),
    )

    val spinWheelPrizes: List<SpinWheelPrize> = listOf(
        SpinWheelPrize(0, "75", 75, Color(0xFF00C9B7), false),
        SpinWheelPrize(1, "150", 150, Color(0xFFFF6B35), false),
        SpinWheelPrize(2, "50", 50, Color(0xFF34C759), false),
        SpinWheelPrize(3, "250", 250, Color(0xFFFF2E7E), false),
        SpinWheelPrize(4, "100", 100, Color(0xFF1A8CFF), false),
        SpinWheelPrize(5, "500", 500, Color(0xFFFFC107), true),
        SpinWheelPrize(6, "120", 120, Color(0xFF9B5DE5), false),
        SpinWheelPrize(7, "200", 200, Color(0xFFEF233C), false),
    )
}

data class SpinWheelPrize(
    val index: Int,
    val label: String,
    val coins: Int,
    val sliceColor: Color,
    val isJackpot: Boolean,
)
