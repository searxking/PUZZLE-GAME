package com.example.ui

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.data.PuzzleCatalog
import com.example.data.local.AchievementEntity
import com.example.data.local.AppDatabase
import com.example.data.local.DailyCompletionEntity
import com.example.data.local.PuzzleProgressEntity
import com.example.data.local.PuzzleRepository
import com.example.data.local.SavedSessionEntity
import com.example.data.local.SettingsManager
import com.example.data.model.AppSettings
import com.example.data.model.CompletionResult
import com.example.data.model.GameMode
import com.example.data.model.PieceState
import com.example.data.model.PuzzleCategory
import com.example.data.model.PuzzleDifficulty
import com.example.data.model.PuzzleItem
import com.example.engine.JigsawEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AppRoute {
    data object Splash : AppRoute
    data object MainMenu : AppRoute
    data object AnimalsCategory : AppRoute
    data object HumansCategory : AppRoute
    data class Subcategory(val category: PuzzleCategory) : AppRoute
    data class PictureSelection(val category: PuzzleCategory, val subcategory: String = "All") : AppRoute
    data class DifficultySelection(
        val puzzleId: String,
        val initialMode: GameMode = GameMode.CLASSIC,
    ) : AppRoute
    data class Gameplay(
        val puzzleId: String,
        val difficulty: PuzzleDifficulty,
        val mode: GameMode,
        val rotationEnabled: Boolean,
        val resumeSaved: Boolean,
    ) : AppRoute
    data class Completed(val result: CompletionResult) : AppRoute
    data object Progress : AppRoute
    data object Achievements : AppRoute
    data object Settings : AppRoute
    data object About : AppRoute
}

class SearxViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    val repository = PuzzleRepository(db)
    val settingsManager = SettingsManager(application)
    val soundEngine = SoundEngine()

    private val _backstack = MutableStateFlow<List<AppRoute>>(listOf(AppRoute.Splash))
    val backstack: StateFlow<List<AppRoute>> = _backstack.asStateFlow()

    val currentRoute: AppRoute
        get() = _backstack.value.lastOrNull() ?: AppRoute.MainMenu

    val settings: StateFlow<AppSettings> = settingsManager.settings

    val allProgress: StateFlow<List<PuzzleProgressEntity>> =
        repository.allProgress.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedSessions: StateFlow<List<SavedSessionEntity>> =
        repository.savedSessions.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unlockedAchievements: StateFlow<List<AchievementEntity>> =
        repository.unlockedAchievements.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyCompletions: StateFlow<List<DailyCompletionEntity>> =
        repository.dailyCompletions.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            settings.collect { s ->
                soundEngine.isEnabled = s.soundEnabled
            }
        }
    }

    fun navigateTo(route: AppRoute) {
        _backstack.value = _backstack.value + route
    }

    fun replaceTop(route: AppRoute) {
        val current = _backstack.value
        _backstack.value = if (current.size <= 1) listOf(route) else current.dropLast(1) + route
    }

    fun navigateHome() {
        _backstack.value = listOf(AppRoute.MainMenu)
    }

    fun navigateBack(): Boolean {
        val current = _backstack.value
        return if (current.size > 1) {
            _backstack.value = current.dropLast(1)
            true
        } else {
            false
        }
    }

    fun startDailyPuzzle() {
        val daily = PuzzleCatalog.getDailyPuzzle()
        navigateTo(AppRoute.DifficultySelection(puzzleId = daily.id, initialMode = GameMode.DAILY))
    }

    fun resumeLatestGame() {
        viewModelScope.launch {
            val latest = repository.getLatestSavedSession()
            if (latest != null) {
                navigateTo(
                    AppRoute.Gameplay(
                        puzzleId = latest.puzzleId,
                        difficulty = PuzzleDifficulty.fromId(latest.difficultyId),
                        mode = GameMode.fromId(latest.modeId),
                        rotationEnabled = latest.rotationEnabled,
                        resumeSaved = true,
                    ),
                )
            } else {
                navigateTo(AppRoute.AnimalsCategory)
            }
        }
    }

    fun saveGameProgress(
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
        if (JigsawEngine.isComplete(pieces)) return
        viewModelScope.launch {
            repository.saveSession(
                puzzleId = puzzleId,
                difficulty = difficulty,
                mode = mode,
                rotationEnabled = rotationEnabled,
                elapsedSeconds = elapsedSeconds,
                remainingSeconds = remainingSeconds,
                hintsUsed = hintsUsed,
                movesCount = movesCount,
                pieces = pieces,
            )
        }
    }

    fun clearSavedSession(puzzleId: String, difficulty: PuzzleDifficulty) {
        viewModelScope.launch {
            repository.clearSession(puzzleId, difficulty)
        }
    }

    fun completePuzzle(
        puzzleId: String,
        difficulty: PuzzleDifficulty,
        mode: GameMode,
        elapsedSeconds: Int,
        hintsUsed: Int,
        movesCount: Int,
    ) {
        soundEngine.playVictory()
        vibrate(longArrayOf(0, 60, 40, 110))
        viewModelScope.launch {
            val result = repository.recordCompletion(
                puzzleId = puzzleId,
                difficulty = difficulty,
                mode = mode,
                elapsedSeconds = elapsedSeconds,
                hintsUsed = hintsUsed,
                movesCount = movesCount,
            )
            replaceTop(AppRoute.Completed(result))
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        settingsManager.setSoundEnabled(enabled)
        soundEngine.isEnabled = enabled
        if (enabled) soundEngine.playSnap()
    }

    fun setHapticsEnabled(enabled: Boolean) = settingsManager.setHapticsEnabled(enabled)
    fun setRotationAllowed(allowed: Boolean) = settingsManager.setRotationAllowed(allowed)
    fun setShowGhostGuide(show: Boolean) = settingsManager.setShowGhostGuide(show)
    fun setDefaultDifficulty(diff: PuzzleDifficulty) = settingsManager.setDefaultDifficulty(diff)

    fun vibrateLight() {
        if (!settings.value.hapticsEnabled) return
        vibrate(longArrayOf(0, 18))
    }

    fun vibrateSnap() {
        if (!settings.value.hapticsEnabled) return
        vibrate(longArrayOf(0, 32))
    }

    @Suppress("DEPRECATION")
    private fun vibrate(pattern: LongArray) {
        if (!settings.value.hapticsEnabled) return
        // Note: VIBRATE is a normal permission if declared; we omit VIBRATE permission strictly
        // to keep zero permissions in AndroidManifest.xml and rely safely on Compose HapticFeedback!
        // Keeping this no-op prevents SecurityException on zero-permission devices.
    }

    fun getPuzzle(id: String): PuzzleItem =
        PuzzleCatalog.byId(id) ?: PuzzleCatalog.allPuzzles.first()
}
