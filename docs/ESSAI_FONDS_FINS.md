# Essai : houle très fine près du bord, avec les vrais fonds et les digues

Essai demandé le 31 décembre 2026. **Aucun code dans l'appli, aucun APK.** Décision du propriétaire attendue à la fin.

## 1. Contrôles, écrits avant le premier calcul

**Où on mesure.** Pour chaque spot, on part du large vers la plage dans l'axe du spot :
- *taille au bord* : la plus grande hauteur (Hs) rencontrée entre 10 m de fond et la plage, moyennée sur 200 m de plage. C'est la mesure principale : c'est là que la vague casse ;
- *coefficient à 6 m* : la hauteur à 6 m de fond (niveau moyen), en venant du large, divisée par la houle du large. Sert à comparer avec nos coefficients actuels.

**Houles essayées** : 270° (ouest) et 292,5° (ouest-nord-ouest) ; 1, 2 et 3 m ; 9, 13 et 16 s ; marée basse, moyenne et haute de vive-eau. Soit 54 cas par zone.

| N° | Contrôle | Réussi si |
|---|---|---|
| 1 | La Gravière plus grosse que La Piste | dans les 54 cas, sur la taille au bord |
| 2 | La Gravière plus grosse que tous les autres spots de la zone 1 | dans les 54 cas ; sinon on donne le nombre de cas par spot |
| 3 | La Sud, à l'entrée du port, nettement plus petite que La Gravière | au moins 25 % de moins en moyenne |
| 4 | La Sud freinée par le port lui-même | au moins 10 % de moins avec les digues que sans |
| 5 | Bouées (Saint-Jean-de-Luz 20 m, Anglet 50 m) | erreur quadratique de 15 % ou moins de la houle mesurée, si la comparaison est honnête |
| 6 | Accord avec nos coefficients actuels sur les plages ouvertes (Les Casernes, Le Penon, Labenne) | écart de 15 % ou moins |
| 7 | Solidité du calcul | moins de 5 % d'écart entre deux finesses de grille devant les spots |

Aucun réglage du modèle n'est changé après avoir vu ces résultats. Un contrôle raté est écrit comme raté.

## 2. En bref

- **La Sud** : position confirmée par le propriétaire en cours d'essai, à côté de la digue du port (43,65847 / -1,44353). Elle remplace le point de l'appli (43,66032) dans tous les chiffres ; les seuils des contrôles n'ont pas changé. Rien n'est déplacé dans l'appli. Sur la photo IGN, ce point tombe à environ 350 m au nord de la digue nord : les points « entrée du port » et « contre la digue nord » sont gardés à côté, et les conclusions sont les mêmes aux trois endroits.
- **Calcul fait pour les trois zones**, 54 houles chacune. Aucun réglage après coup.
- **Contrôle principal raté** : La Gravière n'est plus grosse que La Piste que dans **18 cas sur 54** (jamais par houle d'ouest). Les plages de Seignosse sortent presque toujours plus grosses qu'elle (environ 20 à 25 %).
- **La Sud** : le calcul la met bien nettement sous La Gravière (35 % de moins), mais **à cause du gouffre**, pas du port. Retirer les digues ne change rien devant la plage.
- **Digues** : elles ne freinent la houle que dans le chenal et à quelques dizaines de mètres. Deux modèles différents le disent.
- **Étendre à d'autres ports : non, pas maintenant** (section 8).

## 3. Les données, et ce que Litto3D couvre vraiment

