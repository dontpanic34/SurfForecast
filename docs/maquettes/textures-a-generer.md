# Images à générer (ChatGPT ou Gemini) pour les trois fonds de la journée

Les trois fonds de l'affichage Simple (⚙ › Fond) :
- **Scène (A)** : la mer et la vague de l'heure choisie, derrière le haut de l'encart.
- **Graphique (C)** : la vague de l'heure choisie dans la mer du graphique, et la surface de l'eau selon le vent.
- **Météo seule (D)** : le ciel derrière tout ; on garde les nuages, la pluie et le soleil d'aujourd'hui.

**Ce que l'appli dessine déjà, à ne pas générer :**
- le ciel (nuages, soleil, pluie, nuit), le même que dans la journée ;
- les flèches du vent ;
- les chiffres.

Les images ci-dessous sont des **calques** que l'appli pose les uns sur les autres et teinte selon l'heure (jour, ciel couvert, nuit). Ainsi, une vingtaine d'images suffisent au lieu de plusieurs centaines.

## À coller en tête de chaque demande (le style commun)

> Style : photo-réaliste mais doux, lumière naturelle, couleurs d'océan Atlantique (turquoise, bleu pétrole, vert d'eau), peu contrasté, aucun texte, aucun logo, aucune personne, aucun surfeur, aucun bateau, aucun oiseau. L'image sert de fond derrière des chiffres blancs dans une appli de surf sur téléphone : elle doit rester calme et lisible. Même lumière, même palette et même angle pour toute la série.

Si l'outil ne sait pas faire de fond transparent, demande un **fond uni vert pur (#00FF00)** : je le découperai.

---

## 1. Le vrai sable (Graphique et Météo seule : la bande de marée)

> Texture de vrai sable de plage atlantique, vue de profil comme une coupe dans la plage : grains fins et réels, visibles de près, beige doré en haut (sable sec), plus brun et plus foncé en bas (sable mouillé), avec de petites variations naturelles, quelques grains plus clairs et des traces de laisse de mer très discrètes. Lumière douce, sans ombre forte, sans objet. Peu contrasté pour qu'une ligne claire et des heures écrites en blanc restent lisibles dessus. Raccordable à gauche et à droite (seamless, tileable horizontalement). 2048 × 256 px, PNG.

Fichier : `sable.png`

## 2. La vraie eau (Graphique et Météo seule : la mer du graphique)

> Texture de vraie eau d'océan vue en coupe, de profil, comme à travers la paroi d'un aquarium posé dans la mer : juste sous la surface une eau turquoise claire et translucide, traversée de rayons de lumière et de reflets mouvants (caustiques), qui s'assombrit progressivement vers un bleu pétrole profond en bas, avec quelques fines particules en suspension et quelques petites bulles. Pas de surface ni d'horizon visibles, pas de vague, pas de poisson. Raccordable à gauche et à droite (seamless, tileable horizontalement). 2048 × 512 px, PNG.

Fichier : `eau.png`

## 3. Le plan d'eau (la surface selon le vent), trois images

Elles se posent sur la mer, en haut, pour montrer l'état de la surface. Elles servent à la Scène (vue de face, vers l'horizon) et au Graphique (bande fine sous la ligne de la houle).

Demande commune :

> Surface de l'océan vue de la plage, de face, du bord jusqu'à l'horizon, sans ciel (le ciel est transparent ou vert pur), lumière de jour douce. Raccordable à gauche et à droite. 2048 × 512 px, PNG.

Puis ajoute à chaque fois :

1. **Lisse (offshore ou vent faible)** : « Surface lisse comme un miroir, glassy, de longues lignes de houle bien rangées, reflets du ciel, aucune écume. » Fichier : `surface-lisse.png`
2. **Ridée (vent de travers)** : « Surface couverte de petites rides obliques, quelques reflets cassés, très peu d'écume, les lignes de houle encore visibles. » Fichier : `surface-ridee.png`
3. **Hachée (onshore)** : « Surface hachée et désordonnée, nombreux petits moutons blancs, clapot court, lignes de houle brouillées, écume dispersée. » Fichier : `surface-hachee.png`

(Si tu veux un quatrième état pour le vent très fort : « mer démontée, moutons partout, embruns arrachés par le vent ». Fichier : `surface-demontee.png`)

## 4. La vague de l'heure choisie, douze images (Scène et Graphique)

Une vague seule, sur fond transparent (ou vert pur), vue **de profil, de côté**, qui déferle **de gauche à droite**. Il faut le pied de la vague, la face et la lèvre, sans la mer autour : l'appli la pose sur l'eau. Le cadrage ne change pas d'une image à l'autre : seule la vague change.

Demande commune :

> Une seule vague d'océan réaliste vue de profil, de côté, qui déferle de gauche à droite, isolée sur fond transparent (ou vert pur #00FF00), sans ciel, sans plage, sans surfeur. Eau turquoise translucide dans la face, plus sombre au pied, lumière de jour douce venant de la gauche. Cadrage identique pour toute la série : la base de la vague touche le bas de l'image. 1024 × 1024 px, PNG.

