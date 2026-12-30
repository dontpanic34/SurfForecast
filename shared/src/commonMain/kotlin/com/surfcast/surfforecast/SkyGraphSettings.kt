package com.surfcast.surfforecast

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Réglages de place des graphiques de houle : part de l'encart prise par le graphique de la semaine et par celui du jour,
 * et part du graphique prise par l'eau (le reste est du ciel). Modifiables dans Affichage.
 */
object SkyGraphSettings {
    const val DEFAULT_WEEK = 43
    const val DEFAULT_DAY = 43
    const val DEFAULT_WATER = 40
    const val DEFAULT_WATER_DAY = 35 // la journée : la mer un peu plus basse (demande du propriétaire)
    const val DEFAULT_TIDE = 30
    const val DEFAULT_CURVE = 28

    var weekPct by mutableIntStateOf(DEFAULT_WEEK)
        private set
    var dayPct by mutableIntStateOf(DEFAULT_DAY)
        private set
    /** Échelle de la mer du jour (la semaine a la sienne : [waterWeekPct]). */
    var waterPct by mutableIntStateOf(DEFAULT_WATER_DAY)
        private set
    var waterWeekPct by mutableIntStateOf(DEFAULT_WATER)
        private set

    /** Hauteur de la petite courbe de marée du déroulé (dp). */
    /** Marées de la nuit aussi (« hors soleil ») sur la ligne du coefficient. */
    var tideAll by mutableStateOf(false)
        private set

    /** Pastille « Clapot » dans l'encart Houle (réglage de l'engrenage de l'encart). */
    var showChop by mutableStateOf(true)
        private set

    var tideDp by mutableIntStateOf(DEFAULT_TIDE)
        private set

    /** Hauteur de la courbe de marée du déroulé (dp). */
    var curveDp by mutableIntStateOf(DEFAULT_CURVE)
        private set

    /** Branchée par le contrôleur : enregistre un réglage (clé, valeur). */
    var persist: (String, Int) -> Unit = { _, _ -> }

    fun load(week: Int, day: Int, water: Int, waterWeek: Int = water) {
        weekPct = week.coerceIn(25, 70)
        dayPct = day.coerceIn(25, 70)
        waterPct = water.coerceIn(20, 60)
        waterWeekPct = waterWeek.coerceIn(20, 60)
    }

    /** La hauteur ajoutée à l'encart du jour pour remplir l'écran : gardée d'une ouverture à l'autre, pour qu'il soit en place dès le départ. */
    fun loadDayFill(dp: Int) { DayFill.extraDp = dp.coerceIn(0, 400).toFloat() }
    fun saveDayFill(dp: Float) { persist("day_fill_dp", dp.toInt()) }
    fun loadTide(dp: Int) { tideDp = dp.coerceIn(24, 60) }
    /** L'encart « Actuellement » est déplié (les tuiles et le LIVE) ; replié, il ne reste que la barre et le titre. */
    var nowOpen by mutableStateOf(true)
    fun loadNowOpen(v: Int) { nowOpen = v != 0 }
    fun chooseNowOpen(v: Boolean) { nowOpen = v; persist("now_card_open", if (v) 1 else 0) }
    /** L'encart Marée du déroulé est déplié (la courbe) ; replié, il ne reste que la phrase. */
    var tideOpen by mutableStateOf(true)
    fun loadTideOpen(v: Int) { tideOpen = v != 0 }
    fun chooseTideOpen(v: Boolean) { tideOpen = v; persist("tide_card_open", if (v) 1 else 0) }
    /** Affichage « Simple » (Réglages) : un seul graphique (vent toutes les 2 h, marée en une ligne, direction de la houle),
     *  sans les encarts Houle, Vent et Météo. L'affichage habituel (« Avancé ») reste celui par défaut. */
    var simpleView by mutableStateOf(false)
    fun loadSimpleView(v: Int) { simpleView = v != 0 }
    fun chooseSimpleView(v: Boolean) { simpleView = v; persist("simple_view", if (v) 1 else 0) }
    /** Onglet de l'affichage Simple : « day » (Journée, le graphique) ou « week » (Semaine). Pas gardé d'une ouverture à l'autre. */
    var simpleTab by mutableStateOf("day")
    /** Ouvrir les webcams dans Brave (Android) quand il est installé. */
    var camBrave by mutableStateOf(false)
    fun loadCamBrave(v: Int) { camBrave = v != 0 }
    /** Affichage Simple : taille de la webcam sous le graphique (0 masquée, 1 petite, 2 moyenne, 3 grande). */
    // Simple : le fond de l'encart de la journée. "A" Scène (la vague et le plan d'eau de l'heure choisie derrière le haut),
    // "C" Graphique (la vague de l'heure choisie dans la mer du graphique), "D" Météo seule (le ciel derrière tout).
    // "P" Photos : la photo de mer de l'heure choisie (taille × vent) sous l'horizon, le ciel au-dessus, la plage en bas.
    // "3" 3D : la mer et le ciel en 3D, les chiffres posés dessus (le choix par défaut depuis la 1019 ; clé neuve pour que tous le voient).
    var simpleBg by mutableStateOf("3")
    private val BGS = listOf("A", "C", "D", "P", "3")
    // Plus de choix du fond : la 3D partout (les images prennent le relais si elle plante). L'ancien choix reste enregistré.
    fun loadSimpleBg(@Suppress("UNUSED_PARAMETER") i: Int) { simpleBg = "3" }
    fun chooseSimpleBg(v: String) { simpleBg = v; if (v == "3") { Sea3DHost.failed = false; Sea3DHost.retry() }; persist("simple_bg3", BGS.indexOf(v).coerceAtLeast(0)) }
    // Simple : la hauteur du bandeau de la semaine (1 petite, 2 moyenne, 3 grande).
    var simpleWeekSize by mutableStateOf(2)
    fun loadSimpleWeekSize(v: Int) { simpleWeekSize = v.coerceIn(1, 3) }
    fun chooseSimpleWeekSize(v: Int) { simpleWeekSize = v; persist("simple_week_size", v) }
    var simpleCamSize by mutableStateOf(2)
    fun loadSimpleCamSize(v: Int) { simpleCamSize = v.coerceIn(0, 3) }
    fun chooseSimpleCamSize(v: Int) { simpleCamSize = v; persist("simple_cam_size", v); Scene3D.camDp = 0f; Scene3D.saveSizes() }

