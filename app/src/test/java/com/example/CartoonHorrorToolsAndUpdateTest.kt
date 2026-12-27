package com.example

import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToKeyAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToKey
import androidx.lifecycle.ViewModelStore
import androidx.media3.common.util.UnstableApi
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.cartoon.CartoonActorCategory
import com.example.cartoon.CartoonBackgroundStyle
import com.example.cartoon.CartoonEditorViewModel
import com.example.cartoon.CartoonLightingMood
import com.example.cartoon.CartoonReadyMadeActor
import com.example.cartoon.CartoonRenderer
import com.example.cartoon.CartoonScriptParser
import com.example.cartoon.CartoonScriptPreset
import com.example.cartoon.CartoonStudioScreen
import com.example.core.AppUpdateHelper
import com.example.data.local.NccProDatabase
import com.example.data.local.UserPreferencesDataStore
import com.example.data.model.AspectRatioPreset
import com.example.data.model.ProjectType
import com.example.data.repository.ProjectRepository
import com.example.media.MediaImportManager
import com.example.ui.settings.SettingsScreen
import com.example.ui.settings.SettingsViewModel
import com.example.ui.theme.NccProTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@androidx.annotation.OptIn(UnstableApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CartoonHorrorToolsAndUpdateTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var db: NccProDatabase
    private lateinit var repository: ProjectRepository
    private lateinit var importManager: MediaImportManager
    private lateinit var viewModelStore: ViewModelStore
    private var projectId: Long = 0L

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, NccProDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = ProjectRepository(
            projectDao = db.projectDao(),
            exportRecordDao = db.exportRecordDao(),
            mediaClipDao = db.mediaClipDao(),
            timelineTrackItemDao = db.timelineTrackItemDao(),
        )
        importManager = MediaImportManager(context)
        viewModelStore = ViewModelStore()
        projectId = runBlocking {
            repository.createProject(
                title = "Horror Cartoon & Tools Test",
                projectType = ProjectType.VIDEO,
                aspectRatio = AspectRatioPreset.RATIO_16_9,
                targetFps = 30,
                targetResolution = "1080p",
            )
        }
    }

    @After
    fun tearDown() {
        viewModelStore.clear()
        db.close()
    }

    private fun createTrackedCartoonViewModel(): CartoonEditorViewModel {
        val vm = CartoonEditorViewModel(projectId, repository, importManager, context)
        viewModelStore.put("cartoon_vm_${System.nanoTime()}", vm)
        return vm
    }

    @Test
    fun allFourHorrorBackgroundsRenderDistinctFrames() {
        val village = renderBg(CartoonBackgroundStyle.VILLAGE_HILLS)
        val mansion = renderBg(CartoonBackgroundStyle.HAUNTED_MANSION)
        val graveyard = renderBg(CartoonBackgroundStyle.GRAVEYARD_NIGHT)
        val corridor = renderBg(CartoonBackgroundStyle.DARK_CORRIDOR)
        val well = renderBg(CartoonBackgroundStyle.ABANDONED_WELL)

        assertTrue("HAUNTED_MANSION should differ from VILLAGE_HILLS", pixelDiff(village, mansion) > 2_000)
        assertTrue("GRAVEYARD_NIGHT should differ from VILLAGE_HILLS", pixelDiff(village, graveyard) > 2_000)
        assertTrue("DARK_CORRIDOR should differ from VILLAGE_HILLS", pixelDiff(village, corridor) > 2_000)
        assertTrue("ABANDONED_WELL should differ from VILLAGE_HILLS", pixelDiff(village, well) > 2_000)

        assertTrue("HAUNTED_MANSION should differ from GRAVEYARD_NIGHT", pixelDiff(mansion, graveyard) > 1_000)
        assertTrue("DARK_CORRIDOR should differ from ABANDONED_WELL", pixelDiff(corridor, well) > 1_000)

        listOf(village, mansion, graveyard, corridor, well).forEach { it.recycle() }
    }

    @Test
    fun horrorCastAndScriptPresetsAreReadyAndValid() {
        val horrorActors = CartoonReadyMadeActor.byCategory(CartoonActorCategory.HORROR)
        val ids = horrorActors.map { it.id }.toSet()
        assertTrue(ids.contains("ghost_spirit"))
        assertTrue(ids.contains("witch_chudail"))
        assertTrue(ids.contains("skeleton_spook"))

        val presets = listOf(
            CartoonScriptPreset.HAUNTED_HAVELI,
            CartoonScriptPreset.GRAVEYARD_MIDNIGHT,
            CartoonScriptPreset.SHADOW_HALLWAY,
        )
        presets.forEach { preset ->
            assertTrue("Preset ${preset.id} should use a horror background", preset.backgroundStyle.isHorrorScene)
            assertTrue(
                "Preset ${preset.id} should use a dark/horror lighting mood",
                preset.lightingMood == CartoonLightingMood.HORROR_DARK ||
                    preset.lightingMood == CartoonLightingMood.NIGHT_BLUE,
            )
            val lines = CartoonScriptParser.parse(preset.scriptText)
            assertTrue("Preset ${preset.id} should parse multiple dialogue lines", lines.size >= 2)
        }
    }

    @Test
    fun nestedToolsMenuOpensHorrorPackAndShareTool() {
        val vm = createTrackedCartoonViewModel()
        composeRule.setContent {
            NccProTheme {
                CartoonStudioScreen(
                    projectId = projectId,
                    projectRepository = repository,
                    mediaImportManager = importManager,
                    onNavigateBack = {},
                    onOpenWorkspace = {},
                    onOpenExport = {},
                    viewModel = vm,
                )
            }
        }

        // Open nested <Tools> menu grid
        composeRule.onNodeWithTag("cartoon_tabs_row").performScrollTo().performScrollToKey("tools_menu_btn")
        composeRule.onNodeWithTag("cartoon_tools_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cartoon_tools_menu_grid").performScrollTo().assertIsDisplayed()

        // Drill into Horror & FX nested menu
        composeRule.onNodeWithTag("cartoon_tool_cat_horror_fx").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cartoon_nested_tool_header").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("cartoon_horror_pack_panel").performScrollTo().assertIsDisplayed()

        // Select Haunted Mansion backdrop inside Horror pack
        composeRule.onNodeWithTag("cartoon_horror_bg_haunted_mansion").performScrollTo().performClick()
        assertEquals(CartoonBackgroundStyle.HAUNTED_MANSION, vm.uiState.value.activeScene.backgroundStyle)

        // Back breadcrumb returns to Tools menu grid
        composeRule.onNodeWithTag("cartoon_tools_back_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("cartoon_tools_menu_grid").performScrollTo().assertIsDisplayed()

        // Drill into Share & Export tool and copy caption tags
        composeRule.onNodeWithTag("cartoon_tool_cat_share_export").performScrollTo().performClick()
        composeRule.onNodeWithTag("cartoon_share_tool_panel").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("cartoon_share_copy_caption").performScrollTo().performClick()
        composeRule.waitForIdle()

        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val copied = clipboard.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
        assertTrue("Copied caption should include #NCCPRO", copied.contains("#NCCPRO"))
        assertTrue("Copied caption should include #ARIFSKP", copied.contains("#ARIFSKP"))
    }

    @Test
    fun appUpdateHelperAndSettingsAutoUpdateCardWork() {
        val status = AppUpdateHelper.checkForUpdates(context)
        assertEquals(BuildConfig.VERSION_NAME, status.versionName)
        assertEquals(BuildConfig.VERSION_CODE, status.versionCode)
        assertTrue(status.installerLabel.isNotBlank())

        val dataStore = UserPreferencesDataStore(context)
        val settingsVm = SettingsViewModel(dataStore, context)
        viewModelStore.put("settings_vm_${System.nanoTime()}", settingsVm)

        composeRule.setContent {
            NccProTheme {
                SettingsScreen(viewModel = settingsVm)
            }
        }

        composeRule.onNode(hasScrollToKeyAction()).performScrollToKey("app_updates")
        composeRule.onNodeWithTag("settings_updates_card").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_auto_update_switch").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_check_update_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_update_status_text").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_open_play_store_button").assertIsDisplayed()
    }

    private fun renderBg(style: CartoonBackgroundStyle): Bitmap {
        val bmp = Bitmap.createBitmap(240, 180, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.BLACK)
        CartoonRenderer.drawCartoonFrame(
            canvas = canvas,
            width = 240f,
            height = 180f,
            backgroundStyle = style,
            layers = emptyList(),
            globalTimeMs = 1_200L,
        )
        return bmp
    }

    private fun pixelDiff(a: Bitmap, b: Bitmap): Int {
        var diff = 0
        for (y in 0 until a.height step 2) {
            for (x in 0 until a.width step 2) {
                if (a.getPixel(x, y) != b.getPixel(x, y)) diff++
            }
        }
        return diff
    }
}
