package com.example.ui.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NavyBorderSubtle
import com.example.ui.theme.NavyCard
import com.example.ui.theme.ProGold
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.StatusTeal
import com.example.ui.theme.StatusViolet
import com.example.ui.theme.TextPrimary

enum class KwaiCutQuickAction(
    val id: String,
    val label: String,
    val badge: String?,
    val icon: ImageVector,
    val accent: Color,
) {
    AUTO_CUT("auto_cut", "Auto Cut", "9:16", Icons.Rounded.MovieFilter, Color(0xFFFF3B5C)),
    BEAT_SYNC("beat_sync", "Beat Sync", "60FPS", Icons.Rounded.GraphicEq, ElectricCyan),
    REEL_TEMPLATES("templates", "Templates", "HOT", Icons.Rounded.DashboardCustomize, ProGold),
    AUTO_CAPTIONS("captions", "Captions", "AI", Icons.Rounded.ClosedCaption, ElectricBlueBright),
    REMOVE_BG("remove_bg", "Cutout", "BG", Icons.Rounded.ContentCut, StatusTeal),
    CARTOON_2D("cartoon", "2D Cartoon", "NEW", Icons.Rounded.Face, ProGold),
    STORY_3D("story_3d", "Story Studio", "16:9", Icons.Rounded.AutoAwesome, StatusViolet),
    SLOW_MO("slow_mo", "Speed FX", null, Icons.Rounded.SlowMotionVideo, Color(0xFFFB923C)),
    SHARE_HUB("share_hub", "Share Hub", null, Icons.Rounded.Share, StatusEmerald),
}

/**
 * Horizontal KwaiCut-style quick feature strip giving instant 1-tap access
 * to Reels Auto Cut, Beat Sync, Captions, Cutout BG, 2D/3D Story Studios, Templates, and Share Hub.
 */
@Composable
fun KwaiCutQuickStrip(
    onActionClick: (KwaiCutQuickAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("kwaicut_quick_strip"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "Quick Create & Share",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.testTag("kwaicut_quick_strip_row"),
        ) {
            items(KwaiCutQuickAction.entries, key = { it.id }) { action ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = NavyCard,
                    border = BorderStroke(1.dp, NavyBorderSubtle),
                    modifier = Modifier
                        .width(78.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onActionClick(action) }
                        .testTag("kwaicut_quick_${action.id}"),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 10.dp),
                    ) {
                        if (action.badge != null) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(action.accent)
                                    .padding(horizontal = 4.dp, vertical = 1.dp),
                            ) {
                                Text(
                                    text = action.badge,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF070A12),
                                    maxLines = 1,
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(action.accent.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = action.icon,
                                    contentDescription = action.label,
                                    tint = action.accent,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Text(
                                text = action.label,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}
