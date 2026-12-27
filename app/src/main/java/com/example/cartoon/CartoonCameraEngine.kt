package com.example.cartoon

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Evaluated 2D Camera framing state at a specific project playback timestamp.
 *
 * - [centerX], [centerY]: normalized target focus center in 0..1 scene space (0.5, 0.5 = default center).
 * - [zoom]: magnification factor (1.0 = full frame; > 1.0 = zoomed in onto the framing rectangle).
 * - [rotationDeg]: subtle camera tilt in degrees.
 * - [isActive]: true when a visible CAMERA layer is present and active at [globalTimeMs].
 */
data class EvaluatedCameraFrame(
    val isActive: Boolean = false,
    val centerX: Float = 0.5f,
    val centerY: Float = 0.5f,
    val zoom: Float = 1.0f,
    val rotationDeg: Float = 0f,
) {
    val hasTransform: Boolean
        get() = isActive && (
            abs(zoom - 1f) > 0.005f ||
                abs(centerX - 0.5f) > 0.005f ||
                abs(centerY - 0.5f) > 0.005f ||
                abs(rotationDeg) > 0.1f
            )

    fun framingRectNormalized(): RectF {
        val safeZoom = zoom.coerceIn(1.0f, 3.0f)
        val halfW = (0.5f / safeZoom)
        val halfH = (0.5f / safeZoom)
        val cx = centerX.coerceIn(halfW, 1f - halfW)
        val cy = centerY.coerceIn(halfH, 1f - halfH)
        return RectF(cx - halfW, cy - halfH, cx + halfW, cy + halfH)
    }
}

/**
 * Built-in 1-tap Camera framing presets for fast scene storytelling.
 */
enum class CartoonCameraPreset(
    val id: String,
    val label: String,
    val centerX: Float,
    val centerY: Float,
    val zoom: Float,
    val rotationDeg: Float = 0f,
) {
    FULL_SHOT("full", "Full Shot", 0.50f, 0.50f, 1.0f, 0f),
    CLOSE_UP("close_up", "Close-Up", 0.50f, 0.48f, 1.55f, 0f),
    LEFT_FOCUS("left_focus", "Left Focus", 0.32f, 0.54f, 1.45f, 0f),
    RIGHT_FOCUS("right_focus", "Right Focus", 0.68f, 0.54f, 1.45f, 0f),
    DRAMATIC_TILT("dramatic", "Dramatic", 0.50f, 0.48f, 1.65f, -4f),
}

/**
 * Shared Camera Track evaluator & on-canvas framing rectangle renderer.
 * Used identically across Cartoon Studio Preview, Project Workspace Preview, and Media3 MP4 Export.
 */
object CartoonCameraEvaluator {

    const val DEFAULT_CAMERA_LAYER_ID = "scene_camera_default"

    fun findActiveCameraLayer(layers: List<CartoonLayerSpec>): CartoonLayerSpec? =
        layers.firstOrNull { it.layerType == CartoonLayerType.CAMERA }

    fun evaluateCameraAt(
        layers: List<CartoonLayerSpec>,
        globalTimeMs: Long,
    ): EvaluatedCameraFrame {
        val cam = findActiveCameraLayer(layers) ?: return EvaluatedCameraFrame()
        if (!cam.isVisible) return EvaluatedCameraFrame(isActive = false)
        if (globalTimeMs < cam.startMs || globalTimeMs > cam.endMs) return EvaluatedCameraFrame(isActive = false)

        val localMs = (globalTimeMs - cam.startMs).coerceIn(0L, cam.durationMs)
        val kf = cam.evaluateSpatialAt(localMs)
        val zoom = kf.scale.coerceIn(1.0f, 3.0f)
        val halfW = 0.5f / zoom
        val halfH = 0.5f / zoom
        val cx = kf.posX.coerceIn(halfW, 1f - halfW)
        val cy = kf.posY.coerceIn(halfH, 1f - halfH)

        return EvaluatedCameraFrame(
            isActive = true,
            centerX = cx,
            centerY = cy,
            zoom = zoom,
            rotationDeg = kf.rotationDeg.coerceIn(-25f, 25f),
        )
    }

    /**
     * Applies the evaluated camera pan/zoom/rotation matrix to [canvas] so both background
     * and scene actors move smoothly as one cohesive shot.
     */
    fun applyCameraTransformToCanvas(
        canvas: Canvas,
        width: Float,
        height: Float,
        camera: EvaluatedCameraFrame,
    ) {
        if (!camera.hasTransform) return
        val safeZoom = camera.zoom.coerceIn(1.0f, 3.0f)
        val cx = width * camera.centerX
        val cy = height * camera.centerY
        canvas.translate(width * 0.5f, height * 0.5f)
        if (abs(camera.rotationDeg) > 0.1f) {
            canvas.rotate(-camera.rotationDeg)
        }
        canvas.scale(safeZoom, safeZoom)
        canvas.translate(-cx, -cy)
    }

