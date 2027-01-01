package com.surfcast.surfforecast

import androidx.compose.runtime.*

/**
 * Ce que le surfeur dit de sa pratique et de son quiver : depuis quand et à quelle fréquence il surfe, le type de planche
 * affiché dans Mon matériel et sa planche principale. Enregistré par le contrôleur ([persist]).
 */
object GearPrefs {
    var since by mutableStateOf("")
        private set
    var frequency by mutableStateOf("")
        private set
    var season by mutableStateOf("")
        private set
    /** La famille de planche dont le volume s'affiche en gros dans Matériel (« shortboard », « fish », « mid-length », « longboard ») ; vide = celle de la première planche. */
    var mainFamily by mutableStateOf("")
        private set

    /** La planche marquée « principale » (l'étoile de Mon matériel) ; null = aucune choisie. */
    var mainBoardId by mutableStateOf<Long?>(null)
        private set
    fun loadMainBoard(v: String) { mainBoardId = v.toLongOrNull() }
    fun chooseMainBoard(id: Long) { mainBoardId = id; persist("gear_main_board", id.toString()) }

    var persist: (String, String) -> Unit = { _, _ -> }

    fun loadMainFamily(v: String) { mainFamily = v }
    fun chooseMainFamily(v: String) { mainFamily = v; persist("gear_main_family", v) }

    fun load(since: String, frequency: String, season: String) {
        this.since = since; this.frequency = frequency; this.season = season
    }

    fun chooseSince(v: String) { since = v; persist("gear_since", v) }
    fun chooseFrequency(v: String) { frequency = v; persist("gear_frequency", v) }
    fun chooseSeason(v: String) { season = v; persist("gear_season", v) }
}
