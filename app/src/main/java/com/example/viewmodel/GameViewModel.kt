package com.example.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticsManager
import com.example.audio.SoundEngine
import com.example.game.ActiveSwap
import com.example.game.BOARD_SIZE
import com.example.game.BeamVfx
import com.example.game.FloatingCallout
import com.example.game.FruitType
import com.example.game.GamePhase
import com.example.game.GridPos
import com.example.game.LevelCatalog
import com.example.game.LevelConfig
import com.example.game.LevelObjective
import com.example.game.LightningVfx
import com.example.game.Match3Engine
import com.example.game.ResolutionResult
import com.example.game.ShockwaveVfx
import com.example.game.SpecialType
import com.example.game.SplashParticle
import com.example.game.Tile
import com.example.ui.theme.HibiscusMagenta
import com.example.ui.theme.LagoonTurquoise
import com.example.ui.theme.MangoGold
import com.example.ui.theme.TropicalCoral
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class GameUiState(
    val level: LevelConfig = LevelCatalog.getLevel(1),
    val board: List<List<Tile?>> = emptyList(),
    val phase: GamePhase = GamePhase.IDLE,
    val movesLeft: Int = 18,
    val score: Int = 0,
    val collectedFruits: Map<FruitType, Int> = emptyMap(),
    val specialsCreated: Int = 0,
    val selectedPos: GridPos? = null,
    val activeSwap: ActiveSwap? = null,
    val clearingPositions: Set<GridPos> = emptySet(),
    val hintPair: Pair<GridPos, GridPos>? = null,
    val beams: List<BeamVfx> = emptyList(),
    val shockwaves: List<ShockwaveVfx> = emptyList(),
    val lightnings: List<LightningVfx> = emptyList(),
    val particles: List<SplashParticle> = emptyList(),
    val callout: FloatingCallout? = null,
    val shakeTrigger: Int = 0,
    val boardGeneration: Int = 0,
    val starsEarned: Int = 0,
    val victoryReported: Boolean = false,
) {
    fun currentStars(): Int {
        val (s1, s2, s3) = level.starThresholds
        return when {
            score >= s3 -> 3
            score >= s2 -> 2
            score >= s1 -> 1
            else -> 0
        }
    }

    fun objectiveProgress(obj: LevelObjective): Pair<Int, Int> = when (obj) {
        is LevelObjective.ScoreTarget -> score.coerceAtMost(obj.targetScore) to obj.targetScore
        is LevelObjective.CollectFruit -> (collectedFruits[obj.fruit] ?: 0).coerceAtMost(obj.targetCount) to obj.targetCount
        is LevelObjective.CreateSpecials -> specialsCreated.coerceAtMost(obj.targetCount) to obj.targetCount
    }

    fun allObjectivesComplete(): Boolean = level.objectives.all { obj ->
        val (cur, target) = objectiveProgress(obj)
        cur >= target
    }
}

