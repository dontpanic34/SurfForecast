package com.surfcast.surfforecast

import kotlin.math.PI
import kotlin.math.asinh
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/*
 * La photo nette d'une plage vue du ciel : des tuiles de l'IGN remises dans le repère de la photo embarquée (rivage droit, mer en haut).
 * Même calcul que docs/maquettes/journee-3d/cote/ville.py (redresser) : les deux photos tombent au même endroit.
 */

internal const val NETTE_LARGEUR = 4096
internal const val NETTE_HAUTEUR = 1280
internal const val NETTE_ZOOM = 18
internal const val TUILE = 256

/** Le repère d'une photo (« cadre » des fichiers de villes) : cap du large, centre, recul du rivage tous les 10 m de -1000 à 1000. */
internal class Cadre(val cap: Double, val lat: Double, val lon: Double, val recul: DoubleArray) {
    val s = sin(cap * PI / 180)
    val c = cos(cap * PI / 180)
    val metresParDegre = 111320.0
    val metresParDegreEst = metresParDegre * cos(lat * PI / 180)

    fun reculEn(x: Double): Double {
        val p = ((x + 1000) / 10).coerceIn(0.0, recul.size - 1.0)
        val i = p.toInt().coerceAtMost(recul.size - 2)
        return recul[i] + (recul[i + 1] - recul[i]) * (p - i)
    }

    /** La place, dans la mosaïque mondiale des tuiles (pixels), du point ([colonne], [ligne]) de la photo nette. */
    inline fun place(colonne: Int, ligne: Int, largeur: Int, hauteur: Int, f: (Double, Double) -> Unit) {
        val x = 900 - 1800 * (colonne + 0.5) / largeur
        val z = 100 - 550 * (ligne + 0.5) / hauteur
        geo(x, z) { la, lo -> mercator(la, lo, f) }
    }

    /** Latitude et longitude du point (x le long de la côte, z vers le large) de la vue. */
    inline fun geo(x: Double, z: Double, f: (Double, Double) -> Unit) {
        val zz = z + reculEn(x)
        val est = -x * c + zz * s
        val nord = x * s + zz * c
        f(lat + nord / metresParDegre, lon + est / metresParDegreEst)
    }

    inline fun mercator(la: Double, lo: Double, f: (Double, Double) -> Unit) {
        val monde = TUILE * (1 shl NETTE_ZOOM).toDouble()
        f((lo + 180) / 360 * monde, (1 - asinh(tan(la * PI / 180)) / PI) / 2 * monde)
    }
}

/** La clé d'une tuile : colonne et ligne. */
internal fun cleTuile(x: Int, y: Int): Long = (x.toLong() shl 32) or y.toLong()

/** Les tuiles à télécharger pour ce cadre. */
internal fun tuilesDe(cadre: Cadre, largeur: Int = NETTE_LARGEUR, hauteur: Int = NETTE_HAUTEUR): List<Pair<Int, Int>> {
    val vues = LinkedHashSet<Long>()
    val pas = maxOf(1, largeur / 512)     // environ 3,5 m au sol
    var l = 0
    while (l < hauteur + pas) {
        var k = 0
        while (k < largeur + pas) {
            cadre.place(minOf(k, largeur - 1), minOf(l, hauteur - 1), largeur, hauteur) { gx, gy ->
                // Avec une marge : le lissage lit les voisins, et entre deux points sondés la photo avance de quelques pixels.
                for (dx in -8..8 step 16) for (dy in -8..8 step 16) vues += cleTuile(floor((gx + dx) / TUILE).toInt(), floor((gy + dy) / TUILE).toInt())
            }
            k += pas
        }
        l += pas
    }
    return vues.map { (it shr 32).toInt() to it.toInt() }
}

/**
 * La photo redressée, livrée par bandes verticales de [bande] colonnes (la mémoire du téléphone reste petite). [tuile] donne les
 * 256 × 256 pixels ARGB d'une tuile.
 */
internal fun redresse(
    cadre: Cadre, tuile: (Int, Int) -> IntArray, largeur: Int = NETTE_LARGEUR, hauteur: Int = NETTE_HAUTEUR, bande: Int = 256,
    pose: (colonne: Int, large: Int, pixels: IntArray) -> Unit,
) {
    var derniere = -1L
    var pixels = IntArray(0)
    fun lis(x: Int, y: Int): Int {
        val k = cleTuile(x / TUILE, y / TUILE)
        if (k != derniere) { pixels = tuile(x / TUILE, y / TUILE); derniere = k }
        return pixels[(y % TUILE) * TUILE + x % TUILE]
    }
    var debut = 0
    while (debut < largeur) {
        val large = minOf(bande, largeur - debut)
        val out = IntArray(large * hauteur)
        for (l in 0 until hauteur) for (k in 0 until large) {
            cadre.place(debut + k, l, largeur, hauteur) { gx, gy ->
                val px = gx - 0.5
                val py = gy - 0.5
                val x = px.toInt()
                val y = py.toInt()
                val fx = ((px - x) * 256).toInt()
                val fy = ((py - y) * 256).toInt()
                val a = lis(x, y); val b = lis(x + 1, y); val d = lis(x, y + 1); val e = lis(x + 1, y + 1)
                var argb = -0x1000000
                for (v in 0..16 step 8) {
                    val haut = ((a shr v) and 255) * (256 - fx) + ((b shr v) and 255) * fx
                    val bas = ((d shr v) and 255) * (256 - fx) + ((e shr v) and 255) * fx
                    argb = argb or (((haut * (256 - fy) + bas * fy) shr 16) shl v)
                }
                out[l * large + k] = argb
            }
        }
        pose(debut, large, out)
        debut += large
    }
}
