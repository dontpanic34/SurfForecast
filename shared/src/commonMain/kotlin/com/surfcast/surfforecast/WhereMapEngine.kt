package com.surfcast.surfforecast

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sinh

// Le dessin de la carte « Où surfer », sans rien d'Android ni de Compose : projection, couleurs, contours, zone touchée et
// place des étiquettes. Porté de la maquette validée (`docs/refonte-suite/europe/proto.html`). Toutes les mesures sont en dp.

/** Le centre de la carte en Web Mercator (0 à 1 sur le monde) et son zoom (256 dp pour le monde au zoom 0). */
internal data class SeaMapView(val x: Double, val y: Double, val z: Double) {
    val scale: Double get() = 256 * 2.0.pow(z)
    /** La vue x0,5 : tout l'Atlantique. */
    val ocean: Boolean get() = z < 3.6
    /** 0 Atlantique, 1 Europe, 2 façade, 3 secteur. */
    val level: Int get() = if (ocean) 0 else if (z < 5.3) 1 else if (z < 7.6) 2 else 3
}

internal fun mercatorLon(x: Double): Double = x * 360 - 180
internal fun mercatorLat(y: Double): Double = atan(sinh(PI * (1 - 2 * y))) * 180 / PI

/** La vue posée sur un écran de [w] x [h] dp. */
internal class MapFrameGeo(val view: SeaMapView, val w: Float, val h: Float) {
    private val s = view.scale
    fun px(mx: Double): Float = ((mx - view.x) * s + w / 2).toFloat()
    fun py(my: Double): Float = ((my - view.y) * s + h / 2).toFloat()
    fun mx(px: Float): Double = view.x + (px - w / 2) / s
    fun my(py: Float): Double = view.y + (py - h / 2) / s
    fun lat(py: Float): Double = mercatorLat(my(py))
    fun lon(px: Float): Double = mercatorLon(mx(px))
}

/** Ce que montre la carte : couleurs (paliers de la légende), lignes de contour et unité. */
internal enum class MapMode(
    val title: String, val unit: String, val kind: String, val variable: SeaVar,
    val stops: FloatArray, colors: String, val lines: IntArray
) {
    SWELL(
        "Houle", "m", "vagues", SeaVar.AMOUNT,
        floatArrayOf(0f, .3f, .6f, .9f, 1.2f, 1.5f, 1.8f, 2.1f, 2.4f, 2.7f, 3f, 4.6f, 6.1f, 7.6f, 9.1f, 10.7f, 12.2f, 13.7f),
        "181943 06209a 0184ff 1ae5e2 0df18e 00ff03 36c726 c8e61d f3eb0b fdc332 fd9d27 fc0d1b 97040b a83fff ff00ff 9c1baf 64166f 401047",
        intArrayOf(1, 2, 3, 4, 5, 6, 8, 10, 12)
    ),
    PERIOD(
        "Période", "s", "vagues", SeaVar.PERIOD,
        floatArrayOf(0f, 4f, 6f, 7f, 8f, 9f, 10f, 11f, 12f, 13f, 14f, 15f, 16f, 18f, 20f),
        "181943 06209a 0184ff 1ae5e2 0df18e 00ff03 36c726 c8e61d f3eb0b fdc332 fd9d27 fc0d1b 97040b a83fff ff00ff",
        intArrayOf(4, 6, 8, 10, 12, 14, 16, 18)
    ),
    WIND(
        "Vent", "km/h", "vent", SeaVar.AMOUNT,
        floatArrayOf(5f, 8f, 13f, 21f, 31f, 39f, 50f, 61f, 72f, 87f, 103f, 119f),
        "454545 489494 36dddd 2cd14b e4e417 eaac11 ed702a d32126 f600f5 9c1baf 64166f 320232",
        intArrayOf(21, 39, 61, 87)
    );

    val colors: IntArray = colors.split(' ').map { it.toInt(16) }.toIntArray()

    /** La couleur d'une valeur, fondue entre deux paliers (0xRRGGBB). */
    fun tone(v: Float): Int {
        var i = 0
        while (i < stops.size - 1 && v >= stops[i + 1]) i++
        if (i == stops.size - 1) return colors[i]
        val f = ((v - stops[i]) / (stops[i + 1] - stops[i])).coerceAtLeast(0f)
        fun c(shift: Int): Int {
            val a = colors[i] shr shift and 255
            val b = colors[i + 1] shr shift and 255
            return (a + (b - a) * f).roundToInt()
        }
        return (c(16) shl 16) or (c(8) shl 8) or c(0)
    }

    /** Le palier le plus proche d'une valeur, pour la légende. */
    fun nearestStop(v: Float): Int {
        var i = 0
        while (i < stops.size - 1 && v >= stops[i + 1]) i++
        return if (i < stops.size - 1 && (v - stops[i]) / (stops[i + 1] - stops[i]) >= .5f) i + 1 else i
    }
}

