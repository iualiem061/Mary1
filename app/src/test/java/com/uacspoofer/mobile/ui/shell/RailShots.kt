package com.uacspoofer.mobile.ui.shell

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The FX Expressive floating dock, alone over the clean page wash. */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.ConscryptMode(org.robolectric.annotation.ConscryptMode.Mode.OFF)
@Config(sdk = [35], qualifiers = "w412dp-h915dp-xxhdpi")
class RailShots {
    @get:Rule val rule = createComposeRule()

    private fun barShot(name: String, dark: Boolean, selected: Int) {
        val app = org.robolectric.RuntimeEnvironment.getApplication()
        ShellPrefsStore.get(app).update { it.copy(skin = if (dark) Skin.DARK else Skin.LIGHT) }
        rule.setContent {
            SimorghShellTheme {
                val sx = LocalSx.current
                Box(Modifier.fillMaxSize().sxBackdrop(sx), contentAlignment = androidx.compose.ui.Alignment.BottomCenter) {
                    FxDock(selected, {})
                }
            }
        }
        rule.waitForIdle()
        rule.mainClock.advanceTimeBy(600)
        rule.onRoot().captureRoboImage("build/shots/bar-$name.png")
    }

    @Test fun barDarkHome() = barShot("dark-home", dark = true, selected = 0)
    @Test fun barDarkLocations() = barShot("dark-locations", dark = true, selected = 1)
    @Test fun barLightEngines() = barShot("light-engines", dark = false, selected = 2)
    @Test fun barLightProfile() = barShot("light-profile", dark = false, selected = 4)
}
