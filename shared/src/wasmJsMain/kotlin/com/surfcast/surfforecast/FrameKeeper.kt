package com.surfcast.surfforecast

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Appelle [onTouch] au début et à la fin de chaque toucher, y compris sur les fenêtres posées par-dessus l'écran. */
@JsFun("""(onTouch) => {
    window.addEventListener('touchstart', () => onTouch(), { capture: true, passive: true });
    window.addEventListener('touchend', () => onTouch(), { capture: true, passive: true });
}""")
private external fun watchTouches(onTouch: () -> Unit)

@JsFun("() => performance.now()")
private external fun nowMs(): Double

/**
 * Safari (iPhone) : après un toucher qui ferme une fenêtre (choix du spot, questionnaire), Compose cessait de demander de
 * nouvelles images : les fondus et l'écran de chargement restaient figés en route jusqu'au toucher suivant (reproduit avec le
 * moteur de Safari le 4 décembre 2026 ; Chrome et la souris ne sont pas touchés). Pendant 4 s après chaque toucher, et 1,5 s
 * après chaque changement d'état de l'appli (prévisions arrivées, animation en cours), on redemande une image toutes les 16 ms :
 * les animations et l'arrivée des prévisions s'affichent sans attendre un autre doigt.
 *
 * Au repos, rien ne tourne : la boucle démarre à un toucher ou à un changement d'état, et s'arrête d'elle-même. Elle tourne hors
 * de Compose (minuterie du navigateur) : une attente dans Compose suffirait à lui faire dessiner une image à chaque réveil.
 */
@Composable
fun KeepFramesAfterTouch(content: @Composable () -> Unit) {
    val tick = remember { mutableIntStateOf(0) }
    DisposableEffect(Unit) {
        val scope = MainScope()
        var touchedAt = -1e9
        var changedAt = -1e9
        var loop: Job? = null
        fun active() = nowMs() - touchedAt < 4000 || nowMs() - changedAt < 1500
        fun start() {
            if (loop?.isActive == true) return
            loop = scope.launch {
                while (active()) {
                    // Écriture hors de toute image : Compose voit le dessin du fond à refaire et en demande une.
                    Snapshot.withMutableSnapshot { tick.intValue++ }
                    delay(16)
                }
            }
        }
        // Tout changement d'état, sauf notre propre compteur.
        val observer = Snapshot.registerApplyObserver { changed, _ ->
            if (changed.any { it !== tick }) { changedAt = nowMs(); start() }
        }
        watchTouches { touchedAt = nowMs(); start() }
        onDispose {
            scope.cancel()
            observer.dispose()
        }
    }

    Box(modifier = Modifier.fillMaxSize().drawBehind { tick.intValue }) {
        content()
    }
}
