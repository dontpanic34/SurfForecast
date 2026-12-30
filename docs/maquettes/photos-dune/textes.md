# Photos vues de la dune : les 3 essais

Cadrage : vue de la dune, marée moyenne, sable sur le cinquième du bas, surfeur debout sur la plage aux deux tiers de la largeur (entre les chiffres de la houle et ceux de la marée).

## Pourquoi les essais ChatGPT du 30 décembre sont refusés
- Échelle fausse, et le texte en était responsable (« 7 % de la hauteur de l'image » pour 1 m). Le surfeur (105 points) est environ deux fois plus près que la vague : mesurées ainsi, les vagues font environ 2,8, 5,5 et 9 m au lieu de 1, 2 et 3,5.
- Une seule vague isolée, tube parfait vert émeraude ; mousse en explosion ; la 3 ressemble à une tempête en pleine mer.
- Bon repère : pied de la vague à 60 % de la hauteur de l'image, 1 m = un tiers de la hauteur du surfeur, 2 m = deux tiers, 3,5 m = un peu plus que le surfeur.

## Photo de base : `2m-glassy.webp` (Gemini, 30 décembre)
Demandée à 1 m, elle fait environ 2,3 m mesurée par rapport au surfeur : elle devient la photo 2 m sans vent, et la base de toutes les autres (sauf avis contraire du propriétaire). Image 1248 x 831, horizon à 219, pied de la vague à 441, 1 m = 23 points à cet endroit.

## Nouvelle méthode (30 décembre) : une photo par vent, les tailles sont calculées
Les générateurs n'arrivent pas à changer la taille en gardant la même vue. `taille.py` étire ou tasse chaque vague en hauteur, pied presque en place, et l'eau plate compense ; horizon, plage et surfeur ne bougent pas. Essayé à 1, 1,5 et 3,5 m sur les deux photos : crédible. Il faut donc 5 photos à 2 m au lieu de 27 ; deux sont faites. Limite : à 1 m offshore, les embruns restent un peu hauts.

## Les 3 photos qui manquent, en joignant `2m-glassy.webp`

### Vent de travers

```text
Garde exactement cette photo : même décor, même surfeur, même cadrage, même bord de l'eau, mêmes vagues à la même place et à la même taille. Change seulement le vent : vent modéré qui souffle de travers, de la gauche vers la droite, le long de la plage.
Des rides obliques bien visibles couvrent toute l'eau, et les faces des vagues sont striées, moins lisses. Un peu d'embruns file vers la droite sur les crêtes. Presque aucun mouton. Rien d'autre ne change.
```

### Onshore modéré

```text
Garde exactement cette photo : même décor, même surfeur, même cadrage, même bord de l'eau, mêmes lignes de vagues à la même place et à la même taille. Change seulement le vent : vent modéré qui souffle du large vers la plage.
L'eau est clapoteuse, avec quelques petits moutons. Les faces des vagues sont bosselées, les crêtes s'effritent et la mousse coule sur la face au lieu de tomber devant. Pas d'embruns vers le large. Eau un peu plus grise. Rien d'autre ne change.
```

### Onshore fort

```text
Garde exactement cette photo : même décor, même surfeur, même cadrage, même bord de l'eau, mêmes lignes de vagues à la même place et à la même taille. Change seulement le vent : vent fort qui souffle du large vers la plage.
Mer hachée, moutons blancs partout jusqu'à l'horizon. Les vagues s'écroulent à plusieurs endroits sur la largeur, avec des crêtes déchirées et des faces en désordre. Plus de mousse entre les vagues et le bord, eau grise et sableuse. Les vagues ne sont pas plus hautes que sur la photo. Ce n'est pas une tempête : pas de murs d'eau, pas d'embruns partout. Rien d'autre ne change.
```
