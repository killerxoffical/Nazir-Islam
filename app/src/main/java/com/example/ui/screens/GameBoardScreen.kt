package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.BoardThemeSpec
import com.example.game.BOARD_SIZE
import com.example.game.FruitType
import com.example.game.GamePhase
import com.example.game.GridPos
import com.example.game.LevelObjective
import com.example.game.SpecialType
import com.example.ui.components.CoinStatPill
import com.example.ui.components.FrostedCard3D
import com.example.ui.components.GlassHudPill
import com.example.ui.components.Glossy3DButton
import com.example.ui.components.GoldButtonLip
import com.example.ui.components.GoldButtonMid
import com.example.ui.components.GoldButtonText
import com.example.ui.components.GoldButtonTop
import com.example.ui.components.MiniFruitIcon
import com.example.ui.components.StarRatingRow3D
import com.example.ui.components.drawTropicalFruit3D
import com.example.ui.theme.DeepOcean
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPalm
import com.example.ui.theme.FrostedGlassDark
import com.example.ui.theme.HibiscusMagenta
import com.example.ui.theme.LagoonTurquoise
import com.example.ui.theme.MangoGold
import com.example.ui.theme.SoftMintText
import com.example.ui.theme.TropicalCoral
import com.example.viewmodel.GameUiState
import com.example.viewmodel.GameViewModel
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun GameBoardScreen(
    gameViewModel: GameViewModel,
    boardTheme: BoardThemeSpec,
    coins: Int,
    sfxEnabled: Boolean,
    onToggleSfx: () -> Unit,
    onVictoryAchieved: (levelNumber: Int, score: Int, stars: Int, coinReward: Int) -> Unit,
    onBuyExtraMoves: (onSuccess: () -> Unit) -> Unit,
    onNextLevel: (Int) -> Unit,
    onExitToMap: () -> Unit,
) {
    BackHandler { onExitToMap() }

    val state by gameViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.phase, state.victoryReported) {
        if (state.phase == GamePhase.VICTORY && !state.victoryReported) {
            gameViewModel.markVictoryReported()
            onVictoryAchieved(
                state.level.levelNumber,
                state.score,
                state.starsEarned,
                state.level.coinReward,
            )
        }
    }

    // Smooth board screen-shake animation on big combos
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(state.shakeTrigger) {
        if (state.shakeTrigger > 0) {
            for (i in 0 until 4) {
                val mag = (4 - i) * 3.5f
                shakeOffset.animateTo(if (i % 2 == 0) mag else -mag, tween(36))
            }
            shakeOffset.animateTo(0f, tween(40))
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_game_board_bg_1797345579286),
            contentDescription = "Sunlit tropical lagoon puzzle backdrop",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            DeepOcean.copy(alpha = 0.65f),
                            boardTheme.boardFillColor.copy(alpha = 0.32f),
                            DeepOcean.copy(alpha = 0.78f),
                        )
                    )
                )
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            val isWide = maxWidth >= 680.dp

            if (isWide) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .widthIn(min = 240.dp, max = 300.dp)
                            .fillMaxHeight(),
                    ) {
                        GameTopActionBar(
                            levelNumber = state.level.levelNumber,
                            levelName = state.level.name,
                            coins = coins,
                            sfxEnabled = sfxEnabled,
                            onBack = onExitToMap,
                            onToggleSfx = onToggleSfx,
                        )
                        GameObjectiveHud(state = state, boardTheme = boardTheme)
                        ScoreProgressCard(state = state, boardTheme = boardTheme)
                        SpecialLegendTipCard()
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                    ) {
                        Match3CanvasBoard(
                            state = state,
                            boardTheme = boardTheme,
                            onTileTapped = gameViewModel::onTileTapped,
                            onTileSwiped = gameViewModel::onTileSwiped,
                            modifier = Modifier
                                .fillMaxHeight(0.94f)
                                .aspectRatio(1f),
                        )
                    }
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 520.dp)
                        .align(Alignment.Center),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        GameTopActionBar(
                            levelNumber = state.level.levelNumber,
                            levelName = state.level.name,
                            coins = coins,
                            sfxEnabled = sfxEnabled,
                            onBack = onExitToMap,
                            onToggleSfx = onToggleSfx,
                        )
                        GameObjectiveHud(state = state, boardTheme = boardTheme)
                        ScoreProgressCard(state = state, boardTheme = boardTheme)
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                    ) {
                        Match3CanvasBoard(
                            state = state,
                            boardTheme = boardTheme,
                            onTileTapped = gameViewModel::onTileTapped,
                            onTileSwiped = gameViewModel::onTileSwiped,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f),
                        )
                    }

                    SpecialLegendTipCard()
                }
            }
        }

        // Animated Floating Combo Callout Banner
        AnimatedVisibility(
            visible = state.callout != null,
            enter = scaleIn(spring(dampingRatio = 0.55f, stiffness = 420f)) + fadeIn(tween(120)),
            exit = scaleOut(tween(180)) + fadeOut(tween(180)),
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-44).dp),
        ) {
            state.callout?.let { callout ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .shadow(18.dp, RoundedCornerShape(28.dp))
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(DeepOcean.copy(alpha = 0.90f), callout.accentColor.copy(alpha = 0.88f))
                            )
                        )
                        .border(2.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(28.dp))
                        .padding(horizontal = 24.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = callout.text,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            shadow = Shadow(DeepOcean, Offset(0f, 3f), 8f)
                        ),
                        color = Color.White,
                    )
                    if (callout.subtext.isNotEmpty()) {
                        Text(
                            text = callout.subtext,
                            style = MaterialTheme.typography.titleMedium,
                            color = MangoGold,
                        )
                    }
                }
            }
        }
    }

    // Victory Modal
    if (state.phase == GamePhase.VICTORY) {
        VictoryDialog(
            state = state,
            onReplay = { gameViewModel.startLevel(state.level.levelNumber) },
            onNextLevel = {
                val next = (state.level.levelNumber + 1).coerceAtMost(15)
                onNextLevel(next)
            },
            onBackToMap = onExitToMap,
        )
    }

    // Out-of-Moves Modal
    if (state.phase == GamePhase.OUT_OF_MOVES) {
        OutOfMovesDialog(
            coins = coins,
            onBuyExtraMoves = {
                onBuyExtraMoves {
                    gameViewModel.addExtraMoves(5)
                }
            },
            onRetry = { gameViewModel.startLevel(state.level.levelNumber) },
            onBackToMap = onExitToMap,
        )
    }
}

