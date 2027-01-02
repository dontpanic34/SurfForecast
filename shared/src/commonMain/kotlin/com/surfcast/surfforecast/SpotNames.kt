package com.surfcast.surfforecast

private val PARENTHESES = Regex("\\s*\\([^)]*\\)")

/**
 * Le nom d'un spot tel qu'on l'affiche : sans parenthèse. Affichage seulement : les noms enregistrés (favoris, carnet,
 * catalogue) ne changent pas, c'est toujours eux qu'on passe aux fonctions.
 */
fun spotLabel(name: String): String = name.replace(PARENTHESES, "").trim().ifEmpty { name }

/** Les noms du catalogue qui portent une parenthèse. */
private val BRACKETED: List<String> by lazy { SurfDatabase.getAllSpots().map { it.name }.filter { '(' in it } }

/**
 * Un texte affiché qui cite des spots (« Nom : 1,2 m ») : leurs noms y perdent leur parenthèse ; les autres parenthèses du
 * texte restent. Appelé par le `Text` du paquet, il couvre les favoris, le carnet et les phrases sans toucher à chaque écran.
 */
fun labelSpots(text: String): String {
    if ('(' !in text) return text
    var out = text
    for (name in BRACKETED) if (name in out) out = out.replace(name, spotLabel(name))
    // Les pics du téléphone : leur nom est choisi par le surfeur.
    for (peak in MyPeaks.items) if ('(' in peak.name && peak.name in out) out = out.replace(peak.name, spotLabel(peak.name))
    return out
}
