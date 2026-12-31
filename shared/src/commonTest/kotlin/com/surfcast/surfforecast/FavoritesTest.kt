package com.surfcast.surfforecast

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respondError
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Les 3 places de favoris (maquettes 05 à 08). */
class FavoritesTest {
    private fun TestScope.controller(prefs: KeyValueStore): SurfController {
        val offline = HttpClient(MockEngine { respondError(HttpStatusCode.ServiceUnavailable) })
        return SurfController(scope = backgroundScope, prefs = prefs, repository = SurfRepository(offline))
    }

    private fun saved(vararg names: String) = InMemoryKeyValueStore().apply {
        // Le contrôleur règle la langue de toute l'appli : sans ceci, les autres tests passeraient dans celle de la machine.
        putString("app_language_v2", "fr")
        for (i in 0 until 5) putString("fav_$i", names.getOrElse(i) { "" })
    }

    private fun SurfController.shown() = favoriteSpots.take(FAVORITE_SLOTS)

    @Test fun cinqFavorisDAvantLesTroisPremiersSAffichentEtRienNEstPerdu() = runTest {
        val prefs = saved("Lacanau", "", "Hourtin", "Soulac", "Carcans").apply { putInt("active_fav_index", 2) }
        val c = controller(prefs)
        assertEquals(listOf<String?>("Lacanau", "Hourtin", "Soulac"), c.shown())
        assertEquals(1, c.activeFavoriteIndex)
        c.toggleFavorite("Lacanau")
        assertEquals("Carcans", prefs.getString("fav_3", null))
        // Au lancement suivant, la place libérée reste libre : le 4e ne remonte pas tout seul.
        assertEquals(listOf<String?>(null, "Hourtin", "Soulac"), controller(prefs).shown())
    }

    @Test fun unSpotChoisiPrendLaPremierePlaceLibrePuisNeRemplaceRien() = runTest {
        val c = controller(saved("Montalivet"))
        c.openSpot("Hourtin")
        assertEquals(listOf<String?>("Montalivet", "Hourtin", null), c.shown())
        assertEquals(1, c.activeFavoriteIndex)
        c.openSpot("Lacanau")
        c.openSpot("Carcans")
        assertEquals(listOf<String?>("Montalivet", "Hourtin", "Lacanau"), c.shown())
    }

    @Test fun lEtoileDemandeLequelRemplacerQuandLesTroisPlacesSontPrises() = runTest {
        val c = controller(saved("Montalivet", "Hourtin", "Lacanau"))
        assertFalse(c.toggleFavorite("Carcans"))
        c.replaceFavorite("Carcans", 1)
        assertEquals(listOf<String?>("Montalivet", "Carcans", "Lacanau"), c.shown())
        assertTrue(c.toggleFavorite("Carcans"))
        assertEquals(listOf<String?>("Montalivet", null, "Lacanau"), c.shown())
    }

    @Test fun onChangeLOrdreDesFavoris() = runTest {
        val prefs = saved("Montalivet", "Hourtin", "Lacanau")
        val c = controller(prefs)
        c.moveFavorite(2, 0)
        assertEquals(listOf<String?>("Lacanau", "Montalivet", "Hourtin"), c.shown())
        // Le spot affiché reste le même.
        assertEquals(1, c.activeFavoriteIndex)
        assertEquals("Lacanau", prefs.getString("fav_0", null))
    }
}
