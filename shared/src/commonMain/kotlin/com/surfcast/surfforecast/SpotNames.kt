package com.surfcast.surfforecast

private val PARENTHESES = Regex("\\s*\\([^)]*\\)")

/**
 * Le nom d'un spot tel qu'on l'affiche : sans parenthèse. Affichage seulement : les noms enregistrés (favoris, carnet,
 * catalogue) ne changent pas, c'est toujours eux qu'on passe aux fonctions.
 */
fun spotLabel(name: String): String = name.replace(PARENTHESES, "").trim().ifEmpty { name }
