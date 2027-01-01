package com.surfcast.surfforecast

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PageHintTest {
    @Test
    fun uneSeuleFoisParPage() {
        val reglages = InMemoryKeyValueStore()
        PageHints.attach(reglages)
        assertFalse(PageHints.seen(PageHints.NOUVEAU))
        PageHints.close(PageHints.NOUVEAU)
        assertTrue(PageHints.seen(PageHints.NOUVEAU))
        assertFalse(PageHints.seen(PageHints.SECTEUR))
        // Au lancement suivant, la mémoire tient toujours.
        PageHints.attach(reglages)
        assertTrue(PageHints.seen(PageHints.NOUVEAU))
    }
}
