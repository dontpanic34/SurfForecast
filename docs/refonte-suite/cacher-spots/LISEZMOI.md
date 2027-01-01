# Cacher des spots : maquette

Maquette seulement, aucun code dans l'appli. Copie du choix E de `../carte-regions/` (l'original n'est pas modifié).
À ouvrir sur téléphone : `cacher-spots.html` (autonome). Captures à 390 px : `captures/`. Hauteurs, vents et notes inventés.

## Ce qu'elle montre
- **Cacher** : glisser une ligne vers la gauche, ou « Cacher ce spot » dans la fiche. Un message propose « Annuler ».
- **Carte** : le spot disparaît (point, nom, groupes). Il revient en rond gris vide quand on regarde les cachés.
- **Liste et Top** : il n'y est plus ; dans Top, le suivant prend sa place. S'il était le meilleur spot, le losange passe à un autre.
- **Où surfer** : jamais proposé ; une ligne dit combien de spots sont cachés (écran simplifié, pas celui de l'appli).
- **Favori** : on demande confirmation ; il sort des favoris tant qu'il est caché, et y revient quand on le réaffiche
  (sauf si les 5 places sont prises : le message le dit).
- **Retrouver** : deux variantes (boutons en bas de la page), et dans les deux la liste « Spots cachés » du menu des zones,
  avec « Tout réafficher ».
  - **A (conseillée)** : une ligne « 2 spots cachés ici » en bas de la liste. Rien de plus à l'écran si rien n'est caché.
  - **B** : un quatrième bouton « Cachés 2 » à côté de Tous, Top, Favoris.

## Choix faits seul, à confirmer
1. A plutôt que B.
2. Un favori caché quitte les favoris, puis les retrouve.
3. Non montré, proposé : la recherche (loupe) trouve quand même un spot caché, marqué « caché ».

## Ce qui disparaît
Rien dans l'appli. Quand la personne cache un spot, il quitte la carte, la liste, Top, « Où surfer » et les favoris.
Dans la copie de la maquette, les dessins A à D et « Mémoriser » ne sont plus proposés.

## Refaire la page
Depuis `../carte-regions/` : `python3 tuiles.py /tmp/travail`. Puis depuis ce dossier :

    python3 construire.py /tmp/travail cacher-spots.html
    node verifier.js $PWD/cacher-spots.html $PWD/captures    # créer le dossier avant
