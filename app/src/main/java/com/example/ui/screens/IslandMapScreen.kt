package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.LevelRecord
import com.example.game.IslandBiome
import com.example.game.LevelCatalog
import com.example.game.LevelConfig
import com.example.game.LevelObjective
import com.example.game.SpecialType
import com.example.ui.components.CoinStatPill
import com.example.ui.components.FrostedCard3D
import com.example.ui.components.GlassHudPill
import com.example.ui.components.Glossy3DButton
import com.example.ui.components.MiniFruitIcon
import com.example.ui.components.StarRatingRow3D
import com.example.ui.components.StarStatPill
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
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun IslandMapScreen(
    dashboard: PlayerDashboardData,
    onPlayLevel: (Int) -> Unit,
    onOpenDailyRewards: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenSettings: () -> Unit,
    onButtonSound: () -> Unit,
) {
    var briefingLevel by remember { mutableStateOf<LevelConfig?>(null) }
    val scrollState = rememberScrollState()

    // Scroll initially toward the player's current unlocked frontier level (bottom = Level 1, top = Level 15)
    LaunchedEffect(dashboard.profile.highestUnlockedLevel) {
        val targetFraction = 1f - ((dashboard.profile.highestUnlockedLevel - 1) / 14f).coerceIn(0f, 1f)
        val targetPx = (scrollState.maxValue * targetFraction).roundToInt()
        scrollState.animateScrollTo(targetPx)
    }

    val pulseTransition = rememberInfiniteTransition(label = "map_pulse")
    val frontierPulse by pulseTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "frontier_pulse",
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed painterly 3D Tropical Archipelago Map backdrop
        Image(
            painter = painterResource(id = R.drawable.img_lagoon_map_bg_1797345452923),
            contentDescription = "Tropical island archipelago saga map",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to DeepOcean.copy(alpha = 0.42f),
                        0.5f to Color.Transparent,
                        1.0f to DeepOcean.copy(alpha = 0.52f),
                    )
                )
        )

        // Winding Scrollable 15-Level Island Saga Path
        val levels = LevelCatalog.levels
        val totalMapHeight = 1660.dp

        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
            contentAlignment = Alignment.TopCenter,
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .height(totalMapHeight)
                    .padding(top = 110.dp, bottom = 120.dp),
            ) {
                val mapW = constraints.maxWidth.toFloat()
                val mapH = constraints.maxHeight.toFloat()

                // Compute smooth winding S-curve coordinates (Level 1 at bottom, Level 15 at top)
                val nodeCoords = remember(mapW, mapH) {
                    levels.mapIndexed { idx, _ ->
                        val t = idx / (levels.size - 1f)
                        val y = mapH * (0.94f - t * 0.88f)
                        val wave = sin(idx * 0.95 + 0.4).toFloat()
                        val x = mapW * (0.50f + wave * 0.27f)
                        Offset(x, y)
                    }
                }

                // Draw glowing golden-pearl connecting path + biome dividers
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (nodeCoords.size >= 2) {
                        val path = Path().apply {
                            moveTo(nodeCoords.first().x, nodeCoords.first().y)
                            for (i in 0 until nodeCoords.lastIndex) {
                                val p0 = nodeCoords[i]
                                val p1 = nodeCoords[i + 1]
                                val midY = (p0.y + p1.y) / 2f
                                cubicTo(p0.x, midY, p1.x, midY, p1.x, p1.y)
                            }
                        }
                        // Deep water shadow under path
                        drawPath(
                            path = path,
                            color = DeepOcean.copy(alpha = 0.55f),
                            style = Stroke(width = 24f, cap = StrokeCap.Round),
                        )
                        // Golden pearl dashed trail
                        drawPath(
                            path = path,
                            brush = Brush.verticalGradient(
                                listOf(MangoGold, TropicalCoral, LagoonTurquoise)
                            ),
                            style = Stroke(
                                width = 11f,
                                cap = StrokeCap.Round,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f, 16f)),
                            ),
                        )
                    }
                }

                // Biome Zone Floating Banners
                BiomeZoneBanner(
                    biome = IslandBiome.VOLCANO_OASIS,
                    subtitle = "Levels 11–15",
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset { IntOffset(0, (mapH * 0.01f).roundToInt()) },
                )
                BiomeZoneBanner(
                    biome = IslandBiome.SUNSET_REEF,
                    subtitle = "Levels 6–10",
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset { IntOffset(0, (mapH * 0.35f).roundToInt()) },
                )
                BiomeZoneBanner(
                    biome = IslandBiome.LAGOON_COVE,
                    subtitle = "Levels 1–5",
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset { IntOffset(0, (mapH * 0.69f).roundToInt()) },
                )

                // Interactive 3D Level Nodes
                levels.forEachIndexed { idx, config ->
                    val center = nodeCoords[idx]
                    val unlocked = config.levelNumber <= dashboard.profile.highestUnlockedLevel
                    val isCurrent = config.levelNumber == dashboard.profile.highestUnlockedLevel
                    val record = dashboard.levels[config.levelNumber]

                    LevelMedallionNode(
                        config = config,
                        record = record,
                        unlocked = unlocked,
                        isCurrentFrontier = isCurrent,
                        pulseScale = if (isCurrent) frontierPulse else 1f,
                        onClick = {
                            if (unlocked) {
                                onButtonSound()
                                briefingLevel = config
                            }
                        },
                        modifier = Modifier.offset {
                            IntOffset(
                                x = (center.x - 42.dp.toPx()).roundToInt(),
                                y = (center.y - 42.dp.toPx()).roundToInt(),
                            )
                        },
                    )
                }
            }
        }

        // Top Glassmorphic HUD Bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .align(Alignment.TopCenter),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StarStatPill(stars = dashboard.profile.totalStars)
                CoinStatPill(
                    coins = dashboard.profile.coins,
                    onClick = {
                        onButtonSound()
                        onOpenDailyRewards()
                    },
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlassHudPill(borderColor = EmeraldPalm.copy(alpha = 0.65f)) {
                    Icon(
                        imageVector = Icons.Rounded.CloudDone,
                        contentDescription = stringResource(R.string.cloud_sync_badge),
                        tint = EmeraldPalm,
                        modifier = Modifier.size(18.dp),
                    )
                }

                IconButton(
                    onClick = {
                        onButtonSound()
                        onOpenSettings()
                    },
                    modifier = Modifier
                        .testTag("settings_button")
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(FrostedGlassDark)
                        .border(1.2.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = stringResource(R.string.cd_settings),
                        tint = Color.White,
                    )
                }
            }
        }

        // Floating Glossy Bottom Navigation Bar (explicitly respects navigationBarsPadding!)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp)
                .widthIn(max = 460.dp)
                .fillMaxWidth(),
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(18.dp, RoundedCornerShape(30.dp))
                    .clip(RoundedCornerShape(30.dp))
                    .background(
                        Brush.verticalGradient(listOf(Color(0xEB0E4357), Color(0xF505232E)))
                    )
                    .border(1.5.dp, LagoonTurquoise.copy(alpha = 0.55f), RoundedCornerShape(30.dp))
                    .padding(horizontal = 8.dp, vertical = 8.dp),
            ) {
                BottomHubButton(
                    icon = Icons.Rounded.Map,
                    label = stringResource(R.string.nav_island_map),
                    selected = true,
                    hasBadge = false,
                    tag = "nav_map_button",
                    onClick = { onButtonSound() },
                    modifier = Modifier.weight(1f),
                )
                BottomHubButton(
                    icon = Icons.Rounded.CardGiftcard,
                    label = stringResource(R.string.nav_daily_rewards),
                    selected = false,
                    hasBadge = dashboard.hasDailyRewardAvailable,
                    tag = "nav_daily_rewards_button",
                    onClick = {
                        onButtonSound()
                        onOpenDailyRewards()
                    },
                    modifier = Modifier.weight(1f),
                )
                BottomHubButton(
                    icon = Icons.Rounded.Palette,
                    label = stringResource(R.string.nav_themes),
                    selected = false,
                    hasBadge = false,
                    tag = "nav_themes_button",
                    onClick = {
                        onButtonSound()
                        onOpenThemes()
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    briefingLevel?.let { level ->
        LevelBriefingDialog(
            level = level,
            record = dashboard.levels[level.levelNumber],
            onDismiss = { briefingLevel = null },
            onPlay = {
                briefingLevel = null
                onPlayLevel(level.levelNumber)
            },
        )
    }
}

@Composable
private fun BiomeZoneBanner(
    biome: IslandBiome,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .shadow(10.dp, RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .background(
                Brush.horizontalGradient(
                    listOf(biome.secondaryColor.copy(alpha = 0.92f), biome.badgeColor.copy(alpha = 0.92f))
                )
            )
            .border(1.5.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(50))
            .padding(horizontal = 18.dp, vertical = 7.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = biome.title.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
        )
        Text(
            text = "• $subtitle",
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.88f),
        )
    }
}

@Composable
private fun LevelMedallionNode(
    config: LevelConfig,
    record: LevelRecord?,
    unlocked: Boolean,
    isCurrentFrontier: Boolean,
    pulseScale: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val stars = record?.stars ?: 0
    val topColor = when {
        !unlocked -> Color(0xFF47646E)
        isCurrentFrontier -> Color(0xFFFFA857)
        else -> config.biome.badgeColor
    }
    val bottomColor = when {
        !unlocked -> Color(0xFF283E46)
        isCurrentFrontier -> HibiscusMagenta
        else -> config.biome.secondaryColor
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .width(84.dp)
            .scale(pulseScale)
            .testTag("level_node_${config.levelNumber}")
            .clickable(enabled = unlocked, onClick = onClick),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(64.dp)
                .shadow(if (unlocked) 12.dp else 4.dp, CircleShape)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
                .border(
                    width = if (isCurrentFrontier) 3.dp else 2.dp,
                    color = if (isCurrentFrontier) MangoGold else Color.White.copy(alpha = if (unlocked) 0.80f else 0.30f),
                    shape = CircleShape,
                ),
        ) {
            // Gloss specular crescent at top of medallion
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 5.dp)
                    .size(width = 34.dp, height = 11.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = if (unlocked) 0.35f else 0.12f))
            )

            if (unlocked) {
                Text(
                    text = config.levelNumber.toString(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Locked level ${config.levelNumber}",
                    tint = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(24.dp),
                )
            }
        }

        Spacer(Modifier.height(3.dp))

        if (unlocked) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(DeepOcean.copy(alpha = 0.78f))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                StarRatingRow3D(stars = stars, starSize = 15.dp, spacing = 1.dp)
            }
        }
    }
}

