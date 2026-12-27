package com.example.cartoon

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavySurface
import com.example.ui.theme.ProGold
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

/**
 * Dedicated FX & Atmosphere System Panel:
 * Weather particles, cinematic lighting moods, and scene transitions synced to MP4 export.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CartoonFxAndMoodPanel(
    scene: CartoonSceneSpec,
    onSelectWeather: (CartoonWeatherFx) -> Unit,
    onSelectMood: (CartoonLightingMood) -> Unit,
    onChangeIntensity: (Float) -> Unit,
    onSelectTransition: (CartoonSceneTransition) -> Unit,
    onChangeTransitionDuration: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cartoon_fx_mood_panel"),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 1. Weather & Particle VFX
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                Text(
                    text = "Weather & Particle VFX",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                CartoonWeatherFx.entries.forEach { fx ->
                    val selected = scene.weatherFx == fx
                    val accent = Color(fx.accentArgb)
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectWeather(fx) },
                        label = { Text(fx.label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = NavyCard,
                            labelColor = TextSecondary,
                            selectedContainerColor = accent.copy(alpha = 0.22f),
                            selectedLabelColor = TextPrimary,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = NavyBorder,
                            selectedBorderColor = accent,
                        ),
                        modifier = Modifier.testTag("cartoon_weather_${fx.id}"),
                    )
                }
            }
        }

        // Intensity Slider
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("FX & Mood Intensity", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Text("${(scene.fxIntensity * 100f).roundToInt()}%", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = ProGold)
            }
            Slider(
                value = scene.fxIntensity,
                onValueChange = onChangeIntensity,
                valueRange = 0.15f..1.0f,
                colors = SliderDefaults.colors(
                    thumbColor = ProGold,
                    activeTrackColor = ElectricCyan,
                    inactiveTrackColor = NavyBorder,
                ),
                modifier = Modifier.testTag("cartoon_fx_intensity_slider"),
            )
        }

        // 2. Lighting & Color Grading Mood
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = ProGold, modifier = Modifier.size(16.dp))
                Text(
                    text = "Lighting & Scene Mood",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                )
            }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cartoon_lighting_mood_row"),
            ) {
                items(CartoonLightingMood.entries, key = { it.id }) { mood ->
                    val selected = scene.lightingMood == mood
                    val accent = Color(mood.accentArgb)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) accent.copy(alpha = 0.22f) else NavyCard,
                        border = BorderStroke(1.dp, if (selected) accent else NavyBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectMood(mood) }
                            .testTag("cartoon_mood_${mood.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(accent),
                            )
                            Text(
                                text = mood.label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) TextPrimary else TextSecondary,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // 3. Scene Enter/Exit Transitions
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Scene Transition",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cartoon_transitions_row"),
            ) {
                items(CartoonSceneTransition.entries, key = { it.id }) { transition ->
                    val selected = scene.sceneTransition == transition
                    val accent = Color(transition.accentArgb)
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectTransition(transition) },
                        label = { Text(transition.label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = NavyCard,
                            labelColor = TextSecondary,
                            selectedContainerColor = ElectricBlueContainer,
                            selectedLabelColor = ProGold,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = NavyBorder,
                            selectedBorderColor = accent,
                        ),
                        modifier = Modifier.testTag("cartoon_transition_${transition.id}"),
                    )
                }
            }

            if (scene.sceneTransition != CartoonSceneTransition.CUT) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Transition Duration", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Text(
                        "${String.format(java.util.Locale.US, "%.1f", scene.transitionDurationMs / 1000f)}s",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = ElectricCyan,
                    )
                }
                Slider(
                    value = scene.transitionDurationMs.toFloat(),
                    onValueChange = { onChangeTransitionDuration(it.toLong()) },
                    valueRange = 300f..1200f,
                    colors = SliderDefaults.colors(
                        thumbColor = ElectricCyan,
                        activeTrackColor = ElectricBlueBright,
                        inactiveTrackColor = NavyBorder,
                    ),
                    modifier = Modifier.testTag("cartoon_transition_duration_slider"),
                )
            }
        }
    }
}

/**
 * Dedicated Multi-Scene Storyboard Sequencer System:
 * Shows every scene in sequence with reorder, duplicate, delete, transition badges,
 * total story runtime, and one-tap "Play Full Story" seamless multi-scene playback.
 */
