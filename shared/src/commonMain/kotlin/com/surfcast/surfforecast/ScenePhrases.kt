package com.surfcast.surfforecast

import kotlin.math.abs

/**
 * Les deux lignes de la carte au-dessus de la 3D (docs/maquettes/phrases-2.md) : le ressenti, puis « houle · vent », sans chiffres.
 * La variante de la première ligne change selon le jour ([day]), jamais selon l'heure.
 */
internal data class ScenePhrase(val feel: String, val detail: String)

internal val FEELS: Map<String, List<String>> = mapOf(
    "parfait" to listOf("C'est calé, fonce !", "C'est le jour, fonce !"),
    "tresbon" to listOf("Y a bon, c'est bien propre !", "Y a bon, file à l'eau !"),
    "bon" to listOf("Y a de quoi s'amuser !", "Y a moyen de se faire plaisir !"),
    "correct" to listOf("Ça se tente !", "Ça peut le faire !"),
    "petit" to listOf("Petit jour, à jauger sur place", "Petit jour, profite de la glisse !"),
    "mou" to listOf("Va falloir pomper !", "Ça manque de jus !"),
    "flat" to listOf("Va pêcher !", "Sors la canne à pêche !"),
    "onshore" to listOf("Y a de la taille, mais c'est le chantier !", "De la houle, mais le vent gâche tout !"),
    "travers" to listOf("Dommage pour le vent !", "Le vent casse l'ambiance !"),
    "offshore" to listOf("C'est propre, mais ça souffle !", "Propre, mais accroche-toi au take-off !"),
    "gros" to listOf("Ça envoie du lourd !", "C'est du sérieux aujourd'hui !"),
    "tropgros" to listOf("Ça risque d'être chaud pour toi !", "Un peu gros pour toi aujourd'hui !"),
    "tempete" to listOf("Aujourd'hui, c'est canapé !", "Tempête, on reste au chaud !"),
    "orage" to listOf("Orage, reste au sec !", "Ça tonne, on n'y va pas !"),
    "bof" to listOf("Pas terrible aujourd'hui", "Rien d'excitant aujourd'hui"),
)

/** Force de la gêne du vent : -1 aucune, 0 un peu, 1 nettement, 2 fort, 3 très fort. */
private fun windTrouble(v: Int, t: String): Int = when (t) {
    "offshore" -> listOf(25, 35, 50, 65); "onshore", "side-on" -> listOf(8, 14, 24, 45); else -> listOf(10, 18, 28, 48)
}.count { v >= it } - 1