@Composable
private fun BottomHubButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    hasBadge: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = if (selected) {
        Brush.horizontalGradient(listOf(TropicalCoral, HibiscusMagenta))
    } else {
        Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .testTag(tag)
            .clip(RoundedCornerShape(22.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 6.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) Color.White else SoftMintText,
                    modifier = Modifier.size(24.dp),
                )
                if (hasBadge) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 4.dp, y = (-2).dp)
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(MangoGold)
                            .border(1.5.dp, DeepOcean, CircleShape)
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) Color.White else SoftMintText,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun LevelBriefingDialog(
    level: LevelConfig,
    record: LevelRecord?,
    onDismiss: () -> Unit,
    onPlay: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        FrostedCard3D(
            modifier = Modifier.fillMaxWidth(),
            borderColor = level.biome.badgeColor.copy(alpha = 0.85f),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.align(Alignment.Center),
                    ) {
                        Text(
                            text = level.biome.title.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = level.biome.badgeColor,
                        )
                        Text(
                            text = "Level ${level.levelNumber}: ${level.name}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(40.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = SoftMintText,
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                StarRatingRow3D(stars = record?.stars ?: 0, starSize = 32.dp, spacing = 6.dp)
                if ((record?.bestScore ?: 0) > 0) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Best Score: ${record?.bestScore}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MangoGold,
                    )
                }

                Spacer(Modifier.height(16.dp))

                // Objectives box
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp))
                        .padding(14.dp),
                ) {
                    Text(
                        text = "ISLAND GOALS • ${level.moves} MOVES",
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftMintText,
                    )
                    for (obj in level.objectives) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            when (obj) {
                                is LevelObjective.ScoreTarget -> {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = MangoGold,
                                        modifier = Modifier.size(28.dp),
                                    )
                                    Text(
                                        text = "Reach ${obj.targetScore} Points",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                    )
                                }
                                is LevelObjective.CollectFruit -> {
                                    MiniFruitIcon(
                                        fruit = obj.fruit,
                                        modifier = Modifier.size(30.dp),
                                    )
                                    Text(
                                        text = "Collect ${obj.targetCount} ${obj.fruit.displayName}s",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                    )
                                }
                                is LevelObjective.CreateSpecials -> {
                                    MiniFruitIcon(
                                        fruit = com.example.game.FruitType.MANGO,
                                        special = SpecialType.STRIPED_H,
                                        modifier = Modifier.size(30.dp),
                                    )
                                    Text(
                                        text = "Create ${obj.targetCount} Special Candies",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MonetizationOn,
                        contentDescription = null,
                        tint = MangoGold,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "Clear Reward: +${level.coinReward} Coins",
                        style = MaterialTheme.typography.labelMedium,
                        color = MangoGold,
                    )
                }

                Spacer(Modifier.height(18.dp))

                Glossy3DButton(
                    text = stringResource(R.string.btn_play_level),
                    leadingIcon = Icons.Rounded.PlayArrow,
                    tag = "play_level_cta",
                    topColor = EmeraldPalm,
                    midColor = Color(0xFF1BB55C),
                    lipColor = EmeraldDeep,
                    onClick = onPlay,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
