# Todo list (31 décembre 2026)

La liste courante. Détails dans `PASSATION.md`, `A_FAIRE.md`, `AUDITS.md`, `AUDIT_REFONTE_1029.md`, `CONTRE_AUDIT_1029.md`. Rien ne se lance sans en parler au propriétaire ; maquette puis son « go » ; APK sur son ordre seulement.

## 1. Attend seulement son feu vert
- APK 1030 : barre des spots + quatre boutons webcam en touches avec globe (codés, 312 tests, jamais vus à l'écran).

## 2. Attend sa réponse ou son essai
- **Taille au bord** (maquette A choisie, multiplicateur par type abandonné) : la part partout ou WW3 en direct deux jours, puis « go » pour coder.
- **Modèles** (`MODELES.md`) : accord pour retirer DWD-GWAM et DWD-EWAM et changer les poids ? Ou attendre le reclassement de fin janvier.
- Retour sur l'APK 1029 : vue 2D, bouton 2D / 3D, vue du ciel nette, fluidité, webcam de jour (glisser, chevrons, heure).
- Capbreton : 300° aujourd'hui, mesure environ 290°.
- Observations Montalivet, chaque jour à 12 h 41 (`OBSERVATIONS_MONTALIVET.md`), puis caler la taille au bord.
- Seuil des baigneurs en 2D : eau à 18 °C ou plus.
- Petites tâches faites sans agent : oui ou non.
- Flèche de marée, encart 3D, Webcam « Direct » affiché à tort : voir `A_FAIRE.md`.

## 3. Refonte graphique autour de la vue simple (et audit 1029)
En cours : réglages, carnet, « Où surfer » d'abord. Maquettes v2 montrées, **attend son avis**. Rien de codé.

Demandé (voir `A_FAIRE.md`) : supprimer complètement « Ouvrir dans Brave » ; une photo de vague par niveau de profil ; carnet allégé (juste la ligne des sessions) ; à la place du coefficient, la marée où il surfe le plus.

Audit 1029 :
1. Reproduire et corriger : « + » sur la ligne Sessions, niveaux tronqués, formulaire de planche hors écran, deux fenêtres superposées.
2. Carnet et matériel.
3. Modèles (la maquette supprime la marée : à refaire) et choix du spot.
4. Réglages et leçons.

Pour chaque écran : liste de tout ce qui est affiché (gardé, déplacé, retiré), maquette, accord.

## 4. Spots
- **Décision (31 décembre)** : un spot ajouté doit avoir une vraie utilité. Les 403 spots de France (sur `claude/refonte`, pas en APK) sont provisoires : on garde ou on filtre selon le résultat du test du modèle côtier Météo-France / Shom. La carte de région attend ce résultat aussi.
- Fait : comparaison avec les spots relevés sur Duckrew (France : 49 présents, 31 à vérifier, 300 manquants). Aucun ajout.
- **Attend sa réponse** : ajouter d'abord les 15 manquants de Gironde et des Landes ?
- Ajouter les spots manquants (voir la décision du 31 décembre en haut de `A_FAIRE.md`), classés par région, avec orientation mesurée.
- Son fichier « région ; nom ; position » s'il le fait.
- Porspoder : la 3D montre encore le bourg.

## 5. Idées demandées (maquette d'abord)
- Refaire une visite guidée pour chaque nouveauté : le choix du spot, la vue et « Où surfer » (demandé le 1er janvier).
- Réglage « comme d'habitude » pour les modèles (demandé le 1er janvier, nom libre) : on touche « Modèle », on choisit le site qu'on consulte d'habitude (Surfline, Surf-Forecast, Yadusurf, Lacanau Surf Info, Windguru, Windy et autres grands sites), et l'appli prend les modèles que ce site utilise par défaut (la plupart des gens ne les changent pas). À vérifier d'abord : quels modèles chaque site utilise vraiment, et lesquels nous pouvons obtenir (Surfline annonce son propre modèle, LOTUS).
- Une option pour cacher des spots (demandé le 1er janvier). Rien de décidé sur la forme. Maquette faite (`docs/refonte-suite/cacher-spots/`), voir `A_FAIRE.md`.
- Bouée dans la vue 3D (vue du ciel), infos au toucher.
- Troisième vue « Carte » : la houle arriver, couleurs selon la taille. Vue d'accueil après la 2D et la 3D, pour regarder la houle, un peu comme « Où surfer » (précisé le 1er janvier).
- Parapluie sans planche dans le dessin 2D : **codé** (`docs/refonte-suite/parapluie/parapluie.patch`), à appliquer avec le prochain APK, sur son ordre (`docs/refonte-suite/parapluie/`).
- Refaire la pluie.
- Spot sans webcam : revoir la disposition, garder les boutons à droite (ils ne doivent pas monter en haut).
- Unifier la vue x4 de la carte (Où surfer) et le choix du spot.

## 6. À étudier (`AUDITS.md`)
- Litto3D (marée, spots rocheux), précision des prévisions contre les bouées, marées, vent mesuré, mentions des sources, vues Espagne et Portugal.

## 7. Plus tard
- **Idée, à essayer plus tard** : se servir des webcams pour contrôler la taille au bord annoncée par notre modèle. Le propriétaire est sceptique : commencer par un petit essai sur une seule webcam, et abandonner si ça ne marche pas. À voir avant : les conditions d'utilisation des webcams.
- Écran blanc sur iPhone, puis le site (`web`, rien sans accord).

## Carte de région (maquette interactive envoyée)
- Attend son avis et le zoom qu'il préfère (bouton « Mémoriser » de la maquette, à coller dans la conversation). Aucun code avant son « go ».
- Carte de région : mode E choisi (1er janvier) ; attendre son avis sur la dernière version de la maquette, puis son « go » avant de coder.
