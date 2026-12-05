package com.uacspoofer.mobile.ui.shell

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The FX Vision rail: the vertical glass spine of the shell, alone over the orbital mesh. */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.ConscryptMode(org.robolectric.annotation.ConscryptMode.Mode.OFF)
@Config(sdk = [35], qualifiers = "w412dp-h915dp-xxhdpi")
class RailShots {
    @get:Rule val rule = createComposeRule()

    private fun railShot(name: String, dark: Boolean, selected: Int) {
        val app = org.robolectric.RuntimeEnvironment.getApplication()
        ShellPrefsStore.get(app).update { it.copy(skin = if (dark) Skin.DARK else Skin.LIGHT) }
        rule.setContent {
            SimorghShellTheme {
                val sx = LocalSx.current
                Box(Modifier.fillMaxSize().sxBackdrop(sx)) {
                    FxRail(selected, {})
                }
            }
        }
        rule.waitForIdle()
        rule.mainClock.advanceTimeBy(600)
        rule.onRoot().captureRoboImage("build/shots/rail-$name.png")
    }

    @Test fun railDarkHome() = railShot("dark-home", dark = true, selected = 0)
    @Test fun railDarkLocations() = railShot("dark-locations", dark = true, selected = 1)
    @Test fun railLightEngines() = railShot("light-engines", dark = false, selected = 2)
}
