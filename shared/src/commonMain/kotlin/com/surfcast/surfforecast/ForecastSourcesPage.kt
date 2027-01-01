package com.surfcast.surfforecast

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.text.font.FontWeight
import kotlin.math.roundToInt
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Réglage des sources de prévision (maquette `modeles-prevision` et `reglages-pro`) : Auto, ou un modèle par donnée
 * et par échéance, avec sous chaque choix une fiche du modèle (finesse, portée, ce qu'il fait de mieux).
 * En manuel, « Vent et météo » règle le même modèle pour le vent et pour le ciel, la température et la pluie.
 */
@Composable
fun ForecastSourcesPage(
    autoModels: Boolean,
    onAutoChanged: (Boolean) -> Unit,
    shortWave: String, onShortWave: (String) -> Unit,
    longWave: String, onLongWave: (String) -> Unit,
    shortWind: String, onShortWind: (String) -> Unit,
    longWind: String, onLongWind: (String) -> Unit,
    preview: ModelPreview? = null,
    onNeedPreview: () -> Unit = {},
    site: ForecastSite? = null
) {
    // Les annonces de chaque modèle se chargent à l'ouverture de la page, pour les montrer sous chaque choix.
    LaunchedEffect(autoModels) { onNeedPreview() }
    var terme by remember { mutableStateOf(0) }
    var detail by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PuceRefonte(tr("Surflog (conseillé)"), autoModels, Modifier.weight(1f)) { onAutoChanged(true) }
            PuceRefonte(tr("Choisir moi-même"), !autoModels, Modifier.weight(1f)) { onAutoChanged(false) }
        }
        if (autoModels) {
            if (site != null) Note("Le réglage « Modèle » est sur ${site.label} : ses modèles passent devant ceux de Surflog, qui termine la semaine quand ils s'arrêtent.")
            Note("Avec Surflog, l'appli compare plusieurs modèles pour toi et affiche une seule valeur. Rien à régler.")
            Text("Ce que fait Surflog", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Refonte.grise(), modifier = Modifier.padding(start = 6.dp))
            CarteRefonte {
                CE_QUE_FAIT_SURFLOG.forEachIndexed { n, s ->
                    if (n > 0) SeparateurCarte()
                    LigneSource(s)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().clickable { detail = !detail }.defaultMinSize(minHeight = 40.dp).padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SettingsIcon(SettingsIcons.Info, Refonte.accent(), 20.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text("Les modèles viennent d'Open-Meteo", fontSize = 13.5.sp, color = Refonte.grise())
                    if (detail) Text(REPLI_MODELES, fontSize = 12.5.sp, lineHeight = 17.sp, color = Refonte.grise())
                }
            }
        } else {
            Note("Un modèle par donnée et par échéance. Touche un modèle : sa fiche s'affiche dessous.")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PuceRefonte(tr("Aujourd'hui, demain"), terme == 0, Modifier.weight(1f)) { terme = 0 }
                PuceRefonte(tr("J+2 à J+7"), terme == 1, Modifier.weight(1f)) { terme = 1 }
            }
            if (terme == 0) TermSection(shortWave, onShortWave, shortWind, onShortWind, preview, day = 1)
            else TermSection(longWave, onLongWave, longWind, onLongWind, preview, day = 3)
            Note("Les modèles viennent d'Open-Meteo")
            Note(REPLI_MODELES)
        }
    }
}

private const val REPLI_MODELES = "Un modèle qui ne couvre pas une heure est remplacé par le suivant : AROME s'arrête vers 2 jours, ARPEGE vers 4."

private class Source(val icone: ImageVector, val titre: String, val resume: String, val texte: String)

/** Les six lignes de « Ce que fait Surflog » : un résumé, le texte entier au toucher. Chaque phrase suit [SurfRepository]. */
private val CE_QUE_FAIT_SURFLOG by lazy {
    listOf(
        Source(SettingsIcons.Wave, "Houle", "3 modèles de vagues",
            "Consensus de MF-WAM, ECMWF Wave et GFS Wave : la hauteur et la période viennent du même calcul. Les modèles fins pèsent plus aujourd'hui et demain, GFS Wave s'y ajoute ensuite pour une petite part. En Bretagne, MF-WAM seul jusqu'à J+3."),
        Source(SettingsIcons.Wave, "Au bord", "WAVEWATCH III côtier, ± 20 %",
            "La taille des séries devant la plage, spot par spot, apprise sur le modèle côtier WAVEWATCH III de Météo-France et du Shom. Une estimation : compter à peu près 20 % d'écart. Les notes restent calculées sur la houle du large."),
        Source(SettingsIcons.Wind, "Vent", "Ressenti, rafales comprises",
            "Médiane de cinq modèles (ECMWF, GFS, AROME HD, AROME, ARPEGE), ressenti (rafales comprises), jusqu'à J+7."),
        Source(SettingsIcons.Cloud, "Ciel, température, pluie", "Nuages ECMWF, le reste Météo-France",
            "Les nuages viennent d'ECMWF. La température et la pluie, de Météo-France : AROME aujourd'hui et demain, puis ARPEGE jusqu'à environ 4 jours, puis ECMWF."),
        Source(SettingsIcons.Layers, "Houle secondaire", "Dès 0,2 m et 7 s", "Affichée dès 0,2 m et 7 s, et ajoutée à l'énergie de la note."),
        Source(SettingsIcons.Tune, "AROME HD", "Compte dans le vent, aujourd'hui et demain",
            "La version la plus fine d'AROME. Son vent entre dans la médiane aujourd'hui et demain.")
    )
}

