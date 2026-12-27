package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToKey
import androidx.lifecycle.ViewModelStore
import androidx.media3.common.util.UnstableApi
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.cartoon.CartoonBackgroundStyle
import com.example.cartoon.CartoonBubbleStyle
import com.example.cartoon.CartoonCameraEvaluator
import com.example.cartoon.CartoonEditorViewModel
import com.example.cartoon.CartoonExpression
import com.example.cartoon.CartoonFxConfig
import com.example.cartoon.CartoonLayerSpec
import com.example.cartoon.CartoonLayerType
import com.example.cartoon.CartoonLightingMood
import com.example.cartoon.CartoonReadyMadeActor
import com.example.cartoon.CartoonRenderer
import com.example.cartoon.CartoonStudioScreen
import com.example.data.local.NccProDatabase
import com.example.data.model.AspectRatioPreset
import com.example.data.model.ProjectType
import com.example.data.repository.ProjectRepository
import com.example.media.MediaImportManager
import com.example.ui.theme.NccProTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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
class CartoonAnimeJuiceAndDirectorTest {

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
                title = "2D Juice & Director Test",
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

    private fun createTrackedViewModel(): CartoonEditorViewModel {
        val vm = CartoonEditorViewModel(projectId, repository, importManager, context)
        viewModelStore.put("vm_${System.nanoTime()}", vm)
        return vm
    }

    @Test
    fun speedLinesCameraShakeCinemaBarsAndEmotionFxRenderDistinctFrames() {
        val base = renderFrame(CartoonFxConfig(), CartoonExpression.IDLE)
        val speed = renderFrame(CartoonFxConfig(speedLines = true), CartoonExpression.IDLE)
        val shake = renderFrame(CartoonFxConfig(cameraShake = true), CartoonExpression.IDLE)
        val cinema = renderFrame(CartoonFxConfig(cinemaBars = true), CartoonExpression.IDLE)
        val angry = renderFrame(CartoonFxConfig(), CartoonExpression.ANGRY)
        val scared = renderFrame(CartoonFxConfig(), CartoonExpression.SCARED)

        assertTrue("Speed lines should visibly draw radial burst lines", pixelDiff(base, speed) > 150)
        assertTrue("Camera shake should shift frame pixels", pixelDiff(base, shake) > 200)
        assertTrue("Cinema bars should draw letterbox bars", pixelDiff(base, cinema) > 400)
        assertTrue("ANGRY comic emotion FX should differ from NEUTRAL", pixelDiff(base, angry) > 20)
        assertTrue("SCARED comic emotion FX should differ from NEUTRAL", pixelDiff(base, scared) > 20)

        listOf(base, speed, shake, cinema, angry, scared).forEach { it.recycle() }
    }

    @Test
    fun newActionFxFlagsRoundTripThroughCameraLayerJson() {
        val cam = CartoonCameraEvaluator.createDefaultCameraLayer("scene_1", 8_000L).copy(
            fxSpeedLines = true,
            fxCameraShake = true,
            fxCinemaBars = true,
        )
        val parsed = CartoonLayerSpec.fromJsonString(cam.toJsonString())
        assertNotNull(parsed)
        assertTrue(parsed!!.fxSpeedLines)
        assertTrue(parsed.fxCameraShake)
        assertTrue(parsed.fxCinemaBars)
    }

    @Test
    fun directorStripComicPopAndFullscreenPreviewWorkEndToEnd() {
        val vm = createTrackedViewModel()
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

        composeRule.onNodeWithTag("cartoon_director_strip").performScrollTo().assertIsDisplayed()

        // Toggle Speed Lines, Camera Shake, Cinema Bars
        composeRule.onNodeWithTag("cartoon_fx_speed_lines_btn").performClick()
        composeRule.onNodeWithTag("cartoon_fx_camera_shake_btn").performClick()
        composeRule.onNodeWithTag("cartoon_fx_cinema_bars_btn").performClick()
        assertTrue(vm.uiState.value.activeScene.speedLines)
        assertTrue(vm.uiState.value.activeScene.cameraShake)
        assertTrue(vm.uiState.value.activeScene.cinemaBars)
        assertTrue(vm.uiState.value.cameraLayer!!.fxSpeedLines)
        assertTrue(vm.uiState.value.cameraLayer!!.fxCameraShake)
        assertTrue(vm.uiState.value.cameraLayer!!.fxCinemaBars)

        // Pop BOOM! comic starburst sticker
        composeRule.onNodeWithTag("cartoon_action_fx_row").performScrollToKey("pop_boom")
        composeRule.onNodeWithTag("cartoon_comic_pop_boom").performClick()
        assertTrue(
            vm.uiState.value.activeScene.layers.any {
                it.layerType == CartoonLayerType.SPEECH_BUBBLE &&
                    it.bubbleStyle == CartoonBubbleStyle.SHOUT_BURST &&
                    it.bubbleText == "BOOM!"
            }
        )

        // Apply 1-Tap Horror Scare Director Vibe
        composeRule.onNodeWithTag("cartoon_director_presets_row").performScrollToKey("horror_scare")
        composeRule.onNodeWithTag("cartoon_director_horror_scare").performClick()
        val scene = vm.uiState.value.activeScene
        assertEquals(CartoonBackgroundStyle.HAUNTED_MANSION, scene.backgroundStyle)
        assertEquals(CartoonLightingMood.HORROR_DARK, scene.lightingMood)
        assertTrue(scene.speedLines && scene.cameraShake && scene.cinemaBars)

        // Open & close Fullscreen Cinema Preview Dialog
        composeRule.onNodeWithTag("cartoon_fullscreen_preview_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cartoon_fullscreen_preview_dialog").assertExists()
        composeRule.onNodeWithTag("cartoon_fullscreen_close_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cartoon_fullscreen_preview_dialog").assertDoesNotExist()
    }

    private fun renderFrame(fx: CartoonFxConfig, expr: CartoonExpression): Bitmap {
        val bmp = Bitmap.createBitmap(240, 180, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.BLACK)
        val hero = CartoonReadyMadeActor.BOY.toLayerSpec("s1", 0L, 6_000L, 0.5f, 0.65f, zOrder = 1)
            .copy(baseExpression = expr)
        CartoonRenderer.drawCartoonFrame(
            canvas = canvas,
            width = 240f,
            height = 180f,
            backgroundStyle = CartoonBackgroundStyle.VILLAGE_HILLS,
            layers = listOf(hero),
            globalTimeMs = 1_250L,
            sceneFx = fx,
            sceneDurationMs = 6_000L,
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
