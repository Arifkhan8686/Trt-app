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
import androidx.compose.ui.test.performTextReplacement
import androidx.media3.common.util.UnstableApi
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.cartoon.CartoonAnimationType
import com.example.cartoon.CartoonBackgroundStyle
import com.example.cartoon.CartoonCameraEvaluator
import com.example.cartoon.CartoonCameraPreset
import com.example.cartoon.CartoonEditorViewModel
import com.example.cartoon.CartoonExportConfig
import com.example.cartoon.CartoonExpression
import com.example.cartoon.CartoonHandGesture
import com.example.cartoon.CartoonLayerSpec
import com.example.cartoon.CartoonLayerType
import com.example.cartoon.CartoonReadyMadeActor
import com.example.cartoon.CartoonRenderer
import com.example.cartoon.CartoonStudioScreen
import com.example.data.local.NccProDatabase
import com.example.data.model.AspectRatioPreset
import com.example.data.model.ProjectType
import com.example.data.repository.ProjectRepository
import com.example.media.MediaImportManager
import com.example.media.export.OutroConfig
import com.example.ui.theme.NccProTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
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

@androidx.annotation.OptIn(UnstableApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CartoonCameraAndLibrariesTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var db: NccProDatabase
    private lateinit var repository: ProjectRepository
    private lateinit var importManager: MediaImportManager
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
        projectId = runBlocking {
            repository.createProject(
                title = "Camera & Searchable Libraries Test",
                projectType = ProjectType.VIDEO,
                aspectRatio = AspectRatioPreset.RATIO_16_9,
                targetFps = 30,
                targetResolution = "1080p",
            )
        }
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun searchableExpressionAndHandGestureLibrariesMatchKeywords() {
        assertTrue(CartoonExpression.SCARED in CartoonExpression.search("scared"))
        assertTrue(CartoonExpression.GHOST_FLYING in CartoonExpression.search("ghost"))
        assertTrue(CartoonExpression.CARRYING_HEAVY in CartoonExpression.search("heavy"))
        assertTrue(CartoonExpression.RANG_FESTIVAL in CartoonExpression.search("rang"))
        assertTrue(CartoonExpression.CRYING in CartoonExpression.search("cry"))
        assertTrue(CartoonExpression.SLEEPY in CartoonExpression.search("sleep"))
        assertEquals(CartoonExpression.entries.size, CartoonExpression.search("").size)

        assertTrue(CartoonHandGesture.HUGGING in CartoonHandGesture.search("hug"))
        assertTrue(CartoonHandGesture.IDEA_LEFT in CartoonHandGesture.search("idea"))
        assertTrue(CartoonHandGesture.IDEA_RIGHT in CartoonHandGesture.search("idea"))
        assertTrue(CartoonHandGesture.HOLDING_OBJECT in CartoonHandGesture.search("hold"))
        assertTrue(CartoonHandGesture.POINTING_LEFT in CartoonHandGesture.search("point"))
        assertTrue(CartoonHandGesture.WAVING_RIGHT in CartoonHandGesture.search("wave"))
        assertEquals(CartoonHandGesture.entries.size, CartoonHandGesture.search("   ").size)
    }

    @Test
    fun layerSpecJsonRoundTripPreservesHandGestureAndCameraType() {
        val original = CartoonCameraEvaluator.createDefaultCameraLayer("scene_1", 8_000L)
            .copy(
                posX = 0.36f,
                posY = 0.48f,
                scale = 1.55f,
                rotationDeg = -3.5f,
                backgroundStyle = CartoonBackgroundStyle.HOUSE_YARD,
                handGesture = CartoonHandGesture.IDEA_RIGHT,
                baseExpression = CartoonExpression.GHOST_FLYING,
            )

        val json = original.toJsonString()
        val parsed = CartoonLayerSpec.fromJsonString(json)
        assertNotNull(parsed)
        assertEquals(CartoonLayerType.CAMERA, parsed?.layerType)
        assertEquals(CartoonBackgroundStyle.HOUSE_YARD, parsed?.backgroundStyle)
        assertEquals(CartoonHandGesture.IDEA_RIGHT, parsed?.handGesture)
        assertEquals(CartoonExpression.GHOST_FLYING, parsed?.baseExpression)
        assertEquals(1.55f, parsed!!.scale, 0.001f)
        assertEquals(0.36f, parsed.posX, 0.001f)
    }

    @Test
    fun cameraEvaluatorInterpolatesKeyframesAndRendersFrameOverlay() {
        val camLayer = CartoonCameraEvaluator.createDefaultCameraLayer("s1", 6_000L)
            .withMotionKeyframe(0L, 0.50f, 0.50f, 1.0f, 0f, 1f)
            .withMotionKeyframe(4_000L, 0.34f, 0.44f, 1.6f, -4f, 1f)

        val startFrame = CartoonCameraEvaluator.evaluateCameraAt(listOf(camLayer), 0L)
        val midFrame = CartoonCameraEvaluator.evaluateCameraAt(listOf(camLayer), 2_000L)
        val endFrame = CartoonCameraEvaluator.evaluateCameraAt(listOf(camLayer), 4_000L)

        assertTrue(startFrame.isActive)
        assertFalse(startFrame.hasTransform)
        assertTrue(midFrame.hasTransform)
        assertTrue(midFrame.zoom in 1.1f..1.5f)
        assertEquals(1.6f, endFrame.zoom, 0.02f)

        val actor = CartoonReadyMadeActor.BOY.toLayerSpec("s1", 0L, 6_000L, 0.50f, 0.68f, zOrder = 1)
            .copy(
                baseExpression = CartoonExpression.RANG_FESTIVAL,
                handGesture = CartoonHandGesture.HUGGING,
            )

        val liveBitmap = renderFrame(listOf(actor, camLayer), 4_000L, applyCamera = true, showOverlay = false)
        val boxBitmap = renderFrame(listOf(actor, camLayer), 4_000L, applyCamera = false, showOverlay = true)

        assertTrue(bitmapPixelDiff(liveBitmap, boxBitmap) > 200)
        liveBitmap.recycle()
        boxBitmap.recycle()
    }

    @Test
    fun houseYardAndNewExpressionsAndHandGesturesRenderDistinctPixels() {
        val baseActor = CartoonReadyMadeActor.MAN.toLayerSpec("s1", 0L, 8_000L, 0.50f, 0.68f, zOrder = 1)
        val neutralBmp = renderFrame(listOf(baseActor), 1_200L, bg = CartoonBackgroundStyle.HOUSE_YARD)

        val expressions = listOf(
            CartoonExpression.SCARED,
            CartoonExpression.GHOST_FLYING,
            CartoonExpression.CARRYING_HEAVY,
            CartoonExpression.RANG_FESTIVAL,
        )
        for (expr in expressions) {
            val bmp = renderFrame(listOf(baseActor.copy(baseExpression = expr)), 1_200L, bg = CartoonBackgroundStyle.HOUSE_YARD)
            assertTrue("Expression $expr should render distinct pixels", bitmapPixelDiff(neutralBmp, bmp) > 50)
            bmp.recycle()
        }

        val gestures = listOf(
            CartoonHandGesture.HUGGING,
            CartoonHandGesture.IDEA_LEFT,
            CartoonHandGesture.IDEA_RIGHT,
            CartoonHandGesture.HOLDING_OBJECT,
        )
        for (gesture in gestures) {
            val bmp = renderFrame(listOf(baseActor.copy(handGesture = gesture)), 1_200L, bg = CartoonBackgroundStyle.HOUSE_YARD)
            assertTrue("Hand gesture $gesture should render distinct pixels", bitmapPixelDiff(neutralBmp, bmp) > 40)
            bmp.recycle()
        }

        val villageBmp = renderFrame(listOf(baseActor), 1_200L, bg = CartoonBackgroundStyle.VILLAGE_HILLS)
        assertTrue("HOUSE_YARD should look distinct from VILLAGE_HILLS", bitmapPixelDiff(neutralBmp, villageBmp) > 500)
        villageBmp.recycle()
        neutralBmp.recycle()
    }

    @Test
    fun viewModelCameraExpressionHandActionsTimelineAndLockedOutroWork() {
        val vm = CartoonEditorViewModel(projectId, repository, importManager, context)

        // Default locked 3s branded outro
        val cfg = CartoonExportConfig()
        assertEquals(3, OutroConfig.MANDATORY_DURATION_SECONDS)
        assertEquals(3_000L, cfg.enforcedOutro.durationMs)
        assertEquals(3, cfg.enforcedOutro.sanitizedDurationSeconds)
        assertTrue(cfg.enforcedOutro.enabled)
        assertTrue(cfg.enforcedOutro.isMandatoryActive)

        // Select scene background HOUSE_YARD and verify camera layer syncs it
        vm.selectOrCreateCameraLayer()
        vm.selectBuiltInBackground(CartoonBackgroundStyle.HOUSE_YARD)
        assertEquals(CartoonBackgroundStyle.HOUSE_YARD, vm.uiState.value.cameraLayer?.backgroundStyle)

        // Apply camera preset + keyframe + reset
        vm.applyCameraPreset(CartoonCameraPreset.LEFT_FOCUS)
        assertEquals(CartoonCameraPreset.LEFT_FOCUS.zoom, vm.uiState.value.cameraLayer?.scale ?: 0f, 0.02f)
        vm.recordCameraKeyframe()
        assertEquals(1, vm.uiState.value.cameraLayer?.motionKeyframes?.size)
        vm.resetCamera()
        assertEquals(1.0f, vm.uiState.value.cameraLayer?.scale ?: 0f, 0.01f)
        assertEquals(0, vm.uiState.value.cameraLayer?.motionKeyframes?.size)

        // Apply searchable expression & hand gesture
        vm.applyExpressionLibraryItem(CartoonExpression.CARRYING_HEAVY)
        assertEquals(CartoonExpression.CARRYING_HEAVY, vm.uiState.value.selectedCharacter?.baseExpression)
        vm.applyHandGesture(CartoonHandGesture.IDEA_RIGHT)
        assertEquals(CartoonHandGesture.IDEA_RIGHT, vm.uiState.value.selectedCharacter?.handGesture)

        // Per-character quick action chip
        val heroId = vm.uiState.value.layers.first { it.layerType == CartoonLayerType.CHARACTER }.layerId
        vm.applyCharacterQuickAction(heroId, CartoonAnimationType.WALK_SLIDE)
        assertEquals(CartoonAnimationType.WALK_SLIDE, vm.uiState.value.layers.first { it.layerId == heroId }.animationType)
        vm.applyCharacterQuickAction(heroId, CartoonAnimationType.SIT)
        assertEquals(CartoonAnimationType.SIT, vm.uiState.value.layers.first { it.layerId == heroId }.animationType)

        // Split, Duplicate, Delete, Undo, Redo
        val beforeCount = vm.uiState.value.layers.size
        vm.duplicateLayer(heroId)
        assertEquals(beforeCount + 1, vm.uiState.value.layers.size)
        vm.splitSelectedLayerAtPlayhead()
        assertEquals(beforeCount + 2, vm.uiState.value.layers.size)
        val splitId = vm.uiState.value.selectedLayerId!!
        vm.deleteLayer(splitId)
        assertEquals(beforeCount + 1, vm.uiState.value.layers.size)
        vm.undo()
        assertEquals(beforeCount + 2, vm.uiState.value.layers.size)
        vm.redo()
        assertEquals(beforeCount + 1, vm.uiState.value.layers.size)
    }

    @Test
    fun composeStudioSmokeTestForSearchBarsAndCameraTrack() {
        val vm = CartoonEditorViewModel(projectId, repository, importManager, context)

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

        // Camera track bar exists and tapping Camera track header opens camera tab & creates camera layer
        composeRule.onNodeWithTag("cartoon_timeline_camera_default_bar").assertExists()
        composeRule.onNodeWithTag("cartoon_track_header_camera").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertNotNull(vm.uiState.value.cameraLayer)
        composeRule.onNodeWithTag("cartoon_camera_panel").performScrollTo().assertIsDisplayed()

        // Expressions tab search bar
        composeRule.onNodeWithTag("cartoon_tabs_row").performScrollTo().performScrollToKey("expressions")
        composeRule.onNodeWithTag("cartoon_tab_expressions").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cartoon_expr_search_input").performScrollTo().performTextReplacement("ghost")
        composeRule.onNodeWithTag("cartoon_expr_lib_ghost_flying").performScrollTo().performClick()
        assertEquals(CartoonExpression.GHOST_FLYING, vm.uiState.value.selectedCharacter?.baseExpression)

        // Hands tab search bar
        composeRule.onNodeWithTag("cartoon_tabs_row").performScrollTo().performScrollToKey("hands")
        composeRule.onNodeWithTag("cartoon_tab_hands").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cartoon_hand_search_input").performScrollTo().performTextReplacement("idea")
        composeRule.onNodeWithTag("cartoon_hand_lib_idea_left").performScrollTo().performClick()
        assertEquals(CartoonHandGesture.IDEA_LEFT, vm.uiState.value.selectedCharacter?.handGesture)
    }

    private fun renderFrame(
        layers: List<CartoonLayerSpec>,
        timeMs: Long,
        bg: CartoonBackgroundStyle = CartoonBackgroundStyle.HOUSE_YARD,
        applyCamera: Boolean = true,
        showOverlay: Boolean = false,
    ): Bitmap {
        val bmp = Bitmap.createBitmap(240, 180, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.BLACK)
        CartoonRenderer.drawCartoonFrame(
            canvas = canvas,
            width = 240f,
            height = 180f,
            backgroundStyle = bg,
            layers = layers,
            globalTimeMs = timeMs,
            audioItems = emptyList(),
            context = context,
            selectedLayerId = null,
            showKeyframePath = false,
            drawBackground = true,
            applyCameraTransform = applyCamera,
            showCameraFrameOverlay = showOverlay,
        )
        return bmp
    }

    private fun bitmapPixelDiff(a: Bitmap, b: Bitmap): Int {
        var diff = 0
        for (y in 0 until a.height step 2) {
            for (x in 0 until a.width step 2) {
                if (a.getPixel(x, y) != b.getPixel(x, y)) diff++
            }
        }
        return diff
    }
}
