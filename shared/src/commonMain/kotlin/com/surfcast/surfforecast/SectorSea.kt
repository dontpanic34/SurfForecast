package com.surfcast.surfforecast

import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import com.surfcast.surfforecast.resources.Res

/*
 * La mer unie peinte par-dessus les photos IGN : leurs raccords se voient au large. Des contours du large à 60, 80… 260 m du
 * trait de côte IGN, calculés une fois pour toutes par `scripts/carte/contours_mer.py` (digues comprises) et peints l'un sur
 * l'autre pour un fondu. L'écume, les digues et la plage restent en photo.
 */

/** Repère des tracés : les coordonnées du monde, recentrées et agrandies pour garder leur précision en virgule flottante. */
internal const val SEA_X0 = 0.49
internal const val SEA_Y0 = 0.36
internal const val SEA_SCALE = 1e6

/** Finesse des coordonnées du fichier : le monde entier sur 2^24. */
private const val SEA_UNITS = (1 shl 24).toDouble()

/**
 * Lit `mer.bin` : nombre de niveaux ; pour chacun, nombre de contours ; pour chacun, nombre de points puis les écarts d'un point
 * au suivant (x, y). Des entiers à longueur variable, signés en zigzag. Rend niveaux → contours → [x0, y0, x1, y1…] de 0 à 1.
 */
internal fun decodeSea(bytes: ByteArray): List<List<DoubleArray>> {
    var at = 0
    fun unsigned(): Int {
        var v = 0
        var shift = 0
        while (true) {
            val b = bytes[at++].toInt()
            v = v or ((b and 0x7F) shl shift)
            if (b >= 0) return v
            shift += 7
        }
    }
    fun signed(): Int = unsigned().let { (it ushr 1) xor -(it and 1) }
    return List(unsigned()) {
        List(unsigned()) {
            val ring = DoubleArray(unsigned() * 2)
            var x = 0
            var y = 0
            for (i in ring.indices step 2) {
                x += signed()
                y += signed()
                ring[i] = x / SEA_UNITS
                ring[i + 1] = y / SEA_UNITS
            }
            ring
        }
    }
}

private var loaded: List<Path>? = null

/** Un tracé par niveau, du plus près de la côte au plus au large ; lu une fois. */
internal suspend fun seaPaths(): List<Path> = loaded ?: decodeSea(Res.readBytes("files/carte/mer.bin")).map { rings ->
    Path().apply {
        fillType = PathFillType.EvenOdd
        for (ring in rings) {
            for (i in ring.indices step 2) {
                val x = ((ring[i] - SEA_X0) * SEA_SCALE).toFloat()
                val y = ((ring[i + 1] - SEA_Y0) * SEA_SCALE).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
    }
}.also { loaded = it }
