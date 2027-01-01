package com.surfcast.surfforecast

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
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
import kotlin.math.abs

/**
 * Affichage Simple : la webcam du spot dans l'écran, sous le graphique (maquette `simple-onglets.html`).
 * On change de caméra par « 1/2 › » ou les points seulement : toucher l'image ne change rien. Sous l'image, la barre
 * de lecture (pause, recul) ; ⛶ ouvre le lecteur plein écran habituel.
 */
@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun InlineSpotCam(spotName: String, onFullscreen: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val prefs = remember(context) { SharedPreferencesStore(context) }
    val all = remember(spotName) { SurfWebcamHelper.getCamerasForSpot(spotName, prefs).cameras }
    var round by remember(spotName) { mutableIntStateOf(0) }
    CheckViewsurf(all, round)
    val cams = SurfWebcamHelper.visibleCameras(all, CamHealth.broken)
    if (cams.isEmpty()) return
    var index by remember(spotName) { mutableIntStateOf(0) }
    val cam = cams[index.coerceIn(0, cams.lastIndex)]
    val camState = rememberUpdatedState(cam)
    // Webcam qui tourne : « Vagues seulement » (`camvagues.js`), choix gardé pour chaque caméra.
    val rotating = CamWaves.cams[cam.pageUrl]
    var waves by remember(cam.pageUrl) { mutableStateOf(CamWaves.load(prefs.getString(camWavesKey(cam.pageUrl), ""))) }
    var panelOpen by remember(cam.pageUrl) { mutableStateOf(false) }
    var source by remember(cam.pageUrl) { mutableStateOf("") }
    var hint by remember(cam.pageUrl) { mutableStateOf(prefs.getString("cam_slide_seen", "").isNullOrEmpty()) }
    val sourceState = rememberUpdatedState<(String, String) -> Unit> { url, s -> if (url == cam.pageUrl) source = s }
    val slideState = rememberUpdatedState(rotating != null && waves.on)
    val slideDone = rememberUpdatedState { hint = false; prefs.putString("cam_slide_seen", "1") }
    var camStatus by remember(cam.pageUrl) { mutableStateOf(listOf("direct", "0", "")) }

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
                    if (c.isViewsurfPlayer) view?.evaluateJavascript(CamWaves.SOURCE_JS) { r ->
                        sourceState.value(c.pageUrl, CamWaves.source(r.orEmpty().trim('"'), java.time.LocalDate.now(java.time.ZoneId.of("Europe/Paris")).toString()))
                    }
                    if (view != null) CamWaves.cams[c.pageUrl]?.let { view.evaluateJavascript(camWavesJs(context, it), null) }
                }
            }
        }
    }
    // Le cadre qui découpe l'image : la webcam y zoome à deux doigts (de ×1 à ×4) et se déplace d'un doigt une fois zoomée,
    // sans toucher au zoom de l'appli. Deux touchers : retour à ×1.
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
            // Sens du geste en cours sur une webcam qui tourne : 0 pas encore connu, 1 horizontal, 2 vertical.
            var slide = 0
            val taps = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
                override fun onDoubleTap(e: MotionEvent): Boolean {
                    webView.scaleX = 1f; webView.scaleY = 1f; webView.translationX = 0f; webView.translationY = 0f
                    saveCamZoom(webView, prefs, camState.value.pageUrl)
                    return true
                }
                override fun onScroll(e1: MotionEvent?, e2: MotionEvent, dx: Float, dy: Float): Boolean {
                    if (slideState.value && e1 != null && width > 0) {
                        // « Vagues seulement » : à l'horizontale on se promène sur la plage, à la verticale on déplace l'image zoomée.
                        if (slide == 0 && e2.pointerCount == 1) slide = if (abs(e2.x - e1.x) > abs(e2.y - e1.y)) 1 else 2
                        if (slide == 1) {
                            if (e2.pointerCount == 1) webView.evaluateJavascript("window.CamVagues&&CamVagues.glisse(${(e2.x - e1.x) / width})", null)
                            return true
                        }
                    }
                    if (webView.scaleX <= 1f || e2.pointerCount > 1) return false
                    if (slide != 2) webView.translationX -= dx
                    webView.translationY -= dy
                    clampPan()
                    return true
                }
            })
            // Le cadre garde tous les gestes : la page de la webcam ne reçoit plus les touchers (elle n'en a pas besoin).
            setOnTouchListener { v, event ->
                v.parent?.requestDisallowInterceptTouchEvent(true)
                if (event.actionMasked == MotionEvent.ACTION_DOWN) slide = 0
                // Deux doigts : on pince, on ne se promène plus jusqu'à la fin du geste.
                if (event.actionMasked == MotionEvent.ACTION_POINTER_DOWN) { if (slide == 1) webView.evaluateJavascript("window.CamVagues&&CamVagues.lache()", null); slide = 3 }
                scaler.onTouchEvent(event); taps.onTouchEvent(event)
                val end = event.actionMasked == MotionEvent.ACTION_UP || event.actionMasked == MotionEvent.ACTION_CANCEL
                if (end && slide == 1) { webView.evaluateJavascript("window.CamVagues&&CamVagues.lache()", null); slideDone.value() }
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

    if (rotating != null && (waves.on || panelOpen)) LaunchedEffect(cam.pageUrl, waves, panelOpen) {
        while (true) {
            // Le zoom est relu à chaque fois : seule la partie visible de l'image compte.
            val w = frame.width.takeIf { it > 0 } ?: 1
            webView.evaluateJavascript(
                "(function(){if(!window.CamVagues)return '';CamVagues.regle(${waves.on},${waves.from},${waves.to},${webView.scaleX},${webView.translationX / w},$panelOpen);return CamVagues.etat();})()"
            ) { r ->
                val p = r.orEmpty().trim('"').split(";")
                if (p.size == 3) camStatus = p
            }
            kotlinx.coroutines.delay(700)
        }
    } else if (rotating != null) LaunchedEffect(cam.pageUrl, waves) {
        camStatus = listOf("direct", "0", "")
        webView.evaluateJavascript("window.CamVagues&&CamVagues.regle(false,0,1,1,0,false)", null)
    }

    val player by rememberCamState(webView, cam)
    Column(modifier = modifier) {
    Box(modifier = Modifier.weight(1f).fillMaxWidth().background(Color.Black).clipToBounds()) {
        // Panneau ouvert : l'image monte un peu, la mer reste visible au-dessus.
        AndroidView(modifier = Modifier.fillMaxSize().offset(y = if (panelOpen) (-30).dp else 0.dp), factory = {
            (frame.parent as? ViewGroup)?.removeView(frame)
            frame
        })
        val chip = Modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xB3081018)).padding(horizontal = 7.dp, vertical = 3.dp)
        // En haut à gauche : direct (point rouge), retard de ce qu'on regarde (point bleu), ou heure de la vidéo enregistrée (sans point).
        // Une pastille seulement là où elle se touche : la webcam qui tourne y ouvre ses réglages. Ailleurs, du texte simple.
        val delayed = waves.on && camStatus[0] in listOf("rejoue", "main", "cherche", "avance")
        val label = if (rotating != null && waves.on) CamWaves.label(camStatus[0], camStatus[1].toIntOrNull() ?: 0) else if (rotating != null) tr("Direct") else source
        if (label.isNotEmpty()) Row(
            modifier = Modifier.align(Alignment.TopStart).padding(8.dp).then(
                if (rotating != null) Modifier.clip(RoundedCornerShape(50)).background(Color(0xC7081018)).border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(50))
                    .clickable { panelOpen = !panelOpen }.padding(horizontal = 10.dp, vertical = 5.dp)
                else Modifier.padding(horizontal = 2.dp)
            ),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (delayed || rotating != null || label == tr("Direct"))
                Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(if (delayed) Color(0xFF7CC7F0) else Color(0xFFFF453A)))
            Text(label, maxLines = 1, style = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold,
                shadow = androidx.compose.ui.graphics.Shadow(Color.Black, androidx.compose.ui.geometry.Offset(0f, 1f), 5f)))
            if (rotating != null) ChevronTrait(SettingsIcons.ChevronDown, Color(0xCCFFFFFF), 14.dp)
        }
        // En haut à droite : la bouée la plus proche, puis le numéro de la caméra. La place de « Direct », à gauche, reste libre.
        val buoy = InlineCamHost.buoy?.let { buoyChip(it, kotlinx.datetime.Clock.System.now()) }
        Row(
            modifier = Modifier.align(Alignment.TopEnd).padding(start = 108.dp, top = 8.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (buoy != null && !panelOpen) Row(
                modifier = Modifier.weight(1f, fill = false).clip(RoundedCornerShape(50)).background(Color(0xC7081018))
                    .border(1.dp, Color(0x888FD8FF), RoundedCornerShape(50)).padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                val style = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(buoy.first, style = style, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                Text(buoy.second, style = style, maxLines = 1, softWrap = false)
            }
            if (cams.size > 1) Text("${index + 1}/${cams.size} ›", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF7CC7F0),
                modifier = chip.clickable { index = (index + 1) % cams.size })
        }
        if (rotating != null && waves.on && hint && !panelOpen && CamWaves.canSlide(camStatus[0], camStatus[2])) Text(tr("Glisse pour regarder la plage"), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White,
            modifier = Modifier.align(Alignment.Center).clip(RoundedCornerShape(50)).background(Color(0xC7081018)).padding(horizontal = 14.dp, vertical = 7.dp))
        if (rotating != null && panelOpen) {
            CamWavesPanel(rotating, waves, camStatus[2].toFloatOrNull(), Modifier.align(Alignment.BottomCenter),
                onChange = { waves = it }, onSave = { prefs.putString(camWavesKey(cam.pageUrl), waves.save()) }, onClose = { panelOpen = false })
            return@Box
        }
        CamButton(SettingsIcons.FullScreen, tr("Plein écran"), Modifier.align(Alignment.BottomEnd).padding(6.dp)) { onFullscreen() }
        // Image figée : recharge la caméra affichée, sans toucher au zoom.
        CamButton(SettingsIcons.Refresh, tr("Actualiser"), Modifier.align(Alignment.BottomEnd).padding(end = 44.dp, bottom = 6.dp)) {
            CamHealth.forget(all); round++; webView.loadUrl(cam.pageUrl)
        }
        if (cams.size > 1) {
            Row(modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 7.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (i in cams.indices) Box(modifier = Modifier.clickable { index = i }.padding(vertical = 6.dp).size(width = if (i == index) 17.dp else 7.dp, height = 7.dp)
                    .clip(RoundedCornerShape(50)).background(if (i == index) Color.White else Color(0x80FFFFFF)))
            }
        }
    }
    if (!panelOpen) CamPlayerBar(player, { webView.evaluateJavascript(CamState.JS + "SurfCam.$it", null) })
    }
}

