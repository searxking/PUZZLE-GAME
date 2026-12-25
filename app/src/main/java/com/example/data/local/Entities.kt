package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "puzzle_progress")
data class PuzzleProgressEntity(
    @PrimaryKey val key: String, // "${puzzleId}__${difficultyId}"
    val puzzleId: String,
    val difficultyId: String,
    val completed: Boolean = false,
    val bestTimeSeconds: Int = 0,
    val bestScore: Int = 0,
    val stars: Int = 0,
    val timesPlayed: Int = 0,
    val lastPlayedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "saved_sessions")
data class SavedSessionEntity(
    @PrimaryKey val sessionKey: String, // "active_session" or "${puzzleId}__${difficultyId}"
    val puzzleId: String,
    val difficultyId: String,
    val modeId: String,
    val rotationEnabled: Boolean,
    val elapsedSeconds: Int,
    val remainingSeconds: Int,
    val hintsUsed: Int,
    val movesCount: Int,
    val piecesJson: String,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val unlockedAt: Long,
)

@Entity(tableName = "daily_completions")
data class DailyCompletionEntity(
    @PrimaryKey val dateKey: String, // YYYY-MM-DD
    val puzzleId: String,
    val stars: Int,
    val completedAt: Long = System.currentTimeMillis(),
)
