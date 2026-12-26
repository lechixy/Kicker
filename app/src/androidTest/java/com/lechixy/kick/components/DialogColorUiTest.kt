package com.lechixy.kick.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.lechixy.kick.theme.KickTheme
import com.lechixy.kick.theme.Theme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test

class DialogColorUiTest {
    @get:Rule val compose = createComposeRule()

    /** Black with an outline on AMOLED, whatever colour the dialog asks for; without one and in its own colour elsewhere. */
    @Test
    fun dialogsAreBlackOnlyOnAmoled() {
        var theme by mutableStateOf(Theme.AMOLED)
        var dynamicColor by mutableStateOf(false)
        compose.setContent {
            KickTheme(theme, dynamicColor) {
                DialogSurface(Modifier.size(200.dp).testTag("dialog"), color = MaterialTheme.colorScheme.surfaceContainerLow) {}
            }
        }
        for (useDynamicColor in listOf(false, true)) {
            for (appearance in listOf(Theme.LIGHT, Theme.DARK, Theme.AMOLED)) {
                compose.runOnIdle {
                    theme = appearance
                    dynamicColor = useDynamicColor
                }
                val pixels = compose.onNodeWithTag("dialog").captureToImage().toPixelMap()
                val middle = pixels[pixels.width / 2, pixels.height / 2]
                val edge = pixels[0, pixels.height / 2]
                val where = "$appearance, dynamicColor=$useDynamicColor"
                if (appearance == Theme.AMOLED) {
                    assertEquals(where, Color.Black, middle)
                    assertNotEquals(where, Color.Black, edge)
                } else {
                    assertNotEquals(where, Color.Black, middle)
                    assertEquals(where, middle, edge)
                }
            }
        }
    }
}
