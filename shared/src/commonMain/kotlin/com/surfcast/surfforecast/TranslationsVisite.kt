package com.surfcast.surfforecast

// Traductions des petites bulles, une par page (voir PageHint.kt).
private fun t(en: String, de: String, nl: String, es: String) = listOf(en, de, nl, es)

internal val TR_PART_VISITE: Map<String, List<String>> = mapOf(
    "Les couleurs suivent ton niveau." to t("The colours follow your level.", "Die Farben richten sich nach deinem Niveau.", "De kleuren volgen jouw niveau.", "Los colores siguen tu nivel."),
    "Losange : le meilleur. Étoile : ton favori. Les couleurs suivent ton niveau." to t("Diamond: the best one. Star: your favourite. The colours follow your level.", "Raute: der beste. Stern: dein Favorit. Die Farben richten sich nach deinem Niveau.", "Ruit: de beste. Ster: jouw favoriet. De kleuren volgen jouw niveau.", "Rombo: el mejor. Estrella: tu favorito. Los colores siguen tu nivel."),
    "Touche la côte ou la mer : la zone s'allume avec ses infos." to t("Tap the coast or the sea: the area lights up with its details.", "Tippe auf die Küste oder das Meer: Der Bereich leuchtet auf und zeigt seine Infos.", "Tik op de kust of de zee: het gebied licht op met zijn info.", "Toca la costa o el mar: la zona se ilumina con su información.")
)
