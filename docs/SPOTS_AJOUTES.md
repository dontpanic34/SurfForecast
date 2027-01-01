# Spots ajoutés le 31 décembre 2026

86 spots ajoutés (positions et trait de côte : IGN). Liste de départ : branche `claude/elegant-franklin-gjwm1y`, `docs/spots-liste.json`.

Les tables ci-dessous donnent les valeurs après la correction du 31 décembre. « vérifiée » = position approchée à l'origine, gardée car sur la bonne plage ; « déplacée » = voir la section suivante ; « (photo) » = orientation lue sur la photo, le trait de côte étant faussé par une jetée ou une embouchure.

## Doublons retirés (31 décembre 2026) : 403 → 393 spots en France

Accord du propriétaire, d'après le tri à quatre critères (`docs/TRI_SPOTS.md`, branche `claude/elegant-franklin-gjwm1y`). Ces 10 spots, ajoutés le jour même, n'ont jamais été dans une version publiée ; ils restent cités dans les tables plus bas, qui gardent l'historique. Total par région aujourd'hui : Gironde 22, Landes 34, Charente-Maritime 26, Vendée 27, les autres sans changement.

| Retiré | Voisin gardé |
|---|---|
| Lacanau Sud | Lacanau |
| La Garonne | Le Truc Vert |
| L'Horizon | Le Truc Vert |
| Biscarrosse Plage Nord | Biscarrosse |
| Biscarrosse Plage Sud | Biscarrosse |
| Cap de l'Homy | Vielle-Saint-Girons |
| La Lette Blanche | Arnaoutchot (Arna) |
| Soustons Plage | Les Sablères |
| Les Allassins | Vert Bois |
| Les Conches | Longeville |

## Correction des positions et des orientations (31 décembre 2026)

Les 403 spots de France ont été mesurés sur le trait de côte de l'IGN (`limite_terre_mer`, haut de plage) sur 300 m, 600 m, 1,2 km et 2,4 km, puis regardés un par un sur la photo aérienne. 98 spots déplacés, 109 orientations changées (scripts : `scripts/spots/`).

- Orientation = direction que regarde la plage, arrondie à 5°, sur 1,2 km (300 à 600 m pour une anse) ; changée quand l'écart est d'environ 5° ou plus. L'orientation compte pour le vent sur la vague : pointe = milieu entre ses deux versants ; anse fermée = axe de son ouverture ; plage près d'une jetée = portion sans ouvrage.
- Position : point ramené au haut de la plage quand il était dans les terres, dans l'eau ou sur une autre plage. Un point déjà sur la bonne plage n'a pas bougé.

### Incertain, valeur la mieux appuyée par la photo gardée
- Belharra (315°) et Les Alcyons : récifs, le trait de côte ne dit rien. Chassiron (310°), Cap Gris-Nez (315°) et La Pointe du Cap Ferret (205°) : pointes, milieu des deux versants.
- La Barre d'Étel (225°) : embouchure ; direction moyenne des plages de part et d'autre. La Barre (Anglet, 295°), L'Estacade (285°) : jetées.
- Porspoder (Penfoul, 320°), Renécros (265°), La Napoule (150°) : anses fermées, axe de l'ouverture.
- Le Lazaret (195°) et Palavas (150°) : ouvrages et courbe, les mesures vont de 190 à 250° et de 135 à 180° ; valeurs gardées.
- Le Ris (320°), Morgat (105°), Le Trez-Hir (105°), La Mine (235°), La Fontaine (140°) : plages courbes, 10° de marge selon l'endroit.
- Saint-Tugen et Cabestan sont sur la même plage (Trez Goarem) : Saint-Tugen à l'ouest, Cabestan à l'est.
- Le Cap Ferret : plage océane au droit de l'ancien point, au sud de L'Horizon.

### Spots déplacés