- **Près du bord** : Litto3D Nouvelle-Aquitaine 2020-2022 (« Shom - IGN, 2025, https://doi.org/10.17183/LITTO3D_NAQ_2020_2022 », licence ouverte), grilles à 1 m, moyennées à 10 m.
- **Au large** : Shom, MNT HOMONIM façade Atlantique à 100 m (référence niveau moyen, licence ouverte).
- **Digues, jetées, épis** : relevés à la main sur la photo aérienne IGN (BD ORTHO), `scripts/houle_fine/ouvrages.json`.
- **Niveaux** : Litto3D est en IGN69, HOMONIM au niveau moyen. Niveau moyen au-dessus d'IGN69, d'après les références altimétriques maritimes du Shom : Capbreton 0,32 m, Boucau 0,39 m, Hendaye 0,30 m.
- **Raccord** : écart médian entre les deux cartes de 0,2 m entre 15 et 30 m de fond. Il grandit près du bord (1,4 m entre 1 et 5 m), là où la carte à 100 m lisse les barres. L'écart est prolongé vers le large et s'éteint sur 400 m.

Couverture de Litto3D devant les spots :

| Fond | Couverture |
|---|---|
| 0 à 5 m | 94 à 100 % presque partout ; trous devant Les Estagnots (71 %), Les Bourdaines (73 %), Les Culs Nus (83 %), La Barre (86 %) |
| 5 à 10 m | 95 à 100 % presque partout ; **trous devant Les Estagnots (48 %), Les Culs Nus (69 %), La Barre (17 %)** |
| 10 à 20 m | 66 à 100 % sur les Landes ; faible à Anglet (0 % aux Cavaliers et aux Dunes, 20 à 40 % ensuite) et à La Sud (60 %) |
| Gouffre | pas couvert au-delà de 20 à 30 m : il vient de la carte à 100 m |
| Port de Capbreton | digues et chenal d'entrée couverts |
| Hendaye | côté français seulement ; côté espagnol en carte à 100 m |

Les bancs de sable sont ceux du jour du relevé (2020 à 2022).

## 4. Le calcul

- SWAN 41.51 (TU Delft, GPL), quatre grilles emboîtées : golfe 1 km, côte 100 m, zone 40 m, ports et ouvrages 10 m (Capbreton) et 15 à 20 m (Anglet, Hendaye). Mêmes réglages physiques que `scripts/houle/` (branche `main`).
- Houles : 292,5° et 270°, 1, 2 et 3 m, 9, 13 et 16 s ; marées -1,8 / 0 / +1,9 m par rapport au niveau moyen.
- **Les calculs fins (10 à 20 m) ne sont faits que pour les houles de 2 m** (18 cas) ; le reste vient de la grille à 40 m. « Sans les digues » : zone 1 seulement.
- Machine : 4 cœurs, 16 Go, environ 5 h de calcul.

### Ce que le modèle fait mal derrière une digue

- SWAN ne suit pas les vagues une à une : **la diffraction (la houle qui contourne le bout d'une digue) n'y est pas**. Son option de diffraction n'a pas convergé à 10 m (49 passes, 15 min pour un cas) ; elle n'est pas utilisée.
- Contrôle avec un second modèle écrit pour l'essai, qui calcule la diffraction (équation de pente douce, `pente_douce.py`), en rapport « avec digues / sans digues », houle de 13 s :

| Endroit | SWAN | Pente douce |
|---|---|---|
| 50 m devant l'entrée | 1,00 | 1,00 |
| Chenal, juste entre les digues | 0,71 | 0,80 |
| Chenal, 150 m dedans | 0,25 | 0,86 |
| Plage au nord, contre la digue | 0,98 | 0,98 |
| Plage de l'Estacade, contre la digue | 0,96 | 0,88 |
| Plage de l'Estacade, 100 à 200 m | 1,00 | 1,00 |

- Sur les plages les deux s'accordent. **Dans le chenal, SWAN donne beaucoup trop peu.**
- Absents : les courants (sortie du Boucarot et de l'Adour, courants de marée), le déplacement du sable, la forme de la vague. Le sable déposé ou creusé à cause des ouvrages n'est présent que tel que relevé.

## 5. Les contrôles

| N° | Contrôle | Résultat |
|---|---|---|
| 1 | La Gravière > La Piste, 54 cas | **Raté** : 18 cas sur 54. Ouest-nord-ouest 18 sur 27, ouest 0 sur 27 ; à 9 s jamais |
| 2 | La Gravière > tous les spots de la zone 1 | **Raté** : dépassée presque toujours par Les Casernes, Le Penon, Les Bourdaines, Les Estagnots, La Pointe (49 à 54 cas) ; dépasse La Centrale, La Sud, Notre Dame, L'Estacade dans les 54 cas |
| 3 | La Sud au moins 25 % sous La Gravière | **Réussi** : 35 % de moins en moyenne (de 14 à 59 % selon la houle) |
| 4 | La Sud freinée d'au moins 10 % par les digues | **Raté** : 0 % |
| 5 | Bouées, erreur ≤ 15 % | **Réussi, mais faible preuve** : 8 % |
| 6 | Plages ouvertes proches des coefficients actuels (≤ 15 %) | **Réussi en moyenne** : +5 à +10 % ; un écart de +16 % au Penon par ouest |
| 7 | Deux finesses de grille (< 5 % d'écart) | **Réussi en médiane zones 1 et 2** (1 à 3 %), **raté à Hendaye** (6 %) et à quelques spots : La Barre 12 %, Les Deux Jumeaux 12 % |

**Bouées** : comparaison du rapport Saint-Jean-de-Luz / Anglet (CANDHIS, Cerema, licence Etalab 2.0), 97 mesures du 27 au 29 décembre 2026. Erreur quadratique 0,21 m sur 2,49 m de moyenne ; en recopiant simplement Anglet, 0,27 m (11 %). Un seul épisode de houle de nord-ouest de 2 à 3 m : cela ne dit rien des plages.

**Le port et le gouffre** (2 m, 13 s, ouest-nord-ouest, mi-marée), hauteur au bord :

| Spot | Réalité | Sans les digues | Gouffre comblé (au-delà de 8 m de fond) |
|---|---|---|---|
| La Gravière | 2,12 m | 2,18 m (grille fine : inchangé) | 2,23 m |
| La Centrale | 0,79 m | inchangé | 2,05 m |
| La Sud | 1,21 m (1,26 en grille fine) | inchangé | 2,15 m |
| La Sud, entrée du port | 1,06 m | inchangé (4 % d'écart au plus selon la houle) | 2,44 m |
| Le Prévent | 1,49 m | inchangé | 2,02 m |
| La Piste | 1,88 m | inchangé | 2,03 m |

Dans le modèle, le gouffre ne grossit pas La Gravière.

**Pourquoi La Gravière sort petite** : hypothèse non vérifiée. On mesure la plus grande hauteur avant la plage ; une barre plus au large fait gonfler la houle plus tôt et donne un chiffre élevé, alors que La Gravière tient sa réputation d'une vague qui casse fort tout près du bord. Le critère n'a pas été changé après coup.

## 6. Spot par spot

« Taille au bord » : plus grande hauteur entre 10 m de fond et la plage, divisée par la houle du large, moyenne des 27 cas de chaque direction. « À 6 m » : mi-marée, moyenne des périodes et tailles. WW3 : chiffres repris de `HOULE_AU_BORD_RECHERCHE.md` (2 à 3 m, 11 s et plus, 283 à 313°), à d'autres points et profondeurs : à ne lire que comme ordre de grandeur. Détail de tous les cas : `docs/maquettes/fonds/fins/mesures.json`.

### Zone 1 : Hossegor · Capbreton

| Spot | Taille au bord (ONO / O) | À 6 m, fin (ONO / O) | À 6 m, nos coefficients actuels | WW3 Météo-France (ONO) |
|---|---|---|---|---|
| Les Casernes | 1,16 / 1,06 | 1,06 / 0,98 | 1,05 / 0,90 | - |
| Le Penon | 1,19 / 1,11 | 1,10 / 1,02 | 1,05 / 0,88 | - |
| Les Bourdaines | 1,16 / 1,10 | 1,06 / 1,00 | 1,06 / 0,91 | 0,98 |
| Les Estagnots | 1,19 / 1,12 | 1,11 / 1,05 | 1,04 / 0,92 | - |
| Les Culs Nus | 1,16 / 1,03 | 1,07 / 0,95 | 1,07 / 0,90 | - |
| La Gravière | 1,03 / 0,85 | 0,94 / 0,75 | 0,96 / 0,71 | 0,73 |
| La Centrale | 0,46 / 0,42 | 0,43 / 0,40 | 0,43 / 0,33 | 0,60 |
| La Sud | 0,64 / 0,58 | 0,56 / 0,51 | 0,50 / 0,37 | - |
| La Sud, entrée du port (entre les digues) | 0,55 / 0,53 | 0,52 / 0,49 | 0,50 / 0,37 | - |
| La Sud, plage contre la digue nord | 0,66 / 0,59 | 0,55 / 0,50 | 0,50 / 0,37 | - |
| Notre Dame | 0,65 / 0,58 | 0,55 / 0,50 | 0,50 / 0,37 | - |
| L'Estacade | 0,57 / 0,54 | 0,52 / 0,49 | 0,46 / 0,37 | - |
| Le Prévent | 0,77 / 0,98 | 0,66 / 0,87 | 0,63 / 0,61 | 0,62 |
| Santosha | 0,89 / 1,03 | 0,85 / 0,99 | 0,63 / 0,61 | 0,62 |
| La Piste | 0,97 / 1,02 | 0,88 / 0,93 | 0,79 / 0,73 | 0,62 |
| Les Océanides | 1,00 / 1,01 | 0,93 / 0,94 | 0,83 / 0,76 | 0,62 |
| La Pointe | 1,13 / 1,10 | 1,01 / 0,97 | 0,94 / 0,81 | - |
| Labenne Océan | 1,10 / 1,01 | 1,02 / 0,91 | 1,00 / 0,83 | - |

### Zone 2 : Anglet à Biarritz

| Spot | Taille au bord (ONO / O) | À 6 m, fin (ONO / O) | À 6 m, nos coefficients actuels | WW3 Météo-France (ONO) |
|---|---|---|---|---|
| La Barre | 0,99 / 0,99 | 0,78 / 0,73 | 1,05 / 0,89 | - |
| Les Cavaliers | 1,17 / 0,97 | 1,04 / 0,89 | 1,02 / 0,79 | 0,80 |
| Les Dunes | 1,19 / 1,01 | 1,10 / 0,91 | 1,02 / 0,77 | - |
| L'Océan | 1,10 / 0,95 | 1,02 / 0,88 | 1,02 / 0,77 | - |
| La Madrague | 1,02 / 0,94 | 0,91 / 0,82 | 0,95 / 0,75 | - |
| Les Corsaires | 1,07 / 0,95 | 0,97 / 0,85 | 0,98 / 0,78 | - |
| Marinella | 1,08 / 0,87 | 0,99 / 0,79 | 0,88 / 0,65 | - |
| Les Sables d'Or | 1,01 / 0,84 | 0,93 / 0,75 | 0,88 / 0,65 | - |
| Le Club | 1,03 / 0,92 | 0,94 / 0,84 | 0,92 / 0,74 | - |
| La Petite Chambre d'Amour | 1,04 / 0,95 | 0,97 / 0,88 | 0,92 / 0,74 | - |
| Miramar | 0,98 / 0,83 | 0,94 / 0,78 | 0,89 / 0,67 | - |
| La Grande Plage | 0,96 / 0,84 | 0,90 / 0,79 | 0,87 / 0,67 | - |
| La Côte des Basques | 1,06 / 1,00 | 1,02 / 0,95 | 0,91 / 0,70 | - |
| Marbella | 1,13 / 0,95 | 1,05 / 0,88 | 0,96 / 0,72 | - |
| Milady | 1,06 / 0,90 | 1,01 / 0,87 | 0,96 / 0,72 | - |
| Ilbarritz | 1,06 / 0,92 | 1,00 / 0,86 | 0,97 / 0,74 | - |

### Zone 3 : Hendaye

| Spot | Taille au bord (ONO / O) | À 6 m, fin (ONO / O) | À 6 m, nos coefficients actuels | WW3 Météo-France (ONO) |
|---|---|---|---|---|
| Hendaye | 0,45 / 0,35 | 0,38 / 0,28 | 0,41 / 0,25 | 0,65 |
| Les Deux Jumeaux | 0,57 / 0,34 | 0,46 / 0,26 | 0,39 / 0,23 | - |

Ce qui ressort :
- **Période** : La Sud passe de 0,81 (9 s) à 0,44 (16 s) : plus la houle est longue, plus le gouffre la dévie. La Gravière baisse aussi à 16 s.
- **Marée** : moins de 10 % d'effet presque partout. Le modèle ne rend donc pas ce que la marée change à la façon dont la vague casse.
- **Fin contre actuel** : même ordre des spots dans les Landes ; Santosha (0,85 contre 0,63) et La Côte des Basques par ouest (0,95 contre 0,70) montent nettement. Rien ne dit encore lequel a raison.

## 7. Cartes

`docs/maquettes/fonds/fins/` : `zone1_port.png`, `zone1_gouffre.png`, `zone2.png`, `zone3.png` (houle ouest-nord-ouest de 2 m, 13 s, mi-marée).

## 8. Faut-il étendre aux autres spots près d'un port ?

**Non, pas maintenant.**
- Les digues seules ne changent rien à plus de quelques dizaines de mètres : une grille de 10 m autour d'un port n'apporte pas de coefficient différent aux spots voisins.
- La carte fine change certains chiffres, mais aucune mesure ne montre qu'elle a raison, et le seul contrôle de terrain net (La Gravière) échoue.
- Avant d'aller plus loin : comparer sur place La Gravière, La Piste et Santosha sur quelques jours (étape 3 de la recherche). Si la carte fine colle mieux que l'actuelle à Santosha, elle vaudra pour les côtes rocheuses, où Litto3D ne se périme pas.

## 9. Ce qui manque

- Calculs fins pour 1 et 3 m ; « sans digues » à Anglet et Hendaye.
- Houles de sud-ouest et de nord-ouest.
- Courants et débit des rivières.
- Aucune mesure sur les plages.

## 10. Refaire

`scripts/houle_fine/` : `litto3d.py` (télécharge les grilles utiles), `mosaique.py`, `fonds.py` (raccord), `ortho.py` (photos IGN), `lancer.sh` (SWAN), `analyse.py`, `bilan.py`, `ombre.py`, `pente_douce.py`, `sans_gouffre.py`, `compare_bouees.py`, `cartes.py`, `carte_gouffre.py`. Les données lourdes ne sont pas dans le dépôt.
