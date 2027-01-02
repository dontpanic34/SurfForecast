@file:Suppress("SpellCheckingInspection")
package com.surfcast.surfforecast

import kotlinx.coroutines.flow.first

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.plus
import kotlin.math.roundToInt

sealed class SurfUiState {
    object Loading : SurfUiState()
    data class Success(
        val spotName: String,
        val hourlyForecast: List<HourlyUiModel>,
        val dailySummaries: Map<LocalDate, DailySummaryUiModel>,
        val dailyTides: Map<LocalDate, DailyTideInfo>,
        val dailySunInfo: Map<LocalDate, DailySunInfo> = emptyMap(),
        val lastUpdatedTime: String,
        val popupError: String? = null
    ) : SurfUiState()
    data class Error(val message: String) : SurfUiState()
}

data class DailySummaryUiModel(
    val avgFeelsLike: Int,
    // Température de la mer moyenne du jour (°C), null si le service ne la fournit pas.
    val avgWaterTemp: Int?
)

/**
 * Portage multiplateforme de SurfViewModel (app/) : même état, mêmes clés de préférences,
 * mêmes règles. Le journal de sessions (Room), le cache hors ligne et le widget restent
 * pour l'instant côté Android ; [onForecastLoaded] permet à l'hôte de s'y brancher.
 */
/** Conditions « maintenant » d'un spot (heure la plus proche + marée du jour) : lecteur webcam, bandeau. */
data class LiveConditions(val hour: HourlyUiModel, val tide: DailyTideInfo?)