/** La mer et la terre, tirées des photos : [bits] vaut vrai en mer, sur [w] x [h] cases entre ces bords en Web Mercator. */
internal class SeaMask(val w: Int, val h: Int, private val bits: BooleanArray, val x0: Double, val x1: Double, val y0: Double, val y1: Double) {
    fun isSea(mx: Double, my: Double): Boolean {
        val i = floor((mx - x0) / (x1 - x0) * w).toInt()
        val j = floor((my - y0) / (y1 - y0) * h).toInt()
        return i in 0 until w && j in 0 until h && bits[j * w + i]
    }
}

internal class Box4(val l: Float, val t: Float, val r: Float, val b: Float) {
    fun hits(o: Box4) = l < o.r && r > o.l && t < o.b && b > o.t
}

/** Une ligne de contour : ses points (x, y à la suite), et où va son chiffre. */
internal class ContourLine(val value: Int, val points: FloatArray, val closed: Boolean, val short: Boolean) {
    val size: Int get() = points.size / 2
    var label: Box4? = null
}

/** Les valeurs de la carte affichée, tous les [STEP] dp (une case de marge autour), lissées, et leurs contours. */
internal class MapField(val geo: MapFrameGeo, val mode: MapMode, private val now: SeaNow, private val mask: SeaMask?) {
    val nx = ceil(geo.w / STEP).toInt() + 3
    val ny = ceil(geo.h / STEP).toInt() + 3
    val v = FloatArray(nx * ny)
    private val sea = ByteArray(nx * ny)

    // Pour suivre les lignes : un point par côté de case traversé, côté haut (2c) ou gauche (2c + 1) de la case c, et ses deux voisins au plus.
    private val px = FloatArray(2 * nx * ny)
    private val py = FloatArray(2 * nx * ny)
    private val a1 = IntArray(2 * nx * ny) { -1 }
    private val a2 = IntArray(2 * nx * ny) { -1 }
    private val seen = BooleanArray(2 * nx * ny)
    val lines: List<ContourLine>

    init {
        val lons = DoubleArray(nx) { geo.lon((it - 1) * STEP) }
        for (j in 0 until ny) {
            val lat = geo.lat((j - 1) * STEP)
            for (i in 0 until nx) v[j * nx + i] = now.read(mode.variable, lat, lons[i])
        }
        smooth()
        lines = mode.lines.flatMap { contour(it) }
    }

    fun isSea(x: Float, y: Float): Boolean = mask?.isSea(geo.mx(x), geo.my(y)) ?: false

    /** La mer sur une case de la grille, gardée en mémoire. */
    private fun cellSea(i: Int): Boolean {
        if (sea[i] == 0.toByte()) sea[i] = if (isSea((i % nx - 1) * STEP, (i / nx - 1) * STEP)) 1 else 2
        return sea[i] == 1.toByte()
    }

    private fun smooth() {
        repeat(3) {
            val o = v.copyOf()
            for (j in 1 until ny - 1) for (i in 1 until nx - 1) {
                val c = j * nx + i
                v[c] = (o[c] * 4 + 2 * (o[c - 1] + o[c + 1] + o[c - nx] + o[c + nx]) + o[c - nx - 1] + o[c - nx + 1] + o[c + nx - 1] + o[c + nx + 1]) / 16
            }
        }
    }

    /** La valeur lissée en un point de l'écran. */
    fun at(x: Float, y: Float): Float {
        val fx = (x / STEP + 1).coerceIn(0f, nx - 1.001f)
        val fy = (y / STEP + 1).coerceIn(0f, ny - 1.001f)
        val i = fx.toInt()
        val j = fy.toInt()
        val a = fx - i
        val c = j * nx + i
        val top = v[c] + (v[c + 1] - v[c]) * a
        val low = v[c + nx] + (v[c + nx + 1] - v[c + nx]) * a
        return top + (low - top) * (fy - j)
    }