| Spot | Déplacement | Orientation |
|---|---|---|
| Les Dunes | 6182 m | 250° |
| Hourtin | 4263 m | 275° |
| Siouville | 2630 m | 285° |
| Sainte-Barbe | 1563 m | 235° → 240° |
| Tronoën | 1541 m | 260° |
| Dieppe | 1258 m | 355° → 325° |
| L'Amélie | 1251 m | 295° → 290° |
| La Barre d'Étel | 1162 m | 225° |
| Le Cap Ferret | 1115 m | 275° → 265° |
| Saint-Tugen | 1045 m | 210° → 225° |
| L'Aubraie | 970 m | 260° |
| Chassiron | 937 m | 330° → 310° |
| Parée Préneau | 922 m | 225° |
| Lesconil | 872 m | 160° → 195° |
| La Sauzaie | 871 m | 230° → 240° |
| Carteret | 834 m | 220° → 205° |
| La Couronne | 822 m | 170° |
| La Palue | 709 m | 270° → 260° |
| Le Grand Crohot | 563 m | 280° |
| Penhors | 548 m | 225° |
| Le Ris | 499 m | 320° |
| La Pointe du Cap Ferret | 495 m | 205° |
| Grand-Village | 489 m | 255° → 260° |
| Kersiguénou | 459 m | 270° → 240° |
| Les Grenettes | 435 m | 225° |
| La Barre | 424 m | 295° |
| Marinella (Ajaccio) | 424 m | 160° |
| Remember | 403 m | 275° |
| Les Kaolins | 398 m | 235° → 230° |
| Cabestan | 366 m | 225° |
| Sables-d'Or-les-Pins | 362 m | 345° → 0° |
| Le Sillon | 361 m | 335° |
| Porsmoguer | 359 m | 240° → 245° |
| Biscarrosse | 355 m | 275° |
| Sainte-Anne-la-Palud | 345 m | 260° |
| Rochebonne | 343 m | 305° |
| Le Trez-Hir | 335 m | 125° → 105° |
| Moguériec | 334 m | 340° → 355° |
| Porz Naye | 320 m | 0° → 350° |
| La Salie | 319 m | 260° → 255° |
| Blancs Sablons | 314 m | 290° → 305° |
| Fécamp | 314 m | 305° → 300° |
| Seignosse | 313 m | 270° → 275° |
| Le Truc Vert | 311 m | 275° |
| Villefranche-sur-Mer | 311 m | 225° |
| Morgat | 304 m | 125° → 105° |
| Petit-Fort-Philippe | 304 m | 320° |
| Saint-Trojan | 303 m | 260° |
| Tizzano | 302 m | 240° → 265° |
| Jard-sur-Mer | 300 m | 190° |
| La Conche des Baleines | 297 m | 340° |
| La Baie d'Écalgrain | 295 m | 265° |
| Canet-Plage | 295 m | 95° |
| Le Gurp | 290 m | 280° → 285° |
| La Sud | 288 m | 285° → 290° |
| Baubigny | 284 m | 270° |
| Algajola | 284 m | 300° → 305° |
| Anglet | 282 m | 300° |
| Carcans | 280 m | 275° |
| Plovan | 275 m | 245° |
| Quiberville | 269 m | 340° |
| Houlgate | 266 m | 330° |
| Pampelonne | 252 m | 90° |
| Le Dossen | 251 m | 275° → 265° |
| Diélette | 242 m | 320° |
| Le Cros-de-Cagnes | 242 m | 180° |
| Penthièvre (l'isthme) | 238 m | 265° → 260° |
| La Hoguette | 236 m | 320° → 325° |
| La Mine | 234 m | 205° → 235° |
| Men-Dû | 232 m | 160° → 175° |
| Guéthary | 229 m | 325° |
| Le Ricanto | 223 m | 220° → 225° |
| Saint-Jean-de-Luz | 221 m | 325° |
| Trez-Bellec | 221 m | 240° |
| La Cotinière | 219 m | 225° |
| Portigliolo | 216 m | 290° |
| Valentin | 213 m | 215° |
| Pourville | 211 m | 345° |
| Suscinio | 209 m | 170° |
| Caroual | 209 m | 315° |
| Capbreton | 203 m | 300° → 285° |
| Malo-les-Bains | 203 m | 350° |
| Les Boulassiers | 195 m | 45° |
| Pinarello | 190 m | 65° → 70° |
| Galéria | 188 m | 15° → 10° |
| Lacanau | 185 m | 275° |
| Lozari | 184 m | 335° → 330° |
| Berneval | 177 m | 335° |
| Biarritz | 170 m | 315° → 320° |
| La Govelle | 168 m | 220° → 235° |
| Le Verdon | 166 m | 285° → 275° |
| Kairon | 161 m | 270° |
| Milady | 153 m | 300° |
| Tresmeur | 152 m | 245° → 235° |
| Pontaillac | 142 m | 235° → 215° |
| Notre Dame | 122 m | 270° → 290° |
| Renécros | 111 m | 235° → 265° |
| La Napoule | 101 m | 110° → 150° |

### Orientations changées sans déplacement

| Spot | Avant | Après |
|---|---|---|
| Pors Théolen | 0° | 325° |
| La Roya | 0° | 35° |
| Wimereux | 310° | 280° |
| La Courance | 160° | 185° |
| Toulhars | 130° | 155° |
| Porspoder | 300° | 320° |
| L'Anse du Brick | 315° | 335° |
| Le Tréport | 330° | 310° |
| La Fontaine | 120° | 140° |
| Les Arnettes | 200° | 220° |
| Sagone | 225° | 205° |
| L'Uhabia | 335° | 315° |
| Royan Grande Plage | 215° | 230° |
| La Falaise | 240° | 225° |
| Véryac'h | 165° | 180° |
| Le Racou | 40° | 55° |
| Le Verdon (Martigues) | 215° | 200° |
| Bonneveine | 265° | 280° |
| Gazagnaire | 120° | 105° |
| Lava | 225° | 240° |
| Arena Bianca | 325° | 310° |
| Vieux-Boucau | 270° | 280° |
| La Petite Chambre d'Amour | 310° | 300° |
| Cenitz | 325° | 315° |
| Hendaye | 340° | 350° |
| Le Phare | 200° | 190° |
| Préfailles | 215° | 225° |
| Gâvres | 180° | 170° |
| La Grève Blanche | 350° | 0° |
| Goas Lagorn | 255° | 265° |
| Étretat | 315° | 305° |
| Yport | 355° | 5° |
| Cap Gris-Nez | 305° | 315° |
| Mers-les-Bains | 320° | 310° |
| Port-la-Nouvelle | 125° | 115° |
| Le Cap Saint-Louis | 195° | 185° |
| La Madrague (Saint-Cyr-sur-Mer) | 275° | 285° |
| Campomoro | 20° | 10° |
| Le Liamone | 270° | 260° |
| Soulac | 305° | 300° |
| Moliets | 290° | 285° |
| La Gravière | 270° | 275° |
| Le Club | 300° | 295° |
| Grignon | 205° | 200° |
| Les Sables Vignier | 265° | 270° |
| Riez | 240° | 235° |
| Sion | 265° | 270° |
| La Parée | 245° | 250° |
| La Tranche-sur-Mer | 170° | 165° |
| L'Ermitage | 265° | 260° |
| Kerhillio | 245° | 240° |
| Pentrez | 240° | 245° |
| Le Vougot | 315° | 310° |
| Keremma | 345° | 350° |
| Primel-Trégastel | 25° | 30° |
| Saint-Efflam | 10° | 5° |
| Trestraou | 15° | 10° |
| Longchamp | 340° | 335° |
| Les Chalets | 115° | 120° |
| L'Ayguade | 135° | 130° |
| L'Ostriconi | 300° | 295° |
| Roccapina | 180° | 185° |
| Trouville | 305° | 310° |
| Calvi | 0° | 355° |

## Deuxième ajout du 31 décembre : toute la liste (403 spots en France)

Liste de départ : branche `claude/elegant-franklin-gjwm1y`, `docs/spots-france-ajout.json` (352 entrées, noms et positions seulement). 276 spots ajoutés, 76 entrées déjà dans l'appli.
Positions : celles de la liste. Orientations : même méthode (limite terre-mer « plus hautes eaux » de l'IGN, sur 1,2 km et 2,5 km). Contrôle sur les 127 spots précédents : écart médian 5°, 102 sur 111 à 20° près. Toutes les nouvelles ont été regardées sur la photo aérienne.

| Région | Ajoutés | Total |
|---|---|---|
| Gironde | 7 | 25 |
| Landes | 5 | 39 |
| Pays Basque | 16 | 35 |
| Charente-Maritime | 17 | 27 |
| Vendée | 15 | 28 |
| Loire-Atlantique | 8 | 10 |
| Morbihan | 14 | 23 |
| Finistère Sud | 29 | 36 |
| Finistère Nord | 18 | 22 |
| Côtes-d'Armor | 15 | 18 |
| Ille-et-Vilaine | 7 | 7 |
| Manche | 15 | 17 |
| Normandie | 22 | 23 |
| Hauts-de-France | 12 | 13 |
| Languedoc-Roussillon | 12 | 13 |
| Provence | 10 | 11 |
| Côte d'Azur | 24 | 26 |
| Corse | 30 | 30 |
| **Total** | **276** | **403** |

### Orientations et positions douteuses
Toutes reprises dans la correction du 31 décembre (première section) ; ce qui reste incertain y est listé.

### Doublons douteux, non ajoutés
Même nom qu'un spot de l'appli, mais à plus de 250 m. Distances d'avant la correction du 31 décembre, qui a recalé les points mal placés.

- **La position de la liste est sans doute meilleure** (déplacés) : Siouville (2,6 km), Saint-Tugen (1,2 km), Tronoën (1,7 km), Hourtin / Hourtin-Plage (4,3 km).
- **Peut-être deux endroits différents** : Les Dunes à Brétignolles (6,2 km), Kerhillio (3,5 km), Le Verdon-sur-Mer / Le Verdon (2,9 km), La Côte Sauvage (2,6 km), Sainte-Barbe à Plouharnel (1,6 km), Hendaye Plage (1 km), L'Aubraie (960 m), Chassiron (940 m), La Sauzaie (870 m), Saint-Gilles (750 m), Le Dossen (740 m), La Palue (680 m).
- **Très probablement le même** (270 à 550 m) : La Piste, La Lette Blanche, Lespecier, La Govelle, Les Boulassiers, Parlementia, Erretegia, Erromardie, Pors Carn, La Côte des Basques, Les Sablettes, La Barre, La Tranche, Penthièvre, La Grande Plage de Gâvres, Les Grenettes, Penhors, Blancs Sablons.

### Ajoutés bien qu'à moins de 600 m d'un autre (noms différents)
Le Lizay (Petit Bec), Port Blanc et Port Bara (Quiberon), Les Alcyons (Guéthary), Les Corsaires (Marinella), Les Dunes d'Anglet (Les Cavaliers), La Petite Chambre d'Amour (Le Club), Miramar (La Grande Plage), Les Sablères (Vieux-Boucau), Lacanau Sud (Lacanau), La Roquille (Le Môle).

# Premier ajout (86 spots)

## Gironde

| Spot | Orientation | Position | Repère IGN |
|---|---|---|---|
| La Chambrette | 30° (photo) | bonne | Plage de la Chambrette |
| Le Pin Sec | 280° | bonne | Plage Surveillée du Pin Sec |
| Super Sud (Lacanau) | 275° | bonne | Plage Super Sud |
| La Garonne | 275° | bonne | Plage de la Garonne |

Non placés : Cap Ferret - le chenal, Le Pélican Mort.

## Landes

| Spot | Orientation | Position | Repère IGN |
|---|---|---|---|
| Le Vivier | 280° | bonne | Plage du Vivier |
| Biscarrosse Plage Nord | 275° | bonne | Plage Nord |
| Biscarrosse Plage Sud | 275° | bonne | Plage Sud |
| Lespecier | 280° | bonne | Plage de Lespécier |
| Cap de l'Homy | 280° | bonne | Plage du Cap de l'Homy |
| Arnaoutchot (Arna) | 280° | bonne | Plage d'Arnaoutchot (Naturiste) |
| La Lette Blanche | 285° | bonne | Plage de la Lette Blanche |
| Vieux-Boucau | 280° | vérifiée | Plage Centrale |
| Soustons Plage | 280° (photo) | bonne | Plage de Soustons |
| Les Casernes | 280° | bonne | Plage des Casernes |
| Le Penon | 280° | bonne | Plage du Penon |
| Les Bourdaines | 275° | bonne | Plage des Bourdaines |
| Les Estagnots | 275° (photo) | bonne | Plage des Estagnots |
| Les Culs Nus | 275° (photo) | bonne | Plage des Culs Nus |
| La Gravière | 275° | bonne | Plage de la Gravière |
| La Centrale | 290° | bonne | Plage Centrale |
| La Sud | 290° | bonne | Plage Sud |
| Notre Dame | 290° | déplacée | Plage Notre-Dame, à Capbreton |
| L'Estacade | 285° (photo) | bonne | Plage de l'Estacade |
| Le Prévent | 285° | bonne | Plage du Prévent |
| Santosha | 285° | bonne | Plage Santocha (IGN) |
| La Piste (VVF) | 290° | bonne | Plage de la Piste |
| Les Océanides | 290° | bonne | Plage des Océanides |
| Labenne Océan | 295° | bonne | Plage de Labenne |
| La Digue (Tarnos) | 300° (photo) | bonne | Plage de la Digue |

Non placés : La Nord, La Pointe, Ondres Plage.

## Pays basque

| Spot | Orientation | Position | Repère IGN |
|---|---|---|---|
| La Barre | 295° (photo) | déplacée | Parking de la Barre |
| Les Cavaliers | 290° | bonne | les Cavaliers |
| Marinella | 300° | bonne | Marinella |
| Les Sables d'Or | 300° | bonne | les Sables d'Or |
| Le Club | 295° | bonne | Plage du Club |
| La Grande Plage | 320° | bonne | Grande Plage |
| La Côte des Basques | 290° | bonne | Plage de la Côte des Basques |
| Erretegia | 305° | bonne | Plage d'Erretegia |
| Parlementia | 325° | bonne | Plage de Parlementia |
| Lafitenia | 310° | bonne | Plage de Lafiténia |
| Erromardie | 330° | bonne | Plage d'Erromardie |

Non placés : Le VVF (Anglet), Belharra.

## Charente-Maritime

| Spot | Orientation | Position | Repère IGN |
|---|---|---|---|
| Petit Bec | 315° | bonne | Plage du Petit Bec |
| Les Grenettes | 225° | déplacée | lieu-dit les Grenettes |
| Chef de Baie | 195° | bonne | Plage de Chef de Baie |
| Chassiron | 310° | déplacée | Chassiron |
| Les Boulassiers | 45° | déplacée | les Boulassiers |
| Les Huttes | 245° | bonne | Plage des Huttes |
| La Cotinière | 225° (photo) | déplacée | quartier de la Cotinière |
| Pointe Espagnole | 290° | bonne | Plage de la Pointe Espagnole |
| La Côte Sauvage | 265° | bonne | Plage la Bouverie- la Côte Sauvage |
| Royan Grande Plage | 230° | vérifiée | Plage de la Grande Conche |

Non placés : Le Lizay, La Couarde, Vert Bois / Les Allassins, Saint-Trojan.

## Vendée

| Spot | Orientation | Position | Repère IGN |
|---|---|---|---|
| Parée Préneau | 225° | déplacée | la Parée Préneau |
| Sion | 270° | vérifiée | Plage de Sion |
| Les Dunes | 250° | déplacée | Notre-Dame des Dunes |
| La Sauzaie | 240° | déplacée | la Sauzaie |
| Sauveterre | 250° | bonne | Plage de Sauveterre |
| L'Aubraie | 260° (photo) | déplacée | l'Aubraie |
| Le Veillon | 220° | bonne | Plage du Veillon |
| Les Conches | 240° | bonne | Plage des Conches |

Non placés : L'Embarcadère, L'Ermitage.

## Loire-Atlantique

| Spot | Orientation | Position | Repère IGN |
|---|---|---|---|
| La Govelle | 235° | déplacée | la Govelle |
| La Courance | 185° | bonne | Plage de la Courance |

## Morbihan

| Spot | Orientation | Position | Repère IGN |
|---|---|---|---|
| La Falaise | 225° | bonne | Plage de la Falaise |
| Le Loch | 230° | bonne | plage du Loch |
| Les Moules (Fort-Bloqué) | 250° | vérifiée | Plage du Fort Bloqué |
| Kerhillio | 240° | bonne | Plage de Kerhillio |
| Sainte-Barbe | 240° | déplacée | Sainte-Barbe |
| Penthièvre (l'isthme) | 260° | déplacée | Penthièvre |
| Donnant (Belle-Île) | 255° | bonne | Plage de Donnant |

Non placés : Port Blanc.

## Finistère

| Spot | Orientation | Position | Repère IGN |
|---|---|---|---|
| Le Dossen | 265° | déplacée | Dossen |
| Les Sables Blancs | 325° (photo) | bonne | Plage des Sables Blancs |
| Blancs Sablons | 305° | déplacée | les Blancs Sablons |
| La Palue | 260° | déplacée | la Palue |
| Saint-Tugen | 225° | déplacée | Saint-Tugen |
| Penhors | 225° | déplacée | Penhors |
| Tronoën | 260° | déplacée | Tronoën |
| Pors Carn | 305° (photo) | bonne | Plage de Porzh Karn |

Non placés : Plovan, Baie des Trépassés.

## Côtes-d'Armor

| Spot | Orientation | Position | Repère IGN |
|---|---|---|---|
| Trestel | 335° | vérifiée | Trestel |
| Trestraou | 10° | bonne | Plage de Trestaou (orthographe IGN) |
| Cap Fréhel | 0° | vérifiée | Cap Fréhel |

Non placés : Saint-Quay-Portrieux, Binic.

## Ille-et-Vilaine


Non placés : Le Sillon, Longchamp.

## Manche

| Spot | Orientation | Position | Repère IGN |
|---|---|---|---|
| Siouville | 285° (photo) | déplacée | la Petite Siouville |
| Diélette | 320° | déplacée | Diélette |

Non placés : Le Rozel, Anse de Vauville, Carteret.

## Calvados, Seine-Maritime, Nord

| Spot | Orientation | Position | Repère IGN |
|---|---|---|---|
| Cap Gris-Nez | 315° | vérifiée | Cap Gris Nez |
| Pourville | 345° | déplacée | Pourville |

Non placés : Trouville, Luc-sur-Mer, Courseulles-sur-Mer, Veules-les-Roses, Wissant, Sangatte.

## Méditerranée

| Spot | Orientation | Position | Repère IGN |
|---|---|---|---|
| La Couronne | 170° (photo) | déplacée | la Couronne |
| Le Môle (Cap d'Agde) | 125° | bonne | plage le Môle |
| Les Sablettes | 185° (photo) | bonne | Plage des Sablettes |
| L'Almanarre | 235° | bonne | Plage de l'Almanarre |

Non placés : Le Lido (Sanary), Bandol, La Ciotat, Palavas-les-Flots.
