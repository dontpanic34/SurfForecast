package com.surfcast.surfforecast

/** Les règles d'« Où surfer ? » : quand le proposer de soi-même, et quand ailleurs vaut le déplacement. La carte est dans WhereMapPage.kt. */
object WhereToSurf {
    /** Ça « vaut le déplacement » si ailleurs est au moins à [MOVE_MIN_STARS] et gagne [MOVE_GAIN_STARS] sur ici (1,5 depuis le 13 novembre). */
    const val MOVE_MIN_STARS = 3.0f
    const val MOVE_GAIN_STARS = 1.5f

    /** Le point orange d'« Où surfer ? » apparaît quand au moins [NEEDED_DAYS] jours de la semaine sont sous [LOW_STARS] étoiles. */
    const val LOW_STARS = 2.0f
    const val NEEDED_DAYS = 3

    fun needsWhereToSurf(stars: List<Float?>): Boolean = stars.count { it != null && it < LOW_STARS } >= NEEDED_DAYS
}
