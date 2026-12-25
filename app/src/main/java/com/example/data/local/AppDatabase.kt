package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PuzzleProgressEntity::class,
        SavedSessionEntity::class,
        AchievementEntity::class,
        DailyCompletionEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun progressDao(): PuzzleProgressDao
    abstract fun savedSessionDao(): SavedSessionDao
    abstract fun achievementDao(): AchievementDao
    abstract fun dailyCompletionDao(): DailyCompletionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "searx_puzzle_offline.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
