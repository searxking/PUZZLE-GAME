package com.example.engine

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import kotlin.math.abs
import kotlin.random.Random

/**
 * Generates mathematically complementary interlocking jigsaw edges (tabs & blanks)
 * and builds authentic cubic Bezier piece outlines + pre-sliced 3D-lit piece bitmaps.
 */
class JigsawTopology(
    val rows: Int,
    val cols: Int,
    seed: Int,
) {
    // horizontal internal borders: [row in 0..rows-2][col in 0..cols-1]
    // +1 means upper piece has a tab pointing DOWN (lower piece has blank UP)
    val hEdges: Array<IntArray> = Array(maxOf(0, rows - 1)) { IntArray(cols) }

    // vertical internal borders: [row in 0..rows-1][col in 0..cols-2]
    // +1 means left piece has a tab pointing RIGHT (right piece has blank LEFT)
    val vEdges: Array<IntArray> = Array(rows) { IntArray(maxOf(0, cols - 1)) }

    init {
        val rng = Random(seed)
        for (r in 0 until rows - 1) {
            for (c in 0 until cols) {
                hEdges[r][c] = if (rng.nextBoolean()) 1 else -1
            }
        }
        for (r in 0 until rows) {
            for (c in 0 until cols - 1) {
                vEdges[r][c] = if (rng.nextBoolean()) 1 else -1
            }
        }
    }

    /** Edge sign relative to piece (r,c), positive = outward tab, negative = inward blank, 0 = flat border */
    fun topEdge(r: Int, c: Int): Int = if (r == 0) 0 else -hEdges[r - 1][c]
    fun bottomEdge(r: Int, c: Int): Int = if (r == rows - 1) 0 else hEdges[r][c]
    fun leftEdge(r: Int, c: Int): Int = if (c == 0) 0 else -vEdges[r][c - 1]
    fun rightEdge(r: Int, c: Int): Int = if (c == cols - 1) 0 else vEdges[r][c]

    fun isEdgePiece(r: Int, c: Int): Boolean =
        r == 0 || r == rows - 1 || c == 0 || c == cols - 1

    /**
     * Builds the exact closed clockwise jigsaw Path for piece (row, col).
     * Origin (offsetX, offsetY) is the top-left corner of the core cell (w x h),
     * excluding protruding tabs.
     */
    fun buildPiecePath(
        row: Int,
        col: Int,
        pieceW: Float,
        pieceH: Float,
        offsetX: Float = 0f,
        offsetY: Float = 0f,
    ): Path {
        val path = Path()
        val x0 = offsetX
        val y0 = offsetY
        val x1 = offsetX + pieceW
        val y1 = offsetY + pieceH

        path.moveTo(x0, y0)

        // Top edge (left -> right), outward normal is UP (0, -1)
        appendTabEdge(
            path = path,
            sx = x0, sy = y0,
            ex = x1, ey = y0,
            nx = 0f, ny = -1f,
            sign = topEdge(row, col),
            depthRef = minOf(pieceW, pieceH) * TAB_RATIO,
        )

        // Right edge (top -> bottom), outward normal is RIGHT (+1, 0)
        appendTabEdge(
            path = path,
            sx = x1, sy = y0,
            ex = x1, ey = y1,
            nx = 1f, ny = 0f,
            sign = rightEdge(row, col),
            depthRef = minOf(pieceW, pieceH) * TAB_RATIO,
        )

        // Bottom edge (right -> left), outward normal is DOWN (0, +1)
        appendTabEdge(
            path = path,
            sx = x1, sy = y1,
            ex = x0, ey = y1,
            nx = 0f, ny = 1f,
            sign = bottomEdge(row, col),
            depthRef = minOf(pieceW, pieceH) * TAB_RATIO,
        )

        // Left edge (bottom -> top), outward normal is LEFT (-1, 0)
        appendTabEdge(
            path = path,
            sx = x0, sy = y1,
            ex = x0, ey = y0,
            nx = -1f, ny = 0f,
            sign = leftEdge(row, col),
            depthRef = minOf(pieceW, pieceH) * TAB_RATIO,
        )

        path.close()
        return path
    }

    private fun appendTabEdge(
        path: Path,
        sx: Float, sy: Float,
        ex: Float, ey: Float,
        nx: Float, ny: Float,
        sign: Int,
        depthRef: Float,
    ) {
        if (sign == 0) {
            path.lineTo(ex, ey)
            return
        }

        val dx = ex - sx
        val dy = ey - sy
        val d = depthRef * sign.toFloat()

        fun pt(t: Float, n: Float): Pair<Float, Float> =
            (sx + dx * t + nx * n) to (sy + dy * t + ny * n)

        // Classic die-cut jigsaw profile: shoulder -> narrow neck -> rounded bulb -> neck -> shoulder
        val (p1x, p1y) = pt(0.36f, 0f)
        path.lineTo(p1x, p1y)

        val (c1x, c1y) = pt(0.41f, -d * 0.04f)
        val (c2x, c2y) = pt(0.39f, d * 0.34f)
        val (m1x, m1y) = pt(0.36f, d * 0.50f)
        path.cubicTo(c1x, c1y, c2x, c2y, m1x, m1y)

        val (c3x, c3y) = pt(0.30f, d * 0.94f)
        val (c4x, c4y) = pt(0.70f, d * 0.94f)
        val (m2x, m2y) = pt(0.64f, d * 0.50f)
        path.cubicTo(c3x, c3y, c4x, c4y, m2x, m2y)

        val (c5x, c5y) = pt(0.61f, d * 0.34f)
        val (c6x, c6y) = pt(0.59f, -d * 0.04f)
        val (p2x, p2y) = pt(0.64f, 0f)
        path.cubicTo(c5x, c5y, c6x, c6y, p2x, p2y)

        path.lineTo(ex, ey)
    }

    companion object {
        const val TAB_RATIO = 0.24f
        const val BLEED_FACTOR = 0.26f // padding reserved around each core cell for protruding tabs
    }
}

