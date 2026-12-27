package com.example.cartoon

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Procedural weather & atmosphere particle effects rendered identically
 * in both live Compose Canvas preview and Media3 MP4 exports.
 */
enum class CartoonWeatherFx(
    val id: String,
    val label: String,
    val badge: String,
    val accentArgb: Long,
) {
    NONE("none", "Clear / None", "Off", 0xFF64748BL),
    RAIN("rain", "Rain / बारिश", "Rain", 0xFF38BDF8L),
    SNOW("snow", "Snow / बर्फ", "Snow", 0xFFE2E8F0L),
    FIRE_SPARKS("fire_sparks", "Fire Sparks", "Fire", 0xFFFF6B35L),
    FOG_MIST("fog_mist", "Fog / कोहरा", "Fog", 0xFF94A3B8L),
    CONFETTI_RANG("confetti_rang", "Holi / Confetti", "Rang", 0xFFF472B6L),
    SUNBEAMS("sunbeams", "Sunbeams / धूप", "Sun", 0xFFFACC15L),
    LIGHTNING("lightning", "Storm Flash", "Bolt", 0xFF60A5FAL),
    HEARTS_LOVE("hearts_love", "Floating Hearts", "Love", 0xFFFB7185L),
    DUST_WIND("dust_wind", "Wind & Leaves", "Wind", 0xFF86EFACL);

    companion object {
        fun fromId(id: String?): CartoonWeatherFx =
            entries.firstOrNull { it.id == id } ?: NONE
    }
}

/**
 * Cinematic lighting & color-grading moods applied over the full 2D cartoon frame.
 */
enum class CartoonLightingMood(
    val id: String,
    val label: String,
    val tintArgb: Long,
    val vignetteAlpha: Float,
    val accentArgb: Long,
) {
    NORMAL("normal", "Day Normal", 0x00000000L, 0.0f, 0xFF38BDF8L),
    GOLDEN_HOUR("golden_hour", "Golden Sunset", 0x33FF9800L, 0.18f, 0xFFFB923CL),
    NIGHT_BLUE("night_blue", "Night Blue", 0x550F1E4AL, 0.34f, 0xFF6366F1L),
    HORROR_DARK("horror_dark", "Horror Dark", 0x6E070A10L, 0.58f, 0xFFEF4444L),
    WARM_VINTAGE("warm_vintage", "Comic Vintage", 0x2B92400EL, 0.26f, 0xFFF5C542L),
    NEON_CYBER("neon_cyber", "Neon Glow", 0x2C7C3AEDL, 0.28f, 0xFF22D3EEL);

    companion object {
        fun fromId(id: String?): CartoonLightingMood =
            entries.firstOrNull { it.id == id } ?: NORMAL
    }
}

/**
 * Scene transition effects used both during multi-scene Storyboard playback
 * and at scene boundaries in rendered cartoon MP4s.
 */
enum class CartoonSceneTransition(
    val id: String,
    val label: String,
    val accentArgb: Long,
) {
    CUT("cut", "Direct Cut", 0xFF64748BL),
    FADE_BLACK("fade_black", "Fade Black", 0xFF94A3B8L),
    FLASH_WHITE("flash_white", "Flash White", 0xFFE2E8F0L),
    CIRCLE_IRIS("circle_iris", "Cartoon Iris", 0xFFF5C542L),
    SLIDE_CURTAIN("slide_curtain", "Stage Curtain", 0xFFFF3B5CL);

    companion object {
        fun fromId(id: String?): CartoonSceneTransition =
            entries.firstOrNull { it.id == id } ?: CUT
    }
}

/**
 * Compact bundle representing a scene's active Atmosphere VFX, Lighting Mood, and Transition.
 */
data class CartoonFxConfig(
    val weatherFx: CartoonWeatherFx = CartoonWeatherFx.NONE,
    val lightingMood: CartoonLightingMood = CartoonLightingMood.NORMAL,
    val fxIntensity: Float = 0.75f,
    val transition: CartoonSceneTransition = CartoonSceneTransition.CUT,
    val transitionDurationMs: Long = 600L,
    val speedLines: Boolean = false,
    val cameraShake: Boolean = false,
    val cinemaBars: Boolean = false,
) {
    val hasVisualFx: Boolean
        get() = weatherFx != CartoonWeatherFx.NONE ||
            lightingMood != CartoonLightingMood.NORMAL ||
            speedLines || cameraShake || cinemaBars
}

/**
 * Procedural 2D Canvas renderer for weather particles, lighting mood color grading,
 * and classic cartoon scene transitions. Deterministic per timestamp so live preview
 * and Media3 MP4 export produce frame-accurate identical visuals.
 */
