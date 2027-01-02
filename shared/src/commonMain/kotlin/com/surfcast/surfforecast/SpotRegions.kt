package com.surfcast.surfforecast

/** Une ligne de « Spots » : son nom, et les sous-régions de [SurfDatabase] qu'elle réunit. */
internal class RegionRow(val name: String, val parts: List<SurfSubRegionItem>) {
    val spots: List<SurfSpotItem> get() = parts.flatMap { it.spots }

    /** La sous-région à ouvrir : celle du spot affiché, sinon d'un favori, sinon la première. */
    fun partFor(currentSpot: String?, favorites: List<String>): SurfSubRegionItem =
        (listOfNotNull(currentSpot) + favorites).firstNotNullOfOrNull { name -> parts.firstOrNull { p -> p.spots.any { it.name == name } } }
            ?: parts.first()
}

/** La France, dans l'ordre voulu : le sud-ouest, la Bretagne, puis le reste ; la Méditerranée à la fin. */
private val FRENCH_ROWS = listOf(
    "Pays Basque" to listOf("Pays Basque"),
    "Landes" to listOf("Landes"),
    "Gironde" to listOf("Gironde"),
    "Bretagne Sud" to listOf("Finistère Sud", "Morbihan"),
    "Bretagne Nord" to listOf("Finistère Nord", "Côtes-d'Armor", "Ille-et-Vilaine"),
    "Charentes" to listOf("Charente-Maritime"),
    "Vendée" to listOf("Vendée", "Loire-Atlantique"),
    "Normandie / Manche" to listOf("Normandie", "Manche", "Hauts-de-France"),
    "Méditerranée Ouest" to listOf("Languedoc-Roussillon"),
    "Méditerranée Est" to listOf("Provence", "Côte d'Azur", "Corse")
)

/** Les lignes d'un pays. Ailleurs qu'en France, une par sous-région ; une sous-région oubliée s'ajoute à la fin. */
internal fun regionRows(country: SurfCountryItem): List<RegionRow> {
    val all = country.regions.flatMap { it.subRegions }
    val grouped = if (country.name != "France") emptyList() else FRENCH_ROWS.mapNotNull { (name, parts) ->
        parts.mapNotNull { part -> all.firstOrNull { it.name == part } }.takeIf { it.isNotEmpty() }?.let { RegionRow(name, it) }
    }
    val done = grouped.flatMap { it.parts }.map { it.name }.toSet()
    return grouped + all.filter { it.name !in done }.map { RegionRow(it.name, listOf(it)) }
}