    /**
     * Draws the interactive dashed Camera Framing Rectangle directly over the stage canvas
     * (outside the transformed space) with rule-of-thirds guides, golden corner brackets,
     * center crosshair, and a compact zoom/lock badge.
     */
    fun drawCameraFrameOverlay(
        canvas: Canvas,
        width: Float,
        height: Float,
        camera: EvaluatedCameraFrame,
        isSelected: Boolean,
        isLocked: Boolean = false,
    ) {
        if (width <= 1f || height <= 1f) return
        val norm = camera.framingRectNormalized()
        val rect = RectF(
            norm.left * width + 3f,
            norm.top * height + 3f,
            norm.right * width - 3f,
            norm.bottom * height - 3f,
        )

        // Dim area outside the camera frame so framing reads immediately
        val dimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.argb(110, 6, 9, 16)
        }
        canvas.drawRect(0f, 0f, width, rect.top, dimPaint)
        canvas.drawRect(0f, rect.bottom, width, height, dimPaint)
        canvas.drawRect(0f, rect.top, rect.left, rect.bottom, dimPaint)
        canvas.drawRect(rect.right, rect.top, width, rect.bottom, dimPaint)

        // Dashed framing outline
        val accent = when {
            isLocked -> 0xFFFF3B5C.toInt()
            isSelected -> 0xFFF5C542.toInt()
            else -> 0xFF00E5FF.toInt()
        }
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = accent
            strokeWidth = if (isSelected) 3.2f else 2.2f
            pathEffect = DashPathEffect(floatArrayOf(12f, 8f), 0f)
        }
        canvas.drawRect(rect, framePaint)

        // Subtle rule-of-thirds grid inside frame
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.argb(65, 255, 255, 255)
            strokeWidth = 1.1f
        }
        val thirdW = rect.width() / 3f
        val thirdH = rect.height() / 3f
        canvas.drawLine(rect.left + thirdW, rect.top, rect.left + thirdW, rect.bottom, gridPaint)
        canvas.drawLine(rect.left + thirdW * 2f, rect.top, rect.left + thirdW * 2f, rect.bottom, gridPaint)
        canvas.drawLine(rect.left, rect.top + thirdH, rect.right, rect.top + thirdH, gridPaint)
        canvas.drawLine(rect.left, rect.top + thirdH * 2f, rect.right, rect.top + thirdH * 2f, gridPaint)

        // Solid L-corner brackets for crisp studio viewfinder feel
        val bracketPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = accent
            strokeWidth = 5f
            strokeCap = Paint.Cap.ROUND
        }
        val bLen = minOf(rect.width(), rect.height()) * 0.14f
        // Top-left
        canvas.drawLine(rect.left, rect.top, rect.left + bLen, rect.top, bracketPaint)
        canvas.drawLine(rect.left, rect.top, rect.left, rect.top + bLen, bracketPaint)
        // Top-right
        canvas.drawLine(rect.right - bLen, rect.top, rect.right, rect.top, bracketPaint)
        canvas.drawLine(rect.right, rect.top, rect.right, rect.top + bLen, bracketPaint)
        // Bottom-left
        canvas.drawLine(rect.left, rect.bottom, rect.left + bLen, rect.bottom, bracketPaint)
        canvas.drawLine(rect.left, rect.bottom - bLen, rect.left, rect.bottom, bracketPaint)
        // Bottom-right
        canvas.drawLine(rect.right - bLen, rect.bottom, rect.right, rect.bottom, bracketPaint)
        canvas.drawLine(rect.right, rect.bottom - bLen, rect.right, rect.bottom, bracketPaint)

        // Center crosshair
        val cx = rect.centerX()
        val cy = rect.centerY()
        val ch = 8f
        canvas.drawLine(cx - ch, cy, cx + ch, cy, gridPaint)
        canvas.drawLine(cx, cy - ch, cx, cy + ch, gridPaint)

        // Compact badge pill inside top-right corner of the frame
        val zoomLabel = "CAM ${"%.1f".format(camera.zoom)}x${if (isLocked) " 🔒" else ""}"
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF0A0D14.toInt()
            textSize = 18f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        val badgeW = textPaint.measureText(zoomLabel) + 18f
        val badgeH = 26f
        val badgeRect = RectF(
            (rect.right - badgeW - 6f).coerceAtLeast(rect.left + 6f),
            (rect.top + 6f).coerceAtMost((height - badgeH - 4f).coerceAtLeast(0f)),
            (rect.right - 6f).coerceAtLeast(rect.left + badgeW + 6f),
            (rect.top + 6f + badgeH).coerceAtMost(height - 4f),
        )
        val badgeBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
        canvas.drawRoundRect(badgeRect, 7f, 7f, badgeBg)
        canvas.drawText(zoomLabel, badgeRect.centerX(), badgeRect.centerY() + 6f, textPaint)
    }

    fun createDefaultCameraLayer(
        sceneId: String,
        sceneDurationMs: Long,
        zOrder: Int = 999,
    ): CartoonLayerSpec = CartoonLayerSpec(
        layerId = "camera_${sceneId}_${System.nanoTime()}",
        layerType = CartoonLayerType.CAMERA,
        label = "Camera",
        startMs = 0L,
        durationMs = sceneDurationMs.coerceAtLeast(1_000L),
        posX = 0.50f,
        posY = 0.50f,
        scale = 1.0f,
        rotationDeg = 0f,
        opacity = 1.0f,
        zOrder = zOrder,
        isVisible = true,
        isLocked = false,
        sceneId = sceneId,
    )
}
