package com.surfcast.surfforecast

import kotlin.math.ln

// Les lieux de la carte « Où surfer » : secteurs de côte, façades des pays et spots montrés à chaque zoom.

/** Un secteur de côte : son tracé (Web Mercator, du nord au sud en général), ses spots du catalogue et sa photo nette hors de France. */
internal class MapSector(
    val id: String, val name: String, val country: String, private val box: List<Double>,
    /** Photo Sentinel-2 : bords en tuiles de zoom 10 (x0, x1, y0, y1) ; null en France, où les photos de l'IGN viennent en direct. */
    val photo: List<Int>?,
    val coast: List<Pair<Double, Double>>
) {
    /** Les spots : ceux de la page des secteurs en Aquitaine, sinon ceux du catalogue entre les bords du secteur. */
    val spots: List<SurfSpotItem> by lazy {
        sectorById(id)?.spots ?: CATALOG.filter { (c, _, s) ->
            c == country && s.latitude >= box[0] && s.latitude <= box[1] && s.longitude >= box[2] && s.longitude <= box[3]
        }.map { it.third }
    }
    val west = coast.minOf { it.first }
    val east = coast.maxOf { it.first }
    val north = coast.minOf { it.second }
    val south = coast.maxOf { it.second }
}

/** Le catalogue à plat : pays, sous-région, spot (placé). */
private val CATALOG: List<Triple<String, String, SurfSpotItem>> by lazy {
    SurfDatabase.countries.flatMap { c -> c.regions.flatMap { r -> r.subRegions.flatMap { s -> s.spots.map { Triple(c.name, s.name, it) } } } }
        .filter { it.third.latitude != 0.0 }
}

internal val MAP_SECTORS: List<MapSector> by lazy {
    MAP_SECTOR_LINES.map { line ->
        val f = line.split('|')
        MapSector(
            f[0], f[1], f[2], f[3].split(';').map { it.toDouble() },
            f[4].takeIf { it.isNotEmpty() }?.split(';')?.map { it.toInt() },
            f[5].split(';').map { p -> p.split(',').let { mercatorX(it[1].toDouble()) to mercatorY(it[0].toDouble()) } }
        )
    }
}

/** Le secteur le plus proche d'un point, et sa distance (en fraction du monde). */
internal fun nearestSector(mx: Double, my: Double): Pair<MapSector, Double> =
    MAP_SECTORS.map { it to distanceToLine(it.coast, mx, my) }.minBy { it.second }

/** Un pays de la carte : sa façade (latitudes nord et sud, longitude du centre, zoom au plus) et comment on dit « en France ». */
internal class MapCountry(val name: String, val inIt: String, val north: Double, val south: Double, val lon: Double, val maxZoom: Double)

internal val MAP_COUNTRIES = listOf(
    MapCountry("France", "en France", 48.0, 43.2, -3.4, 6.4),
    MapCountry("Espagne", "en Espagne", 45.6, 41.6, -5.2, 6.0),
    MapCountry("Portugal", "au Portugal", 41.4, 36.2, -10.2, 6.2),
    MapCountry("Maroc", "au Maroc", 34.6, 30.2, -9.8, 6.2)
)

/** Un spot sur la carte. [main] : visible dès la vue de la façade. */
internal class MapSpot(val spot: SurfSpotItem, val country: String, val zone: String, val main: Boolean) {
    val name: String get() = spot.name
    val label: String get() = MAP_LABELS[name] ?: spotLabel(name)
    val x = mercatorX(spot.longitude)
    val y = mercatorY(spot.latitude)
    val sector: MapSector by lazy { nearestSector(x, y).first }
}

/** Noms plus courts sur la carte, comme dans la maquette. */
private val MAP_LABELS = mapOf("Les Sables-d'Olonne" to "Les Sables", "La Côte des Basques" to "Côte des Basques", "Le Grand Crohot" to "Grand Crohot")

private fun mapSpot(name: String, main: Boolean): MapSpot? =
    CATALOG.firstOrNull { it.third.name == name }?.let { (country, zone, spot) -> MapSpot(spot, country, zone, main) }

/** Les spots repères de la vue Europe. */
internal val MAP_LANDMARKS: List<MapSpot> by lazy {
    listOf("La Torche", "Lacanau", "Zarautz", "Pantín", "Peniche", "Sagres", "Taghazout").mapNotNull { mapSpot(it, true) }
}

/** Les spots comparés dans chaque pays (ceux de la maquette ; Hossegor y remplace Capbreton, qui n'est pas au catalogue sous ce nom). */
internal val MAP_SPOTS: List<MapSpot> by lazy {
    listOf(
        "La Torche", "Port Blanc (Quiberon)", "Les Sables-d'Olonne", "Montalivet", "Lacanau", "Hossegor",
        "Zarautz", "Somo", "Pantín", "El Palmar", "Espinho", "Peniche", "Ericeira", "Sagres", "Rabat", "Safi", "Taghazout"
    ).mapNotNull { mapSpot(it, true) } + listOf(
        "Le Verdon", "Soulac", "L'Amélie", "Le Gurp", "Hourtin", "Carcans", "Le Porge", "Le Grand Crohot",
        "Biscarrosse", "Mimizan", "La Côte des Basques", "Anglet", "Lafitenia", "Hendaye"
    ).mapNotNull { mapSpot(it, false) }
}

