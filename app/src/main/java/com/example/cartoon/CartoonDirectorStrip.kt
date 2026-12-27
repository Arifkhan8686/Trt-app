package com.example.cartoon

import android.content.Context
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.local.TimelineTrackItemEntity
import com.example.ui.theme.ElectricBlueContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavyVoid
import com.example.ui.theme.ProGold
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Instant 1-tap Director Vibes, Action FX toggles (Speed Lines / Shake / Cinema Bars),
 * and Comic Pop! starburst stickers sitting right below the live 2D preview stage so
 * creators can bring any cartoon scene alive in a single tap.
 */
@Composable
fun CartoonDirectorStrip(
    activeScene: CartoonSceneSpec,
    onToggleSpeedLines: () -> Unit,
    onToggleCameraShake: () -> Unit,
    onToggleCinemaBars: () -> Unit,
    onApplyDirectorPreset: (CartoonDirectorPreset) -> Unit,
    onAddComicPop: (CartoonComicPop) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cartoon_director_strip"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Row 1: Action Camera FX toggles + 1-Tap Comic Pop! burst stickers
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("cartoon_action_fx_row"),
        ) {
            item(key = "speed_lines") {
                ActionTogglePill(
                    label = "Speed Lines",
                    icon = Icons.Rounded.Bolt,
                    active = activeScene.speedLines,
                    accent = ProGold,
                    onClick = onToggleSpeedLines,
                    tag = "cartoon_fx_speed_lines_btn",
                )
            }
            item(key = "camera_shake") {
                ActionTogglePill(
                    label = "Shake",
                    icon = Icons.Rounded.Vibration,
                    active = activeScene.cameraShake,
                    accent = StatusCrimson,
                    onClick = onToggleCameraShake,
                    tag = "cartoon_fx_camera_shake_btn",
                )
            }
            item(key = "cinema_bars") {
                ActionTogglePill(
                    label = "Cinema",
                    icon = Icons.Rounded.Movie,
                    active = activeScene.cinemaBars,
                    accent = ElectricCyan,
                    onClick = onToggleCinemaBars,
                    tag = "cartoon_fx_cinema_bars_btn",
                )
            }
            items(CartoonComicPop.entries, key = { "pop_${it.id}" }) { pop ->
                val bg = Color(pop.bgArgb)
                val fg = Color(pop.textArgb)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = bg.copy(alpha = 0.92f),
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.85f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onAddComicPop(pop) }
                        .testTag("cartoon_comic_pop_${pop.id}"),
                ) {
                    Text(
                        text = pop.text,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = fg,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
        }

        // Row 2: 1-Tap Full-Scene Director Vibes
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("cartoon_director_presets_row"),
        ) {
            items(CartoonDirectorPreset.entries, key = { it.id }) { preset ->
                val accent = Color(preset.accentArgb)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NavyCard,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onApplyDirectorPreset(preset) }
                        .testTag("cartoon_director_${preset.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(accent.copy(alpha = 0.24f))
                                .padding(horizontal = 5.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = preset.badge,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                color = accent,
                                maxLines = 1,
                            )
                        }
                        Text(
                            text = preset.label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionTogglePill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit,
    tag: String,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (active) accent.copy(alpha = 0.25f) else NavySurface,
        border = BorderStroke(1.2.dp, if (active) accent else NavyBorder),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) accent else TextSecondary,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (active) TextPrimary else TextSecondary,
                maxLines = 1,
            )
        }
    }
}

/**
 * Full-screen Cinema Preview Dialog for watching the animated 2D cartoon cleanly
 * with full-resolution Canvas rendering, Speed Lines, Shake, Cinema Bars, Play/Pause, and scrubbing.
 */
@Composable
fun CartoonFullscreenPreviewDialog(
    activeScene: CartoonSceneSpec,
    aspectRatioFloat: Float,
    playheadMs: Long,
    isPlaying: Boolean,
    audioItems: List<TimelineTrackItemEntity>,
    context: Context,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xF5040710))
                .testTag("cartoon_fullscreen_preview_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Top bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ProGold, modifier = Modifier.size(18.dp))
                        Text(
                            text = "${activeScene.name} · Cinema Preview",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("cartoon_fullscreen_close_button"),
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close preview", tint = TextPrimary)
                    }
                }

                // Center large animated stage
                val hasCustomBg = activeScene.backgroundStyle == CartoonBackgroundStyle.CUSTOM_MEDIA &&
                    !activeScene.customMediaUri.isNullOrBlank()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(aspectRatioFloat.coerceIn(0.56f, 1.78f))
                            .clip(RoundedCornerShape(16.dp))
                            .background(NavyVoid),
                    ) {
                        if (hasCustomBg) {
                            AsyncImage(
                                model = Uri.parse(activeScene.customMediaUri),
                                contentDescription = "Custom scene background",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawIntoCanvas { composeCanvas ->
                                CartoonRenderer.drawCartoonFrame(
                                    canvas = composeCanvas.nativeCanvas,
                                    width = size.width,
                                    height = size.height,
                                    backgroundStyle = activeScene.backgroundStyle,
                                    layers = activeScene.layers,
                                    globalTimeMs = playheadMs,
                                    audioItems = audioItems,
                                    context = context,
                                    selectedLayerId = null,
                                    showKeyframePath = false,
                                    drawBackground = !hasCustomBg,
                                    applyCameraTransform = true,
                                    showCameraFrameOverlay = false,
                                    sceneFx = activeScene.toFxConfig(),
                                    sceneDurationMs = activeScene.durationMs,
                                )
                            }
                        }
                    }
                }

                // Bottom playback bar
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ElectricBlueContainer.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, NavyBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = onTogglePlayPause,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(ProGold)
                                .testTag("cartoon_fullscreen_play_pause"),
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = NavyVoid,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        val dur = activeScene.durationMs.coerceAtLeast(1_000L)
                        Slider(
                            value = (playheadMs.toFloat() / dur.toFloat()).coerceIn(0f, 1f),
                            onValueChange = { frac -> onSeekTo((frac * dur).toLong()) },
                            colors = SliderDefaults.colors(
                                thumbColor = ProGold,
                                activeTrackColor = ElectricCyan,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = String.format("%.1fs / %.1fs", playheadMs / 1000f, dur / 1000f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary,
                        )
                    }
                }
            }
        }
    }
}
