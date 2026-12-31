# Quels modèles de houle servent ? (premier classement, 31 décembre 2026)

Demande : ne pas afficher cinq modèles si quatre sont faux. Script : `scripts/houle/modeles/classement.py`.

## Méthode, et ses limites
- Hauteur prévue contre hauteur mesurée, 13 octobre au 29 décembre, 5 304 heures sur **3 bouées** (Cap Ferret, Saint-Jean-de-Luz, Pierres Noires).
- Une seule saison (automne, début d'hiver). La hauteur seulement, pas la période ni la direction. La bouée mesure H1/3, les modèles donnent Hm0, un peu plus grand.

## Erreur moyenne en mètres (quadratique, plus petit = mieux)
| Prévision | MF-WAM | ECMWF | GFS | DWD-EWAM | DWD-GWAM | Mélange de l'appli | Meilleur mélange |
|---|---|---|---|---|---|---|---|
| le jour même | 0,38 | 0,38 | **0,35** | 0,39 | 0,51 | 0,37 | 0,30 (ECMWF + GFS) |
| 1 jour avant | 0,39 | 0,41 | **0,35** | 0,40 | 0,51 | 0,39 | 0,31 (MF-WAM + GFS) |
| 3 jours avant | 0,43 | 0,45 | **0,41** | non fourni | 0,52 | 0,39 | 0,36 (MF-WAM + GFS) |
| 5 jours avant | **0,47** | 0,57 | 0,55 | non fourni | 0,59 | 0,46 | 0,42 (MF-WAM + GFS + GWAM) |

## Une fois retirée l'erreur constante (chaque modèle suit-il les montées et les baisses ?)
| Prévision | MF-WAM | ECMWF | GFS | DWD-EWAM | DWD-GWAM |
|---|---|---|---|---|---|
| le jour même | **0,29** | 0,29 | 0,34 | 0,36 | 0,36 |
| 1 jour avant | **0,30** | 0,33 | 0,34 | 0,38 | 0,38 |
| 5 jours avant | **0,42** | 0,53 | 0,54 | non fourni | 0,56 |

## Ce qu'on peut dire
- **DWD-GWAM** : le moins bon presque partout. Inutile.
- **DWD-EWAM** : n'apporte à peu près rien aux trois autres.
- **MF-WAM** : suit le mieux les variations.
- **GFS** : bon score surtout parce qu'il ne voit pas trop haut (les autres +0,2 m) ; utile pour corriger les autres.
- **MF-WAM + GFS** battrait le mélange actuel de l'appli d'environ 10 à 20 % jusqu'à 4 jours.
- D'une bouée à l'autre le premier change : il faut plus de bouées avant de trancher.

Rien n'est changé dans l'appli : retirer un modèle de la fenêtre « Modèles » ou changer les poids demande l'accord du propriétaire.

## Pour trancher (en place sur `main` depuis le 31 décembre)
À chaque relevé (quatre par jour) : la mesure de 21 bouées, les cinq modèles à leur emplacement, WW3 côtier sur ces bouées (3 jours de prévision) et, une fois par jour, IBI (Copernicus, 3 km). Refaire le classement fin janvier puis au printemps.
