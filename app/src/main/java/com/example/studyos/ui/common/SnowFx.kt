package com.example.studyos.ui.common

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

const val SNOW_THEME = "theme_snowfall"
private const val TAU = 6.2831855f

private fun art(parts: Array<String>): ImageBitmap {
    val bytes = Base64.decode(parts.joinToString(""), Base64.DEFAULT)
    return BitmapFactory.decodeByteArray(bytes, 0, bytes.size).asImageBitmap()
}

private val sky by lazy { art(SnowArt.SKY) }
private val balls by lazy { listOf(art(SnowArt.BALL0), art(SnowArt.BALL1), art(SnowArt.BALL2)) }
private val face by lazy { art(SnowArt.FACE) }
private val scarf by lazy { art(SnowArt.SCARF) }
private val twigL by lazy { art(SnowArt.TWIGL) }
private val twigR by lazy { art(SnowArt.TWIGR) }
private val ledge by lazy { art(SnowArt.LEDGE) }
private val tufts by lazy { listOf(art(SnowArt.TUFTA), art(SnowArt.TUFTB)) }
private val flakeStar by lazy { art(SnowArt.FLAKESTAR) }
private val flakeSoft by lazy { art(SnowArt.FLAKESOFT) }

private fun DrawScope.sprite(img: ImageBitmap, x: Float, y: Float, w: Float, h: Float, alpha: Float = 1f) {
    drawImage(
        image = img,
        dstOffset = IntOffset(x.roundToInt(), y.roundToInt()),
        dstSize = IntSize(w.roundToInt(), h.roundToInt()),
        alpha = alpha.coerceIn(0f, 1f)
    )
}

@Composable
fun SnowBackground(moving: Boolean) {
    val transition = rememberInfiniteTransition(label = "snow")
    val phase by transition.animateFloat(
        0f, if (moving) 1f else 0f,
        infiniteRepeatable(tween(24000, easing = LinearEasing), RepeatMode.Restart),
        label = "fall"
    )
    Canvas(Modifier.fillMaxSize()) {
        // The scene is laid out on a 412 x 892 design and pinned to the bottom edge
        val s = max(size.width / 412f, size.height / 892f)
        val ox = (size.width - 412f * s) / 2f
        val oy = size.height - 892f * s
        fun at(x: Float, y: Float) = Offset(ox + x * s, oy + y * s)
        fun glow(x: Float, y: Float, r: Float, color: Color, alpha: Float) {
            val c = at(x, y)
            drawCircle(Brush.radialGradient(listOf(color.copy(alpha = alpha), Color.Transparent), center = c, radius = r * s), r * s, c)
        }
        sprite(sky, ox, oy, 412f * s, 892f * s)

        // Windows flicker like firelight
        val fire = sin(phase * TAU * 53f) * 0.5f + sin(phase * TAU * 31f) * 0.5f
        glow(259f, 664f, 22f, Color(0xFFFFB45A), 0.20f + 0.08f * fire)
        glow(317f, 660f, 15f, Color(0xFFFFB45A), 0.17f - 0.07f * fire)
        glow(336f, 238f, 60f, Color(0xFFFFF0D2), 0.07f + 0.04f * sin(phase * TAU * 4f))

        // Chimney smoke
        repeat(7) { i ->
            val p = (phase * 4f + i / 7f) % 1f
            val c = at(315f + p * 30f + sin(p * 7f + i) * 5f, 598f - p * 78f)
            val r = (5f + p * 13f) * s
            sprite(flakeSoft, c.x - r, c.y - r, r * 2f, r * 2f, 0.34f * (1f - p) * minOf(1f, p * 6f))
        }

        // Twinkling stars
        val stars = floatArrayOf(52f, 212f, 150f, 62f, 330f, 300f, 28f, 330f, 262f, 196f, 376f, 92f)
        for (i in 0 until 6) {
            val t = max(0f, sin(phase * TAU * (7 + i * 2) + i * 2.1f))
            glow(stars[i * 2], stars[i * 2 + 1], 7f, Color.White, 0.55f * t)
        }

        // Snow at different distances: tiny far flakes, crystals, and a few big soft ones up close
        repeat(96) { i ->
            val depth = i % 3
            val near = i % 23 == 0
            val crystal = i % 11 == 5
            val y = ((i * 0.6180339f) % 1f + phase * (depth + 2)) % 1f
            val x = (i * 0.7548777f) % 1f + sin(phase * TAU * (3 + i % 4) + i) * (0.008f + 0.007f * depth)
            val d = (if (near) 15f else if (crystal) 9f else 2.5f + depth * 1.7f).dp.toPx()
            val px = x * size.width
            val py = y * (size.height + d * 2f) - d
            val alpha = if (near) 0.38f else 0.45f + 0.2f * depth
            if (crystal) {
                rotate(phase * 360f * (if (i % 2 == 0) 3f else -2f) + i * 17f, Offset(px, py)) {
                    sprite(flakeStar, px - d / 2f, py - d / 2f, d, d, alpha)
                }
            } else {
                sprite(flakeSoft, px - d / 2f, py - d / 2f, d, d * (0.85f + 0.1f * depth), alpha)
            }
        }
    }
}

