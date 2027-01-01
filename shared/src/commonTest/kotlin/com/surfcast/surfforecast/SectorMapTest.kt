package com.surfcast.surfforecast

import kotlinx.datetime.LocalDateTime
import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SectorMapTest {
    private fun now(height: Double, score: Int) = SpotNow(height, 10, 90f, score, Color.Red, Color.Red)

    @Test
    fun chaqueSpotDeLaCoteAUnSeulSecteur() {
        val all = SurfDatabase.countries.first { it.name == "France" }.regions.flatMap { it.subRegions }
            .filter { it.name in setOf("Gironde", "Landes", "Pays Basque") }.flatMap { it.spots }.map { it.name }
        val sectored = SURF_SECTORS.flatMap { s -> s.spots.map { it.name } }
        assertEquals(all.sorted(), sectored.sorted())
        assertTrue(SURF_SECTORS.all { it.spots.isNotEmpty() })
        assertEquals("sud-landes", sectorOf("La Gravière")?.id)
        assertEquals("nord-medoc", sectorOf("Montalivet")?.id)
        assertNull(sectorOf("Nulle part"))
    }

    @Test
    fun ouvrirUnSecteurInconnuNeFaitRien() {
        SectorRequest.id = null
        openSector("inconnu")
        assertNull(SectorRequest.id)
        openSector("bab")
        assertEquals("bab", SectorRequest.id)
        SectorRequest.id = null
    }

    @Test
    fun seulesLesTroisSousRegionsOntUneCarteDeSecteur() {
        assertEquals("sud-landes", sectorForSubRegion("Landes", null, emptyList())?.id)
        assertEquals("nord-medoc", sectorForSubRegion("Gironde", null, listOf("La Gravière", "Montalivet"))?.id)
        assertEquals("nord-landes", sectorForSubRegion("Landes", sectorById("nord-landes")!!.spots.first().name, listOf("La Gravière"))?.id)
        assertNull(sectorForSubRegion("Vendée", null, emptyList()))
        assertNull(sectorForSubRegion("Pays Basque Espagnol", null, emptyList()))
    }

    @Test
    fun lesNomsPerdentLeurParenthese() {
        assertEquals("Sainte-Barbe", spotLabel("Sainte-Barbe (Saint-Jean-de-Luz)"))
        assertEquals("La Gravière", spotLabel("La Gravière"))
        val name = SurfDatabase.getAllSpots().first { '(' in it.name }.name
        assertEquals("${spotLabel(name)} : 1,2 m (large)", labelSpots("$name : 1,2 m (large)"))
        // Le nom enregistré ne change pas : la recherche du catalogue le retrouve.
        assertNotNull(SurfDatabase.findSpotByName(name))
    }

    @Test
    fun topEtFavoris() {
        val spots = sectorById("sud-landes")!!.spots.take(8)
        val nows = spots.mapIndexed { i, s -> s.name to now(1.0 + i * 0.1, if (i == 3) -1 else i * 10) }.toMap()
        val top = sectorList(spots, SectorFilter.TOP, emptyList()) { nows[it] }
        assertEquals(5, top.size)
        assertEquals(spots[7], top.first())
        assertEquals(listOf(spots[2]), sectorList(spots, SectorFilter.FAVORIS, listOf(spots[2].name)) { nows[it] })
        assertEquals(spots[7].name, bestSpot(spots) { nows[it] })
        // Que des jours trop gros ou sans prévision : pas de meilleur spot.
        assertNull(bestSpot(spots) { now(4.0, -1) })
        assertNull(bestSpot(spots) { null })
    }

    @Test
    fun lesGroupesNAvalentNiFavoriNiMeilleur() {
        val dots = listOf(MapDot("a", 100f, 100f, false), MapDot("b", 110f, 100f, false), MapDot("f", 105f, 105f, true), MapDot("c", 300f, 300f, false))
        val wide = clusterDots(dots, group = true)
        assertEquals(listOf(1, 1, 2), wide.map { it.names.size }.sorted())
        assertTrue(wide.any { it.names == listOf("f") })
        assertEquals(4, clusterDots(dots, group = false).size)
    }

    @Test
    fun aucunNomNEstMasque() {
        val wanted = (0 until 8).map { NameWanted("spot $it", 180f + it, 200f + it * 6, 90f, 17f, 9f, it) }
        val boxes = placeNames(wanted, 360f, 500f, mutableMapOf())
        assertEquals(wanted.size, boxes.size)
        for (a in boxes) for (b in boxes) if (a !== b) {
            assertTrue(a.x + a.w <= b.x || b.x + b.w <= a.x || a.y + a.h <= b.y || b.y + b.h <= a.y, "${a.name} touche ${b.name}")
        }
    }

    @Test
    fun laFeuilleEtLeCadrage() {
        assertEquals(listOf(130f, 384f, 768f), sheetHeights(860f))
        val frame = MapFrame(412f, 860f, 384f)
        for (sector in SURF_SECTORS) {
            val view = sectorView(sector.spots, frame)
            // Les spots du secteur (hors ceux de large) tombent dans la carte visible, au-dessus de la feuille.
            for (spot in sector.spots.filter { it.name != "La Chambrette" && it.name != "Belharra" }) {
                val x = frame.screenX(view, worldPoint(spot).x)
                val y = frame.screenY(view, worldPoint(spot).y)
                assertTrue(x in 0f..412f && y in SECTOR_HEADER..(860f - 384f), "${spot.name} hors de la carte : $x, $y")
            }
            assertEquals(sector, sectorAt(view.x, view.y - (frame.middle - frame.visibleMiddle) / worldSize(view.z)))
        }
    }

    @Test
    fun laMerSeLit() {
        // 1 niveau, 1 contour, 3 points : (5, 7), +(1, -1), +(-2, 200).
        val bytes = byteArrayOf(1, 1, 3, 10, 14, 2, 1, 3, 0x90.toByte(), 0x03)
        val ring = decodeSea(bytes)[0][0]
        assertEquals(listOf(5, 7, 6, 6, 4, 206), ring.map { (it * (1 shl 24)).toInt() })
    }

    @Test
    fun laDateEtLHeureSeulement() {
        assertEquals("Vendredi 1er janvier · 14 h", sectorDateLine(LocalDateTime(2027, 1, 1, 13, 40)))
        assertEquals("Samedi 2 janvier · 9 h", sectorDateLine(LocalDateTime(2027, 1, 2, 9, 10)))
    }
}
