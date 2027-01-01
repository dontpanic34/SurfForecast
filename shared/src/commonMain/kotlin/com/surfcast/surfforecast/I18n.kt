package com.surfcast.surfforecast

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Traduction de l'interface. Le texte français sert de clé : `tr("Vent")` rend « Wind », « Wind », « Wind »…
 * selon la langue choisie ; un texte sans traduction reste en français. La langue est un état Compose :
 * les écrans qui appellent `tr()` se redessinent quand elle change.
 */
object I18n {
    var language by mutableStateOf("fr")
}

/** Ordre des traductions dans [TRANSLATIONS] : anglais, allemand, néerlandais, espagnol. */
private val LANG_INDEX = mapOf("en" to 0, "de" to 1, "nl" to 2, "es" to 3)

fun tr(fr: String): String {
    val i = LANG_INDEX[I18n.language] ?: return fr
    // Traduction absente pour cette langue : l'anglais à la place du français.
    TRANSLATIONS[fr]?.let { v -> (v.getOrNull(i)?.takeIf { it.isNotBlank() } ?: v.getOrNull(0)?.takeIf { it.isNotBlank() })?.let { return it } }
    return translateByFragments(fr, I18n.language, i)
}

private val cache = HashMap<String, String>()

/**
 * Texte composé (« houle qui monte de 1,2 m à 1,8 m ») : on remplace les morceaux français connus (les plus longs d'abord)
 * et, en anglais, la virgule décimale devient un point.
 */
private fun translateByFragments(text: String, lang: String, i: Int): String {
    if (text.length < 3 || text.none { it.isLetter() }) return text
    val key = lang + "|" + text
    cache[key]?.let { return it }
    var out = text
    for (f in FRAGMENTS) {
        var from = 0
        while (true) {
            val at = out.indexOf(f.fr, from)
            if (at < 0) break
            val end = at + f.fr.length
            val okBefore = !f.fr.first().isLetter() || at == 0 || !out[at - 1].isLetter()
            val okAfter = !f.fr.last().isLetter() || end >= out.length || !out[end].isLetter()
            val rep = f.tr.getOrNull(i)?.takeIf { it.isNotBlank() } ?: f.tr.getOrNull(0)
            if (okBefore && okAfter && !rep.isNullOrEmpty()) {
                out = out.substring(0, at) + rep + out.substring(end)
                from = at + rep.length
            } else from = at + 1
        }
    }
    // « 1,2 m à 1,8 m » : le « à » entre deux valeurs.
    val to = listOf("to", "bis", "tot", "a")[i]
    out = RANGE_A.replace(out) { it.groupValues[1] + " " + to + " " + it.groupValues[2] }
    if (lang == "en") out = DECIMAL_COMMA.replace(out) { it.groupValues[1] + "." + it.groupValues[2] }
    if (cache.size > 4000) cache.clear()
    cache[key] = out
    return out
}

private val RANGE_A = Regex("(\\d[^\\s]*(?: m| s| km/h| kJ| h)?) à (\\d)")

private val DECIMAL_COMMA = Regex("(\\d),(\\d)")

private class Fragment(val fr: String, val tr: List<String>)

/** Morceaux traduisibles à l'intérieur d'un texte composé : les textes de plus d'un mot (ou en minuscules), plus les morceaux de FRAGMENT_TRANSLATIONS. */
private val FRAGMENTS: List<Fragment> by lazy {
    val all = HashMap<String, List<String>>()
    for ((k, v) in TRANSLATIONS) {
        val t = k.trim()
        if (t.length >= 4 && (t.contains(' ') || t.first().isLowerCase()) && v.size == 4) if (t !in all) all[t] = v
    }
    for ((k, v) in FRAGMENT_TRANSLATIONS) all[k] = v
    all.map { Fragment(it.key, it.value) }.sortedByDescending { it.fr.length }
}

/** Comme [tr], avec des valeurs à la place de {0}, {1}… (l'ordre des mots change d'une langue à l'autre). */
fun tr(fr: String, vararg args: Any): String {
    var s = tr(fr)
    args.forEachIndexed { i, a -> s = s.replace("{$i}", a.toString()) }
    return s
}

/** Textes sans traduction, pour les tests : un français devenu introuvable se voit tout de suite. */
internal fun missingTranslations(): List<String> =
    TRANSLATIONS.filterValues { it.size != 4 || it.any { t -> t.isBlank() } }.keys.toList()

private fun t(en: String, de: String, nl: String, es: String) = listOf(en, de, nl, es)

