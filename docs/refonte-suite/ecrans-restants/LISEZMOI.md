# Écrans restants de la refonte (maquettes, 1er janvier 2027)

Maquettes seulement : aucun code d'appli, pas d'APK. **Rien n'est validé.**

- Tout voir : ouvrir `ecrans.html` (un seul fichier, autonome).
- Images : `captures/planche-*.png` (vues d'ensemble) et `captures/<écran>.png` (390 x 844, en double densité).
- Refaire : `python3 construire.py && node capturer.js && python3 planche.py` (les polices et images viennent du dépôt ; il faut avoir récupéré `origin/claude/refonte`).
- Vérifié dans un navigateur à 390 px : aucun débordement, rien à faire défiler. **Pas vu sur téléphone**, ni en gros texte (« Grand », « Très grand »), ni dans les autres langues.

Points de départ : `docs/refonte/` sur `claude/refonte` (maquettes 01 à 13 validées, style commun), `../profil-niveaux-proposition-preferee.png`, le code de `claude/refonte`. Aucune maquette validée n'existait pour ces quatre écrans, sauf la page « Plus de réglages » (maquette 02).

## 1. Comparaison des niveaux du profil

`captures/planche-1-niveaux.png` : A, B, puis le profil jamais renseigné.

- **A (conseillée)** : version ChatGPT préférée, avec Confirmé, Avancé et Expert ouverts l'un sous l'autre. Débutant et Intermédiaire s'ouvrent au toucher.
- **B** : les trois niveaux en colonnes, plus facile à comparer d'un coup d'œil, mais le texte est petit.
- Une photo par niveau : les vagues déjà dans l'appli servent d'images provisoires (étiquette « photo »). Les vraies photos sont à choisir.
- Au bord de l'échelle, un seul voisin : Débutant montre Intermédiaire, Expert montre Avancé.

| Affiché aujourd'hui | Sort |
|---|---|
| En-tête « Profil », retour, fermer | Gardé |
| Encart « Pourquoi un profil » (titre, phrase) | Déplacé derrière « Comment ça marche ? » quand le niveau est connu ; reste visible sinon |
| « Comment ça marche ? » / « Masquer » et ses quatre lignes (notes, tolérance, matériel, journal) | Gardé (déplacé dans la carte du niveau ; sa version ouverte n'est pas redessinée) |
| Nom du niveau et barre | Gardé |
| Les cinq noms sous la barre | **Retiré** (la comparaison les redit juste dessous) |
| Titre « Comparer les niveaux » | Gardé |
| Les cinq choix côte à côte avec le point « ● » sur le tien | Déplacé : cartes et rangées, pastille « Ton niveau » |
| « · ton niveau / acquis / à venir » | Remplacé par la pastille et par le gras (acquis) ou le petit gris (à venir) |
| Ce qui définit la marche | Gardé, mêmes textes |
| « À travailler » et « Pour la marche d'après » de ton niveau | Gardé |
| Les mêmes pour les autres niveaux | Déplacé : au toucher du niveau |
| « Trouver mon niveau » / « Refaire le questionnaire » | Gardé, fixé en bas |

Non repris de l'image ChatGPT : « Mon matériel » (il est dans le carnet) et sa phrase « À travailler » (remplacée par le texte de l'appli). Le questionnaire lui-même n'est pas redessiné.

## 2. Formulaire de planche

`captures/planche-2-planche.png`. Les champs sont ceux d'aujourd'hui, au style de la refonte.

- **A (conseillée)** : les trois curseurs, le geste actuel.
- **B** : molettes à chevrons, comme les heures de « Ajouter une session ». Plus précis au pouce, plus long pour aller loin.
- En modification, le bouton « Ajouter » devient « Enregistrer » (comme aujourd'hui).

| Affiché aujourd'hui | Sort |
|---|---|
| En-tête « Mon matériel » | Gardé |
| Nom de la planche (et son exemple quand il est vide) | Gardé |
| Type de planche, 8 choix | Gardé |
| Longueur, largeur, épaisseur : valeur, conversion | Gardé |
| Bornes mini et maxi des curseurs | Gardé en A ; **retirées** en B |
| « Je connais le volume précis » et le champ en litres | Gardé |
| « Saisis-le tel qu'il est inscrit sur la planche… » | Déplacé derrière le « i » |
| Volume, « Calculé à partir des cotes » ou « Volume précis saisi par toi », verdict de fourchette | Gardé, déplacé : fixé au-dessus des boutons |
| Ailerons (texte libre) | Gardé |
| Annuler, Ajouter / Enregistrer | Gardé, fixés en bas |

## 3. Sous-pages des réglages

`captures/planche-3-reglages.png` et `planche-3-reglages-suite.png`.

« Les leçons » : « Comprendre » reste sur la page principale des réglages (décision validée) ; ses pages sont dessinées ici, en pages pleines au lieu d'une fenêtre.

- **Sources, Auto : deux variantes.** A garde les six textes d'aujourd'hui ; B n'en montre qu'un résumé, le texte au toucher (« moins d'infos »). Mon choix : B.
- « Développeur » ouvre une page web : pas d'écran à dessiner.

| Page et ce qui est affiché aujourd'hui | Sort |
|---|---|
| **Sources** : titre « Sources et modèles » | Devient « Sources des prévisions », le nom de la ligne qui y mène |
| Auto / Choisir moi-même, notes, « Ce que fait Auto », Houle, Au bord, Vent, Ciel, Houle secondaire, AROME HD | Gardé (en B, textes au toucher et résumés nouveaux, à relire) |
| « Les modèles viennent d'Open-Meteo… » | Gardé ; en B, le détail passe derrière le « i » |
| Manuel : les deux échéances l'une sous l'autre | Déplacé : deux onglets, pour ne pas défiler |
| Manuel : choix du modèle, fiche, valeur prévue, « Les autres modèles » | Gardé. Les messages « Chargement… » et « Ce modèle ne couvre pas ce moment » s'affichent à la place de la valeur |
| « Appliquer et fermer » | Gardé, fixé en bas |
| **Historique** : titre « Journal des prévisions », « Fermer » | Devient « Historique des relevés », avec retour et fermer |
| Explication, filtres spot / tous, relevés, modèles, « Vent manquant sur n h », heures (vent, modèle, houle), message vide | Gardé (« ⚠ » remplacé par une icône au trait) |
| **Langue** : cinq drapeaux seuls | Gardé, avec le **nom ajouté** à côté de chacun |
| **Widget** : titre de section « Widget » | **Retiré** (il répète le titre de la page) |
| Épingler le widget d'accueil et sa phrase | Gardé |
| **Application** : « Installer l'appli » ou « Ajouter à l'écran d'accueil » (iPhone) | Gardé ; les fenêtres d'installation ne changent pas |
| **Comprendre** : accroche, 3 chapitres, « La météo : bientôt. » | Gardé |
| Chapitre, leçon, outil à curseurs, « À retenir », « Dans Surf Log », Précédente / Suivante | Gardé. Le retour « ‹ Chapitre » devient la flèche de l'en-tête |

Dessinée : la leçon sur la période et son outil. Les deux autres outils (arrivée de la houle, vague qui casse) suivent le même modèle.

## 4. Vue Nouveau en thème clair

`captures/planche-4-clair.png`. Même composition que la maquette validée 09.

- **A** : « Brume marine », les couleurs claires que l'appli utilise déjà.
- **B (conseillée)** : blanc et bleu pâle, contraste plus fort, plus lisible au soleil.

Tout est **gardé** : favoris et conditions de ce soir, webcam et ses boutons, colonne Réglages / Où surfer / Carnet / Thème, Motivation (météo, phrase, planches), scène (spot, heure, Modèles, 2D / 3D, vent, houle, marée), heures et semaine. **Rien de retiré ni de déplacé.** Seules changent les couleurs ; les chiffres posés sur l'image restent blancs avec une ombre. Les couleurs de note sont assombries pour rester lisibles sur fond clair.

La scène et la webcam sont une photo d'exemple : la vraie 3D en clair n'est pas montrée.

## Questions pour le propriétaire

1. Niveaux : A ou B ? Et quelles photos pour les cinq niveaux ?
2. Planche : curseurs (A) ou molettes (B) ?
3. Sources en Auto : textes complets (A) ou résumés (B) ?
4. Thème clair : « Brume marine » (A) ou blanc (B) ?
5. D'accord pour retirer les cinq noms sous la barre de niveau, et le titre répété de la page Widget ?

## Vu en passant (rien changé)

- La page des sources dit « Vent : moyenne de ECMWF et de GFS », comme la fiche GFS. Depuis le 21 octobre, la règle est la médiane de tous les modèles (`DECISIONS.md`) : texte à vérifier avant de le reprendre.
- La leçon « Lire les cartes de l'appli » décrit les cartes de la vue Classique, pas la vue Nouveau.
- Les fenêtres « Comment le score est calculé » et « Comprendre les Combos » de `PreferencesDialog.kt` semblent ne plus être ouvertes par aucun bouton : non redessinées.