@Composable
private fun GameTopActionBar(
    levelNumber: Int,
    levelName: String,
    coins: Int,
    sfxEnabled: Boolean,
    onBack: () -> Unit,
    onToggleSfx: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .testTag("game_back_button")
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(FrostedGlassDark)
                    .border(1.2.dp, Color.White.copy(alpha = 0.32f), CircleShape),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = Color.White,
                )
            }
            Column {
                Text(
                    text = "LEVEL $levelNumber",
                    style = MaterialTheme.typography.labelMedium,
                    color = MangoGold,
                )
                Text(
                    text = levelName,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CoinStatPill(coins = coins)
            IconButton(
                onClick = onToggleSfx,
                modifier = Modifier
                    .testTag("game_sound_toggle")
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(FrostedGlassDark)
                    .border(1.2.dp, Color.White.copy(alpha = 0.32f), CircleShape),
            ) {
                Icon(
                    imageVector = if (sfxEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                    contentDescription = stringResource(R.string.cd_sound_toggle),
                    tint = if (sfxEnabled) LagoonTurquoise else SoftMintText.copy(alpha = 0.6f),
                )
            }
        }
    }
}

@Composable
private fun GameObjectiveHud(
    state: GameUiState,
    boardTheme: BoardThemeSpec,
) {
    val lowMoves = state.movesLeft <= 5
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(FrostedGlassDark)
            .border(1.4.dp, boardTheme.borderColor.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        // Moves Counter Badge
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        if (lowMoves) listOf(TropicalCoral, HibiscusMagenta)
                        else listOf(Color(0xFF145E73), Color(0xFF0A394A))
                    )
                )
                .border(1.5.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 6.dp),
        ) {
            Text(
                text = "MOVES",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f),
            )
            Text(
                text = state.movesLeft.toString(),
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
            )
        }

        // Live Objective Pills
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
        ) {
            for (obj in state.level.objectives) {
                val (cur, target) = state.objectiveProgress(obj)
                val done = cur >= target
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (done) EmeraldDeep.copy(alpha = 0.45f)
                            else Color.White.copy(alpha = 0.08f)
                        )
                        .border(
                            1.dp,
                            if (done) EmeraldPalm else Color.White.copy(alpha = 0.16f),
                            RoundedCornerShape(16.dp),
                        )
                        .padding(horizontal = 8.dp, vertical = 7.dp),
                ) {
                    when (obj) {
                        is LevelObjective.ScoreTarget -> Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Score goal",
                            tint = MangoGold,
                            modifier = Modifier.size(22.dp),
                        )
                        is LevelObjective.CollectFruit -> MiniFruitIcon(
                            fruit = obj.fruit,
                            modifier = Modifier.size(24.dp),
                        )
                        is LevelObjective.CreateSpecials -> MiniFruitIcon(
                            fruit = FruitType.MANGO,
                            special = SpecialType.STRIPED_H,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Spacer(Modifier.width(5.dp))
                    if (done) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Goal complete",
                            tint = EmeraldPalm,
                            modifier = Modifier.size(18.dp),
                        )
                    } else {
                        Text(
                            text = if (obj is LevelObjective.ScoreTarget) "$cur" else "$cur/$target",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreProgressCard(
    state: GameUiState,
    boardTheme: BoardThemeSpec,
) {
    val maxStar = state.level.starThresholds.third.coerceAtLeast(1)
    val progress = (state.score.toFloat() / maxStar.toFloat()).coerceIn(0f, 1f)
    val stars = state.currentStars()

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(FrostedGlassDark)
            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 7.dp),
    ) {
        Text(
            text = "${state.score}",
            style = MaterialTheme.typography.titleLarge,
            color = MangoGold,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(12.dp)
                .clip(RoundedCornerShape(50))
                .background(DeepOcean),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            listOf(boardTheme.accentGlow, MangoGold, TropicalCoral)
                        )
                    )
            )
        }
        StarRatingRow3D(stars = stars, starSize = 20.dp, spacing = 2.dp)
    }
}

