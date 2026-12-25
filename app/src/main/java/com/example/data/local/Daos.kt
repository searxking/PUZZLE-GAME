package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PuzzleProgressDao {
    @Query("SELECT * FROM puzzle_progress")
    fun observeAll(): Flow<List<PuzzleProgressEntity>>

    @Query("SELECT * FROM puzzle_progress WHERE key = :key LIMIT 1")
    suspend fun getByKey(key: String): PuzzleProgressEntity?

    @Query("SELECT * FROM puzzle_progress")
    suspend fun getAllOnce(): List<PuzzleProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: PuzzleProgressEntity)

    @Query("DELETE FROM puzzle_progress")
    suspend fun clearAll()
}

@Dao
interface SavedSessionDao {
    @Query("SELECT * FROM saved_sessions ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<SavedSessionEntity>>

    @Query("SELECT * FROM saved_sessions ORDER BY updatedAt DESC LIMIT 1")
    suspend fun getLatest(): SavedSessionEntity?

    @Query("SELECT * FROM saved_sessions WHERE sessionKey = :key LIMIT 1")
    suspend fun getByKey(key: String): SavedSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: SavedSessionEntity)

    @Query("DELETE FROM saved_sessions WHERE sessionKey = :key")
    suspend fun deleteByKey(key: String)

    @Query("DELETE FROM saved_sessions")
    suspend fun clearAll()
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements")
    fun observeAll(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements")
    suspend fun getAllOnce(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(entity: AchievementEntity): Long

    @Query("DELETE FROM achievements")
    suspend fun clearAll()
}

@Dao
interface DailyCompletionDao {
    @Query("SELECT * FROM daily_completions ORDER BY dateKey DESC")
    fun observeAll(): Flow<List<DailyCompletionEntity>>

    @Query("SELECT * FROM daily_completions")
    suspend fun getAllOnce(): List<DailyCompletionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DailyCompletionEntity)

    @Query("DELETE FROM daily_completions")
    suspend fun clearAll()
}
