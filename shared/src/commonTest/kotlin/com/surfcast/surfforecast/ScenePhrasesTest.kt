package com.surfcast.surfforecast

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ScenePhrasesTest {
    /** La phrase tient sur une ligne : jamais plus longue que « Y a de la taille, mais c'est le chantier ! ». */
    @Test fun everyFeelFitsOnOneLine() {
        val max = "Y a de la taille, mais c'est le chantier !".length
        assertEquals(emptyList(), FEELS.values.flatten().filter { it.length > max })
    }

    @Test fun everySituationHasTwoDifferentPhrases() {
        FEELS.forEach { (key, list) -> assertEquals(2, list.toSet().size, key) }
        val all = FEELS.values.flatten()
        assertEquals(all.size, all.toSet().size)
    }

    @Test fun newPhrasesAreTranslated() {
        val max = "Y a de la taille, mais c'est le chantier !".length
        val fresh = listOf("Ça manque de jus !") + listOf("onshore", "travers", "offshore", "gros", "tropgros", "tempete", "orage", "bof").map { FEELS.getValue(it)[1] }
        try {
            for (code in listOf("en", "de", "nl", "es")) {
                I18n.language = code
                fresh.forEach { assertTrue(tr(it) != it && tr(it).length <= max, "$code : $it -> ${tr(it)}") }
            }
        } finally { I18n.language = "fr" }
    }
}
