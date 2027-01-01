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
- GEFS vagues : Open-Meteo accepte le nom `ncep_gefswave025` mais ne renvoie que des valeurs **vides** (corrigé l'après-midi du 1er janvier, voir plus bas). Il se lit chez la NOAA.
- Windfinder et Windy.app retirés (vent seulement). Huit sites restent.
- Décidé par le propriétaire : ajouter GEFS et Previmer aux sources, et les suivre comme les autres modèles.
- Maquette à jour : `docs/refonte-suite/modeles-habitude/maquette-validee.html`.

## GEFS et Previmer : ce qui existe, et première comparaison (1er janvier 2027, après-midi)

### Previmer n'existe plus ; sa suite est MARC (Ifremer), en panne aujourd'hui
- **Arrêt** : « Arrêt du site web et de la diffusion des données PREVIMER au 15 décembre 2016 » ([previmer.org](https://www.previmer.org/actualites/fin_du_projet_previmer_phase_ii), lu). La même page nomme la suite : les modèles **opérationnels** du Shom (WW3) sur data.shom.fr, et les modèles **de recherche** de Previmer, WW3 compris, sur **MARC** (Ifremer / LOPS).
- **Lien prouvé** : c'est la même série. Le fichier MARC du golfe de Gascogne et de la Manche va du 1er janvier 2008 au 31 décembre 2026 sans coupure en 2016 (lu).
- **Toujours calculé ?** Oui, mais à l'arrêt : dernier calcul du 25 décembre 12 h UTC, fin des prévisions le 31 décembre 11 h. Ifremer annonce « des arrêts de production erratiques » jusqu'en février 2027, pendant un changement de machines ([annonce du 20 octobre 2026](https://marc.ifremer.fr/actualites/perturbations_et_absence_de_produits), lue).
- **Accès** : libre, sans compte ni clé, serveur `tds1.ifremer.fr` (OPeNDAP), lisible aussi depuis un navigateur ou un téléphone. Mailles de 200 m à la côte, ou grille régulière d'environ 3,7 km ; une valeur par heure, 6 jours ; vent ECMWF.
- **Licence** : « Licence ouverte » sur la [fiche du modèle](https://sextant.ifremer.fr/record/0873e969-6c97-4405-a040-fd4599f5c936/), « No restrictions » dans les fichiers. Les mentions du site MARC réservent, elles, « les informations et photographies présentées sur ce site » à un usage personnel : nous lisons les fichiers, pas le site. Un mot à marc@listes.ifremer.fr lèverait le doute.
- **Nom à afficher** : « MARC (Ifremer), ex-Previmer ». Jamais « Previmer » seul. L'autre descendant, WW3 Météo-France / Shom, opérationnel et déjà relevé, ne doit pas non plus s'appeler Previmer.

### Yadusurf aujourd'hui (données de sa page, Les Estagnots, lues le 1er janvier à 14 h UTC)
- Toute la houle affichée, du 31 décembre au 8 janvier, vient de sa source n° 3. Elle suit GFS-Wave de très près (corrélation 0,99, contre 0,96 pour ECMWF et MF-WAM) : c'est donc presque sûrement la NOAA.
- Sa source n° 5 a pour dernier calcul le **25 décembre 12 h**, exactement comme MARC. Déduction (Yadusurf ne nomme pas ses sources) : c'est le « Previmer » de sa notice, mis de côté parce qu'il est périmé.
- Donc « comme Yadusurf » = GFS-Wave aujourd'hui, et MARC sur les premiers jours quand il tourne.

### GEFS : lu chez la NOAA
- Dépôt ouvert `noaa-gefs-pds`, moyenne et écart des 31 calculs déjà faits, 25 km, toutes les 3 h. Quota Open-Meteo utilisé : **zéro**. (La demande à Open-Meteo aurait compté pour 195 appels par relevé, pour des cases vides.)
- Hauteur et période : égales à notre propre moyenne des 31 calculs (vérifié). Direction : la NOAA fait une moyenne arithmétique, fausse autour du nord. On ne la garde que si l'écart entre calculs est sous 40° (erreur de 9° au plus, vérifié sur deux échéances) ; sinon, vide.
- Pour l'appli : `https://raw.githubusercontent.com/dontpanic34/surfforecast/data/data/gefs/dernier.json` (34 Ko compressé, 400 spots, 8 jours).

### Ajouté au relevé (`main`, `scripts/collect/modeles_plus.py`)
Aux mêmes 22 bouées et aux mêmes heures que les autres. 38 secondes de plus, un échec laisse le reste intact. Lancé à la main et vérifié sur `data` : GEFS présent aux 22 bouées ; MARC absent, avec la raison écrite dans le fichier. Il entrera seul quand Ifremer relancera ses calculs (essayé sur les heures du 25 au 31 décembre : 20 bouées, pas la Corse). Le bilan quotidien (`scripts/notes/`) prend tout modèle nouveau sans réglage.

### Première comparaison, du 13 octobre au 31 décembre 2026
303 heures différentes, 20 bouées, environ 2 180 mesures par échéance, les mêmes pour tous. Trois bouées couvrent toute la période (Cap Ferret, Saint-Jean-de-Luz, Pierres Noires) ; les autres surtout octobre. Mesures : archive officielle Candhis en octobre, direct ensuite (H1/3 × 1,065). MF-WAM est lu un jour plus tôt dans l'archive, comme dans `scripts/notes/`.

**Hauteur : erreur moyenne (quadratique) et biais, en mètres**
| Échéance | MF-WAM | ECMWF | GFS | DWD-GWAM | GEFS |
|---|---|---|---|---|---|
| J | 0,35 / +0,03 | 0,35 / +0,08 | 0,40 / -0,08 | 0,51 / +0,18 | 0,50 / +0,20 |
| J+1 | 0,36 / +0,02 | 0,36 / +0,08 | 0,40 / -0,09 | 0,54 / +0,16 | 0,50 / +0,19 |
| J+2 | 0,38 / +0,01 | 0,39 / +0,08 | 0,42 / -0,09 | 0,54 / +0,13 | 0,50 / +0,18 |
| J+3 | 0,40 / -0,01 | 0,40 / +0,06 | 0,46 / -0,10 | 0,56 / +0,11 | 0,51 / +0,17 |
| J+4 | 0,48 / -0,04 | 0,48 / +0,05 | 0,52 / -0,13 | 0,62 / +0,08 | 0,55 / +0,14 |
| J+5 | 0,51 / -0,05 | 0,51 / +0,05 | 0,62 / -0,13 | 0,69 / +0,02 | 0,62 / +0,10 |

**Par taille de mer, à J+3**
| Hauteur mesurée | MF-WAM | ECMWF | GFS | DWD-GWAM | GEFS |
|---|---|---|---|---|---|
| moins de 1 m | 0,23 | 0,24 | 0,26 | 0,45 | 0,42 |
| 1 à 2 m | 0,34 | 0,36 | 0,38 | 0,47 | 0,48 |
| 2 à 3 m | 0,46 | 0,47 | 0,51 | 0,52 | 0,51 |
| plus de 3 m | 0,72 | 0,66 | 0,84 | 0,93 | 0,74 |

**MARC**, calcul le plus récent seulement (le serveur ne garde pas les prévisions plus anciennes), contre les autres le jour même, avant le 25 décembre : Atlantique et Manche, 1 344 mesures, 280 heures.
| | MARC | MF-WAM | ECMWF | GFS | GEFS |
|---|---|---|---|---|---|
| toutes tailles | **0,33** / -0,03 | 0,40 / +0,06 | 0,40 / +0,11 | 0,45 / -0,13 | 0,57 / +0,28 |
| moins de 1 m | **0,19** | 0,25 | 0,26 | 0,24 | 0,49 |
| 1 à 2 m | **0,21** | 0,32 | 0,34 | 0,33 | 0,51 |
| 2 à 3 m | **0,32** | 0,40 | 0,41 | 0,44 | 0,54 |
| plus de 3 m | **0,55** / -0,26 | 0,61 | 0,58 | 0,73 | 0,75 |

Son avance vient surtout des bouées abritées et de la Manche ; à Cap Ferret, MF-WAM et ECMWF font mieux (0,28 et 0,27 contre 0,35). En Méditerranée (417 mesures), il est à égalité avec eux (0,21 contre 0,22). Sa vraie prévision à plusieurs jours n'est pas jugée : on n'a que celle du 25 décembre, plutôt moins bonne que les autres à J+2 et J+3 (trop basse d'environ 0,4 m), un seul cas.

**Période** (houle de plus de 0,5 m)
- Période moyenne, octobre à décembre, contre la bouée (Tm02) : MARC se trompe de 1,0 s (biais -0,6). Les autres ne donnent pas la même sorte de période, donc leur écart brut ne se compare pas ; une fois l'écart constant retiré : MARC 0,7 s, ECMWF 0,9, MF-WAM 1,1, GFS 1,5.
- Période de pic, octobre, J+1 : GFS 2,2 s (biais 0), GEFS 2,5 s (biais +0,4). GEFS n'apporte rien.

### Recommandation (rien n'est changé dans l'appli ni dans les poids)
1. **GEFS : poids 0 dans la moyenne.** Près de nos côtes il voit trop gros (maille de 25 km). Lui donner 15 % ne change rien jusqu'à J+3 (0,000 à 0,004 m) et gagne 0,01 m à J+4, 0,005 m à J+5 : trop peu. L'offrir seulement pour « comme Surf-Forecast ».
2. **Écart entre calculs** : utilisable comme confiance, avec prudence. À J+5, quand il est faible (moins de 0,22 m), notre moyenne se trompe de 0,24 m ; quand il est fort (plus de 0,40 m), de 0,63 m. Mais la hauteur prévue annonce l'erreur presque aussi bien (corrélation 0,41 contre 0,43).
3. **MARC : poids 0 tant qu'il est en panne**, puis à étudier sérieusement : 25 % dans la moyenne du jour même ferait passer l'erreur de 0,37 à 0,33 m, 40 % à 0,32 m.
4. **Quand trancher** : il faut 45 jours de relevés. GEFS : vers le 15 février 2027. MARC : 45 jours après son retour, donc mi-avril s'il revient début mars.

Scripts : `scripts/houle/modeles/gefs_marc/`.
