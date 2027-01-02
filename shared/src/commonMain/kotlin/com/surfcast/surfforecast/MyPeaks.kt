package com.surfcast.surfforecast

import androidx.compose.runtime.mutableStateListOf
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * « Mes pics » (maquette `docs/maquettes/mes-pics-v2.html`, décisions du 3 décembre 2026) : un point posé par le surfeur (sa position
 * ou un point GPS) et un nom. Le pic reste sur le téléphone : la prévision demandée aux services est celle du spot public le plus
 * proche (sa position à lui), et la houle est ensuite corrigée par le rapport des coefficients SWAN entre le pic et ce spot.
 */
/** Le nombre de places de favoris en haut de l'écran (maquettes 05 à 08). */
const val FAVORITE_SLOTS = 3

/** Places gardées en mémoire : les favoris au-delà des 3 affichés (de 1 à 5 avant la refonte) ne sont pas effacés. */
const val FAVORITE_STORAGE = 5

data class MyPeak(val name: String, val latitude: Double, val longitude: Double)

/** Ce que l'appli sait calculer pour un pic : le spot de référence et, si le pic est dans la zone calculée, son point SWAN. */
data class PeakInfo(val reference: SurfSpotItem, val peakPoint: Int?, val referencePoint: Int?) {
    val computed: Boolean get() = peakPoint != null && referencePoint != null
}

object MyPeaks {
    /** Les pics du téléphone (chargés par le contrôleur au démarrage). */
    val items = mutableStateListOf<MyPeak>()

    private const val KEY = "my_peaks_v1"

    fun load(prefs: KeyValueStore) {
        items.clear()
        items.addAll(decode(prefs.getString(KEY, null).orEmpty()))
    }

    fun save(prefs: KeyValueStore) = prefs.putString(KEY, encode(items))

    /** Une ligne par pic : nom, latitude, longitude, séparés par une tabulation (retirée du nom). */
    fun encode(list: List<MyPeak>): String =
        list.joinToString("\n") { "${cleanName(it.name)}\t${it.latitude}\t${it.longitude}" }

    fun decode(text: String): List<MyPeak> = text.lines().mapNotNull { line ->
        val p = line.split("\t")
        if (p.size < 3) return@mapNotNull null
        val lat = p[1].toDoubleOrNull() ?: return@mapNotNull null
        val lon = p[2].toDoubleOrNull() ?: return@mapNotNull null
        if (p[0].isBlank()) null else MyPeak(p[0], lat, lon)
    }

    fun cleanName(name: String): String = name.replace('\t', ' ').replace('\n', ' ').trim().take(40)

    fun find(name: String): MyPeak? = items.firstOrNull { it.name.equals(name, ignoreCase = true) }

    /** Le pic vu comme un spot : la position du spot de référence (rien ne part avec la vraie position), l'orientation du pic. */
    fun asSpot(peak: MyPeak): SurfSpotItem {
        val info = info(peak.latitude, peak.longitude)
        val ref = info.reference
        val facing = if (info.computed && ref.idealSwellDirection != null) {
            val d = PeakCoefficientsData.large[info.peakPoint!!] - PeakCoefficientsData.large[info.referencePoint!!]
            ((ref.idealSwellDirection + d) % 360 + 360) % 360
        } else ref.idealSwellDirection
        return SurfSpotItem(name = peak.name, latitude = ref.latitude, longitude = ref.longitude, idealSwellDirection = facing)
    }

    private val infoCache = mutableMapOf<Pair<Double, Double>, PeakInfo>()

    fun info(lat: Double, lon: Double): PeakInfo = infoCache.getOrPut(lat to lon) { computeInfo(lat, lon) }

    private fun computeInfo(lat: Double, lon: Double): PeakInfo {
        val ref = SurfDatabase.getAllSpots().minBy { distanceKm(lat, lon, it.latitude, it.longitude) }
        return PeakInfo(ref, nearestPoint(lat, lon, 1.5), nearestPoint(ref.latitude, ref.longitude, 3.0))
    }

    /** Le point de calcul SWAN le plus proche, s'il est à moins de [maxKm]. */
    fun nearestPoint(lat: Double, lon: Double, maxKm: Double): Int? {
        val d = PeakCoefficientsData
        var best = -1; var bestKm = Double.MAX_VALUE
        for (i in d.lat.indices) {
            val k = distanceKm(lat, lon, d.lat[i], d.lon[i])
            if (k < bestKm) { bestKm = k; best = i }
        }
        return if (best >= 0 && bestKm <= maxKm) best else null
    }

