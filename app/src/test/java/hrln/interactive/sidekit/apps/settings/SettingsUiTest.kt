package hrln.interactive.sidekit.apps.settings

import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import hrln.interactive.sidekit.design.theme.ThemeMode
import hrln.interactive.sidekit.ui.SidekitPreviewFrame
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@Config(sdk = [31])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SettingsUiTest {
    @get:Rule val compose = createComposeRule()

    private fun scrollTo(text: String) {
        compose.onNode(hasScrollAction()).performScrollToNode(hasText(text))
        compose.mainClock.advanceTimeBy(1000)
        compose.onNodeWithText(text).assertIsDisplayed()
    }

    @Test fun `theme row cycles through every theme and saves it`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = SidekitPreferences(context)
        prefs.themeMode = ThemeMode.System
        compose.setContent { hrln.interactive.sidekit.design.canvas.SidekitCanvas { SettingsHome(onHome = {}, onAbout = {}) } }
        compose.mainClock.advanceTimeBy(1000)
        listOf(ThemeMode.Light, ThemeMode.Dark, ThemeMode.QinWhite, ThemeMode.QinBlack, ThemeMode.System).forEach { next ->
            // The row can sit under the action bar on this canvas, so trigger it by its click action.
            compose.onNodeWithText("Theme").performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
            compose.runOnIdle { assertEquals(next, SidekitPreferences(context).themeMode) }
        }
    }

    @Test fun `launcher default row persists the selected layout`() {
        val prefs = SidekitPreferences(ApplicationProvider.getApplicationContext<Context>())
        prefs.listLayout = false
        compose.setContent { SidekitPreviewFrame { SettingsHome({}, {}) } }
        compose.mainClock.advanceTimeBy(1000)
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("/tmp/sidekit-settings.png")
        compose.onNodeWithText("Launcher default").performClick()
        assertTrue(prefs.listLayout)
        compose.onNodeWithText("List").assertIsDisplayed()
    }

    @Test fun `compact layout row saves the choice and raises the body`() {
        val prefs = SidekitPreferences(ApplicationProvider.getApplicationContext<Context>())
        prefs.compactLayout = false
        val compact = androidx.compose.runtime.mutableStateOf(false)
        compose.setContent {
            // SidekitTheme directly, not SidekitPreviewFrame: the frame installs its own (standard)
            // spacing and would override the one under test.
            hrln.interactive.sidekit.design.theme.SidekitTheme(
                spacing = if (compact.value) {
                    hrln.interactive.sidekit.design.theme.SidekitSpacing.Compact
                } else {
                    hrln.interactive.sidekit.design.theme.SidekitSpacing()
                }
            ) {
                hrln.interactive.sidekit.design.canvas.SidekitCanvas { SettingsHome({}, {}) }
            }
        }
        compose.mainClock.advanceTimeBy(1000)
        val bodyTop = compose.onNodeWithText("Launcher default").getUnclippedBoundsInRoot().top
        compose.onNodeWithText("Compact layout").performClick()
        compose.runOnIdle { assertTrue(SidekitPreferences(ApplicationProvider.getApplicationContext()).compactLayout) }
        compose.onNodeWithText("On").assertIsDisplayed()
        // The preference listener is what MainActivity follows: flip the state as it would.
        compose.runOnIdle { compact.value = true }
        compose.mainClock.advanceTimeBy(1000)
        compose.onRoot().captureRoboImage("screenshots/settings_compact.png")
        val compactTop = compose.onNodeWithText("Launcher default").getUnclippedBoundsInRoot().top
        // Header 103 -> 75, so the body starts 28 dp higher (1 dp == 1 px on this canvas).
        assertEquals(28f, (bodyTop - compactTop).value, 1f)
    }

    @Test fun `system settings live on their own page`() {
        var opened = 0
        compose.setContent { SidekitPreviewFrame { SettingsHome({}, {}, onSystem = { opened++ }) } }
        compose.mainClock.advanceTimeBy(1000)
        // Device rows are gone from the settings home; one entry leads to them instead.
        val context = ApplicationProvider.getApplicationContext<Context>()
        SettingsUiState().rows.forEach { compose.onNodeWithText(context.getString(it.label)).assertDoesNotExist() }
        scrollTo("System settings")
        compose.onRoot().captureRoboImage("screenshots/settings_system_home.png")
        compose.onNodeWithText("System settings").performClick()
        assertEquals(1, opened)
    }

    @Test fun `system settings page lists the device settings`() {
        compose.setContent { SidekitPreviewFrame { SystemSettingsScreen {} } }
        compose.mainClock.advanceTimeBy(1000)
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/settings_system_page.png")
        val context = ApplicationProvider.getApplicationContext<Context>()
        SettingsUiState().rows.forEach { scrollTo(context.getString(it.label)) }
    }
}