/** Un spot du catalogue pour la carte (favori, spot ouvert, spot d'un secteur) ; null pour un pic du téléphone. */
internal fun mapSpotNamed(name: String): MapSpot? =
    MAP_SPOTS.firstOrNull { it.name == name } ?: CATALOG.firstOrNull { it.third.name == name }?.let { (c, z, s) -> MapSpot(s, c, z, false) }

/** Cadre une façade entre les latitudes [north] et [south] : sous le titre et au-dessus des barres du bas ([bottom] dp). */
internal fun frameView(lon: Double, north: Double, south: Double, maxZoom: Double, minZoom: Double, h: Float, bottom: Float): SeaMapView {
    val top = 118
    val room = h - bottom - top
    val a = mercatorY(north)
    val b = mercatorY(south)
    val z = (ln(room / ((b - a) * 256)) / ln(2.0)).coerceIn(minZoom, maxZoom)
    val v = SeaMapView(mercatorX(lon), 0.0, z)
    return v.copy(y = (a + b) / 2 + (h / 2 - top - room / 2) / v.scale)
}

internal fun oceanView() = SeaMapView(mercatorX(-37.0), mercatorY(33.0), 2.85)
internal fun europeView(h: Float) = frameView(-9.0, 47.84, 30.54, 4.6, 3.7, h, 132f)
internal fun countryView(c: MapCountry, h: Float) = frameView(c.lon, c.north, c.south, c.maxZoom, 5.45, h, 212f)

/** Toute la côte d'un secteur entre le titre et la barre du bas. */
internal fun sectorView(s: MapSector, w: Float, h: Float): SeaMapView {
    val top = 104
    val room = h - 140 - top
    val z = minOf(ln((room - 40) / (256 * (s.south - s.north))), ln((w - 150) / (256 * (s.east - s.west)))) / ln(2.0)
    val v = SeaMapView(0.0, 0.0, z.coerceIn(8.4, 9.3))
    return v.copy(x = (s.west + s.east) / 2 - 45 / v.scale, y = (s.north + s.south) / 2 + (h / 2 - top - room / 2) / v.scale)
}

/** Où la carte s'arrête : les bords des photos, en Web Mercator. */
internal fun clampView(v: SeaMapView, w: Float, h: Float): SeaMapView {
    val west = mercatorX(if (v.ocean) -92.0 else -44.0)
    val east = mercatorX(if (v.ocean) 20.0 else 22.0)
    val north = mercatorY(if (v.ocean) 76.0 else 62.0)
    val south = mercatorY(if (v.ocean) -36.0 else 20.0)
    fun inside(x: Double, a: Double, b: Double, half: Double) = if (b - a < 2 * half) (a + b) / 2 else x.coerceIn(a + half, b - half)
    return v.copy(x = inside(v.x, west, east, w / 2 / v.scale), y = inside(v.y, north, south, h / 2 / v.scale))
}

/** Au-delà de ce bord, la vue Europe passe toute seule à l'Atlantique. */
internal const val OCEAN_EDGE = -33.0

/** Le pays affiché : au secteur, celui du spot le plus proche ; sinon celui dont la façade est la plus proche du centre. */
internal fun countryAt(v: SeaMapView): MapCountry {
    fun d(x: Double, y: Double) = (x - v.x) * (x - v.x) + (y - v.y) * (y - v.y)
    if (v.level == 3) MAP_SPOTS.minBy { d(it.x, it.y) }.let { s -> return MAP_COUNTRIES.first { it.name == s.country } }
    return MAP_COUNTRIES.minBy { d(mercatorX(it.lon), mercatorY((it.north + it.south) / 2)) }
}

/** L'encart du pays : sans spot de référence, le meilleur ; avec, s'il vaut mieux rester ou bouger. */
internal enum class CountryAdvice { BEST, STAY, MOVE }

internal fun countryAdvice(bestStars: Float, homeStars: Float?): CountryAdvice = when {
    homeStars == null -> CountryAdvice.BEST
    bestStars >= WhereToSurf.MOVE_MIN_STARS && bestStars - homeStars >= WhereToSurf.MOVE_GAIN_STARS -> CountryAdvice.MOVE
    else -> CountryAdvice.STAY
}

/** La France, sans l'Espagne au sud des Pyrénées : seul endroit où l'on demande les photos de l'IGN. */
internal fun inFrance(lat: Double, lon: Double): Boolean {
    if (lat > 51.2 || lon < -5.5 || lon > 8.3) return false
    val border = listOf(-5.5 to 43.6, -1.85 to 43.42, -1.72 to 43.33, -1.4 to 43.08, 0.0 to 42.72, 1.5 to 42.5, 3.2 to 42.43, 8.3 to 42.4)
    val k = border.indexOfLast { it.first <= lon }.coerceIn(0, border.size - 2)
    val (a, b) = border[k] to border[k + 1]
    return lat > a.second + (b.second - a.second) * (lon - a.first) / (b.first - a.first)
}
