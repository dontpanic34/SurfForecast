package com.surfcast.surfforecast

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
private const val INLINE_AUTOPLAY_JS =
    "(function(){try{var v=document.querySelector('video');if(v){v.muted=true;v.setAttribute('playsinline','true');" +
        "var p=v.play();if(p&&p.catch)p.catch(function(){});}}catch(e){}})();"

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
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    val c = camState.value
                    view?.evaluateJavascript(if (c.isViewsurfPlayer) INLINE_AUTOPLAY_JS else SurfWebcamHelper.CLEAN_FULLSCREEN_JS, null)
                }
            }
            // Un toucher simple : caméra suivante. Le reste (deux doigts, glisser) n'est pas gardé ici.
            val taps = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
                override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                    if (countState.value > 1) index = (index + 1) % countState.value
                    return true
                }
            })
            setOnTouchListener { _, event -> taps.onTouchEvent(event); false }
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            (webView.parent as? ViewGroup)?.removeView(webView)
            webView.destroy()
        }
    }
    LaunchedEffect(cam.pageUrl) { if (webView.url != cam.pageUrl) webView.loadUrl(cam.pageUrl) }

    Box(modifier = modifier.background(Color.Black)) {
        AndroidView(modifier = Modifier.fillMaxSize(), factory = {
            (webView.parent as? ViewGroup)?.removeView(webView)
            webView
        })
        val chip = Modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xB3081018)).padding(horizontal = 7.dp, vertical = 3.dp)
        Text("● LIVE", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color.White,
            modifier = Modifier.align(Alignment.TopStart).padding(8.dp).clip(RoundedCornerShape(6.dp)).background(Color(0xFFE2433A)).padding(horizontal = 6.dp, vertical = 2.dp))
        Text("⛶", fontSize = 15.sp, color = Color.White,
            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).then(chip).clickable { onFullscreen() })
        Text(cam.camName, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1,
            modifier = Modifier.align(Alignment.BottomStart).padding(8.dp).then(chip))
        if (cams.size > 1) Text("${index + 1}/${cams.size} ›", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF7CC7F0),
            modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp).then(chip).clickable { index = (index + 1) % cams.size })
    }
}
