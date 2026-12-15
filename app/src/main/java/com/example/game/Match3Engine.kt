package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.MangoGold
import kotlin.math.abs
import kotlin.random.Random

data class SpecialSpawn(
    val pos: GridPos,
    val fruit: FruitType,
    val special: SpecialType,
)

data class ResolutionResult(
    val clearedPositions: Set<GridPos>,
    val clearedTiles: List<Tile>,
    val spawnedSpecials: List<SpecialSpawn>,
    val beams: List<BeamVfx>,
    val shockwaves: List<ShockwaveVfx>,
    val lightnings: List<LightningVfx>,
    val triggeredSpecialCount: Int,
    val comboLabel: String?,
)

class Match3Engine(private val random: Random = Random.Default) {
    private var nextTileId = 1L
    private var nextVfxId = 1L

    fun allocTileId(): Long = nextTileId++
    fun allocVfxId(): Long = nextVfxId++

    fun generateInitialBoard(config: LevelConfig): Array<Array<Tile?>> {
        val fruits = FruitType.entries.take(config.fruitVarietyCount.coerceIn(4, 6))
        repeat(40) {
            val grid = Array(BOARD_SIZE) { arrayOfNulls<Tile>(BOARD_SIZE) }
            for (r in 0 until BOARD_SIZE) {
                for (c in 0 until BOARD_SIZE) {
                    if (!config.isPlayable(r, c)) continue
                    val forbidden = mutableSetOf<FruitType>()
                    if (c >= 2) {
                        val f1 = grid[r][c - 1]?.fruit
                        val f2 = grid[r][c - 2]?.fruit
                        if (f1 != null && f1 == f2) forbidden.add(f1)
                    }
                    if (r >= 2) {
                        val f1 = grid[r - 1][c]?.fruit
                        val f2 = grid[r - 2][c]?.fruit
                        if (f1 != null && f1 == f2) forbidden.add(f1)
                    }
                    val candidates = fruits.filterNot { it in forbidden }.ifEmpty { fruits }
                    val chosen = candidates[random.nextInt(candidates.size)]
                    grid[r][c] = Tile(
                        id = allocTileId(),
                        fruit = chosen,
                        row = r,
                        col = c,
                        fromRow = r - 3,
                        fromCol = c,
                        isNew = true,
                    )
                }
            }
            if (findHintMove(grid) != null) return grid
        }
        // Fallback guarantee
        val fallback = Array(BOARD_SIZE) { arrayOfNulls<Tile>(BOARD_SIZE) }
        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                if (!config.isPlayable(r, c)) continue
                fallback[r][c] = Tile(
                    id = allocTileId(),
                    fruit = fruits[(r * 2 + c) % fruits.size],
                    row = r,
                    col = c,
                )
            }
        }
        return fallback
    }

    fun areAdjacent(a: GridPos, b: GridPos): Boolean =
        abs(a.row - b.row) + abs(a.col - b.col) == 1

    fun cloneGrid(grid: Array<Array<Tile?>>): Array<Array<Tile?>> =
        Array(BOARD_SIZE) { r -> Array(BOARD_SIZE) { c -> grid[r][c] } }

    fun swapTiles(grid: Array<Array<Tile?>>, a: GridPos, b: GridPos): Array<Array<Tile?>> {
        val copy = cloneGrid(grid)
        val tileA = copy[a.row][a.col]
        val tileB = copy[b.row][b.col]
        copy[a.row][a.col] = tileB?.copy(row = a.row, col = a.col, fromRow = b.row, fromCol = b.col, isNew = false)
        copy[b.row][b.col] = tileA?.copy(row = b.row, col = b.col, fromRow = a.row, fromCol = a.col, isNew = false)
        return copy
    }

    fun isSpecialPairSwap(t1: Tile?, t2: Tile?): Boolean {
        if (t1 == null || t2 == null) return false
        if (t1.special == SpecialType.COLOR_BOMB || t2.special == SpecialType.COLOR_BOMB) return true
        return t1.special != SpecialType.NONE && t2.special != SpecialType.NONE
    }

    /**
     * Resolves an explicit swap between two special tiles (or a Color Bomb with any fruit).
     */
    fun resolveSpecialSwap(
        grid: Array<Array<Tile?>>,
        posA: GridPos,
        posB: GridPos,
    ): ResolutionResult {
        val tileA = grid[posA.row][posA.col] ?: return emptyResult()
        val tileB = grid[posB.row][posB.col] ?: return emptyResult()

        val cleared = mutableSetOf<GridPos>(posA, posB)
        val beams = mutableListOf<BeamVfx>()
        val shockwaves = mutableListOf<ShockwaveVfx>()
        val lightnings = mutableListOf<LightningVfx>()
        val chainQueue = ArrayDeque<GridPos>()
        var comboLabel = "TROPICAL BLAST!"

        val sA = tileA.special
        val sB = tileB.special

        when {
            // Color Bomb + Color Bomb => Full Board Rainbow Clear!
            sA == SpecialType.COLOR_BOMB && sB == SpecialType.COLOR_BOMB -> {
                comboLabel = "PARADISE SUPERNOVA!"
                val targets = mutableListOf<GridPos>()
                for (r in 0 until BOARD_SIZE) {
                    for (c in 0 until BOARD_SIZE) {
                        if (grid[r][c] != null) {
                            val p = GridPos(r, c)
                            cleared.add(p)
                            targets.add(p)
                        }
                    }
                }
                lightnings.add(LightningVfx(allocVfxId(), posB, targets, MangoGold))
                shockwaves.add(ShockwaveVfx(allocVfxId(), posB.row, posB.col, 5.0f, MangoGold))
            }

            // Color Bomb + Any Tile (Normal, Striped, or Wrapped)
            sA == SpecialType.COLOR_BOMB || sB == SpecialType.COLOR_BOMB -> {
                val bombPos = if (sA == SpecialType.COLOR_BOMB) posA else posB
                val otherTile = if (sA == SpecialType.COLOR_BOMB) tileB else tileA
                val targetFruit = otherTile.fruit
                val targets = mutableListOf<GridPos>()
                for (r in 0 until BOARD_SIZE) {
                    for (c in 0 until BOARD_SIZE) {
                        val t = grid[r][c]
                        if (t != null && t.fruit == targetFruit) {
                            val p = GridPos(r, c)
                            targets.add(p)
                            cleared.add(p)
                            when (otherTile.special) {
                                SpecialType.STRIPED_H, SpecialType.STRIPED_V -> {
                                    comboLabel = "RAINBOW LASER STORM!"
                                    val horiz = (r + c) % 2 == 0
                                    if (horiz) {
                                        beams.add(BeamVfx(allocVfxId(), true, r, targetFruit.splashColor))
                                        for (cc in 0 until BOARD_SIZE) {
                                            if (grid[r][cc] != null) enqueueIfNew(GridPos(r, cc), cleared, chainQueue, grid)
                                        }
                                    } else {
                                        beams.add(BeamVfx(allocVfxId(), false, c, targetFruit.splashColor))
                                        for (rr in 0 until BOARD_SIZE) {
                                            if (grid[rr][c] != null) enqueueIfNew(GridPos(rr, c), cleared, chainQueue, grid)
                                        }
                                    }
                                }
                                SpecialType.WRAPPED -> {
                                    comboLabel = "JUICY NOVA BLAST!"
                                    shockwaves.add(ShockwaveVfx(allocVfxId(), r, c, 2.0f, targetFruit.splashColor))
                                    for (dr in -1..1) for (dc in -1..1) {
                                        val nr = r + dr
                                        val nc = c + dc
                                        if (nr in 0 until BOARD_SIZE && nc in 0 until BOARD_SIZE && grid[nr][nc] != null) {
                                            enqueueIfNew(GridPos(nr, nc), cleared, chainQueue, grid)
                                        }
                                    }
                                }
                                else -> {
                                    comboLabel = "STARFRUIT ZAP!"
                                    if (t.special != SpecialType.NONE) chainQueue.add(p)
                                }
                            }
                        }
                    }
                }
                lightnings.add(LightningVfx(allocVfxId(), bombPos, targets, targetFruit.splashColor))
            }

            // Striped + Wrapped => Mega 3-Row & 3-Column Cross Surge!
            (sA.isStriped() && sB == SpecialType.WRAPPED) || (sB.isStriped() && sA == SpecialType.WRAPPED) -> {
                comboLabel = "MEGA ISLAND SURGE!"
                shockwaves.add(ShockwaveVfx(allocVfxId(), posB.row, posB.col, 2.8f, tileB.fruit.splashColor))
                for (dr in -1..1) {
                    val rr = posB.row + dr
                    if (rr in 0 until BOARD_SIZE) {
                        beams.add(BeamVfx(allocVfxId(), true, rr, tileB.fruit.splashColor))
                        for (c in 0 until BOARD_SIZE) {
                            if (grid[rr][c] != null) enqueueIfNew(GridPos(rr, c), cleared, chainQueue, grid)
                        }
                    }
                }
                for (dc in -1..1) {
                    val cc = posB.col + dc
                    if (cc in 0 until BOARD_SIZE) {
                        beams.add(BeamVfx(allocVfxId(), false, cc, tileA.fruit.splashColor))
                        for (r in 0 until BOARD_SIZE) {
                            if (grid[r][cc] != null) enqueueIfNew(GridPos(r, cc), cleared, chainQueue, grid)
                        }
                    }
                }
            }

            // Wrapped + Wrapped => Super 5x5 Explosion!
            sA == SpecialType.WRAPPED && sB == SpecialType.WRAPPED -> {
                comboLabel = "SUPER VOLCANO POP!"
                shockwaves.add(ShockwaveVfx(allocVfxId(), posB.row, posB.col, 3.5f, MangoGold))
                for (dr in -2..2) for (dc in -2..2) {
                    val nr = posB.row + dr
                    val nc = posB.col + dc
                    if (nr in 0 until BOARD_SIZE && nc in 0 until BOARD_SIZE && grid[nr][nc] != null) {
                        enqueueIfNew(GridPos(nr, nc), cleared, chainQueue, grid)
                    }
                }
            }

            // Striped + Striped => Giant Cross Blast!
            sA.isStriped() && sB.isStriped() -> {
                comboLabel = "CROSSWAVE SPLASH!"
                beams.add(BeamVfx(allocVfxId(), true, posB.row, tileB.fruit.splashColor))
                beams.add(BeamVfx(allocVfxId(), false, posB.col, tileA.fruit.splashColor))
                for (c in 0 until BOARD_SIZE) {
                    if (grid[posB.row][c] != null) enqueueIfNew(GridPos(posB.row, c), cleared, chainQueue, grid)
                }
                for (r in 0 until BOARD_SIZE) {
                    if (grid[r][posB.col] != null) enqueueIfNew(GridPos(r, posB.col), cleared, chainQueue, grid)
                }
            }
        }

        val triggeredSpecials = expandSpecialChain(
            grid = grid,
            cleared = cleared,
            initialQueue = chainQueue,
            beams = beams,
            shockwaves = shockwaves,
            lightnings = lightnings,
            alreadyDetonated = mutableSetOf(posA, posB),
        )

        val clearedTiles = cleared.mapNotNull { grid[it.row][it.col] }
        return ResolutionResult(
            clearedPositions = cleared,
            clearedTiles = clearedTiles,
            spawnedSpecials = emptyList(),
            beams = beams,
            shockwaves = shockwaves,
            lightnings = lightnings,
            triggeredSpecialCount = triggeredSpecials + 2,
            comboLabel = comboLabel,
        )
    }

    /**
     * Scans the entire board for matches of 3+, classifies 4-in-a-row Striped,
     * L/T Wrapped, and 5-in-a-row Color Bomb spawns, and triggers chain-reaction specials.
     */
    fun resolveBoardMatches(
        grid: Array<Array<Tile?>>,
        preferredPivotA: GridPos? = null,
        preferredPivotB: GridPos? = null,
        wasHorizontalSwap: Boolean = true,
    ): ResolutionResult {
        data class Run(val fruit: FruitType, val cells: List<GridPos>, val isHorizontal: Boolean)

        val hRuns = mutableListOf<Run>()
        val vRuns = mutableListOf<Run>()

        // Horizontal runs
        for (r in 0 until BOARD_SIZE) {
            var c = 0
            while (c < BOARD_SIZE) {
                val t = grid[r][c]
                if (t == null || t.special == SpecialType.COLOR_BOMB) {
                    c++
                    continue
                }
                var end = c + 1
                while (end < BOARD_SIZE) {
                    val next = grid[r][end]
                    if (next != null && next.special != SpecialType.COLOR_BOMB && next.fruit == t.fruit) {
                        end++
                    } else break
                }
                if (end - c >= 3) {
                    hRuns.add(Run(t.fruit, (c until end).map { GridPos(r, it) }, true))
                }
                c = end
            }
        }

        // Vertical runs
        for (c in 0 until BOARD_SIZE) {
            var r = 0
            while (r < BOARD_SIZE) {
                val t = grid[r][c]
                if (t == null || t.special == SpecialType.COLOR_BOMB) {
                    r++
                    continue
                }
                var end = r + 1
                while (end < BOARD_SIZE) {
                    val next = grid[end][c]
                    if (next != null && next.special != SpecialType.COLOR_BOMB && next.fruit == t.fruit) {
                        end++
                    } else break
                }
                if (end - r >= 3) {
                    vRuns.add(Run(t.fruit, (r until end).map { GridPos(it, c) }, false))
                }
                r = end
            }
        }

        val allRuns = hRuns + vRuns
        if (allRuns.isEmpty()) return emptyResult()

        // Group intersecting runs of the same fruit into connected match clusters
        val visited = BooleanArray(allRuns.size)
        val spawned = mutableListOf<SpecialSpawn>()
        val cleared = mutableSetOf<GridPos>()

        for (i in allRuns.indices) {
            if (visited[i]) continue
            val clusterRuns = mutableListOf<Run>()
            val queue = ArrayDeque<Int>()
            queue.add(i)
            visited[i] = true
            while (queue.isNotEmpty()) {
                val curr = queue.removeFirst()
                val run = allRuns[curr]
                clusterRuns.add(run)
                val cellSet = run.cells.toSet()
                for (j in allRuns.indices) {
                    if (!visited[j] && allRuns[j].fruit == run.fruit && allRuns[j].cells.any { it in cellSet }) {
                        visited[j] = true
                        queue.add(j)
                    }
                }
            }

            val clusterCells = clusterRuns.flatMap { it.cells }.toSet()
            cleared.addAll(clusterCells)

            val fruit = clusterRuns.first().fruit
            val maxLineLen = clusterRuns.maxOf { it.cells.size }
            val hasH = clusterRuns.any { it.isHorizontal }
            val hasV = clusterRuns.any { it.isHorizontal.not() }

            val pivot = when {
                preferredPivotA != null && preferredPivotA in clusterCells -> preferredPivotA
                preferredPivotB != null && preferredPivotB in clusterCells -> preferredPivotB
                hasH && hasV -> {
                    // Pick intersection cell for L/T Wrapped bomb
                    val hSet = clusterRuns.filter { it.isHorizontal }.flatMap { it.cells }.toSet()
                    clusterRuns.filterNot { it.isHorizontal }.flatMap { it.cells }.firstOrNull { it in hSet }
                        ?: clusterCells.first()
                }
                else -> clusterRuns.maxBy { it.cells.size }.cells[clusterRuns.maxBy { it.cells.size }.cells.size / 2]
            }

            val specialToSpawn = when {
                maxLineLen >= 5 -> SpecialType.COLOR_BOMB
                hasH && hasV && clusterCells.size >= 5 -> SpecialType.WRAPPED
                maxLineLen == 4 -> {
                    if (preferredPivotA != null && pivot == preferredPivotA || preferredPivotB != null && pivot == preferredPivotB) {
                        if (wasHorizontalSwap) SpecialType.STRIPED_H else SpecialType.STRIPED_V
                    } else {
                        if (clusterRuns.first { it.cells.size == 4 }.isHorizontal) {
                            SpecialType.STRIPED_V
                        } else {
                            SpecialType.STRIPED_H
                        }
                    }
                }
                else -> SpecialType.NONE
            }

            if (specialToSpawn != SpecialType.NONE) {
                spawned.add(SpecialSpawn(pivot, fruit, specialToSpawn))
            }
        }

        // Trigger any existing special candies caught in the match clear!
        val beams = mutableListOf<BeamVfx>()
        val shockwaves = mutableListOf<ShockwaveVfx>()
        val lightnings = mutableListOf<LightningVfx>()
        val chainQueue = ArrayDeque<GridPos>()
        for (pos in cleared) {
            val tile = grid[pos.row][pos.col]
            if (tile != null && tile.special != SpecialType.NONE) {
                chainQueue.add(pos)
            }
        }

        val triggeredSpecials = expandSpecialChain(
            grid = grid,
            cleared = cleared,
            initialQueue = chainQueue,
            beams = beams,
            shockwaves = shockwaves,
            lightnings = lightnings,
            alreadyDetonated = mutableSetOf(),
        )

        val clearedTiles = cleared.mapNotNull { grid[it.row][it.col] }
        return ResolutionResult(
            clearedPositions = cleared,
            clearedTiles = clearedTiles,
            spawnedSpecials = spawned,
            beams = beams,
            shockwaves = shockwaves,
            lightnings = lightnings,
            triggeredSpecialCount = triggeredSpecials,
            comboLabel = null,
        )
    }

    private fun expandSpecialChain(
        grid: Array<Array<Tile?>>,
        cleared: MutableSet<GridPos>,
        initialQueue: ArrayDeque<GridPos>,
        beams: MutableList<BeamVfx>,
        shockwaves: MutableList<ShockwaveVfx>,
        lightnings: MutableList<LightningVfx>,
        alreadyDetonated: MutableSet<GridPos>,
    ): Int {
        var detonations = 0
        while (initialQueue.isNotEmpty()) {
            val pos = initialQueue.removeFirst()
            if (!alreadyDetonated.add(pos)) continue
            val tile = grid[pos.row][pos.col] ?: continue
            if (tile.special == SpecialType.NONE) continue
            detonations++

            when (tile.special) {
                SpecialType.STRIPED_H -> {
                    beams.add(BeamVfx(allocVfxId(), true, pos.row, tile.fruit.splashColor))
                    for (c in 0 until BOARD_SIZE) {
                        if (grid[pos.row][c] != null) {
                            enqueueIfNew(GridPos(pos.row, c), cleared, initialQueue, grid)
                        }
                    }
                }
                SpecialType.STRIPED_V -> {
                    beams.add(BeamVfx(allocVfxId(), false, pos.col, tile.fruit.splashColor))
                    for (r in 0 until BOARD_SIZE) {
                        if (grid[r][pos.col] != null) {
                            enqueueIfNew(GridPos(r, pos.col), cleared, initialQueue, grid)
                        }
                    }
                }
                SpecialType.WRAPPED -> {
                    shockwaves.add(ShockwaveVfx(allocVfxId(), pos.row, pos.col, 2.0f, tile.fruit.splashColor))
                    for (dr in -1..1) for (dc in -1..1) {
                        val nr = pos.row + dr
                        val nc = pos.col + dc
                        if (nr in 0 until BOARD_SIZE && nc in 0 until BOARD_SIZE && grid[nr][nc] != null) {
                            enqueueIfNew(GridPos(nr, nc), cleared, initialQueue, grid)
                        }
                    }
                }
                SpecialType.COLOR_BOMB -> {
                    // Detonate most frequent fruit color on the board
                    val targetFruit = FruitType.entries.maxByOrNull { f ->
                        var count = 0
                        for (r in 0 until BOARD_SIZE) for (c in 0 until BOARD_SIZE) {
                            if (grid[r][c]?.fruit == f) count++
                        }
                        count
                    } ?: FruitType.MANGO
                    val targets = mutableListOf<GridPos>()
                    for (r in 0 until BOARD_SIZE) for (c in 0 until BOARD_SIZE) {
                        if (grid[r][c]?.fruit == targetFruit) {
                            val p = GridPos(r, c)
                            targets.add(p)
                            enqueueIfNew(p, cleared, initialQueue, grid)
                        }
                    }
                    lightnings.add(LightningVfx(allocVfxId(), pos, targets, targetFruit.splashColor))
                }
                SpecialType.NONE -> Unit
            }
        }
        return detonations
    }

    private fun enqueueIfNew(
        pos: GridPos,
        cleared: MutableSet<GridPos>,
        queue: ArrayDeque<GridPos>,
        grid: Array<Array<Tile?>>,
    ) {
        val isNew = cleared.add(pos)
        if (isNew && grid[pos.row][pos.col]?.special != SpecialType.NONE) {
            queue.add(pos)
        }
    }

    /**
     * Removes cleared cells, places newly spawned specials, collapses tiles down
     * across board cutouts, and spawns fresh 3D fruits from above.
     */
    fun applyClearAndGravity(
        grid: Array<Array<Tile?>>,
        result: ResolutionResult,
        config: LevelConfig,
    ): Array<Array<Tile?>> {
        val working = cloneGrid(grid)
        for (pos in result.clearedPositions) {
            working[pos.row][pos.col] = null
        }
        for (spawn in result.spawnedSpecials) {
            if (config.isPlayable(spawn.pos.row, spawn.pos.col)) {
                working[spawn.pos.row][spawn.pos.col] = Tile(
                    id = allocTileId(),
                    fruit = spawn.fruit,
                    special = spawn.special,
                    row = spawn.pos.row,
                    col = spawn.pos.col,
                    fromRow = spawn.pos.row,
                    fromCol = spawn.pos.col,
                    isNew = true,
                )
            }
        }

        val fruits = FruitType.entries.take(config.fruitVarietyCount.coerceIn(4, 6))
        val nextGrid = Array(BOARD_SIZE) { arrayOfNulls<Tile>(BOARD_SIZE) }

        for (c in 0 until BOARD_SIZE) {
            val playableRows = (BOARD_SIZE - 1 downTo 0).filter { config.isPlayable(it, c) }
            val existingTiles = playableRows.mapNotNull { r -> working[r][c] }

            // Place surviving tiles from bottom-most playable slot upward
            for (idx in playableRows.indices) {
                val targetRow = playableRows[idx]
                if (idx < existingTiles.size) {
                    val t = existingTiles[idx]
                    nextGrid[targetRow][c] = t.copy(
                        row = targetRow,
                        col = c,
                        fromRow = t.row,
                        fromCol = c,
                        isNew = false,
                    )
                } else {
                    val spawnOffset = idx - existingTiles.size + 1
                    val chosen = fruits[random.nextInt(fruits.size)]
                    nextGrid[targetRow][c] = Tile(
                        id = allocTileId(),
                        fruit = chosen,
                        special = SpecialType.NONE,
                        row = targetRow,
                        col = c,
                        fromRow = -spawnOffset,
                        fromCol = c,
                        isNew = true,
                    )
                }
            }
        }
        return nextGrid
    }

    /**
     * Finds a valid move for the idle hint shimmer (prioritizing special combos and big matches).
     */
    fun findHintMove(grid: Array<Array<Tile?>>): Pair<GridPos, GridPos>? {
        var bestMove: Pair<GridPos, GridPos>? = null
        var bestScore = -1

        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                val a = GridPos(r, c)
                val tA = grid[r][c] ?: continue
                val neighbors = listOf(GridPos(r, c + 1), GridPos(r + 1, c))
                for (b in neighbors) {
                    if (b.row >= BOARD_SIZE || b.col >= BOARD_SIZE) continue
                    val tB = grid[b.row][b.col] ?: continue
                    if (isSpecialPairSwap(tA, tB)) {
                        return a to b
                    }
                    val swapped = swapTiles(grid, a, b)
                    val res = resolveBoardMatches(swapped, a, b, a.row == b.row)
                    if (res.clearedPositions.isNotEmpty()) {
                        val weight = res.clearedPositions.size + res.spawnedSpecials.size * 5
                        if (weight > bestScore) {
                            bestScore = weight
                            bestMove = a to b
                        }
                    }
                }
            }
        }
        return bestMove
    }

    /**
     * Shuffles playable fruit colors while preserving special candies if the board deadlocks.
     */
    fun reshuffleBoard(grid: Array<Array<Tile?>>, config: LevelConfig): Array<Array<Tile?>> {
        val positions = mutableListOf<GridPos>()
        val tiles = mutableListOf<Tile>()
        for (r in 0 until BOARD_SIZE) {
            for (c in 0 until BOARD_SIZE) {
                val t = grid[r][c]
                if (t != null) {
                    positions.add(GridPos(r, c))
                    tiles.add(t)
                }
            }
        }
        repeat(25) {
            val shuffled = tiles.shuffled(random)
            val candidate = Array(BOARD_SIZE) { arrayOfNulls<Tile>(BOARD_SIZE) }
            positions.forEachIndexed { idx, pos ->
                candidate[pos.row][pos.col] = shuffled[idx].copy(
                    row = pos.row,
                    col = pos.col,
                    fromRow = pos.row,
                    fromCol = pos.col,
                    isNew = true,
                )
            }
            if (resolveBoardMatches(candidate).clearedPositions.isEmpty() && findHintMove(candidate) != null) {
                return candidate
            }
        }
        return generateInitialBoard(config)
    }

    private fun SpecialType.isStriped(): Boolean =
        this == SpecialType.STRIPED_H || this == SpecialType.STRIPED_V

    private fun emptyResult() = ResolutionResult(
        clearedPositions = emptySet(),
        clearedTiles = emptyList(),
        spawnedSpecials = emptyList(),
        beams = emptyList(),
        shockwaves = emptyList(),
        lightnings = emptyList(),
        triggeredSpecialCount = 0,
        comboLabel = null,
    )
}
