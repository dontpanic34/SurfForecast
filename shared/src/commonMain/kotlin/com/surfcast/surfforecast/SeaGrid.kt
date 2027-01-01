package com.surfcast.surfforecast

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * La houle ou le vent sur la mer, pour la carte « Où surfer » : un petit fichier commun, fabriqué quatre fois par jour par
 * `scripts/carte/carte.py` (le format y est décrit). Aucun téléphone ne demande cette grille point par point.
 */
internal class SeaGrid(
    /** « vagues » ou « vent ». */
    val kind: String,
    val model: String,
    /** Début de la première heure et moment de fabrication, en secondes. */
    val startS: Long,
    val stepHours: Int,
    val steps: Int,
    val madeS: Long,
    private val near: SeaLayer,
    private val wide: SeaLayer
) {
    /** Sud de la grille large : en dessous il n'y a pas de prévision. */
    val south: Double get() = wide.south

    /** La même grille, recalée pour commencer à [start] (exemple embarqué). */
    fun startingAt(start: Long) = SeaGrid(kind, model, start, stepHours, steps, start, near, wide)

    fun at(epochS: Double): SeaNow {
        val x = ((epochS - startS) / (stepHours * 3600.0)).coerceIn(0.0, steps - 1.001)
        val k = x.toInt()
        return SeaNow(near.at(k, (x - k).toFloat()), wide.at(k, (x - k).toFloat()))
    }

    companion object {
        /** Lit un fichier ; null s'il n'est pas au bon format. */
        fun parse(text: String): SeaGrid? = runCatching {
            val lines = text.lineSequence().map { it.trimEnd('\r') }.filter { it.isNotEmpty() }.toList()
            val head = lines[0].split(' ')
            require(head[0] == "surflog-carte" && head[1] == "1")
            val kind = head[2]
            val steps = head[6].toInt()
            val wave = kind == "vagues"
            val vars = if (wave) 3 else 2
            val layers = (0 until 2).map { g ->
                val h = lines[1 + g].split(' ')
                SeaLayer.decode(h, (0 until vars).map { lines[3 + g * vars + it] }, steps, wave)
            }
            SeaGrid(kind, head[3], head[4].toLong(), head[5].toInt(), steps, head[7].toLong(), layers[0], layers[1])
        }.getOrNull()
    }
}

/** Les quatre valeurs d'un point : taille (m) ou vent (km/h), direction où ça va (vers l'est, vers le nord) et période (s). */
internal enum class SeaVar { AMOUNT, EAST, NORTH, PERIOD }

