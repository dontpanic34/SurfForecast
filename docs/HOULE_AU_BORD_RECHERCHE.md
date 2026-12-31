# Prévoir la houle au bord, spot par spot : ce qui existe et ce qui est le plus fiable

Recherche du 31 décembre 2026, à la demande du propriétaire. Aucun code dans l'appli, aucun APK. **En attente de sa décision.**

Repères : **[lu]** page d'origine ouverte ce jour ; **[testé]** fichier téléchargé et mesuré ce jour ; **[éditeur]** affirmation du fournisseur, non vérifiée ; **[résumé]** vu seulement dans un résumé de moteur de recherche ; **[déduit]** notre raisonnement.

## 1. Conclusion

1. **Un calcul public avec les fonds existe déjà pour toute la France** : le WAVEWATCH III côtier de Météo-France et du Shom. Gratuit, usage libre en citant la source, 3 jours de prévision. Il couvre 401 de nos 403 spots à moins de 2 km. On ne le connaissait pas.
2. **Il voit ce que l'appli ne voit pas** : aujourd'hui Open-Meteo donne la même case à La Gravière et à Santosha ; lui donne deux houles différentes, comme notre SWAN.
3. **Aux bouées, il fait à peu près jeu égal avec ce qu'on affiche déjà**, pas mieux de façon nette. Son intérêt est l'écart d'un spot à l'autre, et aucune bouée ne le prouve encore sur nos plages.
4. **Notre SWAN** : à geler. Ne pas le jeter, ne pas l'étendre. Il sert de deuxième avis autour de Capbreton.
5. **La taille de la vague qui casse** reste un autre problème : aucun de ces modèles ne la donne. Il faut des observations.

## 2. Ce qu'on a aujourd'hui (vérifié dans le code, branche `claude/refonte`)