    /** L'image des couleurs : une case tous les [COLOR_CELL] dp, en ARGB. Rien au sud de [south], où la prévision s'arrête. */
    fun colorImage(south: Double): MapImage {
        val w = ceil(geo.w / COLOR_CELL).toInt() + 1
        val h = ceil(geo.h / COLOR_CELL).toInt() + 1
        val argb = IntArray(w * h)
        for (y in 0 until h) {
            val clear = geo.lat((y + .5f) * COLOR_CELL) < south
            for (x in 0 until w) argb[y * w + x] =
                if (clear) 0 else (240 shl 24) or mode.tone(at((x + .5f) * COLOR_CELL, (y + .5f) * COLOR_CELL))
        }
        return MapImage(w, h, argb)
    }

    private fun contour(n: Int): List<ContourLine> {
        val used = ArrayList<Int>()
        fun link(a: Int, b: Int) {
            if (a1[a] < 0) { a1[a] = b; used.add(a) } else a2[a] = b
        }
        val cell = IntArray(4)
        for (j in 0 until ny - 1) for (i in 0 until nx - 1) {
            val c = j * nx + i
            val a = v[c]
            val b = v[c + 1]
            val d = v[c + nx + 1]
            val e = v[c + nx]
            if ((a < n) == (b < n) && (b < n) == (d < n) && (d < n) == (e < n)) continue
            val x = (i - 1) * STEP
            val y = (j - 1) * STEP
            var k = 0
            fun point(id: Int, X: Float, Y: Float) { px[id] = X; py[id] = Y; cell[k++] = id }
            if ((a < n) != (b < n)) point(2 * c, x + STEP * (n - a) / (b - a), y)
            if ((b < n) != (d < n)) point(2 * (c + 1) + 1, x + STEP, y + STEP * (n - b) / (d - b))
            if ((e < n) != (d < n)) point(2 * (c + nx), x + STEP * (n - e) / (d - e), y + STEP)
            if ((a < n) != (e < n)) point(2 * c + 1, x, y + STEP * (n - a) / (e - a))
            var m = 0
            while (m + 1 < k) { link(cell[m], cell[m + 1]); link(cell[m + 1], cell[m]); m += 2 }
        }
        val out = ArrayList<ContourLine>()
        fun follow(from: Int) {
            val closed = a2[from] >= 0
            val pts = ArrayList<Int>()
            var p = from
            while (p >= 0) {
                seen[p] = true
                pts.add(p)
                p = a1[p].takeIf { it >= 0 && !seen[it] } ?: a2[p].takeIf { it >= 0 && !seen[it] } ?: -1
            }
            cut(n, pts.map { px[it] to py[it] }, closed, out)
        }
        for (p in used) if (a2[p] < 0 && !seen[p]) follow(p)
        for (p in used) if (!seen[p]) follow(p)
        // Les tableaux servent à la ligne suivante.
        for (p in used) { a1[p] = -1; a2[p] = -1; seen[p] = false }
        return out
    }

    /** Une ligne qui traverse la terre est coupée à la côte : chaque morceau en mer a son chiffre. */
    private fun cut(n: Int, line: List<Pair<Float, Float>>, closed: Boolean, out: MutableList<ContourLine>) {
        fun keep(p: List<Pair<Float, Float>>, loop: Boolean, count: Int) =
            out.add(ContourLine(n, FloatArray(p.size * 2) { if (it % 2 == 0) p[it / 2].first else p[it / 2].second }, loop, count < 14))
        var pts = line
        var wet = pts.map { isSea(it.first, it.second) }
        if (wet.all { it }) { if (pts.size > 6) keep(pts, closed, pts.size); return }
        if (closed) {
            val k = wet.indexOf(false)
            pts = pts.drop(k) + pts.take(k + 1)
            wet = wet.drop(k) + wet.take(k) + false
        }
        var run = ArrayList<Pair<Float, Float>>()
        for (i in pts.indices) {
            if (wet[i]) run.add(pts[i])
            if (!wet[i] || i == pts.lastIndex) {
                if (run.size > 1) keep(if (wet[i]) run else run + pts[i], false, run.size)
                run = if (wet[i]) ArrayList() else arrayListOf(pts[i])
            }
        }
    }