object CartoonEffectsRenderer {

    private fun hash01(seed: Int): Float {
        val x = sin(seed * 12.9898f + 78.233f) * 43758.5453f
        return x - kotlin.math.floor(x)
    }

    fun drawLightingMood(
        canvas: Canvas,
        width: Float,
        height: Float,
        mood: CartoonLightingMood,
        intensity: Float = 0.75f,
    ) {
        if (mood == CartoonLightingMood.NORMAL || width <= 1f || height <= 1f) return
        val k = intensity.coerceIn(0.15f, 1.0f)
        val rawTint = mood.tintArgb.toInt()
        val tintAlpha = (Color.alpha(rawTint) * k).roundToInt().coerceIn(0, 220)
        if (tintAlpha > 0) {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(
                    tintAlpha,
                    Color.red(rawTint),
                    Color.green(rawTint),
                    Color.blue(rawTint),
                )
            }
            canvas.drawRect(0f, 0f, width, height, paint)
        }

        val vigAlpha = (255f * mood.vignetteAlpha * k).roundToInt().coerceIn(0, 230)
        if (vigAlpha > 0) {
            val radius = hypot(width.toDouble(), height.toDouble()).toFloat() * 0.56f
            val vigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    width * 0.5f,
                    height * 0.48f,
                    max(radius, 1f),
                    intArrayOf(
                        Color.TRANSPARENT,
                        Color.argb((vigAlpha * 0.35f).roundToInt(), 4, 6, 14),
                        Color.argb(vigAlpha, 4, 6, 14),
                    ),
                    floatArrayOf(0.45f, 0.78f, 1.0f),
                    Shader.TileMode.CLAMP,
                )
            }
            canvas.drawRect(0f, 0f, width, height, vigPaint)
        }
    }

    fun drawAtmosphereFx(
        canvas: Canvas,
        width: Float,
        height: Float,
        fx: CartoonWeatherFx,
        intensity: Float,
        timeMs: Long,
    ) {
        if (fx == CartoonWeatherFx.NONE || width <= 1f || height <= 1f) return
        val k = intensity.coerceIn(0.1f, 1.0f)
        val tSec = timeMs / 1000f

        when (fx) {
            CartoonWeatherFx.NONE -> Unit
            CartoonWeatherFx.RAIN -> drawRain(canvas, width, height, k, tSec)
            CartoonWeatherFx.SNOW -> drawSnow(canvas, width, height, k, tSec)
            CartoonWeatherFx.FIRE_SPARKS -> drawFireSparks(canvas, width, height, k, tSec)
            CartoonWeatherFx.FOG_MIST -> drawFogMist(canvas, width, height, k, tSec)
            CartoonWeatherFx.CONFETTI_RANG -> drawConfettiRang(canvas, width, height, k, tSec)
            CartoonWeatherFx.SUNBEAMS -> drawSunbeams(canvas, width, height, k, tSec)
            CartoonWeatherFx.LIGHTNING -> drawLightningStorm(canvas, width, height, k, tSec)
            CartoonWeatherFx.HEARTS_LOVE -> drawFloatingHearts(canvas, width, height, k, tSec)
            CartoonWeatherFx.DUST_WIND -> drawDustAndLeaves(canvas, width, height, k, tSec)
        }
    }

    private fun drawRain(canvas: Canvas, w: Float, h: Float, k: Float, tSec: Float) {
        val count = (36 + (k * 54f)).roundToInt()
        val dropPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb((120 + k * 90f).roundToInt().coerceIn(80, 230), 186, 230, 253)
            strokeWidth = max(1.6f, min(w, h) * 0.004f)
            strokeCap = Paint.Cap.ROUND
        }
        val splashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.argb((90 + k * 80f).roundToInt().coerceIn(60, 190), 224, 242, 254)
            strokeWidth = max(1.2f, min(w, h) * 0.003f)
        }
        val dx = -w * 0.032f
        val dy = h * 0.088f
        for (i in 0 until count) {
            val speed = 0.85f + hash01(i * 3 + 7) * 0.9f
            val baseX = hash01(i * 5 + 11) * (w * 1.25f)
            val progress = ((tSec * speed + hash01(i * 7 + 3)) % 1.0f + 1.0f) % 1.0f
            val x = (baseX - progress * w * 0.28f) % (w * 1.1f)
            val y = progress * (h + dy) - dy
            canvas.drawLine(x, y, x + dx, y + dy, dropPaint)
            if (progress > 0.84f && i % 4 == 0) {
                val r = ((progress - 0.84f) / 0.16f) * min(w, h) * 0.035f
                canvas.drawOval(RectF(x - r, h * 0.90f - r * 0.3f, x + r, h * 0.90f + r * 0.3f), splashPaint)
            }
        }
    }

    private fun drawSnow(canvas: Canvas, w: Float, h: Float, k: Float, tSec: Float) {
        val count = (26 + (k * 44f)).roundToInt()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until count) {
            val speed = 0.16f + hash01(i * 11 + 5) * 0.22f
            val prog = ((tSec * speed + hash01(i * 13 + 2)) % 1.0f + 1.0f) % 1.0f
            val sway = sin(tSec * (1.2f + hash01(i + 1) * 1.6f) + i) * w * 0.03f
            val x = (hash01(i * 7 + 19) * w + sway + w) % w
            val y = prog * h
            val r = max(2.2f, min(w, h) * (0.006f + hash01(i * 3 + 17) * 0.011f))
            paint.color = Color.argb((150 + hash01(i) * 90f).roundToInt().coerceIn(110, 245), 241, 245, 249)
            canvas.drawCircle(x, y, r, paint)
        }
    }

    private fun drawFireSparks(canvas: Canvas, w: Float, h: Float, k: Float, tSec: Float) {
        val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, h, 0f, h * 0.48f,
                intArrayOf(
                    Color.argb((95 * k).roundToInt(), 255, 107, 53),
                    Color.argb((38 * k).roundToInt(), 255, 183, 3),
                    Color.TRANSPARENT,
                ),
                floatArrayOf(0f, 0.45f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, h * 0.48f, w, h, glow)

        val count = (20 + (k * 36f)).roundToInt()
        val emberPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until count) {
            val speed = 0.28f + hash01(i * 5 + 3) * 0.48f
            val prog = ((tSec * speed + hash01(i * 9 + 1)) % 1.0f + 1.0f) % 1.0f
            val sway = sin(tSec * 3.2f + i * 1.3f) * w * 0.04f
            val x = (hash01(i * 17 + 4) * w + sway + w) % w
            val y = h * (1.02f - prog * 0.92f)
            val alpha = ((1f - prog) * 235f * k).roundToInt().coerceIn(0, 255)
            val isYellow = i % 3 == 0
            emberPaint.color = if (isYellow) {
                Color.argb(alpha, 253, 224, 71)
            } else {
                Color.argb(alpha, 251, 113, 45)
            }
            val r = max(2f, min(w, h) * (0.006f + (1f - prog) * 0.011f))
            canvas.drawCircle(x, y, r, emberPaint)
        }
    }

    private fun drawFogMist(canvas: Canvas, w: Float, h: Float, k: Float, tSec: Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (band in 0..4) {
            val drift = sin(tSec * (0.28f + band * 0.08f) + band * 1.7f) * w * 0.16f
            val cy = h * (0.36f + band * 0.15f)
            val rx = w * (0.58f + (band % 2) * 0.18f)
            val ry = h * (0.14f + (band % 3) * 0.04f)
            val alpha = ((52 + band * 14) * k).roundToInt().coerceIn(22, 130)
            paint.color = Color.argb(alpha, 226, 232, 240)
            canvas.drawOval(RectF(w * 0.5f + drift - rx, cy - ry, w * 0.5f + drift + rx, cy + ry), paint)
        }
    }

    private fun drawConfettiRang(canvas: Canvas, w: Float, h: Float, k: Float, tSec: Float) {
        val palette = intArrayOf(
            0xFFF43F5E.toInt(),
            0xFFFACC15.toInt(),
            0xFF22C55E.toInt(),
            0xFF38BDF8.toInt(),
            0xFFA855F7.toInt(),
            0xFFFB923C.toInt(),
        )
        val count = (24 + (k * 40f)).roundToInt()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until count) {
            val speed = 0.18f + hash01(i * 3 + 9) * 0.3f
            val prog = ((tSec * speed + hash01(i * 11 + 6)) % 1.0f + 1.0f) % 1.0f
            val sway = sin(tSec * 2.4f + i * 0.9f) * w * 0.045f
            val x = (hash01(i * 19 + 2) * w + sway + w) % w
            val y = prog * h
            val col = palette[i % palette.size]
            paint.color = Color.argb((170 + 70 * k).roundToInt().coerceIn(100, 245), Color.red(col), Color.green(col), Color.blue(col))
            val sz = max(4f, min(w, h) * (0.012f + hash01(i + 5) * 0.012f))
            canvas.save()
            canvas.translate(x, y)
            canvas.rotate(tSec * 90f * (if (i % 2 == 0) 1f else -1f) + i * 33f)
            if (i % 3 == 0) {
                canvas.drawCircle(0f, 0f, sz * 0.65f, paint)
            } else {
                canvas.drawRoundRect(RectF(-sz * 0.7f, -sz * 0.38f, sz * 0.7f, sz * 0.38f), 2f, 2f, paint)
            }
            canvas.restore()
        }
    }

    private fun drawSunbeams(canvas: Canvas, w: Float, h: Float, k: Float, tSec: Float) {
        val pulse = 0.85f + 0.15f * sin(tSec * 1.4f)
        val beamAlpha = (68f * k * pulse).roundToInt().coerceIn(16, 110)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0..3) {
            val topX = w * (0.05f + i * 0.24f)
            val spread = w * (0.12f + (i % 2) * 0.04f)
            val path = Path().apply {
                moveTo(topX, 0f)
                lineTo(topX + spread, 0f)
                lineTo(topX + spread + w * 0.28f, h)
                lineTo(topX + w * 0.12f, h)
                close()
            }
            paint.shader = LinearGradient(
                topX, 0f, topX + w * 0.24f, h,
                intArrayOf(
                    Color.argb(beamAlpha, 254, 240, 138),
                    Color.argb((beamAlpha * 0.28f).roundToInt(), 251, 191, 36),
                    Color.TRANSPARENT,
                ),
                floatArrayOf(0f, 0.52f, 1f),
                Shader.TileMode.CLAMP,
            )
            canvas.drawPath(path, paint)
        }
    }

    private fun drawLightningStorm(canvas: Canvas, w: Float, h: Float, k: Float, tSec: Float) {
        drawRain(canvas, w, h, k * 0.72f, tSec)
        val cycle = (tSec % 2.8f)
        val flashStrength = when {
            cycle in 0.05f..0.18f -> 1f
            cycle in 0.26f..0.34f -> 0.72f
            else -> 0f
        }
        if (flashStrength > 0f) {
            val flashAlpha = (145f * flashStrength * k).roundToInt().coerceIn(0, 210)
            canvas.drawColor(Color.argb(flashAlpha, 219, 234, 254))
            val boltPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                color = Color.argb((240 * flashStrength).roundToInt(), 248, 250, 252)
                strokeWidth = max(3f, min(w, h) * 0.012f)
                strokeJoin = Paint.Join.ROUND
                strokeCap = Paint.Cap.ROUND
            }
            val startX = w * 0.64f
            val bolt = Path().apply {
                moveTo(startX, 0f)
                lineTo(startX - w * 0.06f, h * 0.22f)
                lineTo(startX + w * 0.03f, h * 0.26f)
                lineTo(startX - w * 0.08f, h * 0.54f)
                lineTo(startX - w * 0.01f, h * 0.56f)
                lineTo(startX - w * 0.09f, h * 0.80f)
            }
            canvas.drawPath(bolt, boltPaint)
        }
    }

    private fun drawFloatingHearts(canvas: Canvas, w: Float, h: Float, k: Float, tSec: Float) {
        val count = (10 + (k * 16f)).roundToInt()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until count) {
            val speed = 0.16f + hash01(i * 7 + 5) * 0.18f
            val prog = ((tSec * speed + hash01(i * 13 + 3)) % 1.0f + 1.0f) % 1.0f
            val sway = sin(tSec * 2.2f + i * 1.4f) * w * 0.035f
            val x = (hash01(i * 11 + 8) * w + sway + w) % w
            val y = h * (0.98f - prog * 0.92f)
            val sz = max(8f, min(w, h) * (0.025f + hash01(i + 2) * 0.022f))
            val alpha = (sin(prog * Math.PI).toFloat() * 230f * k).roundToInt().coerceIn(0, 240)
            paint.color = if (i % 2 == 0) {
                Color.argb(alpha, 251, 113, 133)
            } else {
                Color.argb(alpha, 244, 63, 94)
            }
            val heart = Path().apply {
                moveTo(x, y + sz * 0.45f)
                cubicTo(x - sz * 0.95f, y - sz * 0.1f, x - sz * 0.52f, y - sz * 0.85f, x, y - sz * 0.25f)
                cubicTo(x + sz * 0.52f, y - sz * 0.85f, x + sz * 0.95f, y - sz * 0.1f, x, y + sz * 0.45f)
                close()
            }
            canvas.drawPath(heart, paint)
        }
    }

    private fun drawDustAndLeaves(canvas: Canvas, w: Float, h: Float, k: Float, tSec: Float) {
        val streakPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb((80 * k).roundToInt().coerceIn(25, 130), 226, 232, 240)
            strokeWidth = max(1.4f, min(w, h) * 0.003f)
            strokeCap = Paint.Cap.ROUND
        }
        val leafPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val count = (14 + (k * 20f)).roundToInt()
        for (i in 0 until count) {
            val speed = 0.35f + hash01(i * 3 + 1) * 0.45f
            val prog = ((tSec * speed + hash01(i * 7 + 2)) % 1.0f + 1.0f) % 1.0f
            val x = prog * (w * 1.2f) - w * 0.1f
            val y = hash01(i * 11 + 4) * h + sin(tSec * 2.8f + i) * h * 0.04f
            if (i % 2 == 0) {
                canvas.drawLine(x, y, x + w * 0.11f, y - h * 0.01f, streakPaint)
            } else {
                leafPaint.color = if (i % 4 == 1) {
                    Color.argb((200 * k).roundToInt(), 74, 222, 128)
                } else {
                    Color.argb((190 * k).roundToInt(), 217, 119, 6)
                }
                val sz = max(4f, min(w, h) * 0.016f)
                canvas.save()
                canvas.translate(x, y)
                canvas.rotate(tSec * 140f + i * 40f)
                canvas.drawOval(RectF(-sz, -sz * 0.45f, sz, sz * 0.45f), leafPaint)
                canvas.restore()
            }
        }
    }

    /**
     * Draws scene enter/exit transition effects (Fade Black, Flash White, Classic Cartoon Circle Iris,
     * Stage Curtain) driven directly by scene playback timestamp.
     */
    fun drawSceneTransition(
        canvas: Canvas,
        width: Float,
        height: Float,
        transition: CartoonSceneTransition,
        transitionDurationMs: Long,
        globalTimeMs: Long,
        sceneDurationMs: Long,
    ) {
        if (transition == CartoonSceneTransition.CUT || width <= 1f || height <= 1f) return
        val dur = transitionDurationMs.coerceIn(250L, 1_500L)
        if (sceneDurationMs <= dur * 2L) return

        // Progress = 0f (fully covered) -> 1f (fully visible)
        val cover = when {
            globalTimeMs < dur -> 1f - (globalTimeMs.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
            globalTimeMs > sceneDurationMs - dur -> ((globalTimeMs - (sceneDurationMs - dur)).toFloat() / dur.toFloat()).coerceIn(0f, 1f)
            else -> 0f
        }
        if (cover <= 0.005f) return

        val smooth = cover * cover * (3f - 2f * cover)
        when (transition) {
            CartoonSceneTransition.CUT -> Unit
            CartoonSceneTransition.FADE_BLACK -> {
                canvas.drawColor(Color.argb((smooth * 255f).roundToInt().coerceIn(0, 255), 5, 7, 12))
            }
            CartoonSceneTransition.FLASH_WHITE -> {
                canvas.drawColor(Color.argb((smooth * 255f).roundToInt().coerceIn(0, 255), 248, 250, 252))
            }
            CartoonSceneTransition.CIRCLE_IRIS -> {
                val maxR = hypot(width.toDouble(), height.toDouble()).toFloat() * 0.62f
                val openR = maxR * (1f - smooth)
                val irisPath = Path().apply {
                    fillType = Path.FillType.EVEN_ODD
                    addRect(0f, 0f, width, height, Path.Direction.CW)
                    if (openR > 2f) {
                        addCircle(width * 0.5f, height * 0.5f, openR, Path.Direction.CW)
                    }
                }
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(255, 6, 8, 14)
                }
                canvas.drawPath(irisPath, paint)
                if (openR > 2f) {
                    val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        color = Color.argb(200, 245, 197, 66)
                        strokeWidth = max(3f, min(width, height) * 0.008f)
                    }
                    canvas.drawCircle(width * 0.5f, height * 0.5f, openR, ring)
                }
            }
            CartoonSceneTransition.SLIDE_CURTAIN -> {
                val halfW = (width * 0.52f) * smooth
                val curtainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(127, 29, 29)
                }
                val trimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(245, 197, 66)
                }
                canvas.drawRect(0f, 0f, halfW, height, curtainPaint)
                canvas.drawRect(width - halfW, 0f, width, height, curtainPaint)
                val trimW = max(3f, width * 0.01f)
                canvas.drawRect(abs(halfW - trimW), 0f, halfW, height, trimPaint)
                canvas.drawRect(width - halfW, 0f, min(width, width - halfW + trimW), height, trimPaint)
            }
        }
    }
}
