package com.binaryunit.aodled

import com.binaryunit.aodled.colour.decodeAppColours
import com.binaryunit.aodled.colour.displayColour
import com.binaryunit.aodled.colour.encodeAppColours
import com.binaryunit.aodled.config.ColourMode
import com.binaryunit.aodled.config.LightConfig
import org.junit.Assert.assertEquals
import org.junit.Test

class AppColoursTest {
    private val green = 0xFF25D366.toInt()

    @Test fun `saved colours come back the same`() {
        val colours = mapOf("com.whatsapp" to green, "com.google.android.gm" to 0xFF000001.toInt())
        assertEquals(colours, decodeAppColours(encodeAppColours(colours)))
    }

    @Test fun `damaged entries are skipped`() {
        assertEquals(mapOf("a.b" to green), decodeAppColours(setOf("a.b=#25D366", "c.d", "=#25D366", "e.f=#12", "")))
    }

    @Test fun `a picked colour wins over the fixed colour`() {
        val cfg = LightConfig(colourMode = ColourMode.FIXED, fixedColour = 0xFFFFFFFF.toInt())
        assertEquals(green, displayColour(green, cfg, chosen = true))
        assertEquals(0xFFFFFFFF.toInt(), displayColour(green, cfg))
    }
}
