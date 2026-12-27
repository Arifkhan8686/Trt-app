package com.example.cartoon

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import androidx.core.content.FileProvider
import com.example.data.local.TimelineTrackItemEntity
import java.io.File
import java.io.FileOutputStream
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Procedural 2D Horror Story Background Renderer & Frame-Share Helper.
 * All 4 spooky environments render identically in live Compose Canvas preview
 * and in Media3 MP4 exports (with bats, flickering bulbs, mist, glowing eyes, & blood moons).
 */
object CartoonHorrorRenderer {

    private const val INK = 0xFF0A0C12.toInt()

    fun drawHauntedMansionScene(canvas: Canvas, w: Float, h: Float, timeMs: Long) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = INK
            strokeWidth = max(2f, min(w, h) * 0.0045f)
            strokeJoin = Paint.Join.ROUND
        }
        val tSec = timeMs / 1000f

        // 1. Stormy dark indigo-purple sky
        paint.shader = LinearGradient(
            0f, 0f, 0f, h * 0.72f,
            intArrayOf(0xFF070914.toInt(), 0xFF141832.toInt(), 0xFF281A36.toInt()),
            floatArrayOf(0f, 0.58f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null

        // 2. Giant eerie glowing full moon
        val moonX = w * 0.74f
        val moonY = h * 0.21f
        val moonR = min(w, h) * 0.12f
        paint.shader = RadialGradient(
            moonX, moonY, moonR * 2.4f,
            intArrayOf(0x66FCA5A5, 0x227F1D1D, 0x00000000),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawCircle(moonX, moonY, moonR * 2.4f, paint)
        paint.shader = null
        paint.color = 0xFFFEE2E2.toInt()
        canvas.drawCircle(moonX, moonY, moonR, paint)
        paint.color = 0x26DC2626
        canvas.drawCircle(moonX - moonR * 0.28f, moonY - moonR * 0.18f, moonR * 0.22f, paint)
        canvas.drawCircle(moonX + moonR * 0.24f, moonY + moonR * 0.25f, moonR * 0.15f, paint)

        // 3. Distant haunted hills
        paint.color = 0xFF11131F.toInt()
        val hill = Path().apply {
            moveTo(0f, h * 0.72f)
            quadTo(w * 0.25f, h * 0.54f, w * 0.52f, h * 0.66f)
            quadTo(w * 0.78f, h * 0.52f, w, h * 0.68f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        canvas.drawPath(hill, paint)

        // 4. Crooked Gothic Haunted Mansion (Haveli) silhouette
        val mLeft = w * 0.24f
        val mRight = w * 0.72f
        val mTop = h * 0.34f
        val mBot = h * 0.73f
        paint.color = 0xFF171826.toInt()
        canvas.drawRect(mLeft, mTop, mRight, mBot, paint)
        canvas.drawRect(mLeft, mTop, mRight, mBot, stroke)

        // Left & right pointed spires
        val spireL = Path().apply {
            moveTo(mLeft - w * 0.02f, mTop + h * 0.05f)
            lineTo(mLeft + w * 0.06f, h * 0.16f)
            lineTo(mLeft + w * 0.14f, mTop + h * 0.05f)
            close()
        }
        val spireR = Path().apply {
            moveTo(mRight - w * 0.14f, mTop + h * 0.03f)
            lineTo(mRight - w * 0.06f, h * 0.13f)
            lineTo(mRight + w * 0.02f, mTop + h * 0.03f)
            close()
        }
        canvas.drawPath(spireL, paint)
        canvas.drawPath(spireR, paint)
        canvas.drawPath(spireL, stroke)
        canvas.drawPath(spireR, stroke)

        // Center gable roof
        val centerRoof = Path().apply {
            moveTo(mLeft + w * 0.10f, mTop)
            lineTo(w * 0.48f, h * 0.20f)
            lineTo(mRight - w * 0.10f, mTop)
            close()
        }
        canvas.drawPath(centerRoof, paint)
        canvas.drawPath(centerRoof, stroke)

        // Flickering eerie amber windows
        val flicker = if (sin(tSec * 7.5f) > 0.2f) 1f else 0.45f
        val winGlow = Color.argb((220 * flicker).roundToInt(), 251, 191, 36)
        val windows = listOf(
            RectF(mLeft + w * 0.05f, mTop + h * 0.08f, mLeft + w * 0.11f, mTop + h * 0.16f),
            RectF(mRight - w * 0.11f, mTop + h * 0.08f, mRight - w * 0.05f, mTop + h * 0.16f),
            RectF(w * 0.45f, mTop + h * 0.06f, w * 0.51f, mTop + h * 0.14f),
        )
        windows.forEachIndexed { idx, rect ->
            paint.color = if (idx == 1) Color.argb(180, 239, 68, 68) else winGlow
            canvas.drawRoundRect(rect, 6f, 6f, paint)
            canvas.drawLine(rect.centerX(), rect.top, rect.centerX(), rect.bottom, stroke)
            canvas.drawLine(rect.left, rect.centerY(), rect.right, rect.centerY(), stroke)
        }

        // Tall arched wooden door
        val door = RectF(w * 0.43f, h * 0.58f, w * 0.53f, mBot)
        paint.color = 0xFF0C0A09.toInt()
        canvas.drawRoundRect(door, 18f, 18f, paint)
        canvas.drawRoundRect(door, 18f, 18f, stroke)

        // 5. Bare dead tree on left edge
        drawDeadTree(canvas, w * 0.10f, h * 0.78f, min(w, h) * 0.22f)

        // 6. Ground path & drifting fog band
        paint.color = 0xFF0B0E18.toInt()
        canvas.drawRect(0f, h * 0.72f, w, h, paint)
        paint.color = 0xFF1F2333.toInt()
        val path = Path().apply {
            moveTo(w * 0.43f, h * 0.72f)
            lineTo(w * 0.53f, h * 0.72f)
            lineTo(w * 0.68f, h)
            lineTo(w * 0.28f, h)
            close()
        }
        canvas.drawPath(path, paint)

        // Animated flying bats near moon
        drawFlyingBats(canvas, w, h, tSec, count = 4)
        drawGroundMist(canvas, w, h * 0.74f, tSec)
    }

    fun drawGraveyardNightScene(canvas: Canvas, w: Float, h: Float, timeMs: Long) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = INK
            strokeWidth = max(2f, min(w, h) * 0.004f)
        }
        val tSec = timeMs / 1000f

        // Blood-tinted twilight sky
        paint.shader = LinearGradient(
            0f, 0f, 0f, h * 0.72f,
            intArrayOf(0xFF06070F.toInt(), 0xFF1C1026.toInt(), 0xFF3F1322.toInt()),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null

        // Large crimson moon
        val mx = w * 0.50f
        val my = h * 0.25f
        val mr = min(w, h) * 0.14f
        paint.shader = RadialGradient(
            mx, my, mr * 2.5f,
            intArrayOf(0x66EF4444, 0x227F1D1D, 0x00000000),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawCircle(mx, my, mr * 2.5f, paint)
        paint.shader = null
        paint.color = 0xFFFECACA.toInt()
        canvas.drawCircle(mx, my, mr, paint)

        // Rolling graveyard ground
        paint.color = 0xFF0E1117.toInt()
        val ground = Path().apply {
            moveTo(0f, h * 0.66f)
            quadTo(w * 0.30f, h * 0.60f, w * 0.60f, h * 0.67f)
            quadTo(w * 0.85f, h * 0.61f, w, h * 0.68f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        canvas.drawPath(ground, paint)

        // Iron fence pickets across horizon
        val fencePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF1E2230.toInt()
            strokeWidth = max(2.2f, w * 0.008f)
        }
        val picketCount = 14
        for (i in 0..picketCount) {
            val fx = (i.toFloat() / picketCount) * w
            val topY = h * (0.57f + (if (i % 2 == 0) 0f else 0.015f))
            canvas.drawLine(fx, topY, fx, h * 0.72f, fencePaint)
        }
        canvas.drawLine(0f, h * 0.61f, w, h * 0.61f, fencePaint)

        // Crooked tombstones with RIP crosses
        val stones = listOf(
            Triple(0.18f, 0.74f, -8f),
            Triple(0.34f, 0.76f, 6f),
            Triple(0.68f, 0.75f, -5f),
            Triple(0.84f, 0.73f, 9f),
        )
        stones.forEach { (nx, ny, tilt) ->
            val sx = w * nx
            val sy = h * ny
            val sw = min(w, h) * 0.11f
            val sh = min(w, h) * 0.16f
            canvas.save()
            canvas.translate(sx, sy)
            canvas.rotate(tilt)
            paint.color = 0xFF334155.toInt()
            val rect = RectF(-sw / 2f, -sh, sw / 2f, 0f)
            canvas.drawRoundRect(rect, sw * 0.45f, sw * 0.45f, paint)
            canvas.drawRoundRect(rect, sw * 0.45f, sw * 0.45f, stroke)
            canvas.drawLine(0f, -sh * 0.76f, 0f, -sh * 0.36f, stroke)
            canvas.drawLine(-sw * 0.22f, -sh * 0.62f, sw * 0.22f, -sh * 0.62f, stroke)
            canvas.restore()
        }

        // Glowing spooky lantern beside front stone
        val lx = w * 0.50f
        val ly = h * 0.76f
        val pulse = 0.75f + 0.25f * sin(tSec * 5f)
        paint.shader = RadialGradient(
            lx, ly, min(w, h) * 0.15f * pulse,
            intArrayOf(0xAAFB923C.toInt(), 0x33F97316, 0x00000000),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawCircle(lx, ly, min(w, h) * 0.15f * pulse, paint)
        paint.shader = null

        drawDeadTree(canvas, w * 0.08f, h * 0.74f, min(w, h) * 0.20f)
        drawDeadTree(canvas, w * 0.92f, h * 0.72f, min(w, h) * 0.18f)
        drawFlyingBats(canvas, w, h, tSec, count = 5)
        drawGroundMist(canvas, w, h * 0.76f, tSec)
    }

    fun drawDarkCorridorScene(canvas: Canvas, w: Float, h: Float, timeMs: Long) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = INK
            strokeWidth = max(2f, min(w, h) * 0.0045f)
        }
        val tSec = timeMs / 1000f

        // Outer corridor walls
        paint.color = 0xFF14161F.toInt()
        canvas.drawRect(0f, 0f, w, h, paint)

        // Perspective far wall
        val farRect = RectF(w * 0.34f, h * 0.28f, w * 0.66f, h * 0.72f)
        paint.color = 0xFF0A0B10.toInt()
        canvas.drawRect(farRect, paint)

        // Floor trapezoid
        val floor = Path().apply {
            moveTo(0f, h)
            lineTo(farRect.left, farRect.bottom)
            lineTo(farRect.right, farRect.bottom)
            lineTo(w, h)
            close()
        }
        paint.shader = LinearGradient(
            0f, farRect.bottom, 0f, h,
            intArrayOf(0xFF090A0F.toInt(), 0xFF1F2433.toInt()),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawPath(floor, paint)
        paint.shader = null

        // Ceiling trapezoid
        val ceiling = Path().apply {
            moveTo(0f, 0f)
            lineTo(farRect.left, farRect.top)
            lineTo(farRect.right, farRect.top)
            lineTo(w, 0f)
            close()
        }
        paint.color = 0xFF0D0F18.toInt()
        canvas.drawPath(ceiling, paint)

        // Perspective lines
        canvas.drawLine(0f, 0f, farRect.left, farRect.top, stroke)
        canvas.drawLine(w, 0f, farRect.right, farRect.top, stroke)
        canvas.drawLine(0f, h, farRect.left, farRect.bottom, stroke)
        canvas.drawLine(w, h, farRect.right, farRect.bottom, stroke)
        canvas.drawRect(farRect, stroke)

        // Side shadowy doors
        paint.color = 0xFF221A18.toInt()
        val leftDoor = Path().apply {
            moveTo(w * 0.08f, h * 0.30f)
            lineTo(w * 0.22f, h * 0.36f)
            lineTo(w * 0.22f, h * 0.82f)
            lineTo(w * 0.08f, h * 0.90f)
            close()
        }
        val rightDoor = Path().apply {
            moveTo(w * 0.92f, h * 0.30f)
            lineTo(w * 0.78f, h * 0.36f)
            lineTo(w * 0.78f, h * 0.82f)
            lineTo(w * 0.92f, h * 0.90f)
            close()
        }
        canvas.drawPath(leftDoor, paint)
        canvas.drawPath(rightDoor, paint)
        canvas.drawPath(leftDoor, stroke)
        canvas.drawPath(rightDoor, stroke)

        // Far glowing red crack under doorway
        val farDoor = RectF(w * 0.44f, h * 0.42f, w * 0.56f, farRect.bottom)
        paint.color = 0xFF110D10.toInt()
        canvas.drawRect(farDoor, paint)
        paint.color = 0x99EF4444.toInt()
        canvas.drawRect(farDoor.left, farDoor.bottom - 5f, farDoor.right, farDoor.bottom + 2f, paint)

        // Flickering hanging ceiling bulb
        val flicker = if ((sin(tSec * 9f) * sin(tSec * 21f)) > -0.45f) 1f else 0.18f
        val bulbX = w * 0.50f
        val bulbY = h * 0.18f
        canvas.drawLine(bulbX, 0f, bulbX, bulbY, stroke)
        paint.shader = RadialGradient(
            bulbX, bulbY + 8f, min(w, h) * 0.45f,
            intArrayOf(
                Color.argb((175 * flicker).roundToInt(), 254, 240, 138),
                Color.argb((60 * flicker).roundToInt(), 251, 191, 36),
                0x00000000,
            ),
            floatArrayOf(0f, 0.35f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawCircle(bulbX, bulbY + 8f, min(w, h) * 0.45f, paint)
        paint.shader = null
        paint.color = Color.argb((255 * flicker).roundToInt(), 254, 249, 195)
        canvas.drawCircle(bulbX, bulbY, max(5f, min(w, h) * 0.02f), paint)

        // Corner cobweb
        val webPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0x55CBD5E1
            strokeWidth = 1.6f
        }
        for (i in 0..4) {
            val ang = (i * 0.36f)
            canvas.drawLine(0f, 0f, cos(ang) * w * 0.22f, sin(ang) * h * 0.26f, webPaint)
        }
        canvas.drawArc(RectF(-w * 0.14f, -h * 0.14f, w * 0.14f, h * 0.14f), 0f, 90f, false, webPaint)
        canvas.drawArc(RectF(-w * 0.20f, -h * 0.20f, w * 0.20f, h * 0.20f), 0f, 90f, false, webPaint)
    }

    fun drawAbandonedWellScene(canvas: Canvas, w: Float, h: Float, timeMs: Long) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = INK
            strokeWidth = max(2f, min(w, h) * 0.0045f)
        }
        val tSec = timeMs / 1000f

        // Eerie teal-green midnight forest sky
        paint.shader = LinearGradient(
            0f, 0f, 0f, h * 0.72f,
            intArrayOf(0xFF040A0E.toInt(), 0xFF0C1E26.toInt(), 0xFF16322C.toInt()),
            floatArrayOf(0f, 0.6f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null

        // Pale misty moon
        val mx = w * 0.25f
        val my = h * 0.20f
        val mr = min(w, h) * 0.095f
        paint.color = 0xFFCCFBF1.toInt()
        canvas.drawCircle(mx, my, mr, paint)

        // Spooky forest silhouettes behind
        paint.color = 0xFF0A1416.toInt()
        for (i in 0..6) {
            val tx = w * (0.06f + i * 0.15f)
            canvas.drawRect(tx - w * 0.02f, h * 0.18f, tx + w * 0.02f, h * 0.76f, paint)
        }

        // Ground
        paint.color = 0xFF091112.toInt()
        canvas.drawRect(0f, h * 0.70f, w, h, paint)

        // Ancient circular stone well
        val wellX = w * 0.52f
        val wellY = h * 0.72f
        val wellW = min(w, h) * 0.42f
        val wellH = min(w, h) * 0.26f
        // Wooden canopy posts
        paint.color = 0xFF3E2723.toInt()
        canvas.drawRect(wellX - wellW * 0.46f, wellY - wellH * 1.45f, wellX - wellW * 0.36f, wellY, paint)
        canvas.drawRect(wellX + wellW * 0.36f, wellY - wellH * 1.45f, wellX + wellW * 0.46f, wellY, paint)
        val canopy = Path().apply {
            moveTo(wellX - wellW * 0.62f, wellY - wellH * 1.32f)
            lineTo(wellX, wellY - wellH * 1.75f)
            lineTo(wellX + wellW * 0.62f, wellY - wellH * 1.32f)
            close()
        }
        canvas.drawPath(canopy, paint)
        canvas.drawPath(canopy, stroke)

        // Stone wall body
        paint.color = 0xFF334155.toInt()
        val body = RectF(wellX - wellW * 0.5f, wellY - wellH * 0.3f, wellX + wellW * 0.5f, wellY + wellH * 0.5f)
        canvas.drawRoundRect(body, 14f, 14f, paint)
        canvas.drawRoundRect(body, 14f, 14f, stroke)
        // Dark eerie shaft mouth
        paint.color = 0xFF020617.toInt()
        canvas.drawOval(RectF(wellX - wellW * 0.48f, wellY - wellH * 0.45f, wellX + wellW * 0.48f, wellY - wellH * 0.12f), paint)
        // Glowing spooky green aura rising from well
        val wellPulse = 0.7f + 0.3f * sin(tSec * 2.8f)
        paint.shader = RadialGradient(
            wellX, wellY - wellH * 0.28f, wellW * 0.72f * wellPulse,
            intArrayOf(0x664ADE80, 0x220D9488, 0x00000000),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawCircle(wellX, wellY - wellH * 0.28f, wellW * 0.72f * wellPulse, paint)
        paint.shader = null

        // Blinking red eyes peeking from dark right bush
        val blinkOpen = (tSec % 3.2f) < 2.8f
        if (blinkOpen) {
            paint.color = 0xFFEF4444.toInt()
            canvas.drawCircle(w * 0.84f, h * 0.68f, max(3f, min(w, h) * 0.011f), paint)
            canvas.drawCircle(w * 0.88f, h * 0.68f, max(3f, min(w, h) * 0.011f), paint)
        }

        // Eerie fireflies
        for (i in 0..7) {
            val fx = w * (0.15f + (i * 0.11f)) + sin(tSec * (1.5f + i * 0.2f) + i) * w * 0.04f
            val fy = h * (0.45f + (i % 3) * 0.12f) + cos(tSec * 1.8f + i) * h * 0.03f
            paint.color = Color.argb(180, 163, 230, 53)
            canvas.drawCircle(fx, fy, max(2.2f, min(w, h) * 0.008f), paint)
        }
        drawGroundMist(canvas, w, h * 0.76f, tSec)
    }

    private fun drawDeadTree(canvas: Canvas, baseX: Float, baseY: Float, size: Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF0A0C12.toInt()
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeWidth = max(6f, size * 0.12f)
        }
        canvas.drawLine(baseX, baseY, baseX + size * 0.08f, baseY - size * 1.1f, paint)
        paint.strokeWidth = max(3.5f, size * 0.06f)
        canvas.drawLine(baseX + size * 0.04f, baseY - size * 0.6f, baseX - size * 0.35f, baseY - size * 0.95f, paint)
        canvas.drawLine(baseX + size * 0.06f, baseY - size * 0.75f, baseX + size * 0.42f, baseY - size * 1.08f, paint)
        canvas.drawLine(baseX + size * 0.07f, baseY - size * 1.0f, baseX - size * 0.20f, baseY - size * 1.32f, paint)
    }

    private fun drawFlyingBats(canvas: Canvas, w: Float, h: Float, tSec: Float, count: Int) {
        val batPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0xFF090B11.toInt()
            strokeWidth = max(2f, min(w, h) * 0.006f)
            strokeCap = Paint.Cap.ROUND
        }
        for (i in 0 until count) {
            val bx = ((tSec * (26f + i * 7f) + i * w * 0.22f) % (w * 1.2f)) - w * 0.1f
            val by = h * (0.14f + (i % 3) * 0.08f) + sin(tSec * 4.5f + i) * h * 0.02f
            val flap = sin(tSec * 14f + i * 2f) * min(w, h) * 0.018f
            val wing = max(8f, min(w, h) * 0.032f)
            val path = Path().apply {
                moveTo(bx - wing, by - flap)
                quadTo(bx - wing * 0.4f, by - wing * 0.55f, bx, by)
                quadTo(bx + wing * 0.4f, by - wing * 0.55f, bx + wing, by - flap)
            }
            canvas.drawPath(path, batPaint)
        }
    }

    private fun drawGroundMist(canvas: Canvas, w: Float, centerY: Float, tSec: Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0..2) {
            val drift = sin(tSec * (0.4f + i * 0.12f) + i * 1.6f) * w * 0.12f
            paint.color = Color.argb(46 + i * 12, 203, 213, 225)
            canvas.drawOval(
                RectF(
                    w * 0.5f + drift - w * 0.65f,
                    centerY - 26f + i * 18f,
                    w * 0.5f + drift + w * 0.65f,
                    centerY + 42f + i * 18f,
                ),
                paint,
            )
        }
    }

    /**
     * Renders the active 2D cartoon frame into a cached PNG and launches Android's
     * FileProvider-backed ACTION_SEND share sheet for instant WhatsApp/Reels/Shorts sharing.
     */
    fun shareCurrentSceneFrame(
        context: Context,
        scene: CartoonSceneSpec,
        playheadMs: Long,
        audioItems: List<TimelineTrackItemEntity>,
        aspectRatioFloat: Float,
        targetPackageName: String? = null,
    ): Boolean {
        return runCatching {
            val safeRatio = aspectRatioFloat.coerceIn(0.56f, 1.78f)
            val outW = if (safeRatio >= 1f) 1280 else 720
            val outH = (outW / safeRatio).roundToInt().coerceIn(540, 1440)
            val bmp = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            CartoonRenderer.drawCartoonFrame(
                canvas = canvas,
                width = outW.toFloat(),
                height = outH.toFloat(),
                backgroundStyle = scene.backgroundStyle,
                layers = scene.layers,
                globalTimeMs = playheadMs,
                audioItems = audioItems,
                context = context,
                selectedLayerId = null,
                showKeyframePath = false,
                drawBackground = true,
                applyCameraTransform = true,
                showCameraFrameOverlay = false,
                sceneFx = scene.toFxConfig(),
                sceneDurationMs = scene.durationMs,
            )

            val dir = File(context.cacheDir, "shared_frames")
            if (!dir.exists()) dir.mkdirs()
            val outFile = File(dir, "nccpro_cartoon_${System.currentTimeMillis()}.png")
            FileOutputStream(outFile).use { fos ->
                bmp.compress(Bitmap.CompressFormat.PNG, 95, fos)
            }
            bmp.recycle()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile,
            )
            val caption = "${scene.name} · Made with NCC PRO\n#NCCPRO #ARIFSKP #Cartoon #HorrorStory"
            val baseIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, caption)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (targetPackageName != null) {
                val direct = Intent(baseIntent).apply { setPackage(targetPackageName) }
                if (runCatching { context.startActivity(direct) }.isSuccess) return@runCatching true
            }
            val chooser = Intent.createChooser(baseIntent, "Share Cartoon Frame").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }
}
