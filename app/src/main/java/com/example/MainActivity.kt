package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.GameMode
import com.example.data.model.PuzzleCategory
import com.example.data.model.PuzzleDifficulty
import com.example.ui.AppRoute
import com.example.ui.SearxViewModel
import com.example.ui.components.NeonArenaBackground
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.CategoryScreen
import com.example.ui.screens.DifficultySelectionScreen
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.PictureSelectionScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.PuzzleCompletedScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SubcategoryScreen
import com.example.ui.theme.SearxPuzzleTheme

class MainActivity : ComponentActivity() {

    private val viewModel: SearxViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SearxPuzzleTheme {
                SearxPuzzleApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun SearxPuzzleApp(viewModel: SearxViewModel) {
    val backstack by viewModel.backstack.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val progressList by viewModel.allProgress.collectAsStateWithLifecycle()
    val savedSessions by viewModel.savedSessions.collectAsStateWithLifecycle()
    val unlockedAchievements by viewModel.unlockedAchievements.collectAsStateWithLifecycle()
    val dailyCompletions by viewModel.dailyCompletions.collectAsStateWithLifecycle()

    val route = backstack.lastOrNull() ?: AppRoute.MainMenu

    BackHandler(enabled = backstack.size > 1 && route !is AppRoute.Gameplay) {
        viewModel.navigateBack()
    }

    NeonArenaBackground {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                AnimatedContent(
                    targetState = route,
                    transitionSpec = {
                        fadeIn(tween(240)) togetherWith fadeOut(tween(180))
                    },
                    label = "screen_transition",
                ) { target ->
                    when (target) {
                        is AppRoute.Splash -> SplashScreen(
                            onFinished = { viewModel.replaceTop(AppRoute.MainMenu) },
                        )

                        is AppRoute.MainMenu -> MainMenuScreen(
                            progressList = progressList,
                            savedSessions = savedSessions,
                            dailyCompletions = dailyCompletions,
                            unlockedCount = unlockedAchievements.size,
                            onPlayGame = { viewModel.navigateTo(AppRoute.AnimalsCategory) },
                            onResumeLatest = { viewModel.resumeLatestGame() },
                            onOpenAnimals = { viewModel.navigateTo(AppRoute.AnimalsCategory) },
                            onOpenHumans = { viewModel.navigateTo(AppRoute.HumansCategory) },
                            onOpenDaily = { viewModel.startDailyPuzzle() },
                            onOpenProgress = { viewModel.navigateTo(AppRoute.Progress) },
                            onOpenAchievements = { viewModel.navigateTo(AppRoute.Achievements) },
                            onOpenSettings = { viewModel.navigateTo(AppRoute.Settings) },
                            onOpenAbout = { viewModel.navigateTo(AppRoute.About) },
                        )

                        is AppRoute.AnimalsCategory -> CategoryScreen(
                            category = PuzzleCategory.ANIMALS,
                            progressList = progressList,
                            onBack = { viewModel.navigateBack() },
                            onOpenSubcategories = {
                                viewModel.navigateTo(AppRoute.Subcategory(PuzzleCategory.ANIMALS))
                            },
                            onBrowseAllPictures = {
                                viewModel.navigateTo(AppRoute.PictureSelection(PuzzleCategory.ANIMALS, "All"))
                            },
                            onSelectPuzzle = { item ->
                                viewModel.navigateTo(AppRoute.DifficultySelection(item.id))
                            },
                        )

                        is AppRoute.HumansCategory -> CategoryScreen(
                            category = PuzzleCategory.HUMANS,
                            progressList = progressList,
                            onBack = { viewModel.navigateBack() },
                            onOpenSubcategories = {
                                viewModel.navigateTo(AppRoute.Subcategory(PuzzleCategory.HUMANS))
                            },
                            onBrowseAllPictures = {
                                viewModel.navigateTo(AppRoute.PictureSelection(PuzzleCategory.HUMANS, "All"))
                            },
                            onSelectPuzzle = { item ->
                                viewModel.navigateTo(AppRoute.DifficultySelection(item.id))
                            },
                        )

                        is AppRoute.Subcategory -> SubcategoryScreen(
                            category = target.category,
                            onBack = { viewModel.navigateBack() },
                            onSelectSubcategory = { sub ->
                                viewModel.navigateTo(AppRoute.PictureSelection(target.category, sub))
                            },
                        )

                        is AppRoute.PictureSelection -> PictureSelectionScreen(
                            category = target.category,
                            initialSubcategory = target.subcategory,
                            progressList = progressList,
                            savedSessions = savedSessions,
                            onBack = { viewModel.navigateBack() },
                            onSelectPuzzle = { item ->
                                viewModel.navigateTo(AppRoute.DifficultySelection(item.id))
                            },
                        )

                        is AppRoute.DifficultySelection -> DifficultySelectionScreen(
                            puzzle = viewModel.getPuzzle(target.puzzleId),
                            initialMode = target.initialMode,
                            defaultDifficulty = settings.defaultDifficulty,
                            defaultRotation = settings.rotationAllowed,
                            progressList = progressList,
                            savedSessions = savedSessions,
                            onBack = { viewModel.navigateBack() },
                            onStartGame = { diff, mode, rotation, resumeSaved ->
                                viewModel.navigateTo(
                                    AppRoute.Gameplay(
                                        puzzleId = target.puzzleId,
                                        difficulty = diff,
                                        mode = mode,
                                        rotationEnabled = rotation,
                                        resumeSaved = resumeSaved,
                                    ),
                                )
                            },
                        )

                        is AppRoute.Gameplay -> GameplayScreen(
                            puzzle = viewModel.getPuzzle(target.puzzleId),
                            difficulty = target.difficulty,
                            initialMode = target.mode,
                            rotationEnabled = target.rotationEnabled,
                            resumeSaved = target.resumeSaved,
                            settings = settings,
                            soundEngine = viewModel.soundEngine,
                            loadSavedSession = {
                                viewModel.repository.getSavedSession(target.puzzleId, target.difficulty)
                            },
                            onSaveSession = { mode, elapsed, rem, hints, moves, pieces ->
                                viewModel.saveGameProgress(
                                    puzzleId = target.puzzleId,
                                    difficulty = target.difficulty,
                                    mode = mode,
                                    rotationEnabled = target.rotationEnabled,
                                    elapsedSeconds = elapsed,
                                    remainingSeconds = rem,
                                    hintsUsed = hints,
                                    movesCount = moves,
                                    pieces = pieces,
                                )
                            },
                            onRestartClear = {
                                viewModel.clearSavedSession(target.puzzleId, target.difficulty)
                            },
                            onToggleSound = { viewModel.setSoundEnabled(it) },
                            onComplete = { mode, elapsed, hints, moves ->
                                viewModel.completePuzzle(
                                    puzzleId = target.puzzleId,
                                    difficulty = target.difficulty,
                                    mode = mode,
                                    elapsedSeconds = elapsed,
                                    hintsUsed = hints,
                                    movesCount = moves,
                                )
                            },
                            onExitToMenu = { viewModel.navigateHome() },
                        )

                        is AppRoute.Completed -> PuzzleCompletedScreen(
                            result = target.result,
                            puzzle = viewModel.getPuzzle(target.result.puzzleId),
                            onPlayAgain = {
                                viewModel.replaceTop(
                                    AppRoute.DifficultySelection(
                                        puzzleId = target.result.puzzleId,
                                        initialMode = target.result.mode,
                                    ),
                                )
                            },
                            onNextPuzzle = { next ->
                                viewModel.replaceTop(
                                    AppRoute.DifficultySelection(
                                        puzzleId = next.id,
                                        initialMode = GameMode.CLASSIC,
                                    ),
                                )
                            },
                            onHome = { viewModel.navigateHome() },
                        )

                        is AppRoute.Progress -> ProgressScreen(
                            progressList = progressList,
                            savedSessions = savedSessions,
                            dailyCompletions = dailyCompletions,
                            onBack = { viewModel.navigateBack() },
                            onResumeSession = { s ->
                                viewModel.navigateTo(
                                    AppRoute.Gameplay(
                                        puzzleId = s.puzzleId,
                                        difficulty = PuzzleDifficulty.fromId(s.difficultyId),
                                        mode = GameMode.fromId(s.modeId),
                                        rotationEnabled = s.rotationEnabled,
                                        resumeSaved = true,
                                    ),
                                )
                            },
                            onOpenPuzzle = { item ->
                                viewModel.navigateTo(AppRoute.DifficultySelection(item.id))
                            },
                        )

                        is AppRoute.Achievements -> AchievementsScreen(
                            unlocked = unlockedAchievements,
                            onBack = { viewModel.navigateBack() },
                        )

                        is AppRoute.Settings -> SettingsScreen(
                            settings = settings,
                            onBack = { viewModel.navigateBack() },
                            onToggleSound = { viewModel.setSoundEnabled(it) },
                            onToggleHaptics = { viewModel.setHapticsEnabled(it) },
                            onToggleRotation = { viewModel.setRotationAllowed(it) },
                            onToggleGhost = { viewModel.setShowGhostGuide(it) },
                            onSelectDefaultDifficulty = { viewModel.setDefaultDifficulty(it) },
                            onResetProgress = { viewModel.resetAllProgress() },
                            onOpenAbout = { viewModel.navigateTo(AppRoute.About) },
                        )

                        is AppRoute.About -> AboutScreen(
                            onBack = { viewModel.navigateBack() },
                        )
                    }
                }
            }
        }
    }
}