    /** La zone entre deux lignes autour d'un point de mer : ses cases, et ses valeurs la plus basse et la plus haute. */
    fun zoneAt(x: Float, y: Float): MapZone {
        val inside = BooleanArray(nx * ny)
        val i0 = (x / STEP).roundToInt() + 1
        val j0 = (y / STEP).roundToInt() + 1
        if (i0 < 1 || j0 < 1 || i0 > nx - 2 || j0 > ny - 2) return MapZone(nx, ny, inside, 0f, 0f, true)
        val c = j0 * nx + i0
        val low = mode.lines.lastOrNull { it <= v[c] }?.toFloat() ?: -1f
        val high = mode.lines.firstOrNull { it > v[c] }?.toFloat() ?: 1e9f
        val queue = IntArray(nx * ny)
        var end = 1
        queue[0] = c
        inside[c] = true
        var mi = v[c]
        var ma = v[c]
        var k = 0
        while (k < end) {
            val i = queue[k++]
            mi = minOf(mi, v[i])
            ma = maxOf(ma, v[i])
            val cx = i % nx
            val cy = i / nx
            if (cx < 1 || cy < 1 || cx > nx - 2 || cy > ny - 2) continue
            for (q in intArrayOf(i - 1, i + 1, i - nx, i + nx)) if (!inside[q] && v[q] >= low && v[q] < high && cellSea(q)) {
                inside[q] = true
                queue[end++] = q
            }
        }
        // Le bord est la ligne quand la zone la touche, sinon la vraie valeur.
        val gap = if (high > 1e8f) low else high - low
        return MapZone(
            nx, ny, inside,
            if (low > 0 && mi - low < .12f * gap) low else mi,
            if (high < 1e8f && high - ma < .12f * (high - maxOf(0f, low))) high else ma, false
        )
    }

    /** Le voile sombre hors de la zone, en mer seulement. */
    fun veil(zone: MapZone): MapImage =
        MapImage(nx, ny, IntArray(nx * ny) { if (zone.cells[it] || !cellSea(it)) 0x0006141E else 0x8206141E.toInt() })

    fun touches(line: ContourLine, zone: MapZone): Boolean {
        for (k in 0 until line.size step 4) {
            val i = (floor(line.points[2 * k] / STEP).toInt() + 1).coerceIn(0, nx - 2)
            val j = (floor(line.points[2 * k + 1] / STEP).toInt() + 1).coerceIn(0, ny - 2)
            val c = j * nx + i
            if (zone.cells[c] || zone.cells[c + 1] || zone.cells[c + nx] || zone.cells[c + nx + 1]) return true
        }
        return false
    }

    /** Si le doigt est sur un chiffre : le côté le plus haut de sa ligne, donc la zone qu'il annonce. */
    fun highSide(x: Float, y: Float): Pair<Float, Float> {
        val line = lines.firstOrNull { l -> l.label?.let { abs((it.l + it.r) / 2 - x) < 22 && abs((it.t + it.b) / 2 - y) < 16 } == true } ?: return x to y
        val box = line.label!!
        var best = -1f
        var at = x to y
        for (j in -3..3) for (i in -3..3) {
            val qx = (box.l + box.r) / 2 + i * STEP
            val qy = (box.t + box.b) / 2 + j * STEP
            val w = at(qx, qy)
            if (w > best && isSea(qx, qy)) { best = w; at = qx to qy }
        }
        return at
    }

    companion object {
        const val STEP = 8f
        const val COLOR_CELL = 5f
    }
}

internal class MapZone(val nx: Int, val ny: Int, val cells: BooleanArray, val min: Float, val max: Float, val outside: Boolean)

