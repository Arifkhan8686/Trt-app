package com.example.cartoon

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.TimeFormatter
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.ElectricBlueContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyBorderSubtle
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavySurface
import com.example.ui.theme.ProGold
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

/**
 * Searchable Expression Library (`Search...`) covering Happy, Angry, Sad, Scared,
 * Ghost Flying, Carrying Heavy, Rang/Festival, Crying, Sleepy, Thinking, Winking, etc.
 * Tapping an item applies it immediately to the selected character and timestamps an expression keyframe.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CartoonExpressionSearchPanel(
    selectedCharacter: CartoonLayerSpec?,
    playheadMs: Long,
    onApplyExpression: (CartoonExpression) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) { CartoonExpression.search(query) }
    val localMs = selectedCharacter?.let { (playheadMs - it.startMs).coerceIn(0L, it.durationMs) } ?: 0L
    val activeExpr = selectedCharacter?.expressionAt(localMs)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cartoon_expression_library_panel"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Expressions Library (${filtered.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                )
                Text(
                    text = if (selectedCharacter != null) {
                        "Tap to apply to ${selectedCharacter.label} @ ${TimeFormatter.formatDuration(localMs)}"
                    } else {
                        "Select a character on stage or timeline first"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        StudioLibrarySearchField(
            value = query,
            onValueChange = { query = it },
            placeholder = "Search...",
            testTag = "cartoon_expr_search_input",
            clearTestTag = "cartoon_expr_search_clear",
        )

        if (filtered.isEmpty()) {
            EmptySearchHint(query = query, category = "expressions")
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                filtered.forEach { expr ->
                    val isSelected = activeExpr == expr && selectedCharacter != null
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) ElectricBlueContainer else NavyCard,
                        border = BorderStroke(1.dp, if (isSelected) ProGold else NavyBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = selectedCharacter != null) { onApplyExpression(expr) }
                            .testTag("cartoon_expr_lib_${expr.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(text = expr.badge, fontSize = 15.sp)
                            Text(
                                text = expr.label,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                color = when {
                                    selectedCharacter == null -> TextMuted
                                    isSelected -> ProGold
                                    else -> TextPrimary
                                },
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Searchable Hand Parts / Arm Gestures Library (`Search...`) covering Hugging,
 * Idea Left/Right, Holding Object, Pointing Left/Right, Waving Left/Right, Hands Up,
 * Arms Crossed, Namaste, Thumbs Up, and Lifting Heavy.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CartoonHandGestureSearchPanel(
    selectedCharacter: CartoonLayerSpec?,
    onApplyGesture: (CartoonHandGesture) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) { CartoonHandGesture.search(query) }
    val activeGesture = selectedCharacter?.handGesture ?: CartoonHandGesture.AUTO

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cartoon_hand_library_panel"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Hand Parts & Gestures (${filtered.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                )
                Text(
                    text = if (selectedCharacter != null) {
                        "Active on ${selectedCharacter.label}: ${activeGesture.label}"
                    } else {
                        "Select a character on stage or timeline first"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = ProGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (selectedCharacter != null && activeGesture != CartoonHandGesture.AUTO) {
                OutlinedButton(
                    onClick = { onApplyGesture(CartoonHandGesture.AUTO) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("cartoon_hand_reset_button"),
                ) {
                    Text("Reset", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        StudioLibrarySearchField(
            value = query,
            onValueChange = { query = it },
            placeholder = "Search...",
            testTag = "cartoon_hand_search_input",
            clearTestTag = "cartoon_hand_search_clear",
        )

        if (filtered.isEmpty()) {
            EmptySearchHint(query = query, category = "hand gestures")
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                filtered.forEach { gesture ->
                    val isSelected = selectedCharacter != null && activeGesture == gesture
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) ElectricBlueContainer else NavyCard,
                        border = BorderStroke(1.dp, if (isSelected) ElectricCyan else NavyBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = selectedCharacter != null) { onApplyGesture(gesture) }
                            .testTag("cartoon_hand_lib_${gesture.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(text = gesture.badge, fontSize = 15.sp)
                            Text(
                                text = gesture.label,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                color = when {
                                    selectedCharacter == null -> TextMuted
                                    isSelected -> ElectricCyan
                                    else -> TextPrimary
                                },
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Interactive Camera Track Inspector Panel matching the on-canvas framing rectangle workflow.
 * Supports pan, zoom, tilt, keyframing, presets, and Frame Box vs Live Camera preview toggle.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CartoonCameraPanel(
    cameraLayer: CartoonLayerSpec?,
    evaluatedCamera: EvaluatedCameraFrame,
    showCameraBoxMode: Boolean,
    playheadMs: Long,
    onToggleFrameBoxMode: () -> Unit,
    onToggleCameraEnabled: () -> Unit,
    onSelectCameraLayer: () -> Unit,
    onUpdateCamera: (centerX: Float, centerY: Float, zoom: Float, rotationDeg: Float) -> Unit,
    onApplyPreset: (CartoonCameraPreset) -> Unit,
    onRecordCameraKeyframe: () -> Unit,
    onJumpPrevKeyframe: () -> Unit,
    onJumpNextKeyframe: () -> Unit,
    onDeleteKeyframe: () -> Unit,
    onResetCamera: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isEnabled = cameraLayer?.isVisible ?: true
    val isLocked = cameraLayer?.isLocked == true

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cartoon_camera_panel"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Rounded.Videocam, contentDescription = null, tint = ProGold, modifier = Modifier.size(20.dp))
                Column {
                    Text(
                        text = "Camera Frame · ${"%.1f".format(evaluatedCamera.zoom)}x",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                    )
                    Text(
                        text = "Pan, zoom & keyframe — applies to preview & MP4 export",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            IconButton(
                onClick = onToggleCameraEnabled,
                modifier = Modifier.testTag("cartoon_camera_toggle_enabled"),
            ) {
                Icon(
                    imageVector = if (isEnabled) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                    contentDescription = if (isEnabled) "Disable camera effect" else "Enable camera effect",
                    tint = if (isEnabled) ElectricCyan else TextMuted,
                )
            }
        }

        // Mode toggles: Frame Box (drag box directly) vs Live Camera View (cropped/zoomed preview)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = {
                    onSelectCameraLayer()
                    if (!showCameraBoxMode) onToggleFrameBoxMode()
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (showCameraBoxMode) ElectricBlue else NavyCard,
                    contentColor = if (showCameraBoxMode) Color.White else TextSecondary,
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("cartoon_camera_mode_box"),
            ) {
                Icon(Icons.Rounded.CenterFocusStrong, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Frame Box", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
            OutlinedButton(
                onClick = {
                    if (showCameraBoxMode) onToggleFrameBoxMode()
                },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (!showCameraBoxMode) ProGold else NavyBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("cartoon_camera_mode_live"),
            ) {
                Icon(
                    Icons.Rounded.Videocam,
                    contentDescription = null,
                    tint = if (!showCameraBoxMode) ProGold else TextSecondary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "Live View",
                    color = if (!showCameraBoxMode) ProGold else TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            }
        }

        // 1-Tap Framing Presets
        Text("Quick Framing Presets", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            CartoonCameraPreset.entries.forEach { preset ->
                val isClose = kotlin.math.abs(evaluatedCamera.zoom - preset.zoom) < 0.08f &&
                    kotlin.math.abs(evaluatedCamera.centerX - preset.centerX) < 0.05f
                FilterChip(
                    selected = isClose,
                    onClick = { if (!isLocked) onApplyPreset(preset) },
                    label = { Text(preset.label, fontSize = 11.sp) },
                    colors = cartoonChipColors(),
                    border = cartoonChipBorder(isClose),
                    modifier = Modifier.testTag("cartoon_cam_preset_${preset.id}"),
                )
            }
        }

        // Pan X, Pan Y, Zoom, Tilt Sliders
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = NavySurface,
            border = BorderStroke(1.dp, NavyBorderSubtle),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Camera Zoom", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                    Text("${"%.2f".format(evaluatedCamera.zoom)}x", style = MaterialTheme.typography.labelMedium, color = ProGold)
                }
                Slider(
                    value = evaluatedCamera.zoom.coerceIn(1.0f, 2.5f),
                    onValueChange = { z ->
                        if (!isLocked) onUpdateCamera(evaluatedCamera.centerX, evaluatedCamera.centerY, z, evaluatedCamera.rotationDeg)
                    },
                    valueRange = 1.0f..2.5f,
                    colors = SliderDefaults.colors(thumbColor = ProGold, activeTrackColor = ElectricCyan, inactiveTrackColor = NavyBorder),
                    modifier = Modifier.testTag("cartoon_camera_zoom_slider"),
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Pan X: ${(evaluatedCamera.centerX * 100).roundToInt()}%", fontSize = 11.sp, color = TextSecondary)
                        Slider(
                            value = evaluatedCamera.centerX.coerceIn(0.15f, 0.85f),
                            onValueChange = { x ->
                                if (!isLocked) onUpdateCamera(x, evaluatedCamera.centerY, evaluatedCamera.zoom, evaluatedCamera.rotationDeg)
                            },
                            valueRange = 0.15f..0.85f,
                            colors = SliderDefaults.colors(thumbColor = ElectricCyan, activeTrackColor = ElectricBlueBright, inactiveTrackColor = NavyBorder),
                            modifier = Modifier.testTag("cartoon_camera_pan_x_slider"),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Pan Y: ${(evaluatedCamera.centerY * 100).roundToInt()}%", fontSize = 11.sp, color = TextSecondary)
                        Slider(
                            value = evaluatedCamera.centerY.coerceIn(0.15f, 0.85f),
                            onValueChange = { y ->
                                if (!isLocked) onUpdateCamera(evaluatedCamera.centerX, y, evaluatedCamera.zoom, evaluatedCamera.rotationDeg)
                            },
                            valueRange = 0.15f..0.85f,
                            colors = SliderDefaults.colors(thumbColor = ElectricCyan, activeTrackColor = ElectricBlueBright, inactiveTrackColor = NavyBorder),
                            modifier = Modifier.testTag("cartoon_camera_pan_y_slider"),
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Camera Tilt", fontSize = 11.sp, color = TextSecondary)
                    Text("${evaluatedCamera.rotationDeg.roundToInt()}°", fontSize = 11.sp, color = ElectricCyan)
                }
                Slider(
                    value = evaluatedCamera.rotationDeg.coerceIn(-18f, 18f),
                    onValueChange = { r ->
                        if (!isLocked) onUpdateCamera(evaluatedCamera.centerX, evaluatedCamera.centerY, evaluatedCamera.zoom, r)
                    },
                    valueRange = -18f..18f,
                    colors = SliderDefaults.colors(thumbColor = ProGold, activeTrackColor = ElectricBlueBright, inactiveTrackColor = NavyBorder),
                    modifier = Modifier.testTag("cartoon_camera_tilt_slider"),
                )
            }
        }

        // Camera Keyframe Transport & Reset Row
        val kfCount = cameraLayer?.motionKeyframes?.size ?: 0
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Button(
                onClick = onRecordCameraKeyframe,
                enabled = !isLocked,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ProGold, contentColor = Color(0xFF0A0D14)),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("cartoon_camera_add_kf_button"),
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("+ KF ($kfCount) @ ${TimeFormatter.formatDuration(playheadMs)}", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
            IconButton(
                onClick = onJumpPrevKeyframe,
                enabled = kfCount > 0,
                modifier = Modifier.testTag("cartoon_camera_prev_kf"),
            ) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous camera keyframe", tint = ElectricCyan)
            }
            IconButton(
                onClick = onJumpNextKeyframe,
                enabled = kfCount > 0,
                modifier = Modifier.testTag("cartoon_camera_next_kf"),
            ) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "Next camera keyframe", tint = ElectricCyan)
            }
            if (kfCount > 0) {
                IconButton(
                    onClick = onDeleteKeyframe,
                    enabled = !isLocked,
                    modifier = Modifier.testTag("cartoon_camera_del_kf"),
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete camera keyframe", tint = StatusCrimson)
                }
            }
            IconButton(
                onClick = onResetCamera,
                enabled = !isLocked,
                modifier = Modifier.testTag("cartoon_camera_reset_button"),
            ) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset camera", tint = TextSecondary)
            }
        }
    }
}

@Composable
private fun StudioLibrarySearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    testTag: String,
    clearTestTag: String,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        placeholder = { Text(placeholder, color = TextMuted, fontSize = 13.sp) },
        leadingIcon = {
            Icon(Icons.Rounded.Search, contentDescription = "Search", tint = ElectricCyan, modifier = Modifier.size(18.dp))
        },
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(
                    onClick = { onValueChange("") },
                    modifier = Modifier.testTag(clearTestTag),
                ) {
                    Icon(Icons.Rounded.Clear, contentDescription = "Clear search", tint = TextSecondary, modifier = Modifier.size(18.dp))
                }
            }
        },
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = NavyCard,
            unfocusedContainerColor = NavyCard,
            focusedBorderColor = ElectricCyan,
            unfocusedBorderColor = NavyBorder,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = ProGold,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    )
}

@Composable
private fun EmptySearchHint(query: String, category: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = NavySurface,
        border = BorderStroke(1.dp, NavyBorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent),
    ) {
        Text(
            text = "No $category found matching \"$query\". Clear search to view all.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.padding(12.dp),
        )
    }
}
