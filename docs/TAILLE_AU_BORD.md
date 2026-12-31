# La taille au bord, spot par spot : le calcul et la maquette

31 décembre 2026. **Préparation seulement : aucun code dans l'appli, aucun APK, rien sur `main`, `web` ni `unified`, aucune tâche planifiée changée. En attente de la décision du propriétaire.**

Images : `docs/refonte-suite/taille-au-bord/propositions.png` et `comparaison.png`. Scripts : `scripts/houle/taille_bord/`.

## 1. En bref

- **Le calcul tient en un petit fichier** (`parts.json`, 51 Ko, 400 spots) : pour chaque spot, la part de la houle qui arrive devant la plage, selon la direction, la période et la taille. L'appli n'a rien d'autre à télécharger, et le calcul vaut toute la semaine, sans saut.
- **Santosha et La Gravière se séparent** : le 30 novembre, 1,6 m et 2,0 m, là où l'appli affiche 2,2 m aux deux.
- **La précision n'est pas prouvée.** Une seule observation à l'œil pour caler, une pour contrôler. Compter **± 20 %** sur la taille, et ± 30 % une fois sur dix.
- **Deux semaines d'hiver** : aucune houle de sud-ouest ni de nord. **Méditerranée : rien d'utilisable** pour l'instant.

## 2. Le calcul

| Étape | Calcul |
|---|---|
| 1. Au large | La moyenne actuelle de l'appli (MF-WAM, ECMWF, puis GFS au-delà de 36 h). WW3 n'y entre pas |
| 2. Devant la plage | Au large × part du spot. Part = WW3 à 12 m de fond ÷ moyenne de nos modèles aux mêmes heures |
| 3. À la casse | `0,692 × Komar-Gaughan(H12 ÷ Ks, période)`. `H12` = résultat de l'étape 2 ; `Ks` = la remontée déjà faite à 14,5 m d'eau (12 m + 2,5 m de marée moyenne) |

Part : `ln(part) = c0 + c1 (cos a − 1) + c2 sin a + c3 ln(période moyenne / 9 s) + c4 ln(hauteur / 2 m)`, où `a` est l'écart entre la houle et l'orientation de la plage. Bornée aux valeurs réellement vues.

**Les fonds ne sont pas comptés deux fois.** Le point au large de nos modèles (1 à 18 km de la plage, médiane 5) ne donne pas la même houle que WW3 : au même endroit, en Atlantique, nos modèles valent en médiane 1,08 fois WW3 (de 0,88 à 1,66 selon le spot). En divisant WW3 à la plage par **notre** chiffre, et non par le large de WW3, tout ce que nos modèles voient déjà des fonds s'annule.

**La remontée n'est pas comptée deux fois.** La formule de Komar et Gaughan part d'une houle du large : on retire d'abord à la houle à 12 m la remontée qu'elle a déjà faite, puis la formule la refait en entier.

**Périodes.** La part se calcule avec la période moyenne, la casse avec la période affichée (de pic).

**Mer du vent.** La part est calée sur la mer totale. L'appli affiche la houle seule : quand il y a du clapot, il faudra choisir. Conseil : appliquer la part à la mer totale, qui est ce qui casse sur la plage. Les jours montrés ici, les deux chiffres sont presque égaux.

Exemples de parts, houle de 1,3 m à 11 s de 295° : Les Estagnots 1,19 ; Montalivet 1,12 ; Anglet 1,03 ; Lacanau 1,01 ; La Gravière 0,98 ; La Piste 0,79 ; Santosha 0,75 ; La Sud 0,74 ; Hendaye 0,36. Une part au-dessus de 1 veut dire que WW3 voit plus de houle à 12 m que nos modèles au large.

## 3. Étape 2 : WW3 en direct, ou une part par spot ?

354 heures, 17 au 31 décembre. **La référence est WW3 lui-même à l'échéance la plus courte** (6 premières heures de chaque calcul) : ce tableau dit ce qu'on perd par rapport à lui, pas qui a raison. Erreur quadratique relative.

**WW3 en direct, selon l'échéance**

| | J+0 | J+1 | J+2 | J+3 |
|---|---|---|---|---|
| Atlantique et Manche | 3 % | 6 % | 8 % | 10 % |
| Méditerranée | 5 % | 12 % | 18 % | 24 % |

WW3 s'arrête à 77 h : J+0 à J+2 sont complets, J+3 n'existe qu'en tout début de journée.

