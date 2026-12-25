package com.example.studyos.ui.launcher

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.RectF
import android.util.Base64
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.sin

private const val LEFT = -0.27f
private const val RIGHT = 0.37f
private const val TOP = -0.45f
private const val BOTTOM = -0.02f
private const val COLS = 24
private const val ROWS = 16

private fun decode(parts: Array<String>): Bitmap {
    val bytes = Base64.decode(parts.joinToString(""), Base64.DEFAULT)
    return BitmapFactory.decodeByteArray(bytes, 0, bytes.size).apply { setHasMipMap(true) }
}

private val bodyArt by lazy { decode(SantaCapArt.BODY) }
private val brimArt by lazy { decode(SantaCapArt.BRIM) }
private val pomArt by lazy { decode(SantaCapArt.POM) }
private val capPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

// 0 where the cap sits on the head, 1 at the loose tip
private fun looseness(x: Float): Float {
    val t = ((x - 0.05f) / 0.23f).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

internal fun DrawScope.drawSantaCap(head: Offset, w: Float, h: Float, phase: Float) {
    val t = phase * 2f * Math.PI.toFloat()
    val swing = sin(t)
    val dx = swing * w * 0.040f
    val dy = -swing * swing * h * 0.033f

    val verts = FloatArray((COLS + 1) * (ROWS + 1) * 2)
    var i = 0
    for (row in 0..ROWS) {
        for (col in 0..COLS) {
            val fx = LEFT + (RIGHT - LEFT) * col / COLS
            val fy = TOP + (BOTTOM - TOP) * row / ROWS
            val loose = looseness(fx)
            verts[i++] = head.x + w * fx + dx * loose
            verts[i++] = head.y + h * fy + dy * loose
        }
    }

    val rect = RectF(head.x + w * LEFT, head.y + h * TOP, head.x + w * RIGHT, head.y + h * BOTTOM)
    val pomRect = RectF(rect).apply { offset(dx * looseness(0.262f), dy * looseness(0.262f)) }

    drawIntoCanvas { canvas ->
        val native = canvas.nativeCanvas
        native.drawBitmapMesh(bodyArt, COLS, ROWS, verts, 0, null, 0, capPaint)
        native.drawBitmap(brimArt, null, rect, capPaint)
        native.drawBitmap(pomArt, null, pomRect, capPaint)
    }

    // A little snow drifting past
    repeat(6) { n ->
        val fall = (phase + n * 0.375f) % 1f
        val alpha = sin(fall * Math.PI.toFloat()).coerceIn(0f, 1f)
        drawCircle(
            Color.White.copy(alpha = 0.7f * alpha),
            h * (0.006f + 0.002f * (n % 3)),
            Offset(head.x + w * (-0.34f + 0.13f * n), head.y + h * (-0.45f + 0.42f * fall))
        )
    }
}
