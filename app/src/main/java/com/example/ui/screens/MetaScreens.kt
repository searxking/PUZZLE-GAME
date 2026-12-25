package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PuzzleCatalog
import com.example.data.local.AchievementEntity
import com.example.data.local.DailyCompletionEntity
import com.example.data.local.PuzzleProgressEntity
import com.example.data.local.SavedSessionEntity
import com.example.data.model.AppSettings
import com.example.data.model.CompletionResult
import com.example.data.model.PuzzleCategory
import com.example.data.model.PuzzleDifficulty
import com.example.data.model.PuzzleItem
import com.example.engine.JigsawEngine
import com.example.ui.components.NeonAnimatedCard
import com.example.ui.components.NeonGlowButton
import com.example.ui.components.NeonTopBar
import com.example.ui.components.PuzzlePhotoImage
import com.example.ui.components.StarRow
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.DeepVoid
import com.example.ui.theme.ElevatedPlum
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.StarGold
import com.example.ui.theme.SurfaceBorderDim
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.cos
import kotlin.math.sin

/**
 * Screen 11: Puzzle Completed Screen with celebratory neon confetti animation
 */
@Composable
fun PuzzleCompletedScreen(
    result: CompletionResult,
    puzzle: PuzzleItem,
    onPlayAgain: () -> Unit,
    onNextPuzzle: (PuzzleItem) -> Unit,
    onHome: () -> Unit,
) {
    val all = PuzzleCatalog.allPuzzles
    val nextPuzzle = remember(puzzle.id) {
        val idx = all.indexOfFirst { it.id == puzzle.id }
        all[(idx + 1) % all.size]
    }
    val inf = rememberInfiniteTransition(label = "confetti")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "phase",
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        // Neon celebration confetti particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val colors = listOf(NeonPurple, NeonCyan, StarGold, NeonMagenta, EmeraldGlow)
            for (i in 0 until 42) {
                val angle = i * 2.3999f
                val speed = 0.25f + (i % 7) * 0.1f
                val progress = (phase + i * 0.04f) % 1f
                val x = (size.width * 0.5f) + cos(angle) * size.width * 0.55f * progress
                val y = (size.height * 0.15f) + sin(angle) * 60f + progress * size.height * 0.9f * speed
                drawCircle(
                    color = colors[i % colors.size].copy(alpha = (1f - progress) * 0.7f),
                    radius = 4f + (i % 4) * 2.5f,
                    center = Offset(x, y),
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 560.dp),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Text(
                    text = if (result.isNewBest) "NEW BEST RECORD!" else "PUZZLE COMPLETE!",
                    style = MaterialTheme.typography.displayMedium,
                    color = NeonCyan,
                    textAlign = TextAlign.Center,
                )
            }

            item {
                NeonAnimatedCard(borderWidth = 2.4.dp, accentStart = StarGold, accentEnd = NeonCyan) {
                    Box(modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f)) {
                        PuzzlePhotoImage(
                            drawableRes = puzzle.drawableRes,
                            contentDescription = puzzle.title,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }

            item {
                StarRow(stars = result.stars, starSize = 44.dp)
            }

            item {
                NeonAnimatedCard(animateBorder = false) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        StatBadge("SCORE", "${result.score}", StarGold)
                        StatBadge("TIME", JigsawEngine.formatDuration(result.elapsedSeconds), NeonCyan)
                        StatBadge("MOVES", "${result.movesCount}", NeonPurple)
                        StatBadge("HINTS", "${result.hintsUsed}", EmeraldGlow)
                    }
                }
            }

            if (result.newlyUnlockedAchievements.isNotEmpty()) {
                item {
                    NeonAnimatedCard(accentStart = StarGold, accentEnd = NeonPurple) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "ACHIEVEMENTS UNLOCKED",
                                style = MaterialTheme.typography.labelMedium,
                                color = StarGold,
                            )
                            result.newlyUnlockedAchievements.forEach { ach ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = StarGold, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = ach.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    NeonGlowButton(
                        text = "NEXT: ${nextPuzzle.title.uppercase()}",
                        icon = Icons.Rounded.PlayArrow,
                        onClick = { onNextPuzzle(nextPuzzle) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "completed_next_button",
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        NeonGlowButton(
                            text = "REPLAY",
                            icon = Icons.Rounded.Refresh,
                            isSecondary = true,
                            onClick = onPlayAgain,
                            modifier = Modifier.weight(1f),
                            testTag = "completed_replay_button",
                        )
                        NeonGlowButton(
                            text = "MENU",
                            icon = Icons.Rounded.Home,
                            isSecondary = true,
                            onClick = onHome,
                            modifier = Modifier.weight(1f),
                            testTag = "completed_menu_button",
                        )
                    }
                }
            }
        }
    }
}

