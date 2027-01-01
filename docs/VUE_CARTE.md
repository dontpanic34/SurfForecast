# Vue « Carte » : la houle sur la carte (maquette)

Troisième vue de l'encart d'accueil, après 2D et 3D. **Maquette seulement, aucun code dans l'appli.** Deuxième version (1er janvier 2027), en attente de son avis.

- Maquette : `docs/refonte-suite/vue-carte/vue-carte.html` ; captures à 412 px dans `captures/`.
- Reconstruire : `python3 -I data.py`, `python3 -I spots.py`, `node build.js`, `node captures.js`.

## Ses retours (1er janvier 2027), appliqués

« je veux pas de bouton play, je veux pas de legende de houle, je veux pouvoir me deplacer dans la carte par contre, je ne veux pas non plus de traits que tu rajoute en plus des contours, les contours suffisent, je veux que IGN et open meteo soit affiché en vraiment vraiment tout petit ou ca gene pas. […] les boutons reglage ou surfer carnet et theme sur la carte j'en veux pas, et je veux pas non plus avoir le nom de ma ville sur la carte, juste le point jaune ca suffit. et une seule vue utile ca sera la vue large »

- Version A (mer colorée). Ni lecture ni animation, ni échelle, ni crêtes : contours et leurs chiffres seulement.
- Vue large seule, déplaçable au doigt, pincement jusqu'à 4 fois. Toucher le favori recentre.
- Sur la carte : « Montalivet à 9 h » en haut à gauche, « Pic … » (pas de bouton Modèles : il l'a fait retirer de cette vue), 2D / 3D / Carte, le point jaune, « © IGN · Open-Meteo » en tout petit en bas à droite.
- Taille au bord (maquette A de `TAILLE_AU_BORD.md`) en grand dans l'encart (large en petit), et à la place du large dans les favoris, la courbe et la semaine. La carte et ses contours restent la houle du large. Hossegor devient La Gravière.

## Données de la maquette

- Open-Meteo Marine, houle du large : Atlantique nord (60° O à 4° E, 20 à 66° N) tous les 2°, golfe de Gascogne tous les 0,5°, 7 jours, un pas de 3 h. Fichier compact : 164 ko, 100 ko compressé.
- Marée, coefficient, phrase, planches, températures : inventés. Hauteurs d'un seul modèle, pas du consensus de l'appli.
- Vent : relevé précédent du même jour (quota Open-Meteo épuisé ici).
- Avant de coder : citer aussi Météo-France et Shom dans les sources (taille au bord) ; vérifier la fluidité du déplacement sur téléphone.

## Source, quota et licence (étude de la première version)

- Open-Meteo : gratuit non commercial, moins de 10 000 appels par jour, CC BY 4.0. Proposé : un seul fichier préparé par GitHub Actions 4 fois par jour, lu par tous les téléphones (environ 1 250 points, soit environ 5 000 appels par jour avec la zone élargie, à surveiller avec le relevé).
- Plan de secours si l'appli devient commerciale : NOAA GFS-Wave (domaine public, GRIB2 à décoder).
- La houle seule peut tomber très bas en pleine tempête (Montalivet 1er janvier 13 h : 0,8 m pour 5,5 m de mer totale) : à trancher.
