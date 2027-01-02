package com.surfcast.surfforecast

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BoardDraftTest {
    private val board = QuiverBoard(model = "Essai", family = "fish", lengthLitrage = "6'0 x 21 x 2 5/8", finSetup = "Twin", volumeL = 35.5, volumeEstimated = false)

    @Test
    fun modifierSansRienToucherGardeLaPlanche() {
        val draft = BoardDraft().apply { load(board) }
        assertEquals(board.lengthLitrage, draft.dimensions)
        assertEquals(35.5, draft.volumeL)
        assertFalse(draft.volumeEstimated)
        assertEquals(board, draft.editing)
    }

    @Test
    fun sansVolumePrecisLeVolumeEstCalcule() {
        val draft = BoardDraft()
        assertTrue(draft.volumeEstimated)
        draft.exactText = "abc"
        assertTrue(draft.exactUnreadable)
        assertTrue(draft.volumeEstimated)
    }

    @Test
    fun uneAutrePlancheNeGardeRienDeLaPrecedente() {
        val draft = BoardDraft().apply { load(board) }
        draft.load(QuiverBoard(model = "Nom seul", family = "autre", lengthLitrage = "", finSetup = "", volumeL = null, volumeEstimated = false))
        assertEquals("5'8 x 20 3/8 x 2 1/2", draft.dimensions)
        assertEquals("", draft.exactText)
        draft.reset()
        assertNull(draft.editing)
        assertEquals("", draft.model)
    }
}