class GameViewModel(
    private val soundEngine: SoundEngine,
    private val haptics: HapticsManager,
) : ViewModel() {

    private val engine = Match3Engine()
    private var grid: Array<Array<Tile?>> = Array(BOARD_SIZE) { arrayOfNulls(BOARD_SIZE) }
    private var currentConfig: LevelConfig = LevelCatalog.getLevel(1)

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var hintJob: Job? = null
    private var loopJob: Job? = null

    fun startLevel(levelNumber: Int) {
        loopJob?.cancel()
        hintJob?.cancel()
        currentConfig = LevelCatalog.getLevel(levelNumber)
        grid = engine.generateInitialBoard(currentConfig)
        _uiState.value = GameUiState(
            level = currentConfig,
            board = grid.toImmutableBoard(),
            phase = GamePhase.IDLE,
            movesLeft = currentConfig.moves,
            score = 0,
            collectedFruits = emptyMap(),
            specialsCreated = 0,
            boardGeneration = 1,
        )
        scheduleIdleHint()
    }

    fun onTileTapped(pos: GridPos) {
        val state = _uiState.value
        if (state.phase != GamePhase.IDLE) return
        if (!currentConfig.isPlayable(pos.row, pos.col) || grid[pos.row][pos.col] == null) return

        val prev = state.selectedPos
        if (prev == null) {
            soundEngine.playButtonClick()
            haptics.tickLight()
            _uiState.update { it.copy(selectedPos = pos) }
        } else if (prev == pos) {
            _uiState.update { it.copy(selectedPos = null) }
        } else if (engine.areAdjacent(prev, pos)) {
            attemptSwap(prev, pos)
        } else {
            soundEngine.playButtonClick()
            haptics.tickLight()
            _uiState.update { it.copy(selectedPos = pos) }
        }
    }

    fun onTileSwiped(from: GridPos, dRow: Int, dCol: Int) {
        val state = _uiState.value
        if (state.phase != GamePhase.IDLE) return
        val to = GridPos(from.row + dRow, from.col + dCol)
        if (!currentConfig.isPlayable(from.row, from.col) || !currentConfig.isPlayable(to.row, to.col)) return
        if (grid[from.row][from.col] == null || grid[to.row][to.col] == null) return
        attemptSwap(from, to)
    }

    fun addExtraMoves(count: Int = 5) {
        if (_uiState.value.phase != GamePhase.OUT_OF_MOVES) return
        soundEngine.playRewardFanfare()
        haptics.popMedium()
        _uiState.update {
            it.copy(
                movesLeft = it.movesLeft + count,
                phase = GamePhase.IDLE,
                callout = FloatingCallout(engine.allocVfxId(), "+$count MOVES!", "Keep Crushing!", LagoonTurquoise),
            )
        }
        viewModelScope.launch {
            delay(1000L)
            _uiState.update { it.copy(callout = null) }
        }
        scheduleIdleHint()
    }

    fun markVictoryReported() {
        _uiState.update { it.copy(victoryReported = true) }
    }

    private fun attemptSwap(a: GridPos, b: GridPos) {
        if (_uiState.value.phase != GamePhase.IDLE) return
        hintJob?.cancel()

        loopJob = viewModelScope.launch {
            soundEngine.playSwap()
            haptics.tickLight()

            val tileA = grid[a.row][a.col]
            val tileB = grid[b.row][b.col]
            val specialPair = engine.isSpecialPairSwap(tileA, tileB)

            _uiState.update {
                it.copy(
                    phase = GamePhase.SWAPPING,
                    selectedPos = null,
                    hintPair = null,
                    activeSwap = ActiveSwap(a, b, isReverting = false),
                )
            }
            delay(165L)

            val candidateGrid = engine.swapTiles(grid, a, b)
            val initialResolution = if (specialPair) {
                engine.resolveSpecialSwap(candidateGrid, a, b)
            } else {
                engine.resolveBoardMatches(
                    grid = candidateGrid,
                    preferredPivotA = a,
                    preferredPivotB = b,
                    wasHorizontalSwap = (a.row == b.row),
                )
            }

            if (initialResolution.clearedPositions.isEmpty()) {
                // Smooth elastic snap-back on invalid swap
                soundEngine.playInvalidSwap()
                haptics.tickLight()
                _uiState.update {
                    it.copy(
                        phase = GamePhase.REVERTING,
                        activeSwap = ActiveSwap(a, b, isReverting = true),
                    )
                }
                delay(165L)
                _uiState.update {
                    it.copy(phase = GamePhase.IDLE, activeSwap = null)
                }
                scheduleIdleHint()
                return@launch
            }

            // Valid move! Commit swap and deduct 1 move
            grid = candidateGrid
            _uiState.update {
                it.copy(
                    board = grid.toImmutableBoard(),
                    activeSwap = null,
                    movesLeft = (it.movesLeft - 1).coerceAtLeast(0),
                )
            }

            runCascadeLoop(initialResolution)
        }
    }

    private suspend fun runCascadeLoop(firstResolution: ResolutionResult) {
        var resolution = firstResolution
        var cascadeStep = 0

        while (resolution.clearedPositions.isNotEmpty()) {
            cascadeStep++
            playResolutionAudioAndHaptics(resolution, cascadeStep)

            val pointsEarned = computeResolutionPoints(resolution, cascadeStep)
            val newParticles = spawnParticles(resolution)
            val callout = buildCallout(resolution, cascadeStep, pointsEarned)
            val shouldShake = resolution.triggeredSpecialCount > 0 || resolution.clearedPositions.size >= 6 || cascadeStep >= 3

            _uiState.update { st ->
                val updatedCollected = st.collectedFruits.toMutableMap()
                for (tile in resolution.clearedTiles) {
                    updatedCollected[tile.fruit] = (updatedCollected[tile.fruit] ?: 0) + 1
                }
                st.copy(
                    phase = GamePhase.RESOLVING,
                    clearingPositions = resolution.clearedPositions,
                    score = st.score + pointsEarned,
                    collectedFruits = updatedCollected,
                    specialsCreated = st.specialsCreated + resolution.spawnedSpecials.size,
                    beams = resolution.beams,
                    shockwaves = resolution.shockwaves,
                    lightnings = resolution.lightnings,
                    particles = newParticles,
                    callout = callout ?: st.callout,
                    shakeTrigger = if (shouldShake) st.shakeTrigger + 1 else st.shakeTrigger,
                )
            }

            delay(255L)

            // Apply gravity & refill
            grid = engine.applyClearAndGravity(grid, resolution, currentConfig)
            _uiState.update { st ->
                st.copy(
                    phase = GamePhase.FALLING,
                    board = grid.toImmutableBoard(),
                    clearingPositions = emptySet(),
                    beams = emptyList(),
                    shockwaves = emptyList(),
                    lightnings = emptyList(),
                    particles = emptyList(),
                    boardGeneration = st.boardGeneration + 1,
                )
            }
            delay(235L)

            resolution = engine.resolveBoardMatches(grid)
        }

        // Clear floating combo callout shortly after cascade ends
        _uiState.update { it.copy(callout = null) }

        val afterState = _uiState.value
        if (afterState.allObjectivesComplete()) {
            runVictoryBonusCascade()
            return
        }

        if (afterState.movesLeft <= 0) {
            soundEngine.playOutOfMoves()
            haptics.boomHeavy()
            _uiState.update { it.copy(phase = GamePhase.OUT_OF_MOVES) }
            return
        }

        // Auto-shuffle smoothly if no valid moves remain
        if (engine.findHintMove(grid) == null) {
            _uiState.update {
                it.copy(
                    callout = FloatingCallout(engine.allocVfxId(), "ISLAND SHUFFLE!", "Fresh Combos Ready", LagoonTurquoise)
                )
            }
            soundEngine.playColorBomb()
            delay(450L)
            grid = engine.reshuffleBoard(grid, currentConfig)
            _uiState.update {
                it.copy(
                    board = grid.toImmutableBoard(),
                    boardGeneration = it.boardGeneration + 1,
                    callout = null,
                )
            }
        }

        _uiState.update { it.copy(phase = GamePhase.IDLE) }
        scheduleIdleHint()
    }

    private suspend fun runVictoryBonusCascade() {
        val remainingMoves = _uiState.value.movesLeft
        if (remainingMoves > 0) {
            _uiState.update {
                it.copy(
                    phase = GamePhase.BONUS_CASCADE,
                    callout = FloatingCallout(engine.allocVfxId(), "SUGAR BONUS!", "+$remainingMoves Bonus Blasts!", MangoGold),
                )
            }
            soundEngine.playRewardFanfare()
            delay(420L)

            val bonusSteps = remainingMoves.coerceAtMost(8)
            val extraMovesRemainder = (remainingMoves - bonusSteps).coerceAtLeast(0)
            repeat(bonusSteps) { step ->
                val playable = mutableListOf<GridPos>()
                for (r in 0 until BOARD_SIZE) for (c in 0 until BOARD_SIZE) {
                    if (grid[r][c] != null) playable.add(GridPos(r, c))
                }
                if (playable.isNotEmpty()) {
                    val pick = playable[Random.nextInt(playable.size)]
                    val tile = grid[pick.row][pick.col]!!
                    val horiz = step % 2 == 0
                    val beam = BeamVfx(engine.allocVfxId(), horiz, if (horiz) pick.row else pick.col, tile.fruit.splashColor)
                    val burstBonus = 320
                    soundEngine.playStripedBlast()
                    haptics.popMedium()
                    _uiState.update { st ->
                        st.copy(
                            movesLeft = (st.movesLeft - 1).coerceAtLeast(0),
                            score = st.score + burstBonus,
                            beams = listOf(beam),
                            shakeTrigger = st.shakeTrigger + 1,
                        )
                    }
                    delay(170L)
                }
            }
            if (extraMovesRemainder > 0) {
                _uiState.update { st ->
                    st.copy(
                        movesLeft = 0,
                        score = st.score + extraMovesRemainder * 320,
                        beams = emptyList(),
                    )
                }
            } else {
                _uiState.update { it.copy(beams = emptyList()) }
            }
        }

        soundEngine.playLevelVictory()
        haptics.boomHeavy()
        _uiState.update { st ->
            val earnedStars = maxOf(1, st.currentStars())
            st.copy(
                phase = GamePhase.VICTORY,
                starsEarned = earnedStars,
                callout = null,
            )
        }
    }

    private fun scheduleIdleHint() {
        hintJob?.cancel()
        hintJob = viewModelScope.launch {
            delay(4_000L)
            if (_uiState.value.phase == GamePhase.IDLE) {
                val hint = engine.findHintMove(grid)
                if (hint != null) {
                    _uiState.update { it.copy(hintPair = hint) }
                }
            }
        }
    }

    private fun playResolutionAudioAndHaptics(res: ResolutionResult, cascadeStep: Int) {
        when {
            res.lightnings.isNotEmpty() -> {
                soundEngine.playColorBomb()
                haptics.boomHeavy()
            }
            res.shockwaves.isNotEmpty() -> {
                soundEngine.playWrappedBoom()
                haptics.boomHeavy()
            }
            res.beams.isNotEmpty() -> {
                soundEngine.playStripedBlast()
                haptics.popMedium()
            }
            else -> {
                soundEngine.playMatch(cascadeStep - 1)
                if (cascadeStep >= 2 || res.spawnedSpecials.isNotEmpty()) haptics.popMedium()
                else haptics.tickLight()
            }
        }
    }

    private fun computeResolutionPoints(res: ResolutionResult, cascadeStep: Int): Int {
        val base = res.clearedPositions.size * 65
        val specialBonus = res.spawnedSpecials.size * 180 + res.triggeredSpecialCount * 240
        val multiplier = 1f + (cascadeStep - 1) * 0.45f
        return ((base + specialBonus) * multiplier).toInt()
    }

    private fun spawnParticles(res: ResolutionResult): List<SplashParticle> {
        val list = mutableListOf<SplashParticle>()
        val sampled = res.clearedTiles.take(18)
        for (tile in sampled) {
            repeat(5) { idx ->
                val angle = (idx * 72f + Random.nextFloat() * 40f) * (Math.PI / 180.0)
                val speed = 0.55f + Random.nextFloat() * 1.15f
                list.add(
                    SplashParticle(
                        id = engine.allocVfxId(),
                        row = tile.row + 0.5f,
                        col = tile.col + 0.5f,
                        vx = (cos(angle) * speed).toFloat(),
                        vy = (sin(angle) * speed - 0.35).toFloat(),
                        color = if (tile.special == SpecialType.COLOR_BOMB) MangoGold else tile.fruit.splashColor,
                        sizeDp = 5f + Random.nextFloat() * 6f,
                    )
                )
            }
        }
        return list
    }

    private fun buildCallout(res: ResolutionResult, cascadeStep: Int, points: Int): FloatingCallout? {
        if (res.comboLabel != null) {
            return FloatingCallout(engine.allocVfxId(), res.comboLabel, "+$points", MangoGold)
        }
        return when {
            cascadeStep >= 4 -> FloatingCallout(engine.allocVfxId(), "PARADISE! x$cascadeStep", "+$points", MangoGold)
            cascadeStep == 3 -> FloatingCallout(engine.allocVfxId(), "TROPICAL! x3", "+$points", HibiscusMagenta)
            cascadeStep == 2 -> FloatingCallout(engine.allocVfxId(), "JUICY! x2", "+$points", LagoonTurquoise)
            res.spawnedSpecials.any { it.special == SpecialType.COLOR_BOMB } ->
                FloatingCallout(engine.allocVfxId(), "STARFRUIT!", "+$points", MangoGold)
            res.spawnedSpecials.any { it.special == SpecialType.WRAPPED } ->
                FloatingCallout(engine.allocVfxId(), "JUICY BOMB!", "+$points", TropicalCoral)
            res.clearedPositions.size >= 5 ->
                FloatingCallout(engine.allocVfxId(), "SWEET SPLASH!", "+$points", LagoonTurquoise)
            else -> null
        }
    }

    private fun Array<Array<Tile?>>.toImmutableBoard(): List<List<Tile?>> =
        List(BOARD_SIZE) { r -> List(BOARD_SIZE) { c -> this[r][c] } }
}
