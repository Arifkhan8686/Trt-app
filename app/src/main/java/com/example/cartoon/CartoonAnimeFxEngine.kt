package com.example.cartoon

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * 1-tap full-scene "Director Vibes" presets that instantly transform mood, weather,
 * background, action camera FX (Speed Lines / Shake / Cinema Bars), and comic energy.
 */
enum class CartoonDirectorPreset(
    val id: String,
    val label: String,
    val badge: String,
    val backgroundStyle: CartoonBackgroundStyle,
    val weatherFx: CartoonWeatherFx,
    val lightingMood: CartoonLightingMood,
    val transition: CartoonSceneTransition,
    val speedLines: Boolean,
    val cameraShake: Boolean,
    val cinemaBars: Boolean,
    val characterAnim: CartoonAnimationType,
    val characterExpr: CartoonExpression,
    val popStickerText: String?,
    val popStickerColorArgb: Long,
    val accentArgb: Long,
) {
    HORROR_SCARE(
        id = "horror_scare",
        label = "Horror Scare",
        badge = "BOO!",
        backgroundStyle = CartoonBackgroundStyle.HAUNTED_MANSION,
        weatherFx = CartoonWeatherFx.FOG_MIST,
        lightingMood = CartoonLightingMood.HORROR_DARK,
        transition = CartoonSceneTransition.FLASH_WHITE,
        speedLines = true,
        cameraShake = true,
        cinemaBars = true,
        characterAnim = CartoonAnimationType.SHAKE_REACTION,
        characterExpr = CartoonExpression.SCARED,
        popStickerText = "BHUT!",
        popStickerColorArgb = 0xFFEF4444L,
        accentArgb = 0xFFEF4444L,
    ),
    ACTION_CHASE(
        id = "action_chase",
        label = "Action Chase",
        badge = "FAST",
        backgroundStyle = CartoonBackgroundStyle.CITY_STREET,
        weatherFx = CartoonWeatherFx.DUST_WIND,
        lightingMood = CartoonLightingMood.GOLDEN_HOUR,
        transition = CartoonSceneTransition.SLIDE_CURTAIN,
        speedLines = true,
        cameraShake = true,
        cinemaBars = false,
        characterAnim = CartoonAnimationType.RUN,
        characterExpr = CartoonExpression.SURPRISED,
        popStickerText = "RUN!",
        popStickerColorArgb = 0xFFF59E0BL,
        accentArgb = 0xFFF59E0BL,
    ),
    COMEDY_PUNCH(
        id = "comedy_punch",
        label = "Comedy Punch",
        badge = "FUN",
        backgroundStyle = CartoonBackgroundStyle.VILLAGE_HILLS,
        weatherFx = CartoonWeatherFx.CONFETTI_RANG,
        lightingMood = CartoonLightingMood.NORMAL,
        transition = CartoonSceneTransition.CIRCLE_IRIS,
        speedLines = true,
        cameraShake = false,
        cinemaBars = false,
        characterAnim = CartoonAnimationType.LAUGH_HAPPY,
        characterExpr = CartoonExpression.LAUGHING,
        popStickerText = "HAHA!",
        popStickerColorArgb = 0xFFFACC15L,
        accentArgb = 0xFFFACC15L,
    ),
    RAINY_DRAMA(
        id = "rainy_drama",
        label = "Rainy Drama",
        badge = "MOOD",
        backgroundStyle = CartoonBackgroundStyle.NIGHT_ROOFTOP,
        weatherFx = CartoonWeatherFx.RAIN,
        lightingMood = CartoonLightingMood.NIGHT_BLUE,
        transition = CartoonSceneTransition.FADE_BLACK,
        speedLines = false,
        cameraShake = false,
        cinemaBars = true,
        characterAnim = CartoonAnimationType.CRY_SAD,
        characterExpr = CartoonExpression.SAD,
        popStickerText = "OH NO!",
        popStickerColorArgb = 0xFF38BDF8L,
        accentArgb = 0xFF38BDF8L,
    ),
    HOLI_PARTY(
        id = "holi_party",
        label = "Festival Dance",
        badge = "RANG",
        backgroundStyle = CartoonBackgroundStyle.MARKET_BAZAAR,
        weatherFx = CartoonWeatherFx.CONFETTI_RANG,
        lightingMood = CartoonLightingMood.GOLDEN_HOUR,
        transition = CartoonSceneTransition.CIRCLE_IRIS,
        speedLines = false,
        cameraShake = false,
        cinemaBars = false,
        characterAnim = CartoonAnimationType.BOUNCE,
        characterExpr = CartoonExpression.RANG_FESTIVAL,
        popStickerText = "WOW!",
        popStickerColorArgb = 0xFFF472B6L,
        accentArgb = 0xFFF472B6L,
    ),
    JUNGLE_MYSTERY(
        id = "jungle_mystery",
        label = "Storm Mystery",
        badge = "EPIC",
        backgroundStyle = CartoonBackgroundStyle.FOREST_JUNGLE,
        weatherFx = CartoonWeatherFx.LIGHTNING,
        lightingMood = CartoonLightingMood.HORROR_DARK,
        transition = CartoonSceneTransition.FADE_BLACK,
        speedLines = false,
        cameraShake = true,
        cinemaBars = true,
        characterAnim = CartoonAnimationType.WALK_SLIDE,
        characterExpr = CartoonExpression.THINKING,
        popStickerText = "WHOA!",
        popStickerColorArgb = 0xFFA855F7L,
        accentArgb = 0xFFA855F7L,
    );
}

