package com.surfcast.surfforecast

import kotlin.test.Test
import kotlin.test.assertEquals

class RegionRowsTest {
    @Test
    fun laFranceEnDixLignesDansLOrdreVoulu() {
        val rows = regionRows(SurfDatabase.countries.first { it.name == "France" })
        assertEquals(
            listOf(
                "Pays Basque", "Landes", "Gironde", "Bretagne Sud", "Bretagne Nord", "Charentes", "Vendée",
                "Normandie / Manche", "Méditerranée Ouest", "Méditerranée Est"
            ),
            rows.map { it.name }
        )
    }

    @Test
    fun aucunSpotNeDisparait() {
        SurfDatabase.countries.forEach { country ->
            val all = country.regions.flatMap { it.subRegions }.flatMap { it.spots }.map { it.name }
            assertEquals(all.sorted(), regionRows(country).flatMap { it.spots }.map { it.name }.sorted(), country.name)
        }
    }

    @Test
    fun laRegionOuverteEstCelleDuSpotAffiche() {
        val sud = regionRows(SurfDatabase.countries.first { it.name == "France" }).first { it.name == "Bretagne Sud" }
        val morbihan = sud.parts[1]
        assertEquals("Morbihan", sud.partFor(morbihan.spots.first().name, emptyList()).name)
        assertEquals("Finistère Sud", sud.partFor(null, emptyList()).name)
    }
}
