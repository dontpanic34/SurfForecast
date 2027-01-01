# Bande sous l'image, marée allégée, lever et coucher (maquette, à valider)

Vue Nouveau en 3D : vent, houle et marée sous l'image (validé). Cette maquette applique ses retours suivants. Aucun code dans l'appli.

- `ecran-412.png`, `ecran-360.png` : la page, sans pic ni colonne de boutons, webcam sur toute la largeur, houle secondaire sans « 2nd » avec ses degrés, marée A.
- `maree-412.png`, `maree-360.png` : trois marées. A (préférée) : prochaine marée en grand, « dans 3 h 38 », les autres heures en petit. B : jauge entre la marée passée et la prochaine. C : la prochaine seule (les autres heures ne sont plus dites).
- `heures-412.png`, `heures-360.png` : les cases du lever et du coucher, aujourd'hui et proposition.
- Refaire : `python3 gen.py` puis `node captures.js`.
- Chiffres d'exemple ; l'image 3D est celle de 9 h.

## Ce qui cloche dans les cases (`DayStrip3D.kt`, `claude/refonte` et `unified`)

- Une case est colorée en entier ou pas du tout (`hour + 0.5 > lever && hour - 0.5 < coucher`) : les minutes ne comptent pas.
- Deux échelles : les heures rondes, le curseur et « Now » mettent h au **milieu** de la case ; le lever et le coucher (`timeFraction`) mettent h au **bord gauche**. D'où une demi-heure d'écart à la lecture.
- Avec 8 h 43 et 17 h 33 : l'or est lu de 8 h 30 à 18 h 30.

Proposition : la case h va de h − 30 min à h + 30 min, seule la part de jour est dorée (avec un or un peu plus soutenu aux deux bouts pour qu'elle se voie), et l'heure en ambre est écrite à ce bord.

## Vue du ciel

`ciel-412.png` : le même écran avec la vue du ciel (`ciel-montalivet.jpg`, rendu par `mer3d.html`), vent 40, rafales 55, marée « chevron à côté », avec et sans houle secondaire. Bouton « Vue Dune » (retour à la vue proche) ; dans l'appli actuelle, ce bouton affiche la vue en cours (« Vue large »). Refaire : `node ciel.js <dossier des assets>`, `python3 gen.py`, `node ciel-captures.js`.

## Maquette interactive (1er janvier 2027)

`maquette-interactive.html`, en ligne en artefact privé : https://claude.ai/artifact/9pWJqDTsBrxVZ6xKCHrGe3
Sa demande : « Corrige tout ce qui cloche et donne la maquette interactive ».

- Toucher ou glisser sur les heures, toucher un jour, « Vue large » (plage ou ciel), flèche au bord droit (Réglages, Où surfer, Carnet, Thème).
- Bouée en pastille sur la webcam, à l'heure du relevé ; au bord et large ; couleurs du vent de l'appli ; cases des heures et lever / coucher sur une seule échelle, à la minute (16 cases de 1 h 30).
- Chiffres d'exemple. Les quatre images 3D (plage et ciel, jour et nuit) sont fixes : elles ne suivent ni la houle ni le vent de l'heure choisie.
- Refaire : `node scenes.js <dossier des assets>`, `python3 gen-interactif.py`, `node interactif-captures.js <dossier>`.

### Ajout : choix 2D / 3D / Carte (« Tu as intégré la vu carte ? »)

La bande sous l'image reste dans les trois vues.
- 2D : la page d'estampe de l'appli (`node estampes.js <dossier des assets>`), une image par jour, jour et nuit.
- Carte : le moteur de la vue large validée (`../vue-carte/`), déplaçable au doigt, pincement ; contours, point jaune, « © IGN · Open-Meteo ». Sa houle est la prévision Open-Meteo de cette maquette-là : elle ne correspond pas aux chiffres d'exemple de la bande. Toucher le favori allumé recentre.