/** Un bouton rond et sombre posé sur la webcam, avec une icône au trait. */
@Composable
private fun CamButton(icon: androidx.compose.ui.graphics.vector.ImageVector, description: String, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier.size(34.dp).clip(RoundedCornerShape(50)).background(Color(0xB80A0D12)).clickable(onClickLabel = description, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.material3.Icon(icon, contentDescription = description, tint = Color.White, modifier = Modifier.size(20.dp))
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

private fun camWavesKey(url: String) = "cam_waves_$url"

/** Le script et ses images repères, donnés au lecteur une fois la page chargée. */
private fun camWavesJs(context: android.content.Context, cam: RotatingCam): String {
    val script = context.assets.open("camvagues.js").use { it.readBytes().decodeToString() }
    val marks = android.util.Base64.encodeToString(context.assets.open(cam.marks).use { it.readBytes() }, android.util.Base64.NO_WRAP)
    return "$script\nCamVagues.charge('data:image/png;base64,$marks',${cam.positions},${cam.total});"
}

/** La plage entière, deux poignées pour la zone gardée, et le choix Direct ou Vagues seulement. */
@Composable
private fun CamWavesPanel(cam: RotatingCam, waves: CamWaves, seen: Float?, modifier: Modifier, onChange: (CamWaves) -> Unit, onSave: () -> Unit, onClose: () -> Unit) {
    val context = LocalContext.current
    val strip = remember(cam) { context.assets.open(cam.strip).use { android.graphics.BitmapFactory.decodeStream(it) }.asImageBitmap() }
    val now = rememberUpdatedState(waves)
    val blue = Color(0xFF7CC7F0)
    val shade = Color(0xB807121A)
    Column(modifier = modifier.fillMaxWidth().background(Brush.verticalGradient(0f to Color.Transparent, 0.3f to Color(0xE007121A)))
        .pointerInput(Unit) { detectDragGestures { _, _ -> } }.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 8.dp)) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth().height(38.dp)) {
            val w = maxWidth
            Image(strip, contentDescription = "Toute la plage", contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(6.dp)))
            if (waves.on) {
                Box(modifier = Modifier.width(w * waves.from).fillMaxHeight().background(shade))
                Box(modifier = Modifier.align(Alignment.CenterEnd).width(w * (1f - waves.to)).fillMaxHeight().background(shade))
            }
            Box(modifier = Modifier.offset(x = w * waves.from).width(w * (waves.to - waves.from)).fillMaxHeight()
                .border(2.dp, if (waves.on) blue else blue.copy(alpha = 0.45f), RoundedCornerShape(5.dp)))
            // Ce que la webcam montre en ce moment.
            if (seen != null) Box(modifier = Modifier.offset(x = w * seen.coerceIn(0f, 1f) - 1.dp).width(3.dp).fillMaxHeight().background(Color(0xFFFF453A)))
            for (left in listOf(true, false)) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.offset(x = w * (if (left) waves.from else waves.to) - 18.dp).width(36.dp).fillMaxHeight()
                    .pointerInput(left) {
                        detectDragGestures(onDragEnd = onSave, onDragCancel = onSave) { change, drag ->
                            change.consume()
                            val c = now.value.copy(on = true)
                            val dx = drag.x / w.toPx()
                            onChange(if (left) c.moveFrom(c.from + dx) else c.moveTo(c.to + dx))
                        }
                    }) {
                    Box(modifier = Modifier.width(9.dp).height(26.dp).clip(RoundedCornerShape(5.dp)).background(Color(0xFF07121A)).padding(1.5.dp).clip(RoundedCornerShape(4.dp)).background(blue))
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(top = 7.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val pick = { on: Boolean -> onChange(now.value.copy(on = on)) }
            CamPill("Direct", !waves.on) { pick(false) }
            CamPill("Vagues seulement", waves.on) { pick(true) }
            Spacer(modifier = Modifier.weight(1f))
            CamPill("OK", false) { onSave(); onClose() }
        }
    }
}

@Composable
private fun CamPill(text: String, on: Boolean, onClick: () -> Unit) {
    Text(text, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = if (on) Color(0xFF06202E) else Color.White,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(if (on) Color(0xFF8FD8FF) else Color(0x2EFFFFFF)).clickable { onClick() }.padding(horizontal = 11.dp, vertical = 5.dp))
}
