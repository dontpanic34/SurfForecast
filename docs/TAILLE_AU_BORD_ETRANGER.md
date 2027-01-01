# La taille au bord hors de France

1er janvier 2027. Demande du propriétaire : « Sur la vue ou surfer je veux que la houle au bord pas celle au large ». Les spots étrangers gardaient la houle du large, faute de part calculée.

## Résultat : 1 spot sur 139

**Somo** (Cantabrie) a maintenant sa taille au bord. Les 138 autres gardent « large ». Rien n'est estimé à leur place.

| | Spots | Pourquoi |
|---|---|---|
| Calculé et retenu | 1 | Somo |
| Dans la zone du modèle, refusés | 9 | Hondarribia, San Sebastián, Zarautz, Mundaka, Sopelana, Laredo, Berria, Santander, Oyambre |
| Hors de toute source utilisable | 129 | le reste de l'Espagne (54), le Portugal (47), le Maroc (28) |

## Méthode

La même qu'en France (`docs/TAILLE_AU_BORD.md`, branche des documents) : houle du WW3 côtier de Météo-France et du Shom à 12 m de fond, divisée par la moyenne MF-WAM et ECMWF, 354 heures du 17 décembre au 1er janvier. Cette grille va jusqu'à Oyambre, mais elle est conçue pour la France : en Espagne ses points sont espacés de 1 à 3 km, contre 0,8 km en médiane devant les spots français.

Conditions pour garder un spot : maille de 1,6 km au plus (la pire des 265 spots français retenus), fond lu de 9 à 15 m, part stable d'une semaine à l'autre, et moins de 25 % d'écart avec un second modèle, le WW3 d'Ifremer (MARC), sur un automne que le calcul n'a jamais vu (15 septembre au 9 décembre 2026, un peu plus de 300 relevés). Le contrôle Ifremer a été fait pour les trois spots qui lisent vraiment 12 m de fond avec des points valides, et qui ne changent pas du simple au triple quand on décale le point.

| Spot | Maille | Fond lu | Écart avec Ifremer : part / houle du large | |
|---|---|---|---|---|
| Somo | 0,8 km | 12 m | 17 % / 44 % | retenu |
| Laredo | 1,5 km | 12 m | 39 % / 98 % | les deux modèles se contredisent |
| Berria | 2,3 km | 12 m | 40 % / 34 % | pire que la houle du large |
| Mundaka | 2,4 km | 12 m | - | la part va de 0,18 à 0,65 selon le point |
| Oyambre | 1,7 km | 18 m | - | pas le fond devant la plage |
| Santander | 1,9 km | 25 m | - | pas le fond devant la plage |
| Hondarribia | 1,1 km | 29 m | - | voir « Positions » |
| Zarautz | 3,3 km | 31 m | - | pas le fond devant la plage |
| Sopelana | 3,0 km | 34 m | - | pas le fond devant la plage |
| San Sebastián | 2,5 km | 38 m | - | pas le fond devant la plage |

Témoins français, même contrôle : Anglet 13 %, Hendaye 18 %.

**Précision attendue à Somo** : 17 % d'écart entre les deux modèles sur la houle devant la plage ; avec l'incertitude sur la casse, compter ± 20 à 25 % sur la taille, un peu moins bon qu'en France. Aucune observation sur place. Les directions du nord (plus de 330°) n'étaient pas dans les deux semaines du calcul : 23 % d'écart sur 42 relevés.

## Positions et orientations (ESA WorldCover 2021, 10 m)

Vérifiées pour les 10 spots de la zone seulement.
- **Somo** regarde vers 350°, pas 20° (342 à 350° mesurés entre 150 m et 1,2 km) : corrigé dans l'appli. Le vent offshore et la note de Somo changent donc un peu.
- **Hondarribia** : le point est à l'entrée du port, la plage est dans l'estuaire, à environ 600 m au sud-ouest, à l'abri de la houle. Pas corrigé.
- Santander : 46° mesurés, 30° dans l'appli. Laredo : 26°, 10° dans l'appli. Pas corrigés (écart de 16°).

## Ce qui a été cherché pour les 129 autres

- **RESOURCECODE (Ifremer)** : la bonne source pour le nord de l'Espagne, la Galice, le Portugal et Cadix (jusqu'à 36° N). Fermée ce jour (erreur 503, accès par formulaire). Licence CC BY-SA : les parts tirées de là devraient être partagées aux mêmes conditions.
- Ifremer MARC : même couverture que Météo-France (jusqu'à Oyambre), et Méditerranée française.
- Puertos del Estado (Espagne) : réutilisation interdite sans autorisation écrite.
- Copernicus IBI : maille de 3 km, ne sépare pas les plages ; compte nécessaire.
- Calcul maison (SWAN) : arrêté par décision du propriétaire, et la carte des fonds EMODnet n'est pas accessible d'ici.
- Méditerranée : même en France, aucun spot n'y a une part sûre.
- Maroc, Canaries, Madère, Açores : rien trouvé.

## Refaire le calcul

`python3 scripts/houle/taille_bord_etranger/etranger.py shared/src/commonMain/kotlin/com/surfcast/surfforecast/ShoreSizeDataAbroad.kt` (les relevés de Météo-France sont dans `releves.json.gz`, car le serveur efface ses fichiers au bout de deux semaines). Ceux d'Ifremer sont lus en direct et ne sont pas gardés ici : ses fichiers disent « No restrictions », son site dit « utilisation personnelle ».
