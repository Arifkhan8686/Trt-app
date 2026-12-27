package com.example.ui.exports

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VideoCameraFront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.media.export.ExportMediaStoreHelper
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.ElectricBlueContainer
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyBorderSubtle
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavyVoid
import com.example.ui.theme.ProGold
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.StatusEmeraldContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Direct social share destinations for the KwaiCut-style Share Hub.
 * Always falls back cleanly to the Android system share chooser when a target app isn't installed.
 */
enum class SharePlatformTarget(
    val id: String,
    val label: String,
    val shortLabel: String,
    val packageName: String?,
    val brandColor: Color,
    val icon: ImageVector,
) {
    WHATSAPP("whatsapp", "WhatsApp", "WhatsApp", "com.whatsapp", Color(0xFF25D366), Icons.Rounded.Chat),
    INSTAGRAM("instagram", "Instagram Reels", "Reels", "com.instagram.android", Color(0xFFE1306C), Icons.Rounded.VideoCameraFront),
    YOUTUBE("youtube", "YouTube Shorts", "Shorts", "com.google.android.youtube", Color(0xFFFF2B4E), Icons.Rounded.PlayCircle),
    FACEBOOK("facebook", "Facebook", "Facebook", "com.facebook.katana", Color(0xFF2B82FF), Icons.Rounded.Public),
    MORE("more", "More Apps", "More", null, ProGold, Icons.Rounded.MoreHoriz),
}

/**
 * One-tap export presets tailored for KwaiCut-style short-video platforms.
 */
enum class KwaiCutPlatformPreset(
    val id: String,
    val label: String,
    val aspectLabel: String,
    val ratioId: String,
    val preferredResolutionId: String,
    val preferredFps: Int,
    val accent: Color,
) {
    REELS_SHORTS("reels_shorts", "Reels / Shorts", "9:16", "9:16", "1080p", 60, Color(0xFFE1306C)),
    WHATSAPP_STATUS("wa_status", "WA Status", "9:16", "9:16", "720p", 30, Color(0xFF25D366)),
    YOUTUBE_HD("youtube_hd", "YouTube HD", "16:9", "16:9", "1080p", 30, Color(0xFFFF2B4E)),
    INSTA_PORTRAIT("insta_4_5", "Insta Post", "4:5", "4:5", "1080p", 30, Color(0xFFF5C542)),
    SQUARE_FEED("square_1_1", "Square Feed", "1:1", "1:1", "1080p", 30, Color(0xFF22D3EE)),
}

sealed interface ShareLaunchResult {
    data class OpenedPlatform(val platform: SharePlatformTarget) : ShareLaunchResult
    data class OpenedChooser(val platform: SharePlatformTarget) : ShareLaunchResult
    data object FileUnavailable : ShareLaunchResult
    data class Failed(val reason: String) : ShareLaunchResult
}

/**
 * Play-policy compliant direct sharing & clipboard caption helper using FileProvider + ACTION_SEND.
 */
object KwaiCutShareHelper {
    val trendingHashtags: List<String> = listOf(
        "#Reels",
        "#Shorts",
        "#Viral",
        "#Trending",
        "#Story",
        "#Cartoon",
        "#Comedy",
        "#Status",
    )

    fun buildCaptionWithTags(
        baseTitle: String,
        selectedTags: Collection<String>,
    ): String {
        val cleanTitle = baseTitle.trim().ifBlank { "My Edit" }
        val tags = buildList {
            add("#NCCPRO")
            add("#ARIFSKP")
            selectedTags.forEach { t ->
                val normalized = if (t.startsWith("#")) t else "#$t"
                if (normalized !in this) add(normalized)
            }
        }.joinToString(" ")
        return "$cleanTitle · Made with NCC PRO\n$tags"
    }

    fun copyCaptionToClipboard(context: Context, caption: String): Boolean {
        return runCatching {
            val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                ?: return false
            manager.setPrimaryClip(ClipData.newPlainText("NCC PRO Caption", caption))
            true
        }.getOrDefault(false)
    }

    fun shareVideoToPlatform(
        context: Context,
        outputUriString: String,
        galleryUriString: String = "",
        title: String,
        captionText: String,
        platform: SharePlatformTarget,
    ): ShareLaunchResult {
        val uri = ExportMediaStoreHelper.resolveShareableUri(context, outputUriString, galleryUriString)
            ?: return ShareLaunchResult.FileUnavailable

        val baseIntent = Intent(Intent.ACTION_SEND).apply {
            type = "video/mp4"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, captionText)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        if (platform.packageName != null) {
            val directIntent = Intent(baseIntent).apply { setPackage(platform.packageName) }
            val openedDirect = runCatching { context.startActivity(directIntent) }.isSuccess
            if (openedDirect) return ShareLaunchResult.OpenedPlatform(platform)
        }

        val chooser = Intent.createChooser(baseIntent, "Share via ${platform.label}").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(chooser)
            ShareLaunchResult.OpenedChooser(platform)
        }.getOrElse { err ->
            ShareLaunchResult.Failed(err.message ?: "Unable to launch share sheet")
        }
    }
}

/**
 * Compact 1-tap social share strip embedded directly inside Completed Export cards.
 */