@Composable
private fun LigneSource(source: Source) {
    var ouvert by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth().clickable { ouvert = !ouvert }.defaultMinSize(minHeight = 50.dp).padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIcon(source.icone, Refonte.texte(), 24.dp)
        Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(source.titre, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Refonte.texte())
            Text(if (ouvert) source.texte else source.resume, fontSize = 13.sp, lineHeight = 17.sp, color = Refonte.grise())
        }
        SettingsIcon(if (ouvert) SettingsIcons.ChevronUp else SettingsIcons.ChevronDown, Refonte.grise(), 18.dp)
    }
}

@Composable
private fun Note(texte: String) {
    Text(texte, fontSize = 13.5.sp, lineHeight = 18.sp, color = Refonte.grise(), modifier = Modifier.padding(horizontal = 6.dp))
}

@Composable
private fun TermSection(wave: String, onWave: (String) -> Unit, wind: String, onWind: (String) -> Unit, preview: ModelPreview?, day: Int) {
    ChoixModele("Houle", listOf("MF-WAM" to "MF-WAM", "ECMWF Wave" to "ECMWF", "GFS Wave" to "GFS"), wave, onWave) {
        ModelCard(wave, preview, day, isWave = true)
    }
    ChoixModele("Vent et météo", listOf("AROME" to "AROME", "ARPEGE" to "ARPEGE", "ECMWF" to "ECMWF", "GFS" to "GFS"), wind, onWind) {
        ModelCard(wind, preview, day, isWave = false)
    }
}

@Composable
private fun ChoixModele(titre: String, choix: List<Pair<String, String>>, choisi: String, onChoisir: (String) -> Unit, fiche: @Composable () -> Unit) {
    CarteRefonte {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row {
                Text(titre, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Refonte.texte(), modifier = Modifier.weight(1f))
                Text(choisi, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Refonte.accent())
            }
            // Quatre noms sur une ligne à 360 px : la liste rétrécit le texte des choix.
            CompositionLocalProvider(LocalSegmentFontSize provides 12.sp) { SettingsSegments(choix, choisi, onChoisir) }
            fiche()
        }
    }
}

@Composable
private fun ModelCard(model: String, preview: ModelPreview?, day: Int, isWave: Boolean) {
    val info = forecastModelInfo(model)
    val colors = MaterialTheme.colorScheme
    SettingsPreviewBox(info.first) {
        Text(info.second, fontSize = 12.5.sp, lineHeight = 17.sp, color = colors.onSurface)
        val when_ = if (day == 1) "Demain, 14 h" else "Dans 3 jours, 14 h"
        val line: String? = when {
            preview == null -> "Chargement des valeurs de chaque modèle…"
            isWave -> preview.waves[model]?.get(day)?.let { w ->
                val own = comma(w.shown) + " m" + (if (w.period > 0) " · ${w.period.roundToInt()} s" else "")
                val others = preview.waves.filterKeys { it != model }.mapNotNull { it.value[day]?.shown }
                "$when_ : $own" + rangeOf(others, { comma(it) }, " m")
            }
            else -> preview.winds[model]?.get(day)?.let { w ->
                val dir = w.directionDeg?.let { SurfUnitsHelper.formatCardinalFr(getCardinalDirection(it.toDouble())) + " " }.orEmpty()
                val extra = listOfNotNull(w.temperature?.let { "$it°" }, w.cloudCover?.let { "nuages $it %" }, w.rainMm?.takeIf { it > 0.0 }?.let { comma(it) + " mm" }).joinToString(" · ")
                val others = preview.winds.filterKeys { it != model }.mapNotNull { it.value[day]?.speedKmh?.toDouble() }
                "$when_ : $dir${w.speedKmh} km/h" + (if (extra.isNotEmpty()) " · $extra" else "") + rangeOf(others, { it.roundToInt().toString() }, " km/h")
            }
        }
        if (line != null) {
            Text(line, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.primary)
        } else if (preview != null) {
            Text("Ce modèle ne couvre pas ce moment : l'appli prend le suivant.", fontSize = 12.5.sp, color = colors.onSurfaceVariant)
        }
    }
}

private fun comma(v: Double) = formatDecimal(v, 1).replace('.', ',')

private fun rangeOf(values: List<Double>, fmt: (Double) -> String, unit: String): String {
    if (values.isEmpty()) return ""
    val lo = values.min(); val hi = values.max()
    return "\nLes autres modèles : " + if (fmt(lo) == fmt(hi)) fmt(lo) + unit else fmt(lo) + " à " + fmt(hi) + unit
}