**Les autres façons, Atlantique et Manche**, la part étant calculée sur l'autre semaine que celle jugée

| Échéance | J+0 | J+1 | J+2 | J+3 | J+4 | J+5 | J+6 |
|---|---|---|---|---|---|---|---|
| Nos modèles seuls (aujourd'hui) | 52 % | 53 % | 53 % | 53 % | 55 % | 58 % | 57 % |
| × une part fixe par spot | 20 % | 21 % | 21 % | 21 % | 25 % | 30 % | 30 % |
| **× la part selon direction, période, taille** | **17 %** | **18 %** | **18 %** | **18 %** | **22 %** | **26 %** | **27 %** |

L'écart de nos propres modèles avec eux-mêmes (J+n contre J+0) : 5 % à J+1, 9 % à J+2, 10 % à J+3, 15 % à J+4, 20 % à J+5, 22 % à J+6.

**Aux bouées** (la seule mesure réelle), erreur quadratique en mètres :

| | J+0 | J+1 | J+2 | J+3 |
|---|---|---|---|---|
| 3 bouées suivies 14 jours : nos modèles | 0,54 | 0,60 | 0,60 | 0,67 |
| les mêmes : WW3 en direct | 0,58 | 0,65 | 0,71 | 0,69 |
| les mêmes : nos modèles × part | **0,49** | **0,54** | **0,54** | **0,59** |
| 17 bouées (14 sur 2 jours) : nos modèles | 0,34 | 0,36 | 0,34 | |
| les mêmes : WW3 en direct | 0,42 | 0,42 | 0,46 | |
| les mêmes : nos modèles × part | **0,32** | **0,33** | **0,31** | |

Les bouées ne sont pas des plages, et leur « part » est ici une simple constante : cela ne prouve rien sur les plages, mais **WW3 en direct n'y fait pas mieux que ce qu'on a**.

**Le saut à l'écran.** Passer de WW3 en direct à la part ferait bouger le chiffre de 9 % en médiane, et de plus de 24 % (0,5 m) un jour sur dix. En trois heures, la prévision ne bouge normalement que de 5 %.

**Proposition : la part partout, de J+0 à J+6.** Un seul calcul, aucun saut, et l'appli lit un petit fichier qu'on recalcule au fil des relevés. WW3 reste la source : c'est lui qui fabrique les parts. Ce qu'on perd : les 3 premiers jours suivraient WW3 à 17 ou 18 % près au lieu de 3 à 8 %. L'autre choix, WW3 en direct à J+0 et J+1 puis fondu vers la part à J+2, est possible (`ww3.py --previsions`), mais demande de télécharger environ 290 Ko par calcul et n'a pas l'appui des bouées.

### Ce que les données permettent vraiment

- **Deux semaines** (25 Go de fichiers, 354 heures) : au large 0,6 à 5,7 m, période moyenne 5 à 16 s. En Aquitaine, **direction entre 266 et 310°** seulement. Pour une direction jamais vue, la part se trompe de 14 % en médiane, de 29 % une fois sur dix : à essayer en retirant un bout des directions connues.
- D'une semaine à l'autre, la part d'un spot change de 4 % en médiane en Atlantique (10 % une fois sur dix) : elle est stable.
- **Les sept jours de l'archive Shom** ne sont pas dans le dépôt et n'ont pas servi au calcul. Ils couvrent 276 à 312° : ils n'apportent pas les directions manquantes.
- **Il faut donc continuer à relever.** Avec `ww3.py`, chaque mois ajoute de nouvelles houles ; `ajuster.py` recalcule les parts. Une année couvre les saisons.
- **Spots incertains : 126** (marqués `incertain`), dont les 80 de Méditerranée (parts qui changent de 32 % d'une semaine à l'autre, mers trop petites) et 46 de l'Atlantique et de la Manche (estuaire de la Gironde, Normandie, Nord surtout). Proposition : y garder l'affichage actuel.
- **Trois spots sans point** : Barbâtre, Gohaud, L'Ermitage.

## 4. Étape 3 : la casse, recalée

Calage, comme avant : à Montalivet, 1,3 m à 14 s au large donne 1,6 m au bord. Part 1,12 à cette houle (290°) → 1,45 m à 12 m → 1,61 m. **Ce contrôle est juste par construction, il ne prouve rien.** Le facteur passe de 0,733 (depuis le large) à 0,692 (depuis la plage), il varierait de 0,68 à 0,70 avec la direction supposée.

**Capbreton**, 9 à 15 h UTC ; observé les deux jours : environ 1,5 m aux Océanides le matin et à Santosha l'après-midi, La Gravière plus grosse. Les parts viennent de la fin décembre : ces jours n'y sont pas. Les 30 novembre et 1er décembre donnent les mêmes valeurs à 0,02 m près.

| Spot | Au large (appli) | Au bord, proposé | Avec « bancs marqués » × 1,16 | « Au bord » de l'appli aujourd'hui |
|---|---|---|---|---|
| Les Océanides | 2,15 m | 1,8 m | 2,1 m | 2,8 m |
| Santosha | 2,15 m | 1,6 m | 1,8 m | 2,8 m |
| La Sud | 2,2 m | 1,6 m (abri du port non compté) | 1,9 m | 2,8 m |
| La Gravière | 2,2 m | 2,0 m | 2,3 m | 2,8 m |
| Les Estagnots | 2,2 m | 2,4 m | 2,8 m | 2,8 m |
| Montalivet (pas observé) | 1,75 m | 2,0 m | - | 2,0 m |

- Santosha est à 0,1 m de l'observation, Les Océanides à 0,3 m (+ 20 %).
- La Gravière est bien plus grosse que Capbreton. **Les Estagnots sortent au-dessus de La Gravière**, comme dans le tri des spots : aucun calcul ne met La Gravière devant tout le monde.
- **Proposition : ne plus multiplier par le type de spot** (× 1,16 bancs, × 1,25 récif). La part distingue déjà les spots, et avec ce facteur Capbreton monte à 1,8 à 2,1 m. **Ce choix est fait après avoir vu l'observation**, et il retirerait le réglage « type de spot » de la feuille « Ce que ça donne au bord » : à décider.

**Une seule observation suffit-elle ?** Elle suffit à fixer le facteur, pas à le garantir. Estimation de la marge, avec des incertitudes **supposées** (12 % sur la taille estimée à l'œil, 8 % sur la part, 13 % sur la houle au large, 10 % sur la formule) : ± 14 % sur le facteur, **± 19 % sur la taille prévue**, ± 31 % neuf fois sur dix. La marée et les bancs de sable ne sont pas dedans. Il faut 20 à 30 sessions notées (date, heure, taille, sans regarder la prévision), sur au moins deux plages.

## 5. Cas à part

**Zone Hossegor à Hendaye.** L'essai à fonds fins (`ESSAI_FONDS_FINS.md`, en cours) pourra remplacer les lignes de ces spots dans `parts.json` : mêmes champs, `"source": "fin"`. S'il donne la taille près de la casse, il faudra lui ajouter un champ disant à quel fond, pour l'étape 3.

**Spots à côté d'une digue : 51** (marqués `digue`). WW3 laisse passer la houle au travers : leur taille ne compte pas l'abri.

Mimizan, Contis, Vieux-Boucau, La Sud, Notre Dame, L'Estacade, Le Prévent, Santosha, Capbreton, La Digue (Tarnos), Boucau, La Barre, Parlementia, Guéthary, Chassiron, La Cotinière, Saint-Jean-de-Monts, Jard-sur-Mer, Toulhars, La Grande Plage (Quiberon), Morgat, Lesconil, Collignon, Diélette, Courseulles-sur-Mer, Luc-sur-Mer, Deauville, Trouville, Le Havre, Antifer, Fécamp, Dieppe, Le Tréport, Le Racou, Port-la-Nouvelle, La Fontaine, Le Lazaret, La Grande-Motte, Les Saintes-Maries-de-la-Mer, Le Prado, Les Lecques, Renécros, La Coudoulière, Le Mourillon, Le Lavandou, Fréjus-Plage, La Napoule, Aérospatiale, Gazagnaire, Villeneuve-Loubet, Saint-Laurent-du-Var.

## 6. La note des sessions : ce qui bougerait

**Rien n'est changé.** Calcul refait à part, avec la houle offshore à 5 km/h, sans rafales ni clapot. « Actuelle » : houle au large ; « bord » : taille au bord à la place.

| Cas | Large → bord | Débutant | Intermédiaire | Confirmé | Avancé | Expert |
|---|---|---|---|---|---|---|
| Montalivet, 0,8 m 10 s | 1,1 m | 95 → 95 | 63 → 88 | 63 → 88 | 63 → 88 | 63 → 88 |
| Montalivet, 1,3 m 14 s | 1,6 m | trop gros | 28 → trop gros | 93 → 58 | 93 → 93 | 93 → 93 |
| Santosha, 30 novembre | 1,6 m | trop gros | trop gros | trop gros → 63 | 56 → 94 | 94 → 94 |
| La Gravière, 30 novembre | 2,0 m | trop gros | trop gros | trop gros | 65 → 89 | 89 → 89 |
| Santosha, 1,3 m 11 s | 1,1 m | 30 → 97 | 97 → 97 | 97 → 97 | 97 → 97 | 97 → 97 |
| La Gravière, 1,3 m 11 s | 1,4 m | 10 → trop gros | 92 → 92 | 92 → 92 | 92 → 92 | 92 → 92 |
| Hendaye, 1,3 m 11 s | 0,6 m | 41 → 87 | 87 → 41 | 87 → 41 | 87 → 41 | 87 → 41 |

Les notes bougent beaucoup, dans les deux sens. Les seuils des niveaux ont été réglés sur la houle du large : **si la note passe un jour à la taille au bord, il faudra les régler de nouveau.**

## 7. Comment l'appli recevrait les données

1. **Relevé** (`scripts/collect/ww3.py`, à ajouter à la collecte existante) : ne lit que la hauteur, la période et la direction dans les fichiers de 200 Mo. **Essayé ici sur de vrais fichiers** : 68 Mo lus, 22 secondes, 13 Ko écrits, 400 spots ; avec les 3 jours de prévision : 120 Mo, 40 secondes, 290 Ko. Écart avec une extraction complète du même calcul : moins de 1 cm et 1°.
2. L'étape à insérer est écrite dans `scripts/houle/taille_bord/etape-collecte.yml`. Les quatre horaires actuels tombent chacun sur un calcul différent. **Pas essayé dans GitHub Actions** : rien sur `main`.
3. **Parts** : `ajuster.py` les recalcule à partir des relevés. L'appli lirait `parts.json` à une adresse fixe (branche `data`), et garderait l'affichage actuel s'il manque.
4. Le serveur efface ses fichiers au bout de deux semaines : les 17 au 31 décembre sont gardés extraits dans `scripts/houle/taille_bord/` (374 Ko). Chaque jour sans relevé est perdu.

## 8. La maquette

Vrais chiffres de la semaine du 30 novembre ; marées estimées ; coefficient, planches, UV et couleurs de la note sont des exemples. Dessinée sur la disposition **sans webcam** ; avec webcam, l'encart des chiffres est le même.

**Proposition A : la taille au bord en grand** (conseillée : c'est ce qu'on veut savoir).
- L'encart s'appelle « Au bord » ; dessous « Large 2,2 m » ; kJ et direction passent sur une seule ligne, plus petite et grisée.
- **La houle au large disparaît** de la barre des spots, de la courbe du jour et de la semaine, remplacée par la taille au bord. Elle ne reste que dans l'encart.
- Le dessin de la vague suit la taille au bord.

**Proposition B : la houle reste en grand.** Ajout de « Au bord 1,6 m » dans l'encart et d'une ligne bleue dans la semaine. Rien ne disparaît ; kJ et direction passent sur une seule ligne.

**Au-delà de WW3** : avec les parts, le calcul continue toute la semaine. À partir de J+4, un « ≈ » dit que c'est moins sûr (22 à 27 % au lieu de 18 %).

**Spot à côté d'une digue** : « Abri du port non compté » au-dessus de la taille. **Spot incertain** : affichage actuel, sans « Au bord ».

**Non dessiné, inchangé** : la carte de région et les tuiles de région (houle au large) ; la feuille « Ce que ça donne au bord ». Avec A, ces écrans ne diraient plus le même chiffre que l'accueil : à décider.

## 9. Ce qu'il a à décider

1. A ou B ?
2. La part partout (conseillé), ou WW3 en direct les deux premiers jours ?
3. Retirer le multiplicateur par type de spot ?
4. Ajouter le relevé WW3 à la collecte sur `main` ? (à faire tôt : les houles non relevées sont perdues)

Sources : Météo-France et Shom, WAVEWATCH III côtier (Licence Ouverte 2.0) ; Open-Meteo (CC BY 4.0) ; Candhis, Cerema (Etalab 2.0) ; IGN pour les digues. Si l'appli affiche la taille au bord, **citer Météo-France et Shom** dans les sources des prévisions.
