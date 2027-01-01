# Visites guidées des nouveautés : maquette

Maquette seulement, aucun code dans l'appli. Ouvrir `visites.html` (page autonome), choisir une visite.
Captures à 390 px de large : `captures/planche-*.jpg`.

| Visite | Bulles | Fond |
|---|---|---|
| Vue Nouveau, A | 5, textes validés (maquette 03, déjà codés sur `claude/refonte`) | maquette 09 |
| Vue Nouveau, B | 5, trois textes changés : « Tes spots », « La semaine », « Le carnet » | maquette 09 |
| Choix du spot (mode E) | 4 : Les spots, La liste, Le secteur, Tes favoris | `../carte-regions/` |
| Où surfer | 4 : La houle, Le moment, La carte, Le meilleur spot | `../europe/` |

Commun : « Passer » à chaque bulle, points, « Suivant », « C'est parti ».

## Choix faits sans demander (à confirmer)
- Chaque visite s'ouvre à la première venue sur sa page : vue Nouveau, carte d'une région, carte « Où surfer ».
- Après « Passer », un mot dit où la revoir : « Réglages, puis Visite guidée ». Il faudra alors que ce bouton
  relance aussi les deux nouvelles visites.
- Deux variantes pour la vue Nouveau seulement : A ne touche à rien de validé ; B dit ce qui a changé.
- « Les étoiles sont les mêmes pour tous » et « selon ton niveau » : la décision du 13 octobre (les bulles disent ce qui
  suit le profil et ce qui ne le suit pas).
- La visite « Où surfer » porte sur la carte Europe, qui n'est elle-même pas encore validée.
- La visite du mode E commence sur la carte d'une région, pas sur la page des régions.

## Limites
- Les fonds sont des photos des maquettes, pas l'appli : chiffres inventés ou figés.
- Outils propres aux maquettes masqués (barre A à E, « essayer avec Montalivet », mention « fiche fictive »).
- Vue Nouveau : sans webcam (site), la bulle « La webcam » est sautée, et les boutons sont posés sur la scène (non dessiné ici).
- Vérifié dans un navigateur à 390 × 844, pas sur téléphone.

## Refaire
`construire.py` assemble la page (branche `claude/refonte` récupérée), `verifier.js` contrôle chaque bulle,
`planches.py` range les captures. `fonds.js` refait les photos du mode E et de la carte Europe à partir de leurs
maquettes construites ; `fonds/nouveau.webp` vient de `docs/refonte/maquettes/09-vue-nouveau.png` (`claude/refonte`),
ramenée à 780 px de large.