internal class MapImage(val w: Int, val h: Int, val argb: IntArray) {
    /** L'image en PNG non compressé : le seul format que le web et Android lisent avec sa transparence sans code à part. */
    fun png(): ByteArray {
        val row = w * 4 + 1
        val raw = ByteArray(row * h)
        for (y in 0 until h) for (x in 0 until w) {
            val c = argb[y * w + x]
            val o = y * row + 1 + x * 4
            raw[o] = (c shr 16).toByte()
            raw[o + 1] = (c shr 8).toByte()
            raw[o + 2] = c.toByte()
            raw[o + 3] = (c ushr 24).toByte()
        }
        val blocks = (raw.size + 65534) / 65535
        val out = Bytes(raw.size + blocks * 5 + 6 + 57)
        out.put(byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A))
        out.chunk("IHDR", 13) { int(w); int(h); put(byteArrayOf(8, 6, 0, 0, 0)) }
        out.chunk("IDAT", raw.size + blocks * 5 + 6) {
            put(byteArrayOf(0x78, 0x01))
            var at = 0
            while (at < raw.size) {
                val n = minOf(65535, raw.size - at)
                put(byteArrayOf(if (at + n == raw.size) 1 else 0, n.toByte(), (n shr 8).toByte(), n.inv().toByte(), (n.inv() shr 8).toByte()))
                put(raw, at, n)
                at += n
            }
            var a = 1
            var b = 0
            for (x in raw) { a = (a + (x.toInt() and 255)) % 65521; b = (b + a) % 65521 }
            int((b shl 16) or a)
        }
        out.chunk("IEND", 0) {}
        return out.data
    }

    private class Bytes(size: Int) {
        val data = ByteArray(size)
        private var n = 0
        fun put(b: ByteArray, from: Int = 0, count: Int = b.size) { b.copyInto(data, n, from, from + count); n += count }
        fun int(v: Int) { for (s in intArrayOf(24, 16, 8, 0)) data[n++] = (v shr s).toByte() }
        inline fun chunk(name: String, length: Int, body: Bytes.() -> Unit) {
            int(length)
            val start = n
            put(name.encodeToByteArray())
            body()
            var crc = -1
            for (i in start until n) crc = CRC[(crc xor data[i].toInt()) and 255] xor (crc ushr 8)
            int(crc.inv())
        }
    }

    private companion object {
        val CRC = IntArray(256) { n -> var c = n; repeat(8) { c = if (c and 1 != 0) (c ushr 1) xor 0xEDB88320.toInt() else c ushr 1 }; c }
    }
}

/** Les places prises à l'écran : barres, points des spots, étiquettes déjà posées. Rien ne se recouvre ni ne sort de l'écran. */
internal class MapRoom(private val w: Float, taken: List<Box4>) {
    private val taken = taken.toMutableList()
    fun free(r: Box4) = r.l >= 3 && r.r <= w - 3 && taken.none { it.hits(r) }
    fun covers(x: Float, y: Float) = taken.any { x > it.l && x < it.r && y > it.t && y < it.b }
    fun near(x: Float, y: Float) = taken.any { x > it.l - 8 && x < it.r + 8 && y > it.t - 6 && y < it.b + 6 }
    fun take(r: Box4) { taken.add(r) }

    /** Essaie les côtés d'un point dans l'ordre de [sides] ; l'étiquette n'est posée que si elle tient entière. */
    fun place(px: Float, py: Float, lw: Float, lh: Float, sides: List<String>): Box4? {
        fun edge(x: Float) = maxOf(4f, minOf(w - 4 - lw, x))
        for (side in sides) {
            val (x, y) = when (side) {
                "g" -> px - 9 - lw to py - lh / 2
                "d" -> px + 9 to py - lh / 2
                "h" -> edge(px - lw / 2) to py - lh - 7
                "b" -> edge(px - lw / 2) to py + 7
                "hg" -> edge(px - lw + 10) to py - lh - 6
                "bg" -> edge(px - lw + 10) to py + 6
                "hd" -> edge(px - 10) to py - lh - 6
                "bd" -> edge(px - 10) to py + 6
                "hh" -> edge(px - lw / 2) to py - 2 * lh - 9
                else -> edge(px - lw / 2) to py + lh + 9
            }
            val r = Box4(x, y, x + lw, y + lh)
            if (free(r)) {
                take(Box4(r.l - 2, r.t - 2, r.r + 2, r.b + 2))
                return r
            }
        }
        return null
    }
}

/** Distance (en fraction du monde) d'un point à une ligne de points Web Mercator. */
internal fun distanceToLine(line: List<Pair<Double, Double>>, x: Double, y: Double): Double {
    var best = Double.MAX_VALUE
    for (i in 1 until line.size) {
        val (a, b) = line[i - 1]
        val u = line[i].first - a
        val v = line[i].second - b
        val len = u * u + v * v
        val k = if (len == 0.0) 0.0 else (((x - a) * u + (y - b) * v) / len).coerceIn(0.0, 1.0)
        best = minOf(best, hypot(x - a - u * k, y - b - v * k))
    }
    return best
}
