@file:Suppress("SpellCheckingInspection")
package com.surfcast.surfforecast

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.roundToInt

// Mon style de surf : 4 profils de départ + un profil personnalisé (énergie, période, vent, rafales, clapot).

private val LEVELS = listOf("beginner", "intermediate", "confirmed", "advanced", "expert")
private val ONSHORE_CHOICES = listOf(10.0 to "Strict\n10\u00A0km/h", 12.0 to "Sensible\n12\u00A0km/h", 14.0 to "Normal\n14\u00A0km/h", 20.0 to "Tolérant\n20\u00A0km/h")
// (importance de la direction, facteur offshore soutenu) : Indifférent / Apprécié / Recherché.
private val OFFSHORE_CHOICES = listOf(
    Triple(0.25, 1.0, "Indifférent\nsans effet"),
    Triple(0.8, 0.85, "Apprécié\nmodéré"),
    Triple(1.0, 1.0, "Recherché\ntubes")
)
private val GUST_CHOICES = listOf(20.0 to "Sensible\n20\u00A0km/h", 25.0 to "Normal\n25\u00A0km/h", 30.0 to "Tolérant\n30\u00A0km/h")
private val CHOP_CHOICES = listOf(0.15 to "Strict\n0,15\u00A0m", 0.2 to "Sensible\n0,2\u00A0m", 0.3 to "Normal\n0,3\u00A0m", 0.6 to "Tolérant\n0,6\u00A0m")

/** Le vrai calcul de la note sur 5 vraies journées de Montalivet, pour le niveau donné (aussi utilisé par l'introduction). */
@Composable
internal fun ScorePreviewList(surferLevel: String) {
    val profile = remember(surferLevel) { SurfProfile.fromLevel(surferLevel) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        INTRO_DAYS.forEach { ProfileConditionRow(it, profile) }
    }
}

/** Message qui remplace le « Meilleur créneau » tant que le profil n'est pas renseigné : toute la carte est cliquable. */
@Composable
fun ProfileNudgeCard(onOpen: () -> Unit, onLater: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surface)
            .border(BorderStroke(1.dp, colors.outlineVariant), RoundedCornerShape(12.dp))
            .clickable(onClick = onOpen)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SettingsIcon(SettingsIcons.User, size = 20.dp)
            Text("Des prévisions calculées pour toi", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = colors.onSurface)
        }
        Text(
            "Renseigne ton profil (niveau, vent, poids, planches) : sans lui, la note est celle d'un surfeur moyen. Une minute suffit.",
            fontSize = 12.sp, lineHeight = 16.sp, color = colors.onSurfaceVariant
        )
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Renseigner mon profil ›", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.primary, modifier = Modifier.weight(1f))
            Text(
                "Plus tard", fontSize = 12.sp, color = colors.onSurfaceVariant,
                modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onLater).padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

/**
 * Page « Profil » (maquette « écrans restants », niveaux version A) : ton niveau et la comparaison des niveaux, ou,
 * tant que le questionnaire n'a pas donné de niveau, pourquoi un profil et les cinq niveaux en images.
 * Le bouton du questionnaire est fixé en bas par l'écran parent ([ProfileQuizButton]).
 */
@Composable
fun ProfilePage(surferLevel: String, levelQuiz: LevelQuizHost?, quiz: Boolean, onQuizChange: (Boolean) -> Unit) {
    if (quiz && levelQuiz != null) {
        LevelQuestionnaire(
            initial = levelQuiz.answers, initialShift = levelQuiz.shift, initialTolerance = levelQuiz.tolerance,
            onDone = { a, shift, tol -> levelQuiz.onSave(a, shift, tol); onQuizChange(false) },
            onClose = { onQuizChange(false) }
        )
        return
    }
    val result = levelQuiz?.result?.takeIf { it.levelKey == surferLevel }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (result != null) {
            MyLevelCard(result)
            LevelLadder(result)
        } else {
            CarteRefonte {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) { WhyProfile() }
            }
            CarteRefonte {
                var open by remember { mutableStateOf(false) }
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { open = !open }.defaultMinSize(minHeight = 44.dp).padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Comment ça marche ?", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    ChevronTrait(if (open) SettingsIcons.ChevronUp else SettingsIcons.ChevronDown, Refonte.grise(), 18.dp)
                }
                if (open) HowItWorks()
            }
            LevelPictures()
        }
    }
}

/** « Trouver mon niveau » ou « Refaire le questionnaire ». */
@Composable
fun ProfileQuizButton(levelQuiz: LevelQuizHost, onClick: () -> Unit) {
    BoutonRefonte(tr(if (levelQuiz.result == null) "Trouver mon niveau" else "Refaire le questionnaire"), principal = true, hauteur = 50.dp, onClick = onClick)
}

/** Ton niveau : le nom, la barre, et « Comment ça marche ? » qui déplie pourquoi un profil et ce qu'il change. */
@Composable
private fun MyLevelCard(result: LevelResult) {
    var open by remember { mutableStateOf(false) }
    CarteRefonte {
        Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 5.dp)) {
            Text("Ton niveau", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Refonte.grise())
            Text(result.name, fontSize = 34.sp, lineHeight = 39.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(bottom = 6.dp))
            LevelXpBar(result.score, height = 9)
            Row(
                modifier = Modifier.padding(top = 3.dp).clip(RoundedCornerShape(50)).clickable { open = !open }.padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (open) "Masquer" else "Comment ça marche ?", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Refonte.accent(), modifier = Modifier.padding(end = 4.dp))
                ChevronTrait(if (open) SettingsIcons.ChevronUp else SettingsIcons.ChevronDown, Refonte.accent(), 16.dp)
            }
        }
        if (open) {
            Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) { WhyProfile() }
            HowItWorks()
        }
    }
}

/** Pourquoi renseigner son profil : un titre et une phrase. */
@Composable
private fun WhyProfile() {
    Text("Tes notes, à ta mesure", fontSize = 19.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold)
    Text(
        "Dis-nous quelle vague tu cherches : les notes et le « trop gros » deviennent les tiens. Ça prend une minute.",
        fontSize = 15.sp, lineHeight = 20.sp, color = Refonte.grise()
    )
}

@Composable
private fun HowItWorks() {
    Text(
        "Deux surfeurs ne cherchent pas la même vague. Une journée à 1,4 m et 10 s peut être parfaite pour l'un et trop grosse pour l'autre.",
        fontSize = 13.sp, lineHeight = 18.sp, color = Refonte.grise(), modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 10.dp)
    )
    SettingsRow("Des notes faites pour toi", "La taille qui te convient, et « trop gros » (orange) quand ça dépasse ton niveau, sans que ce soit « mauvais ».", SettingsIcons.Tune)
    SettingsRow("Ta tolérance", "Vent, rafales, clapot et houles courtes : les notes et les étoiles en tiennent compte.", SettingsIcons.Wind)
    SettingsRow("Ton matériel", "Tes planches avec leur volume et leur ratio litres par kilo.", SettingsIcons.Board)
    SettingsRow("Le journal de bord", "Tu choisis ta planche en un geste, et l'appli retient avec quoi tu surfes le mieux.", SettingsIcons.Book)
}
