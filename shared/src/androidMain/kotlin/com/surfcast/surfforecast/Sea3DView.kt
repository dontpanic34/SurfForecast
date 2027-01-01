package com.surfcast.surfforecast

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

/**
 * La mer et le ciel 3D (assets/mer3d.html et assets/villes, fabriqués par docs/maquettes/journee-3d/app.py). La page n'a aucun accès au
 * réseau : seule l'appli va chercher la photo nette de la plage ouverte (PhotoNette).
 * Une seule vue pour toute l'appli : revenir sur la page Jour ne recompile rien. Si la 3D plante ou ne démarre pas deux fois de
 * suite, l'encart passe au fond en images ; rechoisir « 3D » dans l'engrenage redonne sa chance.
 */
@SuppressLint("SetJavaScriptEnabled", "StaticFieldLeak")
private object Sea3DView {
    private const val TRIES = "s3d_tries"
    private val main = Handler(Looper.getMainLooper())
    private var view: WebView? = null
    private var ready = false
    private var loaded = false
    private var day: String? = null
    private var hour = -1
    private var skipped = false

    private class Bridge(val prefs: KeyValueStore, val app: Context) {
        /** La page vient de poser la photo embarquée d'une ville : sa version nette suit, si on peut l'avoir. */
        @JavascriptInterface fun ville(key: String, cadre: String) {
            PhotoNette.demande(app, key, cadre) { b64 ->
                main.post { run("nette('$key','data:image/jpeg;base64,$b64')") }
            }
        }

        @JavascriptInterface fun boueeEn(x: Float, y: Float) {
            main.post { Sea3DHost.buoyAt = if (x < 0f) null else androidx.compose.ui.geometry.Offset(x, y) }
        }

        @JavascriptInterface fun pret() { prefs.putInt(TRIES, 0) }
        @JavascriptInterface fun souci(message: String) {
            android.util.Log.w("Sea3D", message)
            main.post { drop() }
        }
    }

    fun drop() {
        val v = view ?: return
        view = null; loaded = false; ready = false; day = null; hour = -1
        Sea3DHost.buoyAt = null
        Sea3DHost.failed = true
        (v.parent as? ViewGroup)?.removeView(v)
        v.destroy()
    }

    fun obtain(context: Context): WebView? {
        view?.let { return it }
        val app = context.applicationContext
        val prefs = SharedPreferencesStore(app)
        val tries = prefs.getInt(TRIES, 0)
        // Deux démarrages ratés de suite : les images pour cette fois, et la 3D réessaie à la prochaine ouverture de l'appli.
        if (tries >= 2) { if (!skipped) { skipped = true; prefs.putInt(TRIES, 1) }; return null }
        if (skipped) return null
        // Remis à zéro quand la scène tourne : un démarrage qui tue l'appli reste compté.
        prefs.putInt(TRIES, tries + 1)
        val v = runCatching { WebView(app) }.getOrNull() ?: return null
        v.layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        v.setBackgroundColor(0xFF0D1A22.toInt())
        v.isVerticalScrollBarEnabled = false; v.isHorizontalScrollBarEnabled = false
        v.settings.javaScriptEnabled = true
        v.settings.domStorageEnabled = true
        v.settings.blockNetworkLoads = true
        v.settings.textZoom = 100
        v.addJavascriptInterface(Bridge(prefs, app), "App")
        v.webViewClient = object : WebViewClient() {
            override fun onPageFinished(w: WebView?, url: String?) { loaded = true; push(); run("bouee($buoyPeriod)") }
            // Sans cette réponse, Android ferme l'appli entière quand le moteur de la page tombe.
            override fun onRenderProcessGone(w: WebView?, detail: RenderProcessGoneDetail?): Boolean { if (w === view) drop(); return true }
        }
        view = v; loaded = false; day = null; hour = -1
        v.loadUrl("file:///android_asset/mer3d.html")
        return v
    }

    private var wantedDay: String? = null
    private var wantedHour = 12

    fun show(d: String, h: Int) { wantedDay = d; wantedHour = h; push() }

    private fun push() {
        val v = view ?: return
        if (!loaded) return
        val d = wantedDay ?: return
        if (d != day) {
            if (day == null) v.evaluateJavascript("zoom($zoom)", null)
            day = d; v.evaluateJavascript("maj($d)", null); hour = -1
        }
        if (wantedHour != hour) { hour = wantedHour; v.evaluateJavascript("heure($wantedHour)", null) }
    }

    /** Un ordre court pour la page (longer la côte, monter la caméra) ; sans effet tant qu'elle n'est pas prête. */
    fun run(js: String) { if (loaded) view?.evaluateJavascript(js, null) }
    private var buoyPeriod = -1.0
    fun buoy(p: Double) { buoyPeriod = p; run("bouee($p)") }
    private var zoom = 1f
    fun zoom(v: Float) { zoom = v; run("zoom($v)") }

    fun pause() { view?.onPause() }
    fun resume() { view?.onResume() }
    fun retry(context: Context) { skipped = false; SharedPreferencesStore(context.applicationContext).putInt(TRIES, 0) }
}

@Composable
fun Sea3D(day: String, hour: Int, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val web = androidx.compose.runtime.remember { Sea3DView.obtain(context) }
    if (web == null) {
        LaunchedEffect(Unit) { Sea3DHost.failed = true }
        return
    }
    DisposableEffect(owner) {
        Sea3DHost.pan = { Sea3DView.run("longe($it)") }
        Sea3DHost.fling = { Sea3DView.run("lance($it)") }
        Sea3DHost.zoom = { Sea3DView.zoom(it) }
        Sea3DHost.turn = { Sea3DView.run("tourne($it)") }
        Sea3DHost.buoy = { Sea3DView.buoy(it) }
        val o = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_STOP) Sea3DView.pause() else if (e == Lifecycle.Event.ON_START) Sea3DView.resume()
        }
        owner.lifecycle.addObserver(o)
        Sea3DView.resume()
        onDispose { owner.lifecycle.removeObserver(o); Sea3DView.pause() }
    }
    LaunchedEffect(day, hour) { Sea3DView.show(day, hour) }
    // Un cadre neuf à chaque passage : la vue, elle, est gardée. Les touchers sont pour l'encart, jamais pour la page.
    AndroidView(modifier = modifier, factory = { c ->
        object : android.widget.FrameLayout(c) {
            override fun dispatchTouchEvent(ev: android.view.MotionEvent?): Boolean = false
        }.apply {
            (web.parent as? ViewGroup)?.removeView(web)
            addView(web)
        }
    })
}

/** Rechoisir « 3D » dans l'engrenage : on oublie les échecs passés. */
fun retrySea3D(context: Context) = Sea3DView.retry(context)
