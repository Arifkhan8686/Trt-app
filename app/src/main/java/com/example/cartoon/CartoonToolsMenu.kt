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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.Publish
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.exports.KwaiCutQuickShareRow
import com.example.ui.exports.SharePlatformTarget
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

/**
 * Top-level Tool Menu categories displayed when opening the nested `<Tools>` menu.
 * Tapping any category smoothly opens its nested sub-menu with a Back breadcrumb.
 */
enum class CartoonToolCategory(
    val id: String,
    val label: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
) {
    CAST("cast", "Cast & Horror", "People, Ghosts, Animals", Icons.Rounded.Face, ProGold),
    ACTING("acting", "Acting & Hands", "Expressions & Gestures", Icons.Rounded.Mood, Color(0xFF38BDF8)),
    HORROR_FX("horror_fx", "Horror & FX", "Spooky Scenes & Weather", Icons.Rounded.DarkMode, Color(0xFFEF4444)),
    SCRIPT_STORY("script_story", "Script & Story", "Auto Dialogue & Scenes", Icons.Rounded.ChatBubbleOutline, Color(0xFF22C55E)),
    SCENE_PROPS("scene_props", "Scene & Props", "Backdrops, Bubbles, Layers", Icons.Rounded.Landscape, Color(0xFFF59E0B)),
    CAMERA_MOTION("camera_motion", "Camera & Motion", "Zoom Box & Keyframes", Icons.Rounded.Videocam, Color(0xFFA855F7)),
    AUDIO_VOICE("audio_voice", "Audio & Voice", "Voiceover, TTS & SFX", Icons.Rounded.GraphicEq, Color(0xFF22D3EE)),
    SHARE_EXPORT("share_export", "Share & Export", "Share Frame & MP4", Icons.Rounded.Share, Color(0xFF10B981)),
}

/**
 * Sub-menu tools inside each [CartoonToolCategory].
 */
