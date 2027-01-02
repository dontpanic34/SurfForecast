# Refonte graphique : consignes pour coder

Tout ce qu'il faut est dans ce dossier. **Ne pose aucune question au propriétaire** : suis ces consignes ; pour un détail non prévu, prends le choix le plus prudent (garder l'existant), note-le dans `QUESTIONS.md` et continue.

## Règles du propriétaire
- Reproduire **la même chose que les maquettes**. Ne rien ajouter, ne rien retirer en dehors de ce qui est écrit ici.
- **Aucun APK.** Ne jamais pousser sur `unified` (ça fabrique l'APK) ni sur `web` (le site). Pas de pull request.
- Une page sans maquette reste telle quelle.
- Peu d'informations. Les infos principales en grand, les secondaires (degrés, kJ, coef, heure de marée) en petit et grisé.
- Pas de phrases ajoutées pour compenser. Vent : « offshore, side-off, side-on, onshore, glassy, vent de travers », jamais « sideshore ».
- Tout en français (et garder les traductions existantes à jour pour les nouveaux libellés : fichiers `Translations*.kt`).
- Dépôt public : aucun identifiant ni donnée personnelle.
- Dans l'interface, pas d'emoji et jamais la petite flèche pleine ▾ : toujours un **chevron au trait**.

## Style commun
- Police **Barlow** : `assets/polices/` (400, 500, 700, 800 ; licence jointe à embarquer).
- Texture « eau profonde » : `shared/src/commonMain/composeResources/**/bg_eau.webp` (déjà dans l'appli).
- Fond `#08141c` ; cartes : dégradé `#0a2a3a` à 80 % vers `#0a1c2a` à 95 % par-dessus la texture, bord `#2f6a7a` à 40 %, rayon 16.
- Sélectionné : dégradé `#0e6f82` à 40 % vers `#062235` à 60 % sur la texture, bord `#4fb8cc`. Non sélectionné : fond `#102a3a`, bord `#2a5566`.
- Accent `#8FD8FF`, souligné `#27c5e8`, jaune favori `#FFD21F`, grisé `#9fb0bb` / `#8c9ea9`.
- En-tête de page : « ‹ », titre centré 20 souligné (trait 3), « ✕ ». Les pages sont pleines, plus de fenêtres par-dessus l'accueil.
- **Icônes au trait** du propriétaire : sa planche `assets/icones/planche-du-proprietaire.png` est la référence ; les SVG joints sont mes redessins (viewBox 24, trait 1,6). Redessine sur le même modèle les autres icônes de la planche (profil, planche, couches, livre, globe, widget, webcam, cœur, plus).

Les fichiers `sources/*.js` sont le code HTML des maquettes : **toutes les tailles, couleurs et espacements** y sont (écran de 400 × 893). Ils ne sont pas à exécuter. Les chiffres, noms de spots et de planches des maquettes sont des exemples.

## Lots (un par session, dans cet ordre)
| Lot | Contenu | Maquettes |
|---|---|---|
| 1 | Police, texture, icônes, chevrons, composants communs (carte, puces, en-tête de page) | toutes |
| 2 | Réglages | 01, 02 |
| 3 | Carnet, ajout de session, liste, matériel | 10 à 13 |
| 4 | Choix du spot, carte de région, favoris | 04 à 08 |
| 5 | Vue Nouveau | 09 |
| 6 | Visite guidée | 03 |

### Lot 2 : Réglages (`PreferencesDialog.kt`)
- Bandeau Profil (vague) ; bloc 1 : Affichage « Nouveau » / « Classique » (Nouveau = vue simple, en premier), Taille du texte, Langue ; bloc 2 : Comprendre, Visite guidée ; bloc 3 : Widget, Plus de réglages ; Soutenir Surf Log ; version.
- « Plus de réglages » : Sources des prévisions, Historique des relevés, Développeur.
- Disparaissent : tuile « Où surfer », tuile « Matériel » (il passe dans le carnet), option « Ouvrir dans Brave » (à supprimer complètement). Sauvegarder / Restaurer le journal passent dans le carnet (lot 3 : ne les retire des réglages qu'à ce moment-là).
- « Où surfer » reste accessible depuis les deux vues : vérifie que la vue Classique garde un accès ; sinon garde-en un et note-le.

### Lot 3 : Carnet
- **Carnet (10)** : mois ; « Ce mois-ci », « Sessions », « Cette semaine » ; sous la semaine, le temps « motivation » avec une icône à 3 barres (plus de 💪) ; uniquement les jours surfés avec leur couleur (plus de calendrier complet) ; répartition ; « Tes meilleures sessions » : houle, vent, **marée par moment** (basse, mi-marée, haute) et non plus le coef, planche ; ligne « Les N sessions » ; en bas « Mon matériel » et « + Ajouter une session ».
- **Ajouter une session (11)** : titre = spot + chevron ; Avant-hier, Hier, Aujourd'hui, Plus tôt ; Début et Durée avec **heures et minutes séparées** (chevrons haut/bas, minutes de 5 en 5, garder le glissement du doigt) ; conditions ; planches et « + » ; « C'était comment ? » avec « Prévu … » ; note ; photo ou vidéo ; Enregistrer. Disparaissent : « Fin … », « de … à … », la barre de durée, « Vécu … », « (facultatif) ». Le choix du pic (spots à plusieurs pics) et les messages « conditions non gardées » restent.
- **Liste (12)** : filtres gardés (sans 💪) ; jours avec majuscule ; note et « Prévu » ; houle (période ; dessous : direction, degrés, kJ) ; vent ; marée (montante/descendante ; dessous : « 2 h avant haute · coef 78 ») ; note écrite, photo ; planche ; crayon et corbeille (confirmation gardée) ; en bas Sauvegarder / Restaurer.
  - L'heure par rapport à la marée n'est pas enregistrée aujourd'hui (`ConditionSnapshot`) : ajoute un champ facultatif pour les nouvelles sessions (avec migration Room, sans perte) ; les anciennes affichent seulement la phase et le coef.
- **Mon matériel (13)** : volume et « Aller plus loin » (replié, même contenu, bouton « i » gardé) ; poids et âge ; planches : étoile « principale », volume, type, crayon, corbeille ; « + Ajouter une planche ». Le formulaire de planche garde ses champs actuels, au nouveau style. Disparaissent : les puces « Je la sors » (`BoardConditionChips`), le réglage « Planche du jour » (`BoardDayModeChooser`), la phrase « Ces données restent sur ton appareil… ». Ne supprime pas les données enregistrées.

### Lot 4 : Choix du spot et favoris
- **Régions (04)** : recherche, favoris, onglets pays, tuiles de région (vent en haut à droite : flèche, provenance, km/h ; deux vagues mini et maxi ; **une seule vague avec la moyenne si l'écart est inférieur à 0,5 m**), « + Ajouter mon pic ». Vagues en trois tailles seulement. Couleur d'une vague = le calcul de la vue semaine (niveau du profil, houle, vent) du spot concerné ; une seule vague = celle du meilleur spot. Les couleurs des maquettes sont des exemples.
- **Carte d'une région (07)** : une ligne par spot (étoile, nom, vitesse, petite flèche, direction en lettres, trait avec petite vague, hauteur au-dessus) ; favoris en jaune ; photo IGN « © IGN ». Aucune vue liste. Hors de France, si les tuiles IGN manquent, utilise un fond uni sombre et note-le.
- **Favoris (05, 06, 08)** : **3 places** (au lieu de 5). Au début 3 places « + » ; le spot choisi prend la première place libre ; sinon étoile sur la carte. Gérer : liste avec étoile et poignée pour réordonner ; au-delà de 3, « Remplacer lequel ? » (3 noms). **Pas d'étoile dans l'en-tête.** Personnes ayant déjà 4 ou 5 favoris : afficher les 3 premiers sans effacer les autres de la mémoire, et le noter. Sur la maquette 08, la colonne « 3. Déjà 5 » se lit « déjà 3 ».
- « Où surfer ? » : ne pas le refaire (dossier à part).

### Lot 5 : Vue Nouveau (09 est la référence pour l'en-tête, les icônes et l'encart)
- En-tête : loupe, 3 favoris séparés par de fins filets dégradés ; sous chaque nom, **les conditions de maintenant** (demandé le 1er janvier 2027, à la place de ce soir) : hauteur en couleur, flèche, direction, km/h sans unité, sur une ligne. La place se prend sur la webcam.
- Colonne de droite et webcam : icônes au trait ; « Direct » avec chevron.
- Encart motivation : **jusqu'à 3 planches** à droite, à la place des heures de soleil, la plus proche en bleu, les autres grisées, chacune avec une jauge de la largeur du nom = ressemblance. La planche vient des sessions passées **bien notées du même spot** aux conditions proches (`SessionMatching.kt`), et non plus de `boardOfTheDay` ; sans session proche, rien. Aucune justification écrite, aucune icône de planche. Une phrase longue passe avant les planches (en afficher moins). La planche proposée n'apparaît **nulle part ailleurs** (ni en-tête, ni « Actuellement », ni bande des heures).
- Bande des heures : lever et coucher du soleil en doré à leur place ; l'heure ronde qui gêne disparaît ; **l'heure sélectionnée passe toujours devant** (le lever ou le coucher s'efface alors).
- Le reste de la vue ne change pas.

### Lot 6 : Visite guidée (03)
- 5 bulles : « Tes spots » (Touche un nom. La loupe pour en chercher un.), « La webcam » (Le spot en direct.), « La scène » (Vent, houle et marée à l'heure choisie. Le bouton en haut change 2D / 3D.), « La semaine » (Touche un jour pour voir ses heures.), « Le carnet » (Note ta session : l'appli garde les conditions.). « Passer », points, « Suivant », « C'est parti ».
- Elle s'ouvre au premier lancement de la vue Nouveau (appli et site) et depuis Réglages > Visite guidée. Code : `CoachMarks.kt`, `MainScreen.kt`, `SurfController.kt`.

## Thème clair
Non dessiné : il doit rester lisible (utiliser les couleurs du thème), sans nouveau dessin.

## Travail et enchaînement
- Branche unique : `claude/refonte`. Commits en français. Mettre à jour `docs/JOURNAL.md` dans le même commit (état : « codé, pas en APK »).
- Compiler et tester (réinstaller le SDK Android si besoin) :
  `bash gradlew --max-workers=2 --console=plain --continue :app:compileReleaseKotlin :shared:testAndroidHostTest :shared:compileKotlinWasmJs`
- Vérifier visuellement quand c'est possible (version web + Playwright) et comparer aux maquettes. Dire clairement ce qui n'a pas été vu à l'écran.
- Économiser le quota : pas de sous-agents, ne pas lire `mer3d.html` ni `repere.html` en entier.
- **Quand ton lot est fini et poussé** : préviens la session todo list (`session_01Rm26fysCQKfYwT7fDaH7du`) en 2 lignes avec `send_message`, puis crée la session du lot suivant avec `create_session` (`source_url` du dépôt, `source_revision` et `outcome_branch` = `claude/refonte`, titre « Surf Log refonte : lot N ») avec ce message :
  « Lis docs/refonte/LISEZMOI.md et code le lot N, sans solliciter le propriétaire. Aucun APK. » Puis arrête-toi.
  Si `create_session` est refusé ou indisponible, enchaîne toi-même sur le lot suivant.
- Si la compilation ne peut pas être réparée, pousse l'état dans une branche à part, note-le dans `QUESTIONS.md`, préviens la session todo et n'enchaîne pas.
- Après le lot 6 : écris dans `docs/A_FAIRE.md` ce qui reste, et le résumé à la session todo. **Pas d'APK.**