    fun chooseCamBrave(v: Boolean) { camBrave = v; persist("cam_brave", if (v) 1 else 0) }
    fun loadCurve(dp: Int) { curveDp = dp.coerceIn(14, 48) }
    fun setCurve(dp: Int) { curveDp = dp.coerceIn(14, 48); persist("graph_curve_dp", curveDp) }
    fun loadShowChop(v: Boolean) { showChop = v }
    fun chooseShowChop(v: Boolean) { showChop = v; persist("show_chop", if (v) 1 else 0) }
    fun loadTideAll(v: Boolean) { tideAll = v }
    fun chooseTideAll(v: Boolean) { tideAll = v; persist("graph_tide_all", if (v) 1 else 0) }
    fun setTide(dp: Int) { tideDp = dp.coerceIn(24, 60); persist("graph_tide_dp", tideDp) }
    fun setWeek(p: Int) { weekPct = p.coerceIn(25, 70); persist("graph_week_pct", weekPct) }
    fun setDay(p: Int) { dayPct = p.coerceIn(25, 70); persist("graph_day_pct", dayPct) }
    fun setWater(p: Int) { waterPct = p.coerceIn(20, 60); persist("graph_water_pct", waterPct) }
    fun setWaterWeek(p: Int) { waterWeekPct = p.coerceIn(20, 60); persist("graph_water_week_pct", waterWeekPct) }
    /** Remet à zéro les réglages du jour (hauteur, échelle de la mer, marée). */
    fun resetDay() { setDay(DEFAULT_DAY); setWater(DEFAULT_WATER_DAY); setTide(DEFAULT_TIDE); setCurve(DEFAULT_CURVE) }
    /** Remet à zéro les réglages de la semaine (hauteur, échelle de la mer). */
    fun resetWeek() { setWeek(DEFAULT_WEEK); setWaterWeek(DEFAULT_WATER) }
    fun reset() { resetDay(); resetWeek() }

    /** Hauteur de l'échelle : part du graphique à laquelle arrive une houle de 2 m (de 0 à 1). */
    val waterFraction: Float get() = waterPct / 100f
    val waterWeekFraction: Float get() = waterWeekPct / 100f

    // Le reste de l'encart (titre, jours, vent, énergie ; titre, jauge, bande horaire) fait environ 155 dp pour la semaine et
    // 224 dp pour le jour : la hauteur du graphique en découle pour une part donnée de l'encart.
    fun weekHeightDp(): Float = weekPct.toFloat() / (100 - weekPct) * 155f
    fun dayPlotDp(): Float = dayPct.toFloat() / (100 - dayPct) * 224f
}

/** La webcam intégrée de l'affichage Simple : fournie par la plateforme (Android), posée par l'écran principal. */
object InlineCamHost {
    var content: (@androidx.compose.runtime.Composable (spotName: String, onFullscreen: () -> Unit, modifier: androidx.compose.ui.Modifier) -> Unit)? = null
    var openFull: (String) -> Unit = {}
    /** La place (dp) prise en haut de la webcam par la barre des spots quand elle est posée dessus. */
    var topInset by androidx.compose.runtime.mutableStateOf(0f)
}

/** Zoom à deux doigts de toute l'appli : son échelle, et la zone de la webcam intégrée, qui a son zoom à elle. */
object AppZoom {
    var scale by mutableStateOf(1f)
    var camRect: androidx.compose.ui.geometry.Rect? = null
    var origin: androidx.compose.ui.geometry.Offset = androidx.compose.ui.geometry.Offset.Zero
}
