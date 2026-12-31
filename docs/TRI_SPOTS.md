# Tri des 403 spots de France : proposition chiffrée

31 décembre 2026. **Analyse seulement : aucun spot retiré, aucun code dans l'appli. En attente de la décision du propriétaire.**

Question posée : combien de spots ont une prévision vraiment différente de celle du voisin ? « À regrouper » veut dire « même prévision », pas « même vague » : un récif et une plage voisine peuvent recevoir la même houle et n'avoir rien à voir (Belharra, Parlementia, Lafitenia, Cenitz).

## Résultat

Avec le seuil retenu : **403 spots, 288 à garder** (houle, orientation, et abri d'une digue), donc 115 spots à regrouper. Sur la houle seule : 250.

| Région | Spots aujourd'hui | dont avant le 31 décembre | Houle différente | **À garder (houle, orientation ou digue)** | Seuil serré | Seuil large |
|---|---|---|---|---|---|---|
| Gironde | 25 | 14 | 11 | **12** | 22 | 10 |
| Landes | 39 | 9 | 19 | **24** | 34 | 16 |
| Pays Basque | 35 | 8 | 5 | **10** | 17 | 7 |
| Charente-Maritime | 27 | 0 | 17 | **19** | 23 | 12 |
| Vendée | 28 | 5 | 14 | **17** | 25 | 9 |
| Loire-Atlantique | 10 | 0 | 7 | **8** | 10 | 7 |
| Morbihan | 23 | 2 | 13 | **15** | 21 | 11 |
| Finistère Sud | 36 | 2 | 23 | **27** | 35 | 21 |
| Finistère Nord | 22 | 1 | 19 | **20** | 22 | 16 |
| Côtes-d'Armor | 18 | 0 | 14 | **16** | 18 | 12 |
| Ille-et-Vilaine | 7 | 0 | 2 | **4** | 7 | 1 |
| Manche | 17 | 0 | 10 | **12** | 17 | 10 |
| Normandie | 23 | 0 | 16 | **20** | 22 | 18 |
| Hauts-de-France | 13 | 0 | 9 | **9** | 13 | 7 |
| Languedoc-Roussillon | 13 | 0 | 9 | **11** | 13 | 10 |
| Provence | 11 | 0 | 8 | **10** | 11 | 7 |
| Côte d'Azur | 26 | 0 | 25 | **25** | 26 | 25 |
| Corse | 30 | 0 | 29 | **29** | 30 | 28 |
| **Total** | 403 | 41 | 250 | **288** | 366 | 227 |

- **Le total dépend beaucoup du seuil : de 227 à 366.** Il faut le lire comme un ordre de grandeur. Il bouge peu avec le reste : 283 sur la moitié la plus calme des heures, 288 sur la plus agitée ; 300 si on ne regroupe qu'à 5 km au lieu de 10.
- 30 spots gardés sont sous le seuil avec un voisin gardé : soit une digue interdit de juger, soit la houle change petit à petit le long de la côte et il faut bien couper quelque part (exemple : Seignosse et Les Estagnots).
- 27 spots sont gardés seulement parce qu'aucun voisin n'est à moins de 10 km. 4 autres n'ont pas pu être jugés (Barbâtre, Préfailles, Gohaud, L'Ermitage).
- 12 regroupements sur 115 sont « limites » : Vensac, Arnaoutchot (Arna), Soustons Plage, Les Demoiselles, Parée Préneau, La Guérite, Kermabec, Tronoën, Les Sables Blancs, Sausset, Brutal Beach, Bodri.

## Méthode

1. **Houle** : modèle WW3 côtier de Météo-France et du Shom (Licence Ouverte 2.0), 59 calculs du 17 au 31 décembre 2026, 6 heures d'analyse de chacun : 354 heures à la suite, sans trou.
2. **Même fond pour tous** : la houle est lue droit devant la plage, là où il y a 12 m d'eau aux plus basses mers, interpolée entre les points du modèle. 31 spots : 12 m trouvés de biais. 22 : 8 m. 9 : 4 m. 3 : rien (deux spots se comparent toujours au même fond). Fonds lus sur la carte publique du Shom (HOMONIM, 100 m), contrôlés à quelques mètres près aux bouées.
3. **Écart entre deux spots** : écart type sur toutes les heures, pour la hauteur (en %), la période moyenne et la direction. Différents si l'un des trois dépasse le seuil. Mers de moins de 0,5 m ignorées (0,3 m en Méditerranée).
4. **Regroupement** : même région, 10 km au plus, sans sauter par-dessus un spot gardé dont la houle est différente. On garde d'abord les spots d'avant le 31 décembre, puis les plus connus. **La liste des « plus connus » est notre jugement** (`CONNUS` dans `5_tri.py`), à corriger.
5. **Spots à côté d'une digue** : jamais regroupés sur la houle calculée (voir plus bas).
6. Le vent prévu n'est pas comparé, à sa demande.

### Seuils, fixés avant de comparer les spots
L'erreur du modèle à 18 bouées, biais retiré (médiane) : 13 % en hauteur, 0,57 s en période, 7° en direction (12 à 14° aux deux bouées du large suivies deux semaines). En dessous, l'écart entre deux spots est plus petit que l'erreur du modèle.

| Seuil | Hauteur | Période | Direction | Orientation de la plage |
|---|---|---|---|---|
| Serré (la moitié) | 6 % | 0,3 s | 5° | 15° |
| **Retenu** | **12 %** | **0,6 s** | **10°** | **25°** |
| Large (le double) | 24 % | 1,2 s | 20° | 45° |

- Orientation : nos mesures sont justes à 20° près dans 102 cas sur 111 (`SPOTS_AJOUTES.md`), d'où 25°.
- Limite : 15 bouées sur 18 n'ont que deux jours de mesures. Et deux points voisins partagent en partie la même erreur : un écart plus petit que le seuil peut donc être vrai.

### Contrôle du choix du point
- Première version (point du modèle choisi près de 12 m de fond, sans interpoler) : **rejetée**. Devant une même plage, un autre point dépassait déjà le seuil de hauteur dans environ 40 % des cas, parce qu'il n'était pas au même fond (Montalivet : 2,48 m à 10 m de fond, 2,85 m à 14 m). Les seuils n'ont pas été retouchés.
- Version retenue : on déplace le point de 300 m de chaque côté, au même fond. Fausse différence dans **12 % des spots** : 3 % dans les Landes et au Pays basque, 8 % en Gironde, mais 27 % dans le Finistère Nord, 31 % sur la Côte d'Azur, 45 % en Provence, 53 % en Corse. Là, 300 m suffisent à changer la houle : le tri y est peu sûr.
- Chaque paire est jugée sur la médiane de 11 combinaisons de points. « Limite » : 30 à 70 % des combinaisons dépassent le seuil.

## Orientation : quand elle change, la houle change-t-elle ?

Oui nettement quand l'orientation change beaucoup, peu quand elle change peu. Voisins à 5 km au plus, France :

| Écart d'orientation | Paires | Écart de hauteur | Écart de période | Écart de direction | Houle différente |
|---|---|---|---|---|---|
| 0 à 5° | 237 | 6 % | 0,3 s | 3° | 31 % |
| 10 à 20° | 235 | 7 % | 0,4 s | 6° | 36 % |
| 25 à 40° | 73 | 8 % | 0,4 s | 7° | 37 % |
| 45 à 85° | 41 | 14 % | 0,5 s | 9° | 61 % |
| 90° et plus | 13 | 59 % | 1,3 s | 64° | 92 % |

La direction suit l'orientation à chaque palier ; la hauteur ne change vraiment qu'à partir de 45°. Même à orientation égale, 3 voisins sur 10 ont une houle différente : les fonds jouent aussi (Capbreton).

## Hossegor · Capbreton, du nord au sud

Taille de la houle, La Gravière = 1. Médiane des 354 heures. WW3 : 12 m de fond. SWAN : nos coefficients (`PeakCoefficientsData.kt`), 6 m de fond, avec la houle du large de WW3.

| Spot | WW3 | en déplaçant le point de 300 m | SWAN | Heures où La Gravière est plus grosse (WW3 / SWAN) | Proposition |
|---|---|---|---|---|---|
| Les Casernes | 1,23 | 1,22 à 1,24 | 1,00 | 4 % / 49 % | à garder |
| Les Estagnots | 1,22 | 1,19 à 1,23 | 0,98 | 0 % / 57 % | à garder |
| **La Gravière** | **1,00** | 0,94 à 1,05 | **1,00** | - | à garder |
| La Centrale | 0,82 | 0,81 à 0,90 | 0,40 | 99 % / 100 % | à garder |
| La Sud | 0,82 | 0,76 à 0,84 | 0,40 | 99 % / 100 % | abrité, à garder à part |
| L'Estacade | 0,71 | 0,70 à 0,76 | 0,41 | 100 % / 100 % | abrité, à garder à part |
| Le Prévent | 0,71 | 0,69 à 0,77 | 0,54 | 100 % / 100 % | abrité, à garder à part |
| Santosha | 0,74 | 0,70 à 0,82 | 0,54 | 100 % / 100 % | abrité, à garder à part |
| La Piste | 0,84 | 0,82 à 0,89 | 0,72 | 93 % / 100 % | à regrouper avec Capbreton |
| Les Océanides | 0,92 | 0,87 à 0,95 | 0,76 | 75 % / 100 % | à garder |
| Labenne | 1,10 | 1,10 à 1,11 | 0,94 | 13 % / 81 % | à garder |

Sur les 137 heures à moins de 3 m au large, et à 10 ou 15 m de fond au lieu de 12, le classement est le même.

**Face à son observation de terrain :**
- **Concorde** : La Gravière est plus grosse que La Piste (93 % des heures chez WW3, 100 % chez SWAN) et que tout Capbreton. Les deux calculs sont d'accord.
- **Ne concorde pas : « et le reste »**. WW3 met Les Estagnots et Les Casernes environ 20 % **plus gros** que La Gravière ; SWAN les met à égalité. Aucun des deux ne met La Gravière devant. WW3 met aussi Labenne 10 % au-dessus ; SWAN, un peu en dessous.
- **Concorde en partie : « près du gouffre, plus gros que vraiment au sud »**. Vrai juste au nord du gouffre (La Gravière) contre Capbreton. Faux juste au sud : L'Estacade, Le Prévent et Santosha, les plus proches, sont **les plus petits**, et la houle remonte ensuite vers La Piste, Les Océanides et Labenne, dans les deux calculs.
- **Ce que ces chiffres ne voient pas** : c'est la houle à 12 m (ou 6 m) de fond, pas la vague qui casse. La Gravière casse près du bord, sur un fond raide ; une vague qui y paraît plus grosse et plus creuse n'est pas contredite par ces chiffres. Autour du gouffre, la maille de WW3 (environ 650 m) est grossière ; à La Centrale et La Sud, le fond tombe d'un coup et la lecture se fait vers 25 m.

## Spots abrités par une digue ou un port : à garder à part

Observation du propriétaire : « La Sud est carrément freinée par le port », elle est « vraiment à l'entrée du port ». **Les calculs ne voient pas cet abri.**