/**
 * 1-tap animated comic starburst reaction callouts that pop directly on the canvas.
 */
enum class CartoonComicPop(
    val id: String,
    val text: String,
    val bgArgb: Long,
    val textArgb: Long,
) {
    BOOM("boom", "BOOM!", 0xFFFF5722L, 0xFFFFFBEB),
    HAHA("haha", "HAHA!", 0xFFFACC15L, 0xFF1E1B4B),
    BHUT("bhut", "BHUT!", 0xFFEF4444L, 0xFFFFFFFF),
    RUN("run", "RUN!", 0xFFF97316L, 0xFFFFFFFF),
    OMG("omg", "OMG!", 0xFFEC4899L, 0xFFFFFFFF),
    STOP("stop", "STOP!", 0xFFDC2626L, 0xFFFFFFFF),
    DHAAD("dhaad", "DHAAD!", 0xFF7C3AEDL, 0xFFFFFBEB),
    WOW("wow", "WOW!", 0xFF10B981L, 0xFF064E3B),
}

/**
 * High-energy 2D cartoon polish engine providing cel-shading, warm rim highlights,
 * rosy blush, automatic comic emotion FX (anger vein, sweat drop, shock rays, laugh
 * sparkles, footstep dust), manga speed lines, camera shake, and cinema letterbox bars.
 * Deterministic per timestamp so live preview and MP4 export stay 100% identical.
 */
object CartoonAnimeFxEngine {

    /**
     * Deterministic camera shake offset (in px) for action, jumpscares, and comedy impacts.
     */
    fun computeCameraShakeOffset(
        width: Float,
        height: Float,
        timeMs: Long,
        intensity: Float = 0.75f,
    ): Pair<Float, Float> {
        val amp = min(width, height) * 0.015f * intensity.coerceIn(0.2f, 1.2f)
        val t = timeMs / 1000.0
        val dx = (sin(t * 53.0) * 0.6 + sin(t * 97.0 + 1.4) * 0.4).toFloat() * amp
        val dy = (cos(t * 61.0 + 0.7) * 0.6 + sin(t * 89.0 + 2.3) * 0.4).toFloat() * amp
        return dx to dy
    }

