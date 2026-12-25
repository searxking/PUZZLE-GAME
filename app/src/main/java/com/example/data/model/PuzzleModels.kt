package com.example.data.model

import androidx.annotation.DrawableRes

enum class PuzzleCategory(val displayName: String, val shortLabel: String) {
    ANIMALS("Animals", "Animals"),
    HUMANS("Humans", "Humans"),
}

enum class PuzzleDifficulty(
    val id: String,
    val label: String,
    val cols: Int,
    val rows: Int,
    val timedLimitSeconds: Int,
    val baseScore: Int,
    val accentTag: String,
) {
    EASY("easy", "Easy", 4, 3, 180, 500, "Chill"),
    NORMAL("normal", "Normal", 6, 4, 300, 1000, "Balanced"),
    MEDIUM("medium", "Medium", 8, 6, 540, 2200, "Sharp"),
    HARD("hard", "Hard", 12, 8, 1020, 4500, "Pro"),
    EXPERT("expert", "Expert", 20, 10, 1800, 9000, "Master");

    val pieceCount: Int get() = cols * rows

    companion object {
        fun fromId(id: String?): PuzzleDifficulty =
            entries.firstOrNull { it.id == id } ?: EASY
    }
}

enum class GameMode(
    val id: String,
    val label: String,
    val subtitle: String,
    val usesCountdown: Boolean,
    val forceRotation: Boolean,
    val unlimitedHints: Boolean,
    val maxHints: Int,
    val scoreMultiplier: Double,
    val showTimer: Boolean,
) {
    CLASSIC(
        id = "classic",
        label = "Classic",
        subtitle = "Timer, score, stars & hints",
        usesCountdown = false,
        forceRotation = false,
        unlimitedHints = false,
        maxHints = 5,
        scoreMultiplier = 1.0,
        showTimer = true,
    ),
    TIMED(
        id = "timed",
        label = "Timed",
        subtitle = "Beat the countdown clock",
        usesCountdown = true,
        forceRotation = false,
        unlimitedHints = false,
        maxHints = 3,
        scoreMultiplier = 1.35,
        showTimer = true,
    ),
    RELAX(
        id = "relax",
        label = "Relax",
        subtitle = "No clock pressure, unlimited hints",
        usesCountdown = false,
        forceRotation = false,
        unlimitedHints = true,
        maxHints = 999,
        scoreMultiplier = 0.8,
        showTimer = false,
    ),
    DAILY(
        id = "daily",
        label = "Daily",
        subtitle = "Today's offline featured puzzle",
        usesCountdown = false,
        forceRotation = false,
        unlimitedHints = false,
        maxHints = 4,
        scoreMultiplier = 1.25,
        showTimer = true,
    ),
    CHALLENGE(
        id = "challenge",
        label = "Challenge",
        subtitle = "Rotation ON, 2 hints, 1.5x score",
        usesCountdown = false,
        forceRotation = true,
        unlimitedHints = false,
        maxHints = 2,
        scoreMultiplier = 1.5,
        showTimer = true,
    );

    companion object {
        fun fromId(id: String?): GameMode =
            entries.firstOrNull { it.id == id } ?: CLASSIC
    }
}

data class PuzzleItem(
    val id: String,
    val title: String,
    val category: PuzzleCategory,
    val subcategory: String,
    @DrawableRes val drawableRes: Int,
    val description: String,
    val isFeatured: Boolean = false,
)

data class PieceState(
    val id: Int,
    val row: Int,
    val col: Int,
    val x: Float,
    val y: Float,
    val rotationDeg: Int = 0,
    val isPlaced: Boolean = false,
    val isEdge: Boolean = false,
    val zOrder: Int = 0,
)

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val targetCount: Int,
    val iconName: String,
)

data class CompletionResult(
    val puzzleId: String,
    val difficulty: PuzzleDifficulty,
    val mode: GameMode,
    val elapsedSeconds: Int,
    val score: Int,
    val stars: Int,
    val hintsUsed: Int,
    val movesCount: Int,
    val isNewBest: Boolean,
    val newlyUnlockedAchievements: List<AchievementDef>,
)

data class AppSettings(
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val rotationAllowed: Boolean = false,
    val showGhostGuide: Boolean = true,
    val defaultDifficulty: PuzzleDifficulty = PuzzleDifficulty.EASY,
)
