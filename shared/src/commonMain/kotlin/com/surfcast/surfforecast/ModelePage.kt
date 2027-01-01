package com.surfcast.surfforecast

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.surfcast.surfforecast.resources.Res
import com.surfcast.surfforecast.resources.logo_allosurf
import com.surfcast.surfforecast.resources.logo_lacanau_surf_info
import com.surfcast.surfforecast.resources.logo_surf_forecast
import com.surfcast.surfforecast.resources.logo_surf_report
import com.surfcast.surfforecast.resources.logo_surfline
import com.surfcast.surfforecast.resources.logo_windguru
import com.surfcast.surfforecast.resources.logo_windy
import com.surfcast.surfforecast.resources.logo_yadusurf
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** Les logos des sites, embarqués dans l'appli. Pour en retirer un : supprimer sa ligne (et son image) ; le nom prend sa place. */
private val LOGOS: Map<ForecastSite, DrawableResource> = mapOf(
    ForecastSite.SURFLINE to Res.drawable.logo_surfline,
    ForecastSite.SURF_FORECAST to Res.drawable.logo_surf_forecast,
    ForecastSite.YADUSURF to Res.drawable.logo_yadusurf,
    ForecastSite.WINDGURU to Res.drawable.logo_windguru,
    ForecastSite.WINDY to Res.drawable.logo_windy,
    ForecastSite.ALLOSURF to Res.drawable.logo_allosurf,
    ForecastSite.SURF_REPORT to Res.drawable.logo_surf_report,
    ForecastSite.LACANAU_SURF_INFO to Res.drawable.logo_lacanau_surf_info
)

@Composable
private fun LogoSite(site: ForecastSite?, modifier: Modifier = Modifier) {
    val logo = LOGOS[site] ?: return
    Image(painterResource(logo), contentDescription = null, contentScale = ContentScale.Fit, modifier = modifier.size(28.dp).clip(RoundedCornerShape(7.dp)))
}

/** La liste du réglage « Modèle » : Auto en tête, puis les sites. */
@Composable
internal fun ListeModeles(choisi: ForecastSite?, auto: Boolean, onChoisir: (ForecastSite?) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CarteRefonte { LigneModele(null, choisi == null && auto) { onChoisir(null) } }
        CarteRefonte {
            ForecastSite.entries.forEachIndexed { n, site ->
                if (n > 0) SeparateurCarte()
                LigneModele(site, choisi == site) { onChoisir(site) }
            }
        }
    }
}

@Composable
private fun LigneModele(site: ForecastSite?, choisi: Boolean, onClick: () -> Unit) {
    val sombre = isDarkSurfaceTheme()
    val colors = MaterialTheme.colorScheme
    val fond = if (!choisi) Color.Transparent else if (sombre) Color(0x470E6F82) else colors.primaryContainer
    Row(
        modifier = Modifier.fillMaxWidth().background(fond).clickable(onClick = onClick).defaultMinSize(minHeight = 44.dp).padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically
    ) {
        val bord = if (choisi) (if (sombre) Color(0xFF4FB8CC) else colors.primary) else if (sombre) Color(0xFF4A6674) else colors.outline
        Box(
            modifier = Modifier.size(20.dp).clip(CircleShape)
                .background(if (!choisi) Color.Transparent else if (sombre) Color(0xFF0E6F82) else colors.primary)
                .border(1.6.dp, bord, CircleShape),
            contentAlignment = Alignment.Center
        ) { if (choisi) SettingsIcon(SettingsIcons.Check, Color.White, 14.dp) }
        LogoSite(site)
        Text(
            site?.label ?: tr("Auto (conseillé)"), fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1,
            color = if (choisi && !sombre) colors.onPrimaryContainer else Refonte.texte(), modifier = Modifier.weight(1f)
        )
    }
}

/** L'encart du bas : ce que le choix affiche, et une phrase courte. [manuel] : des modèles ont été choisis un par un. */
@Composable
internal fun EncartModele(site: ForecastSite?, manuel: Boolean) {
    CarteRefonte {
        Column(modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 132.dp).padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
                LogoSite(site)
                Text(site?.label ?: tr(if (manuel) "Manuel" else "Auto"), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Refonte.texte())
            }
            Column(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val reunis = if (manuel) "Modèles choisis à la main" else "Plusieurs modèles réunis"
                LigneEncart("Houle", site?.swellText ?: tr(reunis))
                LigneEncart("Vent", tr(site?.windText ?: reunis))
            }
            val phrase = if (site != null) site.note else if (manuel) "Le choix se fait dans « Sources des prévisions »." else "Le réglage actuel de l'appli."
            if (phrase.isNotEmpty()) Text(tr(phrase), fontSize = 13.sp, lineHeight = 17.sp, color = Refonte.grise(), modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@Composable
private fun LigneEncart(nom: String, valeur: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(tr(nom), fontSize = 13.sp, color = Refonte.grise(), modifier = Modifier.width(52.dp).alignByBaseline())
        Text(valeur, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Refonte.texte(), modifier = Modifier.weight(1f).alignByBaseline())
    }
}
