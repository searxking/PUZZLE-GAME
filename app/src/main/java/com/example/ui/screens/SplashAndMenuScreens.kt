package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PuzzleCatalog
import com.example.data.local.DailyCompletionEntity
import com.example.data.local.PuzzleProgressEntity
import com.example.data.local.SavedSessionEntity
import com.example.data.model.PuzzleCategory
import com.example.data.model.PuzzleDifficulty
import com.example.ui.components.NeonAnimatedCard
import com.example.ui.components.NeonArenaBackground
import com.example.ui.components.NeonGlowButton
import com.example.ui.components.PuzzlePhotoImage
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.StarGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onFinished: () -> Unit,
) {
    val inf = rememberInfiniteTransition(label = "splash_pulse")
    val pulse by inf.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )

    LaunchedEffect(Unit) {
        delay(1400L)
        onFinished()
    }

    NeonArenaBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .scale(pulse)
                    .size(136.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .border(
                        width = 2.dp,
                        brush = Brush.linearGradient(listOf(NeonPurple, NeonCyan)),
                        shape = RoundedCornerShape(32.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_searx_emblem),
                    contentDescription = "Searx Puzzle Emblem",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = "SEARX",
                style = MaterialTheme.typography.displayLarge.copy(letterSpacing = 6.sp),
                color = TextPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "PUZZLE GAME",
                style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 4.sp),
                color = NeonCyan,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Offline Photo Jigsaw • Zero Permissions",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(36.dp))
            LinearProgressIndicator(
                modifier = Modifier
                    .width(180.dp)
                    .height(4.dp)
                    .clip(CircleShape),
                color = NeonCyan,
                trackColor = MidnightCard,
            )
        }
    }
}

