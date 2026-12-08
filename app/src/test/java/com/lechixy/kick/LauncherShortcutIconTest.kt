package com.lechixy.kick

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class LauncherShortcutIconTest {
    @Test fun glyphBoxMatchesYouTubeShortcutGeometry() {
        // YouTube: 10dp inset on the 108dp layer, glyph box 24 of a 48-unit viewport -> 44dp of 108dp.
        assertEquals(44f / 108f, SHORTCUT_GLYPH_FRACTION, 1e-6f)
    }

    @Test fun glyphBoundsAreCenteredInTheAdaptiveLayer() {
        assertArrayEquals(intArrayOf(32, 32, 76, 76), shortcutGlyphBounds(108))
        val bounds = shortcutGlyphBounds(288)
        assertEquals(0f, ((288 - bounds[2]) - bounds[0]).toFloat(), 1f)
        assertEquals(117, bounds[2] - bounds[0])
    }
}