@Composable
fun KwaiCutQuickShareRow(
    onPlatformClick: (SharePlatformTarget) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("kwaicut_quick_share_row"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "Instant Share",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = TextSecondary,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SharePlatformTarget.entries.forEach { platform ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onPlatformClick(platform) }
                        .padding(horizontal = 4.dp, vertical = 4.dp)
                        .testTag("quick_share_${platform.id}"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(platform.brandColor.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = platform.icon,
                            contentDescription = "Share to ${platform.label}",
                            tint = platform.brandColor,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Text(
                        text = platform.shortLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Full KwaiCut-style Share Hub Bottom Sheet with:
 * - Direct platform buttons (WhatsApp, Instagram Reels, YouTube Shorts, Facebook, More)
 * - Auto-generated NCC PRO · ARIF SKP caption with toggleable trending hashtags
 * - 1-tap Copy Caption to clipboard
 * - Save to Gallery & Open Video actions
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ShareHubSheet(
    title: String,
    subtitle: String,
    outputUri: String,
    galleryUri: String = "",
    isSavedToGallery: Boolean = false,
    onSaveToGallery: (() -> Unit)? = null,
    onOpenVideo: (() -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val selectedTags = remember { mutableStateListOf("#Reels", "#Viral", "#Trending") }
    var captionText by remember(title) {
        mutableStateOf(KwaiCutShareHelper.buildCaptionWithTags(title, selectedTags))
    }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = NavyCard,
        contentColor = TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 6.dp)
                .testTag("share_hub_sheet"),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ProGold.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        tint = ProGold,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Share & Publish",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Platform Quick Share Icons Row
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = NavySurface,
                border = BorderStroke(1.dp, NavyBorderSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SharePlatformTarget.entries.forEach { platform ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    val result = KwaiCutShareHelper.shareVideoToPlatform(
                                        context = context,
                                        outputUriString = outputUri,
                                        galleryUriString = galleryUri,
                                        title = title,
                                        captionText = captionText,
                                        platform = platform,
                                    )
                                    when (result) {
                                        is ShareLaunchResult.OpenedPlatform -> {
                                            statusIsError = false
                                            statusMessage = "Opening ${result.platform.label}…"
                                        }
                                        is ShareLaunchResult.OpenedChooser -> {
                                            statusIsError = false
                                            statusMessage = "Opened share sheet for ${result.platform.label}"
                                        }
                                        ShareLaunchResult.FileUnavailable -> {
                                            statusIsError = true
                                            statusMessage = "Exported MP4 file is unavailable on device"
                                        }
                                        is ShareLaunchResult.Failed -> {
                                            statusIsError = true
                                            statusMessage = result.reason
                                        }
                                    }
                                }
                                .padding(vertical = 6.dp)
                                .testTag("share_hub_platform_${platform.id}"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(platform.brandColor.copy(alpha = 0.20f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = platform.icon,
                                    contentDescription = platform.label,
                                    tint = platform.brandColor,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            Text(
                                text = platform.shortLabel,
                                fontSize = 11.sp,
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

            // Caption & Hashtags Composer
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = ProGold,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Caption & Trending Tags",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            val copied = KwaiCutShareHelper.copyCaptionToClipboard(context, captionText)
                            statusIsError = !copied
                            statusMessage = if (copied) "Caption & hashtags copied!" else "Could not access clipboard"
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ProGold.copy(alpha = 0.65f)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("share_hub_copy_caption"),
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = ProGold, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Copy", color = ProGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedTextField(
                    value = captionText,
                    onValueChange = { captionText = it },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = NavySurface,
                        unfocusedContainerColor = NavySurface,
                        focusedBorderColor = ElectricBlueBright,
                        unfocusedBorderColor = NavyBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_hub_caption_input"),
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_hub_tags_row"),
                ) {
                    items(KwaiCutShareHelper.trendingHashtags, key = { it }) { tag ->
                        val active = tag in selectedTags
                        FilterChip(
                            selected = active,
                            onClick = {
                                if (active) selectedTags.remove(tag) else selectedTags.add(tag)
                                captionText = KwaiCutShareHelper.buildCaptionWithTags(title, selectedTags)
                            },
                            label = { Text(tag, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = NavySurface,
                                labelColor = TextSecondary,
                                selectedContainerColor = ElectricBlueContainer,
                                selectedLabelColor = ProGold,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = active,
                                borderColor = NavyBorder,
                                selectedBorderColor = ProGold,
                            ),
                            modifier = Modifier.testTag("share_hub_tag_${tag.removePrefix("#").lowercase()}"),
                        )
                    }
                }
            }

            // Feedback Banner
            statusMessage?.let { msg ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (statusIsError) StatusCrimson.copy(alpha = 0.16f) else StatusEmeraldContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (!statusIsError) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = StatusEmerald, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (statusIsError) StatusCrimson else StatusEmerald,
                        )
                    }
                }
            }

            // Secondary Actions: Save to Gallery & Open Video
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (onSaveToGallery != null) {
                    OutlinedButton(
                        onClick = onSaveToGallery,
                        enabled = !isSavedToGallery,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (isSavedToGallery) StatusEmerald else NavyBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("share_hub_save_gallery"),
                    ) {
                        Icon(
                            imageVector = if (isSavedToGallery) Icons.Rounded.DownloadDone else Icons.Rounded.SaveAlt,
                            contentDescription = null,
                            tint = if (isSavedToGallery) StatusEmerald else TextPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isSavedToGallery) "Saved" else "Save Gallery",
                            color = if (isSavedToGallery) StatusEmerald else TextPrimary,
                            maxLines = 1,
                        )
                    }
                }
                if (onOpenVideo != null) {
                    Button(
                        onClick = onOpenVideo,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("share_hub_open_video"),
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Play Video", maxLines = 1)
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}
