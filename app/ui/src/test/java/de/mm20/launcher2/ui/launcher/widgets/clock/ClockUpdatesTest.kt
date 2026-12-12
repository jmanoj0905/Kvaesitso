package de.mm20.launcher2.ui.launcher.widgets.clock

import de.mm20.launcher2.preferences.ClockWidgetStyle
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClockUpdatesTest {
    @Test
    fun digitalClocksOnlyTickWhenSecondsAreVisible() {
        for (style in listOf(ClockWidgetStyle.Digital1(), ClockWidgetStyle.Digital2, ClockWidgetStyle.Binary)) {
            assertFalse(needsSecondTicks(style, compact = false, showSeconds = false))
            assertFalse(needsSecondTicks(style, compact = true, showSeconds = true))
            assertTrue(needsSecondTicks(style, compact = false, showSeconds = true))
        }
    }

    @Test
    fun animatedClocksStillTickWithoutDigitsForSeconds() {
        for (style in listOf(ClockWidgetStyle.Segment, ClockWidgetStyle.Analog(), ClockWidgetStyle.Orbit)) {
            assertTrue(needsSecondTicks(style, compact = false, showSeconds = false))
        }
        assertFalse(needsSecondTicks(ClockWidgetStyle.Empty, compact = false, showSeconds = true))
        assertFalse(needsSecondTicks(ClockWidgetStyle.Custom(), compact = false, showSeconds = true))
    }
}
