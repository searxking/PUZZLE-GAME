package com.example.engine

import com.example.data.model.GameMode
import com.example.data.model.PieceState
import com.example.data.model.PuzzleDifficulty
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.hypot
import kotlin.random.Random

/**
 * Pure Kotlin puzzle game logic engine (fully unit-testable on JVM).
 * Handles scattering, rotation, snap detection, edge sorting, hints, scoring, stars, and JSON persistence.
 */
object JigsawEngine {

    /**
     * Generates initial piece states arranged in normalized coordinates:
     * Board covers x in [0, 1], y in [0, 1].
     * Unplaced pieces start shuffled in the tray area or around the board margins.
     */
    fun createInitialPieces(
        difficulty: PuzzleDifficulty,
        rotationEnabled: Boolean,
        seed: Int,
    ): List<PieceState> {
        val rng = Random(seed)
        val rows = difficulty.rows
        val cols = difficulty.cols
        val topology = JigsawTopology(rows, cols, seed)
        val total = rows * cols
        val order = (0 until total).shuffled(rng)

        val pieces = mutableListOf<PieceState>()
        order.forEachIndexed { idx, pieceId ->
            val r = pieceId / cols
            val c = pieceId % cols
            val rot = if (rotationEnabled) listOf(0, 90, 180, 270)[rng.nextInt(4)] else 0
            // Distribute scattered pieces softly below/inside normalized tray slot indices
            val normX = (idx % 6) / 6f
            val normY = 0f
            pieces.add(
                PieceState(
                    id = pieceId,
                    row = r,
                    col = c,
                    x = normX,
                    y = normY,
                    rotationDeg = rot,
                    isPlaced = false,
                    isEdge = topology.isEdgePiece(r, c),
                    zOrder = idx,
                ),
            )
        }
        return pieces
    }

    /** Normalized center of the piece's correct slot inside [0..1, 0..1] board space. */
    fun targetCenterNorm(row: Int, col: Int, difficulty: PuzzleDifficulty): Pair<Float, Float> {
        val cx = (col + 0.5f) / difficulty.cols.toFloat()
        val cy = (row + 0.5f) / difficulty.rows.toFloat()
        return cx to cy
    }

    /**
     * Checks whether a piece dragged to board-space (centerX, centerY) should snap home.
     * Snap tolerance scales gracefully with piece dimensions so both 12-piece and 200-piece
     * puzzles feel crisp and fair!
     */
    fun shouldSnap(
        piece: PieceState,
        dragCenterX: Float,
        dragCenterY: Float,
        boardLeft: Float,
        boardTop: Float,
        boardWidth: Float,
        boardHeight: Float,
        difficulty: PuzzleDifficulty,
        rotationEnabled: Boolean,
    ): Boolean {
        if (piece.isPlaced) return false
        if (rotationEnabled && normalizeRotation(piece.rotationDeg) != 0) return false

        val cellW = boardWidth / difficulty.cols.toFloat()
        val cellH = boardHeight / difficulty.rows.toFloat()
        val targetX = boardLeft + (piece.col + 0.5f) * cellW
        val targetY = boardTop + (piece.row + 0.5f) * cellH
        val tolerance = maxOf(minOf(cellW, cellH) * 0.44f, 18f)
        return hypot(dragCenterX - targetX, dragCenterY - targetY) <= tolerance
    }

    fun normalizeRotation(deg: Int): Int = ((deg % 360) + 360) % 360

    fun rotateClockwise(deg: Int): Int = (normalizeRotation(deg) + 90) % 360

    fun sortEdgesFirst(pieces: List<PieceState>): List<PieceState> {
        val placed = pieces.filter { it.isPlaced }
        val edges = pieces.filter { !it.isPlaced && it.isEdge }
        val interior = pieces.filter { !it.isPlaced && !it.isEdge }
        return placed + edges + interior
    }

    /** Picks the best unplaced piece for a hint (preferring corner/edge, then nearest neighbor to placed). */
    fun pickHintPiece(pieces: List<PieceState>): PieceState? {
        val unplaced = pieces.filter { !it.isPlaced }
        if (unplaced.isEmpty()) return null
        val placedCoords = pieces.filter { it.isPlaced }.map { it.row to it.col }.toSet()
        val neighbor = unplaced.firstOrNull { p ->
            (p.row - 1 to p.col) in placedCoords ||
                (p.row + 1 to p.col) in placedCoords ||
                (p.row to p.col - 1) in placedCoords ||
                (p.row to p.col + 1) in placedCoords
        }
        return neighbor ?: unplaced.firstOrNull { it.isEdge } ?: unplaced.first()
    }

    fun isComplete(pieces: List<PieceState>): Boolean =
        pieces.isNotEmpty() && pieces.all { it.isPlaced }

    fun calculateScore(
        difficulty: PuzzleDifficulty,
        mode: GameMode,
        elapsedSeconds: Int,
        hintsUsed: Int,
    ): Int {
        val parSeconds = difficulty.timedLimitSeconds
        val timeBonus = ((parSeconds - elapsedSeconds).coerceAtLeast(0)) * when (difficulty) {
            PuzzleDifficulty.EASY -> 2
            PuzzleDifficulty.NORMAL -> 3
            PuzzleDifficulty.MEDIUM -> 4
            PuzzleDifficulty.HARD -> 5
            PuzzleDifficulty.EXPERT -> 6
        }
        val hintPenalty = if (mode == GameMode.RELAX) 0 else hintsUsed * (difficulty.baseScore / 10)
        val raw = (difficulty.baseScore + timeBonus - hintPenalty).coerceAtLeast(difficulty.baseScore / 4)
        return (raw * mode.scoreMultiplier).toInt()
    }

    fun calculateStars(
        difficulty: PuzzleDifficulty,
        mode: GameMode,
        elapsedSeconds: Int,
        hintsUsed: Int,
    ): Int {
        if (mode == GameMode.RELAX) return 3
        val par = difficulty.timedLimitSeconds
        return when {
            hintsUsed <= 1 && elapsedSeconds <= (par * 0.85f).toInt() -> 3
            hintsUsed <= 3 && elapsedSeconds <= (par * 1.45f).toInt() -> 2
            else -> 1
        }
    }

    fun serializePieces(pieces: List<PieceState>): String {
        val arr = JSONArray()
        for (p in pieces) {
            val obj = JSONObject()
            obj.put("id", p.id)
            obj.put("r", p.row)
            obj.put("c", p.col)
            obj.put("x", p.x.toDouble())
            obj.put("y", p.y.toDouble())
            obj.put("rot", p.rotationDeg)
            obj.put("pl", p.isPlaced)
            obj.put("ed", p.isEdge)
            obj.put("z", p.zOrder)
            arr.put(obj)
        }
        return arr.toString()
    }

    fun deserializePieces(json: String): List<PieceState> {
        val arr = JSONArray(json)
        val result = ArrayList<PieceState>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            result.add(
                PieceState(
                    id = obj.getInt("id"),
                    row = obj.getInt("r"),
                    col = obj.getInt("c"),
                    x = obj.optDouble("x", 0.0).toFloat(),
                    y = obj.optDouble("y", 0.0).toFloat(),
                    rotationDeg = obj.optInt("rot", 0),
                    isPlaced = obj.optBoolean("pl", false),
                    isEdge = obj.optBoolean("ed", false),
                    zOrder = obj.optInt("z", i),
                ),
            )
        }
        return result
    }

    fun formatDuration(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val mins = safe / 60
        val secs = safe % 60
        return "%02d:%02d".format(mins, secs)
    }
}
