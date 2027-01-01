package com.surfcast.surfforecast

import android.webkit.WebView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/** Temps laissé au lecteur Viewsurf pour montrer une image avant de le tenir pour perdu. */
private const val NO_PICTURE_MS = 25_000L

/** Lit le lecteur deux fois par seconde pour la barre ; un lecteur Viewsurf resté sans image est signalé en panne. */
@Composable
fun rememberCamState(webView: WebView, camera: SurfWebcamOption?): State<CamState?> =
    produceState<CamState?>(initialValue = null, camera?.pageUrl) {
        value = null
        if (camera == null) return@produceState
        var blind = 0L
        while (true) {
            if (webView.url == camera.pageUrl) {
                webView.evaluateJavascript(CamState.JS + "SurfCam.etat()") { r -> value = CamState.parse(r.orEmpty().trim('"')) }
            }
            delay(500)
            // Seulement avant la première image : ensuite, une coupure passagère ne change pas de source.
            if (value != null) blind = -1L
            else if (blind >= 0L) {
                blind += 500
                if (blind >= NO_PICTURE_MS && camera.isViewsurfPlayer) CamHealth.report(camera.pageUrl)
            }
        }
    }

/** Relit la page de chaque lecteur Viewsurf du spot : disparue, en maintenance ou périmée, GoSurf prend la place. */
@Composable
fun CheckViewsurf(cameras: List<SurfWebcamOption>, round: Int) {
    LaunchedEffect(cameras, round) {
        for ((page, views) in cameras.filter { it.isViewsurfPlayer }.groupBy { it.pageUrl.substringBefore("?") }) {
            // null : pas de réponse (téléphone hors ligne…), on ne conclut rien.
            val answer = withContext(Dispatchers.IO) {
                runCatching {
                    val conn = URL(page).openConnection() as HttpURLConnection
                    conn.connectTimeout = 8000
                    conn.readTimeout = 8000
                    conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 13; Mobile)")
                    val code = conn.responseCode
                    if (code == 200) code to conn.inputStream.bufferedReader().use { it.readText() } else code to ""
                }.getOrNull()
            } ?: continue
            val (code, html) = answer
            val now = System.currentTimeMillis() / 60_000
            for (view in views) {
                if (code == 404 || code == 410 || (code == 200 && SurfWebcamHelper.isViewsurfBroken(html, view.pageUrl, now))) CamHealth.report(view.pageUrl)
            }
        }
    }
}