class SurfController(
    scope: CoroutineScope,
    private val prefs: KeyValueStore,
    private val repository: SurfRepository = SurfRepository(defaultHttpClient(), prefs),
    private val onForecastLoaded: (SurfUiState.Success, SurfRepository.TidesBundle) -> Unit = { _, _ -> },
    // Journal de bord (Room sur mobile, JSON dans le navigateur) : null = pas de stockage (tests).
    private val sessionLogStore: SessionLogStore? = null
) {

    // Une tâche qui échoue ne doit jamais faire tomber les autres ni l'appli entière. Sur le web, un échec réseau est une
    // kotlin.Error (pas une Exception) : non rattrapée, elle remontait jusqu'à l'affichage et laissait un écran vide (« page blanche »).
    /** Les réglages gardés sur l'appareil (pour les écrans qui ont leurs propres préférences, comme la vue satellite). */
    val settings: KeyValueStore get() = prefs

    private val scope: CoroutineScope = CoroutineScope(
        scope.coroutineContext + SupervisorJob(scope.coroutineContext[Job]) +
            CoroutineExceptionHandler { _, e -> println("Surf Log : tâche en échec : ${e.message}") }
    )

    // Planches retirées du matériel mais gardées dans le journal (elles ont servi dans des sessions) : leurs identifiants.
    private val archivedBoardIds = MutableStateFlow(
        (prefs.getString("archived_boards", "") ?: "").split(",").mapNotNull { it.toLongOrNull() }.toSet()
    )

    /** Le matériel visible : les planches non retirées. Les sessions anciennes gardent la leur, même retirée. */
    val quiverBoards: StateFlow<List<QuiverBoard>> =
        kotlinx.coroutines.flow.combine((sessionLogStore?.getAllQuiverBoards() ?: flowOf(emptyList())), archivedBoardIds) { boards, hidden ->
            boards.filter { it.id !in hidden }
        }.stateIn(scope, SharingStarted.WhileSubscribed(5000), emptyList())

    val referenceSessions: StateFlow<List<SurfSessionWithRelations>> =
        (sessionLogStore?.getAllSessions() ?: flowOf(emptyList()))
            .map { list -> list.filter { isReferenceFeel(it.session.rating) && it.condition.hasConditions } }
            .stateIn(scope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSessions: StateFlow<List<SurfSessionWithRelations>> = (sessionLogStore?.getAllSessions() ?: flowOf(emptyList()))
        .stateIn(scope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Orientation des plages corrigée par l'utilisateur (Paramètres > Prévisions) : spot -> degrés.
    private val facingOverrides = mutableStateMapOf<String, Int>().also { map ->
        SurfDatabase.getAllSpots().forEach { spot ->
            val key = facingKey(spot.name)
            if (prefs.contains(key)) map[spot.name] = prefs.getInt(key, 270)
        }
    }

    private fun facingKey(spotName: String) = "spot_facing_$spotName"

    fun defaultFacingFor(spotName: String): Int? = SurfDatabase.findSpotByName(spotName)?.idealSwellDirection

    /** Orientation utilisée pour le score : celle de l'utilisateur, sinon celle du catalogue. */
    fun facingFor(spotName: String): Int? = facingOverrides[spotName] ?: defaultFacingFor(spotName)

    /** [degrees] null = revenir à la valeur par défaut du catalogue. */
    fun setFacing(spotName: String, degrees: Int?) {
        if (degrees == null) {
            facingOverrides.remove(spotName)
            prefs.remove(facingKey(spotName))
        } else {
            facingOverrides[spotName] = degrees
            prefs.putInt(facingKey(spotName), degrees)
        }
    }

    fun microSpotsFor(spotName: String): Flow<List<MicroSpot>> =
        sessionLogStore?.getMicroSpotsForSpot(spotName) ?: flowOf(emptyList())

    fun computePatternMatches(
        hourlyForecast: List<HourlyUiModel>,
        dailyTides: Map<LocalDate, DailyTideInfo>,
        idealSwellDirection: Int?,
        spotName: String? = null
    ): List<PatternMatch> {
        // Seulement les sessions du même spot : Hossegor et Montalivet ne réagissent pas pareil à la même houle.
        val refs = referenceSessions.value.filter { spotName == null || it.microSpot.parentSpotName.equals(spotName, ignoreCase = true) }
        if (refs.isEmpty()) return emptyList()

        return hourlyForecast.mapNotNull { hour ->
            val tideCoeff = dailyTides[hour.rawTime.date]?.coefficient
            val candidateVector = sessionVectorFromForecast(hour, idealSwellDirection, tideCoeff)
            val best = refs
                .map { ref -> ref to matchScore(sessionVectorFromCondition(ref.condition, idealSwellDirection), candidateVector) }
                .maxByOrNull { it.second }
            if (best != null && best.second >= PATTERN_MATCH_THRESHOLD) {
                PatternMatch(hourlyModel = hour, referenceSession = best.first, score = best.second.roundToInt())
            } else {
                null
            }
        }
    }

    private val _uiState = MutableStateFlow<SurfUiState>(SurfUiState.Loading)
    val uiState: StateFlow<SurfUiState> = _uiState.asStateFlow()

    var isRefreshing by mutableStateOf(false)
        private set

    // 3 favoris affichés (maquettes 05 à 08) ; une place vide = null. Les places 4 et 5 ne sont que gardées en mémoire.
    var favoriteSpots = mutableStateListOf<String?>("Montalivet", "Lacanau", "Capbreton", null, null)
        private set

    var activeFavoriteIndex by mutableIntStateOf(0)
        private set

    // Le spot ouvert quand il n'est pas un favori (les 3 places sont prises) ; null = le favori actif.
    private var visitingSpot: String? = null

    // Les conditions des autres spots (page « Spots » et cartes de région) : heures et moment du relevé.
    private val spotScans = mutableStateMapOf<String, Pair<Long, List<HourlyUiModel>>>()
    private val spotScansPending = HashSet<String>()
    // Les spots dont le relevé a le vent des cinq modèles.
    private val spotScansFull = mutableSetOf<String>()

    var themeMode by mutableStateOf(prefs.getString("theme_mode", "system") ?: "system")
        private set

    // Écran de bienvenue (unité du vent, niveau, origine des prévisions) : affiché tant qu'il n'a
    // pas été fermé une fois, et rouvrable depuis les Paramètres.
    /** Les utilisateurs existants (onboarding déjà fait) ont déjà un spot. */
    var spotChosen by mutableStateOf(
        prefs.getBoolean("spot_chosen", false) || prefs.getBoolean("onboarding_v1_done", false)
    )
        private set

    var showOnboarding by mutableStateOf(!prefs.getBoolean("onboarding_v2_done", false))
        private set

    fun dismissOnboarding() {
        showOnboarding = false
        prefs.putBoolean("onboarding_v2_done", true)
    }

    // Astuces du journal : une seule fois.
    var showJournalTips by mutableStateOf(!prefs.getBoolean("coach_journal_v1_done", false))
        private set

    fun dismissJournalTips() {
        showJournalTips = false
        prefs.putBoolean("coach_journal_v1_done", true)
    }

    var windUnit by mutableStateOf(prefs.getString("wind_unit", "kmh") ?: "kmh")
        private set

    var showLiveOverlay by mutableStateOf(true) // plus de réglage de visibilité : tous les encarts s'affichent (on les replie)
        private set

    var showWeeklyCard by mutableStateOf(true) // plus de réglage de visibilité : tous les encarts s'affichent (on les replie)
        private set

    var showDailyTimelineCard by mutableStateOf(true) // plus de réglage de visibilité : tous les encarts s'affichent (on les replie)
        private set

    // Taille de l'affichage : "normal" (départ), "large" ou "xlarge". Un choix déjà enregistré est conservé.
    var displaySize by mutableStateOf(
        (prefs.getString("display_size", null) ?: "normal")
            .also { if (prefs.getString("display_size", null) == null) prefs.putString("display_size", it) }
    )
        private set
    // Place des graphiques de houle (semaine, jour, eau), modifiable dans Affichage.
    @Suppress("unused")
    private val skyGraphInit = run {
        SkyGraphSettings.loadDayFill(prefs.getInt("day_fill_dp", 0))
        SkyGraphSettings.load(prefs.getInt("graph_week_pct", SkyGraphSettings.DEFAULT_WEEK), prefs.getInt("graph_day_pct", SkyGraphSettings.DEFAULT_DAY), prefs.getInt("graph_water_pct", SkyGraphSettings.DEFAULT_WATER_DAY), prefs.getInt("graph_water_week_pct", prefs.getInt("graph_water_pct", SkyGraphSettings.DEFAULT_WATER)))
        SkyGraphSettings.loadTideAll(prefs.getInt("graph_tide_all", 0) == 1)
        SkyGraphSettings.loadTide(prefs.getInt("graph_tide_dp", SkyGraphSettings.DEFAULT_TIDE))
        SkyGraphSettings.loadNowOpen(prefs.getInt("now_card_open", 1))
        SkyGraphSettings.loadTideOpen(prefs.getInt("tide_card_open", 1))
        SkyGraphSettings.loadSimpleCamSize(prefs.getInt("simple_cam_size", 2))
        SkyGraphSettings.loadSimpleWeekSize(prefs.getInt("simple_week_size", 2))
        SkyGraphSettings.loadSimpleBg(prefs.getInt("simple_bg3", 4))
        Scene3D.load { k, d -> prefs.getInt(k, d) }
        SkyGraphSettings.loadSimpleView(startView(prefs))
        SkyGraphSettings.loadCurve(prefs.getInt("graph_curve_dp", SkyGraphSettings.DEFAULT_CURVE))
        SkyGraphSettings.loadShowChop(prefs.getInt("show_chop", 1) == 1)
        SkyGraphSettings.persist = { k, v -> prefs.putInt(k, v) }
        ShoreSettings.store = prefs
    }
    // Mouvement d'accroche de l'en-tête des spots : joué une seule fois.
    var spotHintDone by mutableStateOf(prefs.getBoolean("spot_hint_done", false))
        private set

    /** Jour (epoch) de la dernière ouverture de « Où surfer ? » : le point orange de la boussole se tait 7 jours ensuite. */
    var whereToSurfOpenedDay by mutableStateOf(prefs.getInt("where_opened_day", -1000))
        private set

    fun markWhereToSurfOpened() {
        whereToSurfOpenedDay = nowLocalDateTime().date.toEpochDays().toInt()
        prefs.putInt("where_opened_day", whereToSurfOpenedDay)
    }

    fun markSpotHintDone() {
        spotHintDone = true
        prefs.putBoolean("spot_hint_done", true)
    }

    // Anciens réglages qui ne servent plus à rien : on les efface des préférences de l'appareil.
    @Suppress("unused")
    private val oldPrefsCleanup = run {
        listOf(
            "volume_level_idx", "body_height_cm", "body_fitness", "stars_offset", "show_live_overlay", "show_weekly_card",
            "show_daily_timeline_card", "show_surf_card", "show_wind_card", "show_weather_card", "show_hourly_card", "show_wind_sea_card"
        ).forEach { prefs.remove(it) }
    }
    // Les petites bulles (une par page) lisent et notent ici ce qui a déjà été montré.
    @Suppress("unused")
    private val hintsInit = PageHints.attach(prefs)

    // Pratique, type de planche affiché et planche principale (voir GearPrefs).
    @Suppress("unused")
    private val gearInit = run {
        GearPrefs.load(
            prefs.getString("gear_since", "") ?: "", prefs.getString("gear_frequency", "") ?: "", prefs.getString("gear_season", "") ?: ""
        )
        GearPrefs.loadMainFamily(prefs.getString("gear_main_family", "") ?: "")
        GearPrefs.loadMainBoard(prefs.getString("gear_main_board", "") ?: "")
        GearPrefs.persist = { k, v -> prefs.putString(k, v) }
    }
    var weeklyDensity by mutableIntStateOf(prefs.getInt("weekly_density", 3).coerceIn(1, 3))
        private set

    var weeklyWindMode by mutableStateOf(prefs.getString("weekly_wind_mode", "both") ?: "both")
        private set

    var surferLevel by mutableStateOf(prefs.getString("surfer_level", "intermediate") ?: "intermediate")
        private set

    var showSurfCard by mutableStateOf(true) // plus de réglage de visibilité : tous les encarts s'affichent (on les replie)
        private set

    var showWindCard by mutableStateOf(true) // plus de réglage de visibilité : tous les encarts s'affichent (on les replie)
        private set

    var showWeatherCard by mutableStateOf(true) // plus de réglage de visibilité : tous les encarts s'affichent (on les replie)
        private set

    var showHourlyCard by mutableStateOf(true) // plus de réglage de visibilité : tous les encarts s'affichent (on les replie)
        private set

    var cardsOrder = mutableStateListOf(*DEFAULT_CARDS_ORDER.toTypedArray())
        private set

    var collapsedCards = mutableStateMapOf<String, Boolean>()
        private set

    var engineConfig by mutableStateOf(loadEngineConfigFromPrefs(prefs))
        private set

    /** Change à chaque prévision chargée et à chaque changement de modèle : l'en-tête relit alors ses favoris. */
    var forecastVersion by mutableIntStateOf(0)
        private set

    // Dernier spot chargé avec succès (favori ou spot consulté) et quand : sert à recharger
    // ce même spot quand l'appli revient au premier plan.
    private val history = ForecastHistoryStore(prefs)

    private var lastLoadedSpot: SurfSpotItem? = null
    private var lastLoadedAt: kotlinx.datetime.LocalDateTime? = null

    init {
        loadPreferences()
        loadActiveSpot(initialLoad = true)
    }

    /**
     * Statistiques anonymes pour le propriétaire : identifiant aléatoire, version, niveau et réponses au questionnaire
     * (jamais de position ni d'identité). Envoyées au plus une fois par jour, et seulement si quelque chose a changé.
     */
    fun reportStats(version: String?) {
        val id = prefs.getString("stats_id", null) ?: (kotlin.random.Random.nextLong().toULong().toString(16) + kotlin.random.Random.nextLong().toULong().toString(16))
            .also { prefs.putString("stats_id", it) }
        val a = levelAnswers
        val r = levelResult
        val json = kotlinx.serialization.json.buildJsonObject {
            put("id", kotlinx.serialization.json.JsonPrimitive(id))
            put("v", kotlinx.serialization.json.JsonPrimitive(version.orEmpty()))
            put("lang", kotlinx.serialization.json.JsonPrimitive(language))
            if (r != null) put("level", kotlinx.serialization.json.JsonPrimitive(r.name))
            if (a != null) {
                fun ints(l: List<Int>) = kotlinx.serialization.json.JsonArray(l.map { kotlinx.serialization.json.JsonPrimitive(it) })
                put("a", kotlinx.serialization.json.buildJsonObject {
                    put("what", kotlinx.serialization.json.JsonPrimitive(a.what))
                    a.barre?.let { put("barre", kotlinx.serialization.json.JsonPrimitive(it)) }
                    a.takeOff?.let { put("tk", kotlinx.serialization.json.JsonPrimitive(it)) }
                    a.peak?.let { put("peak", kotlinx.serialization.json.JsonPrimitive(it)) }
                    put("goal", ints(a.goals))
                    a.maneuvers?.let { put("man", kotlinx.serialization.json.JsonPrimitive(it)) }
                    a.wantLarge?.let { put("want", kotlinx.serialization.json.JsonPrimitive(it)) }
                    a.feel?.let { put("feel", kotlinx.serialization.json.JsonPrimitive(it)) }
                    a.training?.let { put("train", kotlinx.serialization.json.JsonPrimitive(it)) }
                    put("where", ints(a.where))
                })
            }
        }.toString()
        val stamp = nowLocalDateTime().date.toString() + json
        if (prefs.getString("stats_sent", "") == stamp) return
        scope.launch {
            val ok = runCatching { repository.postStats(json) }.getOrDefault(false)
            if (ok) prefs.putString("stats_sent", stamp)
        }
    }

    /** Entrée « Développeur » (statistiques) : visible seulement après 7 appuis sur le numéro de version. */
    var devUnlocked by mutableStateOf(prefs.getBoolean("dev_unlocked", false))
        private set

    fun unlockDev() {
        devUnlocked = true
        prefs.putBoolean("dev_unlocked", true)
    }

    private fun loadPreferences() {
        // Une place vidée est enregistrée vide ("") : sans cela, le favori par défaut revenait au redémarrage.
        val defaults = listOf("Montalivet", "Lacanau", "Capbreton", null, null)
        favoriteSpots.clear()
        favoriteSpots.addAll(defaults.mapIndexed { i, d -> prefs.getString("fav_$i", d)?.takeIf { it.isNotEmpty() } })
        MyPeaks.load(prefs)

        var active = prefs.getInt("active_fav_index", 0).coerceIn(0, FAVORITE_STORAGE - 1)
        // Une fois, au passage à 3 places : les favoris sont resserrés, les 3 premiers s'affichent, les autres restent enregistrés.
        if (!prefs.getBoolean("fav_three_v1", false)) {
            val shown = favoriteSpots.getOrNull(active)
            val compact = compactFavorites(favoriteSpots.toList())
            favoriteSpots.clear()
            favoriteSpots.addAll(compact)
            active = compact.indexOf(shown).coerceAtLeast(0)
            if (active >= FAVORITE_SLOTS) { visitingSpot = shown; active = 0 }
            for (i in compact.indices) prefs.putString("fav_$i", compact[i] ?: "")
            prefs.putInt("active_fav_index", active)
            prefs.putBoolean("fav_three_v1", true)
        }
        activeFavoriteIndex = active.coerceIn(0, FAVORITE_SLOTS - 1)

        val savedOrder = prefs.getString("cards_order", null)
        if (savedOrder != null) {
            cardsOrder.clear()
            val sanitized = savedOrder.split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() && it in DEFAULT_CARDS_ORDER } // l'ancien encart « windSea » disparaît
            val merged = sanitized + DEFAULT_CARDS_ORDER.filter { it !in sanitized }
            cardsOrder.addAll(merged.ifEmpty { DEFAULT_CARDS_ORDER })
            // Une fois : « Heure par heure » passe en dernier (il n'y a plus de poignée pour le déplacer à la main).
            if (!prefs.getBoolean("hourly_last_v1", false)) {
                if (cardsOrder.remove("hourly")) cardsOrder.add("hourly")
                prefs.putString("cards_order", cardsOrder.joinToString(","))
                prefs.putBoolean("hourly_last_v1", true)
            }
        }

        // Première utilisation : seuls la semaine et le déroulé de la journée sont ouverts ;
        // houle, vent, météo et heure par heure sont repliés (chaque réglage
        // ensuite mémorisé).
        val savedCollapsed = prefs.getString("collapsed_cards", null) ?: DEFAULT_COLLAPSED_CARDS
        collapsedCards.clear()
        // Plus de bouton « réduire » sur les encarts : un encart réduit devient un encart masqué (réglable dans
        // Paramètres › Affichage). La semaine et le déroulé de la journée restent toujours visibles.
        if (!prefs.getBoolean("cards_collapse_migrated_v1", false)) {
            savedCollapsed.split(",").map { it.trim() }.forEach { key ->
                when (key) {
                    "surf" -> toggleSurfCard(false)
                    "wind" -> toggleWindCard(false)
                    "weather" -> toggleWeatherCard(false)
                    "hourly" -> toggleHourlyCard(false)
                }
            }
            prefs.putString("collapsed_cards", "")
            prefs.putBoolean("cards_collapse_migrated_v1", true)
        }
        val savedCollapsedNow = prefs.getString("collapsed_cards", null) ?: ""
        savedCollapsedNow.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .forEach { collapsedCards[it] = true }
    }

    private fun saveFavorites() {
        for (i in 0 until FAVORITE_STORAGE) prefs.putString("fav_$i", favoriteSpots.getOrNull(i) ?: "")
        prefs.putInt("active_fav_index", activeFavoriteIndex)
    }

    /** Première ouverture : le spot choisi devient le premier favori et s'affiche. */
    fun chooseFirstSpot(name: String) {
        favoriteSpots[0] = name
        for (i in 1 until favoriteSpots.size) favoriteSpots[i] = null
        activeFavoriteIndex = 0
        visitingSpot = null
        saveFavorites()
        spotChosen = true
        prefs.putBoolean("spot_chosen", true)
        loadActiveSpot(initialLoad = false)
    }

    fun selectFavoriteIndex(index: Int) {
        if (index in favoriteSpots.indices && favoriteSpots[index] != null) {
            activeFavoriteIndex = index
            visitingSpot = null
            saveFavorites()
            loadActiveSpot(initialLoad = false)
        }
    }

    private fun shownSpotName(): String =
        visitingSpot ?: favoriteSpots.getOrNull(activeFavoriteIndex) ?: favoriteSpots.take(FAVORITE_SLOTS).firstOrNull { it != null } ?: "Montalivet"

    /** Place de favori (0 à 2) du spot, ou -1. */
    private fun favoriteSlotOf(name: String): Int = favoriteSpots.take(FAVORITE_SLOTS).indexOfFirst { it.equals(name, ignoreCase = true) }

    private fun putFavorite(name: String, slot: Int) {
        // Un favori gardé en mémoire (places 4 et 5) qui revient à l'écran ne doit pas y être deux fois.
        for (i in FAVORITE_SLOTS until favoriteSpots.size) if (favoriteSpots[i].equals(name, ignoreCase = true)) favoriteSpots[i] = null
        favoriteSpots[slot] = name
    }

    /** Le spot affiché reste le même après un changement de favoris. */
    private fun keepShowing(name: String) {
        val slot = favoriteSlotOf(name)
        if (slot >= 0) { activeFavoriteIndex = slot; visitingSpot = null } else visitingSpot = name
        saveFavorites()
    }

    /** Ouvre un spot choisi : il prend la première place de favori libre ; les 3 prises, il s'affiche sans toucher aux favoris. */
    fun openSpot(name: String) {
        var slot = favoriteSlotOf(name)
        if (slot < 0) {
            slot = favoriteSpots.take(FAVORITE_SLOTS).indexOfFirst { it == null }
            if (slot >= 0) putFavorite(name, slot)
        }
        if (slot >= 0) { activeFavoriteIndex = slot; visitingSpot = null } else visitingSpot = name
        saveFavorites()
        loadActiveSpot(initialLoad = false)
    }

    /** L'étoile d'un spot : le retire des favoris ou l'y ajoute. Faux = les 3 places sont prises (« Remplacer lequel ? »). */
    fun toggleFavorite(name: String): Boolean {
        val shown = shownSpotName()
        val slot = favoriteSlotOf(name)
        if (slot >= 0) favoriteSpots[slot] = null
        else {
            val free = favoriteSpots.take(FAVORITE_SLOTS).indexOfFirst { it == null }
            if (free < 0) return false
            putFavorite(name, free)
        }
        keepShowing(shown)
        return true
    }

    fun replaceFavorite(name: String, slot: Int) {
        if (slot !in 0 until FAVORITE_SLOTS) return
        val shown = shownSpotName()
        putFavorite(name, slot)
        keepShowing(shown)
    }

    /** Change l'ordre des favoris ([from] et [to] : rangs parmi les places occupées). */
    fun moveFavorite(from: Int, to: Int) {
        val names = favoriteSpots.take(FAVORITE_SLOTS).filterNotNull().toMutableList()
        if (from !in names.indices || to !in names.indices || from == to) return
        val shown = shownSpotName()
        names.add(to, names.removeAt(from))
        for (i in 0 until FAVORITE_SLOTS) favoriteSpots[i] = names.getOrNull(i)
        keepShowing(shown)
    }

    /** Charge les conditions des spots de la page « Spots » (un seul modèle, gardé 30 min). */
    @OptIn(kotlin.time.ExperimentalTime::class)
    fun loadSpotsNow(names: List<String>, allWindModels: Boolean = false) {
        val nowMs = kotlin.time.Clock.System.now().toEpochMilliseconds()
        // Un spot déjà relevé avec le modèle unique est redemandé quand on veut les cinq modèles de vent.
        fun pendingKey(name: String) = if (allWindModels) "$name\t5" else name
        val wanted = names.distinct()
            .filter { pendingKey(it) !in spotScansPending && (spotScans[it]?.let { s -> nowMs - s.first > SPOT_SCAN_MS || (allWindModels && it !in spotScansFull) } != false) }
            .mapNotNull { name -> SurfDatabase.findSpotByName(name)?.let { name to it } }
        if (wanted.isEmpty()) return
        spotScansPending.addAll(wanted.map { pendingKey(it.first) })
        scope.launch {
            val asked = engineConfig
            try {
                // Par lots : les premiers spots s'affichent sans attendre les derniers.
                // Les spots voisins partagent le vent (même appel), pas la houle : chacun a la sienne, comme à l'écran principal.
                val groups = shareScanPoints(wanted.map { (name, spot) -> spot.copy(name = name) })
                for (batch in groups.chunked(SPOT_SCAN_BATCH)) {
                    val members = batch.flatten()
                    val fetched = runCatching {
                        repository.fetchRegionScan(members.map { it.latitude to it.longitude }, days = 2, allWindModels = allWindModels, config = asked, shareKm = SPOT_SHARE_KM)
                    }.getOrNull()
                    if (asked != engineConfig) return@launch   // le modèle a changé entre-temps : ce relevé ne vaut plus
                    members.map { listOf(it) }.forEachIndexed { i, group ->
                        fetched?.getOrNull(i)?.let { hours ->
                            group.forEach {
                                // Un relevé simple arrivé en retard n'écrase pas un relevé complet encore frais.
                                if (!allWindModels && it.name in spotScansFull && spotScans[it.name]?.let { s -> nowMs - s.first <= SPOT_SCAN_MS } == true) return@forEach
                                spotScans[it.name] = nowMs to ShoreSize.apply(it.name, MyPeaks.adjust(it.name, hours))
                                if (allWindModels) spotScansFull.add(it.name) else spotScansFull.remove(it.name)
                            }
                        }
                    }
                }
            } finally {
                if (asked == engineConfig) spotScansPending.removeAll(wanted.map { pendingKey(it.first) }.toSet())
            }
        }
    }

    /** Les conditions de l'heure en cours à un spot, notées comme la vue semaine ; null tant qu'elles ne sont pas chargées. */
    fun spotNow(name: String): SpotNow? {
        val hours = (_uiState.value as? SurfUiState.Success)?.takeIf { it.spotName == name }?.hourlyForecast
            ?: spotScans[name]?.second ?: return null
        return spotNowFrom(hours, nowLocalDateTime(), facingFor(name), surferLevel)
    }

    /** Ajoute un pic sur le téléphone ; [favorite] = le mettre aussi à la première place de favori libre. */
    fun addPeak(peak: MyPeak, favorite: Boolean) {
        val clean = peak.copy(name = MyPeaks.cleanName(peak.name))
        MyPeaks.items.removeAll { it.name.equals(clean.name, ignoreCase = true) }
        MyPeaks.items.add(clean)
        MyPeaks.save(prefs)
        spotScans.remove(clean.name)
        if (favorite) {
            val free = favoriteSpots.take(FAVORITE_SLOTS).indexOfFirst { it == null }
            if (free >= 0) { favoriteSpots[free] = clean.name; activeFavoriteIndex = free; visitingSpot = null; saveFavorites() }
        }
        if (favorite || shownSpotName() == clean.name) loadActiveSpot(initialLoad = false)
    }

    /** Supprime un pic du téléphone (et sa place de favori). */
    fun deletePeak(name: String) {
        val wasShown = shownSpotName().equals(name, ignoreCase = true)
        MyPeaks.items.removeAll { it.name.equals(name, ignoreCase = true) }
        MyPeaks.save(prefs)
        spotScans.remove(name)
        for (i in favoriteSpots.indices) if (favoriteSpots[i].equals(name, ignoreCase = true)) favoriteSpots[i] = null
        if (visitingSpot.equals(name, ignoreCase = true)) visitingSpot = null
        if (wasShown) {
            val slot = favoriteSpots.take(FAVORITE_SLOTS).indexOfFirst { it != null }
            activeFavoriteIndex = slot.coerceAtLeast(0)
            if (slot < 0) favoriteSpots[0] = "Montalivet"
        }
        saveFavorites()
        if (wasShown) loadActiveSpot(initialLoad = false)
    }

    /** Consultation rapide d'un spot (ex: "Spots proches") sans toucher aux favoris. */
    fun previewSpot(spotName: String) {
        val spot = SurfDatabase.findSpotByName(spotName) ?: return
        scope.launch {
            isRefreshing = true
            loadSpotInternal(spot)
            isRefreshing = false
        }
    }

    fun refreshActiveSpot() {
        loadActiveSpot(initialLoad = false)
    }

    /** Après un échec du premier chargement : repart de l'écran de démarrage. */
    fun retryInitialLoad() {
        loadActiveSpot(initialLoad = true)
    }

    /**
     * À chaque retour de l'appli au premier plan : recharge si les prévisions ont plus de
     * 15 min, pour ne plus afficher un "maintenant" vieux de plusieurs heures.
     */
    private val liveConditionsCache = mutableMapOf<String, Pair<Long, LiveConditions>>()

    private val favoriteHoursCache = mutableMapOf<String, Pair<Long, List<HourlyUiModel>>>()

    /** Les heures d'un favori, pour l'en-tête (spot affiché : déjà chargées ; autre spot : appel réseau, gardé 15 min) ; null sans réseau. */
    @OptIn(kotlin.time.ExperimentalTime::class)
    suspend fun headerHoursFor(spotName: String): List<HourlyUiModel>? {
        (_uiState.value as? SurfUiState.Success)?.takeIf { it.spotName == spotName }?.let { return it.hourlyForecast }
        val nowMs = kotlin.time.Clock.System.now().toEpochMilliseconds()
        favoriteHoursCache[spotName]?.takeIf { nowMs - it.first < LIVE_CACHE_MS }?.let { return it.second }
        val spot = SurfDatabase.findSpotByName(spotName) ?: return null
        val asked = engineConfig
        return try {
            ShoreSize.apply(spot.name, MyPeaks.adjust(spotName, repository.getHybridForecast(spot.latitude, spot.longitude, asked).hourly))
                .also { if (asked == engineConfig) favoriteHoursCache[spotName] = nowMs to it }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            favoriteHoursCache[spotName]?.second
        }
    }

    /** Conditions actuelles d'un spot (spot affiché : déjà chargées ; autre spot : appel réseau, gardé 15 min). */
    @OptIn(kotlin.time.ExperimentalTime::class)
    suspend fun liveConditionsFor(spotName: String): LiveConditions? {
        val now = nowLocalDateTime()
        val nowMs = kotlin.time.Clock.System.now().toEpochMilliseconds()
        (_uiState.value as? SurfUiState.Success)?.takeIf { it.spotName == spotName }?.let {
            return currentLiveConditions(it.hourlyForecast, it.dailyTides, now)
        }
        liveConditionsCache[spotName]?.takeIf { nowMs - it.first < LIVE_CACHE_MS }?.let { return it.second }
        val spot = SurfDatabase.findSpotByName(spotName) ?: return null
        return try {
            val forecast = ShoreSize.apply(spot.name, MyPeaks.adjust(spotName, repository.getHybridForecast(spot.latitude, spot.longitude, engineConfig).hourly))
            val today = now.date
            val tides = try {
                repository.getTides(spot.latitude, spot.longitude, today.toString(), today.plus(1, DateTimeUnit.DAY).toString()).dailyByDate
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emptyMap()
            }
            currentLiveConditions(forecast, tides, now)?.also { liveConditionsCache[spotName] = nowMs to it }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }

    private fun currentLiveConditions(
        hours: List<HourlyUiModel>,
        tides: Map<LocalDate, DailyTideInfo>,
        now: LocalDateTime
    ): LiveConditions? {
        val today = now.date
        // Heure pleine la plus proche (10h44 -> 11h), comme le bandeau de l'écran principal.
        // À 23 h 30 passées on reste à 23 h : 0 h serait celui du matin même, déjà passé.
        val nearestHour = if (now.minute >= 30) minOf(now.hour + 1, 23) else now.hour
        val hour = hours.filter { it.rawTime.date == today }
            .minByOrNull { kotlin.math.abs(it.rawTime.hour - nearestHour) }
            ?: hours.firstOrNull()
            ?: return null
        return LiveConditions(hour, tides[today] ?: tides.values.firstOrNull())
    }

    fun onAppResumed() {
        if (isRefreshing) return
        val loadedAt = lastLoadedAt ?: return
        val spot = lastLoadedSpot ?: return
        val now = nowLocalDateTime()
        val ageMinutes = (now.date.toEpochDays() - loadedAt.date.toEpochDays()) * 24 * 60 +
            (now.hour * 60 + now.minute) - (loadedAt.hour * 60 + loadedAt.minute)
        if (ageMinutes < RESUME_REFRESH_AFTER_MINUTES) return
        scope.launch {
            isRefreshing = true
            loadSpotInternal(spot)
            isRefreshing = false
        }
    }

    fun toggleLiveOverlay(show: Boolean) {
        showLiveOverlay = show
        prefs.putBoolean("show_live_overlay", show)
    }

    fun updateEngineConfig(newConfig: ForecastEngineConfig) {
        engineConfig = newConfig
        prefs.putString("short_weather", newConfig.shortTermWeather.name)
        prefs.putString("short_wave", newConfig.shortTermWave.name)
        prefs.putString("long_weather", newConfig.longTermWeather.name)
        prefs.putString("long_wave", newConfig.longTermWave.name)
        prefs.putBoolean("wave_consensus", newConfig.consensus)
        prefs.putString("forecast_site", newConfig.site?.name)
        // Tout ce qui a été relevé avec l'ancien réglage est oublié : le même spot donne la même taille partout.
        spotScans.clear()
        spotScansFull.clear()
        spotScansPending.clear()
        mapScans.clear()
        mapScansPending.clear()
        favoriteHoursCache.clear()
        liveConditionsCache.clear()
        forecastVersion++
        loadActiveSpot(initialLoad = false)
    }

    private fun loadActiveSpot(initialLoad: Boolean = false) {
        val spotName = shownSpotName()
        val spot = SurfDatabase.findSpotByName(spotName) ?: SurfDatabase.getAllSpots().first()

        scope.launch {
            isRefreshing = true
            if (initialLoad && _uiState.value !is SurfUiState.Success) {
                _uiState.value = SurfUiState.Loading
            }
            loadSpotInternal(spot)
            isRefreshing = false
        }
    }

    /** Les annonces de chaque modèle pour le spot affiché (page « Sources et modèles ») ; null tant qu'elles ne sont pas chargées. */
    var modelPreview by mutableStateOf<ModelPreview?>(null)
        private set

    /** Charge les annonces des modèles du spot affiché : appelé à l'ouverture de la page des sources. */
    fun loadModelPreview() {
        val spot = lastLoadedSpot ?: return
        if (modelPreview != null) return
        scope.launch { modelPreview = runCatching { ShoreSize.apply(spot.name, repository.fetchModelPreview(spot.latitude, spot.longitude, nowLocalDateTime().date)) }.getOrNull() }
    }

    /** Dernière mesure de la bouée de référence du spot affiché (null = pas de bouée proche ou pas de mesure). */
    var buoyReading by mutableStateOf<BuoyReading?>(null)
        private set

    /** Dernière mesure d'une station Météo-France proche du spot (null = pas de station proche ou pas de mesure récente). */
    var observedNow by mutableStateOf<ObservedNow?>(null)
        private set

    /** Non null = pas de réseau : les prévisions affichées datent de ce moment (ms). */
    var offlineSinceMillis by mutableStateOf<Long?>(null)
        private set

    private suspend fun loadSpotInternal(spot: SurfSpotItem) {
        try {
            repository.resetStale()
            // La bouée se charge à part : une panne du relais ne retarde jamais les prévisions.
            buoyReading = null
            observedNow = null
            modelPreview = null
            scope.launch { buoyReading = runCatching { repository.fetchBuoyReading(spot.latitude, spot.longitude) }.getOrNull() }
            scope.launch { observedNow = runCatching { repository.fetchObservedNow(spot.latitude, spot.longitude) }.getOrNull() }
            val asked = engineConfig
            val forecastResult = repository.getHybridForecast(spot.latitude, spot.longitude, asked)
            if (asked != engineConfig) return   // le modèle a changé pendant le chargement : la demande suivante est déjà partie
            offlineSinceMillis = repository.staleSinceMillis
            // Un pic du téléphone : la houle du spot de référence, corrigée par le rapport des coefficients SWAN.
            val forecast = ShoreSize.apply(spot.name, MyPeaks.adjust(spot.name, forecastResult.hourly))
            val grouped = forecast.groupBy { it.rawTime.date }

            val summaries = grouped.mapValues { (_, hours) ->
                val avgTemp = if (hours.isNotEmpty()) hours.map { it.temperature }.average().roundToInt() else 20
                DailySummaryUiModel(
                    avgFeelsLike = avgTemp,
                    avgWaterTemp = hours.mapNotNull { it.seaTemperature }.takeIf { it.isNotEmpty() }?.average()?.roundToInt()
                )
            }

            val today = nowLocalDateTime().date
            val fromDate = grouped.keys.minOrNull()?.toString() ?: today.toString()
            val toDate = grouped.keys.maxOrNull()?.toString() ?: today.plus(7, DateTimeUnit.DAY).toString()
            // Marées facultatives : un échec (API indisponible, navigateur qui bloque l'appel)
            // ne doit pas empêcher d'afficher houle et vent.
            val tidesBundle = try {
                repository.getTides(spot.latitude, spot.longitude, fromDate, toDate)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                SurfRepository.TidesBundle(emptyMap(), emptyMap())
            }

            val successState = SurfUiState.Success(
                spotName = spot.name,
                hourlyForecast = forecast,
                dailySummaries = summaries,
                dailyTides = tidesBundle.dailyByDate,
                dailySunInfo = forecastResult.dailySun,
                lastUpdatedTime = nowLocalDateTime().formatHHmm()
            )
            _uiState.value = successState
            forecastVersion++
            lastLoadedSpot = spot
            lastLoadedAt = nowLocalDateTime()
            // Journal des prévisions (gardé 14 jours) : ne doit jamais faire échouer le chargement.
            runCatching { history.record(spot.name, engineConfig, forecast, tidesBundle.dailyByDate) }
            // Ne doit jamais faire échouer le chargement (cache, widget... côté hôte).
            runCatching { onForecastLoaded(successState, tidesBundle) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {   // Throwable : sur le web, un échec réseau est une kotlin.Error, pas une Exception
            if (_uiState.value !is SurfUiState.Success) {
                _uiState.value = SurfUiState.Error("Les prévisions ne se chargent pas. Vérifie ta connexion.")
            }
        }
    }

    // Langue de l'appli (voir APP_LANGUAGES ; seul le français est traduit pour l'instant ; les autres langues viendront).
    var language by mutableStateOf((prefs.getString("app_language_v2", null) ?: defaultAppLanguage()).also { I18n.language = it })
        private set

    fun changeLanguage(code: String) {
        language = code
        I18n.language = code
        prefs.putString("app_language_v2", code)
    }

    fun changeThemeMode(mode: String) {
        themeMode = mode
        prefs.putString("theme_mode", mode)
    }

    fun changeWindUnit(unit: String) {
        windUnit = unit
        prefs.putString("wind_unit", unit)
    }

    fun toggleWeeklyCard(show: Boolean) {
        showWeeklyCard = show
        prefs.putBoolean("show_weekly_card", show)
    }

    fun toggleDailyTimelineCard(show: Boolean) {
        showDailyTimelineCard = show
        prefs.putBoolean("show_daily_timeline_card", show)
    }

    fun changeDisplaySize(size: String) {
        displaySize = if (size in listOf("normal", "large", "xlarge")) size else "normal"
        prefs.putString("display_size", displaySize)
    }

    fun cycleDisplaySize() = changeDisplaySize(when (displaySize) { "normal" -> "large"; "large" -> "xlarge"; else -> "normal" })


    fun changeWeeklyDensity(density: Int) {
        weeklyDensity = density.coerceIn(1, 3)
        prefs.putInt("weekly_density", weeklyDensity)
    }

    fun changeWeeklyWindMode(mode: String) {
        weeklyWindMode = mode
        prefs.putString("weekly_wind_mode", mode)
    }

    // Mon profil : le badge « Recommandé » reste tant que l'utilisateur n'a rien réglé dans sa page.
    var profileReviewed by mutableStateOf(prefs.getBoolean("profile_reviewed_v1", false))
        private set

    fun markProfileReviewed() {
        if (profileReviewed) return
        profileReviewed = true
        prefs.putBoolean("profile_reviewed_v1", true)
    }

    // Mon matériel : âge (facultatif) et poids (kg), 0 = non renseigné. Restent sur l'appareil. La forme physique vient de
    // la réponse « Tu t'entraînes en dehors du surf ? » du questionnaire de niveau.
    var body by mutableStateOf(
        BodyState(
            ageYears = prefs.getInt("body_age", 0),
            weightKg = prefs.getInt("body_weight_kg", 0),
            fitness = fitnessFromTraining(parseLevelAnswers(prefs.getString("level_answers_v1", "") ?: "")?.training)
        )
    )
        private set

    fun changeBody(newBody: BodyState) {
        body = newBody.copy(fitness = body.fitness)
        prefs.putInt("body_age", newBody.ageYears)
        prefs.putInt("body_weight_kg", newBody.weightKg)
    }

    // Tant que le profil n'est pas renseigné, un message cliquable remplace le « Meilleur créneau » de l'écran
    // principal. « Plus tard » le masque pour la session ; il revient à l'ouverture suivante.
    private var profileNudgeHidden by mutableStateOf(false)
    val showProfileNudge: Boolean get() = !profileReviewed && !profileNudgeHidden

    fun hideProfileNudge() {
        profileNudgeHidden = true
    }

    // Réponses de l'étape « Tes notes » de l'assistant de profil (« indice:réponse,… »), qui pèsent sur les notes.
    var exampleAnswers by mutableStateOf(prefs.getString("example_answers", "") ?: "")
        private set

    fun changeExampleAnswers(serialized: String) {
        exampleAnswers = serialized
        prefs.putString("example_answers", serialized)
        markProfileReviewed()
    }

    // Profil Personnalisé gardé à part : passer sur Débutant (pour montrer à un élève) ne l'efface pas.
    var customProfile by mutableStateOf(
        (prefs.getString("custom_profile", "") ?: "").ifBlank { if (isCustomLevel(surferLevel)) surferLevel else "" }
    )
        private set

    fun saveCustomProfile(serialized: String) {
        customProfile = serialized
        prefs.putString("custom_profile", serialized)
    }

    fun changeSurferLevel(level: String) {
        surferLevel = level
        prefs.putString("surfer_level", level)
    }

    // Questionnaire de niveau (voir LevelQuestionnaire.kt) : les réponses, le décalage choisi par le surfeur
    // (une marche en dessous / au-dessus) et les trois réponses de tolérance, qui ne changent pas le niveau.
    var levelAnswers by mutableStateOf(parseLevelAnswers(prefs.getString("level_answers_v1", "") ?: ""))
        private set
    var levelShift by mutableStateOf(prefs.getInt("level_shift_v1", 0))
        private set
    var tolerance by mutableStateOf((prefs.getString("tolerance_v1", "") ?: "").split(",").mapNotNull { it.toIntOrNull() })
        private set

    /** Tolérance du jour : -1 Prudent, 0 Normal, 1 Motivé (départ : les trois réponses de tolérance du questionnaire). */
    var toleranceMode by mutableIntStateOf(
        prefs.getInt("tolerance_mode_v1", 99).let { if (it in -1..1) it else toleranceFromAnswers(tolerance) }.also { ToleranceSettings.mode = it }
    )
        private set

    fun setTolerance(mode: Int) {
        toleranceMode = mode.coerceIn(-1, 1)
        ToleranceSettings.mode = toleranceMode
        prefs.putInt("tolerance_mode_v1", toleranceMode)
    }

    fun cycleTolerance() {
        toleranceMode = ToleranceSettings.next(toleranceMode)
        ToleranceSettings.mode = toleranceMode
        prefs.putInt("tolerance_mode_v1", toleranceMode)
    }

    private fun toleranceFromAnswers(t: List<Int>): Int {
        if (t.isEmpty()) return 0
        val mean = t.average()
        return when { mean < 0.67 -> 1; mean > 1.33 -> -1; else -> 0 }
    }

    /** Le résultat du questionnaire (null tant qu'il n'a pas été fait). */
    val levelResult: LevelResult? get() = levelAnswers?.let { computeLevel(it, levelShift) }

    /** Enregistre le questionnaire : le niveau du moteur devient celui du résultat. */
    fun saveLevelQuestionnaire(answers: LevelAnswers, shift: Int, tol: List<Int>) {
        levelAnswers = answers
        levelShift = shift
        tolerance = tol
        prefs.putString("level_answers_v1", answers.serialize())
        prefs.putInt("level_shift_v1", shift)
        prefs.putString("tolerance_v1", tol.joinToString(","))
        toleranceMode = toleranceFromAnswers(tol)
        ToleranceSettings.mode = toleranceMode
        prefs.putInt("tolerance_mode_v1", toleranceMode)
        body = body.copy(fitness = fitnessFromTraining(answers.training))
        changeSurferLevel(computeLevel(answers, shift).levelKey)
        markProfileReviewed()
    }

    fun toggleSurfCard(show: Boolean) {
        showSurfCard = show
        prefs.putBoolean("show_surf_card", show)
    }

    fun toggleWindCard(show: Boolean) {
        showWindCard = show
        prefs.putBoolean("show_wind_card", show)
    }

    fun toggleWeatherCard(show: Boolean) {
        showWeatherCard = show
        prefs.putBoolean("show_weather_card", show)
    }

    fun toggleHourlyCard(show: Boolean) {
        showHourlyCard = show
        prefs.putBoolean("show_hourly_card", show)
    }

    fun moveCardUp(cardKey: String) {
        val index = cardsOrder.indexOf(cardKey)
        if (index > 0) {
            cardsOrder.removeAt(index)
            cardsOrder.add(index - 1, cardKey)
            prefs.putString("cards_order", cardsOrder.joinToString(","))
        }
    }

    fun moveCardDown(cardKey: String) {
        val index = cardsOrder.indexOf(cardKey)
        if (index in 0 until cardsOrder.size - 1) {
            cardsOrder.removeAt(index)
            cardsOrder.add(index + 1, cardKey)
            prefs.putString("cards_order", cardsOrder.joinToString(","))
        }
    }

    fun isCardCollapsed(cardKey: String): Boolean = collapsedCards[cardKey] ?: false

    fun toggleCardCollapsed(cardKey: String) {
        collapsedCards[cardKey] = !(collapsedCards[cardKey] ?: false)
        prefs.putString("collapsed_cards", collapsedCards.filterValues { it }.keys.joinToString(","))
    }

    fun loadForecastHistory(): List<ForecastHistoryStore.Snapshot> =
        runCatching { history.load() }.getOrDefault(emptyList())

    /** Conditions gardées pour un jour passé (journal de bord J-1/J-2), ou null. */
    // « Tu as surfé ? » : le jour déjà traité (noté ou écarté), pour ne pas redemander.
    var surfedAskDismissed by mutableStateOf(prefs.getString("surfed_ask_dismissed", "") ?: "")
        private set

    fun dismissSurfedAsk(date: LocalDate) {
        surfedAskDismissed = date.toString()
        prefs.putString("surfed_ask_dismissed", surfedAskDismissed)
    }

    // Carte « Où surfer ? » : la semaine de chaque spot montré, avec le chiffre de chaque modèle, gardée 30 min.
    private val mapScans = mutableStateMapOf<String, Pair<Long, List<HourlyUiModel>>>()
    private val mapScansPending = mutableSetOf<String>()
    var mapScansFailed by mutableStateOf(false)
        private set

    fun mapHours(name: String): List<HourlyUiModel>? = mapScans[name]?.second

    /** Charge la semaine de spots du catalogue pour la carte « Où surfer ? » ; même calcul que l'écran principal. */
    @OptIn(kotlin.time.ExperimentalTime::class)
    fun loadMapSpots(names: List<String>) {
        val nowMs = kotlin.time.Clock.System.now().toEpochMilliseconds()
        val wanted = names.distinct()
            .filter { it !in mapScansPending && mapScans[it]?.let { s -> nowMs - s.first > SPOT_SCAN_MS } != false }
            .mapNotNull { name -> SurfDatabase.findSpotByName(name)?.copy(name = name) }
        if (wanted.isEmpty()) return
        mapScansPending.addAll(wanted.map { it.name })
        scope.launch {
            val asked = engineConfig
            try {
                for (batch in shareScanPoints(wanted).chunked(SPOT_SCAN_BATCH)) {
                    val members = batch.flatten()
                    val fetched = runCatching {
                        repository.fetchRegionScan(
                            members.map { it.latitude to it.longitude }, allWindModels = true, config = asked,
                            shareKm = SPOT_SHARE_KM, extraWind = listOf("ICON" to "icon_seamless")
                        )
                    }.getOrNull()
                    if (asked != engineConfig) return@launch
                    mapScansFailed = fetched?.any { it != null } != true
                    members.forEachIndexed { i, spot ->
                        fetched?.getOrNull(i)?.let { mapScans[spot.name] = nowMs to ShoreSize.apply(spot.name, MyPeaks.adjust(spot.name, it)) }
                    }
                }
            } finally {
                if (asked == engineConfig) mapScansPending.removeAll(wanted.map { it.name }.toSet())
            }
        }
    }

    /** Les conditions d'un jour passé que l'appli n'a pas gardées : cherchées chez Open-Meteo (spot du catalogue). */
    suspend fun fetchPastConditions(spotName: String, date: LocalDate): Pair<List<HourlyUiModel>, DailyTideInfo?>? {
        val spot = SurfDatabase.findSpotByName(spotName) ?: return null
        val past = repository.fetchPastDay(spot.latitude, spot.longitude, date) ?: return null
        return ShoreSize.apply(spot.name, past.first) to past.second
    }

    fun pastConditions(spotName: String, date: LocalDate): Pair<List<HourlyUiModel>, DailyTideInfo?>? =
        runCatching { history.conditionsFor(spotName, date) }.getOrNull()

    fun addQuiverBoard(
        model: String,
        family: String,
        lengthLitrage: String,
        finSetup: String,
        volumeL: Double? = null,
        volumeEstimated: Boolean = false
    ) {
        val dao = sessionLogStore ?: return
        scope.launch {
            dao.insertQuiverBoard(
                QuiverBoard(
                    model = model, family = family, lengthLitrage = lengthLitrage, finSetup = finSetup,
                    volumeL = volumeL, volumeEstimated = volumeEstimated
                )
            )
        }
    }

    fun updateSession(session: SurfSession) {
        val dao = sessionLogStore ?: return
        scope.launch { runCatching { dao.updateSession(session) } }
    }

    fun deleteSession(sessionId: Long) {
        val dao = sessionLogStore ?: return
        scope.launch { runCatching { dao.deleteSession(sessionId) } }
    }

    fun updateQuiverBoard(board: QuiverBoard) {
        val dao = sessionLogStore ?: return
        scope.launch { runCatching { dao.updateQuiverBoard(board) } }
    }

    /** Retire une planche du matériel. Jamais utilisée : supprimée pour de bon ; déjà utilisée : cachée, et gardée dans le journal. */
    fun deleteQuiverBoard(board: QuiverBoard) {
        val dao = sessionLogStore ?: return
        scope.launch {
            try {
                dao.deleteQuiverBoard(board)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                // Planche utilisée par une session (clé étrangère) : on la retire du matériel sans toucher au journal.
                val hidden = archivedBoardIds.value + board.id
                archivedBoardIds.value = hidden
                prefs.putString("archived_boards", hidden.joinToString(","))
            }
        }
    }

    fun addMicroSpot(parentSpotName: String, name: String) {
        val dao = sessionLogStore ?: return
        // Le magasin refuse lui-même un deuxième pic du même nom sur un spot.
        scope.launch { dao.insertMicroSpot(MicroSpot(parentSpotName = parentSpotName, name = name)) }
    }

    fun updateMicroSpot(spot: MicroSpot) {
        val dao = sessionLogStore ?: return
        scope.launch { dao.updateMicroSpot(spot) }
    }

    fun logSurfSession(
        date: LocalDate,
        startMinutes: Int,
        endMinutes: Int,
        microSpotId: Long,
        quiverId: Long,
        rating: Int,
        comment: String?,
        mediaUri: String?,
        // null : jour sans prévision gardée, la session est enregistrée sans conditions.
        hourlyModel: HourlyUiModel?,
        tideInfo: DailyTideInfo?,
        forecastScore: Int? = null
    ) {
        val dao = sessionLogStore ?: return
        scope.launch {
            val snapshot = if (hourlyModel == null) ConditionSnapshot(
                energyKj = 0, waveHeight = 0.0, wavePeriod = 0.0, waveDirection = 0, windSpeedKmh = 0, windDirection = 0,
                tideCoeff = null, isNearHighTide = false, tidePhase = null, forecastScore = null
            ) else ConditionSnapshot(
                energyKj = hourlyModel.energyKj,
                waveHeight = (hourlyModel.waveHeight * 100).roundToInt() / 100.0,
                shoreHeight = hourlyModel.shoreHeight?.let { (it * 100).roundToInt() / 100.0 },
                wavePeriod = (hourlyModel.wavePeriod * 10).roundToInt() / 10.0,
                waveDirection = hourlyModel.waveDirection.roundToInt(),
                // Le vent ressenti (rafales comprises), comme partout dans l'appli ; les sessions d'avant gardent le vent moyen.
                windSpeedKmh = effectiveWindKmh(hourlyModel).roundToInt(),
                windDirection = SurfUnitsHelper.cardinalToDegrees(hourlyModel.windDirectionStr).roundToInt(),
                tideCoeff = tideInfo?.coefficient,
                isNearHighTide = isNearHighTide(hourlyModel, tideInfo),
                tidePhase = tidePhaseAt(hourlyModel.rawTime.time, tideInfo),
                forecastScore = forecastScore,
                tideNextHigh = nextTideAfter(tideInfo, (startMinutes + endMinutes) / 2)?.first,
                tideNextMin = nextTideAfter(tideInfo, (startMinutes + endMinutes) / 2)?.second
            )
            dao.logSession(
                startTime = LocalDateTime(date, LocalTime(startMinutes.coerceIn(0, 1439) / 60, startMinutes.coerceIn(0, 1439) % 60)).toEpochMillis(),
                endTime = LocalDateTime(date, LocalTime(endMinutes.coerceIn(0, 1439) / 60, endMinutes.coerceIn(0, 1439) % 60)).toEpochMillis(),
                microSpotId = microSpotId,
                quiverId = quiverId,
                condition = snapshot,
                rating = rating,
                comment = comment,
                mediaUri = mediaUri
            )
        }
    }

    fun dismissPopupError() {
        val current = _uiState.value
        if (current is SurfUiState.Success) {
            _uiState.value = current.copy(popupError = null)
        }
    }

    companion object {
        private const val RESUME_REFRESH_AFTER_MINUTES = 15
        const val LIVE_CACHE_MS = 15 * 60 * 1000L
        const val DEFAULT_COLLAPSED_CARDS = "surf,wind,weather,hourly"
        val DEFAULT_CARDS_ORDER = listOf("weekly", "dailyTimeline", "surf", "wind", "weather", "hourly")
    }
}

/**
 * La vue à l'ouverture (1 : Nouveau, 0 : Classique). La vue Nouveau est mise une fois pour tout le monde, installations
 * anciennes comprises (demande du propriétaire) ; ensuite le choix fait dans les réglages est gardé.
 */
internal fun startView(prefs: KeyValueStore): Int {
    if (!prefs.getBoolean("new_view_for_all", false)) {
        prefs.putInt("simple_view", 1)
        prefs.putBoolean("new_view_for_all", true)
    }
    return prefs.getInt("simple_view", 1)
}