    /** Coefficient SWAN d'un point (houle au bord / houle du large), interpolé en direction, période et taille. */
    fun coefficient(point: Int, direction: Double, period: Double, height: Double): Double {
        val d = PeakCoefficientsData
        val block = d.coefs[point / 100]
        val per = d.sizes.size * d.directions.size * d.periods.size
        val base = (point % 100) * per * 2
        fun v(h: Int, i: Int, j: Int): Double {
            val k = base + ((h * d.directions.size + i) * d.periods.size + j) * 2
            return block.substring(k, k + 2).toInt(16) / 100.0
        }
        val (i0, i1, fi) = bracket(d.directions.map { it.toDouble() }, normDir(direction))
        val (j0, j1, fj) = bracket(d.periods.map { it.toDouble() }, period)
        val (h0, h1, fh) = bracket(d.sizes.toList(), height)
        fun atSize(h: Int): Double {
            val a = v(h, i0, j0) * (1 - fj) + v(h, i0, j1) * fj
            val b = v(h, i1, j0) * (1 - fj) + v(h, i1, j1) * fj
            return a * (1 - fi) + b * fi
        }
        return atSize(h0) * (1 - fh) + atSize(h1) * fh
    }

    /** Rapport de houle entre le pic et son spot de référence ; 1 hors de la zone calculée. Borné entre 0,4 et 1,8. */
    fun factor(info: PeakInfo, direction: Double, period: Double, height: Double): Double {
        if (!info.computed || height <= 0.0 || period <= 0.0) return 1.0
        val ref = coefficient(info.referencePoint!!, direction, period, height)
        if (ref < 0.05) return 1.0
        return (coefficient(info.peakPoint!!, direction, period, height) / ref).coerceIn(0.4, 1.8)
    }

    /** La houle d'un pic heure par heure : celle du spot de référence, corrigée par le rapport des coefficients. */
    fun adjust(spotName: String, hourly: List<HourlyUiModel>): List<HourlyUiModel> {
        val peak = find(spotName) ?: return hourly
        val info = info(peak.latitude, peak.longitude)
        if (!info.computed) return hourly
        return hourly.map { h ->
            val f = factor(info, h.waveDirection.toDouble(), h.wavePeriod, h.waveHeight)
            val f2 = if (h.secondaryHeight > 0) factor(info, h.secondaryDirection.toDouble(), h.secondaryPeriod, h.secondaryHeight) else 1.0
            val height = h.waveHeight * f
            h.copy(waveHeight = height, energyKj = calculateWaveEnergyReal(height, h.wavePeriod), secondaryHeight = h.secondaryHeight * f2)
        }
    }

    private fun normDir(d: Double): Double = ((d % 360) + 360) % 360

    /** Les deux valeurs du tableau qui encadrent [x] et le poids de la seconde (bornées aux extrémités). */
    private fun bracket(xs: List<Double>, x: Double): Triple<Int, Int, Double> {
        if (x <= xs.first()) return Triple(0, 0, 0.0)
        if (x >= xs.last()) return Triple(xs.lastIndex, xs.lastIndex, 0.0)
        val i = xs.indexOfLast { it <= x }
        return Triple(i, i + 1, (x - xs[i]) / (xs[i + 1] - xs[i]))
    }

    fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double =
        hypot((lat1 - lat2) * 110.574, (lon1 - lon2) * 111.320 * cos(lat1 * kotlin.math.PI / 180))

    /** « × 1,08 » : le rapport arrondi au centième, avec la virgule. */
    fun formatFactor(f: Double): String {
        val c = (f * 100).roundToInt()
        return "× ${c / 100},${(abs(c) % 100).toString().padStart(2, '0')}"
    }
}

/**
 * Le nom d'un favori dans sa pastille : le plus long qui tient (décision du 3 décembre 2026). Le nom entier ; sinon sans « Le »,
 * « La », « Les », « L' » ; sinon les premiers mots entiers (sans finir sur « de », « du », « l' »…) ; sinon le début du premier mot
 * et un point, au moins 3 lettres.
 */
fun shortSpotLabel(fullName: String, fits: (String) -> Boolean): String {
    val name = spotLabel(fullName)
    if (fits(name)) return name
    var sans = name.replaceFirst(Regex("^(Les |Le |La |L'|L’)"), "")
    sans = sans.replaceFirstChar { it.uppercaseChar() }
    if (fits(sans)) return sans
    val words = sans.split(" ").filter { it.isNotEmpty() }
    for (k in words.size - 1 downTo 1) {
        val t = words.take(k).joinToString(" ").replace(Regex("( (de|du|des|la|le|les|d'|l'|d’|l’))+$", RegexOption.IGNORE_CASE), "")
        if (t != sans && t.isNotEmpty() && fits(t)) return t
    }
    val first = words.firstOrNull() ?: sans
    for (k in first.length - 1 downTo 4) {
        val t = first.take(k) + "."
        if (fits(t)) return t
    }
    return first.take(3) + "."
}