/**
 * Slices a source photograph bitmap into individual 3D-lit interlocking jigsaw piece bitmaps
 * so dragging and zooming stays silky smooth at 60 FPS even with 96–200 pieces.
 */
object JigsawSlicer {

    data class SlicedPuzzle(
        val topology: JigsawTopology,
        val pieceBitmaps: Map<Int, Bitmap>,
        val coreW: Float,
        val coreH: Float,
        val pad: Float,
        val boardWidth: Float,
        val boardHeight: Float,
    ) {
        fun recycle() {
            pieceBitmaps.values.forEach { if (!it.isRecycled) it.recycle() }
        }
    }

    fun slice(
        source: Bitmap,
        rows: Int,
        cols: Int,
        seed: Int,
    ): SlicedPuzzle {
        val topology = JigsawTopology(rows, cols, seed)
        val bw = source.width.toFloat()
        val bh = source.height.toFloat()
        val coreW = bw / cols.toFloat()
        val coreH = bh / rows.toFloat()
        val pad = minOf(coreW, coreH) * JigsawTopology.BLEED_FACTOR
        val outW = maxOf(12, kotlin.math.ceil(coreW + pad * 2f).toInt())
        val outH = maxOf(12, kotlin.math.ceil(coreH + pad * 2f).toInt())

        val bitmaps = HashMap<Int, Bitmap>(rows * cols)
        val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        val imagePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        }
        val bevelLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = maxOf(1.2f, minOf(coreW, coreH) * 0.032f)
            color = Color.argb(125, 255, 255, 255)
        }
        val bevelShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = maxOf(1.2f, minOf(coreW, coreH) * 0.038f)
            color = Color.argb(145, 8, 6, 18)
        }
        val edgeRimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = maxOf(0.9f, minOf(coreW, coreH) * 0.018f)
            color = Color.argb(155, 168, 85, 247) // subtle purple neon edge sheen
        }

        val srcRect = Rect()
        val dstRect = RectF()

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val id = r * cols + c
                val pieceBmp = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(pieceBmp)
                val path = topology.buildPiecePath(r, c, coreW, coreH, pad, pad)

                // Mask shape
                canvas.drawPath(path, maskPaint)

                // Source region including tab bleed clamped to source bounds
                val sx0 = (c * coreW - pad)
                val sy0 = (r * coreH - pad)
                val sx1 = sx0 + outW
                val sy1 = sy0 + outH

                val clSx0 = sx0.coerceIn(0f, bw)
                val clSy0 = sy0.coerceIn(0f, bh)
                val clSx1 = sx1.coerceIn(0f, bw)
                val clSy1 = sy1.coerceIn(0f, bh)

                srcRect.set(clSx0.toInt(), clSy0.toInt(), clSx1.toInt(), clSy1.toInt())
                dstRect.set(clSx0 - sx0, clSy0 - sy0, clSx1 - sx0, clSy1 - sy0)

                canvas.drawBitmap(source, srcRect, dstRect, imagePaint)

                // Subtle 3D bevel: shadow on bottom-right, crisp light specular on top-left
                canvas.save()
                canvas.clipPath(path)
                canvas.translate(1.5f, 1.5f)
                canvas.drawPath(path, bevelLightPaint)
                canvas.restore()

                canvas.save()
                canvas.clipPath(path)
                canvas.translate(-1.5f, -1.5f)
                canvas.drawPath(path, bevelShadowPaint)
                canvas.restore()

                // Delicate die-cut border rim
                canvas.drawPath(path, edgeRimPaint)

                bitmaps[id] = pieceBmp
            }
        }

        return SlicedPuzzle(
            topology = topology,
            pieceBitmaps = bitmaps,
            coreW = coreW,
            coreH = coreH,
            pad = pad,
            boardWidth = bw,
            boardHeight = bh,
        )
    }
}