@Composable
fun SnowThumb(size: Dp) {
    Canvas(Modifier.size(size)) {
        drawImage(
            image = sky,
            srcOffset = IntOffset(291, 815),
            srcSize = IntSize(233, 233),
            dstSize = IntSize(this.size.width.roundToInt(), this.size.height.roundToInt())
        )
    }
}

// Uneven snow with icicles resting on the top edge of a card
fun Modifier.snowCap(): Modifier = drawWithContent {
    drawContent()
    val w = size.width + 8.dp.toPx()
    sprite(ledge, -4.dp.toPx(), -17.dp.toPx(), w, w * ledge.height / ledge.width)
}

// A small drift on a dock tile; the four variants keep the tiles from matching
fun Modifier.snowTuft(variant: Int): Modifier = drawWithContent {
    drawContent()
    val img = tufts[variant % 2]
    val w = size.width * (1.02f + 0.04f * (variant % 3))
    scale(if (variant >= 2) -1f else 1f, 1f, center) {
        sprite(img, (size.width - w) / 2f, -10.dp.toPx(), w, w * img.height / img.width)
    }
}

private class Ball(var x: Float, var y: Float, var r: Float, val look: Int) {
    var level = 1
    var under: Ball? = null
}

// Kept while the app is open, so snowmen survive switching screens
private object Pile {
    val height = FloatArray(48) { 0.6f + 0.25f * abs(sin(it * 0.53f)) + 0.15f * abs(sin(it * 1.7f)) }
    val list = mutableListOf<Ball>()
    var seeded = false
    var made = 0
}

// Gravity: every ball not in your hand drops onto the floor or onto the ball below it
private fun settle(floor: Float, held: Ball?) {
    val done = mutableListOf<Ball>()
    Pile.list.filter { it !== held }.sortedByDescending { it.y }.forEach { b ->
        val under = done.filter { abs(it.x - b.x) < it.r }.minByOrNull { it.y }
        if (under != null && under.level < 3) {
            b.r = minOf(b.r, under.r * 0.74f)
            // Slightly off centre, like a real snowman
            b.x = under.x + (b.look - 1) * b.r * 0.09f
            b.y = under.y - (under.r + b.r) * 0.82f
            b.level = under.level + 1
            b.under = under
        } else {
            b.y = floor - b.r * 0.99f
            b.level = 1
            b.under = null
        }
        done.add(b)
    }
}

// Drag through the snow to roll a ball, then drop balls on each other to build a snowman
@Composable
fun SnowPlay(modifier: Modifier = Modifier) {
    var frame by remember { mutableStateOf(0L) }

    LaunchedEffect(Unit) {
        while (true) {
            withFrameNanos { now ->
                for (i in Pile.height.indices) Pile.height[i] = minOf(1f, Pile.height[i] + 0.0005f)
                frame = now
            }
        }
    }

    Canvas(
        modifier
            .onSizeChanged { area ->
                // Start with one snowman already standing
                if (!Pile.seeded && area.width > 0 && area.height > 0) {
                    Pile.seeded = true
                    val unit = area.height / 128f
                    val x = area.width * 0.21f
                    listOf(25f, 18.5f, 13.7f).forEachIndexed { i, r ->
                        Pile.list.add(Ball(x, area.height - i * 40f * unit, r * unit, i % 3))
                    }
                    settle(area.height.toFloat(), null)
                }
            }
            .pointerInput(Unit) {
                var held: Ball? = null
                detectDragGestures(
                    onDragStart = { at ->
                        val floor = size.height.toFloat()
                        held = Pile.list
                            .filter { hypot(it.x - at.x, it.y - at.y) < it.r * 1.35f }
                            .minByOrNull { hypot(it.x - at.x, it.y - at.y) }
                        if (held == null && at.y > floor - 44.dp.toPx()) {
                            if (Pile.list.size >= 9) Pile.list.removeAt(0)
                            held = Ball(at.x, floor, 11.dp.toPx(), Pile.made++ % 3).also { Pile.list.add(it) }
                        }
                    },
                    onDrag = { change, amount ->
                        change.consume()
                        held?.let { b ->
                            val floor = size.height.toFloat()
                            b.x = change.position.x.coerceIn(b.r, size.width - b.r)
                            b.y = change.position.y.coerceIn(b.r, floor - b.r * 0.99f)
                            val col = (b.x / size.width * 47).toInt().coerceIn(0, 47)
                            if (b.y > floor - b.r - 20.dp.toPx() && Pile.height[col] > 0.15f) {
                                Pile.height[col] -= 0.12f
                                b.r = minOf(26.dp.toPx(), b.r + abs(amount.x) * 0.07f)
                            }
                            settle(floor, b)
                        }
                    },
                    onDragEnd = { held = null; settle(size.height.toFloat(), null) },
                    onDragCancel = { held = null; settle(size.height.toFloat(), null) }
                )
            }
    ) {
        frame.let { }
        drawPile()
        val middles = Pile.list.filter { it.level == 3 }.mapNotNull { it.under }
        Pile.list.sortedBy { it.level }.forEach { drawBall(it, it in middles) }
    }
}

