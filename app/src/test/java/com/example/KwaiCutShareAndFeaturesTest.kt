package com.example

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.TemplateRepository
import com.example.ui.exports.KwaiCutPlatformPreset
import com.example.ui.exports.KwaiCutQuickShareRow
import com.example.ui.exports.KwaiCutShareHelper
import com.example.ui.exports.ShareHubSheet
import com.example.ui.exports.SharePlatformTarget
import com.example.ui.home.components.KwaiCutQuickAction
import com.example.ui.home.components.KwaiCutQuickStrip
import com.example.ui.templates.TemplatesScreen
import com.example.ui.theme.NccProTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class KwaiCutShareAndFeaturesTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
    }

    @Test
    fun buildCaptionWithTagsAlwaysIncludesBrandTagsAndDeduplicates() {
        val caption = KwaiCutShareHelper.buildCaptionWithTags(
            baseTitle = "Village Comedy Reel",
            selectedTags = listOf("Reels", "#Reels", "#NCCPRO", "#Viral", "Comedy"),
        )
        assertTrue(caption.contains("Village Comedy Reel"))
        assertTrue(caption.contains("#NCCPRO"))
        assertTrue(caption.contains("#ARIFSKP"))
        assertTrue(caption.contains("#Reels"))
        assertTrue(caption.contains("#Viral"))
        assertTrue(caption.contains("#Comedy"))
        // Deduplication check
        val nccCount = Regex("#NCCPRO\\b").findAll(caption).count()
        val reelsCount = Regex("#Reels\\b").findAll(caption).count()
        assertEquals(1, nccCount)
        assertEquals(1, reelsCount)
    }

    @Test
    fun copyCaptionToClipboardPersistsText() {
        val sample = KwaiCutShareHelper.buildCaptionWithTags("My Short", listOf("#Shorts", "#Trending"))
        val copied = KwaiCutShareHelper.copyCaptionToClipboard(context, sample)
        assertTrue(copied)

        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val text = clipboard.primaryClip?.getItemAt(0)?.text?.toString()
        assertNotNull(text)
        assertEquals(sample, text)
    }

    @Test
    fun platformPresetsCoverCoreKwaiCutAspectRatios() {
        val ratios = KwaiCutPlatformPreset.entries.map { it.ratioId }.toSet()
        assertTrue("9:16" in ratios)
        assertTrue("16:9" in ratios)
        assertTrue("4:5" in ratios)
        assertTrue("1:1" in ratios)
        assertEquals(60, KwaiCutPlatformPreset.REELS_SHORTS.preferredFps)
        assertEquals("720p", KwaiCutPlatformPreset.WHATSAPP_STATUS.preferredResolutionId)
    }

    @Test
    fun quickShareRowAndShareHubSheetRenderPlatformsAndCopyCaption() {
        val tappedQuick = mutableListOf<SharePlatformTarget>()

        composeRule.setContent {
            NccProTheme {
                KwaiCutQuickShareRow(onPlatformClick = { tappedQuick.add(it) })
            }
        }

        SharePlatformTarget.entries.forEach { target ->
            composeRule.onNodeWithTag("quick_share_${target.id}").assertIsDisplayed()
        }
        composeRule.onNodeWithTag("quick_share_whatsapp").performClick()
        assertEquals(listOf(SharePlatformTarget.WHATSAPP), tappedQuick)
    }

    @Test
    fun shareHubSheetTogglesHashtagsAndCopiesUpdatedCaption() {
        composeRule.setContent {
            NccProTheme {
                ShareHubSheet(
                    title = "Diwali Edit",
                    subtitle = "1080p · 60 FPS · MP4",
                    outputUri = "",
                    onSaveToGallery = {},
                    onOpenVideo = {},
                    onDismiss = {},
                )
            }
        }

        composeRule.onNodeWithTag("share_hub_sheet").assertIsDisplayed()
        SharePlatformTarget.entries.forEach { platform ->
            composeRule.onNodeWithTag("share_hub_platform_${platform.id}").assertExists()
        }

        // Toggle #Comedy tag on and #Reels tag off
        composeRule.onNodeWithTag("share_hub_tags_row").performScrollToKey("#Comedy")
        composeRule.onNodeWithTag("share_hub_tag_comedy").performClick()
        composeRule.onNodeWithTag("share_hub_tags_row").performScrollToKey("#Reels")
        composeRule.onNodeWithTag("share_hub_tag_reels").performClick()
        composeRule.onNodeWithTag("share_hub_copy_caption").performClick()

        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val copied = clipboard.primaryClip?.getItemAt(0)?.text?.toString().orEmpty()
        assertTrue(copied.contains("Diwali Edit"))
        assertTrue(copied.contains("#NCCPRO"))
        assertTrue(copied.contains("#ARIFSKP"))
        assertTrue(copied.contains("#Comedy"))
        assertFalse(copied.contains("#Reels"))
    }

    @Test
    fun kwaiCutQuickStripTriggersCallbacks() {
        val clicked = mutableListOf<KwaiCutQuickAction>()

        composeRule.setContent {
            NccProTheme {
                KwaiCutQuickStrip(onActionClick = { clicked.add(it) })
            }
        }

        composeRule.onNodeWithTag("kwaicut_quick_strip").assertIsDisplayed()
        composeRule.onNodeWithTag("kwaicut_quick_strip_row").performScrollToKey("auto_cut")
        composeRule.onNodeWithTag("kwaicut_quick_auto_cut").performClick()
        composeRule.onNodeWithTag("kwaicut_quick_strip_row").performScrollToKey("cartoon")
        composeRule.onNodeWithTag("kwaicut_quick_cartoon").performClick()
        composeRule.onNodeWithTag("kwaicut_quick_strip_row").performScrollToKey("share_hub")
        composeRule.onNodeWithTag("kwaicut_quick_share_hub").performClick()

        assertEquals(
            listOf(
                KwaiCutQuickAction.AUTO_CUT,
                KwaiCutQuickAction.CARTOON_2D,
                KwaiCutQuickAction.SHARE_HUB,
            ),
            clicked,
        )
    }

    @Test
    fun templatesScreenFiltersBySearchRatioAndResetsEmptyState() {
        val repo = TemplateRepository()

        composeRule.setContent {
            NccProTheme {
                TemplatesScreen(
                    templateRepository = repo,
                    onUseTemplate = {},
                )
            }
        }

        // Search filters down to Neon Skyline Cut
        composeRule.onNodeWithTag("templates_search_input").performTextReplacement("Neon")
        composeRule.onNodeWithTag("templates_list").performScrollToKey("tpl_neon_noir")
        composeRule.onNodeWithTag("use_template_tpl_neon_noir").assertIsDisplayed()
        composeRule.onNodeWithTag("use_template_tpl_golden_coast").assertDoesNotExist()

        // Ratio mismatch triggers empty state
        composeRule.onNodeWithTag("templates_list").performScrollToKey("ratio_chips")
        composeRule.onNodeWithTag("template_ratios_row").performScrollToKey("9:16")
        composeRule.onNodeWithTag("template_ratio_9:16").performClick()
        composeRule.onNodeWithTag("templates_list").performScrollToKey("templates_empty_state")
        composeRule.onNodeWithTag("templates_empty_state").assertIsDisplayed()

        // Clear Filters restores templates
        composeRule.onNodeWithTag("templates_clear_filters").performClick()
        composeRule.onNodeWithTag("templates_list").performScrollToKey("tpl_golden_coast")
        composeRule.onNodeWithTag("use_template_tpl_golden_coast").assertIsDisplayed()
    }
}
