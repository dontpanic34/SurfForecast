package com.surfcast.surfforecast

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Dans combien d'heures une houle du large touche un spot : distance divisée par la vitesse de son énergie (0,78 x période du pic, en m/s).
 * Une estimation : sur 164 pics de houle (novembre 2026 à janvier 2027, ECMWF et MF-WAM), 57 % à moins de 6 h de la prévision à la
 * côte et 87 % à moins de 12 h, sans retard ni avance en moyenne. Plus courte ou plus lointaine, la houle ne se suit pas : rien n'est dit.
 */
internal object SwellArrival {
    /** Les fichiers donnent la période moyenne, sauf GFS qui donne celle du pic : mesuré, pic = 1,19 x moyenne. */
    const val PEAK_RATIO = 1.2
    /** Une houle affichée à 12 s (11,5 de moyenne). En dessous, même sur un trajet court, une fois sur trois seulement à moins de 6 h. */
    private const val MIN_PEAK_S = 13.8
    private const val MIN_HOURS = 3.0
    private const val MAX_HOURS = 48.0

    /** Écart accepté entre la direction de la houle et celle du spot. */
    private const val MAX_ANGLE = 30.0
    private const val EARTH_KM = 6371.0
    private const val STEP_KM = 10.0

    /** Près du spot, la côte n'est pas un obstacle ; ailleurs, une île de moins de 30 km non plus. */
    private const val SHORE_KM = 40.0
    private const val LAND_STEPS = 3

    /** Null si la houle ne va pas vers le spot, si une terre les sépare ou si l'estimation ne vaudrait rien. [toward] : cap de la houle (0 = nord). */
    fun hours(lat: Double, lon: Double, spotLat: Double, spotLon: Double, toward: Double, peakS: Double, isSea: (Double, Double) -> Boolean): Double? {
        if (peakS < MIN_PEAK_S) return null
        val a = lat * PI / 180
        val b = spotLat * PI / 180
        val dl = (spotLon - lon) * PI / 180
        val arc = acos((sin(a) * sin(b) + cos(a) * cos(b) * cos(dl)).coerceIn(-1.0, 1.0))
        val km = arc * EARTH_KM
        val hours = km / (0.78 * peakS * 3.6)
        if (hours < MIN_HOURS || hours > MAX_HOURS) return null
        val bearing = atan2(sin(dl) * cos(b), cos(a) * sin(b) - sin(a) * cos(b) * cos(dl)) * 180 / PI
        if (abs(((toward - bearing) % 360 + 540) % 360 - 180) > MAX_ANGLE) return null
        var land = 0
        var d = STEP_KM
        while (d < km - SHORE_KM) {
            val f = d / km
            val p = sin((1 - f) * arc) / sin(arc)
            val q = sin(f * arc) / sin(arc)
            val x = p * cos(a) + q * cos(b) * cos(dl)
            val y = q * cos(b) * sin(dl)
            val z = p * sin(a) + q * sin(b)
            land = if (isSea(atan2(z, kotlin.math.sqrt(x * x + y * y)) * 180 / PI, lon + atan2(y, x) * 180 / PI)) 0 else land + 1
            if (land >= LAND_STEPS) return null
            d += STEP_KM
        }
        return hours
    }
}
