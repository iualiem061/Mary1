package com.uacspoofer.mobile.shot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.uacspoofer.mobile.core.ConnectionState
import com.uacspoofer.mobile.ui.shell.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.ConscryptMode(org.robolectric.annotation.ConscryptMode.Mode.OFF)
@Config(sdk = [35], qualifiers = "w412dp-h915dp-xxhdpi")
class ShellShots {
    @get:Rule val rule = createComposeRule()

    private fun shot(name: String, dark: Boolean = false, palette: FxPalette? = null, content: @androidx.compose.runtime.Composable () -> Unit) {
        // Skin + palette are set before the first frame: switching during composition re-keyed
        // the map raster mid-shot and the dark home could be captured before its bitmap landed.
        val app = org.robolectric.RuntimeEnvironment.getApplication()
        ShellPrefsStore.get(app).update {
            it.copy(skin = if (dark) Skin.DARK else Skin.LIGHT, palette = palette?.name ?: FxPalette.MINIMAL.name)
        }
        rule.setContent {
            SimorghShellTheme {
                val sx = LocalSx.current
                Box(Modifier.fillMaxSize().background(sx.bgTop)) { content() }
            }
        }
        // Map asset parse + raster run on background dispatchers: give them several rounds.
        repeat(4) {
            rule.mainClock.advanceTimeBy(600)
            Thread.sleep(900)
        }
        rule.waitForIdle()
        rule.onRoot().captureRoboImage("build/shots/$name.png")
    }

    private val pad = PaddingValues(16.dp, 30.dp, 16.dp, 110.dp)
    private val homePad = PaddingValues(bottom = 24.dp)

    private fun home(state: ConnectionState) = @androidx.compose.runtime.Composable { HomeTab(state, {}, {}, {}, {}) }

    @Test fun home() = shot("home-light-off") { home(ConnectionState.DISCONNECTED)() }
    @Test fun homeConnecting() = shot("home-light-connecting") { home(ConnectionState.CONNECTING)() }
    @Test fun homeConnected() = shot("home-light-on") { home(ConnectionState.CONNECTED)() }
    @Test fun homeDark() = shot("home-dark-on", dark = true) { home(ConnectionState.CONNECTED)() }
    @Test fun homeDarkOff() = shot("home-dark-off", dark = true) { home(ConnectionState.DISCONNECTED)() }

    /** The complete shell with the bottom navigation bar (dark + light). */
    private fun fullShell() = @androidx.compose.runtime.Composable {
        SimorghShell(
            state = ConnectionState.DISCONNECTED,
            onConnect = {}, onDisconnect = {}, onSwitchProfile = {}, onMinimize = {}, onCloseApp = {},
        )
    }
    @Test fun shellFull() = shot("shell-light-full") { fullShell()() }
    @Test fun shellFullDark() = shot("shell-dark-full", dark = true) { fullShell()() }
    @Test fun locations() = shot("locations") { ServersTab(ConnectionState.DISCONNECTED, {}, {}, {}, initialTab = 1) }
    @Test fun engines() = shot("engines") { EnginesScreen({}, {}) }
    @Test fun guide() = shot("guide") { GuideTab({}, {}) }
    @Test fun servers() = shot("servers") { ServersTab(ConnectionState.DISCONNECTED, {}, {}, {}) }
    @Test fun speed() = shot("speed") { SpeedTab() }
    @Test fun personalize() = shot("personalize") { PersonalizeScreen({}) }
    @Test fun profile() = shot("profile") { ProfileTab({}, {}) }
    @Test fun settingsLight() = shot("settings-light") { com.uacspoofer.mobile.ui.SettingsScreen(onBack = {}, onOpen = {}) }
    @Test fun settingsDark() = shot("settings-dark", dark = true) { com.uacspoofer.mobile.ui.SettingsScreen(onBack = {}, onOpen = {}) }
    @Test fun settingsOceanLight() = shot("settings-ocean-light", palette = FxPalette.OCEAN) { com.uacspoofer.mobile.ui.SettingsScreen(onBack = {}, onOpen = {}) }
    @Test fun settingsForestDark() = shot("settings-forest-dark", dark = true, palette = FxPalette.FOREST) { com.uacspoofer.mobile.ui.SettingsScreen(onBack = {}, onOpen = {}) }

    /** The palette collections of the reference sheet, rendered on the home. */
    @Test fun homeForestDark() = shot("home-forest-dark", dark = true, palette = FxPalette.FOREST) { home(ConnectionState.CONNECTED)() }
    @Test fun homeFusionDark() = shot("home-fusion-dark", dark = true, palette = FxPalette.FUSION) { home(ConnectionState.CONNECTED)() }
    @Test fun homeTitaniumDark() = shot("home-titanium-dark", dark = true, palette = FxPalette.TITANIUM) { home(ConnectionState.DISCONNECTED)() }
    @Test fun homeLuxuryLight() = shot("home-luxury-light", dark = false, palette = FxPalette.LUXURY) { home(ConnectionState.CONNECTED)() }
    @Test fun homeOceanLight() = shot("home-ocean-light", dark = false, palette = FxPalette.OCEAN) { home(ConnectionState.DISCONNECTED)() }
    @Test fun homeLavenderDark() = shot("home-lavender-dark", dark = true, palette = FxPalette.LAVENDER) { home(ConnectionState.DISCONNECTED)() }
    @Test fun personalizeFusion() = shot("personalize-fusion", dark = true, palette = FxPalette.FUSION) { PersonalizeScreen({}) }
}