@Composable
fun CartoonStoryboardPanel(
    scenes: List<CartoonSceneSpec>,
    activeSceneIndex: Int,
    isPlayingFullStory: Boolean,
    onSelectScene: (Int) -> Unit,
    onCreateScene: () -> Unit,
    onDuplicateScene: (Int) -> Unit,
    onDeleteScene: (Int) -> Unit,
    onMoveScene: (from: Int, to: Int) -> Unit,
    onTogglePlayFullStory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalStoryMs = scenes.sumOf { it.durationMs }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cartoon_storyboard_panel"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Storyboard Sequencer",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                )
                Text(
                    text = "${scenes.size} ${if (scenes.size == 1) "Scene" else "Scenes"} · Total ${TimeFormatter.formatDuration(totalStoryMs)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ProGold,
                )
            }
            Button(
                onClick = onTogglePlayFullStory,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isPlayingFullStory) StatusCrimson else StatusEmerald,
                    contentColor = Color(0xFF070A12),
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("cartoon_play_full_story_btn"),
            ) {
                Icon(
                    imageVector = if (isPlayingFullStory) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (isPlayingFullStory) "Stop Story" else "Play Story",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                )
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("cartoon_storyboard_row"),
        ) {
            itemsIndexed(scenes, key = { _, sc -> sc.sceneId }) { index, sc ->
                val isActive = index == activeSceneIndex
                val accent = Color(sc.backgroundStyle.previewAccentArgb)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isActive) ElectricBlueContainer.copy(alpha = 0.7f) else NavyCard,
                    border = BorderStroke(if (isActive) 2.dp else 1.dp, if (isActive) ProGold else NavyBorder),
                    modifier = Modifier
                        .width(172.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectScene(index) }
                        .testTag("cartoon_storyboard_scene_$index"),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = accent.copy(alpha = 0.25f),
                            ) {
                                Text(
                                    text = "#${index + 1}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                            Text(
                                text = TimeFormatter.formatDuration(sc.durationMs),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = ProGold,
                            )
                        }
                        Text(
                            text = sc.name,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${sc.backgroundStyle.label} · ${sc.layers.size} layers",
                            fontSize = 10.sp,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (sc.weatherFx != CartoonWeatherFx.NONE || sc.sceneTransition != CartoonSceneTransition.CUT) {
                            Text(
                                text = listOfNotNull(
                                    sc.weatherFx.takeIf { it != CartoonWeatherFx.NONE }?.badge,
                                    sc.sceneTransition.takeIf { it != CartoonSceneTransition.CUT }?.label,
                                ).joinToString(" · "),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ElectricCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        // Scene actions with full 48dp touch targets
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = { onMoveScene(index, index - 1) },
                                enabled = index > 0,
                                modifier = Modifier.testTag("cartoon_scene_move_left_$index"),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Move scene left", tint = if (index > 0) TextPrimary else TextMuted, modifier = Modifier.size(18.dp))
                            }
                            IconButton(
                                onClick = { onDuplicateScene(index) },
                                modifier = Modifier.testTag("cartoon_scene_dup_$index"),
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplicate scene", tint = ElectricBlueBright, modifier = Modifier.size(18.dp))
                            }
                            IconButton(
                                onClick = { onDeleteScene(index) },
                                enabled = scenes.size > 1,
                                modifier = Modifier.testTag("cartoon_scene_del_$index"),
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete scene", tint = if (scenes.size > 1) StatusCrimson else TextMuted, modifier = Modifier.size(18.dp))
                            }
                            IconButton(
                                onClick = { onMoveScene(index, index + 1) },
                                enabled = index < scenes.lastIndex,
                                modifier = Modifier.testTag("cartoon_scene_move_right_$index"),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Move scene right", tint = if (index < scenes.lastIndex) TextPrimary else TextMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onCreateScene,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, ElectricBlue),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("cartoon_storyboard_add_scene"),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, tint = ElectricBlueBright, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Add New Scene", color = ElectricBlueBright, fontWeight = FontWeight.Bold)
        }
    }
}
