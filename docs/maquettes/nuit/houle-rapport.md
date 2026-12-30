# La houle secondaire change-t-elle la taille au bord ?

**Réponse : parfois. Le plus souvent presque pas ; quand elle est forte (au moins la moitié de la primaire), elle compte.** On n'additionne jamais les hauteurs.

## Sources (lues seulement en extraits de recherche : les pages entières sont bloquées par le réseau de la session)
- Bureau météo australien : hauteur totale = racine de la somme des carrés (1,5 + 1,5 = 2,1 m). https://www.bom.gov.au/marine/about/combinedseaswell.shtml . C'est la mer totale au large, pas le bord.
- Canals (2018) : chaque houle est ramenée à son flux d'énergie, puis convertie en hauteur de déferlement (une « enveloppe »). https://about.caricoos.org/wp-content/uploads/2018/06/CANALS_BREAKERS_2018_DONE.pdf . Page non ouverte : détail non vérifié.
- Rapport USACE CERC-93-11 (ancien) : pas de règle établie pour le déferlement de plusieurs trains de vagues. https://erdc-library.erdc.dren.mil/jspui/bitstream/11681/12548/1/CERC-93-11.pdf
- Caldwell et Aucan 2007 : formule taille au large + période vers le bord, calée à Hawaï sur des côtes raides ; pas transposable telle quelle ici. https://bioone.org/journals/Journal-of-Coastal-Research/volume-23/issue-5/04-0397R.1/

## Méthode proposée
Additionner les **flux d'énergie** dans la formule actuelle (Komar et Gaughan) :
`bord = (bord1^2,5 + bord2^2,5)^0,4`. Avec une seule houle, rien ne change (le calage de Montalivet reste). Écarter une 2e houle venant de terre. C'est notre choix physique, **non validé** pour le bord.

## Ce que ça change (calcul, 1er octobre au 29 décembre, 8/11/14/17 h, 5 spots, 1668 cas avec primaire d'au moins 0,5 m)
- 2e houle d'au moins 0,2 m, hors terre : 42 % des cas. Parmi eux, gain médian **+5 cm (3 %)**, 1 cas sur 10 dépasse +21 cm, maximum +66 cm (+52 %).
- Sur tous les cas : +10 cm ou plus dans **12 %**, +20 cm ou plus dans 5 %.

| Cas | Au large | Bord, 1re seule | Bord, avec 2e |
|---|---|---|---|
| Lacanau 26/12 | 2,00 + 0,56 m | 2,11 | 2,19 |
| Montalivet 27/12 | 1,40 (9 s) + 0,68 (15 s) | 1,41 | 1,62 |
| Hossegor 13/11 | 0,74 + 0,66 | 0,95 | 1,15 |
| Biarritz 24/12 | 1,66 (13 s) + 1,28 (19 s) | 1,91 | 2,44 |

## « Au large 2 m, au bord 1,40 m » : les fonds comptent plus que la 2e houle
La formule actuelle ignore la direction et les fonds. Le projet a déjà un calcul SWAN sur les fonds Shom (branche `data`, Aquitaine). Hauteur à 6 m de fond / au large, 10 s : à Montalivet 0,82 (houle d'ouest), 0,79 (ONO), 0,65 (NO), 0,47 (NNO). C'est un modèle, pas une mesure.

Étapes et coût :
1. **2e houle dans « Au bord »** : quelques lignes et des tests. Environ 15 min de mon temps, maquette validée d'abord.
2. **Fonds et direction (Aquitaine)** : un coefficient par houle avant la formule. Il faut retirer la montée sur le fond déjà comprise dans SWAN (sinon comptée deux fois) et **recaler** sur Montalivet. Environ 1 h de mon temps, puis vos observations sur 10 à 20 jours.
3. **Bretagne et ailleurs** : calculs SWAN à faire (plusieurs heures de machine).

## Ce qu'on ne sait pas
- Aucune comparaison avec des vagues observées : les chiffres « au bord » sont des calculs.
- Bancs de sable, marée et courants : non pris en compte (cartes à 100 m).
- Deux houles donnent des séries plus irrégulières : effet non chiffré ici.
- Période : j'ai pris moyenne × 1,2 pour les deux houles. L'appli n'applique pas ce facteur à la 2e (à vérifier).
- Au large = modèle Météo-France, pas la bouée. La mer de vent n'est pas comptée.
- Caler la formule exige vos repères : date, heure, spot, taille vue.
