# Vent différent entre deux spots voisins : diagnostic (1er janvier 2027)

Diagnostic seulement : rien de changé dans l'appli, aucun APK. Code lu sur `unified` (b3867d9), positions comparées à `claude/refonte`.

## En bref
1. **La carte et l'écran principal ne font pas le même calcul.**
2. **Le modèle de la carte change de case tous les 2,5 km** : case de mer, vent fort ; case de terre, vent faible. Des plages voisines tombent d'un côté ou de l'autre.
3. **Correction proposée (P1)** : le même calcul partout (médiane de 5 modèles, vent ressenti). Écart moyen entre voisins de Gironde : 4,5 → 1,4 km/h.

## 1. Le chiffre affiché
| Écran | Modèles | Chiffre | Couleur de la flèche |
|---|---|---|---|
| Carte de région, page Spots | un seul : le choix automatique d'Open-Meteo, en France presque toujours AROME 2,5 km (`fetchRegionScan`) | vent **moyen** | d'après le ressenti |
| Carte, spot déjà ouvert à l'écran | 5 modèles (`spotNow` reprend la prévision chargée) | moyen | ressenti |
| « Où surfer ? » | un seul (même fonction) | moyen | |
| Écran principal | médiane d'ECMWF, GFS, AROME HD, AROME, ARPEGE (`windConsensus`) | **ressenti** (moyen + 35 % de l'écart aux rafales) | ressenti |

Un même spot peut donc afficher deux chiffres (Lacanau le 1er janvier à 0 h : 44 sur la carte si un autre spot est ouvert, 34 s'il est ouvert, 42 en ressenti sur l'écran principal). La page des sources (`ForecastSourcesPage.kt:40`) dit encore « Moyenne de ECMWF et de GFS » : périmé.

Écartés comme causes : correction par station (aucune, les mesures sont seulement affichées), « Mes pics » (ne touche que la houle), rafales (la carte montre le moyen).

## 2. La cause : les cases
Les requêtes refaites à 0 h retrouvent la capture à 4 km/h près sur 11 spots sur 14 ; les 3 autres (Lacanau 44 pour 27 vu, Truc Vert 38 pour 31, Cap Ferret 35 pour 26) s'expliquent sans doute par un recalcul du modèle entre la capture et ma requête (non vérifiable).

En décalant le point demandé d'ouest en est (modèle de la carte, km/h) :

| Spot | 3 km au large | 1 km au large | spot | 1 km dans les terres | 2 km |
|---|---|---|---|---|---|
| Le Gurp | 42 | 40 | 30 | 30 | 20 |
| Hourtin | 44 | 45 | 35 | 35 | 21 |
| La Jenny | 43 | 44 | 34 | 34 | 23 |
| Le Grand Crohot | 44 | 44 | 44 | 33 | 33 |

- **Hypothèse mer / terre : confirmée.** La Jenny est sur une case intermédiaire, Le Grand Crohot sur une case de mer. Les nouvelles positions (`claude/refonte`) font basculer d'autres spots (L'Amélie 40 → 30, Grand Crohot 44 → 33, Hourtin 35 → 31) : déplacer un spot ne règle rien.
- `cell_selection` d'Open-Meteo n'est pas un réglage utile : sans effet sur AROME ; avec `sea`, le choix automatique change de modèle (23 à 34 km/h).
- ECMWF saute aussi (14 à 16 km/h sur case de terre, 23 à 40 en `sea`) : la médiane l'absorbe.
- **Vent de terre** (130 h sur 80 jours) : écart moyen entre voisins 4,7 km/h sur la carte, 1,6 avec 5 modèles. Vent de mer (444 h) : 7,3 contre 2,8.

## 3. Quel côté est le plus juste : les stations
Même modèle, point de la station, décalé vers le large ou les terres ; environ 80 jours. Vent de mer de 20 km/h ou plus (moyen, km/h) :

| Station | Mesuré | AROME large | AROME à la station | AROME terres (2 km) | 5 modèles à la station |
|---|---|---|---|---|---|
| Biscarrosse (plage) | 43 | 42 | 28 | 20 | 26 |
| Capbreton (côte) | 35 | 42 | 34 | 21 | 26 |
| Socoa (pointe) | 38 | 38 | 38 | 38 | 27 |
| Plougonvelin | 42 | 40 | 40 | 40 | 34 |
| Biarritz (aéroport) | 31 | 35 | 31 | 31 | 29 |
| Vendays (4 km dans les terres) | 25 | 43 | 27 | 25 | 28 |