private fun DrawScope.drawPile() {
    val step = size.width / 47f
    val deep = 19.dp.toPx()
    fun top(i: Int): Float {
        val edge = minOf(1f, minOf(i, 47 - i) / 4f)
        return size.height - Pile.height[i] * deep * edge
    }
    val path = Path().apply {
        moveTo(0f, size.height)
        lineTo(0f, top(0))
        for (i in 1 until 48) quadraticTo((i - 1) * step, top(i - 1), (i - 0.5f) * step, (top(i - 1) + top(i)) / 2f)
        lineTo(size.width, size.height)
        close()
    }
    drawPath(path, Brush.verticalGradient(listOf(Color(0xFFF6F7FF), Color(0xFFD3DBF4), Color(0xFF8E9CCB)), startY = size.height - deep, endY = size.height))
    // Loose clumps of different sizes break up the edge
    for (i in 3 until 45 step 3) {
        val d = (8f + 8f * abs(sin(i * 2.7f))).dp.toPx() * Pile.height[i]
        sprite(balls[i % 3], i * step - d / 2f, top(i) - d * 0.18f, d * 1.7f, d * 0.55f, 0.55f)
    }
    repeat(40) { i ->
        val col = 2 + (i * 29) % 44
        val y = top(col) + ((i * 0.6180339f) % 1f) * (size.height - top(col))
        drawCircle(Color.White.copy(alpha = 0.9f), (0.5f + (i % 3) * 0.3f).dp.toPx(), Offset(col * step, y))
    }
}

private fun DrawScope.drawBall(b: Ball, isMiddle: Boolean) {
    val d = b.r * 2f / 0.76f
    if (b.level == 1) {
        drawOval(Color(0xFF3B4778).copy(alpha = 0.28f), Offset(b.x - b.r * 1.25f, b.y + b.r * 0.62f), Size(b.r * 2.3f, b.r * 0.45f))
    }
    if (isMiddle) {
        val w = b.r * 2.3f
        val h = w * twigR.height / twigR.width
        sprite(twigL, b.x - b.r * 0.7f - w * 0.96f, b.y - b.r * 0.1f - h * 0.7f, w, h)
        sprite(twigR, b.x + b.r * 0.7f - w * 0.04f, b.y - b.r * 0.25f - h * 0.7f, w, h)
    }
    sprite(balls[b.look], b.x - d / 2f, b.y - d / 2f, d, d)
    if (b.level == 1) {
        // Snow gathered around the base
        sprite(balls[(b.look + 1) % 3], b.x - b.r * 1.15f, b.y + b.r * 0.55f, b.r * 1.1f, b.r * 0.5f)
        sprite(balls[(b.look + 2) % 3], b.x + b.r * 0.2f, b.y + b.r * 0.62f, b.r * 0.9f, b.r * 0.4f)
    }
    if (isMiddle) {
        listOf(Offset(0.04f, -0.12f) to 0.12f, Offset(-0.03f, 0.3f) to 0.1f).forEach { (p, size) ->
            val c = Offset(b.x + p.x * b.r, b.y + p.y * b.r)
            drawCircle(Color(0xFF1E1E28), b.r * size, c)
            drawCircle(Color.White.copy(alpha = 0.8f), b.r * size * 0.25f, Offset(c.x + b.r * size * 0.3f, c.y - b.r * size * 0.35f))
        }
    }
    if (b.level == 3) {
        sprite(scarf, b.x - b.r * 2.2f, b.y + b.r * 0.08f, b.r * 4.4f, b.r * 3.2f)
        rotate((b.look - 1) * 5f + 3f, Offset(b.x, b.y)) {
            sprite(face, b.x - b.r * 2f, b.y - b.r * 2f, b.r * 4f, b.r * 4f)
        }
    }
}
