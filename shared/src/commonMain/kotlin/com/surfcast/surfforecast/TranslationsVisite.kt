package com.surfcast.surfforecast

// Traductions de la refonte, lot 6 (visite guidée). « Passer » et « Suivant » existaient déjà.
private fun t(en: String, de: String, nl: String, es: String) = listOf(en, de, nl, es)

internal val TR_PART_VISITE: Map<String, List<String>> = mapOf(
    "Tes spots" to t("Your spots", "Deine Spots", "Jouw spots", "Tus spots"),
    "Touche un nom. La loupe pour en chercher un." to t("Tap a name. Use the magnifier to find one.", "Tippe auf einen Namen. Mit der Lupe suchst du einen.", "Tik op een naam. Met het vergrootglas zoek je er een.", "Toca un nombre. Con la lupa buscas uno."),
    "La webcam" to t("The webcam", "Die Webcam", "De webcam", "La webcam"),
    "Le spot en direct." to t("The spot, live.", "Der Spot live.", "De spot live.", "El spot en directo."),
    "La scène" to t("The scene", "Die Szene", "Het tafereel", "La escena"),
    "Vent, houle et marée à l'heure choisie. Le bouton en haut change 2D / 3D." to t("Wind, swell and tide at the chosen hour. The button at the top switches 2D / 3D.", "Wind, Dünung und Gezeiten zur gewählten Stunde. Der Knopf oben wechselt 2D / 3D.", "Wind, deining en getij op het gekozen uur. De knop bovenaan wisselt 2D / 3D.", "Viento, oleaje y marea a la hora elegida. El botón de arriba cambia 2D / 3D."),
    "La semaine" to t("The week", "Die Woche", "De week", "La semana"),
    "Touche un jour pour voir ses heures." to t("Tap a day to see its hours.", "Tippe auf einen Tag, um seine Stunden zu sehen.", "Tik op een dag om de uren te zien.", "Toca un día para ver sus horas."),
    "Le carnet" to t("The logbook", "Das Logbuch", "Het logboek", "El diario"),
    "Note ta session : l'appli garde les conditions." to t("Log your session: the app keeps the conditions.", "Trag deine Session ein: Die App behält die Bedingungen.", "Noteer je sessie: de app bewaart de omstandigheden.", "Apunta tu sesión: la app guarda las condiciones."),
    "C'est parti" to t("Let's go", "Los geht's", "Aan de slag", "¡Vamos!")
)