- **WW3** : un triangle de sa maille passe au travers des jetées de Capbreton.
- **Carte des fonds à 100 m (celle de nos coefficients SWAN)** : des jetées de Capbreton, il ne reste qu'une case à sec, isolée. La grande digue de l'Adour (environ 700 m) n'y est pas du tout. Nous n'avons pas retrouvé dans le dépôt les réglages du calcul SWAN pour vérifier qu'une digue n'y avait pas été ajoutée à la main.
- **La taille donnée pour La Sud (0,82 chez WW3, 0,40 chez SWAN) ne tient donc pas compte du port.** Elle est basse sans doute à cause du gouffre ; l'abri du port viendrait en plus. Même réserve pour Notre Dame, L'Estacade, Le Prévent, Boucau, La Digue (Tarnos) et La Barre.
- **Position de La Sud** : notre point (43,66032, repère « Plage Sud » de l'IGN) est à environ 480 m au nord de l'entrée du port, et la houle y est lue 550 m au large. **Il ne correspond pas à l'endroit décrit.** Le plus proche de l'entrée, côté Hossegor, est Notre Dame (environ 200 m). À corriger avec lui ; rien n'a été déplacé.

Règle appliquée à toute la France (BD TOPO de l'IGN) : au moins 150 m de digue, jetée ou brise-lames à moins de 600 m, avançant d'au moins 100 m vers le large. **51 spots**, marqués dans le détail. Ceux que la houle seule aurait regroupés : Vieux-Boucau, La Sud, Notre Dame, Le Prévent, La Digue (Tarnos), Boucau, La Barre, Parlementia, Deauville, Dieppe. La règle dit qu'un ouvrage est là, pas qu'il abrite vraiment : à Santosha et au Prévent, ce sont surtout des épis. La Barre et les autres spots de Capbreton et de l'Adour ont été regardés sur photo, pas le reste de la France.

## Aquitaine : WW3 en face de nos coefficients SWAN

Hauteur seulement, 623 paires de voisins, même seuil de 12 % : d'accord dans 73 % des cas ; SWAN seul voit une différence dans 24 %, WW3 seul dans 3 %. SWAN est lu plus près du bord (6 m contre 12 m) : une partie de l'écart peut venir de là. On ne dit pas lequel a raison.

Regroupés d'après WW3, mais SWAN voit une hauteur différente :

| Spot | Avec | Écart SWAN | Écart WW3 | Plus gros chez SWAN |
|---|---|---|---|---|
| L'Amélie | Soulac | 35 % | 7 % | L'Amélie |
| Le Gurp | Montalivet | 13 % | 7 % | Montalivet |
| Marbella | Biarritz | 16 % | 8 % | Marbella |
| Milady | Biarritz | 14 % | 7 % | Milady |
| L'Uhabia | Guéthary | 13 % | 6 % | L'Uhabia |
| Cenitz | Guéthary | 37 % | 6 % | Cenitz |
| Mayarco | Guéthary | 22 % | 5 % | Mayarco |
| Lafitenia | Saint-Jean-de-Luz | 35 % | 7 % | Saint-Jean-de-Luz |

## Les spots d'avant le 31 décembre qui seraient regroupés

**Attention : 6 des 41 spots d'origine n'auraient plus leur prévision à part.** Rien n'oblige à les retirer. Au seuil serré, il n'en reste que 2 (Le Grand Crohot, Tarnos).

| Spot | Avec | Distance | Écart de houle | Orientations | Résultat |
|---|---|---|---|---|---|
| L'Amélie | Soulac (lui aussi ancien) | 2,4 km | 7 % · 0,2 s · 2° | 295° / 305° | net |
| Le Gurp | Montalivet (lui aussi ancien) | 6,3 km | 7 % · 0,3 s · 4° | 280° / 270° | net |
| Carcans | Lacanau (lui aussi ancien) | 9,4 km | 6 % · 0,3 s · 5° | 275° / 275° | net |
| Le Grand Crohot | La Jenny (lui aussi ancien) | 4,5 km | 4 % · 0,3 s · 4° | 280° / 280° | net |
| Le Truc Vert | Le Cap Ferret (lui aussi ancien) | 9,6 km | 6 % · 0,4 s · 6° | 275° / 275° | net |
| Tarnos | Anglet (lui aussi ancien) | 3,8 km | 6 % · 0,3 s · 1° | 300° / 300° | net |

## Même houle, mais l'orientation change l'effet du vent

Tous proposés « à garder ». Dans l'appli, le vent est onshore à 45° ou moins de l'axe de la plage, side-off au-delà de 102°, offshore à partir de 135° : 25° d'écart peuvent faire passer un même vent d'une case à l'autre. Un écart de 25° tout juste est à peine au-dessus de l'erreur de mesure.

| Spot | Même houle que | Distance | Orientations | Écart | Remarque |
|---|---|---|---|---|---|
| La Lagune (Gironde) | La Salie | 3,0 km | 290° / 260° | 30° |  |
| Bidart (Pays Basque) | Parlementia | 1,5 km | 300° / 325° | 25° |  |
| Guéthary (Pays Basque) | Bidart | 2,0 km | 325° / 300° | 25° |  |
| Petit Bec (Charente-Maritime) | La Conche des Baleines | 1,8 km | 315° / 340° | 25° |  |
| Les Sables Vignier (Charente-Maritime) | La Cotinière | 6,6 km | 265° / 225° | 40° |  |
| Vert Bois (Charente-Maritime) | Pointe Espagnole | 9,7 km | 250° / 290° | 40° |  |
| Pointe Espagnole (Charente-Maritime) | La Côte Sauvage | 5,3 km | 290° / 265° | 25° |  |
| Les Mouettes (Vendée) | Sion | 5,1 km | 225° / 265° | 40° |  |
| Le Rocher (Vendée) | Longeville | 2,1 km | 220° / 245° | 25° |  |
| Le Phare (Vendée) | La Tranche-sur-Mer | 1,9 km | 200° / 170° | 30° |  |
| La Govelle (Loire-Atlantique) | La Baule | 4,3 km | 220° / 175° | 45° |  |
| La Baule (Loire-Atlantique) | Pornichet | 4,0 km | 175° / 230° | 55° |  |
| Mané Guen (Morbihan) | Sainte-Barbe | 3,5 km | 260° / 235° | 25° |  |
| Suscinio (Morbihan) | Penvins | 3,0 km | 170° / 210° | 40° |  |
| Pen Hat (Finistère Sud) | Kerloc'h | 4,8 km | 230° / 185° | 45° |  |
| Cabestan (Finistère Sud) | Lervily | 2,7 km | 225° / 170° | 55° |  |
| Kerloc'h (Finistère Sud) | Goulien | 1,7 km | 185° / 280° | 95° |  |
| Pors Carn (Finistère Sud) | La Torche | 1,3 km | 305° / 260° | 45° |  |
| Pentrez (Finistère Sud) | Pors ar Vag | 2,3 km | 240° / 295° | 55° |  |
| Kersidan (Finistère Sud) | Dourveil | 0,8 km | 180° / 215° | 35° |  |
| Poul Rodou (Finistère Nord) | Le Moulin de la Rive | 1,8 km | 20° / 345° | 35° |  |
| Le Palus (Côtes-d'Armor) | Port Goret | 1,4 km | 50° / 350° | 60° |  |
| Les Grèves d'en Bas (Côtes-d'Armor) | Cap Fréhel | 3,9 km | 315° / 0° | 45° |  |
| L'Écluse (Ille-et-Vilaine) | Le Sillon | 3,7 km | 15° / 335° | 40° |  |
| La Hoguette (Ille-et-Vilaine) | L'Écluse | 4,9 km | 320° / 15° | 55° |  |
| Siouville (Manche) | Diélette | 3,1 km | 285° / 320° | 35° |  |
| Sainte-Adresse (Normandie) | Le Havre | 1,9 km | 225° / 250° | 25° |  |
| Yport (Normandie) | Fécamp | 4,7 km | 355° / 305° | 50° | orientation douteuse : Fécamp |
| Wimereux (Hauts-de-France) | Le Portel | 6,7 km | 310° / 280° | 30° |  |
| La Fontaine (Languedoc-Roussillon) | Le Lazaret | 1,0 km | 120° / 195° | 75° |  |
| La Grande-Motte (Languedoc-Roussillon) | Le Boucanet | 3,7 km | 195° / 220° | 25° |  |
| La Pointe Rouge (Provence) | Bonneveine | 1,0 km | 310° / 265° | 45° | orientation douteuse : Bonneveine |
| Le Prado (Provence) | Bonneveine | 1,0 km | 230° / 265° | 35° | orientation douteuse : Bonneveine |

## Limites

- **Deux semaines d'hiver.** Au large des Landes : 2,2 à 9,3 m (médiane 3,4 m), direction 287 à 312°, donc ouest-nord-ouest seulement. Aucune petite houle d'été, aucune houle de sud-ouest ni de nord. Deux spots pareils ici peuvent se séparer par une autre houle, surtout en Bretagne et dans les baies.
- **Méditerranée** : mers petites (médiane 0,3 à 0,7 m) et courtes. Le tri y dit peu de chose.
- **Bancs de sable invisibles**, comme les récifs et la forme de la vague qui casse.
- C'est la mer totale (houle et mer du vent), à 12 m de fond, dans un modèle : aucune mesure à la plage ne confirme les écarts entre spots.
- Positions et orientations approchées de certains spots (`SPOTS_AJOUTES.md`, branche `claude/refonte`) : le point peut être lu devant la plage voisine.

## Refaire le calcul

Scripts et mode d'emploi : `scripts/houle/tri_spots/`. Les fichiers du modèle (environ 25 Go) ne sont pas gardés, et le serveur les efface après deux semaines.

## Détail par région

« Face à » : le spot de regroupement ou, pour un spot gardé, le spot gardé qui lui ressemble le plus. « Limite » : le résultat change selon le point choisi.

### Gironde : 25 spots, 12 à garder

Seuil serré : 22. Seuil large : 10. Houle seule, sans l'orientation : 11.

| Spot | Proposition | Face à | Distance | Écart de houle (hauteur · période · direction) | Orientations | Résultat | Remarques |
|---|---|---|---|---|---|---|---|
| Le Verdon | à garder | Soulac | 4,6 km | 24 % · 0,4 s · 7° | 285° / 305° | net | **déjà dans l'appli avant le 31 décembre**, point à 8 m de fond |
| La Chambrette | à garder | Le Verdon | 3,2 km | 129 % · 1,5 s · 107° | 30° / 285° | net |  |
| Soulac | à garder | Le Verdon | 4,6 km | 24 % · 0,4 s · 7° | 305° / 285° | net | **déjà dans l'appli avant le 31 décembre**, point à 8 m de fond |
| L'Amélie | à regrouper avec **Soulac** | Soulac | 2,4 km | 7 % · 0,2 s · 2° | 295° / 305° | net | **déjà dans l'appli avant le 31 décembre**, point à 8 m de fond, désaccord : SWAN voit 35 % d'écart de hauteur |
| Le Gurp | à regrouper avec **Montalivet** | Montalivet | 6,3 km | 7 % · 0,3 s · 4° | 280° / 270° | net | **déjà dans l'appli avant le 31 décembre**, désaccord : SWAN voit 13 % d'écart de hauteur |
| Vensac | à regrouper avec **Montalivet** | Montalivet | 2,9 km | 8 % · 0,5 s · 5° | 270° / 270° | limite |  |
| Montalivet | à garder | - | - | - | 270° | - | **déjà dans l'appli avant le 31 décembre** |
| Le Pin Sec | à regrouper avec **Hourtin** | Hourtin | 9,3 km | 7 % · 0,3 s · 4° | 280° / 275° | net |  |
| Hourtin | à garder | - | - | - | 275° | - | **déjà dans l'appli avant le 31 décembre** |
| Carcans | à regrouper avec **Lacanau** | Lacanau | 9,4 km | 6 % · 0,3 s · 5° | 275° / 275° | net | **déjà dans l'appli avant le 31 décembre** |
| Lacanau Nord | à regrouper avec **Lacanau** | Lacanau | 1,3 km | 6 % · 0,3 s · 4° | 275° / 275° | net |  |
| Lacanau | à garder | - | - | - | 275° | - | **déjà dans l'appli avant le 31 décembre** |
| Lacanau Sud | à regrouper avec **Lacanau** | Lacanau | 0,4 km | 3 % · 0,1 s · 2° | 275° / 275° | net |  |
| Super Sud (Lacanau) | à regrouper avec **Lacanau** | Lacanau | 2,0 km | 8 % · 0,4 s · 4° | 275° / 275° | net |  |
| Le Porge | à garder | La Jenny | 5,8 km | 11 % · 0,9 s · 2° | 275° / 280° | net | **déjà dans l'appli avant le 31 décembre** |
| La Jenny | à garder | Le Porge | 5,8 km | 11 % · 0,9 s · 2° | 280° / 275° | net | **déjà dans l'appli avant le 31 décembre** |
| Le Grand Crohot | à regrouper avec **La Jenny** | La Jenny | 4,5 km | 4 % · 0,3 s · 4° | 280° / 280° | net | **déjà dans l'appli avant le 31 décembre** |
| Le Truc Vert | à regrouper avec **Le Cap Ferret** | Le Cap Ferret | 9,6 km | 6 % · 0,4 s · 6° | 275° / 275° | net | **déjà dans l'appli avant le 31 décembre** |
| La Garonne | à regrouper avec **Le Cap Ferret** | Le Cap Ferret | 7,7 km | 6 % · 0,5 s · 3° | 275° / 275° | net |  |
| L'Horizon | à regrouper avec **Le Cap Ferret** | Le Cap Ferret | 3,1 km | 5 % · 0,5 s · 4° | 275° / 275° | net |  |
| Le Cap Ferret | à garder | La Lagune | 9,0 km | 7 % · 0,4 s · 7° | 275° / 290° | net | **déjà dans l'appli avant le 31 décembre**, écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| La Pointe du Cap Ferret | à garder | Le Cap Ferret | 1,2 km | 101 % · 1,2 s · 45° | 205° / 275° | net | point pris de biais, orientation douteuse |
| La Lagune | à garder (même houle, vent différent) | La Salie | 3,0 km | 9 % · 0,5 s · 7° | 290° / 260° | net |  |
| La Salie | à garder (même houle, vent différent) | La Lagune | 3,0 km | 9 % · 0,5 s · 7° | 260° / 290° | net | **déjà dans l'appli avant le 31 décembre** |
| Le Wharf | à regrouper avec **La Salie** | La Salie | 0,6 km | 3 % · 0,2 s · 2° | 260° / 260° | net | orientation douteuse |

### Landes : 39 spots, 24 à garder

Seuil serré : 34. Seuil large : 16. Houle seule, sans l'orientation : 19.

| Spot | Proposition | Face à | Distance | Écart de houle (hauteur · période · direction) | Orientations | Résultat | Remarques |
|---|---|---|---|---|---|---|---|
| Le Vivier | à regrouper avec **Biscarrosse** | Biscarrosse | 1,2 km | 7 % · 0,2 s · 4° | 280° / 275° | net |  |
| Biscarrosse Plage Nord | à regrouper avec **Biscarrosse** | Biscarrosse | 0,2 km | 2 % · 0,1 s · 1° | 275° / 275° | net |  |
| Biscarrosse | à garder | - | - | - | 275° | - | **déjà dans l'appli avant le 31 décembre** |
| Biscarrosse Plage Sud | à regrouper avec **Biscarrosse** | Biscarrosse | 0,7 km | 4 % · 0,2 s · 2° | 275° / 275° | net |  |
| Remember | à regrouper avec **Mimizan** | Mimizan | 1,5 km | 7 % · 0,2 s · 2° | 275° / 280° | net |  |
| Mimizan | abrité, à garder à part | - | - | - | 280° | - | **déjà dans l'appli avant le 31 décembre**, digue ou jetée à 350 m : la houle calculée n'en tient sans doute pas compte |
| Lespecier | à regrouper avec **Mimizan** | Mimizan | 4,9 km | 8 % · 0,4 s · 2° | 280° / 280° | net |  |
| Contis | abrité, à garder à part | - | - | - | 280° | - | **déjà dans l'appli avant le 31 décembre**, digue ou jetée à 358 m : la houle calculée n'en tient sans doute pas compte |
| Cap de l'Homy | à regrouper avec **Contis** | Contis | 6,1 km | 11 % · 0,5 s · 4° | 280° / 280° | net |  |
| Vielle-Saint-Girons | à garder | - | - | - | 280° | - | **déjà dans l'appli avant le 31 décembre** |
| Arnaoutchot (Arna) | à regrouper avec **Vielle-Saint-Girons** | Vielle-Saint-Girons | 4,7 km | 11 % · 0,5 s · 3° | 280° / 280° | limite |  |
| La Lette Blanche | à regrouper avec **Moliets** | Moliets | 5,5 km | 6 % · 0,2 s · 6° | 285° / 290° | net |  |
| Moliets | à garder | Messanges | 4,3 km | 7 % · 0,5 s · 5° | 290° / 280° | net | **déjà dans l'appli avant le 31 décembre**, écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| Messanges | à garder | Vieux-Boucau | 3,2 km | 8 % · 0,5 s · 3° | 280° / 270° | net | **déjà dans l'appli avant le 31 décembre**, écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| Les Sablères | à regrouper avec **Messanges** | Messanges | 2,6 km | 7 % · 0,5 s · 2° | 280° / 280° | net |  |
| Vieux-Boucau | abrité, à garder à part | Messanges | 3,2 km | 8 % · 0,5 s · 3° | 270° / 280° | net | digue ou jetée à 303 m : la houle calculée n'en tient sans doute pas compte, écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| Soustons Plage | à regrouper avec **Messanges** | Messanges | 4,5 km | 10 % · 0,6 s · 3° | 280° / 280° | limite |  |
| Les Casernes | à garder | Le Penon | 1,6 km | 5 % · 0,6 s · 5° | 280° / 280° | limite |  |
| Le Penon | à garder | Vieux-Boucau | 9,0 km | 9 % · 0,6 s · 3° | 280° / 270° | limite | écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| Les Bourdaines | à regrouper avec **Seignosse** | Seignosse | 0,2 km | 1 % · 0,1 s · 1° | 275° / 270° | net |  |
| Seignosse | à garder | Les Estagnots | 1,3 km | 5 % · 0,3 s · 3° | 270° / 275° | net | **déjà dans l'appli avant le 31 décembre**, écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| Les Estagnots | à garder | Seignosse | 1,3 km | 5 % · 0,3 s · 3° | 275° / 270° | net | écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| Les Culs Nus | à regrouper avec **Les Estagnots** | Les Estagnots | 0,8 km | 8 % · 0,5 s · 1° | 275° / 275° | net |  |
| La Gravière | à garder | Hossegor | 0,7 km | 13 % · 0,4 s · 5° | 270° / 280° | limite |  |
| Hossegor | à garder | La Gravière | 0,7 km | 13 % · 0,4 s · 5° | 280° / 270° | limite | **déjà dans l'appli avant le 31 décembre** |
| La Centrale | à garder | La Sud | 0,2 km | 4 % · 0,2 s · 2° | 290° / 285° | net | écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| La Sud | abrité, à garder à part | La Centrale | 0,2 km | 4 % · 0,2 s · 2° | 285° / 290° | net | digue ou jetée à 596 m : la houle calculée n'en tient sans doute pas compte, écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| Notre Dame | abrité, à garder à part | L'Estacade | 0,3 km | 6 % · 0,3 s · 2° | 270° / 285° | limite | digue ou jetée à 281 m : la houle calculée n'en tient sans doute pas compte, écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| L'Estacade | abrité, à garder à part | Notre Dame | 0,3 km | 6 % · 0,3 s · 2° | 285° / 270° | limite | digue ou jetée à 35 m : la houle calculée n'en tient sans doute pas compte, écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| Le Prévent | abrité, à garder à part | Santosha | 0,2 km | 8 % · 0,1 s · 2° | 285° / 285° | net | digue ou jetée à 101 m : la houle calculée n'en tient sans doute pas compte, écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| Santosha | abrité, à garder à part | Le Prévent | 0,2 km | 8 % · 0,1 s · 2° | 285° / 285° | net | digue ou jetée à 8 m : la houle calculée n'en tient sans doute pas compte, écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| Capbreton | abrité, à garder à part | Santosha | 0,6 km | 11 % · 0,2 s · 2° | 300° / 285° | limite | **déjà dans l'appli avant le 31 décembre**, digue ou jetée à 557 m : la houle calculée n'en tient sans doute pas compte, écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| La Piste (VVF) | à regrouper avec **Capbreton** | Capbreton | 0,2 km | 7 % · 0,2 s · 3° | 290° / 300° | net |  |
| Les Océanides | à garder | Capbreton | 0,7 km | 14 % · 0,3 s · 5° | 290° / 300° | net |  |
| La Pointe | à garder | Labenne Océan | 3,2 km | 9 % · 0,6 s · 3° | 295° / 295° | limite |  |
| Labenne Océan | à garder | La Digue (Tarnos) | 8,6 km | 10 % · 0,5 s · 3° | 295° / 300° | net | écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| Ondres Plage | à regrouper avec **Labenne Océan** | Labenne Océan | 2,7 km | 5 % · 0,2 s · 3° | 295° / 295° | net |  |
| Le Métro | à regrouper avec **Labenne Océan** | Labenne Océan | 5,2 km | 7 % · 0,4 s · 1° | 295° / 295° | net |  |
| La Digue (Tarnos) | abrité, à garder à part | Labenne Océan | 8,6 km | 10 % · 0,5 s · 3° | 300° / 295° | net | digue ou jetée à 68 m : la houle calculée n'en tient sans doute pas compte, écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |

### Pays Basque : 35 spots, 10 à garder

Seuil serré : 17. Seuil large : 7. Houle seule, sans l'orientation : 5.

| Spot | Proposition | Face à | Distance | Écart de houle (hauteur · période · direction) | Orientations | Résultat | Remarques |
|---|---|---|---|---|---|---|---|
| Tarnos | à regrouper avec **Anglet** | Anglet | 3,8 km | 6 % · 0,3 s · 1° | 300° / 300° | net | **déjà dans l'appli avant le 31 décembre** |
| Boucau | abrité, à garder à part | La Barre | 0,6 km | 4 % · 0,1 s · 1° | 300° / 295° | net | **déjà dans l'appli avant le 31 décembre**, digue ou jetée à 274 m : la houle calculée n'en tient sans doute pas compte, écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| La Barre | abrité, à garder à part | Boucau | 0,6 km | 4 % · 0,1 s · 1° | 295° / 300° | net | digue ou jetée à 453 m : la houle calculée n'en tient sans doute pas compte, écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| Les Cavaliers | à regrouper avec **Anglet** | Anglet | 2,0 km | 4 % · 0,2 s · 2° | 290° / 300° | net |  |
| Les Dunes (Anglet) | à regrouper avec **Anglet** | Anglet | 1,6 km | 3 % · 0,2 s · 2° | 295° / 300° | net |  |
| L'Océan | à regrouper avec **Anglet** | Anglet | 1,2 km | 2 % · 0,2 s · 3° | 300° / 300° | net |  |
| La Madrague (Anglet) | à regrouper avec **Anglet** | Anglet | 0,9 km | 2 % · 0,2 s · 2° | 300° / 300° | net |  |
| Les Corsaires | à regrouper avec **Anglet** | Anglet | 0,4 km | 1 % · 0,0 s · 1° | 295° / 300° | net |  |
| Marinella | à regrouper avec **Anglet** | Anglet | 0,2 km | 1 % · 0,0 s · 0° | 300° / 300° | net |  |
| Anglet | à garder | La Barre | 2,9 km | 3 % · 0,2 s · 1° | 300° / 295° | net | **déjà dans l'appli avant le 31 décembre**, écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| Les Sables d'Or | à regrouper avec **Anglet** | Anglet | 0,4 km | 2 % · 0,1 s · 1° | 300° / 300° | net |  |
| Le Club | à regrouper avec **Biarritz** | Biarritz | 2,2 km | 3 % · 0,2 s · 6° | 300° / 315° | net |  |
| La Petite Chambre d'Amour | à regrouper avec **Biarritz** | Biarritz | 1,8 km | 3 % · 0,2 s · 6° | 310° / 315° | net |  |
| Miramar | à regrouper avec **Biarritz** | Biarritz | 0,7 km | 2 % · 0,1 s · 2° | 305° / 315° | net |  |
| La Grande Plage | à regrouper avec **Biarritz** | Biarritz | 0,2 km | 2 % · 0,1 s · 1° | 320° / 315° | net |  |
| Biarritz | à garder | Anglet | 3,0 km | 4 % · 0,2 s · 6° | 315° / 300° | net | **déjà dans l'appli avant le 31 décembre**, écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| La Côte des Basques | à regrouper avec **Bidart** | Bidart | 4,7 km | 8 % · 0,4 s · 3° | 290° / 300° | net |  |
| Marbella | à regrouper avec **Biarritz** | Biarritz | 2,0 km | 8 % · 0,4 s · 3° | 300° / 315° | net | désaccord : SWAN voit 16 % d'écart de hauteur |
| Milady | à regrouper avec **Biarritz** | Biarritz | 2,5 km | 7 % · 0,4 s · 4° | 300° / 315° | net | orientation douteuse, désaccord : SWAN voit 14 % d'écart de hauteur |
| Ilbarritz | à regrouper avec **Bidart** | Bidart | 2,0 km | 6 % · 0,2 s · 2° | 300° / 300° | net |  |
| Erretegia | à regrouper avec **Bidart** | Bidart | 1,0 km | 3 % · 0,3 s · 2° | 305° / 300° | net |  |
| Bidart | à garder (même houle, vent différent) | Parlementia | 1,5 km | 4 % · 0,3 s · 6° | 300° / 325° | net | **déjà dans l'appli avant le 31 décembre** |
| L'Uhabia | à regrouper avec **Guéthary** | Guéthary | 1,2 km | 6 % · 0,4 s · 7° | 335° / 325° | net | désaccord : SWAN voit 13 % d'écart de hauteur |
| Parlementia | abrité, à garder à part | Bidart | 1,5 km | 4 % · 0,3 s · 6° | 325° / 300° | net | digue ou jetée à 312 m : la houle calculée n'en tient sans doute pas compte |
| Les Alcyons | à regrouper avec **Guéthary** | Guéthary | 0,5 km | 3 % · 0,1 s · 1° | 330° / 325° | net |  |
| Guéthary | abrité, à garder à part | Bidart | 2,0 km | 6 % · 0,4 s · 7° | 325° / 300° | net | **déjà dans l'appli avant le 31 décembre**, digue ou jetée à 220 m : la houle calculée n'en tient sans doute pas compte |
| Cenitz | à regrouper avec **Guéthary** | Guéthary | 0,8 km | 6 % · 0,3 s · 3° | 325° / 325° | net | désaccord : SWAN voit 37 % d'écart de hauteur |
| Mayarco | à regrouper avec **Guéthary** | Guéthary | 1,3 km | 5 % · 0,4 s · 3° | 315° / 325° | net | désaccord : SWAN voit 22 % d'écart de hauteur |
| Lafitenia | à regrouper avec **Saint-Jean-de-Luz** | Saint-Jean-de-Luz | 1,1 km | 7 % · 0,3 s · 2° | 310° / 325° | net | désaccord : SWAN voit 35 % d'écart de hauteur |
| Erromardie | à regrouper avec **Saint-Jean-de-Luz** | Saint-Jean-de-Luz | 0,3 km | 2 % · 0,0 s · 1° | 330° / 325° | net |  |
| Saint-Jean-de-Luz | à garder | Guéthary | 2,8 km | 8 % · 0,7 s · 3° | 325° / 325° | limite | **déjà dans l'appli avant le 31 décembre** |
| Belharra | à regrouper avec **Saint-Jean-de-Luz** | Saint-Jean-de-Luz | 4,5 km | 11 % · 0,3 s · 3° | 315° / 325° | net | orientation douteuse |
| Sainte-Barbe (Saint-Jean-de-Luz) | à regrouper avec **Saint-Jean-de-Luz** | Saint-Jean-de-Luz | 2,5 km | 9 % · 0,2 s · 3° | 320° / 325° | net | orientation douteuse |
| Les Deux Jumeaux | à garder | Hendaye | 1,4 km | 38 % · 0,8 s · 15° | 320° / 340° | net |  |
| Hendaye | à garder | Les Deux Jumeaux | 1,4 km | 38 % · 0,8 s · 15° | 340° / 320° | net | **déjà dans l'appli avant le 31 décembre** |

### Charente-Maritime : 27 spots, 19 à garder

Seuil serré : 23. Seuil large : 12. Houle seule, sans l'orientation : 17.

| Spot | Proposition | Face à | Distance | Écart de houle (hauteur · période · direction) | Orientations | Résultat | Remarques |
|---|---|---|---|---|---|---|---|
| Le Lizay | à regrouper avec **Petit Bec** | Petit Bec | 0,4 km | 9 % · 0,5 s · 3° | 325° / 315° | net |  |
| Petit Bec | à garder (même houle, vent différent) | La Conche des Baleines | 1,8 km | 3 % · 0,2 s · 1° | 315° / 340° | net |  |
| La Conche des Baleines | à garder (même houle, vent différent) | Petit Bec | 1,8 km | 3 % · 0,2 s · 1° | 340° / 315° | net |  |
| Grignon | à garder | La Pergola | 7,6 km | 24 % · 0,5 s · 17° | 205° / 205° | net |  |
| La Pergola | à garder | Gros Jonc | 4,5 km | 11 % · 0,7 s · 5° | 205° / 215° | net | point pris de biais |
| Le Pas des Bœufs | à regrouper avec **Gros Jonc** | Gros Jonc | 0,7 km | 2 % · 0,2 s · 1° | 210° / 215° | net |  |
| Gros Jonc | à garder | La Pergola | 4,5 km | 11 % · 0,7 s · 5° | 215° / 205° | net |  |
| Les Gouillauds | à regrouper avec **Gros Jonc** | Gros Jonc | 1,1 km | 3 % · 0,3 s · 3° | 220° / 215° | net |  |
| Les Grenettes | à regrouper avec **Gros Jonc** | Gros Jonc | 2,1 km | 4 % · 0,3 s · 4° | 225° / 215° | net |  |
| Chef de Baie | à garder | - | - | - | 195° | - | point pris de biais, aucun voisin à moins de 10 km |
| Chassiron | abrité, à garder à part | Les Sables Vignier | 8,9 km | 9 % · 0,9 s · 10° | 330° / 265° | net | digue ou jetée à 451 m : la houle calculée n'en tient sans doute pas compte |
| Les Boulassiers | à garder | Plaisance | 1,9 km | 23 % · 0,4 s · 6° | 45° / 50° | net | point à 8 m de fond |
| Les Huttes | à garder | Les Sables Vignier | 5,2 km | 7 % · 0,4 s · 10° | 245° / 265° | net |  |
| Plaisance | à garder | Les Boulassiers | 1,9 km | 23 % · 0,4 s · 6° | 50° / 45° | net | point à 8 m de fond |
| Les Sables Vignier | à garder (même houle, vent différent) | La Cotinière | 6,6 km | 6 % · 0,5 s · 9° | 265° / 225° | net |  |
| La Cotinière | abrité, à garder à part | Les Sables Vignier | 6,6 km | 6 % · 0,5 s · 9° | 225° / 265° | net | digue ou jetée à 214 m : la houle calculée n'en tient sans doute pas compte |
| La Rémigeasse | à regrouper avec **La Cotinière** | La Cotinière | 4,0 km | 3 % · 0,3 s · 4° | 230° / 225° | net |  |
| Les Allassins | à regrouper avec **Vert Bois** | Vert Bois | 0,4 km | 2 % · 0,1 s · 2° | 245° / 250° | net | point à 8 m de fond |
| Vert Bois | à garder (même houle, vent différent) | Pointe Espagnole | 9,7 km | 11 % · 0,4 s · 4° | 250° / 290° | net | point à 8 m de fond |
| Grand-Village | à regrouper avec **Vert Bois** | Vert Bois | 1,5 km | 8 % · 0,4 s · 3° | 255° / 250° | net | point à 8 m de fond |
| Saint-Trojan | à regrouper avec **Vert Bois** | Vert Bois | 2,8 km | 10 % · 0,3 s · 5° | 260° / 250° | net | point à 8 m de fond |
| Pointe Espagnole | à garder (même houle, vent différent) | La Côte Sauvage | 5,3 km | 7 % · 0,3 s · 8° | 290° / 265° | net | point à 8 m de fond |
| La Côte Sauvage | à garder (même houle, vent différent) | Pointe Espagnole | 5,3 km | 7 % · 0,3 s · 8° | 265° / 290° | net | point à 8 m de fond |
| La Grande Côte | à garder | Pontaillac | 6,4 km | 27 % · 0,8 s · 12° | 220° / 235° | net |  |
| Nauzan | à garder | Pontaillac | 2,4 km | 16 % · 0,6 s · 10° | 205° / 235° | net |  |
| Pontaillac | à garder | Nauzan | 2,4 km | 16 % · 0,6 s · 10° | 235° / 205° | net | orientation douteuse |
| Royan Grande Plage | à garder | Pontaillac | 2,9 km | 18 % · 1,0 s · 9° | 215° / 235° | net |  |

### Vendée : 28 spots, 17 à garder

Seuil serré : 25. Seuil large : 9. Houle seule, sans l'orientation : 14.

| Spot | Proposition | Face à | Distance | Écart de houle (hauteur · période · direction) | Orientations | Résultat | Remarques |
|---|---|---|---|---|---|---|---|
| Barbâtre | à garder (non jugé) | - | - | - | 235° | - | aucun point utilisable |
| Saint-Jean-de-Monts | abrité, à garder à part | Les Mouettes | 6,3 km | 14 % · 0,6 s · 9° | 210° / 225° | net | point à 4 m de fond, digue ou jetée à 13 m : la houle calculée n'en tient sans doute pas compte |
| Les Demoiselles | à regrouper avec **Saint-Jean-de-Monts** | Saint-Jean-de-Monts | 2,9 km | 7 % · 0,4 s · 9° | 225° / 210° | limite | point à 4 m de fond |
| Les Salins | à regrouper avec **Saint-Jean-de-Monts** | Saint-Jean-de-Monts | 4,2 km | 9 % · 0,4 s · 5° | 225° / 210° | net | point à 8 m de fond |
| Les Mouettes | à garder (même houle, vent différent) | Sion | 5,1 km | 9 % · 0,6 s · 6° | 225° / 265° | net | point à 8 m de fond |
| La Pège | à regrouper avec **Les Mouettes** | Les Mouettes | 1,5 km | 2 % · 0,2 s · 2° | 225° / 225° | net | point pris de biais |
| Parée Préneau | à regrouper avec **Les Mouettes** | Les Mouettes | 3,0 km | 6 % · 0,5 s · 5° | 225° / 225° | limite | point pris de biais |
| Riez | à regrouper avec **Les Mouettes** | Les Mouettes | 4,3 km | 9 % · 0,5 s · 6° | 240° / 225° | net |  |
| Sion | à garder (même houle, vent différent) | Les Mouettes | 5,1 km | 9 % · 0,6 s · 6° | 265° / 225° | net | point pris de biais |
| Les Vieilles | à garder | - | - | - | 170° | - | orientation douteuse, aucun voisin à moins de 10 km |
| Saint-Gilles-Croix-de-Vie | à garder | La Parée | 8,7 km | 13 % · 0,6 s · 11° | 230° / 245° | net | **déjà dans l'appli avant le 31 décembre** |
| Les Dunes | à regrouper avec **La Sauzaie** | La Sauzaie | 1,5 km | 7 % · 0,3 s · 6° | 250° / 230° | net |  |
| La Sauzaie | à garder | La Parée | 2,3 km | 3 % · 0,4 s · 4° | 230° / 245° | net | écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| La Parée | à garder | La Sauzaie | 2,3 km | 3 % · 0,4 s · 4° | 245° / 230° | net | écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| La Normandelière | à regrouper avec **La Parée** | La Parée | 1,6 km | 8 % · 0,5 s · 6° | 225° / 245° | net |  |
| Sauveterre | à garder | La Parée | 8,6 km | 11 % · 0,5 s · 6° | 250° / 245° | limite | écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| L'Aubraie | à garder | Sauveterre | 4,4 km | 9 % · 0,9 s · 7° | 260° / 250° | net |  |
| Les Sables-d'Olonne | à garder | Le Veillon | 9,4 km | 13 % · 0,4 s · 9° | 245° / 220° | limite | **déjà dans l'appli avant le 31 décembre** |
| Le Veillon | à garder | Les Sables-d'Olonne | 9,4 km | 13 % · 0,4 s · 9° | 220° / 245° | limite |  |
| La Mine | à regrouper avec **Le Veillon** | Le Veillon | 3,1 km | 9 % · 0,4 s · 5° | 205° / 220° | net |  |
| Jard-sur-Mer | abrité, à garder à part | Le Veillon | 6,7 km | 13 % · 0,4 s · 7° | 190° / 220° | net | **déjà dans l'appli avant le 31 décembre**, digue ou jetée à 55 m : la houle calculée n'en tient sans doute pas compte |
| Le Rocher | à garder (même houle, vent différent) | Longeville | 2,1 km | 9 % · 0,3 s · 6° | 220° / 245° | net | point pris de biais |
| Les Conches | à regrouper avec **Longeville** | Longeville | 0,6 km | 2 % · 0,1 s · 2° | 240° / 245° | net | point pris de biais |
| Longeville | à garder (même houle, vent différent) | Le Rocher | 2,1 km | 9 % · 0,3 s · 6° | 245° / 220° | net | **déjà dans l'appli avant le 31 décembre**, point pris de biais |
| La Terrière | à regrouper avec **Longeville** | Longeville | 2,7 km | 3 % · 0,2 s · 3° | 255° / 245° | net |  |
| L'Embarcadère | à regrouper avec **La Tranche-sur-Mer** | La Tranche-sur-Mer | 0,8 km | 7 % · 0,2 s · 2° | 150° / 170° | net | point pris de biais |
| Le Phare | à garder (même houle, vent différent) | La Tranche-sur-Mer | 1,9 km | 12 % · 0,4 s · 7° | 200° / 170° | limite |  |
| La Tranche-sur-Mer | à garder (même houle, vent différent) | Le Phare | 1,9 km | 12 % · 0,4 s · 7° | 170° / 200° | limite | **déjà dans l'appli avant le 31 décembre**, point pris de biais |

### Loire-Atlantique : 10 spots, 8 à garder

Seuil serré : 10. Seuil large : 7. Houle seule, sans l'orientation : 7.

| Spot | Proposition | Face à | Distance | Écart de houle (hauteur · période · direction) | Orientations | Résultat | Remarques |
|---|---|---|---|---|---|---|---|
| Valentin | à regrouper avec **La Govelle** | La Govelle | 3,7 km | 7 % · 0,4 s · 3° | 215° / 220° | net |  |
| La Govelle | à garder (même houle, vent différent) | La Baule | 4,3 km | 4 % · 0,3 s · 7° | 220° / 175° | net |  |
| La Baule | à garder (même houle, vent différent) | Pornichet | 4,0 km | 9 % · 0,6 s · 4° | 175° / 230° | net | point pris de biais |
| Pornichet | à garder (même houle, vent différent) | La Baule | 4,0 km | 9 % · 0,6 s · 4° | 230° / 175° | net | point à 8 m de fond |
| Bonne Source | à regrouper avec **Pornichet** | Pornichet | 2,5 km | 6 % · 0,3 s · 5° | 215° / 230° | net | point à 8 m de fond |
| La Courance | à garder | Pornichet | 6,7 km | 43 % · 0,7 s · 7° | 160° / 230° | net | point pris de biais |
| Préfailles | à garder (non jugé) | - | - | - | 215° | - |  |
| Saint-Brevin-l'Océan | à garder | La Courance | 7,2 km | 50 % · 1,3 s · 18° | 240° / 160° | net | point pris de biais |
| Gohaud | à garder (non jugé) | - | - | - | 280° | - | aucun point utilisable |
| L'Ermitage | à garder (non jugé) | - | - | - | 265° | - | aucun point utilisable |

### Morbihan : 23 spots, 15 à garder

Seuil serré : 21. Seuil large : 11. Houle seule, sans l'orientation : 13.

| Spot | Proposition | Face à | Distance | Écart de houle (hauteur · période · direction) | Orientations | Résultat | Remarques |
|---|---|---|---|---|---|---|---|
| La Falaise | à regrouper avec **Le Loch** | Le Loch | 1,3 km | 9 % · 0,3 s · 6° | 240° / 230° | net |  |
| Le Loch | à garder | - | - | - | 230° | - |  |
| Pen er Malo | à regrouper avec **Le Loch** | Le Loch | 1,2 km | 4 % · 0,3 s · 3° | 245° / 230° | net |  |
| Les Moules (Fort-Bloqué) | à regrouper avec **Le Loch** | Le Loch | 2,3 km | 6 % · 0,4 s · 7° | 250° / 230° | net |  |
| Les Kaolins | à regrouper avec **Le Loch** | Le Loch | 3,9 km | 6 % · 0,4 s · 4° | 235° / 230° | net |  |
| Toulhars | abrité, à garder à part | Gâvres | 2,8 km | 12 % · 0,6 s · 5° | 130° / 180° | limite | point pris de biais, digue ou jetée à 246 m : la houle calculée n'en tient sans doute pas compte |
| Gâvres | à garder | Toulhars | 2,8 km | 12 % · 0,6 s · 5° | 180° / 130° | limite | **déjà dans l'appli avant le 31 décembre** |
| Le Magouëro | à garder | Kerhillio | 5,2 km | 13 % · 0,3 s · 10° | 220° / 245° | net |  |
| Donnant (Belle-Île) | à garder | - | - | - | 255° | - | aucun voisin à moins de 10 km |
| La Barre d'Étel | à regrouper avec **Kerhillio** | Kerhillio | 1,9 km | 8 % · 0,3 s · 3° | 225° / 245° | net | point pris de biais, orientation douteuse |
| Kerhillio | à garder | Le Magouëro | 5,2 km | 13 % · 0,3 s · 10° | 245° / 220° | net |  |
| Quiberon | à garder | Penthièvre (l'isthme) | 4,4 km | 13 % · 0,8 s · 4° | 260° / 265° | net | **déjà dans l'appli avant le 31 décembre** |
| Port Blanc (Quiberon) | à regrouper avec **Quiberon** | Quiberon | 0,3 km | 3 % · 0,1 s · 2° | 245° / 260° | net |  |
| Port Bara | à regrouper avec **Quiberon** | Quiberon | 0,5 km | 5 % · 0,2 s · 3° | 260° / 260° | net |  |
| La Guérite | à regrouper avec **Sainte-Barbe** | Sainte-Barbe | 1,9 km | 4 % · 0,3 s · 7° | 245° / 235° | limite |  |
| Mané Guen | à garder (même houle, vent différent) | Sainte-Barbe | 3,5 km | 7 % · 0,4 s · 9° | 260° / 235° | limite |  |
| Sainte-Barbe | à garder (même houle, vent différent) | Mané Guen | 3,5 km | 7 % · 0,4 s · 9° | 235° / 260° | limite | point pris de biais |
| Penthièvre (l'isthme) | à garder | Quiberon | 4,4 km | 13 % · 0,8 s · 4° | 265° / 260° | net |  |
| La Grande Plage (Quiberon) | abrité, à garder à part | Penthièvre (l'isthme) | 8,4 km | 16 % · 0,5 s · 7° | 185° / 265° | net | digue ou jetée à 323 m : la houle calculée n'en tient sans doute pas compte |
| Men-Dû | à garder | Mané Guen | 6,9 km | 96 % · 1,7 s · 75° | 160° / 260° | net | point à 8 m de fond |
| Suscinio | à garder (même houle, vent différent) | Penvins | 3,0 km | 5 % · 0,2 s · 2° | 170° / 210° | net | point pris de biais |
| Penvins | à garder (même houle, vent différent) | Suscinio | 3,0 km | 5 % · 0,2 s · 2° | 210° / 170° | net | point pris de biais |
| La Mine d'Or | à garder | - | - | - | 260° | - | point à 4 m de fond, aucun voisin à moins de 10 km |

### Finistère Sud : 36 spots, 27 à garder

Seuil serré : 35. Seuil large : 21. Houle seule, sans l'orientation : 23.

| Spot | Proposition | Face à | Distance | Écart de houle (hauteur · période · direction) | Orientations | Résultat | Remarques |
|---|---|---|---|---|---|---|---|
| La Baie des Trépassés | à garder | Pors Théolen | 3,1 km | 12 % · 0,4 s · 7° | 285° / 0° | limite |  |
| Pors Théolen | à garder | La Baie des Trépassés | 3,1 km | 12 % · 0,4 s · 7° | 0° / 285° | limite | orientation douteuse |
| Pen Hat | à garder (même houle, vent différent) | Kerloc'h | 4,8 km | 10 % · 0,4 s · 10° | 230° / 185° | limite |  |
| Porz Naye | à garder | Kerloc'h | 4,9 km | 45 % · 1,1 s · 20° | 0° / 185° | net | orientation douteuse |
| Véryac'h | à garder | Morgat | 9,2 km | 36 % · 2,0 s · 32° | 165° / 125° | net |  |
| Cabestan | à garder (même houle, vent différent) | Lervily | 2,7 km | 7 % · 0,3 s · 6° | 225° / 170° | net |  |
| Saint-Tugen | à regrouper avec **Cabestan** | Cabestan | 1,3 km | 1 % · 0,1 s · 1° | 210° / 225° | net |  |
| Lervily | à garder (même houle, vent différent) | Cabestan | 2,7 km | 7 % · 0,3 s · 6° | 170° / 225° | net |  |
| Kerloc'h | à garder (même houle, vent différent) | Goulien | 1,7 km | 3 % · 0,2 s · 3° | 185° / 280° | net | point pris de biais |
| Lostmarc'h | à regrouper avec **La Palue** | La Palue | 0,9 km | 2 % · 0,2 s · 4° | 250° / 270° | net |  |
| Kersiguénou | à regrouper avec **Goulien** | Goulien | 1,1 km | 2 % · 0,1 s · 2° | 270° / 280° | net | point pris de biais, orientation douteuse |
| Goulien | à garder (même houle, vent différent) | Kerloc'h | 1,7 km | 3 % · 0,2 s · 3° | 280° / 185° | net | point pris de biais |
| La Palue | à garder | Pen Hat | 9,5 km | 20 % · 0,6 s · 5° | 270° / 230° | net |  |
| Kersiny | à regrouper avec **Lervily** | Lervily | 3,9 km | 7 % · 0,4 s · 5° | 190° / 170° | net |  |
| Morgat | abrité, à garder à part | Véryac'h | 9,2 km | 36 % · 2,0 s · 32° | 125° / 165° | net | **déjà dans l'appli avant le 31 décembre**, digue ou jetée à 569 m : la houle calculée n'en tient sans doute pas compte |
| Gwendrez | à regrouper avec **Cabestan** | Cabestan | 8,9 km | 9 % · 0,4 s · 3° | 235° / 225° | net |  |
| Pors Poulhan | à garder | Penhors | 6,4 km | 14 % · 0,5 s · 10° | 195° / 225° | net |  |
| Penhors | à garder | Pors Poulhan | 6,4 km | 14 % · 0,5 s · 10° | 225° / 195° | net |  |
| Plovan | à regrouper avec **Penhors** | Penhors | 4,1 km | 4 % · 0,5 s · 7° | 245° / 225° | net |  |
| Trez-Bellec | à garder | Pentrez | 6,1 km | 10 % · 0,8 s · 17° | 240° / 240° | net |  |
| Kermabec | à regrouper avec **La Torche** | La Torche | 3,9 km | 7 % · 0,6 s · 10° | 255° / 260° | limite |  |
| Pors Carn | à garder (même houle, vent différent) | La Torche | 1,3 km | 4 % · 0,2 s · 4° | 305° / 260° | net |  |
| La Torche | à garder (même houle, vent différent) | Pors Carn | 1,3 km | 4 % · 0,2 s · 4° | 260° / 305° | net | **déjà dans l'appli avant le 31 décembre** |
| Tronoën | à regrouper avec **La Torche** | La Torche | 2,2 km | 6 % · 0,5 s · 10° | 260° / 260° | limite |  |
| Le Ris | à garder | Sainte-Anne-la-Palud | 5,3 km | 19 % · 0,7 s · 25° | 320° / 260° | net |  |
| Pentrez | à garder (même houle, vent différent) | Pors ar Vag | 2,3 km | 4 % · 0,2 s · 3° | 240° / 295° | net |  |
| Pors ar Vag | à garder (même houle, vent différent) | Pentrez | 2,3 km | 4 % · 0,2 s · 3° | 295° / 240° | net |  |
| Sainte-Anne-la-Palud | à garder | Pors ar Vag | 3,6 km | 8 % · 0,6 s · 18° | 260° / 295° | net |  |
| Le Goudoul | à garder | Lesconil | 1,4 km | 18 % · 0,4 s · 6° | 175° / 160° | net |  |
| Lesconil | abrité, à garder à part | Le Goudoul | 1,4 km | 18 % · 0,4 s · 6° | 160° / 175° | net | orientation douteuse, digue ou jetée à 330 m : la houle calculée n'en tient sans doute pas compte |
| Kersidan | à garder (même houle, vent différent) | Dourveil | 0,8 km | 2 % · 0,1 s · 3° | 180° / 215° | net |  |
| Dourveil | à garder (même houle, vent différent) | Kersidan | 0,8 km | 2 % · 0,1 s · 3° | 215° / 180° | net |  |
| Trénez | à garder | Kersidan | 8,9 km | 9 % · 0,7 s · 4° | 215° / 180° | net |  |
| Le Kérou | à garder | Les Grands Sables | 1,2 km | 9 % · 0,4 s · 12° | 205° / 180° | net |  |
| Bellangenêt | à regrouper avec **Le Kérou** | Le Kérou | 0,5 km | 5 % · 0,2 s · 6° | 210° / 205° | net |  |
| Les Grands Sables | à garder | Le Kérou | 1,2 km | 9 % · 0,4 s · 12° | 180° / 205° | net |  |

### Finistère Nord : 22 spots, 20 à garder

Seuil serré : 22. Seuil large : 16. Houle seule, sans l'orientation : 19.

| Spot | Proposition | Face à | Distance | Écart de houle (hauteur · période · direction) | Orientations | Résultat | Remarques |
|---|---|---|---|---|---|---|---|
| Porsmoguer | à garder | Blancs Sablons | 4,2 km | 40 % · 1,8 s · 47° | 240° / 290° | net | orientation douteuse |
| Le Gouérou | à garder | Porspoder | 8,6 km | 20 % · 0,8 s · 4° | 295° / 300° | net |  |
| Blancs Sablons | à garder | Porsmoguer | 4,2 km | 40 % · 1,8 s · 47° | 290° / 240° | net |  |
| Porspoder | à garder | Le Gouérou | 8,6 km | 20 % · 0,8 s · 4° | 300° / 295° | net | **déjà dans l'appli avant le 31 décembre** |
| Le Trez-Hir | à garder | Porsmilin | 1,6 km | 53 % · 0,9 s · 15° | 125° / 180° | net |  |
| Porsmilin | à garder | Trégana | 1,1 km | 26 % · 0,4 s · 9° | 180° / 205° | net |  |
| Tréompan | à garder | Porspoder | 7,1 km | 19 % · 0,4 s · 20° | 320° / 300° | net |  |
| Trégana | à garder | Porsmilin | 1,1 km | 26 % · 0,4 s · 9° | 205° / 180° | net |  |
| Déolen | à garder | Le Minou | 1,9 km | 36 % · 1,8 s · 9° | 185° / 185° | net | orientation douteuse |
| Le Minou | à garder | Trégana | 4,0 km | 21 % · 1,4 s · 19° | 185° / 205° | net | orientation douteuse |
| Sainte-Anne-du-Portzic | à garder | Porsmilin | 9,4 km | 67 % · 3,3 s · 24° | 150° / 180° | net | orientation douteuse |
| La Grève Blanche | à garder | Boutrouilles | 9,3 km | 15 % · 0,5 s · 9° | 350° / 0° | net |  |
| Le Vougot | à garder | Boutrouilles | 4,5 km | 19 % · 0,5 s · 10° | 315° / 0° | net |  |
| Boutrouilles | à garder | La Grève Blanche | 9,3 km | 15 % · 0,5 s · 9° | 0° / 350° | net | orientation douteuse |
| Keremma | à garder | - | - | - | 345° | - | aucun voisin à moins de 10 km |
| Moguériec | à garder | Le Dossen | 2,5 km | 15 % · 0,4 s · 17° | 340° / 275° | net |  |
| Le Dossen | à garder | Moguériec | 2,5 km | 15 % · 0,4 s · 17° | 275° / 340° | net |  |
| Primel-Trégastel | à garder | Poul Rodou | 8,5 km | 8 % · 0,9 s · 13° | 25° / 20° | net |  |
| Poul Rodou | à garder (même houle, vent différent) | Le Moulin de la Rive | 1,8 km | 4 % · 0,3 s · 4° | 20° / 345° | net |  |
| Le Moulin de la Rive | à garder (même houle, vent différent) | Poul Rodou | 1,8 km | 4 % · 0,3 s · 4° | 345° / 20° | net |  |
| Les Sables Blancs | à regrouper avec **Le Moulin de la Rive** | Le Moulin de la Rive | 1,1 km | 4 % · 0,3 s · 8° | 325° / 345° | limite |  |
| Porz ar Villiec | à regrouper avec **Le Moulin de la Rive** | Le Moulin de la Rive | 2,2 km | 8 % · 0,3 s · 5° | 355° / 345° | net |  |

### Côtes-d'Armor : 18 spots, 16 à garder

Seuil serré : 18. Seuil large : 12. Houle seule, sans l'orientation : 14.

| Spot | Proposition | Face à | Distance | Écart de houle (hauteur · période · direction) | Orientations | Résultat | Remarques |
|---|---|---|---|---|---|---|---|
| Saint-Efflam | à garder | Beg Léguer | 8,3 km | 20 % · 0,5 s · 31° | 10° / 260° | net | point pris de biais |
| Tresmeur | à garder | Beg Léguer | 3,9 km | 27 % · 0,7 s · 7° | 245° / 260° | net |  |
| Beg Léguer | à garder | Tresmeur | 3,9 km | 27 % · 0,7 s · 7° | 260° / 245° | net |  |
| Goas Lagorn | à regrouper avec **Beg Léguer** | Beg Léguer | 1,0 km | 5 % · 0,3 s · 6° | 255° / 260° | net |  |
| Trestraou | à garder | Trestel | 7,4 km | 21 % · 0,9 s · 8° | 15° / 335° | net |  |
| Trestrignel | à garder | Trestel | 5,7 km | 10 % · 0,6 s · 19° | 355° / 335° | net |  |
| Trestel | à garder | Trestraou | 7,4 km | 21 % · 0,9 s · 8° | 335° / 15° | net |  |
| Port-Blanc (Penvénan) | à garder | Trestel | 3,7 km | 25 % · 0,6 s · 6° | 5° / 335° | net |  |
| Le Palus | à garder (même houle, vent différent) | Port Goret | 1,4 km | 4 % · 0,3 s · 4° | 50° / 350° | net |  |
| Port Goret | à garder (même houle, vent différent) | Le Palus | 1,4 km | 4 % · 0,3 s · 4° | 350° / 50° | net |  |
| Les Rosaires | à garder | - | - | - | 20° | - | point à 8 m de fond, aucun voisin à moins de 10 km |
| Le Val-André | à garder | Caroual | 6,4 km | 12 % · 0,4 s · 17° | 305° / 315° | net | point à 8 m de fond |
| Caroual | à garder | Le Val-André | 6,4 km | 12 % · 0,4 s · 17° | 315° / 305° | net |  |
| Sables-d'Or-les-Pins | à garder | Les Grèves d'en Bas | 4,4 km | 8 % · 0,5 s · 10° | 345° / 315° | net |  |
| Les Grèves d'en Bas | à garder (même houle, vent différent) | Cap Fréhel | 3,9 km | 9 % · 0,5 s · 5° | 315° / 0° | net |  |
| La Fosse | à regrouper avec **Les Grèves d'en Bas** | Les Grèves d'en Bas | 0,8 km | 8 % · 0,3 s · 4° | 320° / 315° | net |  |
| Cap Fréhel | à garder (même houle, vent différent) | Les Grèves d'en Bas | 3,9 km | 9 % · 0,5 s · 5° | 0° / 315° | net |  |
| Saint-Cast | à garder | Les Grèves d'en Bas | 8,1 km | 20 % · 0,8 s · 15° | 70° / 315° | net |  |

### Ille-et-Vilaine : 7 spots, 4 à garder

Seuil serré : 7. Seuil large : 1. Houle seule, sans l'orientation : 2.

| Spot | Proposition | Face à | Distance | Écart de houle (hauteur · période · direction) | Orientations | Résultat | Remarques |
|---|---|---|---|---|---|---|---|
| La Garde Guérin | à regrouper avec **Longchamp** | Longchamp | 1,0 km | 7 % · 0,5 s · 5° | 325° / 340° | net |  |
| Longchamp | à garder | Le Sillon | 8,3 km | 15 % · 0,7 s · 10° | 340° / 335° | net |  |
| L'Écluse | à garder (même houle, vent différent) | Le Sillon | 3,7 km | 8 % · 0,4 s · 4° | 15° / 335° | net | point pris de biais |
| Le Sillon | à garder (même houle, vent différent) | L'Écluse | 3,7 km | 8 % · 0,4 s · 4° | 335° / 15° | net |  |
| La Hoguette | à garder (même houle, vent différent) | L'Écluse | 4,9 km | 7 % · 0,4 s · 4° | 320° / 15° | net |  |
| Rochebonne | à regrouper avec **La Hoguette** | La Hoguette | 0,7 km | 3 % · 0,1 s · 1° | 305° / 320° | net |  |
| Du Guesclin | à regrouper avec **Le Sillon** | Le Sillon | 9,3 km | 11 % · 0,3 s · 7° | 330° / 335° | net |  |

### Manche : 17 spots, 12 à garder

Seuil serré : 17. Seuil large : 10. Houle seule, sans l'orientation : 10.

| Spot | Proposition | Face à | Distance | Écart de houle (hauteur · période · direction) | Orientations | Résultat | Remarques |
|---|---|---|---|---|---|---|---|
| La Baie d'Écalgrain | à regrouper avec **Vauville** | Vauville | 9,0 km | 6 % · 0,3 s · 9° | 265° / 255° | net |  |
| Urville-Nacqueville | à garder | Vauville | 9,8 km | 75 % · 1,7 s · 62° | 0° / 255° | net |  |
| L'Anse du Brick | à garder | Collignon | 6,0 km | 11 % · 0,6 s · 12° | 315° / 15° | net |  |
| Collignon | abrité, à garder à part | L'Anse du Brick | 6,0 km | 11 % · 0,6 s · 12° | 15° / 315° | net | digue ou jetée à 35 m : la houle calculée n'en tient sans doute pas compte |
| Vauville | à garder | Siouville | 9,5 km | 13 % · 0,6 s · 15° | 255° / 285° | net |  |
| Biville | à regrouper avec **Vauville** | Vauville | 2,8 km | 9 % · 0,4 s · 8° | 265° / 255° | net |  |
| Siouville | à garder (même houle, vent différent) | Diélette | 3,1 km | 3 % · 0,2 s · 3° | 285° / 320° | net | point pris de biais |
| Diélette | abrité, à garder à part | Siouville | 3,1 km | 3 % · 0,2 s · 3° | 320° / 285° | net | digue ou jetée à 197 m : la houle calculée n'en tient sans doute pas compte |
| Sciotot | à garder | Baubigny | 8,9 km | 7 % · 0,4 s · 7° | 255° / 270° | net | écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| Le Rozel | à regrouper avec **Sciotot** | Sciotot | 2,3 km | 5 % · 0,3 s · 7° | 270° / 255° | net |  |
| Surtainville | à regrouper avec **Sciotot** | Sciotot | 4,6 km | 7 % · 0,4 s · 8° | 245° / 255° | net |  |
| Baubigny | à garder | Sciotot | 8,9 km | 7 % · 0,4 s · 7° | 270° / 255° | net | écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| Hattainville | à regrouper avec **Baubigny** | Baubigny | 2,5 km | 4 % · 0,3 s · 7° | 260° / 270° | net |  |
| Carteret | à garder | Baubigny | 5,6 km | 7 % · 0,4 s · 10° | 220° / 270° | limite | point à 8 m de fond, orientation douteuse |
| Bréville-sur-Mer | à garder | Kairon | 8,9 km | 21 % · 1,4 s · 16° | 280° / 270° | net | point à 4 m de fond |
| Kairon | à garder | Carolles | 4,2 km | 12 % · 0,6 s · 8° | 270° / 275° | net | point à 4 m de fond |
| Carolles | à garder | Kairon | 4,2 km | 12 % · 0,6 s · 8° | 275° / 270° | net | point à 4 m de fond |

### Normandie : 23 spots, 20 à garder

Seuil serré : 22. Seuil large : 18. Houle seule, sans l'orientation : 16.

| Spot | Proposition | Face à | Distance | Écart de houle (hauteur · période · direction) | Orientations | Résultat | Remarques |
|---|---|---|---|---|---|---|---|
| Omaha Beach | à garder | - | - | - | 25° | - | aucun voisin à moins de 10 km |
| Arromanches | à garder | - | - | - | 5° | - |  |
| Asnelles | à regrouper avec **Arromanches** | Arromanches | 2,7 km | 4 % · 0,1 s · 3° | 350° / 5° | net | point pris de biais |
| Courseulles-sur-Mer | abrité, à garder à part | Luc-sur-Mer | 7,2 km | 13 % · 0,3 s · 13° | 5° / 30° | net | digue ou jetée à 415 m : la houle calculée n'en tient sans doute pas compte |
| Luc-sur-Mer | abrité, à garder à part | Courseulles-sur-Mer | 7,2 km | 13 % · 0,3 s · 13° | 30° / 5° | net | digue ou jetée à 545 m : la houle calculée n'en tient sans doute pas compte |
| Houlgate | à garder | Blonville-sur-Mer | 8,6 km | 14 % · 0,2 s · 17° | 330° / 320° | net | point à 8 m de fond |
| Blonville-sur-Mer | à garder | Deauville | 3,5 km | 12 % · 0,2 s · 7° | 320° / 310° | limite | point à 4 m de fond |
| Deauville | abrité, à garder à part | Trouville | 1,6 km | 8 % · 0,2 s · 4° | 310° / 305° | net | point à 4 m de fond, digue ou jetée à 516 m : la houle calculée n'en tient sans doute pas compte, écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| Sainte-Adresse | à garder (même houle, vent différent) | Le Havre | 1,9 km | 9 % · 0,2 s · 6° | 225° / 250° | net |  |
| Trouville | abrité, à garder à part | Deauville | 1,6 km | 8 % · 0,2 s · 4° | 305° / 310° | net | point à 4 m de fond, digue ou jetée à 470 m : la houle calculée n'en tient sans doute pas compte, écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| Le Havre | abrité, à garder à part | Sainte-Adresse | 1,9 km | 9 % · 0,2 s · 6° | 250° / 225° | net | digue ou jetée à 449 m : la houle calculée n'en tient sans doute pas compte |
| Antifer | abrité, à garder à part | Étretat | 7,8 km | 21 % · 1,2 s · 18° | 265° / 315° | net | digue ou jetée à 341 m : la houle calculée n'en tient sans doute pas compte |
| Étretat | à garder | Yport | 8,3 km | 12 % · 0,5 s · 11° | 315° / 355° | net |  |
| Vaucottes | à regrouper avec **Yport** | Yport | 1,3 km | 4 % · 0,2 s · 4° | 340° / 355° | net |  |
| Yport | à garder (même houle, vent différent) | Fécamp | 4,7 km | 10 % · 0,4 s · 9° | 355° / 305° | net |  |
| Fécamp | abrité, à garder à part | Yport | 4,7 km | 10 % · 0,4 s · 9° | 305° / 355° | net | orientation douteuse, digue ou jetée à 519 m : la houle calculée n'en tient sans doute pas compte |
| Les Petites Dalles | à garder | - | - | - | 315° | - | aucun voisin à moins de 10 km |
| Saint-Aubin-sur-Mer | à garder | - | - | - | 345° | - |  |
| Quiberville | à regrouper avec **Saint-Aubin-sur-Mer** | Saint-Aubin-sur-Mer | 3,9 km | 4 % · 0,2 s · 4° | 340° / 345° | net |  |
| Pourville | à garder | Dieppe | 4,9 km | 5 % · 0,2 s · 5° | 345° / 355° | net | point pris de biais, écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| Dieppe | abrité, à garder à part | Pourville | 4,9 km | 5 % · 0,2 s · 5° | 355° / 345° | net | point pris de biais, orientation douteuse, digue ou jetée à 242 m : la houle calculée n'en tient sans doute pas compte, écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| Berneval | à garder | Dieppe | 8,1 km | 5 % · 0,5 s · 8° | 335° / 355° | net | écart sous le seuil, mais gardé : il représente des voisins qui, eux, diffèrent, ou un spot différent les sépare |
| Le Tréport | abrité, à garder à part | - | - | - | 330° | - | digue ou jetée à 294 m : la houle calculée n'en tient sans doute pas compte |

### Hauts-de-France : 13 spots, 9 à garder

Seuil serré : 13. Seuil large : 7. Houle seule, sans l'orientation : 9.

| Spot | Proposition | Face à | Distance | Écart de houle (hauteur · période · direction) | Orientations | Résultat | Remarques |
|---|---|---|---|---|---|---|---|
| Bray-Dunes | à garder | Malo-les-Bains | 8,6 km | 21 % · 0,3 s · 16° | 335° / 350° | net | point pris de biais |
| Leffrinckoucke | à regrouper avec **Bray-Dunes** | Bray-Dunes | 4,9 km | 9 % · 0,1 s · 7° | 340° / 335° | net |  |
| Malo-les-Bains | à garder | Bray-Dunes | 8,6 km | 21 % · 0,3 s · 16° | 350° / 335° | net |  |
| Petit-Fort-Philippe | à garder | - | - | - | 320° | - | aucun voisin à moins de 10 km |
| Wissant | à garder | Cap Gris-Nez | 5,7 km | 11 % · 0,4 s · 14° | 315° / 305° | net |  |
| Cap Gris-Nez | à garder | Wissant | 5,7 km | 11 % · 0,4 s · 14° | 305° / 315° | net |  |
| Wimereux | à garder (même houle, vent différent) | Le Portel | 6,7 km | 4 % · 0,2 s · 4° | 310° / 280° | net |  |
| Le Portel | à garder (même houle, vent différent) | Wimereux | 6,7 km | 4 % · 0,2 s · 4° | 280° / 310° | net |  |
| Équihen-Plage | à regrouper avec **Le Portel** | Le Portel | 4,9 km | 5 % · 0,2 s · 6° | 260° / 280° | net |  |
| Hardelot | à regrouper avec **Le Portel** | Le Portel | 8,3 km | 6 % · 0,3 s · 7° | 270° / 280° | net |  |
| Berck | à garder | - | - | - | 280° | - | point à 8 m de fond, aucun voisin à moins de 10 km |
| Ault | à garder | - | - | - | 305° | - | point à 8 m de fond |
| Mers-les-Bains | à regrouper avec **Ault** | Ault | 6,2 km | 7 % · 0,2 s · 4° | 320° / 305° | net | point pris de biais |

### Languedoc-Roussillon : 13 spots, 11 à garder

Seuil serré : 13. Seuil large : 10. Houle seule, sans l'orientation : 9.

| Spot | Proposition | Face à | Distance | Écart de houle (hauteur · période · direction) | Orientations | Résultat | Remarques |
|---|---|---|---|---|---|---|---|
| Canet-Plage | à garder | - | - | - | 95° | - | aucun voisin à moins de 10 km |
| Leucate-Plage | à garder | - | - | - | 100° | - | aucun voisin à moins de 10 km |
| Le Racou | abrité, à garder à part | - | - | - | 40° | - | digue ou jetée à 334 m : la houle calculée n'en tient sans doute pas compte |
| Port-la-Nouvelle | abrité, à garder à part | - | - | - | 125° | - | digue ou jetée à 521 m : la houle calculée n'en tient sans doute pas compte |
| Les Chalets | à garder | - | - | - | 115° | - | aucun voisin à moins de 10 km |
| Le Môle (Cap d'Agde) | à garder | - | - | - | 125° | - |  |
| La Roquille | à regrouper avec **Le Môle (Cap d'Agde)** | Le Môle (Cap d'Agde) | 0,6 km | 7 % · 0,1 s · 5° | 115° / 125° | net |  |
| La Fontaine | abrité, à garder à part | Le Lazaret | 1,0 km | 6 % · 0,1 s · 5° | 120° / 195° | net | digue ou jetée à 70 m : la houle calculée n'en tient sans doute pas compte |
| Le Lazaret | abrité, à garder à part | La Fontaine | 1,0 km | 6 % · 0,1 s · 5° | 195° / 120° | net | digue ou jetée à 56 m : la houle calculée n'en tient sans doute pas compte |
| Palavas | à garder | - | - | - | 150° | - | orientation douteuse |
| Carnon | à regrouper avec **Palavas** | Palavas | 3,0 km | 7 % · 0,1 s · 4° | 160° / 150° | net |  |
| La Grande-Motte | abrité, à garder à part | Le Boucanet | 3,7 km | 6 % · 0,1 s · 4° | 195° / 220° | net | digue ou jetée à 445 m : la houle calculée n'en tient sans doute pas compte |
| Le Boucanet | à garder (même houle, vent différent) | La Grande-Motte | 3,7 km | 6 % · 0,1 s · 4° | 220° / 195° | net | point pris de biais |

### Provence : 11 spots, 10 à garder

Seuil serré : 11. Seuil large : 7. Houle seule, sans l'orientation : 8.

| Spot | Proposition | Face à | Distance | Écart de houle (hauteur · période · direction) | Orientations | Résultat | Remarques |
|---|---|---|---|---|---|---|---|
| Les Saintes-Maries-de-la-Mer | abrité, à garder à part | - | - | - | 150° | - | digue ou jetée à 59 m : la houle calculée n'en tient sans doute pas compte |
| Les Arnettes | à garder | Le Verdon (Martigues) | 0,9 km | 12 % · 0,4 s · 13° | 200° / 215° | limite |  |
| Carro | à garder | Le Verdon (Martigues) | 0,7 km | 17 % · 0,5 s · 9° | 165° / 215° | net |  |
| Le Verdon (Martigues) | à garder | Les Arnettes | 0,9 km | 12 % · 0,4 s · 13° | 215° / 200° | limite |  |
| La Couronne | à garder | Le Verdon (Martigues) | 0,7 km | 15 % · 0,2 s · 7° | 170° / 215° | limite |  |
| Sausset | à regrouper avec **La Couronne** | La Couronne | 4,7 km | 11 % · 0,2 s · 8° | 190° / 170° | limite |  |
| Le Rouet | à garder | La Couronne | 9,5 km | 27 % · 0,6 s · 7° | 170° / 170° | net |  |
| La Pointe Rouge | à garder (même houle, vent différent) | Bonneveine | 1,0 km | 5 % · 0,1 s · 5° | 310° / 265° | net |  |
| Le Prado | abrité, à garder à part | Bonneveine | 1,0 km | 7 % · 0,1 s · 7° | 230° / 265° | net | digue ou jetée à 240 m : la houle calculée n'en tient sans doute pas compte |
| Bonneveine | à garder (même houle, vent différent) | La Pointe Rouge | 1,0 km | 5 % · 0,1 s · 5° | 265° / 310° | net | orientation douteuse |
| Le Liouquet | à garder | - | - | - | 200° | - | aucun voisin à moins de 10 km |

### Côte d'Azur : 26 spots, 25 à garder

Seuil serré : 26. Seuil large : 25. Houle seule, sans l'orientation : 25.

| Spot | Proposition | Face à | Distance | Écart de houle (hauteur · période · direction) | Orientations | Résultat | Remarques |
|---|---|---|---|---|---|---|---|
| Le Cap Saint-Louis | à garder | Les Lecques | 1,2 km | 18 % · 0,2 s · 18° | 195° / 230° | net |  |
| Les Lecques | abrité, à garder à part | La Madrague (Saint-Cyr-sur-Mer) | 1,0 km | 14 % · 0,1 s · 12° | 230° / 275° | net | digue ou jetée à 529 m : la houle calculée n'en tient sans doute pas compte |
| La Madrague (Saint-Cyr-sur-Mer) | à garder | Les Lecques | 1,0 km | 14 % · 0,1 s · 12° | 275° / 230° | net |  |
| Renécros | abrité, à garder à part | Les Lecques | 6,7 km | 30 % · 0,3 s · 10° | 235° / 230° | net | orientation douteuse, digue ou jetée à 96 m : la houle calculée n'en tient sans doute pas compte |
| La Coudoulière | abrité, à garder à part | Bonnegrâce | 1,4 km | 18 % · 0,3 s · 26° | 230° / 245° | net | digue ou jetée à 131 m : la houle calculée n'en tient sans doute pas compte |
| Bonnegrâce | à garder | La Coudoulière | 1,4 km | 18 % · 0,3 s · 26° | 245° / 230° | net |  |
| Brutal Beach | à regrouper avec **Bonnegrâce** | Bonnegrâce | 0,3 km | 4 % · 0,1 s · 7° | 255° / 245° | limite |  |
| Les Sablettes | à garder | Le Mourillon | 5,1 km | 79 % · 0,8 s · 32° | 185° / 185° | net |  |
| Le Mourillon | abrité, à garder à part | Les Sablettes | 5,1 km | 79 % · 0,8 s · 32° | 185° / 185° | net | digue ou jetée à 523 m : la houle calculée n'en tient sans doute pas compte |
| L'Almanarre | à garder | L'Ayguade | 5,0 km | 115 % · 1,7 s · 104° | 235° / 135° | net |  |
| L'Ayguade | à garder | L'Almanarre | 5,0 km | 115 % · 1,7 s · 104° | 135° / 235° | net |  |
| Le Lavandou | abrité, à garder à part | Cavalière | 5,4 km | 52 % · 0,6 s · 48° | 120° / 185° | net | digue ou jetée à 452 m : la houle calculée n'en tient sans doute pas compte |
| Cavalière | à garder | Cavalaire | 8,9 km | 38 % · 0,7 s · 39° | 185° / 115° | net |  |
| Cavalaire | à garder | Cavalière | 8,9 km | 38 % · 0,7 s · 39° | 115° / 185° | net |  |
| La Nartelle | à garder | - | - | - | 85° | - | aucun voisin à moins de 10 km |
| Pampelonne | à garder | - | - | - | 90° | - | aucun voisin à moins de 10 km |
| Fréjus-Plage | abrité, à garder à part | - | - | - | 165° | - | digue ou jetée à 104 m : la houle calculée n'en tient sans doute pas compte |
| La Napoule | abrité, à garder à part | Aérospatiale | 1,9 km | 18 % · 0,2 s · 8° | 110° / 150° | net | digue ou jetée à 233 m : la houle calculée n'en tient sans doute pas compte |
| Aérospatiale | abrité, à garder à part | La Napoule | 1,9 km | 18 % · 0,2 s · 8° | 150° / 110° | net | digue ou jetée à 293 m : la houle calculée n'en tient sans doute pas compte |
| Palm Beach | à garder | Gazagnaire | 0,5 km | 13 % · 0,3 s · 35° | 135° / 120° | net |  |
| Gazagnaire | abrité, à garder à part | La Napoule | 7,9 km | 27 % · 0,9 s · 27° | 120° / 110° | net | digue ou jetée à 12 m : la houle calculée n'en tient sans doute pas compte |
| La Salis | à garder | Villeneuve-Loubet | 6,5 km | 35 % · 0,5 s · 37° | 35° / 115° | net |  |
| Villeneuve-Loubet | abrité, à garder à part | Le Cros-de-Cagnes | 4,4 km | 44 % · 0,6 s · 33° | 115° / 180° | net | digue ou jetée à 369 m : la houle calculée n'en tient sans doute pas compte |
| Le Cros-de-Cagnes | à garder | Saint-Laurent-du-Var | 2,0 km | 19 % · 0,7 s · 14° | 180° / 170° | net |  |
| Saint-Laurent-du-Var | abrité, à garder à part | Le Cros-de-Cagnes | 2,0 km | 19 % · 0,7 s · 14° | 170° / 180° | net | digue ou jetée à 122 m : la houle calculée n'en tient sans doute pas compte |
| Villefranche-sur-Mer | à garder | - | - | - | 225° | - | orientation douteuse, aucun voisin à moins de 10 km |

### Corse : 30 spots, 29 à garder

Seuil serré : 30. Seuil large : 28. Houle seule, sans l'orientation : 29.

| Spot | Proposition | Face à | Distance | Écart de houle (hauteur · période · direction) | Orientations | Résultat | Remarques |
|---|---|---|---|---|---|---|---|
| Farinole | à garder | La Roya | 8,1 km | 120 % · 1,5 s · 52° | 285° / 0° | net |  |
| Grisgione | à garder | L'Arinella | 7,0 km | 26 % · 0,3 s · 20° | 95° / 85° | net |  |
| La Roya | à garder | Farinole | 8,1 km | 120 % · 1,5 s · 52° | 0° / 285° | net |  |
| L'Arinella | à garder | Grisgione | 7,0 km | 26 % · 0,3 s · 20° | 85° / 95° | net |  |
| L'Ostriconi | à garder | Lozari | 4,2 km | 38 % · 0,5 s · 21° | 300° / 335° | net |  |
| Lozari | à garder | L'Ostriconi | 4,2 km | 38 % · 0,5 s · 21° | 335° / 300° | net |  |
| Bodri | à regrouper avec **Algajola** | Algajola | 3,5 km | 7 % · 0,2 s · 9° | 320° / 300° | limite |  |
| Algajola | à garder | - | - | - | 300° | - |  |
| Calvi | à garder | - | - | - | 0° | - | aucun voisin à moins de 10 km |
| Galéria | à garder | - | - | - | 15° | - | aucun voisin à moins de 10 km |
| Arone | à garder | Peru | 6,8 km | 31 % · 0,6 s · 16° | 210° / 245° | net |  |
| Peru | à garder | Arone | 6,8 km | 31 % · 0,6 s · 16° | 245° / 210° | net |  |
| Sagone | à garder | Peru | 9,3 km | 52 % · 0,3 s · 32° | 225° / 245° | net |  |
| Le Liamone | à garder | Lava | 9,8 km | 28 % · 0,4 s · 9° | 270° / 225° | net |  |
| Lava | à garder | Le Liamone | 9,8 km | 28 % · 0,4 s · 9° | 225° / 270° | net |  |
| Capo di Feno | à garder | Lava | 7,1 km | 48 % · 0,6 s · 15° | 250° / 225° | net |  |
| Le Ricanto | à garder | Marinella (Ajaccio) | 8,5 km | 12 % · 0,6 s · 15° | 220° / 160° | net |  |
| Marinella (Ajaccio) | à garder | Le Ricanto | 8,5 km | 12 % · 0,6 s · 15° | 160° / 220° | net |  |
| Travo | à garder | - | - | - | 115° | - | aucun voisin à moins de 10 km |
| Ruppione | à garder | Le Ricanto | 9,9 km | 62 % · 1,2 s · 38° | 245° / 220° | net |  |
| Tarco | à garder | Pinarello | 8,5 km | 77 % · 0,4 s · 19° | 90° / 65° | net |  |
| Cupabia | à garder | - | - | - | 235° | - | aucun voisin à moins de 10 km |
| Pinarello | à garder | Tarco | 8,5 km | 77 % · 0,4 s · 19° | 65° / 90° | net |  |
| Arena Bianca | à garder | Portigliolo | 2,7 km | 25 % · 0,3 s · 7° | 325° / 290° | net |  |
| Capu Laurosu | à garder | Portigliolo | 1,5 km | 19 % · 0,3 s · 9° | 285° / 290° | net |  |
| Portigliolo | à garder | Capu Laurosu | 1,5 km | 19 % · 0,3 s · 9° | 290° / 285° | net |  |
| Campomoro | à garder | Arena Bianca | 8,0 km | 146 % · 0,7 s · 71° | 20° / 325° | net |  |
| Tizzano | à garder | Roccapina | 8,1 km | 71 % · 1,3 s · 51° | 240° / 180° | net | orientation douteuse |
| Roccapina | à garder | Tizzano | 8,1 km | 71 % · 1,3 s · 51° | 180° / 240° | net |  |
| La Tonnara | à garder | - | - | - | 280° | - | aucun voisin à moins de 10 km |
