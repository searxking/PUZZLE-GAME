package com.example.data.local

import com.example.data.PuzzleCatalog
import com.example.data.model.AchievementDef
import com.example.data.model.CompletionResult
import com.example.data.model.GameMode
import com.example.data.model.PieceState
import com.example.data.model.PuzzleCategory
import com.example.data.model.PuzzleDifficulty
import com.example.engine.JigsawEngine
import kotlinx.coroutines.flow.Flow

class PuzzleRepository(private val db: AppDatabase) {

    val allProgress: Flow<List<PuzzleProgressEntity>> = db.progressDao().observeAll()
    val savedSessions: Flow<List<SavedSessionEntity>> = db.savedSessionDao().observeAll()
    val unlockedAchievements: Flow<List<AchievementEntity>> = db.achievementDao().observeAll()
    val dailyCompletions: Flow<List<DailyCompletionEntity>> = db.dailyCompletionDao().observeAll()

    suspend fun getSavedSession(puzzleId: String, difficulty: PuzzleDifficulty): SavedSessionEntity? {
        return db.savedSessionDao().getByKey(sessionKey(puzzleId, difficulty))
    }

    suspend fun getLatestSavedSession(): SavedSessionEntity? {
        return db.savedSessionDao().getLatest()
    }

    suspend fun saveSession(
        puzzleId: String,
        difficulty: PuzzleDifficulty,
        mode: GameMode,
        rotationEnabled: Boolean,
        elapsedSeconds: Int,
        remainingSeconds: Int,
        hintsUsed: Int,
        movesCount: Int,
        pieces: List<PieceState>,
    ) {
        val entity = SavedSessionEntity(
            sessionKey = sessionKey(puzzleId, difficulty),
            puzzleId = puzzleId,
            difficultyId = difficulty.id,
            modeId = mode.id,
            rotationEnabled = rotationEnabled,
            elapsedSeconds = elapsedSeconds,
            remainingSeconds = remainingSeconds,
            hintsUsed = hintsUsed,
            movesCount = movesCount,
            piecesJson = JigsawEngine.serializePieces(pieces),
            updatedAt = System.currentTimeMillis(),
        )
        db.savedSessionDao().upsert(entity)
    }

    suspend fun clearSession(puzzleId: String, difficulty: PuzzleDifficulty) {
        db.savedSessionDao().deleteByKey(sessionKey(puzzleId, difficulty))
    }

    suspend fun recordCompletion(
        puzzleId: String,
        difficulty: PuzzleDifficulty,
        mode: GameMode,
        elapsedSeconds: Int,
        hintsUsed: Int,
        movesCount: Int,
    ): CompletionResult {
        val key = sessionKey(puzzleId, difficulty)
        val existing = db.progressDao().getByKey(key)
        val score = JigsawEngine.calculateScore(difficulty, mode, elapsedSeconds, hintsUsed)
        val stars = JigsawEngine.calculateStars(difficulty, mode, elapsedSeconds, hintsUsed)
        val isNewBest = existing == null || score > existing.bestScore

        val updated = PuzzleProgressEntity(
            key = key,
            puzzleId = puzzleId,
            difficultyId = difficulty.id,
            completed = true,
            bestTimeSeconds = when {
                existing == null || existing.bestTimeSeconds == 0 -> elapsedSeconds
                elapsedSeconds < existing.bestTimeSeconds -> elapsedSeconds
                else -> existing.bestTimeSeconds
            },
            bestScore = maxOf(existing?.bestScore ?: 0, score),
            stars = maxOf(existing?.stars ?: 0, stars),
            timesPlayed = (existing?.timesPlayed ?: 0) + 1,
            lastPlayedAt = System.currentTimeMillis(),
        )
        db.progressDao().upsert(updated)
        db.savedSessionDao().deleteByKey(key)

        if (mode == GameMode.DAILY) {
            val todayKey = PuzzleCatalog.getTodayDateKey()
            db.dailyCompletionDao().upsert(
                DailyCompletionEntity(
                    dateKey = todayKey,
                    puzzleId = puzzleId,
                    stars = stars,
                    completedAt = System.currentTimeMillis(),
                ),
            )
        }

        val newlyUnlocked = evaluateAchievements(
            difficulty = difficulty,
            mode = mode,
            stars = stars,
            hintsUsed = hintsUsed,
        )

        return CompletionResult(
            puzzleId = puzzleId,
            difficulty = difficulty,
            mode = mode,
            elapsedSeconds = elapsedSeconds,
            score = score,
            stars = stars,
            hintsUsed = hintsUsed,
            movesCount = movesCount,
            isNewBest = isNewBest,
            newlyUnlockedAchievements = newlyUnlocked,
        )
    }

    private suspend fun evaluateAchievements(
        difficulty: PuzzleDifficulty,
        mode: GameMode,
        stars: Int,
        hintsUsed: Int,
    ): List<AchievementDef> {
        val all = db.progressDao().getAllOnce().filter { it.completed }
        val completedPuzzleIds = all.map { it.puzzleId }.toSet()
        val animalsCompleted = completedPuzzleIds.count { id ->
            PuzzleCatalog.byId(id)?.category == PuzzleCategory.ANIMALS
        }
        val humansCompleted = completedPuzzleIds.count { id ->
            PuzzleCatalog.byId(id)?.category == PuzzleCategory.HUMANS
        }
        val dailiesCompleted = db.dailyCompletionDao().getAllOnce().size
        val now = System.currentTimeMillis()
        val unlocked = mutableListOf<AchievementDef>()

        suspend fun tryUnlock(id: String) {
            val inserted = db.achievementDao().insertIgnore(AchievementEntity(id = id, unlockedAt = now))
            if (inserted > 0L) {
                PuzzleCatalog.achievements.firstOrNull { it.id == id }?.let { unlocked.add(it) }
            }
        }

        if (completedPuzzleIds.isNotEmpty()) tryUnlock("first_complete")
        if (animalsCompleted >= 3) tryUnlock("animal_3")
        if (humansCompleted >= 3) tryUnlock("human_3")
        if (stars >= 3) tryUnlock("perfect_3star")
        if (hintsUsed == 0) tryUnlock("no_hint_win")
        if (difficulty.pieceCount >= 48) tryUnlock("medium_win")
        if (difficulty.pieceCount >= 96) tryUnlock("hard_win")
        if (difficulty.pieceCount >= 200) tryUnlock("expert_win")
        if (mode == GameMode.CHALLENGE) tryUnlock("challenge_win")
        if (dailiesCompleted >= 3) tryUnlock("daily_3")
        if (completedPuzzleIds.size >= PuzzleCatalog.allPuzzles.size) tryUnlock("collector_all")

        return unlocked
    }

    suspend fun resetAllProgress() {
        db.progressDao().clearAll()
        db.savedSessionDao().clearAll()
        db.achievementDao().clearAll()
        db.dailyCompletionDao().clearAll()
    }

    companion object {
        fun sessionKey(puzzleId: String, difficulty: PuzzleDifficulty): String =
            "${puzzleId}__${difficulty.id}"
    }
}
