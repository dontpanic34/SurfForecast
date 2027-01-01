package com.surfcast.surfforecast

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/** Les caméras Viewsurf signalées en panne depuis l'ouverture de l'appli : GoSurf prend leur place. */
object CamHealth {
    var broken by mutableStateOf(emptySet<String>())
        private set

    fun report(url: String) { if (url !in broken) broken = broken + url }

    /** « Actualiser » : on leur redonne leur chance. */
    fun forget(cameras: List<SurfWebcamOption>) { broken = broken - cameras.map { it.pageUrl }.toSet() }
}

/** Ce que joue le lecteur : direct ou vidéo, en pause, place dans ce qui peut être revu, retard sur le direct (s). */
data class CamState(val live: Boolean, val paused: Boolean, val position: Float, val total: Float, val behind: Int) {
    val fraction: Float get() = if (total > 0f) (position / total).coerceIn(0f, 1f) else 0f

    /** Vrai quand on a reculé dans le direct : le bouton « Direct » y ramène. */
    val rewound: Boolean get() = live && (behind > 2 || paused)

    val label: String
        get() = if (live) { if (behind > 2) "−$behind s" else if (paused) "Pause" else "Direct" }
        else "${clock(position)} / ${clock(total)}"

    companion object {
        private fun clock(seconds: Float): String {
            val s = seconds.roundToInt().coerceAtLeast(0)
            return "${s / 60}:${(s % 60).toString().padStart(2, '0')}"
        }

        /** Réponse de `SurfCam.etat()` : `direct;pause;position;longueur;retard`. Vide : pas encore d'image. */
        fun parse(answer: String): CamState? {
            val p = answer.split(";")
            if (p.size != 5) return null
            return CamState(p[0] == "1", p[1] == "1", p[2].toFloatOrNull() ?: return null, p[3].toFloatOrNull() ?: return null, p[4].toIntOrNull() ?: return null)
        }

        /**
         * Commandes posées sur la vidéo de la page (Viewsurf, ou GoSurf en secours) : lecture, pause, recul.
         * On ne se déplace que dans ce que le lecteur garde déjà en mémoire : rien n'est enregistré ni téléchargé en plus.
         * Injecté avant chaque appel ; ne s'installe qu'une fois par page.
         */
        const val JS =
            "(function(){if(window.SurfCam)return;var L=0,pris=false,direct=null;" +
                "function v(){var x=document.querySelector('video');return x&&x.readyState>=2&&x.seekable.length?x:null}" +
                "function enDirect(x){if(direct===null){try{var c=playerOptions.collection,i=new URLSearchParams(location.search).get('i'),n=i?atob(i).split(':')[0]:''," +
                "m=c.filter(function(o){return o.id===n})[0]||c.filter(function(o){return o['default']})[0]||c[0];direct=m.type==='live'}catch(e){return x.duration===Infinity}}return direct}" +
                "function fin(x){return x.seekable.end(x.seekable.length-1)}" +
                "function debut(x){var d=x.seekable.start(0);if(!enDirect(x))return d;d=Math.max(d,fin(x)-118);" +
                "for(var i=0;i<x.buffered.length;i++)if(x.buffered.start(i)<d&&x.buffered.end(i)>=d)d=x.buffered.start(i);return d+1}" +
                "function bout(x){return enDirect(x)?Math.max(debut(x),fin(x)-(pris?L:Math.max(0,fin(x)-x.currentTime))):fin(x)}" +
                "function prends(x){if(!pris&&enDirect(x)){L=Math.max(3,Math.min(45,fin(x)-x.currentTime));pris=true}if(window.CamVagues)CamVagues.prends()}" +
                "function joue(x){var p=x.play();if(p&&p.catch)p.catch(function(){})}" +
                "function pose(x,t){x.currentTime=Math.max(debut(x),Math.min(enDirect(x)?fin(x)-L:fin(x)-.2,t))}" +
                "window.SurfCam={" +
                "etat:function(){var x=v();if(!x)return '';var d=debut(x),l=enDirect(x),b=bout(x);" +
                "return [l?1:0,x.paused?1:0,Math.max(0,x.currentTime-d).toFixed(1),Math.max(.1,b-d).toFixed(1),l&&pris?Math.max(0,Math.round(fin(x)-x.currentTime-L)):0].join(';')}," +
                "bascule:function(){var x=v();if(!x)return;prends(x);if(x.paused)joue(x);else x.pause()}," +
                "recule:function(s){var x=v();if(!x)return;prends(x);pose(x,x.currentTime-s)}," +
                "va:function(f){var x=v();if(!x)return;prends(x);var d=debut(x);pose(x,d+f*(bout(x)-d))}," +
                "direct:function(){var x=v();if(!x)return;if(pris)x.currentTime=fin(x)-L;pris=false;joue(x);if(window.CamVagues)CamVagues.rends()}" +
                "}})();"
    }
}

