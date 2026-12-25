package com.example.data.local

import android.content.Context
import com.example.data.model.AppSettings
import com.example.data.model.PuzzleDifficulty
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsManager(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun load(): AppSettings = AppSettings(
        soundEnabled = prefs.getBoolean(KEY_SOUND, true),
        hapticsEnabled = prefs.getBoolean(KEY_HAPTICS, true),
        rotationAllowed = prefs.getBoolean(KEY_ROTATION, false),
        showGhostGuide = prefs.getBoolean(KEY_GHOST, true),
        defaultDifficulty = PuzzleDifficulty.fromId(prefs.getString(KEY_DIFF, PuzzleDifficulty.EASY.id)),
    )

    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND, enabled).apply()
        _settings.value = _settings.value.copy(soundEnabled = enabled)
    }

    fun setHapticsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HAPTICS, enabled).apply()
        _settings.value = _settings.value.copy(hapticsEnabled = enabled)
    }

    fun setRotationAllowed(allowed: Boolean) {
        prefs.edit().putBoolean(KEY_ROTATION, allowed).apply()
        _settings.value = _settings.value.copy(rotationAllowed = allowed)
    }

    fun setShowGhostGuide(show: Boolean) {
        prefs.edit().putBoolean(KEY_GHOST, show).apply()
        _settings.value = _settings.value.copy(showGhostGuide = show)
    }

    fun setDefaultDifficulty(difficulty: PuzzleDifficulty) {
        prefs.edit().putString(KEY_DIFF, difficulty.id).apply()
        _settings.value = _settings.value.copy(defaultDifficulty = difficulty)
    }

    companion object {
        private const val PREFS_NAME = "searx_puzzle_settings"
        private const val KEY_SOUND = "sound_enabled"
        private const val KEY_HAPTICS = "haptics_enabled"
        private const val KEY_ROTATION = "rotation_allowed"
        private const val KEY_GHOST = "show_ghost_guide"
        private const val KEY_DIFF = "default_difficulty"
    }
}