- **Sur la plage, la case de mer est la plus proche** ; les cases de terre sous-estiment nettement.
- **La médiane de 5 modèles reste trop faible par fort vent de mer** sur les stations exposées (jusqu'à 17 km/h à Biscarrosse, environ 12 en ressenti). P1 ne corrige pas ça.
- Vent de terre : la station de Biscarrosse mesure 13, la case au large (1,6 km) 13, la case à la station 9, les 5 modèles 10.
- Limites : ce sont les prévisions à courte échéance archivées par Open-Meteo, pas celles vues plusieurs jours avant ; automne et hiver seulement ; Cap Ferret n'a que 26 h de mesures, non retenu.

## 4. Ailleurs (paires de spots à 5 km ou moins, 5 jours)
Part des heures ventées (20 km/h ou plus) avec au moins 10 km/h d'écart entre deux voisins :

| Zone | Carte actuelle | P1 | Pires cas actuels |
|---|---|---|---|
| Gironde (nouvelles positions, 3 paires) | 16 % | 0 % | Soulac / L'Amélie |
| Landes (132 paires) | 11 % | 2 % | Le Penon / La Gravière |
| Pays basque (203) | 16 % | 0 % | Miramar / Ilbarritz |
| Bretagne (98) | 16 % | 1 % | La Palue / Morgat |

## 5. Effet sur la note et la couleur
Note calculée avec le code de l'appli (`spotNowFrom`), houle fixe 1,5 m 11 s ONO pour n'isoler que le vent, 152 heures de jour, 14 spots de Gironde.

- Aujourd'hui, deux voisins ont un palier de note différent 27 à 30 % du temps (P1 : 18 à 24 %), une couleur de vent différente 16 % (P1 : 12 %).
- Avec P1, le palier d'un spot change dans 23 % des cas : 12 à 16 % perdent plus de 5 points, 11 à 17 % en gagnent plus de 5.

## 6. Corrections proposées
**P1 (recommandée) : un seul calcul partout.** Carte, page Spots et « Où surfer ? » prennent la médiane des 5 modèles et affichent le ressenti, comme l'écran principal.

**P2 (non recommandée) : P1, et le vent demandé 2,5 km au large** du spot (dans l'axe de la plage). Gain faible (+2 km/h en moyenne, ECMWF, GFS et ARPEGE bougent peu), voisins pas mieux (1,7 contre 1,4), davantage de notes en baisse (19 à 24 % perdent plus de 5 points).

### Avant / après, 1er janvier à 0 h (km/h)
| Spot | Capture | Carte rejouée | **P1** | P2 |
|---|---|---|---|---|
| Le Verdon | 41 | 40 | **39** | 42 |
| Soulac | 39 | 41 | **41** | 42 |
| L'Amélie | 38 | 40 | **40** | 46 |
| Le Gurp | 29 | 30 | **37** | 38 |
| Montalivet | 28 | 32 | **37** | 38 |
| Hourtin | 34 | 35 | **38** | 43 |
| Carcans | 39 | 43 | **40** | 41 |
| Lacanau | 27 | 45 | **42** | 44 |
| Le Porge | 41 | 44 | **41** | 41 |
| La Jenny | 32 | 34 | **39** | 39 |
| Le Grand Crohot | 42 | 44 | **40** | 41 |
| Le Truc Vert | 31 | 38 | **41** | 42 |
| Le Cap Ferret | 26 | 35 | **41** | 44 |
| La Salie | 23 | 25 | **35** | 38 |

À cette heure, tous les spots sont « Mauvais », avant comme après.

### Effet sur la note, deux heures plus parlantes (niveau Confirmé)
Choisies parmi les heures où la carte actuelle disperse le plus les notes : ce sont des cas marqués.

| Spot | Vent de terre (25/11, 17 h) avant → P1 | Vent de mer modéré (23/11, 11 h) avant → P1 |
|---|---|---|
| Le Verdon | 4, Parfait → 11, Très bon | 16, Très bon → 15, Bon |
| Soulac | 5, Très bon → 11, Très bon | 18, Médiocre → 18, Correct |
| L'Amélie | 6, Parfait → 10, Très bon | 19, Médiocre → 16, Correct |
| Le Gurp | 7, Très bon → 10, Très bon | 13, Correct → 16, Correct |
| Montalivet | 7, Bon → 10, Très bon | 13, Correct → 16, Correct |
| Hourtin | 4, Parfait → 10, Très bon | 15, Correct → 15, Bon |
| Carcans | 9, Très bon → 13, Très bon | 21, Médiocre → 16, Correct |
| Lacanau | 8, Parfait → 14, Parfait | 13, Correct → 17, Correct |
| Le Porge | 12, Très bon → 13, Très bon | 17, Correct → 13, Bon |
| La Jenny | 10, Parfait → 16, Très bon | 12, Bon → 12, Bon |
| Le Grand Crohot | 16, Très bon → 17, Très bon | 17, Correct → 12, Bon |
| Le Truc Vert | 14, Très bon → 18, Bon | 12, Bon → 13, Bon |
| Le Cap Ferret | 17, Bon → 22, Bon | 14, Correct → 13, Bon |
| La Salie | 16, Bon → 23, Bon | 12, Très bon → 12, Bon |

### Ce que P1 peut dégrader
- **Vrais écarts atténués** : ECMWF, GFS et ARPEGE (9 à 25 km) ignorent caps, îles et abris. La Palue / Morgat (baie abritée) : écart 16 → 7 km/h. La médiane garde une partie de la différence, pas tout.
- **Plages exposées** : des spots aujourd'hui sur case de mer vont baisser par fort vent de mer, alors que les stations donnent plutôt raison à la case de mer.
- **Quota** : la page Spots charge tous les spots du pays (393 en France) quand les données ont plus de 30 min. Le vent à 5 modèles coûte environ 2,5 appels par spot au lieu de 1 (requête de vent en plus), soit environ 1 400 appels au lieu de 790 (estimation) avec la houle, pour une limite de 10 000 par jour. Proposé : 5 modèles seulement pour la région ouverte et les favoris (14 spots : 49 appels au lieu de 28). Les tuiles des régions garderaient alors le modèle unique, ou n'afficheraient pas de vent : à trancher.

### Piste non chiffrée à fond
Corriger la faiblesse par fort vent de mer (AROME seul en case de mer colle à Biscarrosse, mais donne 43 pour 25 mesurés à Vendays, dans les terres). À reprendre avec le bilan des relevés, sans toucher à la règle du 21 octobre sans accord.

## En attente de la décision du propriétaire
P1, P2 ou rien ; et pour P1, le sort des tuiles de régions.
