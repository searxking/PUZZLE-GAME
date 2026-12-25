package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FilterNone
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.audio.SoundEngine
import com.example.data.local.SavedSessionEntity
import com.example.data.model.AppSettings
import com.example.data.model.GameMode
import com.example.data.model.PieceState
import com.example.data.model.PuzzleDifficulty
import com.example.data.model.PuzzleItem
import com.example.engine.JigsawEngine
import com.example.engine.JigsawSlicer
import com.example.ui.components.NeonAnimatedCard
import com.example.ui.components.NeonGlowButton
import com.example.ui.components.PuzzlePhotoImage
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/**
 * Screens 8, 9, and 10:
 *  - Active Jigsaw Gameplay Screen (real interlocking dragged photo pieces, zoom/pan, edge sort, reference preview)
 *  - Pause Modal Overlay
 *  - Hint Modal Overlay
 *  - Timed-Out Retry Overlay
 */
@Composable
fun GameplayScreen(
    puzzle: PuzzleItem,
    difficulty: PuzzleDifficulty,
    initialMode: GameMode,
    rotationEnabled: Boolean,
    resumeSaved: Boolean,
    settings: AppSettings,
    soundEngine: SoundEngine,
    loadSavedSession: suspend () -> SavedSessionEntity?,
    onSaveSession: (
        mode: GameMode,
        elapsedSeconds: Int,
        remainingSeconds: Int,
        hintsUsed: Int,
        movesCount: Int,
        pieces: List<PieceState>,
    ) -> Unit,
    onRestartClear: () -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onComplete: (
        mode: GameMode,
        elapsedSeconds: Int,
        hintsUsed: Int,
        movesCount: Int,
    ) -> Unit,
    onExitToMenu: () -> Unit,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val density = LocalDensity.current

    var activeMode by remember(initialMode) { mutableStateOf(initialMode) }
    var isLoading by remember { mutableStateOf(true) }
    var sliced by remember { mutableStateOf<JigsawSlicer.SlicedPuzzle?>(null) }
    var sourceBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var pieces by remember { mutableStateOf<List<PieceState>>(emptyList()) }

    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var remainingSeconds by remember { mutableIntStateOf(difficulty.timedLimitSeconds) }
    var hintsUsed by remember { mutableIntStateOf(0) }
    var movesCount by remember { mutableIntStateOf(0) }
    var isPaused by remember { mutableStateOf(false) }
    var showHintDialog by remember { mutableStateOf(false) }
    var showReferenceOverlay by remember { mutableStateOf(false) }
    var showMiniRef by remember { mutableStateOf(true) }
    var isTimedOut by remember { mutableStateOf(false) }
    var edgesOnly by remember { mutableStateOf(false) }

    var selectedPieceId by remember { mutableStateOf<Int?>(null) }
    var activeHintPieceId by remember { mutableStateOf<Int?>(null) }
    var lastSnapPieceId by remember { mutableStateOf<Int?>(null) }
    var lastSnapTimestamp by remember { mutableStateOf(0L) }

    // Zoom & pan for the board viewport
    var zoom by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    // Drag-and-drop overlay tracking (root-window coordinates)
    var draggingPieceId by remember { mutableStateOf<Int?>(null) }
    var dragPointerRoot by remember { mutableStateOf(Offset.Zero) }
    var rootCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var boardContainerCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

    val seed = remember(puzzle.id, difficulty.id) {
        (puzzle.id.hashCode() * 31 + difficulty.pieceCount * 17) and 0x7FFFFFFF
    }

    // Load & slice real photo bitmap asynchronously
    suspend fun initializePuzzle(loadSaved: Boolean) {
        isLoading = true
        val saved = if (loadSaved) loadSavedSession() else null
        val (loadedSrc, loadedSlice) = withContext(Dispatchers.Default) {
            val opts = BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.ARGB_8888 }
            val raw = BitmapFactory.decodeResource(context.resources, puzzle.drawableRes, opts)
            // Target resolution balanced between crispness and memory for 12..200 pieces
            val targetW = when (difficulty) {
                PuzzleDifficulty.EXPERT -> 960
                PuzzleDifficulty.HARD -> 840
                else -> 760
            }
            val targetH = (targetW * (raw.height.toFloat() / raw.width.toFloat())).roundToInt()
            val scaled = if (raw.width != targetW) {
                Bitmap.createScaledBitmap(raw, targetW, targetH, true).also {
                    if (it !== raw) raw.recycle()
                }
            } else {
                raw
            }
            val sliceResult = JigsawSlicer.slice(scaled, difficulty.rows, difficulty.cols, seed)
            scaled to sliceResult
        }

        // Recycle previous bitmaps if restarting
        sliced?.recycle()
        sourceBitmap?.let { if (!it.isRecycled && it !== loadedSrc) it.recycle() }

        sourceBitmap = loadedSrc
        sliced = loadedSlice

        if (saved != null) {
            activeMode = GameMode.fromId(saved.modeId)
            elapsedSeconds = saved.elapsedSeconds
            remainingSeconds = saved.remainingSeconds
            hintsUsed = saved.hintsUsed
            movesCount = saved.movesCount
            pieces = JigsawEngine.deserializePieces(saved.piecesJson)
        } else {
            elapsedSeconds = 0
            remainingSeconds = difficulty.timedLimitSeconds
            hintsUsed = 0
            movesCount = 0
            pieces = JigsawEngine.createInitialPieces(difficulty, rotationEnabled, seed)
        }
        selectedPieceId = pieces.firstOrNull { !it.isPlaced }?.id
        activeHintPieceId = null
        isTimedOut = false
        isPaused = false
        zoom = 1f
        panOffset = Offset.Zero
        isLoading = false
    }

    var restartCounter by remember { mutableIntStateOf(0) }
    LaunchedEffect(puzzle.id, difficulty.id, restartCounter) {
        initializePuzzle(loadSaved = resumeSaved && restartCounter == 0)
    }

    DisposableEffect(Unit) {
        onDispose {
            sliced?.recycle()
            sourceBitmap?.let { if (!it.isRecycled) it.recycle() }
        }
    }

    // Auto-save whenever app goes to background
    DisposableEffect(lifecycleOwner, pieces, elapsedSeconds, remainingSeconds, hintsUsed, movesCount) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE && !isLoading && pieces.isNotEmpty() && !JigsawEngine.isComplete(pieces)) {
                onSaveSession(activeMode, elapsedSeconds, remainingSeconds, hintsUsed, movesCount, pieces)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Game timer tick
    LaunchedEffect(isLoading, isPaused, isTimedOut, showHintDialog) {
        while (!isLoading && !isPaused && !isTimedOut && !showHintDialog && pieces.isNotEmpty() && !JigsawEngine.isComplete(pieces)) {
            delay(1000L)
            elapsedSeconds++
            if (activeMode.usesCountdown) {
                remainingSeconds = (remainingSeconds - 1).coerceAtLeast(0)
                if (remainingSeconds == 0) {
                    isTimedOut = true
                    soundEngine.playError()
                }
            }
            // Periodic auto-save every 8 seconds
            if (elapsedSeconds % 8 == 0) {
                onSaveSession(activeMode, elapsedSeconds, remainingSeconds, hintsUsed, movesCount, pieces)
            }
        }
    }

    fun persistAndExit() {
        if (!isLoading && pieces.isNotEmpty() && !JigsawEngine.isComplete(pieces)) {
            onSaveSession(activeMode, elapsedSeconds, remainingSeconds, hintsUsed, movesCount, pieces)
        }
        onExitToMenu()
    }

    BackHandler {
        when {
            showHintDialog -> showHintDialog = false
            showReferenceOverlay -> showReferenceOverlay = false
            isPaused -> isPaused = false
            else -> isPaused = true
        }
    }

    fun snapPieceById(pieceId: Int) {
        val updated = pieces.map { p ->
            if (p.id == pieceId) p.copy(isPlaced = true, rotationDeg = 0) else p
        }
        pieces = updated
        movesCount++
        lastSnapPieceId = pieceId
        lastSnapTimestamp = System.currentTimeMillis()
        if (activeHintPieceId == pieceId) activeHintPieceId = null
        soundEngine.playSnap()
        if (settings.hapticsEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        selectedPieceId = updated.firstOrNull { !it.isPlaced && (!edgesOnly || it.isEdge) }?.id
            ?: updated.firstOrNull { !it.isPlaced }?.id

        onSaveSession(activeMode, elapsedSeconds, remainingSeconds, hintsUsed, movesCount, updated)
        if (JigsawEngine.isComplete(updated)) {
            onComplete(activeMode, elapsedSeconds, hintsUsed, movesCount)
        }
    }

    fun rotatePiece(pieceId: Int) {
        if (!rotationEnabled) return
        pieces = pieces.map { p ->
            if (p.id == pieceId && !p.isPlaced) {
                p.copy(rotationDeg = JigsawEngine.rotateClockwise(p.rotationDeg))
            } else {
                p
            }
        }
        soundEngine.playRotate()
        if (settings.hapticsEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    // Computes inner photo rect inside the board container considering zoom & pan
    fun computeBoardRect(containerW: Float, containerH: Float, srcW: Float, srcH: Float): Pair<Offset, Size> {
        val pad = 16f
        val availW = (containerW - pad * 2f).coerceAtLeast(10f)
        val availH = (containerH - pad * 2f).coerceAtLeast(10f)
        val imgAspect = srcW / srcH
        val boxAspect = availW / availH
        val baseW: Float
        val baseH: Float
        if (boxAspect > imgAspect) {
            baseH = availH
            baseW = baseH * imgAspect
        } else {
            baseW = availW
            baseH = baseW / imgAspect
        }
        val drawnW = baseW * zoom
        val drawnH = baseH * zoom
        val left = (containerW - drawnW) * 0.5f + panOffset.x
        val top = (containerH - drawnH) * 0.5f + panOffset.y
        return Offset(left, top) to Size(drawnW, drawnH)
    }

    fun handleDropAtRoot(pieceId: Int, pointerRoot: Offset) {
        val coords = boardContainerCoords ?: return
        val bounds = coords.boundsInRoot()
        if (!bounds.contains(pointerRoot)) {
            // Dropped outside the board — keep selected in tray
            selectedPieceId = pieceId
            return
        }
        val localX = pointerRoot.x - bounds.left
        val localY = pointerRoot.y - bounds.top
        val src = sourceBitmap ?: return
        val (origin, bSize) = computeBoardRect(bounds.width, bounds.height, src.width.toFloat(), src.height.toFloat())
        val piece = pieces.firstOrNull { it.id == pieceId } ?: return
        movesCount++
        val snapped = JigsawEngine.shouldSnap(
            piece = piece,
            dragCenterX = localX,
            dragCenterY = localY,
            boardLeft = origin.x,
            boardTop = origin.y,
            boardWidth = bSize.width,
            boardHeight = bSize.height,
            difficulty = difficulty,
            rotationEnabled = rotationEnabled,
        )
        if (snapped) {
            snapPieceById(pieceId)
        } else {
            selectedPieceId = pieceId
            soundEngine.playError()
        }
    }

    val placedCount = pieces.count { it.isPlaced }
    val totalCount = pieces.size.coerceAtLeast(difficulty.pieceCount)
    val progressFrac = placedCount.toFloat() / totalCount.toFloat()
    val hintsRemaining = if (activeMode.unlimitedHints) 999 else (activeMode.maxHints - hintsUsed).coerceAtLeast(0)

    val trayPieces = remember(pieces, edgesOnly) {
        val unplaced = pieces.filter { !it.isPlaced }
        val filtered = if (edgesOnly) unplaced.filter { it.isEdge } else unplaced
        if (edgesOnly) filtered else JigsawEngine.sortEdgesFirst(unplaced)
    }

    // Pulse animation for active hint target slot
    val inf = rememberInfiniteTransition(label = "hint_pulse")
    val hintAlpha by inf.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(tween(650, easing = LinearEasing), RepeatMode.Reverse),
        label = "hint_alpha",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { rootCoords = it },
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // === TOP HUD ===
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DeepVoid.copy(alpha = 0.94f))
                    .border(0.8.dp, SurfaceBorderDim)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = { isPaused = true },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MidnightCard)
                        .border(1.dp, NeonPurple.copy(alpha = 0.5f), CircleShape)
                        .testTag("gameplay_pause_button"),
                ) {
                    Icon(Icons.Rounded.Pause, contentDescription = "Pause", tint = TextPrimary)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "$placedCount/$totalCount",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonCyan,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = activeMode.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonPurple,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(ElevatedPlum)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { progressFrac },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(CircleShape),
                        color = NeonCyan,
                        trackColor = ElevatedPlum,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                if (activeMode.showTimer) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(MidnightCard)
                            .border(
                                1.dp,
                                if (activeMode.usesCountdown && remainingSeconds < 30) CoralAlert else SurfaceBorderDim,
                                RoundedCornerShape(10.dp),
                            )
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = "Timer",
                            tint = if (activeMode.usesCountdown && remainingSeconds < 30) CoralAlert else StarGold,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = JigsawEngine.formatDuration(
                                if (activeMode.usesCountdown) remainingSeconds else elapsedSeconds,
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (activeMode.usesCountdown && remainingSeconds < 30) CoralAlert else TextPrimary,
                        )
                    }
                }
                IconButton(
                    onClick = { onToggleSound(!settings.soundEnabled) },
                    modifier = Modifier.testTag("gameplay_sound_toggle"),
                ) {
                    Icon(
                        imageVector = if (settings.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                        contentDescription = if (settings.soundEnabled) "Mute" else "Unmute",
                        tint = if (settings.soundEnabled) NeonCyan else TextMuted,
                    )
                }
            }

            // === BOARD VIEWPORT ===
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(ObsidianBlack)
                    .onGloballyPositioned { boardContainerCoords = it }
                    .pointerInput(zoom, panOffset) {
                        detectTransformGestures { _, pan, gestureZoom, _ ->
                            val newZoom = (zoom * gestureZoom).coerceIn(1f, 3.2f)
                            zoom = newZoom
                            panOffset = if (newZoom <= 1.02f) {
                                Offset.Zero
                            } else {
                                Offset(
                                    (panOffset.x + pan.x).coerceIn(-600f * newZoom, 600f * newZoom),
                                    (panOffset.y + pan.y).coerceIn(-450f * newZoom, 450f * newZoom),
                                )
                            }
                        }
                    }
                    .pointerInput(pieces, selectedPieceId, zoom, panOffset, rotationEnabled) {
                        detectTapGestures { tapOffset ->
                            val pid = selectedPieceId ?: return@detectTapGestures
                            val src = sourceBitmap ?: return@detectTapGestures
                            val coords = boardContainerCoords ?: return@detectTapGestures
                            val (origin, bSize) = computeBoardRect(
                                coords.size.width.toFloat(),
                                coords.size.height.toFloat(),
                                src.width.toFloat(),
                                src.height.toFloat(),
                            )
                            val piece = pieces.firstOrNull { it.id == pid } ?: return@detectTapGestures
                            if (piece.isPlaced) return@detectTapGestures
                            if (rotationEnabled && JigsawEngine.normalizeRotation(piece.rotationDeg) != 0) {
                                rotatePiece(pid)
                                return@detectTapGestures
                            }
                            movesCount++
                            if (JigsawEngine.shouldSnap(
                                    piece = piece,
                                    dragCenterX = tapOffset.x,
                                    dragCenterY = tapOffset.y,
                                    boardLeft = origin.x,
                                    boardTop = origin.y,
                                    boardWidth = bSize.width,
                                    boardHeight = bSize.height,
                                    difficulty = difficulty,
                                    rotationEnabled = rotationEnabled,
                                )
                            ) {
                                snapPieceById(pid)
                            }
                        }
                    },
            ) {
                if (isLoading || sliced == null || sourceBitmap == null) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        CircularProgressIndicator(color = NeonCyan, strokeWidth = 3.dp)
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Cutting ${difficulty.pieceCount} interlocking pieces...",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary,
                        )
                    }
                } else {
                    val activeSlice = sliced!!
                    val activeSource = sourceBitmap!!
                    val sourceImageBitmap = remember(activeSource) { activeSource.asImageBitmap() }
                    val placedPieces = remember(pieces) { pieces.filter { it.isPlaced } }
                    val hintPiece = remember(pieces, activeHintPieceId) {
                        pieces.firstOrNull { it.id == activeHintPieceId && !it.isPlaced }
                    }
                    val snapGlowActive = System.currentTimeMillis() - lastSnapTimestamp < 650L

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val (origin, bSize) = computeBoardRect(
                            size.width,
                            size.height,
                            activeSource.width.toFloat(),
                            activeSource.height.toFloat(),
                        )
                        val cellW = bSize.width / difficulty.cols.toFloat()
                        val cellH = bSize.height / difficulty.rows.toFloat()

                        // Board recessed backdrop
                        drawRect(
                            color = DeepVoid,
                            topLeft = origin,
                            size = bSize,
                        )

                        // Optional ghost preview guide
                        if (settings.showGhostGuide) {
                            drawImage(
                                image = sourceImageBitmap,
                                dstOffset = IntOffset(origin.x.roundToInt(), origin.y.roundToInt()),
                                dstSize = IntSize(bSize.width.roundToInt(), bSize.height.roundToInt()),
                                alpha = 0.22f,
                                filterQuality = FilterQuality.Low,
                            )
                        }

                        // Subtle grid lines
                        val gridColor = NeonPurple.copy(alpha = 0.22f)
                        for (c in 1 until difficulty.cols) {
                            val gx = origin.x + c * cellW
                            drawLine(gridColor, Offset(gx, origin.y), Offset(gx, origin.y + bSize.height), strokeWidth = 1f)
                        }
                        for (r in 1 until difficulty.rows) {
                            val gy = origin.y + r * cellH
                            drawLine(gridColor, Offset(origin.x, gy), Offset(origin.x + bSize.width, gy), strokeWidth = 1f)
                        }

                        // Outer glowing board border
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(NeonPurple, NeonCyan),
                                start = origin,
                                end = Offset(origin.x + bSize.width, origin.y + bSize.height),
                            ),
                            topLeft = origin,
                            size = bSize,
                            style = Stroke(width = 3f),
                        )

                        // Draw snapped interlocking photo pieces seamlessly
                        val scaleX = bSize.width / activeSlice.boardWidth
                        val scaleY = bSize.height / activeSlice.boardHeight
                        val padDrawX = activeSlice.pad * scaleX
                        val padDrawY = activeSlice.pad * scaleY

                        for (p in placedPieces) {
                            val bmp = activeSlice.pieceBitmaps[p.id] ?: continue
                            val dstX = origin.x + p.col * cellW - padDrawX
                            val dstY = origin.y + p.row * cellH - padDrawY
                            val dstW = bmp.width * scaleX
                            val dstH = bmp.height * scaleY
                            drawImage(
                                image = bmp.asImageBitmap(),
                                dstOffset = IntOffset(dstX.roundToInt(), dstY.roundToInt()),
                                dstSize = IntSize(dstW.roundToInt().coerceAtLeast(1), dstH.roundToInt().coerceAtLeast(1)),
                                filterQuality = FilterQuality.Medium,
                            )
                            if (snapGlowActive && p.id == lastSnapPieceId) {
                                drawRect(
                                    color = NeonCyan.copy(alpha = 0.85f),
                                    topLeft = Offset(origin.x + p.col * cellW, origin.y + p.row * cellH),
                                    size = Size(cellW, cellH),
                                    style = Stroke(width = 4f),
                                )
                            }
                        }

                        // Draw pulsing hint target slot highlight
                        if (hintPiece != null) {
                            val hx = origin.x + hintPiece.col * cellW
                            val hy = origin.y + hintPiece.row * cellH
                            drawRect(
                                color = StarGold.copy(alpha = hintAlpha * 0.30f),
                                topLeft = Offset(hx, hy),
                                size = Size(cellW, cellH),
                            )
                            drawRect(
                                color = StarGold.copy(alpha = hintAlpha),
                                topLeft = Offset(hx, hy),
                                size = Size(cellW, cellH),
                                style = Stroke(width = 5f),
                            )
                        }
                    }

                    // Mini Reference Photo Preview (top-left pip)
                    if (showMiniRef) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                                .size(width = 96.dp, height = 72.dp)
                                .shadow(8.dp, RoundedCornerShape(10.dp))
                                .border(1.5.dp, NeonCyan.copy(alpha = 0.75f), RoundedCornerShape(10.dp))
                                .clickable { showReferenceOverlay = true }
                                .testTag("mini_reference_card"),
                            shape = RoundedCornerShape(10.dp),
                            color = DeepVoid,
                        ) {
                            PuzzlePhotoImage(
                                drawableRes = puzzle.drawableRes,
                                contentDescription = "Reference photo",
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }

                    // Floating Zoom Controls (top-right)
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(DeepVoid.copy(alpha = 0.85f))
                            .border(1.dp, SurfaceBorderDim, RoundedCornerShape(14.dp)),
                    ) {
                        IconButton(
                            onClick = { zoom = (zoom + 0.4f).coerceAtMost(3.2f) },
                            modifier = Modifier.testTag("zoom_in_button"),
                        ) {
                            Icon(Icons.Rounded.ZoomIn, contentDescription = "Zoom In", tint = NeonCyan)
                        }
                        IconButton(
                            onClick = {
                                zoom = (zoom - 0.4f).coerceAtLeast(1f)
                                if (zoom <= 1.02f) panOffset = Offset.Zero
                            },
                            modifier = Modifier.testTag("zoom_out_button"),
                        ) {
                            Icon(Icons.Rounded.ZoomOut, contentDescription = "Zoom Out", tint = TextPrimary)
                        }
                        if (zoom > 1.05f) {
                            IconButton(
                                onClick = {
                                    zoom = 1f
                                    panOffset = Offset.Zero
                                },
                                modifier = Modifier.testTag("zoom_reset_button"),
                            ) {
                                Icon(Icons.Rounded.CenterFocusStrong, contentDescription = "Reset View", tint = StarGold)
                            }
                        }
                    }
                }
            }

            // === ACTION TOOLBAR ===
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DeepVoid)
                    .border(0.8.dp, SurfaceBorderDim)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ToolbarChip(
                    icon = Icons.Rounded.Image,
                    label = "Photo",
                    active = showMiniRef,
                    onClick = { showMiniRef = !showMiniRef },
                    testTag = "tool_ref_button",
                )
                ToolbarChip(
                    icon = Icons.Rounded.FilterNone,
                    label = if (edgesOnly) "Edges On" else "Edges",
                    active = edgesOnly,
                    onClick = {
                        edgesOnly = !edgesOnly
                        soundEngine.playSort()
                    },
                    testTag = "tool_edges_button",
                )
                if (rotationEnabled) {
                    ToolbarChip(
                        icon = Icons.Rounded.RotateRight,
                        label = "Rotate",
                        active = true,
                        onClick = { selectedPieceId?.let { rotatePiece(it) } },
                        testTag = "tool_rotate_button",
                    )
                }
                ToolbarChip(
                    icon = Icons.Rounded.Lightbulb,
                    label = if (activeMode.unlimitedHints) "Hint ∞" else "Hint $hintsRemaining",
                    active = activeHintPieceId != null,
                    onClick = { showHintDialog = true },
                    testTag = "tool_hint_button",
                )
            }

            // === SCATTERED INTERLOCKING PIECE TRAY ===
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MidnightCard)
                    .padding(bottom = 10.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (edgesOnly) {
                            "EDGE PIECES (${trayPieces.size})"
                        } else {
                            "DRAG A PIECE UP TO THE BOARD (${trayPieces.size} LEFT)"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                    if (rotationEnabled && selectedPieceId != null) {
                        val selRot = pieces.firstOrNull { it.id == selectedPieceId }?.rotationDeg ?: 0
                        Text(
                            text = "${JigsawEngine.normalizeRotation(selRot)}°",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan,
                        )
                    }
                }

                val activeSlice = sliced
                if (activeSlice != null) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth().height(92.dp),
                    ) {
                        items(trayPieces, key = { it.id }) { piece ->
                            val bmp = activeSlice.pieceBitmaps[piece.id]
                            val isSelected = piece.id == selectedPieceId
                            val isHinted = piece.id == activeHintPieceId
                            var itemCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

                            Box(
                                modifier = Modifier
                                    .size(84.dp)
                                    .onGloballyPositioned { itemCoords = it }
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (isSelected) ElevatedPlum else DeepVoid.copy(alpha = 0.85f),
                                    )
                                    .border(
                                        width = if (isHinted || isSelected) 2.dp else 1.dp,
                                        color = when {
                                            isHinted -> StarGold
                                            isSelected -> NeonCyan
                                            piece.isEdge -> NeonPurple.copy(alpha = 0.65f)
                                            else -> SurfaceBorderDim
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                    )
                                    .pointerInput(piece.id, rotationEnabled) {
                                        detectTapGestures(
                                            onTap = {
                                                if (selectedPieceId == piece.id && rotationEnabled) {
                                                    rotatePiece(piece.id)
                                                } else {
                                                    selectedPieceId = piece.id
                                                    soundEngine.playPickup()
                                                }
                                            },
                                        )
                                    }
                                    .pointerInput(piece.id, zoom, panOffset, pieces) {
                                        detectDragGestures(
                                            onDragStart = { startOffset ->
                                                selectedPieceId = piece.id
                                                draggingPieceId = piece.id
                                                soundEngine.playPickup()
                                                val rootPt = itemCoords?.localToRoot(startOffset) ?: startOffset
                                                dragPointerRoot = rootPt
                                            },
                                            onDrag = { change, _ ->
                                                change.consume()
                                                val rootPt = itemCoords?.localToRoot(change.position) ?: change.position
                                                dragPointerRoot = rootPt
                                            },
                                            onDragEnd = {
                                                val pid = draggingPieceId
                                                val endPt = dragPointerRoot
                                                draggingPieceId = null
                                                if (pid != null) {
                                                    handleDropAtRoot(pid, endPt)
                                                }
                                            },
                                            onDragCancel = {
                                                draggingPieceId = null
                                            },
                                        )
                                    }
                                    .alpha(if (draggingPieceId == piece.id) 0.25f else 1f),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "Puzzle piece ${piece.id}",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(6.dp)
                                            .graphicsLayer {
                                                rotationZ = piece.rotationDeg.toFloat()
                                            },
                                        contentScale = ContentScale.Fit,
                                    )
                                }
                                if (piece.isEdge) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(5.dp)
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(NeonPurple),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // === FLOATING DRAGGED PIECE OVERLAY ===
        val dragId = draggingPieceId
        val activeSlice = sliced
        val rootOrigin = rootCoords?.boundsInRoot()?.topLeft ?: Offset.Zero
        if (dragId != null && activeSlice != null) {
            val dragPiece = pieces.firstOrNull { it.id == dragId }
            val dragBmp = activeSlice.pieceBitmaps[dragId]
            if (dragPiece != null && dragBmp != null) {
                val dragPx = with(density) { 96.dp.toPx() }
                val offsetX = (dragPointerRoot.x - rootOrigin.x - dragPx * 0.5f).roundToInt()
                val offsetY = (dragPointerRoot.y - rootOrigin.y - dragPx * 0.65f).roundToInt()
                Box(
                    modifier = Modifier
                        .offset { IntOffset(offsetX, offsetY) }
                        .size(96.dp)
                        .graphicsLayer {
                            scaleX = 1.15f
                            scaleY = 1.15f
                            rotationZ = dragPiece.rotationDeg.toFloat()
                        },
                ) {
                    Image(
                        bitmap = dragBmp.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit,
                    )
                }
            }
        }

        // === FULL REFERENCE PICTURE OVERLAY ===
        AnimatedVisibility(
            visible = showReferenceOverlay,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBlack.copy(alpha = 0.90f))
                    .clickable { showReferenceOverlay = false }
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                NeonAnimatedCard(borderWidth = 2.dp, accentStart = NeonCyan, accentEnd = NeonPurple) {
                    Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = puzzle.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                            )
                            IconButton(onClick = { showReferenceOverlay = false }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = NeonCyan)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        PuzzlePhotoImage(
                            drawableRes = puzzle.drawableRes,
                            contentDescription = puzzle.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(14.dp)),
                        )
                    }
                }
            }
        }

        // === SCREEN 9: PAUSE OVERLAY ===
        AnimatedVisibility(
            visible = isPaused,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBlack.copy(alpha = 0.86f))
                    .padding(28.dp),
                contentAlignment = Alignment.Center,
            ) {
                NeonAnimatedCard(
                    modifier = Modifier.widthIn(max = 380.dp).fillMaxWidth(),
                    borderWidth = 2.dp,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Pause,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(40.dp),
                        )
                        Text(
                            text = "GAME PAUSED",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                        )
                        Text(
                            text = "${puzzle.title} • $placedCount/$totalCount placed",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        NeonGlowButton(
                            text = "RESUME PUZZLE",
                            icon = Icons.Rounded.PlayArrow,
                            onClick = { isPaused = false },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "pause_resume_button",
                        )
                        NeonGlowButton(
                            text = if (settings.soundEnabled) "SOUND: ON" else "SOUND: MUTED",
                            icon = if (settings.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            isSecondary = true,
                            onClick = { onToggleSound(!settings.soundEnabled) },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "pause_sound_button",
                        )
                        NeonGlowButton(
                            text = "RESTART PUZZLE",
                            icon = Icons.Rounded.Refresh,
                            isSecondary = true,
                            onClick = {
                                onRestartClear()
                                restartCounter++
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "pause_restart_button",
                        )
                        NeonGlowButton(
                            text = "SAVE & EXIT",
                            icon = Icons.Rounded.Home,
                            isSecondary = true,
                            onClick = { persistAndExit() },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "pause_exit_button",
                        )
                    }
                }
            }
        }

        // === SCREEN 10: HINT OVERLAY ===
        AnimatedVisibility(
            visible = showHintDialog,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            val suggested = remember(pieces) { JigsawEngine.pickHintPiece(pieces) }
            val suggestedBmp = suggested?.let { sliced?.pieceBitmaps?.get(it.id) }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBlack.copy(alpha = 0.86f))
                    .padding(28.dp),
                contentAlignment = Alignment.Center,
            ) {
                NeonAnimatedCard(
                    modifier = Modifier.widthIn(max = 380.dp).fillMaxWidth(),
                    accentStart = StarGold,
                    accentEnd = NeonCyan,
                    borderWidth = 2.dp,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = StarGold,
                            modifier = Modifier.size(36.dp),
                        )
                        Text(
                            text = "NEON HINT GUIDE",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                        )
                        Text(
                            text = if (activeMode.unlimitedHints) {
                                "Relax Mode: Unlimited hints available."
                            } else {
                                "Hints remaining: $hintsRemaining of ${activeMode.maxHints}"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeonCyan,
                        )
                        if (suggested != null && suggestedBmp != null) {
                            Box(
                                modifier = Modifier
                                    .size(116.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(DeepVoid)
                                    .border(1.5.dp, StarGold.copy(alpha = 0.7f), RoundedCornerShape(18.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(
                                    bitmap = suggestedBmp.asImageBitmap(),
                                    contentDescription = "Suggested piece",
                                    modifier = Modifier.fillMaxSize().padding(12.dp),
                                    contentScale = ContentScale.Fit,
                                )
                            }
                            Text(
                                text = "Row ${suggested.row + 1}, Column ${suggested.col + 1}",
                                style = MaterialTheme.typography.labelLarge,
                                color = StarGold,
                            )
                        }
                        if (hintsRemaining > 0 && suggested != null) {
                            NeonGlowButton(
                                text = "HIGHLIGHT TARGET",
                                icon = Icons.Rounded.Extension,
                                onClick = {
                                    activeHintPieceId = suggested.id
                                    selectedPieceId = suggested.id
                                    hintsUsed++
                                    soundEngine.playHint()
                                    showHintDialog = false
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "hint_highlight_button",
                            )
                            NeonGlowButton(
                                text = "AUTO-PLACE PIECE",
                                icon = Icons.Rounded.AutoFixHigh,
                                isSecondary = true,
                                onClick = {
                                    hintsUsed++
                                    showHintDialog = false
                                    snapPieceById(suggested.id)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "hint_autoplace_button",
                            )
                        } else {
                            Text(
                                text = "No hints left in ${activeMode.label} Mode.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CoralAlert,
                            )
                        }
                        NeonGlowButton(
                            text = "CLOSE",
                            isSecondary = true,
                            onClick = { showHintDialog = false },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "hint_close_button",
                        )
                    }
                }
            }
        }

        // === TIMED CHALLENGE EXPIRED OVERLAY ===
        AnimatedVisibility(
            visible = isTimedOut,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBlack.copy(alpha = 0.88f))
                    .padding(28.dp),
                contentAlignment = Alignment.Center,
            ) {
                NeonAnimatedCard(
                    modifier = Modifier.widthIn(max = 380.dp).fillMaxWidth(),
                    accentStart = CoralAlert,
                    accentEnd = NeonPurple,
                    borderWidth = 2.dp,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "TIME'S UP!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = CoralAlert,
                        )
                        Text(
                            text = "You placed $placedCount of $totalCount pieces before the clock expired.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                        )
                        NeonGlowButton(
                            text = "CONTINUE IN RELAX MODE",
                            icon = Icons.Rounded.PlayArrow,
                            onClick = {
                                activeMode = GameMode.RELAX
                                isTimedOut = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "timeout_relax_button",
                        )
                        NeonGlowButton(
                            text = "RETRY TIMED",
                            icon = Icons.Rounded.Refresh,
                            isSecondary = true,
                            onClick = {
                                onRestartClear()
                                restartCounter++
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "timeout_retry_button",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolbarChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) NeonPurple.copy(alpha = 0.25f) else Color.Transparent)
            .border(
                1.dp,
                if (active) NeonCyan.copy(alpha = 0.7f) else SurfaceBorderDim,
                RoundedCornerShape(12.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) NeonCyan else TextSecondary,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) TextPrimary else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