Puis une taille et un vent :

| Taille (houle) | Lisse : offshore | Ridée : vent de travers | Hachée : onshore |
|---|---|---|---|
| **Petite** (moins de 0,8 m) : vague basse et douce, qui casse en mousse | `vague-petite-off.png` : lèvre fine et propre, léger embrun soufflé vers l'arrière | `vague-petite-side.png` : face ridée, lèvre un peu irrégulière | `vague-petite-on.png` : vague molle, qui s'écroule en mousse |
| **Moyenne** (0,8 à 1,5 m) : vague formée, qui déroule | `vague-moyenne-off.png` : face lisse et creuse, lèvre nette, embrun arrière | `vague-moyenne-side.png` : face ridée, déroulement un peu haché | `vague-moyenne-on.png` : face bosselée, lèvre qui s'effondre en écume |
| **Grosse** (1,5 à 2,5 m) : vague puissante, qui creuse | `vague-grosse-off.png` : creuse et puissante, tube qui s'ouvre, long panache d'embruns | `vague-grosse-side.png` : puissante, face striée par le vent | `vague-grosse-on.png` : grosse mais brouillonne, écume partout |
| **Très grosse** (plus de 2,5 m) : vague énorme et sombre | `vague-massive-off.png` : mur d'eau sombre, lèvre épaisse, énorme panache | `vague-massive-side.png` : mur d'eau strié, écume arrachée | `vague-massive-on.png` : mer chaotique, la vague casse en tous sens |

## 5. Facultatif : la lumière (la Scène seulement)

Si l'appli n'arrive pas à bien teinter les calques, demande aussi un **reflet sur l'eau** pour chaque moment de la journée : « reflet du soleil sur une mer calme, vu de la plage, sur fond transparent, 2048 × 512 px », en quatre versions : **matin doré**, **plein jour**, **ciel couvert (reflet gris sans soleil)**, **nuit (reflet de lune argenté)**. Fichiers : `reflet-matin.png`, `reflet-jour.png`, `reflet-couvert.png`, `reflet-nuit.png`.

## 6. Les nuages (tous les fonds : le ciel de la journée et de la semaine)

Pour qu'on lise la couverture d'un coup d'œil (maquette `nuages.html`), l'appli pose des nuages séparés, de plus en plus nombreux et gros, et ne passe au voile gris uni qu'au ciel couvert. Chaque nuage est une image à part, sur fond transparent (ou vert pur), éclairée par le haut.

> Un seul nuage réaliste isolé sur fond transparent (ou vert pur #00FF00), vu de la plage, bords doux et nets (pas flous), éclairé par le soleil venant d'en haut à droite, sans ciel autour. 1024 × 512 px, PNG.

Puis :
23. `nuage-petit-1.png` et 24. `nuage-petit-2.png` : petit cumulus de beau temps, blanc éclatant, arrondi.
25. `nuage-moyen-1.png` et 26. `nuage-moyen-2.png` : cumulus moyen, blanc avec le dessous légèrement gris.
27. `nuage-gros-1.png` et 28. `nuage-gros-2.png` : gros cumulus épais, dessous gris marqué.
29. `nuage-gris.png` : nuage bas gris foncé, étalé en longueur, pour le ciel très nuageux.
30. `nuage-pluie.png` : nuage sombre et lourd, avec un rideau de pluie qui tombe dessous.
31. `voile-couvert.png` (2048 × 512, raccordable à gauche et à droite) : ciel couvert gris uni et doux, sans forme de nuage nette, plus clair en haut.

---

## Récapitulatif

| Fond | Images utilisées |
|---|---|
| **Météo seule (D)** | `sable.png`, `eau.png` |
| **Graphique (C)** | `sable.png`, `eau.png`, `surface-*.png` (bande fine), `vague-*.png` (à l'heure choisie) |
| **Scène (A)** | `surface-*.png` (de face, vers l'horizon), `vague-*.png`, et éventuellement `reflet-*.png` |
| **Tous** | les nuages `nuage-*.png` et `voile-couvert.png` |

Il y a 2 + 3 + 12 + 9 = **26 images indispensables** (avec les nuages), plus 5 facultatives (`surface-demontee` et les 4 reflets).

## Une fois générées

Envoie-les dans la conversation, même quelques-unes à la fois. Je les mets d'abord dans la maquette pour voir le rendu, puis dans l'appli. En attendant, l'appli dessine des formes simples à la place.

---

## Où on en est (28 décembre 2026, images Gemini)

- Gardées : 1 sable, 2 eau, 4 ridée, 5 hachée, 6 démontée, 7 vague petite off, 9 vague petite on.
- À refaire : 3 (pas assez lisse), 8 (trop proche de la 7).
- Choix : les vagues sont **vues de face depuis la plage**, dans le style de la 7 (plus de profil). Le fond Graphique garde des formes simples de profil.
- Sautées : les vagues moyennes (10 à 12), obtenues en mélangeant petite et grosse. Restent 13 à 15 (grosses), 16 à 18 (massives, facultatives), les nuages (23 à 31) et les reflets (facultatifs).
