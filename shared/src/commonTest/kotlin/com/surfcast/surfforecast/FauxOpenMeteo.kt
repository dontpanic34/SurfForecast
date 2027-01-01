package com.surfcast.surfforecast

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.math.round

/** Un faux Open-Meteo : chaque modèle a ses propres chiffres, heure par heure, et s'arrête à l'heure voulue. */
internal class FauxOpenMeteo(
    /** Dernière heure (exclue) couverte par un modèle ; absent : toute la semaine. 0 : modèle muet. */
    private val ends: Map<String, Int> = emptyMap(),
    /** Heures sans valeur, au milieu d'un modèle. */
    private val holes: Map<String, IntRange> = emptyMap(),
    /** Modèles dont la demande échoue. */
    private val broken: Set<String> = emptySet(),
    /** Modèles dont la case la plus proche du spot est à moitié sur la terre : trois fois moins de vagues à cet endroit. */
    private val landAt: Map<String, Pair<Double, Double>> = emptyMap()
) {
    val today = LocalDate(2026, 1, 1)
    val requests = mutableListOf<String>()
    // Les demandes partent en parallèle : sans verrou, la liste en perdait une de temps en temps.
    private val verrou = Mutex()

    private fun rank(model: String) = ORDER.indexOf(model).coerceAtLeast(0)
    private fun covered(model: String, h: Int) =
        h < (ends[model] ?: DEFAULT_ENDS[model] ?: 400) && holes[model]?.contains(h) != true

    /** Une valeur reconnaissable : elle dépend du modèle et de l'heure. */
    fun value(name: String, model: String, h: Int): Double? {
        if (!covered(model, h)) return null
        val k = rank(model)
        val slow = h / 24.0
        // ECMWF ne donne que la mer totale.
        if (model == "ecmwf_wam" && ("swell" in name || "wind_wave" in name)) return null
        return when (name) {
            "wave_height" -> 1.6 + 0.17 * k + 0.1 * slow
            "wave_period" -> 8.5 + 0.4 * k + 0.1 * slow
            "wave_peak_period" -> 10.5 + 0.5 * k + 0.1 * slow
            "wave_direction" -> 280.0 + 4 * k
            "swell_wave_height" -> 1.4 + 0.15 * k + 0.08 * slow
            "swell_wave_period" -> 9.5 + 0.4 * k
            "swell_wave_peak_period" -> 11.0 + 0.5 * k + 0.1 * slow
            "swell_wave_direction" -> 285.0 + 4 * k
            "wind_wave_height" -> 0.3 + 0.03 * k
            "wind_wave_period" -> 4.0
            "wind_wave_direction" -> 250.0
            "secondary_swell_wave_height" -> 0.3 + 0.02 * k
            "secondary_swell_wave_period" -> 8.0
            "secondary_swell_wave_direction" -> 310.0
            "wind_speed_10m" -> 8.0 + 3 * k + 0.5 * (h % 24)
            "wind_direction_10m" -> 60.0 + 11 * k
            "wind_gusts_10m" -> 14.0 + 4 * k + 0.6 * (h % 24)
            "temperature_2m" -> 12.0 + k
            "weather_code" -> 2.0
            "cloudcover", "cloud_cover" -> 30.0
            "precipitation" -> 0.0
            "sea_surface_temperature" -> 13.0
            "uv_index" -> 1.0
            else -> null
        }
    }

    private val engine = MockEngine { request ->
        val p = request.url.parameters
        val models = p["models"]?.split(",") ?: listOf("best_match")
        verrou.withLock { requests += "${request.url.host} ${p["models"]} ${p["hourly"]} ${p["forecast_days"]}" }
        if (models.any { it in broken }) return@MockEngine respond("{}", HttpStatusCode.BadRequest)
        val hours = (p["forecast_days"] ?: "7").toInt() * 24
        fun column(name: String, model: String, share: Double) = (0 until hours).joinToString(",", "[", "]") { h -> value(name, model, h)?.let { if ("height" in name) it * share else it }?.let { (round(it * 1000) / 1000).toString() } ?: "null" }
        val times = (0 until hours).joinToString(",", "[", "]") { h -> "\"2026-01-${(1 + h / 24).toString().padStart(2, '0')}T${(h % 24).toString().padStart(2, '0')}:00\"" }
        fun place(lat: String, lon: String): String {
        val columns = p["hourly"].orEmpty().split(",").filter { it.isNotEmpty() }.flatMap { name ->
            models.map { m -> "\"$name${if (models.size > 1) "_$m" else ""}\":${column(name, m, if (landAt[m] == lat.toDouble() to lon.toDouble()) 0.33 else 1.0)}" }
        }
        return """{"utc_offset_seconds":3600,"hourly":{"time":$times${columns.joinToString("") { ",$it" }}},
            "daily":{"time":["2026-01-01"],"sunrise":["2026-01-01T08:40"],"sunset":["2026-01-01T17:25"]}}"""
        }
        val places = p["latitude"].orEmpty().split(",").zip(p["longitude"].orEmpty().split(",")).map { (lat, lon) -> place(lat, lon) }
        respond(if (places.size > 1) places.joinToString(",", "[", "]") else places.single(), headers = headersOf(HttpHeaders.ContentType, "application/json"))
    }

    val repository = SurfRepository(HttpClient(engine))

    suspend fun page(config: ForecastEngineConfig) = repository.getHybridForecast(45.0, -1.0, config, today).hourly
    suspend fun list(config: ForecastEngineConfig, days: Int = 7, allWinds: Boolean = true) =
        repository.fetchRegionScan(listOf(45.0 to -1.0), days = days, allWindModels = allWinds, today = today, config = config).single()!!

    companion object {
        private val ORDER = listOf(
            "best_match", "meteofrance_wave", "ecmwf_wam", "ncep_gfswave016", "ncep_gfswave025", "dwd_ewam", "dwd_gwam",
            "meteofrance_arome_france_hd", "meteofrance_arome_france", "meteofrance_arpege_europe", "ecmwf_ifs025", "ecmwf_ifs", "gfs_seamless"
        )
        private val DEFAULT_ENDS = mapOf("meteofrance_arome_france_hd" to 42, "meteofrance_arome_france" to 51, "meteofrance_arpege_europe" to 102, "dwd_ewam" to 78)
    }
}

/** L'heure [h] comptée depuis le 1er janvier 2026 à minuit. */
internal fun List<HourlyUiModel>.at(h: Int): HourlyUiModel = first { it.rawTime == LocalDateTime(2026, 1, 1 + h / 24, h % 24, 0) }
