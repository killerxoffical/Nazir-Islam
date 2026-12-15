package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.HapticsManager
import com.example.audio.SoundEngine
import com.example.data.DailyRewardCatalog
import com.example.data.DailyStreakReward
import com.example.data.SpinWheelPrize
import com.example.ui.components.CoinStatPill
import com.example.ui.components.FrostedCard3D
import com.example.ui.components.Glossy3DButton
import com.example.ui.components.GoldButtonLip
import com.example.ui.components.GoldButtonMid
import com.example.ui.components.GoldButtonText
import com.example.ui.components.GoldButtonTop
import com.example.ui.theme.DeepOcean
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPalm
import com.example.ui.theme.FrostedGlassDark
import com.example.ui.theme.HibiscusMagenta
import com.example.ui.theme.LagoonTurquoise
import com.example.ui.theme.MangoGold
import com.example.ui.theme.SoftMintText
import com.example.ui.theme.TropicalCoral
import com.example.viewmodel.PlayerDashboardData
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun DailyRewardsScreen(
    dashboard: PlayerDashboardData,
    isMutating: Boolean,
    soundEngine: SoundEngine,
    haptics: HapticsManager,
    onClaimStreak: (onClaimed: (Int) -> Unit) -> Unit,
    onRecordSpinPrize: (prize: SpinWheelPrize, isFreeSpin: Boolean, spinCost: Int, onDone: () -> Unit) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    var activeTab by remember { mutableIntStateOf(if (dashboard.canClaimDailyStreak) 0 else 1) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF063245), Color(0xFF094E5C), DeepOcean)
                )
            ),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 18.dp, vertical = 12.dp)
                .widthIn(max = 540.dp)
                .align(Alignment.TopCenter),
        ) {
            // Top bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    IconButton(
                        onClick = {
                            soundEngine.playButtonClick()
                            onBack()
                        },
                        modifier = Modifier
                            .testTag("daily_rewards_back_button")
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(FrostedGlassDark)
                            .border(1.2.dp, Color.White.copy(alpha = 0.3f), CircleShape),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = Color.White,
                        )
                    }
                    Column {
                        Text(
                            text = "DAILY PARADISE",
                            style = MaterialTheme.typography.labelMedium,
                            color = MangoGold,
                        )
                        Text(
                            text = "Rewards & Spin",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                        )
                    }
                }
                CoinStatPill(coins = dashboard.profile.coins)
            }

            Spacer(Modifier.height(14.dp))

            // Dual Tab Switcher: 7-Day Streak vs Lucky Spin Wheel
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(FrostedGlassDark)
                    .border(1.2.dp, LagoonTurquoise.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                    .padding(5.dp),
            ) {
                RewardTabChip(
                    title = "7-Day Streak",
                    icon = Icons.Rounded.CalendarMonth,
                    selected = activeTab == 0,
                    hasDot = dashboard.canClaimDailyStreak,
                    tag = "tab_streak_calendar",
                    onClick = {
                        soundEngine.playButtonClick()
                        activeTab = 0
                    },
                    modifier = Modifier.weight(1f),
                )
                RewardTabChip(
                    title = "Lucky Spin",
                    icon = Icons.Rounded.Casino,
                    selected = activeTab == 1,
                    hasDot = dashboard.canFreeSpinToday,
                    tag = "tab_spin_wheel",
                    onClick = {
                        soundEngine.playButtonClick()
                        activeTab = 1
                    },
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (activeTab == 0) {
                    SevenDayStreakSection(
                        dashboard = dashboard,
                        isMutating = isMutating,
                        onClaim = {
                            onClaimStreak {
                                soundEngine.playRewardFanfare()
                                haptics.boomHeavy()
                            }
                        },
                    )
                } else {
                    DailyLuckySpinSection(
                        dashboard = dashboard,
                        isMutating = isMutating,
                        soundEngine = soundEngine,
                        haptics = haptics,
                        onRecordSpinPrize = onRecordSpinPrize,
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun RewardTabChip(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    hasDot: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .testTag(tag)
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (selected) Brush.horizontalGradient(listOf(TropicalCoral, HibiscusMagenta))
                else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
            )
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp, horizontal = 10.dp),
    ) {
        Icon(icon, null, tint = if (selected) Color.White else SoftMintText, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else SoftMintText,
        )
        if (hasDot) {
            Spacer(Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(MangoGold)
            )
        }
    }
}

@Composable
private fun SevenDayStreakSection(
    dashboard: PlayerDashboardData,
    isMutating: Boolean,
    onClaim: () -> Unit,
) {
    val rewards = DailyRewardCatalog.sevenDayStreak
    val claimedUpTo = if (dashboard.canClaimDailyStreak) {
        (dashboard.nextStreakDayToClaim - 1).coerceAtLeast(0)
    } else {
        dashboard.profile.streakDay
    }
    val todayDay = dashboard.nextStreakDayToClaim

    FrostedCard3D(
        modifier = Modifier.fillMaxWidth(),
        borderColor = MangoGold.copy(alpha = 0.55f),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
        ) {
            Text(
                text = "7-DAY ISLAND STREAK",
                style = MaterialTheme.typography.titleLarge,
                color = MangoGold,
            )
            Text(
                text = if (dashboard.canClaimDailyStreak) {
                    "Tap below to claim Day $todayDay's tropical treasure!"
                } else {
                    "Today's Day $claimedUpTo reward claimed! Come back tomorrow."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = SoftMintText,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(16.dp))

            // Days 1–6 in a clean 3x2 grid
            for (rowIdx in 0 until 2) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    for (colIdx in 0 until 3) {
                        val reward = rewards[rowIdx * 3 + colIdx]
                        val isClaimed = reward.day <= claimedUpTo
                        val isToday = dashboard.canClaimDailyStreak && reward.day == todayDay
                        StreakDayTile(
                            reward = reward,
                            isClaimed = isClaimed,
                            isToday = isToday,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            // Day 7 Grand Paradise Chest spanning full width
            val day7 = rewards[6]
            val day7Claimed = day7.day <= claimedUpTo
            val day7Today = dashboard.canClaimDailyStreak && todayDay == 7
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.horizontalGradient(
                            if (day7Today) listOf(Color(0xFFFF8F00), HibiscusMagenta)
                            else listOf(Color(0xAA3D2406), Color(0xAA6E3F05))
                        )
                    )
                    .border(
                        width = if (day7Today) 2.5.dp else 1.5.dp,
                        color = MangoGold,
                        shape = RoundedCornerShape(20.dp),
                    )
                    .padding(horizontal = 18.dp, vertical = 14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = "Day 7 Grand Chest",
                        tint = MangoGold,
                        modifier = Modifier.size(36.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("DAY 7 • GRAND CHEST", style = MaterialTheme.typography.labelLarge, color = MangoGold)
                        Text("+${day7.coins} Tropical Coins", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    }
                }
                if (day7Claimed) {
                    Icon(Icons.Rounded.CheckCircle, "Claimed", tint = EmeraldPalm, modifier = Modifier.size(28.dp))
                } else {
                    Icon(Icons.Rounded.CardGiftcard, "Grand Chest", tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }

            Spacer(Modifier.height(18.dp))

            Glossy3DButton(
                text = if (dashboard.canClaimDailyStreak) {
                    "${stringResource(R.string.btn_claim_reward)} (Day $todayDay)"
                } else {
                    "Come Back Tomorrow!"
                },
                leadingIcon = Icons.Rounded.CardGiftcard,
                tag = "claim_daily_streak_button",
                enabled = dashboard.canClaimDailyStreak && !isMutating,
                topColor = GoldButtonTop,
                midColor = GoldButtonMid,
                lipColor = GoldButtonLip,
                contentColor = GoldButtonText,
                onClick = onClaim,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun StreakDayTile(
    reward: DailyStreakReward,
    isClaimed: Boolean,
    isToday: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                when {
                    isToday -> Brush.verticalGradient(listOf(TropicalCoral, HibiscusMagenta))
                    isClaimed -> Brush.verticalGradient(listOf(Color(0x88136B42), Color(0x880B3F28)))
                    else -> Brush.verticalGradient(listOf(Color(0x66124E63), Color(0x66092D3B)))
                }
            )
            .border(
                width = if (isToday) 2.2.dp else 1.dp,
                color = when {
                    isToday -> MangoGold
                    isClaimed -> EmeraldPalm
                    else -> Color.White.copy(alpha = 0.22f)
                },
                shape = RoundedCornerShape(18.dp),
            )
            .padding(vertical = 12.dp, horizontal = 8.dp),
    ) {
        Text(
            text = reward.label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = if (isToday) Color.White else SoftMintText,
        )
        Spacer(Modifier.height(6.dp))
        if (isClaimed) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "${reward.label} claimed",
                tint = EmeraldPalm,
                modifier = Modifier.size(28.dp),
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.MonetizationOn,
                contentDescription = "${reward.coins} coins",
                tint = MangoGold,
                modifier = Modifier.size(28.dp),
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "+${reward.coins}",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun DailyLuckySpinSection(
    dashboard: PlayerDashboardData,
    isMutating: Boolean,
    soundEngine: SoundEngine,
    haptics: HapticsManager,
    onRecordSpinPrize: (prize: SpinWheelPrize, isFreeSpin: Boolean, spinCost: Int, onDone: () -> Unit) -> Unit,
) {
    val prizes = DailyRewardCatalog.spinWheelPrizes
    val scope = rememberCoroutineScope()
    val wheelRotation = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var lastWonPrize by remember { mutableStateOf<SpinWheelPrize?>(null) }

    val bulbPulse by rememberInfiniteTransition(label = "wheel_bulbs").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bulb_glow",
    )

    val isFree = dashboard.canFreeSpinToday
    val bonusCost = 100
    val canSpin = !isSpinning && !isMutating && (isFree || dashboard.profile.coins >= bonusCost)

    FrostedCard3D(
        modifier = Modifier.fillMaxWidth(),
        borderColor = LagoonTurquoise.copy(alpha = 0.65f),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
        ) {
            Text(
                text = "DAILY LUCKY SPIN WHEEL",
                style = MaterialTheme.typography.titleLarge,
                color = MangoGold,
            )
            Text(
                text = if (isFree) {
                    "Your daily FREE tropical spin is ready!"
                } else {
                    "Daily free spin used — spin again for $bonusCost Coins!"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = SoftMintText,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(14.dp))

            // 3D Glossy Spinning Prize Wheel Canvas
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .aspectRatio(1f),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val outerRadius = size.minDimension * 0.46f
                    val wheelRadius = outerRadius * 0.88f
                    val sweep = 360f / prizes.size

                    // Deep drop shadow under wheel
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.40f),
                        radius = outerRadius * 1.03f,
                        center = Offset(center.x, center.y + 10f),
                    )

                    // Golden tropical outer brass rim
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color(0xFFFFE57F), MangoGold, Color(0xFFB36B00)),
                            center = center,
                            radius = outerRadius,
                        ),
                        radius = outerRadius,
                        center = center,
                    )

                    // Rotating prize slices
                    rotate(degrees = wheelRotation.value, pivot = center) {
                        prizes.forEachIndexed { idx, prize ->
                            val startAngle = -90f - sweep / 2f + idx * sweep
                            drawArc(
                                color = prize.sliceColor,
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = true,
                                topLeft = Offset(center.x - wheelRadius, center.y - wheelRadius),
                                size = Size(wheelRadius * 2f, wheelRadius * 2f),
                            )
                            drawArc(
                                color = Color.White.copy(alpha = 0.65f),
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = true,
                                topLeft = Offset(center.x - wheelRadius, center.y - wheelRadius),
                                size = Size(wheelRadius * 2f, wheelRadius * 2f),
                                style = Stroke(width = 3.5f),
                            )

                            // Crisp prize label along wedge bisector
                            val midAngleDeg = startAngle + sweep / 2f
                            val midRad = midAngleDeg * PI / 180.0
                            val tx = center.x + (cos(midRad) * wheelRadius * 0.63f).toFloat()
                            val ty = center.y + (sin(midRad) * wheelRadius * 0.63f).toFloat()

                            drawContext.canvas.nativeCanvas.apply {
                                save()
                                rotate(midAngleDeg + 90f, tx, ty)
                                val paint = android.graphics.Paint().apply {
                                    isAntiAlias = true
                                    color = if (prize.isJackpot) android.graphics.Color.rgb(6, 41, 55) else android.graphics.Color.WHITE
                                    textSize = wheelRadius * 0.17f
                                    textAlign = android.graphics.Paint.Align.CENTER
                                    isFakeBoldText = true
                                }
                                drawText(prize.label, tx, ty + paint.textSize * 0.34f, paint)
                                if (prize.isJackpot) {
                                    paint.textSize = wheelRadius * 0.085f
                                    drawText("JACKPOT", tx, ty - wheelRadius * 0.14f, paint)
                                }
                                restore()
                            }
                        }
                    }

                    // Alternating glowing arcade rim bulbs
                    for (b in 0 until 16) {
                        val ang = (b * 22.5) * PI / 180.0
                        val bx = center.x + (cos(ang) * (outerRadius * 0.94f)).toFloat()
                        val by = center.y + (sin(ang) * (outerRadius * 0.94f)).toFloat()
                        val lit = if (b % 2 == 0) bulbPulse else 1f - bulbPulse
                        drawCircle(
                            color = Color.White.copy(alpha = 0.45f + 0.55f * lit),
                            radius = outerRadius * 0.036f,
                            center = Offset(bx, by),
                        )
                    }

                    // Glossy center hub medallion
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color.White, MangoGold, Color(0xFFD97706)),
                            center = Offset(center.x - 6f, center.y - 6f),
                            radius = wheelRadius * 0.24f,
                        ),
                        radius = wheelRadius * 0.22f,
                        center = center,
                    )
                    drawCircle(
                        color = Color.White,
                        radius = wheelRadius * 0.22f,
                        center = center,
                        style = Stroke(width = 4f),
                    )

                    // Top pointer arrow
                    val pointerPath = Path().apply {
                        moveTo(center.x, center.y - wheelRadius + 16f)
                        lineTo(center.x - 20f, center.y - outerRadius - 10f)
                        lineTo(center.x + 20f, center.y - outerRadius - 10f)
                        close()
                    }
                    drawPath(pointerPath, color = HibiscusMagenta)
                    drawPath(pointerPath, color = Color.White, style = Stroke(width = 3.5f))
                }
            }

            if (lastWonPrize != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (lastWonPrize!!.isJackpot) {
                        "JACKPOT! +${lastWonPrize!!.coins} Coins!"
                    } else {
                        "Last Win: +${lastWonPrize!!.coins} Tropical Coins!"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = MangoGold,
                )
            }

            Spacer(Modifier.height(16.dp))

            Glossy3DButton(
                text = when {
                    isSpinning -> "Spinning…"
                    isFree -> stringResource(R.string.btn_spin_free)
                    else -> stringResource(R.string.btn_spin_bonus)
                },
                leadingIcon = Icons.Rounded.Casino,
                tag = "spin_wheel_button",
                enabled = canSpin,
                topColor = if (isFree) EmeraldPalm else GoldButtonTop,
                midColor = if (isFree) Color(0xFF1BB55C) else GoldButtonMid,
                lipColor = if (isFree) EmeraldDeep else GoldButtonLip,
                contentColor = if (isFree) Color.White else GoldButtonText,
                onClick = {
                    if (!canSpin) return@Glossy3DButton
                    isSpinning = true
                    lastWonPrize = null
                    val winningIndex = Random.nextInt(prizes.size)
                    val prize = prizes[winningIndex]
                    val sweep = 360f / prizes.size
                    val currentMod = ((wheelRotation.value % 360f) + 360f) % 360f
                    // Pointer is at top (-90 deg); slice `winningIndex` aligns with pointer when rotation % 360 == (360 - winningIndex * sweep) % 360
                    val desiredMod = ((360f - winningIndex * sweep) % 360f + 360f) % 360f
                    val deltaMod = ((desiredMod - currentMod) % 360f + 360f) % 360f
                    val extraTurns = (5 + Random.nextInt(3)) * 360f
                    val targetAngle = wheelRotation.value + extraTurns + deltaMod

                    scope.launch {
                        var lastStep = floor(wheelRotation.value / sweep).toInt()
                        wheelRotation.animateTo(
                            targetValue = targetAngle,
                            animationSpec = tween(
                                durationMillis = 3900,
                                easing = CubicBezierEasing(0.14f, 0.88f, 0.22f, 1.0f),
                            ),
                        ) {
                            val currentStep = floor(value / sweep).toInt()
                            if (currentStep != lastStep) {
                                lastStep = currentStep
                                soundEngine.playWheelTick()
                                haptics.tickLight()
                            }
                        }

                        lastWonPrize = prize
                        soundEngine.playRewardFanfare()
                        haptics.boomHeavy()
                        onRecordSpinPrize(prize, isFree, bonusCost) {
                            isSpinning = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