private val CORE: Map<String, List<String>> = mapOf(
    // Mes pics et favoris (3 décembre 2026)
    "Ajouter mon pic" to t("Add my peak", "Meinen Peak hinzufügen", "Mijn piek toevoegen", "Añadir mi pico"),
    "Mes pics · sur ce téléphone" to t("My peaks · on this phone", "Meine Peaks · auf diesem Handy", "Mijn pieken · op deze telefoon", "Mis picos · en este teléfono"),
    "près de" to t("near", "bei", "bij", "cerca de"),
    "par houle d'ouest-nord-ouest" to t("with a west-north-west swell", "bei Dünung aus Westnordwest", "bij deining uit west-noordwest", "con mar de fondo del oeste-noroeste"),
    "par houle de nord-ouest" to t("with a north-west swell", "bei Dünung aus Nordwest", "bij deining uit het noordwesten", "con mar de fondo del noroeste"),
    "prévision de" to t("forecast for", "Vorhersage für", "verwachting voor", "previsión de"),
    "hors de la zone calculée" to t("outside the computed area", "außerhalb des berechneten Gebiets", "buiten het berekende gebied", "fuera de la zona calculada"),
    "Supprimer ce pic" to t("Delete this peak", "Diesen Peak löschen", "Deze piek verwijderen", "Borrar este pico"),
    "Mon pic · vent, marée et houle du large de" to t("My peak · wind, tide and offshore swell from", "Mein Peak · Wind, Gezeiten und Dünung auf See von", "Mijn piek · wind, getij en deining op zee van", "Mi pico · viento, marea y mar de fondo de"),
    "Ma position" to t("My location", "Mein Standort", "Mijn locatie", "Mi ubicación"),
    "Point GPS" to t("GPS point", "GPS-Punkt", "GPS-punt", "Punto GPS"),
    "Coordonnées ou lien Google Maps" to t("Coordinates or Google Maps link", "Koordinaten oder Google-Maps-Link", "Coördinaten of Google Maps-link", "Coordenadas o enlace de Google Maps"),
    "Lire" to t("Read", "Lesen", "Lezen", "Leer"),
    "Recherche de la position…" to t("Finding your location…", "Standort wird gesucht…", "Locatie zoeken…", "Buscando la ubicación…"),
    "Prendre ma position" to t("Use my location", "Meinen Standort nehmen", "Mijn locatie gebruiken", "Usar mi ubicación"),
    "Ce lien ne donne pas de coordonnées. Dans Google Maps : appui long sur la carte, puis copie les deux nombres." to t("This link gives no coordinates. In Google Maps: long-press the map, then copy the two numbers.", "Dieser Link enthält keine Koordinaten. In Google Maps: lange auf die Karte drücken und die beiden Zahlen kopieren.", "Deze link geeft geen coördinaten. In Google Maps: lang op de kaart drukken en de twee getallen kopiëren.", "Este enlace no da coordenadas. En Google Maps: mantén pulsado el mapa y copia los dos números."),
    "Ce lien court ne se lit que dans l'appli Android. Colle plutôt les deux nombres (appui long sur la carte dans Google Maps)." to t("This short link can only be read in the Android app. Paste the two numbers instead (long-press the map in Google Maps).", "Dieser Kurzlink lässt sich nur in der Android-App lesen. Füge lieber die beiden Zahlen ein (lange auf die Karte in Google Maps drücken).", "Deze korte link kan alleen in de Android-app worden gelezen. Plak liever de twee getallen (lang op de kaart drukken in Google Maps).", "Este enlace corto solo se lee en la app de Android. Pega mejor los dos números (mantén pulsado el mapa en Google Maps)."),
    "Coordonnées illisibles. Exemple : 45.31, -1.16, ou un lien Google Maps." to t("Unreadable coordinates. Example: 45.31, -1.16, or a Google Maps link.", "Koordinaten nicht lesbar. Beispiel: 45.31, -1.16 oder ein Google-Maps-Link.", "Onleesbare coördinaten. Voorbeeld: 45.31, -1.16, of een Google Maps-link.", "Coordenadas ilegibles. Ejemplo: 45.31, -1.16, o un enlace de Google Maps."),
    "Position" to t("Location", "Position", "Positie", "Posición"),
    "Calculé ici" to t("Computed here", "Hier berechnet", "Hier berekend", "Calculado aquí"),
    "Par rapport à" to t("Compared with", "Im Vergleich zu", "Vergeleken met", "Comparado con"),
    "Houle du large, vent et marée : ceux de" to t("Offshore swell, wind and tide: those of", "Dünung auf See, Wind und Gezeiten: die von", "Deining op zee, wind en getij: die van", "Mar de fondo, viento y marea: los de"),
    "Hors de la zone calculée" to t("Outside the computed area", "Außerhalb des berechneten Gebiets", "Buiten het berekende gebied", "Fuera de la zona calculada"),
    "Le calcul au bord existe pour la côte aquitaine. Ici, ton pic prend la prévision de" to t("The shore calculation covers the Aquitaine coast. Here, your peak uses the forecast for", "Die Berechnung am Ufer gibt es für die Küste Aquitaniens. Hier nimmt dein Peak die Vorhersage von", "De berekening aan de kust bestaat voor de kust van Aquitanië. Hier neemt je piek de verwachting van", "El cálculo en la orilla existe para la costa de Aquitania. Aquí, tu pico toma la previsión de"),
    "Nom" to t("Name", "Name", "Naam", "Nombre"),
    "Le virage de l'impasse" to t("Le virage de l'impasse", "Le virage de l'impasse", "Le virage de l'impasse", "Le virage de l'impasse"),
    "Ce nom est déjà celui d'un spot : choisis-en un autre." to t("This name is already a spot's name: choose another one.", "Dieser Name gehört schon einem Spot: wähle einen anderen.", "Deze naam is al van een spot: kies een andere.", "Este nombre ya es el de un spot: elige otro."),
    "Les 3 places sont prises : retire un favori pour le mettre en haut." to t("All 3 places are taken: remove a favourite to put it at the top.", "Alle 3 Plätze sind belegt: entferne einen Favoriten, um ihn oben anzuzeigen.", "De 3 plaatsen zijn bezet: verwijder een favoriet om hem bovenaan te zetten.", "Los 3 puestos están ocupados: quita un favorito para ponerlo arriba."),
    // Page « Spots » (refonte, lot 4)
    "Spots" to t("Spots", "Spots", "Spots", "Spots"),
    "Rechercher un spot" to t("Search a spot", "Spot suchen", "Spot zoeken", "Buscar un spot"),
    "Favoris" to t("Favorites", "Favoriten", "Favorieten", "Favoritos"),
    "m en moy." to t("m avg.", "m im Schnitt", "m gem.", "m de media"),
    "Remplacer lequel ?" to t("Replace which one?", "Welchen ersetzen?", "Welke vervangen?", "¿Cuál reemplazar?"),
    "Mes pics" to t("My peaks", "Meine Peaks", "Mijn pieken", "Mis picos"),
    "Gardé sur ce téléphone" to t("Kept on this phone", "Auf diesem Handy gespeichert", "Bewaard op deze telefoon", "Guardado en este teléfono"),
    "Le nom et la position ne partent nulle part : la prévision demandée est celle du spot voisin." to t("The name and location go nowhere: the forecast requested is the one for the nearby spot.", "Name und Position gehen nirgendwohin: Abgefragt wird die Vorhersage des Nachbarspots.", "Naam en positie gaan nergens heen: de opgevraagde verwachting is die van de spot ernaast.", "El nombre y la posición no van a ningún sitio: la previsión pedida es la del spot vecino."),
    "Où surfer ?" to t("Where to surf?", "Wo surfen?", "Waar surfen?", "¿Dónde surfear?"),
    "Webcams" to t("Webcams", "Webcams", "Webcams", "Webcams"),
    "Chargement des conditions de ce jour…" to t("Loading that day's conditions…", "Bedingungen dieses Tages werden geladen…", "Omstandigheden van die dag laden…", "Cargando las condiciones de ese día…"),
    "Les conditions de ce jour n'ont pas été gardées : la session est enregistrée sans houle ni vent." to t("The conditions for that day were not kept: the session is saved without swell or wind.", "Die Bedingungen dieses Tages wurden nicht gespeichert: Die Session wird ohne Dünung und Wind gespeichert.", "De omstandigheden van die dag zijn niet bewaard: de sessie wordt zonder deining en wind opgeslagen.", "Las condiciones de ese día no se guardaron: la sesión se guarda sin oleaje ni viento."),
    "Conditions non gardées (saisie à la main)." to t("Conditions not kept (entered by hand).", "Bedingungen nicht gespeichert (manuell erfasst).", "Omstandigheden niet bewaard (handmatig ingevoerd).", "Condiciones no guardadas (introducida a mano)."),
    "Cette semaine" to t("This week", "Diese Woche", "Deze week", "Esta semana"),
    "Ce mois-ci" to t("This month", "Diesen Monat", "Deze maand", "Este mes"),
    "Répartition" to t("Breakdown", "Verteilung", "Verdeling", "Reparto"),
    "Ton idéal" to t("Your ideal", "Dein Ideal", "Jouw ideaal", "Tu ideal"),
    "sessions Bon et mieux" to t("Good and better sessions", "Sessions ab Gut", "Sessies vanaf Goed", "sesiones Buenas o mejores"),
    "Tout" to t("All", "Alle", "Alles", "Todo"),
    "Bon et mieux" to t("Good and better", "Gut und besser", "Goed en beter", "Bueno y mejor"),
    "Tout voir" to t("Show all", "Alle anzeigen", "Alles tonen", "Ver todo"),
    "Aucune session ce jour-là avec ce filtre." to t("No session that day with this filter.", "Keine Session an diesem Tag mit diesem Filter.", "Geen sessie die dag met dit filter.", "Ninguna sesión ese día con este filtro."),
    "Aucune session avec ce filtre." to t("No session with this filter.", "Keine Session mit diesem Filter.", "Geen sessie met dit filter.", "Ninguna sesión con este filtro."),
    "Pas encore de session ce mois-ci." to t("No session yet this month.", "Noch keine Session in diesem Monat.", "Nog geen sessie deze maand.", "Aún no hay sesiones este mes."),
    "dans l'eau alors que les vagues n'étaient pas terribles." to t("in the water even though the waves were not great.", "im Wasser, obwohl die Wellen nicht toll waren.", "in het water terwijl de golven niet geweldig waren.", "en el agua aunque las olas no eran geniales."),
    "Sessions" to t("Sessions", "Sessions", "Sessies", "Sesiones"),
    "ce mois-ci" to t("this month", "diesen Monat", "deze maand", "este mes"),
    "ce mois" to t("that month", "in diesem Monat", "die maand", "ese mes"),
    "cette semaine" to t("this week", "diese Woche", "deze week", "esta semana"),
    "ressenti" to t("felt", "gefühlt", "gevoeld", "sensación"),
    "de ressemblance" to t("match", "Ähnlichkeit", "gelijkenis", "de parecido"),
    "secondaire" to t("secondary", "Sekundär", "secundair", "secundario"),
    "clapot" to t("chop", "Windsee", "windzee", "mar de viento"),
    "bouée" to t("buoy", "Boje", "boei", "boya"),
    "station" to t("station", "Station", "station", "estación"),
    "Prévision du" to t("Forecast for", "Vorhersage für", "Voorspelling voor", "Previsión del"),
    "Session du" to t("Session of", "Session vom", "Sessie van", "Sesión del"),
    "ta session du" to t("your session of", "deine Session vom", "je sessie van", "tu sesión del"),
    "Comparer" to t("Compare", "Vergleichen", "Vergelijken", "Comparar"),
    "Prévision à gauche, ta session à droite" to t("Forecast on the left, your session on the right", "Vorhersage links, deine Session rechts", "Voorspelling links, jouw sessie rechts", "Previsión a la izquierda, tu sesión a la derecha"),
    "Prévision" to t("Forecast", "Vorhersage", "Voorspelling", "Previsión"),
    "Ta session" to t("Your session", "Deine Session", "Jouw sessie", "Tu sesión"),
    "Direction" to t("Direction", "Richtung", "Richting", "Dirección"),
    "de la plage" to t("from the beach", "vom Strand", "van het strand", "de la playa"),
    "la houle" to t("the swell", "die Dünung", "de deining", "el oleaje"),
    "sa direction" to t("its direction", "ihre Richtung", "de richting", "su dirección"),
    "le vent" to t("the wind", "der Wind", "de wind", "el viento"),
    "la marée" to t("the tide", "die Gezeiten", "het tij", "la marea"),
    "Les conditions sont proches sur tous les points." to t("Conditions are close on every point.", "Die Bedingungen sind in allen Punkten ähnlich.", "De omstandigheden lijken op alle punten op elkaar.", "Las condiciones son parecidas en todos los puntos."),
    "L'écart principal :" to t("Main difference:", "Hauptunterschied:", "Belangrijkste verschil:", "Diferencia principal:"),
    "Barre colorée : vert = proche, jaune = un peu différent, rouge = différent." to t("Colored bar: green = close, yellow = slightly different, red = different.", "Farbbalken: grün = ähnlich, gelb = etwas anders, rot = anders.", "Gekleurde balk: groen = dichtbij, geel = een beetje anders, rood = anders.", "Barra de color: verde = parecido, amarillo = algo distinto, rojo = distinto."),
    "Régler, plier, déplacer" to t("Adjust, fold, move", "Einstellen, einklappen, verschieben", "Instellen, inklappen, verplaatsen", "Ajustar, plegar, mover"),
    "Le ⚙ d'un encart ouvre ses réglages et ses explications. Le chevron le plie ou le déplie. Garde le doigt appuyé sur son titre pour le déplacer." to t(
        "A card's ⚙ opens its settings and explanations. The chevron folds or unfolds it. Keep your finger pressed on its title to move it.",
        "Das ⚙ einer Karte öffnet ihre Einstellungen und Erklärungen. Der Winkel klappt sie ein oder aus. Halte den Finger auf ihrem Titel gedrückt, um sie zu verschieben.",
        "De ⚙ van een kaart opent de instellingen en uitleg. De chevron klapt hem in of uit. Houd je vinger op de titel ingedrukt om hem te verplaatsen.",
        "El ⚙ de una tarjeta abre sus ajustes y explicaciones. El cheurón la pliega o la despliega. Mantén el dedo pulsado sobre su título para moverla."),
    "Agadir & Taghazout" to listOf("Agadir & Taghazout", "Agadir & Taghazout", "Agadir & Taghazout", "Agadir y Taghazout"),
    "Andalousie méditerranéenne" to listOf("Mediterranean Andalusia", "Mediterranes Andalusien", "Mediterraan Andalusië", "Andalucía mediterránea"),
    "Anti-Atlas" to listOf("Anti-Atlas", "Anti-Atlas", "Anti-Atlas", "Anti-Atlas"),
    "Aveiro & Figueira" to listOf("Aveiro & Figueira", "Aveiro & Figueira", "Aveiro & Figueira", "Aveiro y Figueira"),
    "Açores" to listOf("Azores", "Azoren", "Azoren", "Azores"),
    "Baléares" to listOf("Balearic Islands", "Balearen", "Balearen", "Baleares"),
    "Cadix" to listOf("Cádiz", "Cádiz", "Cádiz", "Cádiz"),
    "Canaries" to listOf("Canary Islands", "Kanarische Inseln", "Canarische Eilanden", "Canarias"),
    "Casablanca" to listOf("Casablanca", "Casablanca", "Casablanca", "Casablanca"),
    "Casablanca & Doukkala" to listOf("Casablanca & Doukkala", "Casablanca & Doukkala", "Casablanca & Doukkala", "Casablanca y Doukkala"),
    "Catalogne" to listOf("Catalonia", "Katalonien", "Catalonië", "Cataluña"),
    "Costa da Morte" to listOf("Costa da Morte", "Costa da Morte", "Costa da Morte", "Costa da Morte"),
    "Côte Nord & Rabat" to listOf("North Coast & Rabat", "Nordküste & Rabat", "Noordkust & Rabat", "Costa Norte y Rabat"),
    "Côte Ouest (Galice)" to listOf("West Coast (Galicia)", "Westküste (Galicien)", "Westkust (Galicië)", "Costa Oeste (Galicia)"),
    "Détroit de Gibraltar" to listOf("Strait of Gibraltar", "Straße von Gibraltar", "Straat van Gibraltar", "Estrecho de Gibraltar"),
    "El Jadida & Safi" to listOf("El Jadida & Safi", "El Jadida & Safi", "El Jadida & Safi", "El Jadida y Safi"),
    "Essaouira" to listOf("Essaouira", "Essaouira", "Essaouira", "Essaouira"),
    "Huelva" to listOf("Huelva", "Huelva", "Huelva", "Huelva"),
    "Imsouane" to listOf("Imsouane", "Imsouane", "Imsouane", "Imsouane"),
    "Madère" to listOf("Madeira", "Madeira", "Madeira", "Madeira"),
    "Maroc" to listOf("Morocco", "Marokko", "Marokko", "Marruecos"),
    "Murcie & Alicante" to listOf("Murcia & Alicante", "Murcia & Alicante", "Murcia & Alicante", "Murcia y Alicante"),
    "Méditerranée" to listOf("Mediterranean", "Mittelmeer", "Middellandse Zee", "Mediterráneo"),
    "Rabat & Kénitra" to listOf("Rabat & Kenitra", "Rabat & Kenitra", "Rabat & Kenitra", "Rabat y Kenitra"),
    "Rif & Oriental" to listOf("Rif & Oriental", "Rif & Oriental", "Rif & Oriental", "Rif y Oriental"),
    "Rías Baixas" to listOf("Rías Baixas", "Rías Baixas", "Rías Baixas", "Rías Baixas"),
    "Sahara" to listOf("Sahara", "Sahara", "Sahara", "Sahara"),
    "Sud & Sahara" to listOf("South & Sahara", "Süden & Sahara", "Zuid & Sahara", "Sur y Sáhara"),
    "Sud-Est & Méditerranée" to listOf("South-East & Mediterranean", "Südosten & Mittelmeer", "Zuidoosten & Middellandse Zee", "Sureste y Mediterráneo"),
    "Sud-Ouest (Andalousie atlantique)" to listOf("South-West (Atlantic Andalusia)", "Südwesten (Atlantisches Andalusien)", "Zuidwesten (Atlantisch Andalusië)", "Suroeste (Andalucía atlántica)"),
    "Taghazout & Agadir" to listOf("Taghazout & Agadir", "Taghazout & Agadir", "Taghazout & Agadir", "Taghazout y Agadir"),
    "Tanger & Larache" to listOf("Tangier & Larache", "Tanger & Larache", "Tanger & Larache", "Tánger y Larache"),
    "Valence" to listOf("Valencia", "Valencia", "Valencia", "Valencia"),
    "Îles (Baléares & Canaries)" to listOf("Islands (Balearics & Canaries)", "Inseln (Balearen & Kanaren)", "Eilanden (Balearen & Canarische Eilanden)", "Islas (Baleares y Canarias)"),
    "Îles (Madère & Açores)" to listOf("Islands (Madeira & Azores)", "Inseln (Madeira & Azoren)", "Eilanden (Madeira & Azoren)", "Islas (Madeira y Azores)"),
    // Barre du bas
    "Prévisions" to t("Forecast", "Vorhersage", "Voorspelling", "Previsión"),
    "Webcam" to t("Webcam", "Webcam", "Webcam", "Webcam"),
    "Journal" to t("Log", "Logbuch", "Logboek", "Diario"),
    "Comprendre" to t("Learn", "Verstehen", "Begrijpen", "Entender"),
    "Réglages" to t("Settings", "Einstellungen", "Instellingen", "Ajustes"),
    // Page Jour en 3D
    "Vue large" to t("Wide view", "Weite Sicht", "Brede blik", "Vista amplia"),
    "Direct" to t("Live", "Live", "Live", "En directo"),
    "Filmé à {0}" to t("Filmed at {0}", "Gefilmt um {0}", "Gefilmd om {0}", "Grabado a las {0}"),
    "Filmé le {0} à {1}" to t("Filmed {0} at {1}", "Gefilmt am {0} um {1}", "Gefilmd op {0} om {1}", "Grabado el {0} a las {1}"),
    "Glisse pour regarder la plage" to t("Slide to look along the beach", "Wischen, um den Strand entlang zu schauen", "Veeg om langs het strand te kijken", "Desliza para recorrer la playa"),
    "à {0} h" to t("at {0}:00", "um {0} Uhr", "om {0} u", "a las {0} h"),
    "Bord" to t("Shore", "Strand", "Kust", "Orilla"),
    "Vague" to t("Wave", "Welle", "Golf", "Ola"),
    "Dune" to t("Dune", "Düne", "Duin", "Duna"),
    "Auj." to t("Today", "Heute", "Vand.", "Hoy"),
    "Dem." to t("Tom.", "Morg.", "Morgen", "Mañ."),
    "Remettre en place" to t("Reset", "Zurücksetzen", "Herstellen", "Restablecer"),
    "Meilleur : {0} h à {1} h" to t("Best: {0}:00 to {1}:00", "Beste: {0}–{1} Uhr", "Beste: {0}–{1} u", "Mejor: {0} h a {1} h"),
    "Ça manque de jus !" to t("The waves lack punch!", "Den Wellen fehlt der Druck!", "De golven missen kracht!", "¡A las olas les falta fuerza!"),
    "De la houle, mais le vent gâche tout !" to t("There's swell, but the wind ruins it!", "Dünung ja, aber der Wind verdirbt alles!", "Wel deining, maar de wind verpest het!", "¡Hay oleaje, pero el viento lo estropea!"),
    "Le vent casse l'ambiance !" to t("The wind kills the vibe!", "Der Wind verdirbt die Stimmung!", "De wind verpest de sfeer!", "¡El viento corta el rollo!"),
    "Propre, mais accroche-toi au take-off !" to t("Clean, but hang on at take-off!", "Sauber, aber halt dich beim Take-off!", "Clean, maar hou je vast bij de take-off!", "¡Limpio, pero agárrate en el take-off!"),
    "C'est du sérieux aujourd'hui !" to t("It's serious out there today!", "Heute wird es ernst!", "Vandaag is het menens!", "¡Hoy va en serio!"),
    "Un peu gros pour toi aujourd'hui !" to t("A bit big for you today!", "Heute etwas zu groß für dich!", "Vandaag wat te groot voor jou!", "¡Hoy está algo grande para ti!"),
    "Tempête, on reste au chaud !" to t("Storm, stay in where it's warm!", "Sturm, wir bleiben im Warmen!", "Storm, lekker binnen blijven!", "¡Temporal, mejor en casa!"),
    "Ça tonne, on n'y va pas !" to t("Thunder, we're not going out!", "Es donnert, wir gehen nicht raus!", "Het dondert, we gaan niet!", "¡Truena, hoy no se entra!"),
    "Rien d'excitant aujourd'hui" to t("Nothing exciting today", "Heute nichts Aufregendes", "Niets bijzonders vandaag", "Nada emocionante hoy"),
    "Tempête, reste chez toi !" to t("Storm, stay home!", "Sturm, bleib zu Hause!", "Storm, blijf thuis!", "¡Temporal, quédate en casa!"),
    "Orage, sors de l'eau" to t("Thunderstorm, get out of the water", "Gewitter, raus aus dem Wasser", "Onweer, ga uit het water", "Tormenta, sal del agua"),
    // Encarts
    "Houle" to t("Swell", "Dünung", "Deining", "Oleaje"),
    "Vent" to t("Wind", "Wind", "Wind", "Viento"),
    "Météo" to t("Weather", "Wetter", "Weer", "Tiempo"),
    "Marée" to t("Tide", "Gezeiten", "Getij", "Marea"),
    "Jours plus anciens" to t("Older days", "Ältere Tage", "Oudere dagen", "Días anteriores"),
    "Hauteur de la courbe de marée" to t("Tide curve height", "Höhe der Gezeitenkurve", "Hoogte van de getijdenkromme", "Altura de la curva de marea"),
    "Plein haut dans" to t("High tide in", "Hochwasser in", "Hoogwater over", "Pleamar en"),
    "Plein haut à" to t("High tide at", "Hochwasser um", "Hoogwater om", "Pleamar a las"),
    "Plein bas à" to t("Low tide at", "Niedrigwasser um", "Laagwater om", "Bajamar a las"),
    " à " to t(" at ", " um ", " om ", " a las "),
    "Plein bas dans" to t("Low tide in", "Niedrigwasser in", "Laagwater over", "Bajamar en"),
    "Modifier la session" to t("Edit session", "Session bearbeiten", "Sessie bewerken", "Editar sesión"),
    "Supprimer cette session ?" to t("Delete this session?", "Diese Session löschen?", "Deze sessie verwijderen?", "¿Eliminar esta sesión?"),
    "Elle sera définitivement retirée de ton journal." to t("It will be permanently removed from your log.", "Sie wird endgültig aus deinem Logbuch entfernt.", "Ze wordt definitief uit je logboek verwijderd.", "Se eliminará definitivamente de tu diario."),
    "Ressenti" to t("Feeling", "Gefühl", "Gevoel", "Sensación"),
    "Durée" to t("Duration", "Dauer", "Duur", "Duración"),
    "Appuie sur le + pour noter une session en dix secondes : l'appli garde les conditions. Retrouve-les ensuite dans l'onglet Journal." to t("Tap + to log a session in ten seconds: the app keeps the conditions. Find them afterwards in the Journal tab.", "Tippe auf +, um in zehn Sekunden eine Session einzutragen: Die App speichert die Bedingungen. Du findest sie danach im Tab Journal.", "Tik op + om in tien seconden een sessie te noteren: de app bewaart de condities. Je vindt ze daarna in het tabblad Journal.", "Toca + para anotar una sesión en diez segundos: la app guarda las condiciones. Encuéntralas luego en la pestaña Diario."),
    "Noter une session" to t("Log a session", "Session eintragen", "Sessie noteren", "Anotar una sesión"),
    "Modèles à" to t("Models at", "Modelle um", "Modellen om", "Modelos a las"),
    "Pour changer de modèle : Réglages." to t("To change models: Settings.", "Modelle ändern: Einstellungen.", "Modellen wijzigen: Instellingen.", "Para cambiar de modelo: Ajustes."),
    "Mesures en direct" to t("Live measurements", "Live-Messungen", "Live metingen", "Mediciones en directo"),
    "En direct" to t("Live", "Live", "Live", "En directo"),
    "Développeur" to t("Developer", "Entwickler", "Ontwikkelaar", "Desarrollador"),
    "Statistiques des utilisateurs (clé demandée)" to t("User statistics (key required)", "Nutzerstatistiken (Schlüssel nötig)", "Gebruikersstatistieken (sleutel nodig)", "Estadísticas de usuarios (se pide clave)"),
    "Prévisions de la semaine" to t("Week forecast", "Wochenvorhersage", "Weekvoorspelling", "Previsión semanal"),
    "Prévision heure par heure" to t("Hour by hour", "Stunde für Stunde", "Uur per uur", "Hora por hora"),
    "Actuellement" to t("Now", "Aktuell", "Nu", "Ahora"),
    "mis à jour" to t("updated", "aktualisiert", "bijgewerkt", "actualizado"),
    "+ Session" to t("+ Session", "+ Session", "+ Sessie", "+ Sesión"),
    "Nuit" to t("Night", "Nacht", "Nacht", "Noche"),
    // Notes
    "Gros jour" to t("Big day", "Großer Tag", "Grote dag", "Día grande"),
    "Mauvais" to t("Poor", "Schlecht", "Slecht", "Malo"),
    "Médiocre" to t("Mediocre", "Mäßig", "Matig", "Mediocre"),
    "Correct" to t("Fair", "Okay", "Redelijk", "Aceptable"),
    "Bon" to t("Good", "Gut", "Goed", "Bueno"),
    "Très bon" to t("Very good", "Sehr gut", "Zeer goed", "Muy bueno"),
    "Parfait" to t("Perfect", "Perfekt", "Perfect", "Perfecto"),
    "Challengeant" to t("Challenging", "Anspruchsvoll", "Uitdagend", "Exigente"),
    "Petit jour" to t("Small day", "Kleiner Tag", "Kleine dag", "Día pequeño"),
    "Massif" to t("Massive", "Riesig", "Massief", "Masivo"),
    "Flat" to t("Flat", "Flach", "Vlak", "Plano"),
    "Abrité de la houle" to t("Sheltered from the swell", "Vor der Dünung geschützt", "Beschut tegen de deining", "Resguardado del oleaje"),
    "Trop de vent" to t("Too windy", "Zu windig", "Te veel wind", "Demasiado viento"),
    " à " to t(" to ", " bis ", " tot ", " a "),
    // Réglages
    "Profil" to t("Profile", "Profil", "Profiel", "Perfil"),
    "Nouveau" to t("New", "Neu", "Nieuw", "Nuevo"),
    "Classique" to t("Classic", "Klassisch", "Klassiek", "Clásico"),
    "Plus de réglages" to t("More settings", "Weitere Einstellungen", "Meer instellingen", "Más ajustes"),
    "Sources des prévisions" to t("Forecast sources", "Vorhersagequellen", "Verwachtingsbronnen", "Fuentes de previsión"),
    "Matériel" to t("Gear", "Ausrüstung", "Materiaal", "Material"),
    "Sources et modèles" to t("Sources and models", "Quellen und Modelle", "Bronnen en modellen", "Fuentes y modelos"),
    "Application" to t("App", "App", "App", "Aplicación"),
    "Aide" to t("Help", "Hilfe", "Help", "Ayuda"),
    "Aide et langue" to t("Help and language", "Hilfe und Sprache", "Help en taal", "Ayuda e idioma"),
    "Langue" to t("Language", "Sprache", "Taal", "Idioma"),
    "Mon surf" to t("My surfing", "Mein Surfen", "Mijn surfen", "Mi surf"),
    "Taille du texte" to t("Text size", "Textgröße", "Tekstgrootte", "Tamaño del texto"),
    "Revoir la visite guidée" to t("Replay the guided tour", "Tour erneut ansehen", "Rondleiding opnieuw bekijken", "Repetir la visita guiada"),
    "Journal de bord" to t("Surf log", "Surf-Logbuch", "Surflogboek", "Diario de surf"),
    "Sauvegarder le journal" to t("Back up the log", "Logbuch sichern", "Logboek back-uppen", "Guardar el diario"),
    "Restaurer un journal" to t("Restore a log", "Logbuch wiederherstellen", "Logboek herstellen", "Restaurar un diario"),
    "Installer l'appli" to t("Install the app", "App installieren", "App installeren", "Instalar la aplicación"),
    "Ajouter à l'écran d'accueil" to t("Add to home screen", "Zum Startbildschirm hinzufügen", "Toevoegen aan beginscherm", "Añadir a la pantalla de inicio"),
    "Ton niveau et ce que tu surfes" to t("Your level and what you surf", "Dein Level und was du surfst", "Je niveau en wat je surft", "Tu nivel y lo que surfeas"),
    "Planches et planche du jour" to t("Boards and board of the day", "Bretter und Brett des Tages", "Boards en board van de dag", "Tablas y tabla del día"),
    "D'où viennent la houle, le vent et la météo" to t("Where swell, wind and weather come from", "Woher Dünung, Wind und Wetter kommen", "Waar deining, wind en weer vandaan komen", "De dónde vienen el oleaje, el viento y el tiempo"),
    "Visite guidée et langue" to t("Guided tour and language", "Geführte Tour und Sprache", "Rondleiding en taal", "Visita guiada e idioma"),
    "Recommandé" to t("Recommended", "Empfohlen", "Aanbevolen", "Recomendado"),
    "Auto" to t("Auto", "Auto", "Auto", "Auto"),
    "Son modèle privé, LOTUS, parti de WaveWatch III, et l'avis de ses prévisionnistes." to t("Its private model, LOTUS, built on WaveWatch III, plus its forecasters' input.", "Sein privates Modell LOTUS, auf WaveWatch III aufgebaut, plus der Blick seiner Meteorologen.", "Zijn eigen model, LOTUS, gebaut op WaveWatch III, plus de blik van zijn meteorologen.", "Su modelo privado, LOTUS, basado en WaveWatch III, y la opinión de sus meteorólogos."),
    "Sans doute la moyenne de 31 calculs américains (GEFS) : ce n'est pas confirmé." to t("Probably the average of 31 American runs (GEFS): not confirmed.", "Wohl der Mittelwert aus 31 amerikanischen Rechnungen (GEFS): nicht bestätigt.", "Waarschijnlijk het gemiddelde van 31 Amerikaanse berekeningen (GEFS): niet bevestigd.", "Seguramente la media de 31 cálculos estadounidenses (GEFS): sin confirmar."),
    "D'après sa notice : houle d'un modèle français puis américain, vent de trois modèles." to t("From its help page: swell from a French then an American model, wind from three models.", "Laut Hilfeseite: Dünung aus einem französischen, dann amerikanischen Modell, Wind aus dreien.", "Volgens de uitleg: deining van een Frans, dan een Amerikaans model, wind van drie modellen.", "Según su ayuda: oleaje de un modelo francés y luego estadounidense, viento de tres modelos."),
    "Le modèle américain seul, houle et vent : c'est son premier tableau." to t("The American model alone, swell and wind: that is its first table.", "Nur das amerikanische Modell, Dünung und Wind: seine erste Tabelle.", "Alleen het Amerikaanse model, deining en wind: dat is de eerste tabel.", "Solo el modelo estadounidense, oleaje y viento: es su primera tabla."),
    "Sa carte montre le modèle européen seul, houle et vent." to t("Its map shows the European model alone, swell and wind.", "Seine Karte zeigt nur das europäische Modell, Dünung und Wind.", "De kaart toont alleen het Europese model, deining en wind.", "Su mapa muestra solo el modelo europeo, oleaje y viento."),
    "Le modèle américain seul, houle et vent, en plus grosses mailles." to t("The American model alone, swell and wind, on a coarser grid.", "Nur das amerikanische Modell, Dünung und Wind, mit gröberem Raster.", "Alleen het Amerikaanse model, deining en wind, op een grover raster.", "Solo el modelo estadounidense, oleaje y viento, con una malla más gruesa."),
    "Ses cartes montrent le modèle américain. Pour ses fiches de spot, il ne dit rien." to t("Its maps show the American model. It says nothing about its spot pages.", "Seine Karten zeigen das amerikanische Modell. Zu den Spot-Seiten sagt es nichts.", "De kaarten tonen het Amerikaanse model. Over de spotpagina's zegt de site niets.", "Sus mapas muestran el modelo estadounidense. De sus fichas de spot no dice nada."),
    "Le tableau de Windguru, et un bulletin écrit par une personne." to t("Windguru's table, and a report written by a person.", "Die Tabelle von Windguru und ein von Hand geschriebener Bericht.", "De tabel van Windguru en een door iemand geschreven bericht.", "La tabla de Windguru y un boletín escrito por una persona."),
    "Trois modèles de houle et cinq de vent réunis, puis la taille calculée au bord, spot par spot." to t("Three swell models and five wind models combined, then the size worked out at the shore, spot by spot.", "Drei Dünungs- und fünf Windmodelle vereint, dann die Größe am Ufer berechnet, Spot für Spot.", "Drie deiningsmodellen en vijf windmodellen samen, daarna de hoogte aan de kant berekend, per spot.", "Tres modelos de oleaje y cinco de viento reunidos, y luego el tamaño en la orilla, spot por spot."),
    "Le réglage conseillé." to t("The recommended setting.", "Die empfohlene Einstellung.", "De aanbevolen instelling.", "El ajuste recomendado."),
    "Le milieu de cinq modèles" to t("The middle of five models", "Der Mittelwert von fünf Modellen", "Het midden van vijf modellen", "El punto medio de cinco modelos"),
    "Surflog (conseillé)" to t("Surflog (recommended)", "Surflog (empfohlen)", "Surflog (aanbevolen)", "Surflog (recomendado)"),
    "Manuel" to t("Manual", "Manuell", "Handmatig", "Manual"),
    "Modèle" to t("Model", "Modell", "Model", "Modelo"),
    "Modèles choisis à la main" to t("Models picked by hand", "Von Hand gewählte Modelle", "Met de hand gekozen modellen", "Modelos elegidos a mano"),
    "Le choix se fait dans « Sources des prévisions »." to t("Set it in “Forecast sources”.", "Die Auswahl steht unter „Vorhersagequellen“.", "Kies ze bij ‘Verwachtingsbronnen’.", "Se elige en «Fuentes de previsión»."),
    "AROME, ARPEGE puis GFS" to t("AROME, ARPEGE then GFS", "AROME, ARPEGE, dann GFS", "AROME, ARPEGE, daarna GFS", "AROME, ARPEGE y luego GFS"),
    "Surfline garde son modèle privé : l'appli prend le plus ressemblant." to t("Surfline keeps its model private: the app uses the closest one.", "Surfline hält sein Modell geheim: Die App nimmt das ähnlichste.", "Surfline houdt zijn model privé: de app neemt het meest gelijkende.", "Surfline no publica su modelo: la aplicación usa el más parecido."),
    "La moyenne de 31 calculs américains." to t("The average of 31 American runs.", "Der Mittelwert aus 31 amerikanischen Rechnungen.", "Het gemiddelde van 31 Amerikaanse berekeningen.", "La media de 31 cálculos estadounidenses."),
    "Surf-Forecast prend la moyenne GEFS, pas encore disponible ici : l'appli lit GFS Wave, de la même famille." to t("Surf-Forecast uses the GEFS average, not available here yet: the app reads GFS Wave, from the same family.", "Surf-Forecast nutzt den GEFS-Mittelwert, hier noch nicht verfügbar: Die App liest GFS Wave aus derselben Familie.", "Surf-Forecast gebruikt het GEFS-gemiddelde, hier nog niet beschikbaar: de app leest GFS Wave, uit dezelfde familie.", "Surf-Forecast usa la media GEFS, aún no disponible aquí: la aplicación lee GFS Wave, de la misma familia."),
    "Son modèle français, MARC (Ifremer), ex-Previmer, est en panne : Yadusurf affiche l'américain, l'appli aussi." to t("Its French model, MARC (Ifremer), formerly Previmer, is down: Yadusurf shows the American one, and so does the app.", "Sein französisches Modell MARC (Ifremer), früher Previmer, ist ausgefallen: Yadusurf zeigt das amerikanische, die App auch.", "Het Franse model, MARC (Ifremer), vroeger Previmer, ligt stil: Yadusurf toont het Amerikaanse, de app ook.", "Su modelo francés, MARC (Ifremer), antes Previmer, está averiado: Yadusurf muestra el estadounidense, y la aplicación también."),
    "Ceux de sa carte. Sa fiche d'un point (meteoblue) n'est pas disponible." to t("Those of its map. Its page for a single point (meteoblue) is not available.", "Die seiner Karte. Die Punktvorhersage (meteoblue) ist nicht verfügbar.", "Die van de kaart. De puntverwachting (meteoblue) is niet beschikbaar.", "Los de su mapa. Su ficha de un punto (meteoblue) no está disponible."),
    "D'après ses cartes : la source des fiches de spot n'est pas écrite." to t("Based on its maps: the source of its spot pages is not stated.", "Nach seinen Karten: Die Quelle der Spot-Seiten ist nicht angegeben.", "Volgens de kaarten: de bron van de spotpagina's staat er niet bij.", "Según sus mapas: la fuente de las fichas de spot no está escrita."),
    "Montant" to t("Rising", "Steigend", "Opkomend", "Subiendo"),
    "Descendant" to t("Falling", "Fallend", "Afgaand", "Bajando"),
    "Montante" to t("Rising", "Steigend", "Opkomend", "Subiendo"),
    "Descendante" to t("Falling", "Fallend", "Afgaand", "Bajando"),
    "montante" to t("rising", "steigend", "opkomend", "subiendo"),
    "descendante" to t("falling", "fallend", "afgaand", "bajando"),
    "Touche une ligne pour l'afficher en haut." to t("Tap a line to show it at the top.", "Tippe auf eine Zeile, um sie oben anzuzeigen.", "Tik op een regel om hem bovenaan te tonen.", "Toca una línea para mostrarla arriba."),
    "Principale" to t("Main", "Hauptbrett", "Hoofdboard", "Principal"),
    "★ Principale" to t("★ Main", "★ Hauptbrett", "★ Hoofdboard", "★ Principal"),
    "Mettre en favori" to t("Add to favorites", "Zu Favoriten hinzufügen", "Toevoegen aan favorieten", "Añadir a favoritos"),
    "Favori" to t("Favorite", "Favorit", "Favoriet", "Favorito"),
    "place libre" to t("free slot", "freier Platz", "vrije plek", "lugar libre"),
    "Choisir un spot" to t("Choose a spot", "Spot wählen", "Kies een spot", "Elegir un spot"),
    "Les leçons pour lire les prévisions" to t("Lessons to read the forecast", "Lektionen zum Lesen der Vorhersage", "Lessen om de voorspelling te lezen", "Lecciones para leer la previsión"),
    "Mixte" to t("Both", "Beides", "Beide", "Ambos"),
    "De jour" to t("Daytime", "Tagsüber", "Overdag", "De día"),
    "Session" to t("Session", "Session", "Sessie", "Sesión"),
    "Chercher un spot" to t("Search a spot", "Spot suchen", "Spot zoeken", "Buscar un spot"),
    "Aucun spot trouvé" to t("No spot found", "Kein Spot gefunden", "Geen spot gevonden", "Ningún spot encontrado"),
    "Modèles" to t("Models", "Modelle", "Modellen", "Modelos"),
    "Auj." to t("Today", "Heute", "Vand.", "Hoy"),
    "écart" to t("spread", "Abstand", "verschil", "diferencia"),
    "Pas de prévision pour ce jour." to t("No forecast for this day.", "Keine Vorhersage für diesen Tag.", "Geen voorspelling voor deze dag.", "Sin previsión para este día."),
    "Prévision" to t("Forecast", "Vorhersage", "Voorspelling", "Previsión"),
    "PIC" to t("PEAK", "PEAK", "PIEK", "PICO"),
    "DÉBUT" to t("START", "BEGINN", "START", "INICIO"),
    "DURÉE" to t("DURATION", "DAUER", "DUUR", "DURACIÓN"),
    "PLANCHE" to t("BOARD", "BOARD", "BOARD", "TABLA"),
    "Planche" to t("Board", "Board", "Board", "Tabla"),
    "Nom de la planche" to t("Board name", "Name des Boards", "Naam van het board", "Nombre de la tabla"),
    "Prévu" to t("Forecast", "Vorhersage", "Voorspeld", "Previsto"),
    "Vécu" to t("Felt", "Erlebt", "Beleefd", "Vivido"),
    "Enregistrer" to t("Save", "Speichern", "Opslaan", "Guardar"),
    "de" to t("from", "von", "van", "de"),
    "à" to t("to", "bis", "tot", "a"),
    "Pas de vent" to t("No wind", "Kein Wind", "Geen wind", "Sin viento"),
    "Offshore" to t("Offshore", "Offshore", "Offshore", "Offshore"),
    "Onshore" to t("Onshore", "Onshore", "Onshore", "Onshore"),
    "Vent de travers" to t("Cross-shore", "Sideshore", "Sideshore", "Viento lateral"),
    "Maint." to t("Now", "Jetzt", "Nu", "Ahora"),
    "Side-off" to t("Side-off", "Side-off", "Side-off", "Side-off"),
    "Side-on" to t("Side-on", "Side-on", "Side-on", "Side-on"),
    "léger" to t("light", "leicht", "licht", "ligero"),
    "modéré" to t("moderate", "mäßig", "matig", "moderado"),
    "soutenu" to t("strong", "kräftig", "stevig", "fuerte"),
    "Marée haute" to t("High tide", "Hochwasser", "Hoog water", "Marea alta"),
    "Marée basse" to t("Low tide", "Niedrigwasser", "Laag water", "Marea baja"),
    "Gros jour" to t("Big day", "Großer Tag", "Grote dag", "Día grande"),
    "Une note perso (facultatif)" to t("A personal note (optional)", "Eine persönliche Notiz (optional)", "Een persoonlijke notitie (optioneel)", "Una nota personal (opcional)"),
    "Ajouter photo / video" to t("Add photo / video", "Foto / Video hinzufügen", "Foto / video toevoegen", "Añadir foto / vídeo"),
    "1 media joint" to t("1 media attached", "1 Medium angehängt", "1 media bijgevoegd", "1 archivo adjunto"),
    "Historique" to t("History", "Verlauf", "Geschiedenis", "Historial"),
    "Historique des relevés" to t("Records history", "Verlauf der Aufzeichnungen", "Geschiedenis van metingen", "Historial de registros"),
    "Ce que l'appli a relevé en coulisse : les prévisions heure par heure" to t("What the app recorded behind the scenes: hour-by-hour forecasts", "Was die App im Hintergrund aufgezeichnet hat: Vorhersagen Stunde für Stunde", "Wat de app op de achtergrond heeft vastgelegd: voorspellingen uur per uur", "Lo que la app ha registrado en segundo plano: previsiones hora por hora"),
    "Autre" to t("Other", "Andere", "Overig", "Otra"),
    "Aujourd'hui" to t("Today", "Heute", "Vandaag", "Hoy"),
    "Hier" to t("Yesterday", "Gestern", "Gisteren", "Ayer"),
    "Avant-hier" to t("Day before yesterday", "Vorgestern", "Eergisteren", "Anteayer"),
    "Mauvais" to t("Poor", "Schlecht", "Slecht", "Malo"),
    "1. Touche la barre du jour pour choisir l'heure de début, puis règle la durée." to t("1. Tap the day bar to choose the start time, then set the duration.", "1. Tippe auf die Tagesleiste, um die Startzeit zu wählen, und stelle dann die Dauer ein.", "1. Tik op de dagbalk om de starttijd te kiezen en stel daarna de duur in.", "1. Toca la barra del día para elegir la hora de inicio y ajusta después la duración."),
    "2. Choisis ta planche (« + Planche » pour en ajouter une)." to t("2. Pick your board (“+ Board” to add one).", "2. Wähle dein Board („+ Board“ zum Hinzufügen).", "2. Kies je board (“+ Board” om er een toe te voegen).", "2. Elige tu tabla («+ Tabla» para añadir una)."),
    "3. L'appli te dit ce qui était prévu sur ton créneau : touche la couleur de ce que tu as vécu." to t("3. The app tells you what was forecast for your window: tap the colour of what you felt.", "3. Die App sagt dir, was für dein Zeitfenster vorhergesagt war: tippe auf die Farbe deines Erlebnisses.", "3. De app vertelt wat er voorspeld was voor je tijdvak: tik op de kleur van wat je hebt beleefd.", "3. La app te dice lo que estaba previsto en tu franja: toca el color de lo que viviste."),
    "4. Avec tes sessions Très bon ou Parfait, l'appli te signale les prévisions qui leur ressemblent." to t("4. With your Very good or Perfect sessions, the app flags forecasts that look like them.", "4. Mit deinen Sessions „Sehr gut“ oder „Perfekt“ zeigt dir die App ähnliche Vorhersagen.", "4. Met je sessies Zeer goed of Perfect wijst de app voorspellingen aan die erop lijken.", "4. Con tus sesiones Muy bueno o Perfecto, la app te señala las previsiones parecidas."),
    // Divers
    "Aujourd'hui" to t("Today", "Heute", "Vandaag", "Hoy"),
    "Demain" to t("Tomorrow", "Morgen", "Morgen", "Mañana"),
    "Fermer" to t("Close", "Schließen", "Sluiten", "Cerrar"),
    "Annuler" to t("Cancel", "Abbrechen", "Annuleren", "Cancelar"),
    "Enregistrer" to t("Save", "Speichern", "Opslaan", "Guardar"),
    "Supprimer" to t("Delete", "Löschen", "Verwijderen", "Eliminar"),
    "Modifier" to t("Edit", "Bearbeiten", "Bewerken", "Editar")
)

/** Le dictionnaire entier : les textes du cœur ci-dessus, puis les fichiers Translations*.kt (générés). */
private val TRANSLATIONS: Map<String, List<String>> by lazy {
    HashMap<String, List<String>>().apply {
        for (part in GENERATED_TRANSLATIONS) for ((k, v) in part) if (k !in this) put(k, v)
        putAll(CORE)
    }
}