@Composable
private fun SpecialLegendTipCard() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(FrostedGlassDark)
            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(18.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        SpecialChip(FruitType.MANGO, SpecialType.STRIPED_H, "4 = Striped")
        SpecialChip(FruitType.DRAGONFRUIT, SpecialType.WRAPPED, "L/T = Bomb")
        SpecialChip(FruitType.PINEAPPLE, SpecialType.COLOR_BOMB, "5 = Starfruit")
    }
}

@Composable
private fun SpecialChip(fruit: FruitType, special: SpecialType, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        MiniFruitIcon(fruit = fruit, special = special, modifier = Modifier.size(22.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = SoftMintText,
            maxLines = 1,
        )
    }
}

@Composable
private fun Match3CanvasBoard(
    state: GameUiState,
    boardTheme: BoardThemeSpec,
    onTileTapped: (GridPos) -> Unit,
    onTileSwiped: (GridPos, Int, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Continuous animations for special glows, starfruit spin, and hint halo
    val infinite = rememberInfiniteTransition(label = "board_idle")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "special_pulse",
    )
    val starSpin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(7000, easing = LinearEasing), RepeatMode.Restart),
        label = "star_spin",
    )

    // Phase-driven progress animatables
    val swapProgress = remember { Animatable(0f) }
    LaunchedEffect(state.activeSwap) {
        if (state.activeSwap != null) {
            swapProgress.snapTo(0f)
            swapProgress.animateTo(1f, tween(155, easing = FastOutSlowInEasing))
        } else {
            swapProgress.snapTo(0f)
        }
    }

    val clearProgress = remember { Animatable(0f) }
    LaunchedEffect(state.clearingPositions, state.beams, state.shockwaves, state.lightnings) {
        if (state.clearingPositions.isNotEmpty() || state.beams.isNotEmpty() || state.shockwaves.isNotEmpty()) {
            clearProgress.snapTo(0f)
            clearProgress.animateTo(1f, tween(245, easing = FastOutSlowInEasing))
        } else {
            clearProgress.snapTo(0f)
        }
    }

    val fallProgress = remember { Animatable(1f) }
    LaunchedEffect(state.boardGeneration) {
        fallProgress.snapTo(0f)
        fallProgress.animateTo(
            1f,
            spring(dampingRatio = 0.68f, stiffness = 360f),
        )
    }

    var dragStartCell by remember { mutableStateOf<GridPos?>(null) }
    var dragAccumX by remember { mutableFloatStateOf(0f) }
    var dragAccumY by remember { mutableFloatStateOf(0f) }
    var dragConsumed by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .testTag("match3_game_board")
            .shadow(22.dp, RoundedCornerShape(26.dp))
            .clip(RoundedCornerShape(26.dp))
            .background(boardTheme.boardFillColor)
            .border(
                width = 3.dp,
                brush = Brush.verticalGradient(
                    listOf(boardTheme.borderColor, MangoGold.copy(alpha = 0.85f), boardTheme.borderColor)
                ),
                shape = RoundedCornerShape(26.dp),
            )
            .padding(8.dp),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(state.level.levelNumber) {
                    detectTapGestures { offset ->
                        val cell = size.width / BOARD_SIZE.toFloat()
                        if (cell <= 0f) return@detectTapGestures
                        val c = (offset.x / cell).toInt().coerceIn(0, BOARD_SIZE - 1)
                        val r = (offset.y / cell).toInt().coerceIn(0, BOARD_SIZE - 1)
                        onTileTapped(GridPos(r, c))
                    }
                }
                .pointerInput(state.level.levelNumber) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            val cell = size.width / BOARD_SIZE.toFloat()
                            if (cell <= 0f) return@detectDragGestures
                            val c = (offset.x / cell).toInt().coerceIn(0, BOARD_SIZE - 1)
                            val r = (offset.y / cell).toInt().coerceIn(0, BOARD_SIZE - 1)
                            dragStartCell = GridPos(r, c)
                            dragAccumX = 0f
                            dragAccumY = 0f
                            dragConsumed = false
                        },
                        onDragEnd = { dragStartCell = null },
                        onDragCancel = { dragStartCell = null },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            if (dragConsumed) return@detectDragGestures
                            val start = dragStartCell ?: return@detectDragGestures
                            val threshold = (size.width / BOARD_SIZE.toFloat()) * 0.28f
                            dragAccumX += dragAmount.x
                            dragAccumY += dragAmount.y
                            if (abs(dragAccumX) > threshold || abs(dragAccumY) > threshold) {
                                dragConsumed = true
                                if (abs(dragAccumX) >= abs(dragAccumY)) {
                                    onTileSwiped(start, 0, if (dragAccumX > 0f) 1 else -1)
                                } else {
                                    onTileSwiped(start, if (dragAccumY > 0f) 1 else -1, 0)
                                }
                            }
                        },
                    )
                },
        ) {
            val cellSize = size.minDimension / BOARD_SIZE.toFloat()
            val pad = cellSize * 0.06f

            // 1. Draw recessed translucent 3D board cells (respecting scenic cutouts)
            for (r in 0 until BOARD_SIZE) {
                for (c in 0 until BOARD_SIZE) {
                    if (!state.level.isPlayable(r, c)) continue
                    val isEven = (r + c) % 2 == 0
                    val topLeft = Offset(c * cellSize + pad, r * cellSize + pad)
                    val rectSize = Size(cellSize - pad * 2f, cellSize - pad * 2f)
                    drawRoundRect(
                        color = if (isEven) boardTheme.cellLightColor else boardTheme.cellDarkColor,
                        topLeft = topLeft,
                        size = rectSize,
                        cornerRadius = CornerRadius(cellSize * 0.22f, cellSize * 0.22f),
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.08f),
                        topLeft = topLeft,
                        size = rectSize,
                        cornerRadius = CornerRadius(cellSize * 0.22f, cellSize * 0.22f),
                        style = Stroke(width = 1.5f),
                    )
                }
            }

            // 2. Highlight selected cell & idle hint pair
            state.selectedPos?.let { sel ->
                drawRoundRect(
                    color = MangoGold.copy(alpha = 0.35f + 0.25f * pulse),
                    topLeft = Offset(sel.col * cellSize + pad, sel.row * cellSize + pad),
                    size = Size(cellSize - pad * 2f, cellSize - pad * 2f),
                    cornerRadius = CornerRadius(cellSize * 0.22f, cellSize * 0.22f),
                )
                drawRoundRect(
                    color = MangoGold,
                    topLeft = Offset(sel.col * cellSize + pad, sel.row * cellSize + pad),
                    size = Size(cellSize - pad * 2f, cellSize - pad * 2f),
                    cornerRadius = CornerRadius(cellSize * 0.22f, cellSize * 0.22f),
                    style = Stroke(width = 4f),
                )
            }

            state.hintPair?.let { (hA, hB) ->
                for (h in listOf(hA, hB)) {
                    drawRoundRect(
                        color = LagoonTurquoise.copy(alpha = 0.25f + 0.35f * pulse),
                        topLeft = Offset(h.col * cellSize + pad, h.row * cellSize + pad),
                        size = Size(cellSize - pad * 2f, cellSize - pad * 2f),
                        cornerRadius = CornerRadius(cellSize * 0.24f, cellSize * 0.24f),
                        style = Stroke(width = 4.5f),
                    )
                }
            }

            // 3. Draw 3D Tropical Fruits with swap, gravity-fall, and pop-clear interpolation
            val swap = state.activeSwap
            val sProg = swapProgress.value
            val cProg = clearProgress.value
            val fProg = fallProgress.value.coerceIn(0f, 1.15f)

            for (r in 0 until state.board.size) {
                val rowList = state.board[r]
                for (c in 0 until rowList.size) {
                    val tile = rowList[c] ?: continue
                    val pos = GridPos(r, c)

                    var drawRow = r.toFloat()
                    var drawCol = c.toFloat()
                    var tileScale = 1f
                    var tileAlpha = 1f

                    // Gravity drop interpolation
                    if (tile.fromRow != r || tile.fromCol != c) {
                        val clamped = fProg.coerceIn(0f, 1f)
                        drawRow = tile.fromRow + (r - tile.fromRow) * clamped
                        drawCol = tile.fromCol + (c - tile.fromCol) * clamped
                    }

                    // Active swap / bounce-back interpolation
                    if (swap != null) {
                        val t = if (swap.isReverting) (1f - sProg) else sProg
                        if (pos == swap.first) {
                            drawRow = swap.first.row + (swap.second.row - swap.first.row) * t
                            drawCol = swap.first.col + (swap.second.col - swap.first.col) * t
                            tileScale = 1f + 0.12f * sin(t * PI).toFloat()
                        } else if (pos == swap.second) {
                            drawRow = swap.second.row + (swap.first.row - swap.second.row) * t
                            drawCol = swap.second.col + (swap.first.col - swap.second.col) * t
                            tileScale = 1f + 0.08f * sin(t * PI).toFloat()
                        }
                    }

                    // Pop-out clear burst
                    if (pos in state.clearingPositions) {
                        tileScale = 1f + 0.35f * sin(cProg * PI).toFloat() - cProg * 0.75f
                        tileAlpha = (1f - cProg).coerceIn(0f, 1f)
                    } else if (pos == state.selectedPos) {
                        tileScale = 1.08f + 0.04f * pulse
                    }

                    val center = Offset(
                        x = (drawCol + 0.5f) * cellSize,
                        y = (drawRow + 0.5f) * cellSize,
                    )
                    val radius = cellSize * 0.41f * tileScale.coerceAtLeast(0.05f)

                    drawTropicalFruit3D(
                        center = center,
                        radius = radius,
                        fruit = tile.fruit,
                        special = tile.special,
                        pulse = pulse,
                        rotationDeg = starSpin,
                        alpha = tileAlpha,
                    )
                }
            }

            // 4. Special VFX: Striped Laser Beams
            for (beam in state.beams) {
                val beamAlpha = (1f - cProg).coerceIn(0f, 1f)
                val thickness = cellSize * (0.52f * (1f - cProg * 0.45f))
                if (beam.isHorizontal) {
                    val y = (beam.index + 0.5f) * cellSize
                    drawLine(
                        color = beam.color.copy(alpha = 0.70f * beamAlpha),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = thickness,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.95f * beamAlpha),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = thickness * 0.38f,
                        cap = StrokeCap.Round,
                    )
                } else {
                    val x = (beam.index + 0.5f) * cellSize
                    drawLine(
                        color = beam.color.copy(alpha = 0.70f * beamAlpha),
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = thickness,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.95f * beamAlpha),
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = thickness * 0.38f,
                        cap = StrokeCap.Round,
                    )
                }
            }

            // 5. Special VFX: Wrapped Shockwaves
            for (wave in state.shockwaves) {
                val waveAlpha = (1f - cProg).coerceIn(0f, 1f)
                val center = Offset((wave.col + 0.5f) * cellSize, (wave.row + 0.5f) * cellSize)
                val radius = cellSize * wave.radiusCells * (0.35f + 0.85f * cProg)
                drawCircle(
                    color = wave.color.copy(alpha = 0.35f * waveAlpha),
                    radius = radius,
                    center = center,
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.90f * waveAlpha),
                    radius = radius,
                    center = center,
                    style = Stroke(width = 8f * waveAlpha),
                )
            }

            // 6. Special VFX: Color Bomb Rainbow Lightning Arcs
            for (bolt in state.lightnings) {
                val boltAlpha = (1f - cProg).coerceIn(0f, 1f)
                val start = Offset((bolt.from.col + 0.5f) * cellSize, (bolt.from.row + 0.5f) * cellSize)
                for (target in bolt.targets) {
                    val end = Offset((target.col + 0.5f) * cellSize, (target.row + 0.5f) * cellSize)
                    drawLine(
                        color = bolt.color.copy(alpha = 0.80f * boltAlpha),
                        start = start,
                        end = end,
                        strokeWidth = 10f * boltAlpha,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.95f * boltAlpha),
                        start = start,
                        end = end,
                        strokeWidth = 4f * boltAlpha,
                        cap = StrokeCap.Round,
                    )
                }
            }

            // 7. Juicy Splash Particles
            for (p in state.particles) {
                val pAlpha = (1f - cProg).coerceIn(0f, 1f)
                val px = (p.col + p.vx * cProg * 1.6f) * cellSize
                val py = (p.row + p.vy * cProg * 1.6f + 0.9f * cProg * cProg) * cellSize
                val pr = p.sizeDp.dp.toPx() * (1f - cProg * 0.4f)
                drawCircle(
                    color = p.color.copy(alpha = pAlpha),
                    radius = pr,
                    center = Offset(px, py),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.65f * pAlpha),
                    radius = pr * 0.4f,
                    center = Offset(px - pr * 0.25f, py - pr * 0.25f),
                )
            }
        }
    }
}