/** Une grille régulière : [data] par variable, tous les points d'une heure à la suite, du sud-ouest au nord-est. */
internal class SeaLayer(
    val south: Double, private val west: Double, private val step: Double,
    private val nLat: Int, private val nLon: Int, private val data: List<FloatArray>
) {
    private val size = nLat * nLon

    fun at(k: Int, f: Float): SeaLayer = SeaLayer(south, west, step, nLat, nLon, data.map { d ->
        FloatArray(size) { i -> d[k * size + i] + (d[(k + 1) * size + i] - d[k * size + i]) * f }
    })

    /** Valeur en un point, à l'heure donnée par [at] ; courbe (Catmull-Rom) pour des zones aux bords ronds. */
    fun read(v: SeaVar, lat: Double, lon: Double): Float {
        val d = data[v.ordinal]
        val x = ((lon - west) / step).coerceIn(0.0, nLon - 1.001)
        val y = ((lat - south) / step).coerceIn(0.0, nLat - 1.001)
        val i = x.toInt()
        val j = y.toInt()
        val a = (x - i).toFloat()
        val i0 = if (i > 0) i - 1 else 0
        val i3 = if (i + 2 < nLon) i + 2 else nLon - 1
        fun row(r: Int): Float {
            val o = r.coerceIn(0, nLat - 1) * nLon
            return curve(d[o + i0], d[o + i], d[o + i + 1], d[o + i3], a)
        }
        return curve(row(j - 1), row(j), row(j + 1), row(j + 2), (y - j).toFloat())
    }

    companion object {
        private fun curve(a: Float, b: Float, c: Float, d: Float, f: Float): Float =
            b + 0.5f * f * (c - a + f * (2 * a - 5 * b + 4 * c - d + f * (3 * (b - c) + d - a)))

        fun decode(head: List<String>, rows: List<String>, steps: Int, wave: Boolean): SeaLayer {
            val nLat = head[4].toInt()
            val nLon = head[5].toInt()
            val mask = head[6]
            val n = nLat * nLon
            require(mask.length == n)
            val sea = (0 until n).filter { mask[it] == '1' }
            require(rows.all { it.length == sea.size * steps })
            val out = List(4) { FloatArray(n * steps) }
            sea.forEachIndexed { rank, i ->
                val codes = IntArray(rows.size)
                for (t in 0 until steps) {
                    for (v in rows.indices) codes[v] = (codes[v] + rows[v][rank * steps + t].code - 33 + 94) % 94
                    val amount = amountOf(codes[0], wave)
                    val to = (codes[1] * 4 + 180) * PI / 180
                    out[0][t * n + i] = amount
                    out[1][t * n + i] = sin(to).toFloat()
                    out[2][t * n + i] = cos(to).toFloat()
                    // Mer plate ou gelée : pas de période.
                    out[3][t * n + i] = if (wave && amount > 0.15f) codes[2] / 4f else 0f
                }
            }
            spread(out, mask, nLat, nLon, steps)
            return SeaLayer(head[1].toDouble(), head[2].toDouble(), head[3].toDouble(), nLat, nLon, out)
        }

        internal fun amountOf(code: Int, wave: Boolean): Float =
            if (wave) (if (code < 60) code * 0.1f else 6f + (code - 60) * 0.35f)
            else (if (code < 60) code.toFloat() else 60f + (code - 60) * 3f)

        /** Les points à terre prennent la moyenne de leurs voisins, de proche en proche, pour colorer jusqu'à la côte. */
        private fun spread(data: List<FloatArray>, mask: String, nLat: Int, nLon: Int, steps: Int) {
            val n = nLat * nLon
            val full = BooleanArray(n) { mask[it] == '1' }
            while (true) {
                val found = ArrayList<Pair<Int, IntArray>>()
                for (i in 0 until n) {
                    if (full[i]) continue
                    val x = i % nLon
                    val near = intArrayOf(if (x > 0) i - 1 else -1, if (x < nLon - 1) i + 1 else -1, i - nLon, i + nLon)
                        .filter { it in 0 until n && full[it] }
                    if (near.isNotEmpty()) found.add(i to near.toIntArray())
                }
                if (found.isEmpty()) return
                for ((i, near) in found) {
                    full[i] = true
                    for (d in data) for (t in 0 until steps) {
                        var sum = 0f
                        for (o in near) sum += d[t * n + o]
                        d[t * n + i] = sum / near.size
                    }
                }
            }
        }
    }
}

/** La grille à une heure donnée : fine près de l'Europe, large ailleurs, fondues l'une dans l'autre. */
internal class SeaNow(private val near: SeaLayer, private val wide: SeaLayer) {
    fun read(v: SeaVar, lat: Double, lon: Double): Float {
        val w = minOf((lon + 30) / 4, (8 - lon) / 4, (lat - 24) / 4, (60 - lat) / 4).coerceIn(0.0, 1.0).toFloat()
        var r = 0f
        if (w > 0f) r += w * near.read(v, lat, lon)
        if (w < 1f) r += (1 - w) * wide.read(v, lat, lon)
        return if (v == SeaVar.AMOUNT || v == SeaVar.PERIOD) maxOf(0f, r) else r
    }

    /** L'angle de la flèche à l'écran, en degrés (0 = vers la droite, sens des aiguilles d'une montre). */
    fun heading(lat: Double, lon: Double): Float =
        (atan2(-read(SeaVar.NORTH, lat, lon), read(SeaVar.EAST, lat, lon)) * 180 / PI).toFloat()
}
