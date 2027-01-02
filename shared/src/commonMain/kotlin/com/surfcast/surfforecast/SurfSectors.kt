package com.surfcast.surfforecast

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Les sept secteurs de la côte, de la pointe de Grave à Hendaye (maquette « carte de région », dessin E). Un secteur est une
 * tranche de latitude d'une sous-région du catalogue ; les autres régions n'en ont pas et gardent leur carte.
 * [subRegion] est le nom de la sous-région dans [SurfDatabase], [minLat] incluse et [maxLat] exclue.
 */
data class SurfSector(
    val id: String,
    val name: String,
    /** « Dans le secteur … » : le nom comme il se dit après « secteur ». */
    val afterSector: String,
    val subRegion: String,
    val minLat: Double,
    val maxLat: Double
) {
    /** Les spots du secteur, du nord au sud. */
    val spots: List<SurfSpotItem> by lazy {
        SurfDatabase.countries.flatMap { it.regions }.flatMap { it.subRegions }.filter { it.name == subRegion }
            .flatMap { it.spots }.filter { it.latitude >= minLat && it.latitude < maxLat }.sortedByDescending { it.latitude }
    }
}

/** Les secteurs, du nord au sud. Les identifiants ne changent pas : d'autres écrans les donnent à [openSector]. */
val SURF_SECTORS = listOf(
    SurfSector("nord-medoc", "Nord-Médoc", "Nord-Médoc", "Gironde", 45.37, 90.0),
    SurfSector("sud-medoc", "Sud-Médoc", "Sud-Médoc", "Gironde", 44.95, 45.37),
    SurfSector("bassin", "Le Bassin", "du Bassin", "Gironde", -90.0, 44.95),
    SurfSector("nord-landes", "Nord-Landes", "Nord-Landes", "Landes", 43.75, 90.0),
    SurfSector("sud-landes", "Sud-Landes", "Sud-Landes", "Landes", -90.0, 43.75),
    SurfSector("bab", "Le BAB", "du BAB", "Pays Basque", 43.464, 90.0),
    SurfSector("sud-pays-basque", "Sud Pays basque", "Sud Pays basque", "Pays Basque", -90.0, 43.464)
)

fun sectorById(id: String?): SurfSector? = SURF_SECTORS.firstOrNull { it.id == id }

/** Le secteur d'un spot du catalogue ; null ailleurs (autre région, pic du téléphone). */
fun sectorOf(spotName: String?): SurfSector? = spotName?.let { name -> SURF_SECTORS.firstOrNull { s -> s.spots.any { it.name == name } } }

/** La demande d'ouverture de la page d'un secteur, lue par l'écran principal. */
object SectorRequest {
    var id: String? by mutableStateOf(null)
        internal set
}

/**
 * Ouvre la carte du secteur [id] (voir [SURF_SECTORS]) par-dessus l'écran affiché ; la fermer y ramène. Un identifiant inconnu
 * est ignoré. À appeler depuis l'interface (« Où surfer ? » par exemple).
 */
fun openSector(id: String) {
    if (sectorById(id) != null) SectorRequest.id = id
}