@Composable
fun MainMenuScreen(
    progressList: List<PuzzleProgressEntity>,
    savedSessions: List<SavedSessionEntity>,
    dailyCompletions: List<DailyCompletionEntity>,
    unlockedCount: Int,
    onPlayGame: () -> Unit,
    onResumeLatest: () -> Unit,
    onOpenAnimals: () -> Unit,
    onOpenHumans: () -> Unit,
    onOpenDaily: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    val completedIds = progressList.filter { it.completed }.map { it.puzzleId }.toSet()
    val totalStars = progressList.sumOf { it.stars }
    val animalCount = PuzzleCatalog.byCategory(PuzzleCategory.ANIMALS).size
    val humanCount = PuzzleCatalog.byCategory(PuzzleCategory.HUMANS).size
    val animalsDone = completedIds.count { PuzzleCatalog.byId(it)?.category == PuzzleCategory.ANIMALS }
    val humansDone = completedIds.count { PuzzleCatalog.byId(it)?.category == PuzzleCategory.HUMANS }
    val dailyPuzzle = PuzzleCatalog.getDailyPuzzle()
    val todayKey = PuzzleCatalog.getTodayDateKey()
    val isDailyDone = dailyCompletions.any { it.dateKey == todayKey }
    val latestSession = savedSessions.firstOrNull()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header Branding
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_searx_emblem),
                        contentDescription = "Searx Puzzle Logo",
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.5.dp, NeonPurple.copy(alpha = 0.7f), RoundedCornerShape(14.dp)),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SEARX PUZZLE",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = EmeraldGlow,
                                modifier = Modifier.size(13.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "100% Offline • $totalStars Stars Earned",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenAbout,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MidnightCard)
                            .border(1.dp, NeonCyan.copy(alpha = 0.4f), CircleShape)
                            .testTag("menu_about_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = "About",
                            tint = NeonCyan,
                        )
                    }
                }
            }

            // Hero Play / Resume Card
            item {
                NeonAnimatedCard(
                    accentStart = NeonPurple,
                    accentEnd = NeonCyan,
                    borderWidth = 2.dp,
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        PuzzlePhotoImage(
                            drawableRes = dailyPuzzle.drawableRes,
                            contentDescription = dailyPuzzle.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            ObsidianBlack.copy(alpha = 0.25f),
                                            ObsidianBlack.copy(alpha = 0.90f),
                                        ),
                                    ),
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "PHOTO JIGSAW ARENA",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NeonCyan,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ObsidianBlack.copy(alpha = 0.65f))
                                        .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                                Text(
                                    text = "${completedIds.size}/${PuzzleCatalog.allPuzzles.size} Solved",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = StarGold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ObsidianBlack.copy(alpha = 0.65f))
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(22.dp))
                            Text(
                                text = "Snap realistic interlocking pieces together.",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                NeonGlowButton(
                                    text = "PLAY GAME",
                                    icon = Icons.Rounded.PlayArrow,
                                    onClick = onPlayGame,
                                    modifier = Modifier.weight(1f),
                                    testTag = "play_game_button",
                                )
                                if (latestSession != null) {
                                    NeonGlowButton(
                                        text = "RESUME",
                                        icon = Icons.Rounded.Restore,
                                        isSecondary = true,
                                        onClick = onResumeLatest,
                                        modifier = Modifier.weight(0.75f),
                                        testTag = "resume_game_button",
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Major Categories Section
            item {
                Text(
                    text = "IMAGE CATEGORIES",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CategoryHeroCard(
                        title = "ANIMALS",
                        subtitle = "$animalsDone/$animalCount solved",
                        icon = Icons.Rounded.Pets,
                        drawableRes = R.drawable.pz_lion,
                        accentStart = NeonPurple,
                        accentEnd = NeonCyan,
                        onClick = onOpenAnimals,
                        modifier = Modifier.weight(1f),
                        testTag = "category_animals_card",
                    )
                    CategoryHeroCard(
                        title = "HUMANS",
                        subtitle = "$humansDone/$humanCount solved",
                        icon = Icons.Rounded.Groups,
                        drawableRes = R.drawable.pz_traditional,
                        accentStart = NeonMagenta,
                        accentEnd = NeonCyan,
                        onClick = onOpenHumans,
                        modifier = Modifier.weight(1f),
                        testTag = "category_humans_card",
                    )
                }
            }

            // Daily Puzzle Banner
            item {
                NeonAnimatedCard(
                    onClick = onOpenDaily,
                    accentStart = StarGold,
                    accentEnd = NeonPurple,
                    testTag = "daily_puzzle_card",
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PuzzlePhotoImage(
                            drawableRes = dailyPuzzle.drawableRes,
                            contentDescription = dailyPuzzle.title,
                            modifier = Modifier
                                .size(78.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, StarGold.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarToday,
                                    contentDescription = null,
                                    tint = StarGold,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isDailyDone) "DAILY COMPLETE" else "DAILY PUZZLE",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isDailyDone) EmeraldGlow else StarGold,
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = dailyPuzzle.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${dailyPuzzle.category.displayName} • ${dailyPuzzle.subcategory}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = StarGold,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
            }

            // Quick Menu Grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    QuickMenuTile(
                        label = "My Progress",
                        value = "${completedIds.size}/${PuzzleCatalog.allPuzzles.size}",
                        icon = Icons.Rounded.Insights,
                        accent = NeonCyan,
                        onClick = onOpenProgress,
                        modifier = Modifier.weight(1f),
                        testTag = "menu_progress_button",
                    )
                    QuickMenuTile(
                        label = "Achievements",
                        value = "$unlockedCount/${PuzzleCatalog.achievements.size}",
                        icon = Icons.Rounded.EmojiEvents,
                        accent = StarGold,
                        onClick = onOpenAchievements,
                        modifier = Modifier.weight(1f),
                        testTag = "menu_achievements_button",
                    )
                    QuickMenuTile(
                        label = "Settings",
                        value = "Audio & Board",
                        icon = Icons.Rounded.Settings,
                        accent = NeonPurple,
                        onClick = onOpenSettings,
                        modifier = Modifier.weight(1f),
                        testTag = "menu_settings_button",
                    )
                }
            }

            // Difficulties Showcase strip
            item {
                NeonAnimatedCard(animateBorder = false, accentStart = NeonPurple, accentEnd = NeonCyan) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "5 REAL INTERLOCKING DIFFICULTIES",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            PuzzleDifficulty.entries.forEach { diff ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${diff.pieceCount}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TextPrimary,
                                    )
                                    Text(
                                        text = diff.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun CategoryHeroCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    drawableRes: Int,
    accentStart: Color,
    accentEnd: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String,
) {
    NeonAnimatedCard(
        modifier = modifier.aspectRatio(0.92f),
        onClick = onClick,
        accentStart = accentStart,
        accentEnd = accentEnd,
        testTag = testTag,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            PuzzlePhotoImage(
                drawableRes = drawableRes,
                contentDescription = title,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ObsidianBlack.copy(alpha = 0.12f),
                                ObsidianBlack.copy(alpha = 0.90f),
                            ),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accentStart.copy(alpha = 0.25f))
                        .border(1.dp, accentEnd.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentEnd,
                )
            }
        }
    }
}

@Composable
private fun QuickMenuTile(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String,
) {
    NeonAnimatedCard(
        modifier = modifier,
        animateBorder = false,
        accentStart = accent,
        accentEnd = NeonPurple,
        onClick = onClick,
        testTag = testTag,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
