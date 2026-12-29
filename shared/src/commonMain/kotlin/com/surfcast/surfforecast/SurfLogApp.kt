package com.surfcast.surfforecast

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.IntSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.surfcast.surfforecast.ui.theme.SurfForecastTheme

/** Ce que reçoit le lecteur webcam de l'hôte (Android) : spot, fermeture, changement de spot, réglages. */
class LiveCamContext(
    val spotName: String,
    val onClose: () -> Unit,
    val onSwitchSpot: (String) -> Unit,
    val showLiveOverlay: Boolean,
    val windUnit: String,
    val loadLiveConditions: suspend (String) -> LiveConditions?
)

/**
 * Racine de l'app partagée : équivalent de MainActivity.setContent côté Android
 * (même choix de thème clair/sombre/système, même MainScreen).
 */
@Composable
fun SurfLogApp(
    prefs: KeyValueStore,
    // Stockage du journal de bord, fourni par la plateforme.
    sessionLogStore: SessionLogStore? = null,
    onPinWidget: (() -> Unit)? = null,
    appVersion: String? = null,
    backup: SessionLogBackup? = null,
    install: AppInstall? = null,
    // Hôte (Android) : branchement du widget d'écran d'accueil sur chaque prévision chargée.
    onForecastLoaded: (SurfUiState.Success, SurfRepository.TidesBundle) -> Unit = { _, _ -> },
    // Hôte (Android) : lecteur webcam intégré (spot, fermeture, changement de spot) ; null = page web.
    liveCamOverlay: (@Composable (LiveCamContext) -> Unit)? = null,
    // Affichage Simple : la webcam du spot dans l'écran, sous le graphique (Android seulement pour l'instant).
    inlineCam: (@Composable (spotName: String, onFullscreen: () -> Unit, modifier: Modifier) -> Unit)? = null,
    // Hôte (Android) : bandeau « nouvelle version disponible ».
    updateBanner: (@Composable () -> Unit)? = null,
    // Hôte (Android) : « Ma position », photo, liens courts Maps et bouton retour de la vue satellite ; null = rien de tout cela.
    satellitePlatform: (@Composable () -> SatellitePlatform)? = null
) {
    val scope = rememberCoroutineScope()
    val controller = remember(prefs) {
        SurfController(scope = scope, prefs = prefs, onForecastLoaded = onForecastLoaded, sessionLogStore = sessionLogStore)
    }
    LaunchedEffect(controller) {
        AppForeground.events.collect { controller.onAppResumed() }
    }

    val useDarkTheme = when (controller.themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }

    SurfForecastTheme(useDarkTheme = useDarkTheme) {
        // Taille de l'affichage : on agrandit dp et sp ensemble (textes, étoiles, icônes), comme un vrai zoom.
        val base = LocalDensity.current
        val scale = displayScaleFor(controller.displaySize)
        CompositionLocalProvider(LocalDensity provides Density(base.density * scale, base.fontScale)) {
            // On charge les images du fond météo tout de suite, sans attendre que la semaine s'affiche.
            val skyImages = rememberSkyImages()
            CompositionLocalProvider(LocalSkyImages provides skyImages) {
                PinchZoomBox {
                    MainScreen(
                        viewModel = controller,
                        onPinWidget = onPinWidget,
                        appVersion = appVersion,
                        backup = backup,
                        install = install,
                        liveCamOverlay = liveCamOverlay,
                        inlineCam = inlineCam,
                        updateBanner = updateBanner,
                        satellitePlatform = satellitePlatform
                    )
                }
            }
        }
    }
}

/** Facteur de zoom de l'affichage : Normal, Grand, Très grand. */
fun displayScaleFor(size: String): Float = when (size) {
    "large" -> 1.18f
    "xlarge" -> 1.38f
    else -> 1f
}

val DISPLAY_SIZE_CHOICES = listOf("normal" to "Normal", "large" to "Grand", "xlarge" to "Très grand")

/**
 * Zoom « loupe » à deux doigts, où l'on veut : on pince pour agrandir l'écran, on le fait glisser à deux doigts pour
 * se déplacer, on repince pour revenir. Un seul doigt garde son rôle habituel (défiler, toucher), donc rien ne change
 * tant qu'on ne pince pas.
 */
@Composable
private fun PinchZoomBox(content: @Composable () -> Unit) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var size by remember { mutableStateOf(IntSize.Zero) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .onSizeChanged { size = it }
            .onGloballyPositioned { AppZoom.origin = it.positionInRoot() }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    // Sur la webcam intégrée, c'est l'image qui zoome, pas l'appli.
                    if (AppZoom.camRect?.contains(down.position + AppZoom.origin) == true) return@awaitEachGesture
                    // Sur la scène 3D, deux doigts montent ou descendent la caméra.
                    if (Scene3D.active && Scene3D.rect?.contains(down.position + AppZoom.origin) == true) return@awaitEachGesture
                    do {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        // Un bloc de la scène 3D est en cours de réglage : les deux doigts changent sa taille, pas l'appli.
                        if (Scene3D.editing == null && event.changes.count { it.pressed } >= 2) {
                            val zoom = event.calculateZoom()
                            val pan = event.calculatePan()
                            val centroid = event.calculateCentroid(useCurrent = false)
                            val newScale = (scale * zoom).coerceIn(1f, 4f)
                            val ratio = newScale / scale
                            val moved = centroid - (centroid - offset) * ratio + pan
                            offset = Offset(
                                moved.x.coerceIn(size.width * (1f - newScale), 0f),
                                moved.y.coerceIn(size.height * (1f - newScale), 0f)
                            )
                            scale = newScale
                            AppZoom.scale = newScale
                            event.changes.forEach { if (it.positionChanged()) it.consume() }
                        }
                    } while (event.changes.any { it.pressed })
                    if (scale < 1.05f) {
                        scale = 1f
                        AppZoom.scale = 1f
                        offset = Offset.Zero
                    }
                }
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offset.x
                    translationY = offset.y
                    transformOrigin = TransformOrigin(0f, 0f)
                }
        ) { content() }
    }
}
