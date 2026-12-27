package com.example.cartoon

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
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CartoonMultiSystemStudioTest {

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
                title = "Multi-System 2D Cartoon Test",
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
    fun weatherFxLightingMoodsAndTransitionsRenderDistinctFrames() {
        val base = renderWithFx(CartoonWeatherFx.NONE, CartoonLightingMood.NORMAL, CartoonSceneTransition.CUT, 1_500L)

        val rain = renderWithFx(CartoonWeatherFx.RAIN, CartoonLightingMood.NORMAL, CartoonSceneTransition.CUT, 1_500L)
        val snow = renderWithFx(CartoonWeatherFx.SNOW, CartoonLightingMood.NORMAL, CartoonSceneTransition.CUT, 1_500L)
        val fire = renderWithFx(CartoonWeatherFx.FIRE_SPARKS, CartoonLightingMood.NORMAL, CartoonSceneTransition.CUT, 1_500L)
        val confetti = renderWithFx(CartoonWeatherFx.CONFETTI_RANG, CartoonLightingMood.NORMAL, CartoonSceneTransition.CUT, 1_500L)
        val night = renderWithFx(CartoonWeatherFx.NONE, CartoonLightingMood.NIGHT_BLUE, CartoonSceneTransition.CUT, 1_500L)
        val irisEnter = renderWithFx(CartoonWeatherFx.NONE, CartoonLightingMood.NORMAL, CartoonSceneTransition.CIRCLE_IRIS, 120L)

        assertTrue("RAIN should visibly draw raindrops", pixelDiff(base, rain) > 100)
        assertTrue("SNOW should visibly draw snowflakes", pixelDiff(base, snow) > 50)
        assertTrue("FIRE_SPARKS should visibly draw glow/embers", pixelDiff(base, fire) > 200)
        assertTrue("CONFETTI_RANG should visibly draw colorful confetti", pixelDiff(base, confetti) > 80)
        assertTrue("NIGHT_BLUE mood should grade frame pixels", pixelDiff(base, night) > 1000)
        assertTrue("CIRCLE_IRIS transition should mask start frame", pixelDiff(base, irisEnter) > 1000)

        listOf(base, rain, snow, fire, confetti, night, irisEnter).forEach { it.recycle() }
    }

    @Test
    fun fxConfigRoundTripsThroughCameraLayerJsonForExportParity() {
        val cam = CartoonCameraEvaluator.createDefaultCameraLayer("scene_1", 8_000L).copy(
            fxWeather = CartoonWeatherFx.LIGHTNING,
            fxMood = CartoonLightingMood.HORROR_DARK,
            fxIntensity = 0.88f,
            sceneTransition = CartoonSceneTransition.SLIDE_CURTAIN,
            sceneTransitionDurationMs = 900L,
        )
        val parsed = CartoonLayerSpec.fromJsonString(cam.toJsonString())
        assertNotNull(parsed)
        assertEquals(CartoonWeatherFx.LIGHTNING, parsed?.fxWeather)
        assertEquals(CartoonLightingMood.HORROR_DARK, parsed?.fxMood)
        assertEquals(0.88f, parsed!!.fxIntensity, 0.01f)
        assertEquals(CartoonSceneTransition.SLIDE_CURTAIN, parsed.sceneTransition)
        assertEquals(900L, parsed.sceneTransitionDurationMs)
    }

    @Test
    fun scriptParserDetectsSpeakersEmotionsAndDurations() {
        val raw = """
            Raju: (laugh) Haan bhai chai mast hai!
            Meera: (scared) Peeche dekho bhoot hai!
            Chintu: Kya homework karna zaroori hai?
        """.trimIndent()
        val parsed = CartoonScriptParser.parse(raw)
        assertEquals(3, parsed.size)
        assertEquals("Raju", parsed[0].speakerName)
        assertEquals(CartoonExpression.LAUGHING, parsed[0].expression)
        assertEquals("Meera", parsed[1].speakerName)
        assertEquals(CartoonExpression.SCARED, parsed[1].expression)
        assertEquals("Chintu", parsed[2].speakerName)
        assertEquals(CartoonExpression.THINKING, parsed[2].expression)
        assertTrue(parsed.all { it.estimatedDurationMs >= 2_000L })
    }

    @Test
    fun viewModelScriptBuilderFxAndMultiSceneStoryPlaybackWork() {
        val vm = createTrackedViewModel()

        // Apply FX, Mood, Transition
        vm.setWeatherFx(CartoonWeatherFx.RAIN)
        vm.setLightingMood(CartoonLightingMood.NIGHT_BLUE)
        vm.setFxIntensity(0.9f)
        vm.setSceneTransition(CartoonSceneTransition.CIRCLE_IRIS, 700L)
        assertEquals(CartoonWeatherFx.RAIN, vm.uiState.value.activeScene.weatherFx)
        assertEquals(CartoonLightingMood.NIGHT_BLUE, vm.uiState.value.activeScene.lightingMood)
        assertEquals(CartoonWeatherFx.RAIN, vm.uiState.value.cameraLayer?.fxWeather)
        assertEquals(CartoonSceneTransition.CIRCLE_IRIS, vm.uiState.value.cameraLayer?.sceneTransition)

        // Build scene from ready-made preset script (without async TTS in unit test)
        vm.buildSceneFromScript(
            rawScript = CartoonScriptPreset.RAINY_RESCUE.scriptText,
            preset = CartoonScriptPreset.RAINY_RESCUE,
            autoGenerateAudio = false,
        )
        val built = vm.uiState.value.activeScene
        assertEquals(CartoonBackgroundStyle.CITY_STREET, built.backgroundStyle)
        assertEquals(CartoonWeatherFx.RAIN, built.weatherFx)
        assertTrue(built.layers.count { it.layerType == CartoonLayerType.CHARACTER } >= 2)
        assertTrue(built.layers.count { it.layerType == CartoonLayerType.SPEECH_BUBBLE } >= 3)

        // Storyboard multi-scene reorder + Play Full Story seamless scene advance
        vm.createScene()
        assertEquals(2, vm.uiState.value.scenes.size)
        val secondName = vm.uiState.value.scenes[1].name
        vm.moveSceneOrder(1, 0)
        assertEquals(secondName, vm.uiState.value.scenes[0].name)

        vm.switchScene(0)
        vm.seekTo(vm.uiState.value.sceneDurationMs - 20L)
        vm.togglePlayFullStory()
        assertTrue(vm.uiState.value.isPlayingFullStory)
        vm.advancePlayhead(50L)
        assertEquals(1, vm.uiState.value.activeSceneIndex)
        assertEquals(0L, vm.uiState.value.playheadMs)
    }

    @Test
    fun composeStudioShowsFxScriptAndStoryboardSystemTabs() {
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

        // Open FX & Mood tab via preview shortcut pill
        composeRule.onNodeWithTag("cartoon_stage_fx_shortcut").performClick()
        composeRule.onNodeWithTag("cartoon_fx_mood_panel").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("cartoon_weather_rain").performScrollTo().performClick()
        assertEquals(CartoonWeatherFx.RAIN, vm.uiState.value.activeScene.weatherFx)

        // Open Script tab & build scene (toggle off async TTS inside Robolectric)
        composeRule.onNodeWithTag("cartoon_tabs_row").performScrollTo().performScrollToKey("script")
        composeRule.onNodeWithTag("cartoon_tab_script").performClick()
        composeRule.onNodeWithTag("cartoon_script_voice_toggle").performScrollTo().performClick()
        composeRule.onNodeWithTag("cartoon_script_build_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(vm.uiState.value.activeScene.layers.any { it.layerType == CartoonLayerType.SPEECH_BUBBLE })

        // Open Storyboard tab & add a new scene
        composeRule.onNodeWithTag("cartoon_tabs_row").performScrollTo().performScrollToKey("storyboard")
        composeRule.onNodeWithTag("cartoon_tab_storyboard").performClick()
        composeRule.onNodeWithTag("cartoon_storyboard_add_scene").performScrollTo().performClick()
        assertEquals(2, vm.uiState.value.scenes.size)
    }

    private fun renderWithFx(
        fx: CartoonWeatherFx,
        mood: CartoonLightingMood,
        trans: CartoonSceneTransition,
        timeMs: Long,
    ): Bitmap {
        val bmp = Bitmap.createBitmap(240, 180, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.BLACK)
        CartoonRenderer.drawCartoonFrame(
            canvas = canvas,
            width = 240f,
            height = 180f,
            backgroundStyle = CartoonBackgroundStyle.VILLAGE_HILLS,
            layers = listOf(CartoonReadyMadeActor.BOY.toLayerSpec("s1", 0L, 6_000L, 0.5f, 0.68f, zOrder = 1)),
            globalTimeMs = timeMs,
            sceneFx = CartoonFxConfig(
                weatherFx = fx,
                lightingMood = mood,
                fxIntensity = 0.85f,
                transition = trans,
                transitionDurationMs = 600L,
            ),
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
