package com.example

import android.content.Context
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import com.example.data.PuzzleCatalog
import com.example.data.model.GameMode
import com.example.data.model.PuzzleCategory
import com.example.data.model.PuzzleDifficulty
import com.example.engine.JigsawEngine
import com.example.engine.JigsawTopology
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SearxPuzzleTest {

    @Test
    fun `app declares zero permissions in manifest`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pkgInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS,
        )
        val perms = (pkgInfo.requestedPermissions ?: emptyArray())
            .filter { it.startsWith("android.permission.") }
        assertTrue(
            "Expected ZERO android.permission.* permissions, found: ${perms.joinToString()}",
            perms.isEmpty(),
        )
    }

    @Test
    fun `app name matches Searx Puzzle`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Searx Puzzle", context.getString(R.string.app_name))
    }

    @Test
    fun `catalog contains balanced real animals and humans collections`() {
        val animals = PuzzleCatalog.byCategory(PuzzleCategory.ANIMALS)
        val humans = PuzzleCatalog.byCategory(PuzzleCategory.HUMANS)
        assertEquals(9, animals.size)
        assertEquals(9, humans.size)
        assertEquals(18, PuzzleCatalog.allPuzzles.size)
    }

    @Test
    fun `all five difficulties match exact required piece counts`() {
        assertEquals(12, PuzzleDifficulty.EASY.pieceCount)
        assertEquals(24, PuzzleDifficulty.NORMAL.pieceCount)
        assertEquals(48, PuzzleDifficulty.MEDIUM.pieceCount)
        assertEquals(96, PuzzleDifficulty.HARD.pieceCount)
        assertEquals(200, PuzzleDifficulty.EXPERT.pieceCount)
    }

    @Test
    fun `jigsaw topology generates complementary interlocking tabs and flat borders`() {
        for (diff in PuzzleDifficulty.entries) {
            val topo = JigsawTopology(diff.rows, diff.cols, seed = 42 + diff.pieceCount)
            for (r in 0 until diff.rows) {
                for (c in 0 until diff.cols) {
                    if (r == 0) assertEquals(0, topo.topEdge(r, c))
                    if (r == diff.rows - 1) assertEquals(0, topo.bottomEdge(r, c))
                    if (c == 0) assertEquals(0, topo.leftEdge(r, c))
                    if (c == diff.cols - 1) assertEquals(0, topo.rightEdge(r, c))

                    if (r > 0) {
                        assertEquals(
                            "Vertical seam mismatch at ($r,$c)",
                            topo.topEdge(r, c),
                            -topo.bottomEdge(r - 1, c),
                        )
                    }
                    if (c > 0) {
                        assertEquals(
                            "Horizontal seam mismatch at ($r,$c)",
                            topo.leftEdge(r, c),
                            -topo.rightEdge(r, c - 1),
                        )
                    }
                }
            }
        }
    }

    @Test
    fun `snapping requires proximity and upright rotation`() {
        val diff = PuzzleDifficulty.EASY // 4x3
        val pieces = JigsawEngine.createInitialPieces(diff, rotationEnabled = true, seed = 7)
        val p = pieces.first().copy(rotationDeg = 90)
        val boardW = 400f
        val boardH = 300f
        val tx = (p.col + 0.5f) * (boardW / diff.cols)
        val ty = (p.row + 0.5f) * (boardH / diff.rows)

        // Rotated piece must NOT snap even directly over target
        assertFalse(
            JigsawEngine.shouldSnap(p, tx, ty, 0f, 0f, boardW, boardH, diff, rotationEnabled = true),
        )

        // Upright piece within tolerance DOES snap
        val upright = p.copy(rotationDeg = 0)
        assertTrue(
            JigsawEngine.shouldSnap(upright, tx + 10f, ty - 8f, 0f, 0f, boardW, boardH, diff, rotationEnabled = true),
        )

        // Upright piece far away does NOT snap
        assertFalse(
            JigsawEngine.shouldSnap(upright, tx + 150f, ty + 120f, 0f, 0f, boardW, boardH, diff, rotationEnabled = true),
        )
    }

    @Test
    fun `json serialization roundtrip preserves exact piece progress`() {
        val diff = PuzzleDifficulty.NORMAL
        val original = JigsawEngine.createInitialPieces(diff, rotationEnabled = true, seed = 99)
            .mapIndexed { idx, piece -> if (idx % 3 == 0) piece.copy(isPlaced = true, rotationDeg = 0) else piece }
        val json = JigsawEngine.serializePieces(original)
        val restored = JigsawEngine.deserializePieces(json)
        assertEquals(original, restored)
    }

    @Test
    fun `daily puzzle is deterministic offline per calendar date`() {
        val cal1 = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 25) }
        val cal2 = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 25) }
        assertEquals(PuzzleCatalog.getDailyPuzzle(cal1), PuzzleCatalog.getDailyPuzzle(cal2))
        assertNotNull(PuzzleCatalog.getDailyPuzzle(cal1))
    }

    @Test
    fun `edge sorting and hint selection behave accurately`() {
        val pieces = JigsawEngine.createInitialPieces(PuzzleDifficulty.MEDIUM, rotationEnabled = false, seed = 13)
        val sorted = JigsawEngine.sortEdgesFirst(pieces)
        assertTrue(sorted.first().isEdge)
        val hint = JigsawEngine.pickHintPiece(pieces)
        assertNotNull(hint)
        assertTrue(hint!!.isEdge)
    }

    @Test
    fun `challenge mode yields higher score multiplier than classic`() {
        val classic = JigsawEngine.calculateScore(PuzzleDifficulty.NORMAL, GameMode.CLASSIC, 90, 0)
        val challenge = JigsawEngine.calculateScore(PuzzleDifficulty.NORMAL, GameMode.CHALLENGE, 90, 0)
        assertTrue("Challenge ($challenge) should exceed Classic ($classic)", challenge > classic)
    }
}
