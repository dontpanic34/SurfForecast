package com.surfcast.surfforecast

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import android.annotation.SuppressLint
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

/** Relance la vidéo du lecteur Viewsurf, son coupé (l'autoplay muet est toujours permis). */
/**
 * Affichage Simple : la webcam du spot dans l'écran, sous le graphique (maquette `simple-onglets.html`).
 * Un toucher passe à la caméra suivante (« 1/2 › ») ; ⛶ ouvre le lecteur plein écran habituel. Le zoom à deux doigts
 * reste celui de toute l'appli, comme aujourd'hui.
 */
@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun InlineSpotCam(spotName: String, onFullscreen: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val prefs = remember(context) { SharedPreferencesStore(context) }
    val cams = remember(spotName) { SurfWebcamHelper.getCamerasForSpot(spotName, prefs).cameras }
    if (cams.isEmpty()) return
    var index by remember(spotName) { mutableIntStateOf(0) }
    val cam = cams[index.coerceIn(0, cams.lastIndex)]
    val camState = rememberUpdatedState(cam)
    val countState = rememberUpdatedState(cams.size)

    val webView = remember {
        WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            setBackgroundColor(android.graphics.Color.BLACK)
            val cookieManager = android.webkit.CookieManager.getInstance()
            cookieManager.setAcceptCookie(true)
            cookieManager.setAcceptThirdPartyCookies(this, true)
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                mediaPlaybackRequiresUserGesture = false
                cacheMode = WebSettings.LOAD_DEFAULT
                useWideViewPort = true
                loadWithOverviewMode = true
                displayZoomControls = false
                builtInZoomControls = false
                userAgentString = "Mozilla/5.0 (Linux; Android 13; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
            }
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(view: WebView?, request: android.webkit.WebResourceRequest?): android.webkit.WebResourceResponse? =
                    if (SurfWebcamHelper.isAdUrl(request?.url?.toString().orEmpty())) android.webkit.WebResourceResponse("text/plain", "UTF-8", null)
                    else super.shouldInterceptRequest(view, request)

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    val c = camState.value
                    view?.evaluateJavascript(if (c.isViewsurfPlayer) SurfWebcamHelper.VIEWSURF_START_JS else SurfWebcamHelper.CLEAN_FULLSCREEN_JS, null)
                }
            }
        }
    }
    // Le cadre qui découpe l'image : la webcam y zoome à deux doigts (de ×1 à ×4) et se déplace d'un doigt une fois zoomée,
    // sans toucher au zoom de l'appli. Un toucher : caméra suivante ; deux touchers : retour à ×1.
    val frame = remember {
        // Le cadre intercepte tous les touchers (sinon la page de la webcam les prendrait avant lui).
        object : android.widget.FrameLayout(context) {
            override fun onInterceptTouchEvent(ev: MotionEvent): Boolean = true
        }.apply {
            // Le zoom et le cadrage choisis sont gardés pour chaque caméra, d'une ouverture à l'autre.
            addOnLayoutChangeListener { _, l, t, rt, b, ol, ot, orr, ob ->
                if (rt - l != orr - ol || b - t != ob - ot) post { restoreCamZoom(webView, prefs, camState.value.pageUrl) }
            }
            clipChildren = true
            clipToOutline = true
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            addView(webView)
            fun clampPan() {
                val s = webView.scaleX
                val mx = width * (s - 1f) / 2f
                val my = height * (s - 1f) / 2f
                webView.translationX = webView.translationX.coerceIn(-mx, mx)
                webView.translationY = webView.translationY.coerceIn(-my, my)
            }
            val scaler = android.view.ScaleGestureDetector(context, object : android.view.ScaleGestureDetector.SimpleOnScaleGestureListener() {
                override fun onScale(d: android.view.ScaleGestureDetector): Boolean {
                    val s = (webView.scaleX * d.scaleFactor).coerceIn(1f, 4f)
                    webView.scaleX = s; webView.scaleY = s
                    clampPan()
                    return true
                }
            })
            val taps = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
                override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                    if (countState.value > 1) index = (index + 1) % countState.value
                    return true
                }
                override fun onDoubleTap(e: MotionEvent): Boolean {
                    webView.scaleX = 1f; webView.scaleY = 1f; webView.translationX = 0f; webView.translationY = 0f
                    saveCamZoom(webView, prefs, camState.value.pageUrl)
                    return true
                }
                override fun onScroll(e1: MotionEvent?, e2: MotionEvent, dx: Float, dy: Float): Boolean {
                    if (webView.scaleX <= 1f || e2.pointerCount > 1) return false
                    webView.translationX -= dx; webView.translationY -= dy
                    clampPan()
                    return true
                }
            })
            // Le cadre garde tous les gestes : la page de la webcam ne reçoit plus les touchers (elle n'en a pas besoin).
            setOnTouchListener { v, event ->
                v.parent?.requestDisallowInterceptTouchEvent(true)
                scaler.onTouchEvent(event); taps.onTouchEvent(event)
                val end = event.actionMasked == MotionEvent.ACTION_UP || event.actionMasked == MotionEvent.ACTION_CANCEL
                if (end && webView.scaleX > 1f) saveCamZoom(webView, prefs, camState.value.pageUrl)
                // Ramenée à ×1 en pinçant : on oublie aussi le zoom gardé.
                if (end && webView.scaleX <= 1f) prefs.putString(camZoomKey(camState.value.pageUrl), "")
                true
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            AppZoom.camRect = null
            webView.destroy()
        }
    }
    LaunchedEffect(cam.pageUrl) {
        restoreCamZoom(webView, prefs, cam.pageUrl)
        if (webView.url != cam.pageUrl) webView.loadUrl(cam.pageUrl)
    }

    Box(modifier = modifier.background(Color.Black)) {
        AndroidView(modifier = Modifier.fillMaxSize(), factory = {
            (frame.parent as? ViewGroup)?.removeView(frame)
            frame
        })
        val chip = Modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xB3081018)).padding(horizontal = 7.dp, vertical = 3.dp)
        // Point rouge : en direct. En bas au milieu, un trait par caméra ; « 1/3 » en haut à droite.
        Box(modifier = Modifier.align(Alignment.BottomStart).padding(12.dp).size(10.dp).clip(RoundedCornerShape(50)).background(Color(0xFFFF453A)))
        Text("⛶", fontSize = 17.sp, color = Color.White,
            modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp).clickable { onFullscreen() }.padding(6.dp))
        // Image figée : recharge la caméra affichée, sans toucher au zoom.
        Text("↻", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Color.White,
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 42.dp, bottom = 4.dp).clickable { webView.loadUrl(cam.pageUrl) }.padding(6.dp))
        if (cams.size > 1) {
            Row(modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 13.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (i in cams.indices) Box(modifier = Modifier.size(width = if (i == index) 17.dp else 7.dp, height = 7.dp).clip(RoundedCornerShape(50))
                    .background(if (i == index) Color.White else Color(0x80FFFFFF)))
            }
            Text("${index + 1}/${cams.size} ›", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF7CC7F0),
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).then(chip).clickable { index = (index + 1) % cams.size })
        }
    }
}

private fun camZoomKey(url: String) = "cam_zoom_$url"

/** Zoom, puis décalage en part de la largeur et de la hauteur : il reste juste si la webcam change de taille. */
private fun saveCamZoom(v: WebView, prefs: KeyValueStore, url: String) {
    val frame = v.parent as? android.view.View ?: return
    if (frame.width == 0 || frame.height == 0) return
    prefs.putString(camZoomKey(url), "${v.scaleX};${v.translationX / frame.width};${v.translationY / frame.height}")
}

private fun restoreCamZoom(v: WebView, prefs: KeyValueStore, url: String) {
    val frame = v.parent as? android.view.View
    val parts = prefs.getString(camZoomKey(url), "").orEmpty().split(";").mapNotNull { it.toFloatOrNull() }
    val scale = parts.getOrNull(0)?.coerceIn(1f, 4f) ?: 1f
    v.scaleX = scale; v.scaleY = scale
    v.translationX = (parts.getOrNull(1) ?: 0f) * (frame?.width ?: 0)
    v.translationY = (parts.getOrNull(2) ?: 0f) * (frame?.height ?: 0)
}