@Composable
private fun VictoryDialog(
    state: GameUiState,
    onReplay: () -> Unit,
    onNextLevel: () -> Unit,
    onBackToMap: () -> Unit,
) {
    Dialog(onDismissRequest = onBackToMap) {
        FrostedCard3D(
            modifier = Modifier.fillMaxWidth(),
            borderColor = MangoGold,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MangoGold,
                    modifier = Modifier.size(36.dp),
                )
                Text(
                    text = "ISLAND CLEARED!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Level ${state.level.levelNumber} • ${state.level.name}",
                    style = MaterialTheme.typography.titleSmall,
                    color = SoftMintText,
                )

                Spacer(Modifier.height(14.dp))
                StarRatingRow3D(stars = state.starsEarned, starSize = 44.dp, spacing = 8.dp)
                Spacer(Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    GlassHudPill(
                        borderColor = LagoonTurquoise.copy(alpha = 0.6f),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Score: ${state.score}", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    }
                    GlassHudPill(
                        borderColor = MangoGold.copy(alpha = 0.7f),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Rounded.MonetizationOn, null, tint = MangoGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("+${state.level.coinReward}", style = MaterialTheme.typography.titleMedium, color = MangoGold)
                    }
                }

                Spacer(Modifier.height(20.dp))

                if (state.level.levelNumber < 15) {
                    Glossy3DButton(
                        text = stringResource(R.string.btn_next_level),
                        leadingIcon = Icons.Rounded.PlayArrow,
                        tag = "victory_next_level_button",
                        topColor = EmeraldPalm,
                        midColor = Color(0xFF1BB55C),
                        lipColor = EmeraldDeep,
                        onClick = onNextLevel,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(10.dp))
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Glossy3DButton(
                        text = stringResource(R.string.btn_replay),
                        leadingIcon = Icons.Rounded.Refresh,
                        tag = "victory_replay_button",
                        topColor = LagoonTurquoise,
                        midColor = Color(0xFF009AA6),
                        lipColor = Color(0xFF005C66),
                        onClick = onReplay,
                        modifier = Modifier.weight(1f),
                    )
                    Glossy3DButton(
                        text = stringResource(R.string.btn_back_to_map),
                        tag = "victory_map_button",
                        onClick = onBackToMap,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun OutOfMovesDialog(
    coins: Int,
    onBuyExtraMoves: () -> Unit,
    onRetry: () -> Unit,
    onBackToMap: () -> Unit,
) {
    Dialog(onDismissRequest = onBackToMap) {
        FrostedCard3D(
            modifier = Modifier.fillMaxWidth(),
            borderColor = TropicalCoral,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
            ) {
                Text(
                    text = "OUT OF MOVES!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "You're so close! Grab 5 extra tropical moves or retry fresh.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SoftMintText,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(14.dp))
                CoinStatPill(coins = coins)
                Spacer(Modifier.height(18.dp))

                Glossy3DButton(
                    text = stringResource(R.string.btn_extra_moves),
                    leadingIcon = Icons.Rounded.MonetizationOn,
                    tag = "buy_extra_moves_button",
                    enabled = coins >= 100,
                    topColor = GoldButtonTop,
                    midColor = GoldButtonMid,
                    lipColor = GoldButtonLip,
                    contentColor = GoldButtonText,
                    onClick = onBuyExtraMoves,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Glossy3DButton(
                        text = stringResource(R.string.btn_replay),
                        leadingIcon = Icons.Rounded.Refresh,
                        tag = "retry_level_button",
                        onClick = onRetry,
                        modifier = Modifier.weight(1f),
                    )
                    Glossy3DButton(
                        text = stringResource(R.string.btn_back_to_map),
                        tag = "out_of_moves_map_button",
                        topColor = LagoonTurquoise,
                        midColor = Color(0xFF009AA6),
                        lipColor = Color(0xFF005C66),
                        onClick = onBackToMap,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
