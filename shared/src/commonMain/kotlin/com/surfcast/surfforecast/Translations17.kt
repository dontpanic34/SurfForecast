package com.surfcast.surfforecast

// Traductions de la refonte : les sous-pages des réglages (sources, historique, Comprendre).
private fun t(en: String, de: String, nl: String, es: String) = listOf(en, de, nl, es)

internal val TR_PART_17: Map<String, List<String>> = mapOf(
    "{0} comme le {1}" to t("{0} like {1}", "{0} wie am {1}", "{0} zoals {1}", "{0} como el {1}"),
    "Bretagne Sud" to t("South Brittany", "Südbretagne", "Zuid-Bretagne", "Bretaña sur"),
    "Bretagne Nord" to t("North Brittany", "Nordbretagne", "Noord-Bretagne", "Bretaña norte"),
    "Charentes" to t("Charentes", "Charentes", "Charentes", "Charentes"),
    "Normandie / Manche" to t("Normandy / Channel", "Normandie / Ärmelkanal", "Normandië / Kanaal", "Normandía / Canal"),
    "Méditerranée Ouest" to t("West Mediterranean", "Westliches Mittelmeer", "West-Middellandse Zee", "Mediterráneo oeste"),
    "Méditerranée Est" to t("East Mediterranean", "Östliches Mittelmeer", "Oost-Middellandse Zee", "Mediterráneo este"),
    "3 modèles de vagues" to t("3 wave models", "3 Wellenmodelle", "3 golfmodellen", "3 modelos de olas"),
    "WAVEWATCH III côtier, ± 20 %" to t("Coastal WAVEWATCH III, ± 20%", "WAVEWATCH III Küste, ± 20 %", "WAVEWATCH III kust, ± 20%", "WAVEWATCH III costero, ± 20 %"),
    "Ressenti, rafales comprises" to t("Feels-like, gusts included", "Gefühlt, Böen inbegriffen", "Gevoelswind, vlagen inbegrepen", "Sensación, rachas incluidas"),
    "Nuages ECMWF, le reste Météo-France" to t("Clouds ECMWF, the rest Météo-France", "Wolken ECMWF, Rest Météo-France", "Wolken ECMWF, de rest Météo-France", "Nubes ECMWF, el resto Météo-France"),
    "Les nuages viennent d'ECMWF. La température et la pluie, de Météo-France : AROME aujourd'hui et demain, puis ARPEGE jusqu'à environ 4 jours, puis ECMWF." to t("Clouds come from ECMWF. Temperature and rain come from Météo-France: AROME today and tomorrow, then ARPEGE up to about 4 days, then ECMWF.", "Die Wolken kommen von ECMWF. Temperatur und Regen von Météo-France: AROME heute und morgen, dann ARPEGE bis etwa 4 Tage, dann ECMWF.", "De wolken komen van ECMWF. Temperatuur en regen van Météo-France: AROME vandaag en morgen, dan ARPEGE tot ongeveer 4 dagen, daarna ECMWF.", "Las nubes vienen de ECMWF. La temperatura y la lluvia, de Météo-France: AROME hoy y mañana, luego ARPEGE hasta unos 4 días, después ECMWF."),
    "Compte dans le vent, aujourd'hui et demain" to t("Part of the wind, today and tomorrow", "Zählt beim Wind, heute und morgen", "Telt mee in de wind, vandaag en morgen", "Cuenta en el viento, hoy y mañana"),
    "La version la plus fine d'AROME. Son vent entre dans la médiane aujourd'hui et demain." to t("The finest version of AROME. Its wind is part of the median today and tomorrow.", "Die feinste Version von AROME. Ihr Wind fließt heute und morgen in den Median ein.", "De fijnste versie van AROME. De wind ervan telt vandaag en morgen mee in de mediaan.", "La versión más fina de AROME. Su viento entra en la mediana hoy y mañana."),
    "Les modèles viennent d'Open-Meteo" to t("The models come from Open-Meteo", "Die Modelle stammen von Open-Meteo", "De modellen komen van Open-Meteo", "Los modelos vienen de Open-Meteo"),
    "Un modèle qui ne couvre pas une heure est remplacé par le suivant : AROME s'arrête vers 2 jours, ARPEGE vers 4." to t("A model that doesn't cover an hour is replaced by the next one: AROME stops around 2 days, ARPEGE around 4.", "Ein Modell, das eine Stunde nicht abdeckt, wird durch das nächste ersetzt: AROME endet bei etwa 2 Tagen, ARPEGE bei etwa 4.", "Een model dat een uur niet dekt, wordt vervangen door het volgende: AROME stopt na ongeveer 2 dagen, ARPEGE na ongeveer 4.", "Un modelo que no cubre una hora se sustituye por el siguiente: AROME se detiene hacia los 2 días, ARPEGE hacia los 4."),
    "Aujourd'hui, demain" to t("Today, tomorrow", "Heute, morgen", "Vandaag, morgen", "Hoy, mañana"),
    "J+2 à J+7" to t("Day 2 to 7", "Tag 2 bis 7", "Dag 2 t/m 7", "Días 2 a 7"),
    "Vent manquant sur" to t("Wind missing for", "Wind fehlt bei", "Wind ontbreekt voor", "Falta el viento en"),
    "Le modèle américain (13 km), qui voit loin (plus d'une semaine). Avec Surflog, il compte dans le vent avec les autres modèles." to t("The American model (13 km), which sees far ahead (over a week). With Surflog, it counts in the wind along with the other models.", "Das amerikanische Modell (13 km), das weit vorausschaut (mehr als eine Woche). Bei Surflog zählt es beim Wind zusammen mit den anderen Modellen.", "Het Amerikaanse model (13 km), dat ver vooruit kijkt (meer dan een week). Bij Surflog telt het mee in de wind, samen met de andere modellen.", "El modelo estadounidense (13 km), que ve lejos (más de una semana). Con Surflog, cuenta en el viento junto con los demás modelos."),
    "c'est pourquoi Surflog le met de côté à court terme." to t("that is why Surflog sets it aside in the short term.", "deshalb lässt Surflog es kurzfristig beiseite.", "daarom laat Surflog het op korte termijn buiten beschouwing.", "por eso Surflog lo deja de lado a corto plazo."),
    "Ce que l'appli annonçait, un relevé par jour et par spot (gardé 14 jours)." to t("What the app announced, one record per day and per spot (kept 14 days).", "Was die App angekündigt hat, ein Eintrag pro Tag und Spot (14 Tage gespeichert).", "Wat de app aankondigde, één meting per dag en per spot (14 dagen bewaard).", "Lo que la app anunciaba, un registro por día y por spot (se guarda 14 días).")
)
