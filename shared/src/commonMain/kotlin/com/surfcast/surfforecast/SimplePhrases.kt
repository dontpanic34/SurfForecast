package com.surfcast.surfforecast

/**
 * Affichage Simple : la phrase de l'heure remplace le titre (« Challengeant », « Bon »…), dans la couleur de la note.
 * Les 45 phrases validées par le propriétaire le 28 décembre 2026 (maquette `docs/maquettes/phrases.html`).
 * Elles partent de la phrase de la notation ([SlotRating.why]) : l'affichage Avancé et les traductions ne changent pas.
 */
fun simpleWhy(why: String, band: ScoreBand): String {
    // Rien ne gêne : une phrase par niveau (le titre les séparait).
    if (why == "Bonne taille, vent propre") return when (band) {
        ScoreBand.EXCELLENT -> "Conditions parfaites, fonce !"
        ScoreBand.VERY_GOOD -> "Très bon : bonne taille, vent propre"
        else -> why
    }
    // « Taille limite » voulait dire deux choses : trop petit pour toi (petit jour), ou une note freinée par la taille.
    if (why == WHY_TOO_SMALL) return if (band == ScoreBand.TOO_SMALL) "Trop petit pour toi" else "Trop petit pour bien marcher"
    return SIMPLE_PHRASES[why] ?: why
}

private val SIMPLE_PHRASES: Map<String, String> = buildMap {
    // Cas à part (avant, un titre à part)
    put("Creux et puissant", "Gros, creux et puissant")
    put("Gros, accessible", "Gros, adouci par l'onshore")
    put("Gros, vent de travers", "Gros, avec du vent de travers")
    put(WHY_TOO_BIG, "Trop gros pour toi, à voir sur place")
    put(WHY_SHELTERED, "Le spot ne prend pas cette houle")
    // Ce qui pèse
    put("Des rafales gênent", "Quelques rafales gênent")
    put("Rafales fortes", "Rafales fortes, ça gêne")
    put("Beaucoup de clapot", "Beaucoup de clapot, mer hachée")
    put("Houle trop courte", "Houle trop courte, vagues molles")
    put("Houle de travers", "Houle mal orientée pour le spot")
    put(WHY_WIND_MEMORY, "Mer encore agitée du vent d'avant")
    // Le vent onshore, side-on et side-off : « l'onshore abîme la vague », « ça ferme », « mer démontée ».
    for ((name, article) in listOf("Onshore" to "L'onshore", "Side-on" to "Le side-on", "Side-off" to "Le side-off")) {
        put("$name gêne un peu", "$article gêne un peu")
        put("$name dégrade la vague", "$article abîme la vague")
        put("$name fort, ça sectionne", "$name fort, ça ferme")
        put("$name très fort, c'est démonté", "$name très fort, mer démontée")
    }
    // Le vent de travers (side) : en français, « side » seul sonnait mal.
    put("Un peu de side", "Léger vent de travers")
    put("Side gêne un peu", "Le vent de travers gêne un peu")
    put("Side dégrade la vague", "Le vent de travers abîme la vague")
    put("Side fort, ça sectionne", "Fort vent de travers, ça ferme")
    put("Side très fort, c'est démonté", "Vent de travers très fort")
    // L'offshore
    put("Offshore fort", "Offshore fort, dur de rentrer")
    put("Offshore très fort", "Offshore très fort, ça souffle")
}