/**
 * Screen 12: My Progress Screen
 */
@Composable
fun ProgressScreen(
    progressList: List<PuzzleProgressEntity>,
    savedSessions: List<SavedSessionEntity>,
    dailyCompletions: List<DailyCompletionEntity>,
    onBack: () -> Unit,
    onResumeSession: (SavedSessionEntity) -> Unit,
    onOpenPuzzle: (PuzzleItem) -> Unit,
) {
    val completedEntries = progressList.filter { it.completed }
    val uniqueSolvedIds = completedEntries.map { it.puzzleId }.toSet()
    val totalPuzzles = PuzzleCatalog.allPuzzles.size
    val totalStars = completedEntries.sumOf { it.stars }
    val bestScore = completedEntries.maxOfOrNull { it.bestScore } ?: 0

    val animalTotal = PuzzleCatalog.byCategory(PuzzleCategory.ANIMALS).size
    val humanTotal = PuzzleCatalog.byCategory(PuzzleCategory.HUMANS).size
    val animalSolved = uniqueSolvedIds.count { PuzzleCatalog.byId(it)?.category == PuzzleCategory.ANIMALS }
    val humanSolved = uniqueSolvedIds.count { PuzzleCatalog.byId(it)?.category == PuzzleCategory.HUMANS }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 680.dp)) {
            NeonTopBar(
                title = "My Progress",
                subtitle = "${uniqueSolvedIds.size} of $totalPuzzles photos mastered",
                onBack = onBack,
            )

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    NeonAnimatedCard(borderWidth = 2.dp) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                StatBadge("SOLVED", "${uniqueSolvedIds.size}/$totalPuzzles", EmeraldGlow)
                                StatBadge("STARS", "$totalStars", StarGold)
                                StatBadge("BEST", "$bestScore", NeonCyan)
                                StatBadge("DAILIES", "${dailyCompletions.size}", NeonPurple)
                            }
                            CategoryProgressBar("Animals", animalSolved, animalTotal, NeonPurple)
                            CategoryProgressBar("Humans", humanSolved, humanTotal, NeonMagenta)
                        }
                    }
                }

                if (savedSessions.isNotEmpty()) {
                    item {
                        Text("IN PROGRESS", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
                    }
                    items(savedSessions, key = { it.sessionKey }) { session ->
                        val puzzle = PuzzleCatalog.byId(session.puzzleId) ?: return@items
                        val diff = PuzzleDifficulty.fromId(session.difficultyId)
                        NeonAnimatedCard(
                            accentStart = NeonCyan,
                            accentEnd = NeonPurple,
                            onClick = { onResumeSession(session) },
                            testTag = "resume_item_${session.sessionKey}",
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                PuzzlePhotoImage(
                                    drawableRes = puzzle.drawableRes,
                                    contentDescription = puzzle.title,
                                    modifier = Modifier.size(64.dp, 48.dp).clip(RoundedCornerShape(10.dp)),
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(puzzle.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(
                                        "${diff.label} (${diff.pieceCount} pcs) • ${JigsawEngine.formatDuration(session.elapsedSeconds)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonCyan,
                                    )
                                }
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Resume", tint = NeonCyan)
                            }
                        }
                    }
                }

                item {
                    Text("COMPLETED RECORDS", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                }

                if (completedEntries.isEmpty()) {
                    item {
                        NeonAnimatedCard(animateBorder = false) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(Icons.Rounded.Extension, contentDescription = null, tint = TextMuted, modifier = Modifier.size(40.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("No completed puzzles yet.", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(
                                    "Pick an Animals or Humans photo to start earning stars offline.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                } else {
                    items(completedEntries.sortedByDescending { it.lastPlayedAt }) { rec ->
                        val puzzle = PuzzleCatalog.byId(rec.puzzleId) ?: return@items
                        val diff = PuzzleDifficulty.fromId(rec.difficultyId)
                        NeonAnimatedCard(
                            animateBorder = false,
                            onClick = { onOpenPuzzle(puzzle) },
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                PuzzlePhotoImage(
                                    drawableRes = puzzle.drawableRes,
                                    contentDescription = puzzle.title,
                                    modifier = Modifier.size(64.dp, 48.dp).clip(RoundedCornerShape(10.dp)),
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(puzzle.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(
                                        "${diff.label} • ${rec.bestScore} pts • ${JigsawEngine.formatDuration(rec.bestTimeSeconds)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                    )
                                }
                                StarRow(stars = rec.stars, starSize = 15.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Screen 13: Achievements Screen
 */
@Composable
fun AchievementsScreen(
    unlocked: List<AchievementEntity>,
    onBack: () -> Unit,
) {
    val unlockedIds = remember(unlocked) { unlocked.map { it.id }.toSet() }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 680.dp)) {
            NeonTopBar(
                title = "Achievements",
                subtitle = "${unlockedIds.size} of ${PuzzleCatalog.achievements.size} unlocked",
                onBack = onBack,
            )

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(PuzzleCatalog.achievements, key = { it.id }) { def ->
                    val isUnlocked = def.id in unlockedIds
                    val icon = achievementIcon(def.iconName)
                    NeonAnimatedCard(
                        animateBorder = isUnlocked,
                        accentStart = if (isUnlocked) StarGold else SurfaceBorderDim,
                        accentEnd = if (isUnlocked) NeonCyan else SurfaceBorderDim,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(if (isUnlocked) StarGold.copy(alpha = 0.2f) else ElevatedPlum)
                                    .border(
                                        1.5.dp,
                                        if (isUnlocked) StarGold else SurfaceBorderDim,
                                        CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (isUnlocked) icon else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = if (isUnlocked) StarGold else TextMuted,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = def.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isUnlocked) TextPrimary else TextSecondary,
                                )
                                Text(
                                    text = def.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted,
                                )
                            }
                            if (isUnlocked) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Unlocked",
                                    tint = EmeraldGlow,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Screen 14: Settings Screen
 */
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleRotation: (Boolean) -> Unit,
    onToggleGhost: (Boolean) -> Unit,
    onSelectDefaultDifficulty: (PuzzleDifficulty) -> Unit,
    onResetProgress: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    var confirmReset by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 680.dp)) {
            NeonTopBar(title = "Settings", subtitle = "Audio, board & offline privacy", onBack = onBack)

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    SettingSwitchRow(
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        title = "Sound Effects",
                        subtitle = "Offline synthesized snap, rotate & victory tones",
                        checked = settings.soundEnabled,
                        onCheckedChange = onToggleSound,
                        testTag = "settings_sound_switch",
                    )
                }
                item {
                    SettingSwitchRow(
                        icon = Icons.Rounded.Vibration,
                        title = "Touch Feedback",
                        subtitle = "Haptic tick when pieces snap cleanly into place",
                        checked = settings.hapticsEnabled,
                        onCheckedChange = onToggleHaptics,
                        testTag = "settings_haptics_switch",
                    )
                }
                item {
                    SettingSwitchRow(
                        icon = Icons.Rounded.RotateRight,
                        title = "Default Rotation Mode",
                        subtitle = "Start puzzles with rotated pieces enabled",
                        checked = settings.rotationAllowed,
                        onCheckedChange = onToggleRotation,
                        testTag = "settings_rotation_switch",
                    )
                }
                item {
                    SettingSwitchRow(
                        icon = Icons.Rounded.GridOn,
                        title = "Ghost Guide Image",
                        subtitle = "Show faint photo silhouette underneath the board",
                        checked = settings.showGhostGuide,
                        onCheckedChange = onToggleGhost,
                        testTag = "settings_ghost_switch",
                    )
                }
                item {
                    NeonAnimatedCard(animateBorder = false) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text("Default Difficulty", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                PuzzleDifficulty.entries.forEach { diff ->
                                    val sel = diff == settings.defaultDifficulty
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (sel) NeonCyan.copy(alpha = 0.25f) else DeepVoid)
                                            .border(
                                                1.dp,
                                                if (sel) NeonCyan else SurfaceBorderDim,
                                                RoundedCornerShape(10.dp),
                                            )
                                            .clickable { onSelectDefaultDifficulty(diff) }
                                            .padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "${diff.pieceCount}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (sel) NeonCyan else TextSecondary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                item {
                    NeonAnimatedCard(accentStart = EmeraldGlow, accentEnd = NeonCyan, animateBorder = false) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = EmeraldGlow, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Zero Permissions • 100% Offline", style = MaterialTheme.typography.titleMedium, color = EmeraldGlow)
                                Text(
                                    "No Internet, Storage, Camera, Location, Ads, or Tracking SDKs.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                )
                            }
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        NeonGlowButton(
                            text = "ABOUT GAME",
                            isSecondary = true,
                            onClick = onOpenAbout,
                            modifier = Modifier.weight(1f),
                            testTag = "settings_about_button",
                        )
                        NeonGlowButton(
                            text = "RESET DATA",
                            icon = Icons.Rounded.DeleteForever,
                            isSecondary = true,
                            onClick = { confirmReset = true },
                            modifier = Modifier.weight(1f),
                            testTag = "settings_reset_button",
                        )
                    }
                }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = MidnightCard,
            title = { Text("Reset all progress?", color = TextPrimary) },
            text = {
                Text(
                    "This clears all saved games, stars, best times, daily completions, and unlocked achievements on this device.",
                    color = TextSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmReset = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = CoralAlert),
                ) {
                    Text("RESET")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) {
                    Text("CANCEL", color = NeonCyan)
                }
            },
        )
    }
}

/**
 * Screen 15: About Screen
 */
@Composable
fun AboutScreen(onBack: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 680.dp)) {
            NeonTopBar(title = "About", subtitle = "Searx Puzzle Game", onBack = onBack)

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    NeonAnimatedCard(borderWidth = 2.dp) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_searx_emblem),
                                contentDescription = "Searx Puzzle Emblem",
                                modifier = Modifier.size(84.dp).clip(RoundedCornerShape(22.dp)),
                            )
                            Text("SEARX PUZZLE GAME", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                            Text("Version 1.0.0 • Offline Edition", style = MaterialTheme.typography.labelMedium, color = NeonCyan)
                        }
                    }
                }
                item {
                    NeonAnimatedCard(animateBorder = false) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("Bundled Offline Library", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                            Text(
                                "This build packages ${PuzzleCatalog.allPuzzles.size} original, high-resolution photorealistic jigsaw pictures (${PuzzleCatalog.byCategory(PuzzleCategory.ANIMALS).size} Animals + ${PuzzleCatalog.byCategory(PuzzleCategory.HUMANS).size} Humans) compressed as WebP inside the app.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                            )
                            Text(
                                "Every picture supports all 5 true interlocking jigsaw cuts: Easy (12), Normal (24), Medium (48), Hard (96), and Expert (200 pieces).",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                            )
                        }
                    }
                }
                item {
                    NeonAnimatedCard(animateBorder = false, accentStart = EmeraldGlow, accentEnd = NeonCyan) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text("Strict Privacy & Zero Permissions", style = MaterialTheme.typography.titleMedium, color = EmeraldGlow)
                            Text(
                                "• Zero Android runtime or install-time permissions\n• No INTERNET access — works 100% offline\n• No ads, no analytics, no accounts, no tracking\n• Progress saves strictly inside app-private storage",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBadge(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleLarge, color = color)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}

@Composable
private fun CategoryProgressBar(label: String, done: Int, total: Int, color: Color) {
    val frac = if (total == 0) 0f else done.toFloat() / total.toFloat()
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Text("$done / $total", style = MaterialTheme.typography.labelSmall, color = color)
        }
        LinearProgressIndicator(
            progress = { frac },
            modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
            color = color,
            trackColor = DeepVoid,
        )
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    NeonAnimatedCard(
        animateBorder = false,
        onClick = { onCheckedChange(!checked) },
        testTag = testTag,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = NeonCyan)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = ObsidianBlack,
                    checkedTrackColor = NeonCyan,
                ),
            )
        }
    }
}

private fun achievementIcon(name: String): ImageVector = when (name) {
    "star" -> Icons.Rounded.Star
    "pets" -> Icons.Rounded.Pets
    "groups" -> Icons.Rounded.Groups
    "workspace_premium" -> Icons.Rounded.WorkspacePremium
    "bolt" -> Icons.Rounded.Bolt
    "extension" -> Icons.Rounded.Extension
    "military_tech" -> Icons.Rounded.MilitaryTech
    "emoji_events" -> Icons.Rounded.EmojiEvents
    "rotate_right" -> Icons.Rounded.RotateRight
    "calendar_today" -> Icons.Rounded.CalendarToday
    "auto_awesome" -> Icons.Rounded.AutoAwesome
    else -> Icons.Rounded.Star
}
