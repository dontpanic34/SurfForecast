# La frise qui glisse sous un curseur fixe (maquette)

Fichiers : `page.html` (autonome, données inventées), `test.js` (`node test.js`), captures `1-` à `7-` ; `actuel.png` = la maquette de départ.

## Ce qui change
- Les 7 jours forment une seule frise. On la glisse au doigt, avec élan ; elle passe minuit sans s'arrêter et s'arrête toujours pile sur une case.
- Le curseur reste au milieu. Toucher un endroit de la carte l'amène au milieu.
- Les jours du bas (mêmes dessins) suivent tout seuls. En toucher un mène à la même heure de ce jour.

## Ce qui se déplace
- Le point, la hauteur, la grosse flèche de vent, la case entourée et la pastille d'heure : toujours au milieu. Tout le reste défile dessous.
- Un trait fin relie le point à la case, sous la courbe (il est dans l'appli, pas dans la maquette de départ). Rien au-dessus de la courbe.
- Les deux hauteurs écrites à gauche (plus gros, plus petit) sont celles du jour sous le curseur ; elles s'écartent quand la courbe passe.

## Rien de retiré
Vent, courbe colorée par la note, météo, cases jour/nuit, heures : tout y est. La maquette ne reprend que la carte et les jours (pas la vague, les chiffres ni le haut de l'écran).

## À savoir
- Au tout début (aujourd'hui 0 h) et à la toute fin (7e jour), la moitié de la carte est vide : il n'y a pas de prévision au-delà.
- La nuit garde ses blocs de trois heures (pastille : l'heure du milieu).
- En pleine frise, seul le jour allumé en bas dit quel jour on regarde. Rien n'a été ajouté à minuit dans la carte.
