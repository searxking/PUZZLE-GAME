package com.example.ui.screens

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.PuzzleCatalog
import com.example.data.local.PuzzleProgressEntity
import com.example.data.local.PuzzleRepository
import com.example.data.local.SavedSessionEntity
import com.example.data.model.GameMode
import com.example.data.model.PuzzleCategory
import com.example.data.model.PuzzleDifficulty
import com.example.data.model.PuzzleItem
import com.example.ui.components.NeonAnimatedCard
import com.example.ui.components.NeonGlowButton
import com.example.ui.components.NeonTopBar
import com.example.ui.components.PuzzlePhotoImage
import com.example.ui.components.StarRow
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

/**
 * Screens 3 & 4: Animals Category & Humans Category
 */
@Composable
fun CategoryScreen(
    category: PuzzleCategory,
    progressList: List<PuzzleProgressEntity>,
    onBack: () -> Unit,
    onOpenSubcategories: () -> Unit,
    onBrowseAllPictures: () -> Unit,
    onSelectPuzzle: (PuzzleItem) -> Unit,
) {
    val puzzles = remember(category) { PuzzleCatalog.byCategory(category) }
    val subcategories = remember(category) { PuzzleCatalog.subcategoriesFor(category) }
    val accentStart = if (category == PuzzleCategory.ANIMALS) NeonPurple else NeonMagenta
    val completedSet = progressList.filter { it.completed }.map { it.puzzleId }.toSet()
    val solvedCount = puzzles.count { it.id in completedSet }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 720.dp)) {
            NeonTopBar(
                title = "${category.displayName} Gallery",
                subtitle = "$solvedCount of ${puzzles.size} offline photos solved",
                onBack = onBack,
            )

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    val hero = puzzles.first()
                    NeonAnimatedCard(
                        accentStart = accentStart,
                        accentEnd = NeonCyan,
                        borderWidth = 2.dp,
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().height(185.dp)) {
                            PuzzlePhotoImage(
                                drawableRes = hero.drawableRes,
                                contentDescription = hero.title,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(ObsidianBlack.copy(alpha = 0.2f), ObsidianBlack.copy(alpha = 0.88f)),
                                        ),
                                    ),
                            )
                            Column(
                                modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = category.displayName.uppercase(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = TextPrimary,
                                )
                                Text(
                                    text = "${subcategories.size} curated collections • Play offline anytime",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NeonCyan,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    NeonGlowButton(
                                        text = "ALL PHOTOS",
                                        icon = Icons.Rounded.GridView,
                                        onClick = onBrowseAllPictures,
                                        testTag = "browse_all_pictures_button",
                                    )
                                    NeonGlowButton(
                                        text = "COLLECTIONS",
                                        isSecondary = true,
                                        onClick = onOpenSubcategories,
                                        testTag = "open_subcategories_button",
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "FEATURED ${category.displayName.uppercase()}",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                    )
                }

                items(puzzles) { puzzle ->
                    val maxStars = progressList.filter { it.puzzleId == puzzle.id }.maxOfOrNull { it.stars } ?: 0
                    val done = puzzle.id in completedSet
                    NeonAnimatedCard(
                        animateBorder = puzzle.isFeatured,
                        accentStart = accentStart,
                        accentEnd = NeonCyan,
                        onClick = { onSelectPuzzle(puzzle) },
                        testTag = "puzzle_row_${puzzle.id}",
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PuzzlePhotoImage(
                                drawableRes = puzzle.drawableRes,
                                contentDescription = puzzle.title,
                                modifier = Modifier
                                    .size(width = 96.dp, height = 72.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = puzzle.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = puzzle.subcategory,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NeonCyan,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                if (done) {
                                    StarRow(stars = maxStars, starSize = 15.dp)
                                } else {
                                    Text(
                                        text = "12 – 200 pieces",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted,
                                    )
                                }
                            }
                            if (done) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Completed",
                                    tint = EmeraldGlow,
                                    modifier = Modifier.size(24.dp),
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Play",
                                    tint = accentStart,
                                    modifier = Modifier.size(26.dp),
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
 * Screen 5: Subcategory Screen
 */
@Composable
fun SubcategoryScreen(
    category: PuzzleCategory,
    onBack: () -> Unit,
    onSelectSubcategory: (String) -> Unit,
) {
    val subcategories = remember(category) { PuzzleCatalog.subcategoriesFor(category) }
    val accent = if (category == PuzzleCategory.ANIMALS) NeonPurple else NeonMagenta

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 720.dp)) {
            NeonTopBar(
                title = "${category.displayName} Themes",
                subtitle = "${subcategories.size} subcategories",
                onBack = onBack,
            )

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(subcategories) { sub ->
                    val itemsInSub = PuzzleCatalog.byCategoryAndSubcategory(category, sub)
                    val cover = itemsInSub.first()
                    NeonAnimatedCard(
                        modifier = Modifier.aspectRatio(1.05f),
                        accentStart = accent,
                        accentEnd = NeonCyan,
                        onClick = { onSelectSubcategory(sub) },
                        testTag = "subcategory_card_${sub.lowercase().replace(' ', '_')}",
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            PuzzlePhotoImage(
                                drawableRes = cover.drawableRes,
                                contentDescription = sub,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.88f)),
                                        ),
                                    ),
                            )
                            Column(
                                modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
                            ) {
                                Text(
                                    text = sub,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 2,
                                )
                                Text(
                                    text = "${itemsInSub.size} photo${if (itemsInSub.size > 1) "s" else ""}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonCyan,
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
 * Screen 6: Picture Selection Screen
 */
@Composable
fun PictureSelectionScreen(
    category: PuzzleCategory,
    initialSubcategory: String,
    progressList: List<PuzzleProgressEntity>,
    savedSessions: List<SavedSessionEntity>,
    onBack: () -> Unit,
    onSelectPuzzle: (PuzzleItem) -> Unit,
) {
    var selectedSub by remember(initialSubcategory) { mutableStateOf(initialSubcategory) }
    val allSubs = remember(category) { listOf("All") + PuzzleCatalog.subcategoriesFor(category) }
    val items = remember(category, selectedSub) {
        PuzzleCatalog.byCategoryAndSubcategory(category, selectedSub)
    }
    val completedSet = progressList.filter { it.completed }.map { it.puzzleId }.toSet()
    val savedSet = savedSessions.map { it.puzzleId }.toSet()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 760.dp)) {
            NeonTopBar(
                title = "${category.displayName} Pictures",
                subtitle = "${items.size} high-resolution offline photos",
                onBack = onBack,
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(allSubs) { sub ->
                    val selected = sub == selectedSub
                    FilterChip(
                        selected = selected,
                        onClick = { selectedSub = sub },
                        label = { Text(sub) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonPurple.copy(alpha = 0.35f),
                            selectedLabelColor = TextPrimary,
                            containerColor = MidnightCard,
                            labelColor = TextSecondary,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = SurfaceBorderDim,
                            selectedBorderColor = NeonCyan,
                        ),
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 156.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(items, key = { it.id }) { puzzle ->
                    val maxStars = progressList.filter { it.puzzleId == puzzle.id }.maxOfOrNull { it.stars } ?: 0
                    val isDone = puzzle.id in completedSet
                    val hasSaved = puzzle.id in savedSet
                    NeonAnimatedCard(
                        animateBorder = hasSaved,
                        accentStart = if (hasSaved) NeonCyan else NeonPurple,
                        accentEnd = if (isDone) EmeraldGlow else NeonCyan,
                        onClick = { onSelectPuzzle(puzzle) },
                        testTag = "picture_card_${puzzle.id}",
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(4f / 3f),
                            ) {
                                PuzzlePhotoImage(
                                    drawableRes = puzzle.drawableRes,
                                    contentDescription = puzzle.title,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                if (hasSaved) {
                                    Text(
                                        text = "SAVED",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ObsidianBlack,
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(8.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(NeonCyan)
                                            .padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                                if (isDone) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(8.dp)
                                            .clip(CircleShape)
                                            .background(ObsidianBlack.copy(alpha = 0.72f))
                                            .padding(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Solved",
                                            tint = EmeraldGlow,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = puzzle.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = puzzle.subcategory,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (isDone) {
                                        StarRow(stars = maxStars, starSize = 13.dp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Screen 7: Difficulty & Game Mode Selection Screen
 */
@Composable
fun DifficultySelectionScreen(
    puzzle: PuzzleItem,
    initialMode: GameMode,
    defaultDifficulty: PuzzleDifficulty,
    defaultRotation: Boolean,
    progressList: List<PuzzleProgressEntity>,
    savedSessions: List<SavedSessionEntity>,
    onBack: () -> Unit,
    onStartGame: (difficulty: PuzzleDifficulty, mode: GameMode, rotationEnabled: Boolean, resumeSaved: Boolean) -> Unit,
) {
    var selectedDifficulty by remember { mutableStateOf(defaultDifficulty) }
    var selectedMode by remember { mutableStateOf(initialMode) }
    var rotationEnabled by remember { mutableStateOf(defaultRotation) }
    val effectiveRotation = selectedMode.forceRotation || rotationEnabled

    val matchingSaved = savedSessions.firstOrNull {
        it.sessionKey == PuzzleRepository.sessionKey(puzzle.id, selectedDifficulty)
    }
    val matchingProgress = progressList.firstOrNull {
        it.key == PuzzleRepository.sessionKey(puzzle.id, selectedDifficulty)
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 680.dp)) {
            NeonTopBar(
                title = "Setup Puzzle",
                subtitle = "${puzzle.category.displayName} • ${puzzle.subcategory}",
                onBack = onBack,
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Reference Photo Preview
                item {
                    NeonAnimatedCard(borderWidth = 2.dp) {
                        Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 10f)) {
                            PuzzlePhotoImage(
                                drawableRes = puzzle.drawableRes,
                                contentDescription = puzzle.title,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.85f)),
                                        ),
                                    ),
                            )
                            Column(
                                modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
                            ) {
                                Text(
                                    text = puzzle.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = TextPrimary,
                                )
                                Text(
                                    text = puzzle.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    maxLines = 2,
                                )
                                if (matchingProgress?.completed == true) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        StarRow(stars = matchingProgress.stars, starSize = 16.dp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Best: ${matchingProgress.bestScore} pts",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = StarGold,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Difficulty Cards
                item {
                    Text(
                        text = "DIFFICULTY & PIECE COUNT",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(PuzzleDifficulty.entries) { diff ->
                            val isSelected = diff == selectedDifficulty
                            NeonAnimatedCard(
                                animateBorder = isSelected,
                                accentStart = if (isSelected) NeonCyan else SurfaceBorderDim,
                                accentEnd = if (isSelected) NeonPurple else SurfaceBorderDim,
                                borderWidth = if (isSelected) 2.2.dp else 1.dp,
                                onClick = { selectedDifficulty = diff },
                                modifier = Modifier.width(108.dp),
                                testTag = "diff_card_${diff.id}",
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = "${diff.pieceCount}",
                                        style = MaterialTheme.typography.displayMedium,
                                        color = if (isSelected) NeonCyan else TextPrimary,
                                    )
                                    Text(
                                        text = "PIECES",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted,
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = diff.label,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (isSelected) TextPrimary else TextSecondary,
                                    )
                                    Text(
                                        text = "${diff.cols}×${diff.rows}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonPurple,
                                    )
                                }
                            }
                        }
                    }
                }

                // Game Mode Cards
                item {
                    Text(
                        text = "GAME MODE",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        GameMode.entries.forEach { mode ->
                            val selected = mode == selectedMode
                            NeonAnimatedCard(
                                animateBorder = selected,
                                accentStart = if (selected) NeonPurple else SurfaceBorderDim,
                                accentEnd = if (selected) NeonCyan else SurfaceBorderDim,
                                onClick = { selectedMode = mode },
                                testTag = "mode_card_${mode.id}",
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = if (selected) NeonCyan else TextMuted,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = mode.label,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (selected) TextPrimary else TextSecondary,
                                        )
                                        Text(
                                            text = mode.subtitle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextMuted,
                                        )
                                    }
                                    Text(
                                        text = "${mode.scoreMultiplier}×",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) StarGold else TextMuted,
                                    )
                                }
                            }
                        }
                    }
                }

                // Rotation toggle
                item {
                    NeonAnimatedCard(animateBorder = false) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !selectedMode.forceRotation) {
                                    rotationEnabled = !rotationEnabled
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RotateRight,
                                contentDescription = null,
                                tint = NeonCyan,
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Piece Rotation",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                )
                                Text(
                                    text = if (selectedMode.forceRotation) {
                                        "Locked ON in Challenge Mode"
                                    } else {
                                        "Tap pieces to rotate 90° before snapping"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                )
                            }
                            Switch(
                                checked = effectiveRotation,
                                onCheckedChange = { if (!selectedMode.forceRotation) rotationEnabled = it },
                                enabled = !selectedMode.forceRotation,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = ObsidianBlack,
                                    checkedTrackColor = NeonCyan,
                                ),
                            )
                        }
                    }
                }
            }

            // Bottom Action Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianBlack.copy(alpha = 0.92f))
                    .border(1.dp, SurfaceBorderDim, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (matchingSaved != null) {
                    NeonGlowButton(
                        text = "RESUME SAVED (${selectedDifficulty.label.uppercase()})",
                        icon = Icons.Rounded.Restore,
                        onClick = {
                            onStartGame(
                                selectedDifficulty,
                                GameMode.fromId(matchingSaved.modeId),
                                matchingSaved.rotationEnabled,
                                true,
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "resume_saved_puzzle_button",
                    )
                    NeonGlowButton(
                        text = "START FRESH (${selectedDifficulty.pieceCount} PIECES)",
                        isSecondary = true,
                        onClick = {
                            onStartGame(selectedDifficulty, selectedMode, effectiveRotation, false)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "start_fresh_puzzle_button",
                    )
                } else {
                    NeonGlowButton(
                        text = "START PUZZLE (${selectedDifficulty.pieceCount} PIECES)",
                        icon = Icons.Rounded.PlayArrow,
                        onClick = {
                            onStartGame(selectedDifficulty, selectedMode, effectiveRotation, false)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "start_puzzle_button",
                    )
                }
            }
        }
    }
}