    /**
     * Draws anime/studio cel-shading shadow crescent + warm rim highlight on a character head.
     */
    fun drawCharacterCelShadeHead(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        r: Float,
        alphaInt: Int,
    ) {
        if (r <= 2f || alphaInt <= 10) return
        val clip = Path().apply { addCircle(cx, cy, r * 0.985f, Path.Direction.CW) }
        canvas.save()
        canvas.clipPath(clip)

        // Subtle cool-toned shadow crescent on bottom-right
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.argb((alphaInt * 0.16f).roundToInt(), 32, 24, 58)
        }
        val shadowOval = RectF(cx - r * 0.72f, cy - r * 0.72f, cx + r * 1.45f, cy + r * 1.45f)
        canvas.drawOval(shadowOval, shadowPaint)
        // Cut back upper-left center to leave crisp crescent
        val litShift = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            shader = LinearGradient(
                cx - r, cy - r,
                cx + r * 0.65f, cy + r * 0.85f,
                intArrayOf(
                    Color.argb((alphaInt * 0.18f).roundToInt(), 255, 250, 232),
                    Color.TRANSPARENT,
                ),
                floatArrayOf(0f, 0.55f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawCircle(cx, cy, r, litShift)

        // Specular rim highlight arc near top-left brow
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.argb((alphaInt * 0.36f).roundToInt(), 255, 255, 255)
            strokeWidth = max(2f, r * 0.08f)
            strokeCap = Paint.Cap.ROUND
        }
        val rimArc = RectF(cx - r * 0.82f, cy - r * 0.82f, cx + r * 0.82f, cy + r * 0.82f)
        canvas.drawArc(rimArc, 205f, 44f, false, rimPaint)
        canvas.restore()
    }

    /**
     * Draws cel-shaded shadow strip and specular top sheen across a character torso rect.
     */
    fun drawCharacterCelShadeTorso(
        canvas: Canvas,
        torsoRect: RectF,
        cornerRadius: Float,
        alphaInt: Int,
    ) {
        if (torsoRect.width() <= 2f || alphaInt <= 10) return
        val clip = Path().apply { addRoundRect(torsoRect, cornerRadius, cornerRadius, Path.Direction.CW) }
        canvas.save()
        canvas.clipPath(clip)

        val shade = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.argb((alphaInt * 0.17f).roundToInt(), 10, 14, 30)
        }
        canvas.drawRect(torsoRect.right - torsoRect.width() * 0.30f, torsoRect.top, torsoRect.right, torsoRect.bottom, shade)

