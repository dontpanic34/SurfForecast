# Les modèles de chaque site de prévision (étude, nuit du 31 décembre au 1er janvier)

Demande : un réglage où l'on touche « Modèle », on choisit le site qu'on consulte d'habitude, et l'appli prend les modèles que ce site utilise **par défaut**. Étude et maquette seulement : **rien n'est codé**.

Maquette : `docs/refonte-suite/modeles-habitude/` (`maquette.html`, captures 390 px `a*.png` et `b*.png` ; `python3 faire.py` puis `node captures.js`). **Variante A** (conseillée) : ligne « Modèle » dans « Plus de réglages », liste des sites. **Variante B** : un troisième choix « Comme mon site » dans « Sources des prévisions ».

## Comment lire
- **Vérifié** : écrit par le site lui-même (page officielle).
- **Probable** : page officielle ancienne ou incomplète, ou source tierce concordante.
- **Inconnu** : rien de trouvé. On ne devine pas.
- « Lu » : page ouverte directement. « Extrait » : la page officielle n'a pas pu être ouverte depuis ce serveur (site qui refuse, ou réseau fermé) ; on s'appuie sur l'extrait rendu par le moteur de recherche. **À revoir d'un clic avant de coder.**

## 1. Le modèle par défaut de chaque site

| Site | Vagues | Certitude | Vent | Certitude |
|---|---|---|---|---|
| Surfline | LOTUS (modèle maison, bâti sur WaveWatch III) | Vérifié (extrait) | GFS (NAM en Amérique du Nord et à Hawaï) | Vérifié (extrait, article ancien) |
| Surf-Forecast | GEFS (moyenne de 30 calculs) ; GFS-Wave au choix pour les abonnés | Probable (extrait) | Famille GFS | Probable, faible |
| Yadusurf | Previmer les 5 premiers jours, puis NOAA / WaveWatch III | Vérifié (lu), mais la notice paraît ancienne | AROME, puis ARPEGE, puis GFS | Probable (fiche de l'appli, ancienne) |
| Lacanau Surf Info | Inconnu (bulletins rédigés par une personne) | Inconnu | Inconnu | Inconnu |
| Windguru | GFS-Wave 16 km | Vérifié (extrait, annonce de 2021, toujours affiché fin 2026) | GFS 13 km | Probable (premier tableau ; le « WG » est un mélange maison) |
| Windy | ECMWF WAM | Probable (forum officiel) | Carte : ECMWF 9 km. Fiche d'un point : meteoblue AI | Vérifié (extrait) |
| Windfinder | Inconnu | Inconnu | « Forecast » : GFS 13 km ; « Superforecast » : WRF / RRFS, maille fine | Vérifié (extrait) ; lequel s'ouvre d'abord : probable Superforecast |
| Windy.app | Inconnu | Inconnu | GFS 27 km (version gratuite) | Vérifié (extrait) |
| Surf-report.com | WaveWatch III (et GWES, modèle maison) sur les **cartes** | Probable | GFS sur les **cartes** | Probable |
| Allosurf | WaveWatch III 27 km | Vérifié (extrait, titre des pages) | GFS 27 km | Vérifié (extrait) |

Il y a du surf : rien de trouvé, non proposé dans la maquette.

### Sources
- Surfline : [What is LOTUS?](https://support.surfline.com/hc/en-us/articles/4410495359643-What-is-LOTUS), [Live Wind](https://support.surfline.com/hc/en-us/articles/5291311612315-Live-Wind), [Surfline Charts](https://support.surfline.com/hc/en-us/articles/16345467668763-Surfline-Charts-map-of-wave-height-period-wind-and-swell-components).
- Surf-Forecast : [annonce Premium et GFSWAVE](https://www.surf-forecast.com/greenroom/surf-forecast-premium-launches-16-day-forecast-and-new-improved-modelling/).
- Yadusurf : [Aide](https://www.yadusurf.com/Papers/Comment-Ca-Marche) (lue), [fiche App Store](https://apps.apple.com/fr/app/yadusurf-vagues-vent-spots/id510034859) (extrait).
- Lacanau Surf Info : [page Prévisions](https://www.lacanausurfinfo.com/page/0-57/meteo-previsions.html) (aucun modèle cité dans les extraits).
- Windguru : [Nouvelles](https://www.windguru.cz/news.php), [exemple de page de spot](https://www.windguru.net/).
- Windy : [meteoblue AI par défaut](https://www.windy.com/articles/43920), [forum : ECMWF par défaut](https://community.windy.com/topic/4028/default-forecast-model).
- Windfinder : [Forecast et Superforecast](https://www.windfinder.com/help/usage/forecast-superforecast).
- Windy.app : [guide](https://media.windy.app/guide-ios).
- Surf-report.com : [cartes des modèles](https://www.surf-report.com/modele-previsions/).
- Allosurf : [exemple La Gravière](https://www.allosurf.net/meteo/surf/hossegor-la-graviere-meteo-ww3-27-gfs-27-1-a-16-jours-136.html).
- Open-Meteo (pages lues) : [vagues](https://open-meteo.com/en/docs/marine-weather-api), [météo](https://open-meteo.com/en/docs), [ECMWF](https://open-meteo.com/en/docs/ecmwf-api).

## 2. Ce que l'appli peut obtenir (Open-Meteo)

| Site | L'appli prendrait, vagues | Vent | Verdict affiché |
|---|---|---|---|
| Windguru | GFS Wave 16 km (`ncep_gfswave016`) | GFS (`gfs_seamless`) | Mêmes modèles |
| Windy | ECMWF WAM (`ecmwf_wam`) | ECMWF 9 km | Mêmes modèles que la carte (pas meteoblue AI) |
| Allosurf | GFS Wave 25 km (`ncep_gfswave025`, à ajouter) | GFS | Mêmes modèles |
| Surfline | GFS Wave (LOTUS est privé) | GFS | Houle au plus proche |
| Surf-Forecast | GFS Wave (pas de GEFS vagues dans la page vagues d'Open-Meteo) | GFS | Houle au plus proche |
| Yadusurf | GFS Wave (Previmer n'existe pas chez Open-Meteo ; même famille WaveWatch III) | AROME, puis ARPEGE, puis GFS | Houle au plus proche |
| Surf-report.com | GFS Wave | GFS | Probablement les mêmes |
| Windfinder | Auto (inconnu) | GFS | Vent seulement |
| Windy.app | Auto (inconnu) | GFS | Vent seulement |
| Lacanau Surf Info | Auto | Auto | Modèle non publié |

Nuance Surfline : LOTUS ajoute les fonds près du bord, l'apprentissage et des prévisionnistes. GFS Wave en est le plus proche par l'origine, **pas** par le résultat : les chiffres peuvent nettement différer.
Nuance Yadusurf : MF-WAM (français, maille plus fine) est l'autre choix possible ; pris GFS Wave pour rester dans la même famille.

### Même avec le bon modèle, les chiffres ne seront pas identiques
Point de calcul différent, heure de mise à jour, hauteur « houle » ou « vagues totales », période de pic ou moyenne, et dans l'appli le vent **ressenti** (rafales comprises, règle déjà tranchée). La maquette dit donc « Mêmes modèles », jamais « mêmes chiffres ».

## 3. Ce que le code actuel ne sait pas faire (`claude/refonte`)
Constaté à la lecture de `SurfRepository.kt`, sans rien changer :
1. **Vent** : même en « Choisir moi-même », le vent affiché reste la médiane de tous les modèles (`windConsensus`). Choisir GFS ne donne pas le vent de GFS. Le réglage demande une voie « un seul modèle de vent ».
2. **Période** : en manuel, la période vient de GFS Wave quel que soit le modèle de houle (`referencePeriods`). Pour « comme Windy », il faut la période d'ECMWF.
3. **Vent à trois étages** (Yadusurf : AROME, ARPEGE, GFS) : la configuration n'a que deux cases (court et long terme).
4. **ECMWF** : l'appli prend `ecmwf_ifs025` (25 km), alors que sa fiche écrit 9 km. Open-Meteo propose aussi l'IFS 9 km (identifiant probable `ecmwf_ifs`, à vérifier avant de coder).
5. **GFS Wave 25 km** (Allosurf) : absent de `WaveModel`.

## 4. Choix faits sans demander (à confirmer)
- Le défaut reste **Auto** ; le réglage est un choix de plus, rien n'est retiré.
- La note et les étoiles suivent le modèle choisi.
- Le vent reste affiché en ressenti.
- Un site au modèle inconnu reste dans la liste, avec « Auto » dit clairement.
- Noms des sites en texte seul, aucun logo.

## 5. Questions pour le propriétaire
1. Variante A (ligne « Modèle » et liste des sites) ou B (dans « Sources des prévisions ») ?
2. Garde-t-on Lacanau Surf Info, dont le modèle est inconnu ? Le plus sûr serait de leur demander.
3. Pour Windy : le modèle de la carte (ECMWF, proposé), faute de pouvoir prendre celui de la fiche (meteoblue) ?

## Suite du 1er janvier 2027
- Lacanau Surf Info : sa page de prévisions affiche le tableau de Windguru (réglage m=3, mw=84, soit GFS 13 km et GFS-Wave 16 km). Lu dans sa page.
- GEFS vagues : disponible chez Open-Meteo, `ncep_gefswave025` (31 calculs, la moyenne est à faire). Essayé le 1er janvier.
- Windfinder et Windy.app retirés (vent seulement). Huit sites restent.
- Décidé par le propriétaire : ajouter GEFS et Previmer aux sources, et les suivre comme les autres modèles.
- Maquette à jour : `docs/refonte-suite/modeles-habitude/maquette-validee.html`.
