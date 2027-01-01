# Vue Nouveau en 3D : tout réuni (maquette, à valider)

Sélecteur 2D / 3D / Carte (3D allumé), scène sans « Modèles », « Modèles » à côté de « Motivation », pic de houle à la place des planches, languette au bord droit (variante C, pas encore validée). Aucun code dans l'appli.

- `maquette.html` (interactive) ; `captures-412.png`, `captures-360.png` (au repos, languette ouverte).
- Refaire : `python3 gen.py` puis `node captures.js` (contrôle aussi les chevauchements : aucun à 412 et 360, texte long et météo longue compris).
- Scène : rendue par le moteur 3D de l'appli (`mer3d.html`) ; vent, houle, marée reposés dessus. Chiffres inventés.

## Changements à voir
- La bascule « 2D » / « 3D » devient le sélecteur ; « Vue large » passe dessous, « © IGN » plus bas.
- À 360 de large, la ligne Motivation / Modèles / météo est écrite un point plus petit.
- La colonne Réglages / Où surfer / Carnet / Thème devient la languette.
