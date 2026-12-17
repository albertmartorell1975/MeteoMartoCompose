package com.martorell.albert.meteomartocompose.domain.cityweather

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RainWindowTest {

    @Test
    fun `fromHours maps 1 and 3 hour windows and returns null for unknown or null values`() {
        assertEquals(1, RainWindow.LAST_HOUR.hours)
        assertEquals(3, RainWindow.LAST_3_HOURS.hours)
        assertEquals(RainWindow.LAST_HOUR, RainWindow.fromHours(1))
        assertEquals(RainWindow.LAST_3_HOURS, RainWindow.fromHours(3))
        assertNull(RainWindow.fromHours(null))
        assertNull(RainWindow.fromHours(0))
        assertNull(RainWindow.fromHours(2))
        assertNull(RainWindow.fromHours(-1))
    }
}
