package com.surfcast.surfforecast

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Callable
import java.util.concurrent.Executors

/**
 * La photo nette de la plage ouverte : tuiles de l'IGN (© IGN) téléchargées par l'appli (la page 3D reste sans réseau), redressées
 * sur le téléphone, gardées en cache (60 Mo, les plus anciennes effacées). Un téléchargement par spot. Tout échec (réseau, mémoire,
 * stockage) laisse simplement la photo embarquée.
 */
internal object PhotoNette {
    private const val DOSSIER = "photos_nettes"
    private const val LIMITE = 60L * 1024 * 1024
    private val travail = Executors.newSingleThreadExecutor()

    /** La ville affichée : un téléchargement commencé pour une autre est abandonné. */
    @Volatile private var voulue = ""

    fun demande(context: Context, ville: String, cadre: String, livre: (String) -> Unit) {
        if (!ville.matches(Regex("[a-z_]+"))) return
        voulue = ville
        val cache = File(context.applicationContext.cacheDir, DOSSIER)
        travail.execute {
            try {
                if (voulue != ville) return@execute
                val fichier = File(cache, "$ville-${cadre.hashCode().toUInt().toString(16)}.jpg")
                if (!fichier.isFile) {
                    // Qui feuillette les spots ne télécharge rien.
                    Thread.sleep(1200)
                    if (voulue != ville) return@execute
                    fabrique(ville, lis(cadre), fichier)
                }
                if (!fichier.isFile || voulue != ville) return@execute
                fichier.setLastModified(System.currentTimeMillis())
                livre(Base64.encodeToString(fichier.readBytes(), Base64.NO_WRAP))
                menage(cache)
            } catch (e: Throwable) {
                android.util.Log.w("Sea3D", "photo nette de $ville : $e")
            }
        }
    }

    private fun lis(json: String): Cadre {
        val o = JSONObject(json)
        val c = o.getJSONArray("c")
        require(c.length() > 1)
        return Cadre(o.getDouble("f"), o.getDouble("la"), o.getDouble("lo"), DoubleArray(c.length()) { c.getDouble(it) })
    }

    private fun tuile(x: Int, y: Int): ByteArray {
        val u = "https://data.geopf.fr/wmts?SERVICE=WMTS&REQUEST=GetTile&VERSION=1.0.0&LAYER=ORTHOIMAGERY.ORTHOPHOTOS" +
            "&STYLE=normal&TILEMATRIXSET=PM&TILEMATRIX=$NETTE_ZOOM&TILEROW=$y&TILECOL=$x&FORMAT=image/jpeg"
        var essai = 0
        while (true) {
            val conn = URL(u).openConnection() as HttpURLConnection
            try {
                conn.connectTimeout = 10_000
                conn.readTimeout = 15_000
                conn.setRequestProperty("User-Agent", "SurfLog")
                check(conn.responseCode == 200) { "réponse ${conn.responseCode}" }
                return conn.inputStream.use { it.readBytes() }
            } catch (e: Exception) {
                if (++essai == 3) throw e
                Thread.sleep(700L * essai)
            } finally {
                conn.disconnect()
            }
        }
    }

    private fun fabrique(ville: String, cadre: Cadre, fichier: File) {
        val pool = Executors.newFixedThreadPool(6)
        val recues = try {
            val demandes = tuilesDe(cadre).map { (x, y) ->
                cleTuile(x, y) to pool.submit(Callable { if (voulue == ville) tuile(x, y) else null })
            }
            demandes.associate { (k, f) -> k to (f.get() ?: return) }
        } finally {
            pool.shutdownNow()
        }
        // Les tuiles décodées restent peu nombreuses en mémoire.
        val ouvertes = object : LinkedHashMap<Long, IntArray>(64, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Long, IntArray>?) = size > 48
        }
        val image = Bitmap.createBitmap(NETTE_LARGEUR, NETTE_HAUTEUR, Bitmap.Config.ARGB_8888)
        try {
            redresse(cadre, { x, y ->
                ouvertes.getOrPut(cleTuile(x, y)) {
                    val octets = recues.getValue(cleTuile(x, y))
                    val b = checkNotNull(BitmapFactory.decodeByteArray(octets, 0, octets.size))
                    check(b.width == TUILE && b.height == TUILE)
                    IntArray(TUILE * TUILE).also { b.getPixels(it, 0, TUILE, 0, 0, TUILE, TUILE); b.recycle() }
                }
            }) { colonne, large, pixels -> image.setPixels(pixels, 0, large, colonne, 0, large, NETTE_HAUTEUR) }
            // Écrit à côté puis renommé : jamais de fichier à moitié fait dans le cache.
            fichier.parentFile?.mkdirs()
            val brouillon = File(fichier.path + ".tmp")
            val ecrit = brouillon.outputStream().use { image.compress(Bitmap.CompressFormat.JPEG, 85, it) }
            if (!ecrit || !brouillon.renameTo(fichier)) brouillon.delete()
        } finally {
            image.recycle()
        }
    }

    private fun menage(cache: File) {
        var total = 0L
        cache.listFiles().orEmpty().sortedByDescending { it.lastModified() }.forEach {
            total += it.length()
            if (total > LIMITE || it.name.endsWith(".tmp")) it.delete()
        }
    }
}
