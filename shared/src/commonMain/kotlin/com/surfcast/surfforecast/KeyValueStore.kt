package com.surfcast.surfforecast

/**
 * Stockage clé/valeur persistant, équivalent multiplateforme des SharedPreferences
 * "surf_prefs" d'app/ : SharedPreferences sur Android, NSUserDefaults sur iOS.
 * Les clés sont les mêmes que côté Android pour garder les réglages existants.
 */
interface KeyValueStore {
    fun getString(key: String, default: String?): String?
    fun putString(key: String, value: String?)
    fun getInt(key: String, default: Int): Int
    fun putInt(key: String, value: Int)
    fun getBoolean(key: String, default: Boolean): Boolean
    fun putBoolean(key: String, value: Boolean)
    fun contains(key: String): Boolean
    fun remove(key: String)
}

/** Implémentation en mémoire (tests, aperçus). */
class InMemoryKeyValueStore : KeyValueStore {
    private val values = mutableMapOf<String, Any?>()

    override fun getString(key: String, default: String?): String? =
        if (key in values) values[key] as String? else default

    override fun putString(key: String, value: String?) {
        if (value == null) values.remove(key) else values[key] = value
    }

    override fun getInt(key: String, default: Int): Int = values[key] as? Int ?: default
    override fun putInt(key: String, value: Int) { values[key] = value }
    override fun getBoolean(key: String, default: Boolean): Boolean = values[key] as? Boolean ?: default
    override fun putBoolean(key: String, value: Boolean) { values[key] = value }
    override fun contains(key: String): Boolean = key in values
    override fun remove(key: String) { values.remove(key) }
}

private inline fun <reified T : Enum<T>> safeEnumValueOf(name: String?, default: T): T =
    name?.let { runCatching { enumValueOf<T>(it) }.getOrNull() } ?: default

private inline fun <reified T : Enum<T>> safeEnumValueOf(name: String?): T? =
    name?.let { runCatching { enumValueOf<T>(it) }.getOrNull() }

/** Comme loadEngineConfigFromPrefs d'app/ : une valeur corrompue retombe sur le défaut. */
fun loadEngineConfigFromPrefs(prefs: KeyValueStore): ForecastEngineConfig {
    val config = ForecastEngineConfig(
        shortTermWeather = safeEnumValueOf(prefs.getString("short_weather", null), WeatherModel.AROME),
        shortTermWave = safeEnumValueOf(prefs.getString("short_wave", null), WaveModel.MFWAM),
        longTermWeather = safeEnumValueOf(prefs.getString("long_weather", null), WeatherModel.ECMWF_IFS),
        longTermWave = safeEnumValueOf(prefs.getString("long_wave", null), WaveModel.ECMWF_WAM),
        consensus = prefs.getBoolean("wave_consensus", true),
        site = safeEnumValueOf<ForecastSite>(prefs.getString("forecast_site", null))
    )
    val wave = safeEnumValueOf<WaveModel>(prefs.getString("perso_wave", null))
    val perso = if (config.site != null) null
        else if (wave != null) PersoModels(wave, safeEnumValueOf(prefs.getString("perso_wind", null), PersoWind.METEO_FRANCE))
        // L'ancien choix à la main (« Sources des prévisions », retiré) devient « Perso ».
        else if (config != ForecastEngineConfig()) PersoModels(
            config.shortTermWave,
            when (config.shortTermWeather) {
                WeatherModel.GFS -> PersoWind.GFS
                WeatherModel.ECMWF_IFS -> PersoWind.ECMWF
                else -> PersoWind.METEO_FRANCE
            }
        ) else null
    return if (perso == null) config else ForecastEngineConfig(perso = perso)
}