@Composable
fun CartoonToolsMenuGrid(
    activeScene: CartoonSceneSpec,
    sceneCount: Int,
    onSelectCategory: (CartoonToolCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cartoon_tools_menu_grid"),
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
            ) {
                Icon(Icons.Rounded.GridView, contentDescription = null, tint = ProGold, modifier = Modifier.size(18.dp))
                Text(
                    text = "Tools Menu",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                )
            }
            Text(
                text = "Tap any tool to open inside",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
        }

        // Clean 2-column responsive grid of Tools categories
        val rows = CartoonToolCategory.entries.chunked(2)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    pair.forEach { cat ->
                        val badgeText = when (cat) {
                            CartoonToolCategory.HORROR_FX ->
                                if (activeScene.weatherFx != CartoonWeatherFx.NONE) activeScene.weatherFx.badge
                                else if (activeScene.backgroundStyle.isHorrorScene) "Horror" else null
                            CartoonToolCategory.SCRIPT_STORY -> if (sceneCount > 1) "$sceneCount Scenes" else "Auto"
                            CartoonToolCategory.SHARE_EXPORT -> "PNG/MP4"
                            else -> null
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = NavyCard,
                            border = BorderStroke(1.dp, NavyBorder),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectCategory(cat) }
                                .testTag("cartoon_tool_cat_${cat.id}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(cat.accent.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = cat.icon,
                                        contentDescription = cat.label,
                                        tint = cat.accent,
                                        modifier = Modifier.size(19.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = cat.label,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false),
                                        )
                                        if (badgeText != null) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(5.dp))
                                                    .background(cat.accent.copy(alpha = 0.25f))
                                                    .padding(horizontal = 4.dp, vertical = 1.dp),
                                            ) {
                                                Text(
                                                    text = badgeText,
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = cat.accent,
                                                    maxLines = 1,
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = cat.subtitle,
                                        fontSize = 10.sp,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = TextMuted,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Breadcrumb header shown INSIDE an opened nested tool panel (`← Tools / <Tool Name>`).
 */
@Composable
fun CartoonNestedToolHeader(
    category: CartoonToolCategory,
    onBackToTools: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = NavySurface,
        border = BorderStroke(1.dp, category.accent.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("cartoon_nested_tool_header"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            IconButton(
                onClick = onBackToTools,
                modifier = Modifier.testTag("cartoon_tools_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to Tools Menu",
                    tint = ProGold,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(
                text = "Tools",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary,
            )
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(category.accent.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(category.icon, contentDescription = null, tint = category.accent, modifier = Modifier.size(14.dp))
            }
            Text(
                text = category.label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/**
 * Dedicated Horror Story Quick Pack Panel inside the `Horror & FX` tool category:
 * 1-tap spooky backgrounds (Haunted Haveli, Graveyard, Dark Corridor, Abandoned Well) + Horror Cast.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CartoonHorrorPackPanel(
    selectedBackground: CartoonBackgroundStyle,
    onSelectHorrorScene: (CartoonBackgroundStyle) -> Unit,
    onAddHorrorActor: (CartoonReadyMadeActor) -> Unit,
    onApplyHorrorMoodPack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val horrorScenes = CartoonBackgroundStyle.horrorScenes
    val horrorActors = CartoonReadyMadeActor.byCategory(CartoonActorCategory.HORROR)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cartoon_horror_pack_panel"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Horror Story Backdrops",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFFFCA5A5),
            )
            OutlinedButton(
                onClick = onApplyHorrorMoodPack,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, StatusCrimson),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("cartoon_apply_horror_mood_btn"),
            ) {
                Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = StatusCrimson, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Spooky FX", color = Color(0xFFFCA5A5), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("cartoon_horror_scenes_row"),
        ) {
            items(horrorScenes, key = { it.id }) { bg ->
                val selected = selectedBackground == bg
                val accent = Color(bg.previewAccentArgb)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) accent.copy(alpha = 0.25f) else NavyCard,
                    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) accent else NavyBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectHorrorScene(bg) }
                        .testTag("cartoon_horror_bg_${bg.id}"),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = bg.label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color(0xFFFEE2E2) else TextPrimary,
                            maxLines = 1,
                        )
                        Text(
                            text = bg.subtitle,
                            fontSize = 10.sp,
                            color = TextSecondary,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        if (horrorActors.isNotEmpty()) {
            Text(
                text = "Add Horror Characters (1-Tap)",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                horrorActors.forEach { actor ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1F1118),
                        border = BorderStroke(1.dp, StatusCrimson.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onAddHorrorActor(actor) }
                            .testTag("cartoon_add_horror_${actor.id}"),
                    ) {
                        Text(
                            text = "+ ${actor.bilingualLabel}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFECACA),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Dedicated Share & Export Tool Panel inside the 2D Cartoon Studio:
 * - Instant Frame PNG Share (WhatsApp / Instagram Reels / YouTube Shorts / Facebook / More)
 * - Copy ready-made #NCCPRO #ARIFSKP caption & hashtags
 * - Jump straight to MP4 Export Sheet (with locked 3s outro & Video Share Hub)
 */
@Composable
fun CartoonShareToolPanel(
    sceneName: String,
    hasCompletedVideo: Boolean,
    onShareFrameToPlatform: (SharePlatformTarget?) -> Unit,
    onCopyCaption: () -> Unit,
    onOpenExportSheet: () -> Unit,
    onOpenLastExportShareHub: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cartoon_share_tool_panel"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Share Cartoon Scene & Video",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary,
        )

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = NavyCard,
            border = BorderStroke(1.dp, StatusEmerald.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Share Current Frame (PNG) — \"$sceneName\"",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = StatusEmerald,
                )
                KwaiCutQuickShareRow(
                    onPlatformClick = { target -> onShareFrameToPlatform(target) },
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = { onShareFrameToPlatform(null) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ElectricCyan),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("cartoon_share_frame_button"),
                    ) {
                        Icon(Icons.Rounded.Image, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Share Image", color = ElectricCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onCopyCaption,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ProGold),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("cartoon_share_copy_caption"),
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = ProGold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Copy Tags", color = ProGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = onOpenExportSheet,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ProGold, contentColor = Color(0xFF070A12)),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("cartoon_share_export_mp4_btn"),
            ) {
                Icon(Icons.Rounded.Publish, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Export MP4", fontWeight = FontWeight.Bold)
            }
            if (hasCompletedVideo) {
                Button(
                    onClick = onOpenLastExportShareHub,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StatusEmerald, contentColor = Color(0xFF070A12)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("cartoon_share_video_hub_btn"),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share Video", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
