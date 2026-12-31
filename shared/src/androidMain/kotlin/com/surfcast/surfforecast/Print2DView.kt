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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView

/**
 * La vue 2D en estampe (assets/estampe) : une image fixe par heure, sans animation ni accès au réseau. Une seule vue pour toute
 * l'appli. Si elle plante, l'encart revient à la 3D jusqu'à la prochaine ouverture.
 */
@SuppressLint("SetJavaScriptEnabled", "StaticFieldLeak")
private object Print2DView {
    private val main = Handler(Looper.getMainLooper())
    private var view: WebView? = null
    private var loaded = false
    private var wanted: String? = null
    private var shown: String? = null

    private object Bridge {
        @JavascriptInterface fun pret() {}
        @JavascriptInterface fun souci(message: String) {
            android.util.Log.w("Print2D", message)
            main.post { drop() }
        }
    }

    fun drop() {
        val v = view ?: return
        view = null; loaded = false; shown = null
        Print2DHost.failed = true
        (v.parent as? ViewGroup)?.removeView(v)
        v.destroy()
    }

    fun obtain(context: Context): WebView? {
        view?.let { return it }
        val v = runCatching { WebView(context.applicationContext) }.getOrNull() ?: return null
        v.layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        v.setBackgroundColor(0xFF0D1A22.toInt())
        v.isVerticalScrollBarEnabled = false; v.isHorizontalScrollBarEnabled = false
        v.settings.javaScriptEnabled = true
        v.settings.blockNetworkLoads = true
        v.settings.textZoom = 100
        v.addJavascriptInterface(Bridge, "App")
        v.webViewClient = object : WebViewClient() {
            override fun onPageFinished(w: WebView?, url: String?) { loaded = true; push() }
            // Sans cette réponse, Android ferme l'appli entière quand le moteur de la page tombe.
            override fun onRenderProcessGone(w: WebView?, detail: RenderProcessGoneDetail?): Boolean { if (w === view) drop(); return true }
        }
        view = v; loaded = false; shown = null
        v.loadUrl("file:///android_asset/estampe/index.html")
        return v
    }

    fun show(scene: String) { wanted = scene; push() }

    private fun push() {
        val v = view ?: return
        val s = wanted ?: return
        if (!loaded || s == shown) return
        shown = s
        v.evaluateJavascript("scene($s)", null)
    }

    fun pause() { view?.onPause() }
    fun resume() { view?.onResume() }
}

@Composable
fun Print2D(scene: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val web = remember { Print2DView.obtain(context) }
    if (web == null) {
        LaunchedEffect(Unit) { Print2DHost.failed = true }
        return
    }
    DisposableEffect(Unit) {
        Print2DView.resume()
        onDispose { Print2DView.pause() }
    }
    LaunchedEffect(scene) { Print2DView.show(scene) }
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