- Houle affichée : Open-Meteo (MF-WAM, ECMWF, GFS Wave), sans correction des fonds.
- `PeakCoefficientsData.kt` : 483 points à environ 6 m de fond, 11 directions × 6 périodes × 2 tailles, calculés avec SWAN et la carte Shom HOMONIM à 100 m. `MyPeaks.kt` s'en sert seulement pour « Mes pics », en rapport entre le pic et le spot voisin, borné de 0,4 à 1,8.
- `SwellAtShore.kt` : formule de Komar et Gaughan, calée sur une seule valeur (1,3 m à 14 s = 1,6 m à Montalivet).
- **Vérification sur le terrain** : aucune mesure (une première comparaison à une observation à l'œil, le 30/11/2026, en section 7). `docs/JOURNAL.md` note seulement que SWAN est « cohérent » avec un souvenir de deux jours à Capbreton (30 novembre et 1er décembre). Les contrôles faits comparent SWAN à lui-même. `docs/OBSERVATIONS_MONTALIVET.md` est vide.

## 3. Prévisions côtières déjà calculées

| Source | Finesse près de la côte | Zone | Durée | Mise à jour | Accès | Licence, coût |
|---|---|---|---|---|---|---|
| **WW3 Météo-France / Shom** | 0,2 à 0,8 km au droit de nos spots (médiane 0,56) **[testé]** ; « 100 à 400 m » **[éditeur]** | France, Corse comprise ; Atlantique au nord de 43,3° N | 3 jours, toutes les heures puis toutes les 3 h à la fin **[testé]** | 4 fichiers par jour vus (0, 6, 12, 18 h) **[testé]** | Fichiers NetCDF sans clé, environ 200 Mo par façade **[testé]** | Licence Ouverte 2.0, gratuit **[lu]** |
| **WW3 MARC (Ifremer, ex-Previmer)** | 200 m | France, 9 zones en Atlantique et Manche, 4 en Méditerranée | Environ 6 jours | 1 fois par jour | THREDDS / OPeNDAP, formulaire | Fiches de données : Licence ouverte **[lu]** ; mentions du site : usage personnel **[lu]**. Contradiction à lever avec Ifremer |
| **Copernicus Marine IBI** | 1/36°, environ 3 km | 26 à 56° N, 19° O à 5° E : Espagne, Portugal, Maroc nord et centre | 10 jours, toutes les heures | 2 calculs par jour | Fichiers, compte gratuit | « Free, open » **[lu]** ; texte de licence non ouvert |
| **MF-WAM Météo-France** | 0,025° à 0,5° | Monde, France | Selon paquet | - | data.gouv.fr, API | Licence Ouverte 2.0 |
| **Open-Meteo (l'actuel)** | 5 à 25 km | Monde | Longue | - | API simple | Déjà utilisé |
| **IPMA (Portugal)** | 0,05°, environ 5 km | Portugal | 3 jours pour SWAN | - | Pas d'accès ouvert trouvé | Non trouvée |
| **Puertos del Estado (Espagne)** | Modèles locaux de ports (SAPO, SWAN) **[résumé]** | Ports | - | - | Conditions non trouvées | Non trouvée |

**Ifremer MARC** : le site annonce le 20 octobre 2026 des « arrêts de production erratiques » jusqu'en février 2027. À ne pas prendre comme source principale maintenant. Prévihoule, qui l'utilisait, s'ouvre pour cette raison sur Météo-France **[lu]**.

**Maroc** : rien de plus fin que Copernicus IBI trouvé ; recherche peu poussée. IBI s'arrête à 26° N.

**Copernicus IBI** avait déjà été essayé (`docs/A_FAIRE.md`) : même houle à Capbreton, Hossegor et Seignosse. Il ne règle pas les plages, mais c'est une base sérieuse hors de France.

### Ce que nous avons mesuré dans les fichiers Météo-France (31 décembre) [testé]

- Atlantique : 92 757 points de calcul. Méditerranée : 89 695. Paramètres : hauteur, direction, période, mer du vent, deux houles.
- Point de calcul le plus proche, sur 403 spots : 381 à 1 km ou moins, 397 à 1,5 km, 401 à 2 km. Les deux autres : Tronoën (2,2 km) et Siouville (2,7 km), dont la position est approchée dans notre liste.
- 373 points différents pour 403 spots.
- Maille médiane : Aquitaine 0,69 km, Charentes à Loire 0,69, Bretagne 0,53, Normandie et Nord 0,62, Méditerranée 0,25, Corse 0,24. **La maille de 200 m n'est donc pas générale** : sur nos plages landaises et girondines, c'est plutôt 700 m.
- **Piège** : le point le plus proche est parfois dans la zone où ça casse, ou à sec à marée basse. À Lacanau, il donnait × 0,42 alors que les points voisins, 700 m plus au large, donnent × 0,81. Il faut choisir chaque point, pas prendre le plus proche.
- Le serveur garde environ deux semaines (le 17 décembre répond, le 16 non).

## 4. Archives longues, pour des coefficients sans refaire tourner un modèle

| Archive | Période | Finesse | Zone | Licence |
|---|---|---|---|---|
| **WW3 Météo-France / Shom** | Depuis le 1er janvier 2016 **[éditeur]** | La même que la prévision | France | Licence Ouverte 2.0 |
| **RESOURCECODE (Ifremer)** | 1994 à 2024 | 10 km au large, 200 m en eau peu profonde ; 328 000 points | 36 à 63° N, 12° O à 13,5° E : France atlantique, nord de l'Espagne, Portugal | CC BY-SA 4.0 : citer, et partager à l'identique ce qu'on en tire |
| **HOMERE (Ifremer)** | 1994 à 2020 | Côtière | Manche, Gascogne | Remplacé par RESOURCECODE |

- La plus utile : l'archive Shom, parce que c'est le même modèle que la prévision. Elle se demande **un jour à la fois, par mail** : pas de téléchargement en nombre trouvé.
- RESOURCECODE ouvre la porte à l'Espagne atlantique et au Portugal, pas au Maroc. Son site répondait « temporairement en accès restreint » ce jour.
- Aux bouées, RESOURCECODE annonce une erreur sur la hauteur de 0,25 m à SEM-REV et 0,37 m aux Pierres Noires (2015 à 2019) **[éditeur, lu]**. C'est un calcul après coup : une prévision fait en général moins bien.

## 5. Fonds marins

| Carte | Finesse | Ce qu'elle apporterait |
|---|---|---|
| Shom HOMONIM façade Atlantique | 0,001°, environ 111 m, 2015, libre | C'est la nôtre. Faite justement pour les modèles de Météo-France et du Shom |
| Shom, cartes côtières | 20 m d'après notre journal | Seulement par endroits : Gironde, Arcachon, Saint-Jean-de-Luz, pertuis, Saint-Malo, Morbihan… |
| Litto3D (Shom / IGN) | 1 m et 5 m, libre | Nouvelle-Aquitaine 2020-2022, Bretagne 2018-2021, PACA 2015, Corse 2017-2018… Jusqu'à environ 10 m de fond visés. C'est la seule qui montre des bancs, mais ceux du jour du relevé |
| EMODnet | Environ 115 m | Rien de plus : notre essai donnait presque pareil que le Shom |

**[déduit]** Une carte plus fine aide sur les fonds qui ne bougent pas (roche, fosse de Capbreton, Bretagne, Pays basque). Sur les bancs de sable, elle fige un relevé ancien : le gain n'est pas acquis.

## 6. Mesures pour vérifier

- **CANDHIS (Cerema)** : 126 campagnes, 97 en métropole, 47 à 25 m de fond ou moins. Licence Etalab. **Une API existe** (documentation d'octobre 2024), avec clé gratuite à demander ; notre `A_FAIRE.md` disait qu'il n'y en avait pas.
- Ce jour, les bouées en temps réel s'arrêtent au 29 décembre, vers 14 h 30.
- Bouées les plus utiles, car proches du bord et en service récemment :

| Bouée | Fond | Spot le plus proche | Période |
|---|---|---|---|
| Saint-Jean-de-Luz 06403 | 20 m | 1,1 km | depuis 2013 |
| Anglet 06402 | 50 m | 6,8 km | depuis 2009 |
| Royan 01705 | 14 m | 1,5 km | depuis 2019 |
| Île d'Yeu Nord 08504 | 9 m | 14,5 km | depuis 2005 |
| Port-la-Nouvelle 01102 | 13 m | 2 km | depuis 2025 |
| Port d'Antifer 07610 | 8 m | 1,3 km | 2022 à 2026 |
| Penly 07608 | 11 m | 2,6 km | 2017 à 2024 |
| Flamanville 05009 | 17 m | 2,7 km | 2018 à 2020 |

- **Trou important** : aucune bouée près du bord entre Royan et Anglet. Montalivet, Lacanau et Hossegor ne peuvent être vérifiés que par des yeux sur la plage.

## 7. Nos essais du jour [testé]

### Contre 18 bouées, 17 au 29 décembre
Le modèle côtier à 0-24 h d'échéance, et les modèles de l'appli lus chez Open-Meteo aux mêmes positions et aux mêmes heures. Moyenne des 18 bouées, hauteur de houle :

| Modèle | Erreur moyenne | Erreur quadratique | Écart (trop haut) |
|---|---|---|---|
| **WW3 côtier Météo-France** | **0,28 m** | **0,34 m** | + 0,23 m |
| Moitié MF-WAM, moitié ECMWF (proche de l'appli à court terme) | 0,29 m | 0,35 m | + 0,23 m |
| MF-WAM | 0,31 m | 0,37 m | + 0,22 m |
| ECMWF | 0,32 m | 0,37 m | + 0,24 m |
| GFS Wave | 0,33 m | 0,37 m | 0,00 m |

Bouée par bouée (erreur quadratique, WW3 côtier puis mélange de l'appli) : Cap Ferret 0,38 / 0,52 ; Saint-Jean-de-Luz 0,42 / 0,33 ; Île d'Yeu Nord 0,27 / 0,56 ; Pierres Noires 0,78 / 0,78 ; Noirmoutier 0,40 / 0,27 ; Sète 0,09 / 0,30 ; Royan 0,32 / 0,25.

À lire avec prudence :
- 12 jours très agités, et **2 jours seulement pour 15 des 18 bouées** : l'écart entre les deux premières lignes ne veut rien dire.
- Les bouées donnent H1/3, les modèles Hm0, en général un peu plus grand : une partie du « trop haut » vient de là.
- Le chiffre WW3 est la moyenne de plusieurs calculs du jour ; celui d'Open-Meteo est son historique de prévisions. Les échéances ne sont pas strictement égales.
- À Royan, dans l'estuaire, WW3 ne suit pas les variations mesurées.
- À 48-72 h, l'erreur quadratique de WW3 passe à 0,58 m, contre 0,47 m à 0-24 h (toutes mesures réunies).

### Contre notre SWAN, côte aquitaine
127 heures de houle « normale » au large (2 à 3 m, 11 s et plus, 283 à 313°). Hauteur au point côtier divisée par la hauteur au large :

| Spot | Notre SWAN | WW3 public |
|---|---|---|
| Montalivet | 0,79 | 0,75 |
| Hourtin | 0,81 | 0,82 |
| Lacanau | 0,87 | 0,81 |
| Les Bourdaines | 1,03 | 0,98 |
| **La Gravière** | **1,02** | **0,73** |
| La Centrale | 0,41 | 0,60 |
| Santosha | 0,57 | 0,62 |
| Les Océanides | 0,78 | 0,62 |
| Anglet | 1,00 | 0,77 |
| Hendaye | 0,46 | 0,65 |

- Accord de forme : écart moyen de 5 % sur le Médoc et le nord des Landes, 9 % de Capbreton à Seignosse, 15 % au Pays basque.
- **[déduit]** Les deux voient l'ombre de la fosse de Capbreton : notre calcul n'est pas absurde. Mais WW3 utilise la même famille de cartes des fonds : leur accord n'est pas une preuve de terrain.
- Là où les fonds sont compliqués, ils se contredisent (La Gravière, Hendaye) et **on ne sait pas lequel a raison**. Près de la fosse, SWAN lit des fonds à 100 m, WW3 a une maille de 650 m et un seul point pour Santosha, Le Prévent et La Piste. Les points comparés ne sont pas au même endroit (environ 1 km à La Gravière) ni à la même profondeur.

### Jours sans tempête (test demandé par le propriétaire)
Fichiers Météo-France du 17 au 31 décembre 2026 (58 calculs), 6 heures d'analyse de chaque. « Sans tempête » = 1 à 3 m au large, 10 s et plus, peu de mer du vent. **127 heures sur 9 jours** : ce sont les mêmes heures que la comparaison ci-dessus, examinées plus en détail. En réalité 2,0 à 3,0 m, 283 à 313° : **aucune houle de moins de 2 m, aucune houle de sud-ouest ou de nord**.

**Aux bouées**, erreur quadratique de WW3 (prévision 0-24 h) selon la houle au large :

| Bouée | 3 m et moins | Plus de 4 m |
|---|---|---|
| Cap Ferret (54 m de fond) | 0,23 m, soit 11 % | 0,56 m, soit 11 % |
| Saint-Jean-de-Luz (20 m de fond) | 0,20 m, soit 11 % | 0,66 m, soit 16 % |

**Aux plages**, part de la houle du large (moyenne, écart-type). « Voisins » : les quatre points WW3 les plus proches.

| Spot | SWAN | WW3 | WW3, voisins |
|---|---|---|---|
| La Gravière | 1,02 ± 0,03 | 0,73 ± 0,04 | 0,69 à 0,84 |
| La Sud | 0,41 ± 0,05 | 0,60 ± 0,05 | 0,51 à 0,69 |
| Le Prévent, Santosha | 0,57 ± 0,06 | 0,62 ± 0,04 | 0,51 à 0,62 |
| La Piste | 0,75 ± 0,06 | 0,62 ± 0,04 | 0,51 à 0,62 |
| Les Cavaliers | 1,04 ± 0,02 | 0,80 ± 0,05 | 0,70 à 0,80, plus deux points à 0 |
| Anglet | 1,00 ± 0,02 | 0,77 ± 0,04 | 0,73 à 0,78 |
| Hendaye | 0,46 ± 0,04 | 0,65 ± 0,06 | 0,29 à 0,64 |

- **L'écart à La Gravière, aux Cavaliers et à Anglet est constant** : ni la tempête, ni la direction (dans la plage vue), ni le choix du point WW3 ne l'expliquent. Les deux calculs diffèrent vraiment.
- **À Hendaye, le résultat dépend du point WW3 choisi** : on ne peut pas dire que les deux se contredisent.
- **À La Sud**, les deux donnent moins qu'à La Gravière ; SWAN creuse davantage l'écart.
- Aucune bouée devant ces plages : **ce test ne dit pas lequel a raison**.

**Archive Shom** : elle se demande jour par jour sur data.shom.fr, avec une adresse mail où arrive le lien. Fichier du 30/11/2026 reçu en 12 minutes au plus : 10 Mo, même grille que la prévision (92 757 points), une valeur toutes les 3 h. Le service public de cartes du Shom remonte seulement au 16/12/2026.

### Le 30 novembre 2026, jour observé à Capbreton (archive Shom)
Première comparaison avec une observation. Propriétaire : Les Océanides le matin, Santosha l'après-midi, « plutôt 1,5 m à 13 s », La Gravière plus gros. Large selon WW3 (44,0 N, 2,6 O) : 2,5 m, 13 s, 302°. De 10 h à 16 h, heure de Paris :

| Spot | Observé | WW3 | SWAN × 2,5 m (large WW3) | SWAN × 2,1 m (annoncé ce jour-là) |
|---|---|---|---|---|
| Les Océanides | environ 1,5 m | 1,4 à 1,5 m | 1,9 m | 1,6 m |
| Santosha | environ 1,5 m | 1,4 à 1,5 m | 1,3 à 1,4 m | 1,2 m |
| La Gravière | « plus gros » | 1,7 à 1,9 m | 2,5 à 2,6 m | 2,2 m |

- WW3 tombe juste sur Capbreton. SWAN n'est pas loin ; son résultat dépend de la houle du large qu'on lui donne.
- La Gravière plus grosse : les deux le disent, sans chiffre observé on ne peut pas les départager.
- **Prudence** : une seule journée, une taille estimée à l'œil et de mémoire, un seul point WW3 pour les deux plages, et la hauteur du modèle avant le bord n'est pas celle de la vague qui casse. Les points voisins vont de 1,2 à 1,75 m.
- Bouées ce jour-là : Cap Ferret 1,6 à 2,1 m mesuré, 1,8 à 2,1 m pour WW3 ; Saint-Jean-de-Luz 1,5 à 2,1 m mesuré, 1,6 à 2,0 m pour WW3.

### Sept jours de l'archive Shom (20 et 26 octobre, 11 et 30 novembre, 1er, 5 et 6 décembre 2026)
De 1,3 à 3,3 m au large, 12 à 18 s, 276 à 312°. Part de la houle du large (moyenne de 9, 12 et 15 h UTC, puis moyenne des 7 jours ; entre parenthèses, le jour le plus bas et le plus haut) :

| Spot | WW3 | SWAN |
|---|---|---|
| Montalivet | 81 % (68-111) | 82 % (72-88) |
| Lacanau | 84 % (72-110) | 90 % (80-97) |
| Les Bourdaines | 98 % (91-105) | 108 % (97-128) |
| La Gravière | 69 % (64-76) | 99 % (89-104) |
| La Sud | 56 % (49-63) | 37 % (24-44) |
| Santosha | 62 % (58-69) | 55 % (44-65) |
| La Piste | 62 % (même point WW3) | 72 % (58-82) |
| Les Océanides | 62 % (même point WW3) | 78 % (71-88) |
| Les Cavaliers | 77 % (70-81) | 104 % (91-110) |
| Anglet | 75 % (69-78) | 99 % (88-103) |
| Hendaye | 64 % (41-72) | 45 % (30-51) |

- **La Gravière, Les Cavaliers, Anglet : SWAN au-dessus de WW3 les 7 jours sur 7**, petite ou moyenne houle.
- **1er décembre, observé à Capbreton (environ 1,5 m, comme la veille)** : WW3 1,5 m aux Océanides et à Santosha ; SWAN 2,0 m et 1,5 m.
- 11 novembre (houle d'ouest, 278°) : WW3 dépasse 100 % à Montalivet et Lacanau, SWAN reste à 86 et 94 %.

Aux bouées, erreur quadratique sur ces 7 jours (56 mesures par bouée, une toutes les 3 h) :

| Bouée | WW3 | MF-WAM et ECMWF à parts égales (Open-Meteo) |
|---|---|---|
| Cap Ferret | 0,22 m | 0,30 m |
| Saint-Jean-de-Luz | 0,34 m | 0,25 m |

Toujours match nul au large : WW3 meilleur à Cap Ferret, moins bon à Saint-Jean-de-Luz (2,4 m au lieu de 3,0 m le 26 octobre). L'archive contient les meilleures estimations du jour, pas la prévision faite plusieurs jours avant.

### Indice : Duckrew, 1er janvier à 10 h (capture du propriétaire)
Duckrew affiche 3,3 m des Casernes à La Gravière, 1,8 m à La Sud, 2,2 m au Prévent, 2,9 m à La Piste. Notre SWAN met les plages dans le même ordre, avec des écarts plus forts (La Sud × 0,41, Le Prévent × 0,59, La Piste × 0,78 ; houle supposée 295°, 13 s, 3 m).
WW3 (calcul du 31 décembre, 12 h UTC) donne aussi moins au sud de la fosse : 2,4 à 2,8 m aux deux points les plus proches du Prévent, contre 3,8 à 4,1 m à La Gravière. Mais il prévoit près de 6 m juste au large : ses points côtiers sont en partie dans la zone où ça casse, et ses chiffres changent beaucoup d'un point au voisin (à La Sud, 2,4 à 3,8 m selon le point). **Rien à en conclure sur qui a raison** : ce sont trois calculs, un seul moment, aucune mesure.

## 8. Comment font les autres (seulement ce qu'ils publient)

- **Prévihoule** : WW3 Météo-France et Ifremer MARC, montrés tels quels. Avertit que ce n'est pas la taille de la vague qui casse, et que les bancs de sable sont inconnus **[lu]**.
- **Yadusurf** : trait plein = Previmer (l'ancien nom de MARC), trait pointillé = NOAA WW3. Page sans date, peut-être ancienne **[lu]**.
- **Surfline** : dit combiner des modèles près du bord, des fonds à haute résolution, des années de relevés et de caméras, et un réglage automatique ; annonce 25 % d'erreur en moins que son ancien modèle, sans préciser quelle erreur **[résumé, affirmation de l'éditeur ; leur site refuse la lecture automatique, je n'ai pas insisté]**.
- **Windguru** : la page d'aide ouverte ne décrit pas ses modèles de vagues. Rien trouvé sur un modèle côtier.

**[déduit]** Ce qui distingue Surfline n'est pas seulement le modèle, c'est la masse d'observations. C'est ce qui nous manque.

## 9. Ce que dit la recherche

- **SWAN sur notre côte marche** : étude du sud de l'Aquitaine (2020), maille de 100 m à la côte, vérifiée sur environ 8 000 mesures d'une bouée à 20 m de fond devant Bayonne : bon accord sur la hauteur (r² 0,87), légère surestimation. La fosse de Capbreton concentre l'énergie au nord et fait de l'ombre au sud. Les auteurs disent que la zone où ça casse n'est pas bien rendue à 100 m **[lu]**. Cela valide la méthode, pas notre calcul.
- **Les coefficients précalculés marchent presque aussi bien que le modèle complet**, sur un site : étude norvégienne (2009), corrélation à la bouée de 0,90 pour les coefficients par direction, 0,96 pour SWAN. Les coefficients héritent des défauts du modèle (+ 18 % ici) **[lu]**.
- **En Californie**, le CDIP utilise ce principe depuis des bouées, avec une carte à 100 m et un point tous les 100 à 200 m de côte, par 10 à 15 m de fond **[lu]**. Les erreurs peuvent être grandes sur une houle donnée (O'Reilly 2016) **[résumé]**.
- **Près d'une côte découpée**, la précision baisse : 15 à 18 % d'erreur en mer d'Iroise, faible sur les côtes ouvertes comme l'Aquitaine (Ifremer, page de 2010) **[lu]**.
- **De la houle à la vague qui casse** : à Hawaï, une formule corrigée par des observations donne une incertitude annoncée de 10 à 15 % (Caldwell et Aucan, 2007), pour des fonds raides très différents des nôtres **[résumé]**. Je n'ai trouvé aucune formule vérifiée sur une plage à barres comme les nôtres.

## 10. Options

| Option | Fiabilité | Zone | Coût | Travail |
|---|---|---|---|---|
| **A. WW3 Météo-France / Shom, 0 à 3 jours** | La meilleure base disponible ; égal à l'appli aux bouées, et distingue les plages | 401 spots français | Gratuit | Moyen : un automate extrait nos points 2 à 4 fois par jour |
| **B. A + coefficients par spot tirés de l'archive Shom, au-delà de 3 jours** | Bonne en théorie, à prouver | 401 spots français | Gratuit | Moyen à gros : archive à récupérer |
| **C. Ifremer MARC, 6 jours** | Du même type | France | Gratuit, licence à confirmer | Moyen ; en panne par moments jusqu'en février |
| **D. Garder et étendre notre SWAN** | Plausible, jamais mesurée | 483 points, Aquitaine | Gratuit, longues heures de calcul | Gros, et à refaire pour chaque côte |
| **E. Copernicus IBI** | Bonne au large, ne sépare pas les plages | Espagne, Portugal, Maroc | Gratuit, compte | Petit à moyen |
| **F. Ne rien changer** | Bonne au large, la même houle pour des plages différentes | Partout | 0 | 0 |

## 11. Recommandation

1. **A, puis B si la vérification est bonne.** Notre propre calcul n'est pas la meilleure façon de faire pour la France entière : un service public le fait déjà, tous les jours, avec le vent, la marée et les courants.
2. **Notre SWAN : geler.** « Mes pics » continue comme aujourd'hui. On le garde si, à Capbreton, il gagne contre WW3 ; sinon on le remplace.
3. **Taille au bord : garder la formule calée**, sans la présenter comme précise, et la recaler avec des observations.
4. **Espagne, Portugal, Maroc : E**, puis des coefficients RESOURCECODE pour l'Espagne atlantique et le Portugal, après avoir lu l'obligation de partage à l'identique.

## 12. Vérification avant de toucher à l'appli

**Étape 1, bouées (automatique, 6 semaines).** Collecter deux fois par jour WW3, les modèles actuels et les bouées. Règles fixées avant de voir le résultat :
- au large et en eau moyenne (Cap Ferret, Belle-Île, Pierres Noires), WW3 ne doit pas faire pire que l'appli de plus de 5 % ;
- près du bord (Saint-Jean-de-Luz, Anglet, Île d'Yeu, Noirmoutier, Antifer si elle répond), il doit faire mieux que l'appli sur la majorité des bouées ;
- compter à part les jours de surf (0,5 à 3 m), pas seulement les tempêtes ;
- si l'archive Shom se télécharge, refaire le test sur une année entière : bien plus solide que 6 semaines.

**Étape 2, Montalivet.** Remplir `docs/OBSERVATIONS_MONTALIVET.md` : date, heure, taille des séries. 20 à 30 sessions, sans regarder la prévision avant. On compare trois calculs : l'appli, WW3, notre SWAN, chacun avec la même formule de taille. On cale sur deux tiers des sessions et on juge sur le dernier tiers.

**Étape 3, Capbreton.** Le même jour, La Gravière contre Santosha ou La Piste : laquelle est la plus grosse, et de combien. C'est là que SWAN et WW3 se contredisent. 10 jours de houles différentes suffisent pour un premier avis.

Si WW3 échoue à l'étape 1, on garde l'appli telle quelle.

## 13. Ce que je n'ai pas pu ouvrir ou vérifier

- Surfline (refus 403), le site RESOURCECODE et la bibliothèque WW3 d'Ifremer (503), l'article du CDIP chez Taylor & Francis (403), l'article de Caldwell, les notices de qualité de Copernicus (page sans contenu lisible), l'article complet d'O'Reilly 2016.
- Archive Shom : sept jours récupérés (section 7). Fichiers Ifremer : non essayés.
- L'API de Météo-France (avec clé) : page vide sans navigateur. Les fichiers libres suffisent.

## 14. Sources (consultées le 31 décembre 2026)

- Shom, *Modèles d'état de mer, descriptif de contenu*, octobre 2025 : https://services.data.shom.fr/static/specifications/Descriptif_Contenu_oceano_vagues.pdf
- Météo-France, *Descriptif du modèle WW3* et *Description des paquets*, février 2024, et fichiers du jour : https://www.data.gouv.fr/datasets/donnees-de-modele-de-vagues-haute-resolution-ww3-warp-resolution-0-1deg (Atlantique), https://www.data.gouv.fr/datasets/donnees-de-modele-de-vagues-haute-resolution-ww3-marp-resolution-0-1deg (Méditerranée). Le titre dit « 0.1° », mais le fichier contient la grille fine.
- Météo-France, documentation des modèles : https://confluence-meteofrance.atlassian.net/wiki/spaces/OpenDataMeteoFrance/pages/621019138/
- Ifremer MARC, perturbations, 20 octobre 2026 : https://marc.ifremer.fr/actualites/perturbations_et_absence_de_produits ; mentions légales : https://marc.ifremer.fr/presentation/mentions_legales ; validation, 17 mai 2010 : https://marc.ifremer.fr/comment_ca_marche/modeles_de_vagues/validation/facade_atlantique
- Ifremer Sextant, fiche WW3 Loire 200 m : https://sextant.ifremer.fr/geonetwork/srv/api/records/1b894685-c1b2-4964-af74-1f429ee87040
- RESOURCECODE, fiche et licence : https://sextant.ifremer.fr/geonetwork/srv/api/records/d089a801-c853-49bd-9064-dde5808ff8d8 ; article, 2021 : https://archimer.ifremer.fr/doc/00736/84812/ ; manuel : https://archimer.ifremer.fr/doc/00751/86306/
- HOMERE, 2017 : https://archimer.ifremer.fr/doc/00415/52606/ ; remplacement par RESOURCECODE, 26 septembre 2022 : https://marc.ifremer.fr/produits/rejeu_d_etats_de_mer
- Copernicus Marine IBI, fiche du 24 novembre 2026 : https://data.marine.copernicus.eu/product/IBI_ANALYSISFORECAST_WAV_005_005/description
- Open-Meteo, vagues : https://open-meteo.com/en/docs/marine-weather-api
- IPMA : https://www.ipma.pt/pt/enciclopedia/maritima/index.html?page=modelos.xml&print=true ; SAPO, convention de 2018 **[résumé]** : https://www.boe.es/diario_boe/txt.php?id=BOE-A-2018-8061
- Shom HOMONIM, 2015 : https://diffusion.shom.fr/donnees/bathymerie/mnt-facade-atl-homonim.html ; Litto3D, spécification 2025 : https://services.data.shom.fr/static/specifications/DC%20LITTO3D%202025.pdf ; EMODnet : https://emodnet.ec.europa.eu/en/bathymetry
- CANDHIS : https://candhis.cerema.fr/_public_/cartes.php ; API, octobre 2024 : https://candhis.cerema.fr/doc/04_Candhis_API_v1_Utilisateur.pdf
- Prévihoule : https://previhoule.fr/a-propos/ ; Yadusurf : https://www.yadusurf.com/Papers/Comment-Ca-Marche ; Surfline **[résumé]** : https://www.surfline.com/lp/whatsnew/features/lotus-swell-model
- *Wave Energy Assessment in the South Aquitaine Nearshore Zone from a 44-Year Hindcast*, 2020 : https://www.mdpi.com/2077-1312/8/3/199
- Breivik et al., 2009 : https://arxiv.org/abs/1206.3055
- CDIP, système MOP : https://cdip.ucsd.edu/documents/index/product_docs/mops/mop_intro.html
- Caldwell et Aucan, 2007 **[résumé]** : https://escholarship.org/uc/item/61t4k7z7

**Méthode de nos essais** : fichiers WW3 des 17 au 31 décembre ; bouées lues sur le site Candhis et dans la branche `data` ; point de calcul valide le plus proche de la bouée, à 2 km au plus ; Open-Meteo sur les mêmes heures. Comparaison à SWAN : point au large à 44,0° N, 2,6° O, points côtiers retenus seulement s'ils gardent au moins 3,5 m de houle pendant la tempête (donc assez profonds). Scripts d'essai non gardés dans le dépôt.
