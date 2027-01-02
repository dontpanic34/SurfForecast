package com.surfcast.surfforecast

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/** La houle au large d'une heure : hauteur (m), période de pic (s), direction (°), toujours prises ensemble. */
internal data class OffshoreSwell(val height: Double, val period: Double, val direction: Float)

/**
 * En tempête, le modèle de Météo-France range presque toute la mer en « mer du vent » : la houle seule tombe à 0,7 m sous
 * 4,8 m de mer. On passe alors, en douceur, de la houle seule à la mer totale. La part de mer totale (0 à 1) est le produit de :
 * - la mer totale : rien sous 2 m, tout dès 3 m ;
 * - sa force, hauteur totale x période moyenne de la mer du vent : rien sous 16, tout dès 24 (un clapot court n'est pas une houle) ;
 * - la place de la mer du vent, sa hauteur sur la hauteur totale : rien sous un quart, tout dès la moitié.
 * Aucun saut d'une heure à l'autre n'est ajouté par un seuil, et rien ne change tant que la mer totale ne dépasse pas 2 m.
 * Mesures (15 mois, 12 spots, bouées) : `docs/JOURNAL.md`, 1er janvier 2027.
 */
internal fun totalSeaShare(swellH: Double, totalH: Double, windH: Double, windMeanPeriod: Double): Double {
    if (!(swellH > 0.0 && totalH > swellH && windH > 0.0 && windMeanPeriod > 0.0)) return 0.0   // un NaN donne 0 aussi
    fun ramp(x: Double, from: Double, to: Double) = ((x - from) / (to - from)).coerceIn(0.0, 1.0)
    return ramp(totalH, 2.0, 3.0) * ramp(totalH * windMeanPeriod, 16.0, 24.0) * ramp(windH / totalH, 0.25, 0.5)
}

/** [share] = 0 : la houle seule ; 1 : la mer totale ; entre les deux, le même dosage pour la hauteur, la période et la direction. */
internal fun blendWithTotalSea(swell: OffshoreSwell, total: OffshoreSwell, share: Double): OffshoreSwell {
    if (share <= 0.0) return swell
    if (share >= 1.0) return total
    fun mix(a: Double, b: Double) = a + share * (b - a)
    val a = swell.direction * PI / 180.0
    val b = total.direction * PI / 180.0
    val deg = atan2(mix(sin(a), sin(b)), mix(cos(a), cos(b))) * 180.0 / PI
    return OffshoreSwell(mix(swell.height, total.height), mix(swell.period, total.period), ((deg + 360.0) % 360.0).toFloat())
}
