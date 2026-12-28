package com.martorell.albert.meteomartocompose.ui.screens.favorites

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FavoriteHeroKeysTest {

    @Test
    fun `normalize keyFor and uniqueCityKeys trim whitespace reject blanks produce distinct per-anchor keys and drop duplicate colliding keys`() {
        assertNull(FavoriteHeroKeys.normalize(null))
        assertNull(FavoriteHeroKeys.normalize(""))
        assertNull(FavoriteHeroKeys.normalize("   "))
        assertEquals("Barcelona", FavoriteHeroKeys.normalize("  Barcelona  "))

        assertNull(FavoriteHeroKeys.keyFor(null, FavoriteHeroAnchor.CONTAINER))
        assertNull(FavoriteHeroKeys.keyFor("   ", FavoriteHeroAnchor.TITLE))

        val trimmedKeys = FavoriteHeroAnchor.entries.map { anchor ->
            FavoriteHeroKeys.keyFor("  Barcelona  ", anchor)
        }
        val canonicalKeys = FavoriteHeroAnchor.entries.map { anchor ->
            FavoriteHeroKeys.keyFor("Barcelona", anchor)
        }
        assertEquals(canonicalKeys, trimmedKeys)
        assertEquals(FavoriteHeroAnchor.entries.size, canonicalKeys.toSet().size)
        assertNotEquals(
            FavoriteHeroKeys.keyFor("Barcelona", FavoriteHeroAnchor.CONTAINER),
            FavoriteHeroKeys.keyFor("Sabadell", FavoriteHeroAnchor.CONTAINER),
        )

        assertEquals(
            setOf("Sabadell", "London"),
            FavoriteHeroKeys.uniqueCityKeys(
                listOf("  Barcelona  ", "Barcelona", "Sabadell", "   ", "", "London"),
            ),
        )
    }
}
