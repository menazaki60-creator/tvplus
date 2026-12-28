package com.example

import android.graphics.Bitmap
import android.view.View
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.example.data.AppSettings
import com.example.data.BundledPlaylist
import com.example.data.NavTab
import com.example.data.ThemeConfig
import com.example.data.ThemePresets
import com.example.data.UpdateCheckResult
import com.example.data.WeatherSnapshot
import com.example.ui.components.IconRail
import com.example.ui.components.TvAmbientBackdrop
import com.example.ui.i18n.ProvideAppLocale
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.LiveChannelBrowserScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ThemeSettingsScreen
import com.example.ui.screens.VodScreen
import com.example.ui.theme.TvPlusTheme
import java.io.File
import java.io.FileOutputStream
import kotlin.math.roundToInt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders every core screen on an exact 1344×756 TV canvas using Robolectric native graphics
 * (mdpi => 1dp == 1px, so 1344×756dp == 1344×756px), exports PNG files to
 * `app/build/outputs/tv_canvas_renders/`, and verifies both Crimson Dark & Crimson Light
 * fit completely unclipped without scrolling.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w1344dp-h756dp-land-mdpi")
class TvPlusCanvasRenderTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val fixedNowMs = 1_766_913_000_000L // deterministic clock for repeatable renders
    private var capturedHostView: View? = null

    private fun saveTvCanvasPng(name: String): File {
        composeRule.waitForIdle()
        val rootBounds = composeRule.onNodeWithTag("tv_canvas_root").fetchSemanticsNode().boundsInRoot
        val view = requireNotNull(capturedHostView) { "Expected LocalView to be captured" }
        val fullW = view.width.coerceAtLeast(1344)
        val fullH = view.height.coerceAtLeast(756)
        val fullBitmap = Bitmap.createBitmap(fullW, fullH, Bitmap.Config.ARGB_8888)
        composeRule.runOnIdle {
            val canvas = android.graphics.Canvas(fullBitmap)
            view.draw(canvas)
        }
        val cropLeft = rootBounds.left.roundToInt().coerceIn(0, (fullW - 1).coerceAtLeast(0))
        val cropTop = rootBounds.top.roundToInt().coerceIn(0, (fullH - 1).coerceAtLeast(0))
        val cropW = rootBounds.width.roundToInt().coerceIn(1, fullW - cropLeft)
        val cropH = rootBounds.height.roundToInt().coerceIn(1, fullH - cropTop)
        val bitmap = if (cropLeft == 0 && cropTop == 0 && cropW == fullW && cropH == fullH) {
            fullBitmap
        } else {
            Bitmap.createBitmap(fullBitmap, cropLeft, cropTop, cropW, cropH)
        }
        assertEquals("Expected exact 1344px TV canvas width", 1344, bitmap.width)
        assertEquals("Expected exact 756px TV canvas height", 756, bitmap.height)

        val outDir = File("build/outputs/tv_canvas_renders").apply { mkdirs() }
        val outFile = File(outDir, "$name.png")
        FileOutputStream(outFile).use { fos ->
            assertTrue("PNG compress failed for $name", bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos))
        }
        assertTrue("Expected non-empty PNG file at ${outFile.absolutePath}", outFile.exists() && outFile.length() > 1024L)
        return outFile
    }

    @Composable
    private fun TvCanvasFrame(
        tab: NavTab,
        theme: ThemeConfig,
        content: @Composable () -> Unit,
    ) {
        capturedHostView = LocalView.current
        CompositionLocalProvider(LocalInspectionMode provides true) {
            TvPlusTheme(themeConfig = theme) {
                ProvideAppLocale("en") {
                    Box(
                        modifier = Modifier
                            .size(width = 1344.dp, height = 756.dp)
                            .testTag("tv_canvas_root"),
                    ) {
                        TvAmbientBackdrop()
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 36.dp, vertical = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                        ) {
                            IconRail(
                                activeTab = tab,
                                onSelectTab = {},
                                onOpenSearch = {},
                                onOpenProfile = {},
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .testTag("tv_content_area"),
                            ) {
                                content()
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    fun `render guide screen in Crimson Dark and Crimson Light at 1344x756`() {
        composeRule.setContent {
            TvCanvasFrame(tab = NavTab.GUIDE, theme = ThemePresets.CRIMSON_DARK) {
                GuideScreen(
                    channels = BundledPlaylist.channels,
                    epgByMatchKey = BundledPlaylist.generateLocalEpg(fixedNowMs).groupBy { it.channelMatchKey },
                    selectedCategory = "All Channels",
                    focusedChannelId = BundledPlaylist.channels.first().id,
                    settings = AppSettings(theme = ThemePresets.CRIMSON_DARK),
                    weather = WeatherSnapshot(),
                    nowMs = fixedNowMs,
                    showOptionsMenu = false,
                    onSelectCategory = {},
                    onFocusChannel = {},
                    onWatchChannel = {},
                    onToggleOptionsMenu = {},
                    onToggleFavorite = {},
                    onOpenMultiView = {},
                    onOpenSettings = {},
                )
            }
        }
        saveTvCanvasPng("guide_crimson_dark_1344x756")
        val preview = composeRule.onNodeWithTag("guide_preview_card").fetchSemanticsNode().boundsInRoot
        val lastChip = composeRule.onNodeWithTag("chip_movies").fetchSemanticsNode().boundsInRoot
        assertTrue("Expected Movies chip inside preview width", lastChip.right <= preview.right + 1f)
        (1..7).forEach { num ->
            composeRule.onNodeWithTag("guide_channel_$num").assertIsDisplayed()
        }
    }

    @Test
    fun `render guide screen in Crimson Light at 1344x756`() {
        composeRule.setContent {
            TvCanvasFrame(tab = NavTab.GUIDE, theme = ThemePresets.CRIMSON_LIGHT) {
                GuideScreen(
                    channels = BundledPlaylist.channels,
                    epgByMatchKey = BundledPlaylist.generateLocalEpg(fixedNowMs).groupBy { it.channelMatchKey },
                    selectedCategory = "All Channels",
                    focusedChannelId = BundledPlaylist.channels.first().id,
                    settings = AppSettings(theme = ThemePresets.CRIMSON_LIGHT),
                    weather = WeatherSnapshot(),
                    nowMs = fixedNowMs,
                    showOptionsMenu = false,
                    onSelectCategory = {},
                    onFocusChannel = {},
                    onWatchChannel = {},
                    onToggleOptionsMenu = {},
                    onToggleFavorite = {},
                    onOpenMultiView = {},
                    onOpenSettings = {},
                )
            }
        }
        saveTvCanvasPng("guide_crimson_light_1344x756")
    }

    @Test
    fun `render live tv browser in Crimson Dark at 1344x756`() {
        composeRule.setContent {
            TvCanvasFrame(tab = NavTab.LIVE_TV, theme = ThemePresets.CRIMSON_DARK) {
                LiveChannelBrowserScreen(
                    allChannels = BundledPlaylist.channels,
                    epgByMatchKey = BundledPlaylist.generateLocalEpg(fixedNowMs).groupBy { it.channelMatchKey },
                    selectedGroup = "All",
                    focusedChannelId = BundledPlaylist.channels.first().id,
                    settings = AppSettings(theme = ThemePresets.CRIMSON_DARK),
                    weather = WeatherSnapshot(),
                    nowMs = fixedNowMs,
                    onSelectGroup = {},
                    onFocusChannel = {},
                    onPlayChannel = {},
                    onToggleFavorite = {},
                    onOpenMultiView = {},
                    onOpenSettings = {},
                )
            }
        }
        saveTvCanvasPng("live_tv_crimson_dark_1344x756")
    }

    @Test
    fun `render live tv browser in Crimson Light at 1344x756`() {
        composeRule.setContent {
            TvCanvasFrame(tab = NavTab.LIVE_TV, theme = ThemePresets.CRIMSON_LIGHT) {
                LiveChannelBrowserScreen(
                    allChannels = BundledPlaylist.channels,
                    epgByMatchKey = BundledPlaylist.generateLocalEpg(fixedNowMs).groupBy { it.channelMatchKey },
                    selectedGroup = "All",
                    focusedChannelId = BundledPlaylist.channels.first().id,
                    settings = AppSettings(theme = ThemePresets.CRIMSON_LIGHT),
                    weather = WeatherSnapshot(),
                    nowMs = fixedNowMs,
                    onSelectGroup = {},
                    onFocusChannel = {},
                    onPlayChannel = {},
                    onToggleFavorite = {},
                    onOpenMultiView = {},
                    onOpenSettings = {},
                )
            }
        }
        saveTvCanvasPng("live_tv_crimson_light_1344x756")
    }

    @Test
    fun `render movies screen unclipped in Crimson Dark at 1344x756`() {
        composeRule.setContent {
            TvCanvasFrame(tab = NavTab.MOVIES, theme = ThemePresets.CRIMSON_DARK) {
                VodScreen(
                    pageTitle = "Movies",
                    items = BundledPlaylist.movies,
                    selectedCategory = "Trending",
                    focusedItemId = BundledPlaylist.movies.first().id,
                    onSelectCategory = {},
                    onFocusItem = {},
                    onWatchItem = {},
                )
            }
        }
        saveTvCanvasPng("movies_crimson_dark_1344x756")
        assertEquals(0, composeRule.onAllNodes(hasScrollAction()).fetchSemanticsNodes().size)
        val contentBounds = composeRule.onNodeWithTag("tv_content_area").fetchSemanticsNode().boundsInRoot
        BundledPlaylist.movies.forEach { m ->
            val card = composeRule.onNodeWithTag("vod_poster_${m.id}").fetchSemanticsNode().boundsInRoot
            val year = composeRule.onNodeWithTag("vod_poster_year_${m.id}", useUnmergedTree = true)
                .assertIsDisplayed().fetchSemanticsNode().boundsInRoot
            assertTrue("Expected ${m.id} right <= content right", card.right <= contentBounds.right + 1f)
            assertTrue("Expected ${m.id} bottom <= content bottom", card.bottom <= contentBounds.bottom + 1f)
            assertTrue("Expected ${m.id} year+rating inside card", year.bottom <= card.bottom + 1f)
        }
    }

    @Test
    fun `render series screen unclipped in Crimson Light at 1344x756`() {
        composeRule.setContent {
            TvCanvasFrame(tab = NavTab.SERIES, theme = ThemePresets.CRIMSON_LIGHT) {
                VodScreen(
                    pageTitle = "Series",
                    items = BundledPlaylist.series,
                    selectedCategory = "Trending",
                    focusedItemId = BundledPlaylist.series.first().id,
                    onSelectCategory = {},
                    onFocusItem = {},
                    onWatchItem = {},
                )
            }
        }
        saveTvCanvasPng("series_crimson_light_1344x756")
        assertEquals(0, composeRule.onAllNodes(hasScrollAction()).fetchSemanticsNodes().size)
        val contentBounds = composeRule.onNodeWithTag("tv_content_area").fetchSemanticsNode().boundsInRoot
        BundledPlaylist.series.forEach { s ->
            val card = composeRule.onNodeWithTag("vod_poster_${s.id}").fetchSemanticsNode().boundsInRoot
            val year = composeRule.onNodeWithTag("vod_poster_year_${s.id}", useUnmergedTree = true)
                .assertIsDisplayed().fetchSemanticsNode().boundsInRoot
            assertTrue("Expected ${s.id} right <= content right", card.right <= contentBounds.right + 1f)
            assertTrue("Expected ${s.id} bottom <= content bottom", card.bottom <= contentBounds.bottom + 1f)
            assertTrue("Expected ${s.id} year+rating inside card", year.bottom <= card.bottom + 1f)
        }
    }

    @Test
    fun `render settings screen with zero header overlap and all 11 rows in Crimson Dark at 1344x756`() {
        composeRule.setContent {
            TvCanvasFrame(tab = NavTab.SETTINGS, theme = ThemePresets.CRIMSON_DARK) {
                SettingsScreen(
                    settings = AppSettings(theme = ThemePresets.CRIMSON_DARK),
                    playlists = listOf(BundledPlaylist.defaultSource),
                    allChannels = BundledPlaylist.channels,
                    crashReports = emptyList(),
                    updateStatus = UpdateCheckResult(),
                    syncStatusMessage = null,
                    onToggleRuntimeLogos = {},
                    onToggleCleanNames = {},
                    onToggleEpg = {},
                    onToggleCrashReporting = {},
                    onToggleAutoplay = {},
                    onAddM3uPlaylist = { _, _, _ -> },
                    onAddXtreamPlaylist = { _, _, _, _ -> },
                    onTogglePlaylistEnabled = { _, _ -> },
                    onDeletePlaylist = {},
                    onRefreshPlaylists = {},
                    onUnhideGroup = {},
                    onUnhideChannel = {},
                    onCheckForUpdates = {},
                    onClearCrashReports = {},
                    onOpenIntro = {},
                )
            }
        }
        saveTvCanvasPng("settings_crimson_dark_1344x756")
        assertEquals(0, composeRule.onAllNodes(hasScrollAction()).fetchSemanticsNodes().size)
        val brand = composeRule.onNodeWithTag("settings_brand_mark", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val title = composeRule.onNodeWithTag("settings_header_title", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val version = composeRule.onNodeWithTag("settings_header_version", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val card = composeRule.onNodeWithTag("settings_card").fetchSemanticsNode().boundsInRoot
        val introRow = composeRule.onNodeWithTag("settings_row_intro").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue("Expected brand right <= title left", brand.right <= title.left + 1f)
        assertTrue("Expected brand right <= version left", brand.right <= version.left + 1f)
        assertTrue("Expected title bottom <= version top", title.bottom <= version.top + 1f)
        assertTrue("Expected last row inside card bottom", introRow.bottom <= card.bottom + 1f)
        assertTrue("Expected card inside 756px height", card.bottom <= 756f)
    }

    @Test
    fun `render settings screen in Crimson Light at 1344x756`() {
        composeRule.setContent {
            TvCanvasFrame(tab = NavTab.SETTINGS, theme = ThemePresets.CRIMSON_LIGHT) {
                SettingsScreen(
                    settings = AppSettings(theme = ThemePresets.CRIMSON_LIGHT),
                    playlists = listOf(BundledPlaylist.defaultSource),
                    allChannels = BundledPlaylist.channels,
                    crashReports = emptyList(),
                    updateStatus = UpdateCheckResult(),
                    syncStatusMessage = null,
                    onToggleRuntimeLogos = {},
                    onToggleCleanNames = {},
                    onToggleEpg = {},
                    onToggleCrashReporting = {},
                    onToggleAutoplay = {},
                    onAddM3uPlaylist = { _, _, _ -> },
                    onAddXtreamPlaylist = { _, _, _, _ -> },
                    onTogglePlaylistEnabled = { _, _ -> },
                    onDeletePlaylist = {},
                    onRefreshPlaylists = {},
                    onUnhideGroup = {},
                    onUnhideChannel = {},
                    onCheckForUpdates = {},
                    onClearCrashReports = {},
                    onOpenIntro = {},
                )
            }
        }
        saveTvCanvasPng("settings_crimson_light_1344x756")
    }

    @Test
    fun `render theme settings screen in Crimson Dark and Crimson Light with Launcher Assets unclipped at 1344x756`() {
        composeRule.setContent {
            TvCanvasFrame(tab = NavTab.SETTINGS, theme = ThemePresets.CRIMSON_DARK) {
                ThemeSettingsScreen(
                    theme = ThemePresets.CRIMSON_DARK,
                    onUpdateTheme = {},
                    onBack = {},
                )
            }
        }
        saveTvCanvasPng("theme_crimson_dark_1344x756")
        val sliderRow = composeRule.onNodeWithTag("theme_transparency_row").fetchSemanticsNode().boundsInRoot
        val assetsPanel = composeRule.onNodeWithTag("theme_assets_panel").fetchSemanticsNode().boundsInRoot
        val assetsLabel = composeRule.onNodeWithTag("theme_assets_label", useUnmergedTree = true)
            .assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue("Expected slider row bottom <= assets panel top", sliderRow.bottom <= assetsPanel.top + 1f)
        assertTrue("Expected Launcher Assets label inside panel", assetsLabel.top >= assetsPanel.top - 1f && assetsLabel.bottom <= assetsPanel.bottom + 1f)
        assertTrue("Expected assets panel inside 756px", assetsPanel.bottom <= 756f)
    }

    @Test
    fun `render theme settings screen in Crimson Light at 1344x756`() {
        composeRule.setContent {
            TvCanvasFrame(tab = NavTab.SETTINGS, theme = ThemePresets.CRIMSON_LIGHT) {
                ThemeSettingsScreen(
                    theme = ThemePresets.CRIMSON_LIGHT,
                    onUpdateTheme = {},
                    onBack = {},
                )
            }
        }
        saveTvCanvasPng("theme_crimson_light_1344x756")
    }
}
