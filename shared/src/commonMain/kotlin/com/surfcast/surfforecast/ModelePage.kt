package com.surfcast.surfforecast

import com.surfcast.surfforecast.resources.ic_launcher_foreground
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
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

/** Le réglage conseillé : nos modèles réunis (« Auto » dans le code). */
internal const val SURFLOG = "Surflog"

/** Ce que fait [SURFLOG], en deux lignes : la houle ([ForecastEngineConfig.consensus]), la médiane du vent, puis [ShoreSize]. */
internal const val SURFLOG_HOW = "Réunit Météo-France, ECMWF (européen) et GFS (américain). La houle est ensuite calculée au bord."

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
internal fun LogoSite(site: ForecastSite?, modifier: Modifier = Modifier) {
    if (site == null) return LogoSurflog(modifier)
    val logo = LOGOS[site] ?: return
    Image(painterResource(logo), contentDescription = null, contentScale = ContentScale.Fit, modifier = modifier.size(28.dp).clip(RoundedCornerShape(7.dp)))
}

/** L'icône de l'appli, comme au lanceur : le dessin est agrandi, le lanceur n'en montrant que le milieu (72 sur 108). */
@Composable
private fun LogoSurflog(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.size(28.dp).clip(RoundedCornerShape(7.dp)).background(Brush.linearGradient(listOf(Color(0xFF0B1E2E), Color(0xFF123044)))),
        contentAlignment = Alignment.Center
    ) { Image(painterResource(Res.drawable.ic_launcher_foreground), contentDescription = null, modifier = Modifier.requiredSize(36.dp)) }
}