internal fun scenePhrase(h: HourlyUiModel, band: ScoreBand, why: String, beachFacing: Int?, day: Int): ScenePhrase {
    val size = h.waveHeight; val p = h.wavePeriod; val v = windFeelKmh(h); val g = h.windGustKmh
    val t = windCategoryFor(h.windDirectionStr, beachFacing)
    val calm = v < 5
    // Note : 0 Mauvais, 1 Médiocre, 2 à part, 3 Correct, 4 Bon, 5 Très bon, 6 Parfait.
    val n = when (band) {
        ScoreBand.AVOID -> 0; ScoreBand.POOR, ScoreBand.TOO_WINDY -> 1; ScoreBand.FAIR -> 3
        ScoreBand.GOOD -> 4; ScoreBand.VERY_GOOD -> 5; ScoreBand.EXCELLENT -> 6; else -> 2
    }
    // Ce qui pèse le plus, d'après la note (whyFor), et la force de cette gêne.
    var f = windTrouble(v, t)
    val cause = when {
        size < 0.4 || why == WHY_FLAT -> "flat"
        why == WHY_MASSIVE -> "massif"
        why == WHY_TOO_BIG -> "tropgros"
        why == WHY_TOO_HOLLOW -> "creux"
        why.startsWith("Gros") -> "gros"
        why == WHY_SHELTERED -> "abrite"
        why == WHY_TOO_SMALL || why == "Taille un peu juste" -> if (band == ScoreBand.TOO_SMALL || size < 0.8) "petit" else "taille"
        why == WHY_WIND_MEMORY -> "avant"
        "clapot" in why -> "clapot" // jamais écrit dans la phrase : il se lit en touchant la houle
        "afales" in why -> "rafales"
        why.startsWith("Houle trop courte") || why.startsWith("Houle un peu courte") -> if (n < 4) "courte" else ""
        why == "Houle de travers" -> "travers"
        why == "Bonne taille, vent propre" -> ""
        else -> { f = when { "très fort" in why -> 3; "un peu fort" in why || "dégrade" in why -> 1; "fort" in why -> 2; else -> 0 }; "vent" }
    }
    val shore = h.shoreHeight ?: SwellAtShoreCalc.compute(size, p, ShoreType.GENTLE).seriesHeight
    val clean = calm || t == "offshore"
    val storm = g >= STORM_GUST
    val storms = h.weatherCode >= 95
    val windy = (cause == "vent" || (cause == "petit" && f > 0)) && n < 4 && f >= 0
    val key = when {
        storm -> "tempete"
        storms -> "orage"
        cause == "flat" -> "flat"
        cause == "massif" || cause == "tropgros" -> "tropgros"
        cause == "creux" || cause == "gros" -> if (t == "onshore" && v >= 14) "onshore" else "gros"
        windy && t == "offshore" -> "offshore"
        windy && (t == "onshore" || (t == "side-on" && f >= 2)) && shore >= 1.1 -> "onshore"
        windy -> "travers"
        cause == "petit" -> "petit"
        cause == "courte" -> "mou"
        n == 6 -> "parfait"
        n == 5 -> if (clean) "tresbon" else "bon"
        n == 4 -> "bon"
        n == 3 -> "correct"
        else -> "bof"
    }
    val feel = FEELS.getValue(key).let { it[abs(day) % it.size] }
    val body = SwellAtShoreCalc.bodyWord(shore).substringBefore(",")
    val nature = if (p < 8) ", molles" else if (p >= 12 && shore >= 1.1 && shore < 2.5) ", puissantes" else ""
    val wave = when {
        size < 0.4 -> "Houle quasi inexistante"
        storm || cause == "massif" -> "Houle massive"
        key == "tropgros" -> if (p >= 12) "Grosse houle, longue période" else "Grosse houle"
        cause == "abrite" -> "Spot abrité de la houle"
        cause == "travers" -> "Houle mal orientée pour le spot"
        cause == "courte" -> "Houle courte, vagues molles"
        shore < 0.8 -> "Petites vagues $body"
        n == 6 && p >= 12 && clean -> "Belles lignes, vagues puissantes"
        cause == "vent" && t == "offshore" && p >= 12 -> "Belles lignes"
        else -> "Vagues $body$nature"
    }
    val name = when (t) { "offshore" -> "Offshore"; "onshore" -> "Onshore"; "side-off" -> "Side-off"; "side-on" -> "Side-on"; else -> "Vent de travers" }
    val force = when { v < 12 -> " léger"; v < 20 -> " modéré"; v < 30 -> " soutenu"; v < 45 -> " fort"; t == "onshore" -> " violent"; else -> " très fort" }
    var wind = if (calm) "Glassy" else name + force
    val gusty = !calm && (cause == "rafales" || g - v >= 15)
    if (gusty) wind += if (v >= 30) " et rafaleux" else ", rafales"
    if (cause == "avant") wind += ", mer encore agitée"
    else if (!calm && !gusty && (t == "onshore" || t == "side-on")) wind += if (v >= 45) ", mer démontée" else if (v >= 20) ", mer hachée" else ""
    if (storm && !calm) wind = name + if (t == "onshore") " violent, mer démontée" else " très fort et rafaleux"
    // Toujours sur une ligne : on enlève les précisions, jamais la taille ni le type de vent.
    var line = "$wave · $wind"
    fun drop(max: Int, vararg cuts: String) { if (line.length > max) for (c in cuts) line = line.replace(c, "") }
    drop(50, ", mer hachée", ", mer démontée")
    drop(50, ", puissantes", ", vagues puissantes", " pour le spot", ", longue période")
    drop(62, " et rafaleux", ", rafales", " encore", ", molles")
    return ScenePhrase(feel, line)
}
