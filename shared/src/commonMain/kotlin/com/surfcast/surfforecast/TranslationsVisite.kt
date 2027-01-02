package com.surfcast.surfforecast

// Traductions des petites bulles, une par page (voir PageHint.kt).
private fun t(en: String, de: String, nl: String, es: String) = listOf(en, de, nl, es)

internal val TR_PART_VISITE: Map<String, List<String>> = mapOf(
    "La couleur suit ton niveau" to t("The colour follows your level", "Die Farbe richtet sich nach deinem Niveau", "De kleur volgt jouw niveau", "El color sigue tu nivel"),
    "Médiocre, venté" to t("Poor, windy", "Mäßig, windig", "Matig, winderig", "Mediocre, ventoso"),
    "★ : les mêmes pour tous" to t("★: the same for everyone", "★: für alle gleich", "★: voor iedereen gelijk", "★: iguales para todos"),
    "Top" to t("Top", "Top", "Top", "Top"),
    "Touche la côte ou la mer : la zone s'allume avec ses infos." to t("Tap the coast or the sea: the area lights up with its details.", "Tippe auf die Küste oder das Meer: Der Bereich leuchtet auf und zeigt seine Infos.", "Tik op de kust of de zee: het gebied licht op met zijn info.", "Toca la costa o el mar: la zona se ilumina con su información.")
)
