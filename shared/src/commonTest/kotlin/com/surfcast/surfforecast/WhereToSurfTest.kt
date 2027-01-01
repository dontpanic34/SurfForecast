package com.surfcast.surfforecast

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WhereToSurfTest {
    @Test
    fun entreeSeulementSiTroisJoursSousDeuxEtoiles() {
        assertFalse(WhereToSurf.needsWhereToSurf(listOf(1f, 1.5f, 3f, 4f, 3f, 2f, 5f)))
        assertTrue(WhereToSurf.needsWhereToSurf(listOf(1f, 1.5f, 0.5f, 4f, 3f, 2f, null)))
        // Deux étoiles pile ne comptent pas comme « moins de 2 ».
        assertFalse(WhereToSurf.needsWhereToSurf(listOf(2f, 2f, 2f, 2f)))
    }

    @Test
    fun ilFautUneEtoileEtDemieDePlusPourBouger() {
        // Seuil du 13 novembre : au moins 3 étoiles ailleurs et 1,5 de plus qu'ici.
        assertEquals(CountryAdvice.BEST, countryAdvice(4f, null))
        assertEquals(CountryAdvice.MOVE, countryAdvice(4f, 2.5f))
        assertEquals(CountryAdvice.STAY, countryAdvice(4f, 3f))
        assertEquals(CountryAdvice.STAY, countryAdvice(2.5f, 0.5f))
    }
}