private fun filled(name: String, path: String) =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).addPath(addPathNodes(path), fill = SolidColor(Color.Black)).build()

private val Play by lazy { filled("lecture", "M7 4l13 8-13 8z") }
private val Pause by lazy { filled("pause", "M6 4h4v16H6zM14 4h4v16h-4z") }

/**
 * La barre de lecture de la webcam : pause, recul de 10 s, une ligne fine avec un point, et « Direct » quand on est revenu en
 * arrière. Pas de temps écrit à droite. [onUse] : la personne s'en sert (la barre cachée à la demande reste alors un peu plus).
 */
@Composable
fun CamPlayerBar(state: CamState?, onCommand: (String) -> Unit, modifier: Modifier = Modifier, onUse: () -> Unit = {}) {
    // Pendant qu'on fait glisser le point, il suit le doigt et non le lecteur.
    var drag by remember { mutableStateOf<Float?>(null) }
    val command by rememberUpdatedState(onCommand)
    val used by rememberUpdatedState(onUse)
    val blue = Color(0xFF7CC7F0)
    Row(
        modifier = modifier.fillMaxWidth().height(36.dp).background(Color(0xB3081018)).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val ready = state != null
        val ink = if (ready) Color.White else Color(0x66FFFFFF)
        Box(Modifier.size(36.dp).clip(RoundedCornerShape(50)).clickable(enabled = ready) { used(); command("bascule()") }, contentAlignment = Alignment.Center) {
            val paused = state?.paused == true
            Icon(if (paused) Play else Pause, contentDescription = if (paused) tr("Lecture") else tr("Pause"), tint = ink, modifier = Modifier.size(16.dp))
        }
        Text("−10 s", color = ink, fontSize = 12.5.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.clip(RoundedCornerShape(50)).clickable(enabled = ready) { used(); command("recule(10)") }.padding(horizontal = 6.dp, vertical = 8.dp))
        Canvas(
            Modifier.weight(1f).fillMaxHeight().padding(horizontal = 6.dp).pointerInput(ready) {
                if (!ready) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown()
                    fun go(x: Float) {
                        val f = (x / size.width).coerceIn(0f, 1f)
                        drag = f; used(); command("va($f)")
                    }
                    go(down.position.x)
                    while (true) {
                        val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        change.consume(); go(change.position.x)
                    }
                    drag = null
                }
            }
        ) {
            val y = size.height / 2
            val x = size.width * (drag ?: state?.fraction ?: 1f)
            drawLine(Color(0x59FFFFFF), Offset(0f, y), Offset(size.width, y), 2.dp.toPx(), StrokeCap.Round)
            drawLine(blue, Offset(0f, y), Offset(x, y), 2.dp.toPx(), StrokeCap.Round)
            drawCircle(if (ready) blue else Color(0x80FFFFFF), 5.dp.toPx(), Offset(x, y))
        }
        if (state?.rewound == true) Text(tr("Direct"), color = Color(0xFF06202E), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF8FD8FF)).clickable { used(); command("direct()") }.padding(horizontal = 10.dp, vertical = 5.dp))
    }
}