        val sheen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.argb((alphaInt * 0.18f).roundToInt(), 255, 255, 255)
        }
        canvas.drawRect(torsoRect.left, torsoRect.top, torsoRect.left + torsoRect.width() * 0.22f, torsoRect.bottom, sheen)
        canvas.restore()
    }

    /**
     * Animated cartoon dust puffs behind a character's feet during Walk / Run animations.
     */
    fun drawFootstepDustPuffs(
        canvas: Canvas,
        unit: Float,
        footY: Float,
        walkCycle: Float,
        isRunning: Boolean,
        timeMs: Long,
        alphaInt: Int,
    ) {
        if (abs(walkCycle) < 0.08f && !isRunning) return
        val count = if (isRunning) 4 else 2
        val basePhase = (timeMs % (if (isRunning) 480L else 760L)) / (if (isRunning) 480f else 760f)
        val dustPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        for (i in 0 until count) {
            val p = (basePhase + i.toFloat() / count) % 1f
            val side = if (i % 2 == 0) -1f else 1f
            val px = side * unit * (0.14f + p * if (isRunning) 0.36f else 0.22f)
            val py = footY - unit * (0.04f + p * if (isRunning) 0.18f else 0.10f)
            val pr = unit * (0.045f + p * 0.075f)
            val a = ((1f - p) * alphaInt * if (isRunning) 0.62f else 0.42f).roundToInt().coerceIn(0, 220)
            dustPaint.color = Color.argb(a, 241, 245, 249)
            canvas.drawCircle(px, py, pr, dustPaint)
        }
    }

    /**
     * Automatic comic emotion symbols around a character's head so every expression pops!
     */
    fun drawCharacterEmotionFx(
        canvas: Canvas,
        headCy: Float,
        headR: Float,
        unit: Float,
        expression: CartoonExpression,
        isLaughing: Boolean,
        isCrying: Boolean,
        timeMs: Long,
        alphaInt: Int,
    ) {
        val tSec = timeMs / 1000f
        val pulse = 0.85f + 0.15f * sin(tSec * 9f)
        when {
            expression == CartoonExpression.ANGRY -> {
                // Pulsing red anime anger vein on upper-right forehead
                val vx = headR * 0.88f
                val vy = headCy - headR * 0.72f
                val s = headR * 0.24f * pulse
                val veinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = Color.argb(alphaInt, 239, 68, 68)
                    strokeWidth = max(2.5f, headR * 0.11f)
                    strokeCap = Paint.Cap.ROUND
                }
                val p1 = Path().apply {
                    moveTo(vx - s, vy - s * 0.2f); quadTo(vx - s * 0.15f, vy - s * 0.15f, vx - s * 0.2f, vy - s)
                    moveTo(vx + s, vy - s * 0.2f); quadTo(vx + s * 0.15f, vy - s * 0.15f, vx + s * 0.2f, vy - s)
                    moveTo(vx - s, vy + s * 0.2f); quadTo(vx - s * 0.15f, vy + s * 0.15f, vx - s * 0.2f, vy + s)
                    moveTo(vx + s, vy + s * 0.2f); quadTo(vx + s * 0.15f, vy + s * 0.15f, vx + s * 0.2f, vy + s)
                }
                canvas.drawPath(p1, veinPaint)
            }
            expression == CartoonExpression.SCARED || expression == CartoonExpression.SURPRISED -> {
                // Radiating comic shock lines around head
                val rayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = Color.argb((alphaInt * 0.90f).roundToInt(), 250, 204, 21)
                    strokeWidth = max(2.2f, headR * 0.08f)
                    strokeCap = Paint.Cap.ROUND
                }
                for (i in 0..4) {
                    val deg = -145f + i * 32f
                    val rad = Math.toRadians(deg.toDouble())
                    val inner = headR * (1.28f + 0.06f * sin(tSec * 14f + i))
                    val outer = headR * 1.62f
                    canvas.drawLine(
                        (cos(rad) * inner).toFloat(),
                        headCy + (sin(rad) * inner).toFloat(),
                        (cos(rad) * outer).toFloat(),
                        headCy + (sin(rad) * outer).toFloat(),
                        rayPaint,
                    )
                }
                // Sliding blue sweat drop
                val dropP = (timeMs % 950L) / 950f
                val dx = -headR * 0.98f
                val dy = headCy - headR * 0.45f + dropP * headR * 0.55f
                val dropPath = Path().apply {
                    moveTo(dx, dy - headR * 0.22f)
                    quadTo(dx + headR * 0.14f, dy + headR * 0.04f, dx, dy + headR * 0.16f)
                    quadTo(dx - headR * 0.14f, dy + headR * 0.04f, dx, dy - headR * 0.22f)
                    close()
                }
                val dropFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(((1f - dropP * 0.4f) * alphaInt).roundToInt(), 56, 189, 248)
                }
                canvas.drawPath(dropPath, dropFill)
            }
            expression == CartoonExpression.LAUGHING || isLaughing || expression == CartoonExpression.HAPPY -> {
                // Twinkling golden sparkle stars near head
                val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.FILL
                    color = Color.argb(alphaInt, 250, 204, 21)
                }
                val positions = listOf(
                    Triple(-headR * 1.25f, headCy - headR * 0.55f, 0f),
                    Triple(headR * 1.22f, headCy - headR * 0.65f, 1.8f),
                    Triple(headR * 1.15f, headCy + headR * 0.10f, 3.2f),
                )
                positions.forEach { (sx, sy, ph) ->
                    val sp = 0.55f + 0.45f * sin(tSec * 8f + ph)
                    drawSparkleStar(canvas, sx, sy, headR * 0.20f * sp, starPaint)
                }
            }
            expression == CartoonExpression.THINKING -> {
                val p = sin(tSec * 4f) * unit * 0.04f
                val qPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(alphaInt, 250, 204, 21)
                    isFakeBoldText = true
                    textSize = max(14f, headR * 0.72f)
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText("?", headR * 1.18f, headCy - headR * 0.52f + p, qPaint)
            }
            expression == CartoonExpression.CRYING || isCrying -> {
                // Twin anime waterfall tear droplets
                val tearP = (timeMs % 720L) / 720f
                val tearPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(((1f - tearP * 0.35f) * alphaInt).roundToInt(), 96, 165, 250)
                }
                canvas.drawCircle(-headR * 0.52f, headCy + headR * 0.22f + tearP * headR * 0.75f, headR * 0.10f, tearPaint)
                canvas.drawCircle(headR * 0.52f, headCy + headR * 0.22f + ((tearP + 0.45f) % 1f) * headR * 0.75f, headR * 0.10f, tearPaint)
            }
            else -> Unit
        }
    }

    /**
     * Dynamic manga/cartoon radial speed lines framing high-energy action, chase, or comedy scenes.
     */
    fun drawSpeedLinesOverlay(
        canvas: Canvas,
        width: Float,
        height: Float,
        timeMs: Long,
        intensity: Float = 0.75f,
    ) {
        if (width <= 1f || height <= 1f) return
        val cx = width * 0.5f
        val cy = height * 0.48f
        val outerR = hypot(width.toDouble(), height.toDouble()).toFloat() * 0.66f
        val lineCount = 44
        val step = (timeMs / 70L).toInt()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }

        for (i in 0 until lineCount) {
            val seed = i * 31 + step * 17
            val hash = abs(sin(seed * 12.9898f) * 43758.5453f) % 1f
            if (hash < 0.22f) continue
            val angleDeg = i * (360f / lineCount) + (hash - 0.5f) * 5f
            val rad = Math.toRadians(angleDeg.toDouble())
            val spread = Math.toRadians(1.8 + hash * 2.2)
            val innerR = outerR * (0.42f + (1f - intensity.coerceIn(0.2f, 1f)) * 0.16f + (hash - 0.5f) * 0.10f)
            val isGold = i % 5 == 0
            val a = ((0.42f + hash * 0.48f) * intensity.coerceIn(0.35f, 1f) * 235f).roundToInt().coerceIn(70, 235)
            paint.color = if (isGold) {
                Color.argb(a, 254, 240, 138)
            } else {
                Color.argb(a, 255, 255, 255)
            }
            val path = Path().apply {
                moveTo(cx + (cos(rad) * innerR).toFloat(), cy + (sin(rad) * innerR).toFloat())
                lineTo(cx + (cos(rad - spread) * outerR).toFloat(), cy + (sin(rad - spread) * outerR).toFloat())
                lineTo(cx + (cos(rad + spread) * outerR).toFloat(), cy + (sin(rad + spread) * outerR).toFloat())
                close()
            }
            canvas.drawPath(path, paint)
        }
    }

    /**
     * Sleek cinematic letterbox movie bars (2.39:1 drama/horror framing).
     */
    fun drawCinemaLetterboxBars(
        canvas: Canvas,
        width: Float,
        height: Float,
    ) {
        if (width <= 1f || height <= 1f) return
        val barH = max(10f, height * 0.105f)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(242, 4, 6, 12)
        }
        canvas.drawRect(0f, 0f, width, barH, paint)
        canvas.drawRect(0f, height - barH, width, height, paint)
        val accentLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(85, 245, 197, 66)
            strokeWidth = 1.5f
        }
        canvas.drawLine(0f, barH, width, barH, accentLine)
        canvas.drawLine(0f, height - barH, width, height - barH, accentLine)
    }

    private fun drawSparkleStar(canvas: Canvas, cx: Float, cy: Float, r: Float, paint: Paint) {
        val path = Path().apply {
            moveTo(cx, cy - r)
            quadTo(cx, cy, cx + r, cy)
            quadTo(cx, cy, cx, cy + r)
            quadTo(cx, cy, cx - r, cy)
            quadTo(cx, cy, cx, cy - r)
            close()
        }
        canvas.drawPath(path, paint)
    }
}
