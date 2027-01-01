# À faire

## Bande sous l'image : son avis sur la maquette (1er janvier 2027)
Dernière version : la maquette interactive (`maquette-interactive.html`), marée C à chevrons.
`docs/refonte-suite/bande-sous-image/`. À trancher : marée A, B ou C ; garder le coefficient sans le mot ; corriger les cases du lever et du coucher. Aucun code avant son « go ».

## Vue Nouveau en 3D : maquette à valider
- `docs/refonte-suite/vue-3d/` : place de « Modèles » et languette (variante C).

## Pic de houle dans l'encart : maquette à valider
- `docs/refonte-suite/pic-encart/`. À trancher : houle en baisse (rien ou « En baisse ») ; la planche favorite doit-elle apparaître quelque part (aujourd'hui l'étoile ne guide aucun conseil) ?

## Vue Carte : son avis sur la maquette 2 (1er janvier 2027)
`docs/VUE_CARTE.md`. Garder ou non la ligne « Pic … » ; aucun code avant son « go ».

## Boutons dans un encart dépliable : à valider
- Maquette `docs/refonte-suite/encart-boutons/` : valider la variante C (languette au bord droit, demandée ; A et B en réserve), le texte de la bulle et son ordre avec la bulle des couleurs.

## Essai « fonds fins » : décision du propriétaire attendue (1er janvier 2027)

Voir `ESSAI_FONDS_FINS.md`. Proposé : ne pas étendre aux autres ports ; d'abord comparer sur place La Gravière, La Piste et Santosha.

## Vent entre spots voisins : sa décision attendue (1er janvier 2027)

Diagnostic dans `docs/VENT_SPOTS_VOISINS.md`. À trancher : P1 (même calcul partout : médiane de 5 modèles et ressenti) ou rien ; et pour les tuiles de régions, modèle unique ou pas de vent (quota). Aucun code avant son accord.

## Taille au bord (31 décembre) : A choisie, reste un point et son « go »
A choisie ; multiplicateur par type abandonné ; relevé WW3 ajouté sur `main`. Reste : la part partout ou WW3 en direct deux jours (réexpliqué), puis le « go » pour coder. Ensuite : recalcul des parts chaque mois (`scripts/houle/taille_bord/ajuster.py`), 20 à 30 observations pour vérifier.

## Modèles (1er janvier) : le bilan se fait seul, décisions attendues
Chaque jour sur `main`, réponse dans `bilan-modeles.md` (branche `data`), protocole dans `COMPARER_MODELES.md`. Attend son accord : changer ou non les poids de la moyenne, garder ou non GWAM et EWAM dans la fenêtre « Modèles ». Mi-février : lire la réponse pour WW3 côtier, IBI et MARC (45 jours de lectures).

## Tri des spots : sa décision attendue (31 décembre)

**Réglé** (propriétaire, 1er janvier 2027 : spots, doublons et choix du spot sont déjà tranchés). Ne plus lui reposer la question ; le texte qui suit est gardé pour mémoire.

Tri à quatre critères dans `docs/TRI_SPOTS.md` : 26 doublons. À trancher : retirer les 12 doublons nets, ou les garder dans la liste avec la prévision du voisin. Ensuite : refaire le tri avec les positions corrigées (7 douteux) et avec l'essai à fonds fins (7 spots de Hossegor à Hendaye).

## Houle au bord : sa décision attendue (31 décembre)

Test sur les jours sans tempête fait (section 7 de `docs/HOULE_AU_BORD_RECHERCHE.md`) : l'écart entre WW3 et notre SWAN est constant à La Gravière, aux Cavaliers et à Anglet. Fait aussi : sept jours calmes de l'archive Shom (un jour par demande, reçu par mail ; dont les 30/11 et 1er/12/2026 observés : à Capbreton, WW3 donne environ 1,5 m, comme l'observation), reste à départager La Gravière à la plage.
Recherche faite : `docs/HOULE_AU_BORD_RECHERCHE.md`. À trancher : vérifier le WW3 côtier de Météo-France / Shom pendant 6 semaines (bouées, puis Montalivet et Capbreton) avant de toucher à l'appli ? Notre SWAN gelé en attendant.

## Refaire la pluie (31 décembre 2026)

Maquette seulement (vue 3D), aucun code dans l’appli, pas d’APK. Reproche du propriétaire : quand il pleut c’est illisible, trop rapide, envahissant, fatigant et pas crédible.
Deux propositions comparées à l’actuelle dans `docs/refonte-suite/pluie/` (`sh video.sh`) : A « Au large » (rideaux sous les nuages, aucune goutte), B « Fine » (gouttes rares, pâles, lentes).
État : **B « Fine » retenue pour la 3D**, et il demande la même chose en 2D : maquette `pluie-2d.jpg` (`node maquette2d.js`), **validée en 2D** aussi. **Codée** dans `docs/refonte-suite/pluie/pluie.patch` (à appliquer sur `unified`, base `b3867d93` : `git apply --index` ; s’applique avec celui de la bouée 3D). Rendu vérifié dans un navigateur, pas sur téléphone. Ni poussé sur `unified` ni en APK. Les rideaux de A sont calculés : à valider, il avait écrit « pas de pluie dessinée en code ».

## Spot sans webcam, vue Nouveau (31 décembre)
- Demandé par lui : les boutons à droite, pas dans l'en-tête.
- **A validée** (boutons sur la scène), avec « Où surfer » comme avec webcam.
- **A2 choisie** (`docs/refonte-suite/sans-webcam/maquette-2.png` : scène nettement plus basse). **Codée** sur `claude/refonte` (`ff1a8838`), pas en APK. À vérifier sur son téléphone : « Vue large », « 2D », la marée.

## Secteurs et spots français (31 décembre)

**Réglé** (propriétaire, 1er janvier 2027 : spots, doublons et choix du spot sont déjà tranchés). Ne plus lui reposer la question ; le texte qui suit est gardé pour mémoire.
- Demandé par lui : **essais réels** ; dans un même secteur, les spots qui ont les mêmes prévisions sont regroupés en un seul (partout, Bretagne comprise).
- Demandé par lui : sur les cartes, **pas de trait de rappel ni de surlignage** de la côte ; le trait de la vague va droit au point.
- Fait : premier essai sur la houle (MFWAM, 7 jours) : 96 spots essayés, 42 prévisions différentes. Reste : comparer le vent (service injoignable ce jour-là), le modèle long terme, puis proposer les spots gardés. Deux spots aux prévisions identiques peuvent casser différemment : le lui dire.
- Maquette des secteurs refaite sans traits, envoyée : **pas encore validée**.
- Découpage avec les noms envoyé (`secteurs/decoupage/`) : manque la liste exacte de la maquette. Vent à comparer. Capbreton : 290° retenu, à changer dans l'appli (encore 300°).

## À faire à la fin : infos privées (demandé le 31 décembre)

- Vérifier toutes les informations privées présentes dans le dépôt public (fichiers, images et historique), puis s’en occuper à la fin.

## Demandé le 31 décembre : spots et refonte
- (Spots : réglé, voir ci-dessus ; les deux lignes suivantes sont pour mémoire.)
- **Spots relevés sur Duckrew** (France, Portugal, Espagne) : un agent les compare aux nôtres, puis on voit avec lui lesquels ajouter. Le fichier reste hors du dépôt. Sa décision : on peut ajouter des spots (nom et position) ; leurs textes ne sont pas repris.
- **Ajout des spots** (décidé le 31 décembre) : la France, région par région. La carte d’une région se chevauche au-delà d’une vingtaine de spots : découpage en secteurs proposé, à valider.
- **Refonte graphique de toute l'appli** autour de la vue simple (webcam, vue 3D ou 2D, houle et semaine sur une page sans défiler), pas des retouches mineures. Maquette d'abord. Retours : statistiques du carnet, il aime la version ChatGPT, avec seulement les jours surfés en couleur à la place du calendrier (visuel montré, attend son avis) ; comparaison des niveaux, il préfère la version ChatGPT, avec les niveaux voisins du sien en plus.
  - Choisi le 31 décembre : matière « eau profonde » (photo d’eau de l’appli) et icônes au trait fournies par lui, redessinées en vectoriel. Police : Barlow. Rien de codé.
  - Demandé sur les maquettes : supprimer complètement « Ouvrir dans Brave » (pas encore fait dans le code) ; une photo de vague par niveau de profil ; dans le carnet, plus de détail de la dernière session, seulement la ligne des sessions ; à la place du coefficient, la marée où il surfe le plus (basse, mi-marée, haute).
  - Règle pour chaque page : moins d’infos, seulement ce qui est pertinent.
  - Carnet : « pas mal du tout ». Matériel et planches se gèrent depuis le carnet.
  - Réglages : retirer « Où surfer » et « Matériel » ; un seul mot pour le widget ; sources, leçons et le reste dans « Plus de réglages » (validé en maquette) ; la langue reste visible.
  - Affichage : la vue simple en premier, et renommer les deux choix en « Nouveau » et « Classique » (validé).
  - « Comprendre » et « Visite guidée » restent sur la page principale des réglages.
  - Réglages validés en trois blocs : affichage et langue ; Comprendre et Visite guidée ; Widget et Plus de réglages.
  - Refaire la visite guidée pour la nouvelle vue (l’actuelle a été écrite pour la vue classique). Maquette en 5 bulles validée.
  - Choix du spot : favoris et régions en vignettes, puis carte de la région avec une barre de houle par spot, colorée selon le niveau et le vent. Tuiles de région : nom, houle moyenne et vent, sans traits. Vent aussi sur la carte et la liste, avec l’unité ; barres en dégradé, couleur selon le niveau. Provenance du vent (O, NO…) écrite avec la flèche ; sur la carte, une ligne par spot (nom, vitesse, flèche, provenance) et une petite vague au trait en trois tailles (jamais immense), hauteur au-dessus du trait, couleur selon le niveau, favoris en jaune (carte validée). Vue liste supprimée (prévoir un autre moyen de mettre un spot en favori). Tuiles de région : vent en haut à droite (flèche, provenance, vitesse), vagues colorées : mini et maxi (choisi) ; une seule vague avec la moyenne si l’écart est sous 0,5 m (seuil proposé). Couleurs par le calcul de la vue semaine (niveau, houle, vent) : chaque vague prend celle de son spot, une vague seule celle du meilleur spot (validé).
  - Favoris : pas d’étoile en haut. Au départ, trois places vides ; un spot choisi prend la première place libre. Sinon, étoile à remplir sur la carte (validé). 3 favoris au lieu de 5 ; au-delà, demander lequel remplacer. Gestion (retrait, ordre) validée. À régler au codage : les personnes qui en ont déjà 4 ou 5.
  - Vue Nouveau : sous le nom de chaque favori (en haut), les conditions de maintenant (1er janvier, avant : ce soir) : houle en couleur et vent, sur une ligne, favoris séparés par des filets fins (validé). Place à prendre sur la webcam.
  - Carnet : l’emoji 💪 remplacé par une icône au trait (fait sur la maquette). « Ajouter une session » en page pleine, heures et minutes séparées (chevrons, glissement conservé) : validé.
  - Règle : pour « on peut dérouler », toujours un chevron au trait, jamais la petite flèche pleine (▾).
  - Carnet, liste des sessions (validée) : filtres gardés, jours avec majuscule, direction de la houle en degrés, marée précise (« 2 h avant marée haute », coef), kJ gardés, « Sauvegarder » et « Restaurer » en bas. Au code : l’heure par rapport à la marée n’est pas enregistrée aujourd’hui (seulement la phase et le coef).
  - Règle : les infos secondaires (degrés, kJ, coef…) restent visibles mais en petit et grisé ; la taille et la période sont les infos principales.
  - « Mon matériel » (validé en maquette) : page pleine. « Je la sors » et le réglage « Planche du jour » disparaissent. La planche proposée (tirée des sessions proches) s’affiche seulement dans l’encart motivation : son nom et une jauge de ressemblance de la largeur du nom, sans explication ; rien sans session proche. La mention « restent sur ton appareil » est retirée.
  - Encart motivation (validé en maquette) : jusqu’à 3 planches avec leur jauge à la place des heures de soleil ; une phrase longue passe avant les planches. Lever et coucher écrits dans la bande dorée ; l’heure ronde qui les gêne disparaît. L’heure sélectionnée passe toujours devant : si elle gêne le lever ou le coucher, celui-ci s’efface.
  - Tes icônes partout (vue Nouveau refaite avec) : validé. Rien n’est codé.
  - Reste à maquetter : Où surfer, comparaison des niveaux du profil, visite guidée avec les favoris, formulaire de planche, sous-pages des réglages, thème clair.
  - **Où surfer : la présentation ne va pas, dossier à part, à voir ensuite.**

## Demandé le 31 décembre (rien de validé pour le code)
- **Tester Litto3D (Shom/IGN) pour la marée et les spots rocheux** (Biarritz, Guéthary, Saint-Jean-de-Luz, Hendaye) : il couvre de la limite de la Charente-Maritime à l'Espagne (relevés 2020-2022) ; les bancs de sable ont bougé depuis ; accès à `diffusion.shom.fr` à autoriser.
- **Bouée dans la vue 3D** : une bouée posée dans l'océan, correspondant à la bouée la plus proche du spot (`BuoyCatalog`, déjà dans l'appli). Un appui dessus affiche les infos de cette bouée. Visible seulement en vue du ciel. But : redonner une place aux infos de bouée. Go donné le 31 décembre ; code prêt (`docs/refonte-suite/bouee-3d/bouee-3d.patch`), validée, codée sur `claude/refonte` ; à mettre dans la prochaine APK, quand il aura tout fini.
- **Troisième vue après 2D et 3D : une carte**, comme une carte météo, pour voir la houle arriver, avec des codes couleurs selon la taille. Maquette d'abord, puis son go. À étudier : source et volume des données (une grille de points), place du bouton (2D / 3D / Carte).

## Encart 3D : l'heure et le bouton 2D / 3D (30 décembre, image montrée, attend son accord)
- Sa demande : l'heure ne doit plus ressembler à un bouton (« Montalivet à 16 h ») ; bouton 2D / 3D dans l'angle, la vue (Dune, Large, Bord) à sa gauche ; en 2D, des photos vues de la dune.
- Aucune photo vue de la dune dans l'appli : seulement des vagues détourées vues de près et des plans d'eau (`bg_*.webp`).
- Proposé : 27 photos générées, un seul cadrage. Plat (2 : lisse, ridé) ; 0,5, 1, 1,5, 2,5 et 3,5 m, chacune en glassy, offshore fort, vent de travers, onshore modéré, onshore fort (25). Commencer par 3 essais.
- Cadrage accepté (A), avec un peu de plage devant, à sa demande : `docs/maquettes/photos-dune/cadrage.png` et les textes des 3 essais dans `textes.md`. Essais ChatGPT refusés (vagues deux à trois fois trop grosses, pas crédibles) ; Gemini : première image très bonne, mais à environ 2 m, elle devient la base (`2m-glassy.webp`). 2 m offshore fort reçue, bonne (`2m-offshore-fort.webp`). Méthode changée : une photo à 2 m par vent, les autres tailles calculées (`taille.py`), donc 5 photos au lieu de 27. Restent vent de travers, onshore modéré, onshore fort. On compare les 3 avant les 24 autres.

## Flèche de la marée (30 décembre, trois propositions montrées, attend son choix)
- Sa demande : elle ressemble trop à celle du vent. `docs/maquettes/fleche-maree.html` : A double chevron, B la mer avec une flèche, C triangle.
- Son choix : le 6 de `docs/maquettes/fleche-maree-chevrons.html` (double, qui avance). Codé sur la branche de travail, pas d'APK.

## Webcam : « Direct » affiché à tort (corrigé dans l'APK 1028)
- La caméra 2/3 de Montalivet (« plage nord », n° 6596) n'est pas un direct : c'est une courte vidéo enregistrée, rejouée en boucle (celle de 16 h 00 encore servie à 17 h 06). La pastille « Direct » de l'appli y est fausse, depuis l'APK 1026.
- Correction proposée : lire dans la page le type et la date de la caméra choisie (`playerOptions.collection`, `type` : `live`, `video` ou `pano` ; `media.date`), et écrire « Filmé à 16 h 00 » sans point rouge. Vaut pour toutes les caméras Viewsurf. GoSurf : à vérifier.
- Seule la 1/3 (n° 6590) est en direct chez Viewsurf à Montalivet.

## Webcam qui tourne : choisir où regarder (30 décembre, « Vagues seulement » codé, APK 1026 ; il en est content)
- Retour après l'APK 1026 : la double flèche ne veut rien dire pour lui, et il veut contrôler le déplacement en mode vagues. Maquette `docs/maquettes/webcam/glisser-sur-image.html`, acceptée, dans l'APK 1028, à essayer de jour sur téléphone : glisser sur l'image promène dans le dernier passage ; la double flèche disparaît, la pastille « Direct » ou « Vagues » ouvre les réglages ; zoomé, glisser à l'horizontale déplace la caméra, à la verticale déplace l'image. Mesuré sur le vrai direct : 50 ms par déplacement une fois la vidéo chargée, de 0,1 à 1,3 s sinon.
- Sa demande : la caméra 1/3 de Montalivet tourne et filme parfois la dune ; pouvoir choisir où regarder, 40 s de retard acceptées.
- Maquette `docs/maquettes/webcam/choisir-ou-regarder.html` (les images `FOND` et `PANO` sont à remettre : sa capture et la photo panoramique) : bande à glisser, mode « Vagues seulement » entre deux poignées, retard affiché.
- Direct vérifié le 30 décembre (ordinateur, lecteur officiel, 5 min 30 mesurées, pas sur téléphone) : c'est faisable.
  - Retour en arrière : 2 minutes dès l'ouverture (12 morceaux de 10 s) ; le lecteur y va en environ une demi-seconde.
  - Rotation régulière : 10 points par seconde (image ramenée à 480 de large), avec des pauses de 10 à 20 s ; environ 2 min 25 d'un bout à l'autre, 4 min 50 l'aller-retour. La dune (nord) occupe environ 70 s, le parking (sud) environ 55 s.
  - L'image du lecteur est lisible par l'appli (`canvas`), donc on peut reconnaître l'endroit. À essayer : la nuit, la pluie.
  - « Vagues seulement » : pendant la dune, rejouer les 70 s juste avant, puis revenir au direct ; retard d'environ 70 s, toujours dans les 2 minutes.
  - Bande libre : un endroit peut dater de plus de 2 minutes, absent à l'ouverture ; la maquette (40 s) est trop optimiste.
- Qualité : ce direct n'a qu'une seule version, 1920×1080, environ 400 kbit/s. Le démarrage à la meilleure qualité ajouté dans l'APK 1025 ne change donc rien à Montalivet ; les autres caméras Viewsurf ne sont pas vérifiées.

## Houle secondaire et clapot (30 décembre, maquette en cours)
- Sa demande : n'afficher la secondaire que si on la juge mauvaise pour le spot ; sinon, glisser le clapot dans l'encart de façon esthétique.
- Proposé, pas validé : au moins 7 s, au moins un tiers de la primaire, au moins 45° d'écart ; pastille « ≈ Clapot » sous la direction. La note compte aujourd'hui la secondaire comme un bonus : à revoir avec.

## Nuit du 30 décembre : où on en est (rien sur le site, aucune nouvelle APK)
- **Houle secondaire** : étudiée. Présente 42 % du temps sur 5 spots, elle ajoute +5 cm au bord en médiane, +66 cm au plus (calculs, jamais comparés à des vagues vues). Les fonds et la direction pèsent bien plus. Rapport et page d'essai : `docs/maquettes/nuit/houle-rapport.md`, `houle.html`. À décider.
- **Glisser entre les jours** : maquette `docs/maquettes/nuit/jours.html`. À juger au doigt.
- **Pics en double** : corrigé sur `claude/loving-archimedes-odjqrg`, testé ; pas sur le site ni dans l'APK. La capture du 30 reste inexpliquée.
- **Lisibilité sur le sable et photo de secours** : faites sur la même branche, vérifiées en images, pas sur téléphone.
- **Webcam et haut de l'écran** (en cours avec lui) : colonne à droite, webcam réduite ; il a envoyé son propre rendu, maquette faite dessus (`docs/maquettes/nuit/gen100-haut-ecran.py`), bouton « Vue Dune », « 1/3 » remis. Vue semaine reprise à l'identique de sa capture. Fond unique essayé puis refusé : encarts gardés, tous à la même largeur, coins ronds ; semaine plus haute ; voile sur l'heure choisie dans le graphique. Pointillés des jours raccourcis. Il attend aussi : changement de jour au glissement, relié à la vue 3D (dans la maquette complète d'abord). Fait dans la maquette complète (`frise.js`), à essayer au doigt ; attend sa confirmation avant le code de l'appli. Maquette : remplissage sous la courbe du même bleu que la semaine, pas de colonne voilée, houle seule centrée, avec direction et degrés sous les kJ. Sa consigne : maquette complète d'abord ; il confirme ; puis code dans l'appli ; APK seulement sur son ordre. Frise qui glisse : ligne à minuit (jusqu'à 24 h), sans voile sur la courbe (il n'en veut pas), à juger au doigt. En attente de son go pour l'appli.
- Vu au passage, non corrigé : Android ne relit pas la note prévue d'une session (corrigé le 31 décembre, à vérifier sur téléphone) ; un vieil onglet du site peut réécrire le journal ; la période de la houle secondaire n'est pas convertie en période de pic.

## Priorité : houle secondaire et taille au bord (demande du 30 décembre)
- Se renseigner (sources sérieuses) : la houle secondaire change-t-elle vraiment la taille des vagues surfées au bord ? Comment la combiner avec la primaire ?
- Si oui, réfléchir à une façon d'écrire « au large 2 m, au bord 1,40 m » dans l'appli (Duckrew l'affiche : au large, période, au bord avec un repère du corps). Au large = la bouée, au bord = les vagues surfées. La formule du bord existe déjà (`SwellAtShore`), avec la primaire seule.
- Sa piste : se servir des relevés de profondeur (bathymétrie, plateau continental : EMODnet, SHOM) pour calculer ce que chaque houle, primaire et secondaire ensemble, donne au bord. Départ : la feuille « Ce que ça donne au bord » (Komar et Gaughan calée sur Montalivet, 1,3 m à 14 s = 1,6 m).
- La vue de la bouée a disparu de l'écran principal : la remettre peut-être derrière un toucher, pas urgent. Maquette d'abord.

## Naviguer entre les jours en glissant (il aime, 30 décembre)
- Comme Duckrew : la ligne du temps défile sous un curseur fixe au milieu et passe d'un jour au suivant sans s'arrêter, sans toucher les jours du bas. Maquette à lui proposer après l'APK.

## Bug : liste « PIC » du journal remplie de doublons (30 décembre, priorité)
- Capture à 1 h 20 sur iPhone : en ajoutant une session à Montalivet, la section PIC affiche une quarantaine de pastilles « Montalivet » identiques.
- Sa demande : « je ne veux plus de bug de ce type ». Trouver d'où viennent les doublons (pics enregistrés en double ?), les nettoyer sans rien perdre, empêcher le retour, et ajouter un test. Regarder les autres listes du même genre.

- Cause probable : `SessionLogUi.kt` crée un pic au nom du spot quand la liste est vide ; les doublons déjà enregistrés restent. `addMicroSpot` refuse aujourd'hui un nom existant : vérifier la version du site (branche `web`), et n'afficher qu'un pic par nom.

## Photo de secours (quand la 3D ne marche pas), 30 décembre
- La photo doit remplir toute la scène : la vague en haut, de l'eau en dessous, sous les chiffres. Plus de vide sombre au-dessus.

## Taille des vagues dans la 3D (30 décembre, à valider par lui)
- La 3D dessinait plus gros que « Au bord » (2,4 m contre 1,8 m pour 1,6 m à 12 s). Maquette d'essai à 10 pastilles (`gen99.py`). S'il valide : même formule dans l'appli (`casse` dans mer3d.html et `breakingHeight`).

## Vague « Séries » (29 décembre)
Jugée « pas fou » sur son téléphone ; il a choisi « notre vague avec lèvre », faite dans la maquette (bouton « Vague », trois choix). Refaite d'après ses photos : un pic qui s'ouvre des deux côtés. À juger sur son téléphone (aspect et fluidité).

## Ordre des chiffres sur le sable (29 décembre, 21 h)
Vent (flèche à gauche, km/h sous le chiffre, rafales tout en bas) ; houle primaire et période, puis kJ, puis houle secondaire ; au bout la marée (de haut en bas : « Haute », 2 heures, jauge avec le temps restant entre une flèche en diagonale et le coef, 2 heures, « Basse » ; la prochaine en plus gros) ; plus de courbe de marée dans la carte ; titres Vent / Houle / Marée et séparateurs ; jours de la semaine cliquables. Fait dans la maquette ; à porter dans l'appli (remplace « disposition B »). Ses largeurs élargies dans « Placer » montrent des encarts à optimiser.

## Maquette, en cours (29 décembre, 23 h)
- Casse selon la période et jauge de marée : dans la maquette, à juger sur son téléphone.
- Mousse de la vague (vitesse unique, avance avec la vague) : faite, jugée « pas mal du tout » sur son téléphone. Mousse allégée sur les grosses vagues : à juger. Petites pointes au bord de l'écume : il ne les voit pas, abandonné. Mousse floue en vue Bord : confiée à l'agent de l'eau, secondaire.
- Eau peu crédible (sa remarque) : refaite (gen90), à juger sur son téléphone. Il n'a jamais vu de comparaison A / B / C, ne plus la lui proposer telle quelle.
- À porter ensuite dans l'appli, après accord : vent collé en haut, plus haut et plus bas du jour à gauche, « Modèles » dans la 3D, échelle de houle régulière jusqu'à 3 m puis resserrée jusqu'à 5 m (remplace « tassée au-delà de 2,50 m »).

## Prochaine APK : vue du ciel de la côte française (demande du 29 décembre, 23 h)
- Les 41 spots français sont générés (photos IGN nettes, relief, bâtiments), scripts dans `docs/maquettes/journee-3d/cote/`, rapport `docs/COTE.md`. **Pas branchés dans l'appli.** Images à refaire avec les scripts (une dizaine de minutes).
- À faire : refaire les 41 fichiers (38 Mo) ; décidé : toutes les images embarquées dans l'APK (agent dessus) ; brancher `seaTown()` ; utiliser le cap du rivage mesuré ; afficher « © IGN » ; corriger le point de Longeville (1,7 km du rivage) ; relire les 41 à l'oeil (côtes courbes, estuaires).
- Bâtiments trop hauts (sa remarque) : hauteurs multipliées par 1,6, correction prête (`gen98.py`). **Il est d'accord, mais plus tard** : ne pas l'appliquer avant qu'il le dise. À mettre alors dans la maquette et dans l'appli.
- **Avant l'APK des 41 spots** : l'APK passerait de 23 à 37 Mo environ ; le site l'héberge et Cloudflare Pages refuserait plus de 25 Mio par fichier (limite à vérifier). Trouver où le mettre, ou alléger les images.
- Vues de la côte, à décider avec lui : Longeville (Le Rocher, ou Les Conches / Bud Bud où sont deux webcams), La Torche (Porzh Karn ou Tronoën), orientation dans la base (compte pour la note ; mesure / base : Tarnos 297/265, Les Sables 234/200, Boucau 292/270, Hossegor 281/260, Jard 183/210, Morgat 100/160). Porspoder douteux.
- Vue Dune : des bâtiments cachent aussi la mer (Hendaye, Guéthary, Les Sables-d'Olonne, Quiberon surtout) ; ajouté au travail de l'agent.
- Vue du ciel de l'appli : rappel de sa part, ne pas trop dézoomer pour ne pas voir trop de ville. La maquette a déjà la vue rapprochée ; l'appli a encore l'ancienne, et la planche des 41 spots a été faite avec. À reprendre dans `mer3d.html`, puis revoir les 41 spots avec ce cadrage.
- Vue Dune des 41 spots vérifiée (`cote/points_de_vue.json`). Dans l'appli l'oeil est à 25 m : par le calcul, 38 bons sans rien toucher ; restent Bidart (10 m), Hourtin (60 m) et Quiberon (120 m). Avec l'oeil à 14 m comme dans la maquette : 23 bons, 3 dégagés en 15 à 20 m, 15 demandent un oeil plus haut (16 à 30 m). **Décidé (29 décembre)** : monter l'oeil juste ce qu'il faut sur ces 15 spots ; agent dessus, avec vérification en images.
- (Soulac corrigé dans la maquette, 25 m ; son idée : se déplacer un peu sur la côte, le moins possible, jamais 100 m ; à vérifier sur les 41 spots français.) Défaut vu à Soulac en vue Dune : une dune plus haute que l'oeil (14 m) cache toute la mer. Régler la hauteur et la place de l'oeil selon le relief de chaque spot, sinon d'autres spots auront le même problème.
- Flou seulement hors de France (Espagne, Portugal, Maroc : images à 10 m, sans bâtiments) : pas dans cette APK. Pour mieux : autoriser les orthophotos espagnoles et portugaises.
- L'envoi de l'APK attend toujours son accord.

## Programmé le 29 décembre à 20 h 51 (Paris)
Préparer les retours de l'appli (tableau ci-dessous, et PASSATION section 5) sur `claude/loving-archimedes-odjqrg` partie de `unified`. Sans push sur `unified`, sans APK. Commencé : « Maint. » et « vent de travers » faits (non compilés) ; le reste à faire.

## Ordre demandé le 29 décembre
1. **« Placer »** : livré dans la maquette ; au propriétaire de placer et de dire OK, puis relire `reglages/base`.
2. **Vagues : en pause** (essai de lèvre qui casse, texture de l'eau, écume de déferlante), à reprendre après.

## Retours sur la 1.0.1020 (faits dans la maquette, à porter dans l'appli après accord)

| Retour | Maquette | Appli |
|---|---|---|
| Webcam plus grande | fait | à faire |
| Barre du haut plus fine, noms de spots non coupés | fait, A par défaut (A / B / C à choisir) | à faire |
| Engrenage de la carte Motivation supprimé | fait | à faire |
| Fond : 3D seulement, rien dans les réglages généraux ; secours en images si la 3D plante, 3D réessayée au lancement suivant (proposé) | sans objet | à faire |
| Chiffres en une ligne sur la plage, disposition B, direction sous la flèche, sans « N » | fait | à faire |
| Ligne de chiffres déplaçable et agrandissable en entier | fait | à faire |
| Vrai sable en vues Bord et Dune (`bg_sable.webp`), à valider | fait | à faire |
| Détails centrés au-dessus de leur chiffre, « 18 rafales » | fait | à faire |
| Icônes météo lisibles en clair, repère « 1 m » hors de la courbe | fait | à faire |
| « Marée » et « Montante / Descendante » retirés, Modèles à la place | fait | à faire |
| Aucune ligne verticale | fait | à faire |
| Heure choisie : flèche qui monte, comme la vue avancée (reprendre le code de `TimelineWindRow`), autres flèches plus petites | fait | à faire |
| Échelle de la houle 1 à 4 m, tassée au-delà de 2,50 m | fait | à faire |
| Carte marée / vent / houle redimensionnable, tout grandit ensemble | fait | à faire |
| Vue du ciel : moins au milieu de la ville | fait | à faire (caméra `-430` à passer à `-340`, comme `gen38.py`) |
| « Now » en anglais sur la marée | absent de la maquette | fait sur branche (non compilé) |

## Vagues en 3D (29 décembre 2026)

Maquette animée sources dans `docs/maquettes/montalivet-3d/` (`python3 data.py `docs/maquettes/montalivet-3d.html` (photos aériennes IGN, curseurs houle / période / vent, vue large au zoom), à juger sur le téléphone.`docs/maquettes/montalivet-3d.html` (photos aériennes IGN, curseurs houle / période / vent, vue large au zoom), à juger sur le téléphone. python3 geo.py `docs/maquettes/montalivet-3d.html` (photos aériennes IGN, curseurs houle / période / vent, vue large au zoom), à juger sur le téléphone.`docs/maquettes/montalivet-3d.html` (photos aériennes IGN, curseurs houle / période / vent, vue large au zoom), à juger sur le téléphone. python3 build.py`) : photos, relief et bâtiments IGN, curseurs houle / période / vent, zoom. À juger sur le téléphone. Ensuite seulement : où la mettre dans l'appli et ce qu'elle remplace.

## Vagues plus réalistes, sur tous les téléphones (29 décembre 2026)

- Rendre les vagues 3D plus réalistes que la maquette actuelle (forme de la vague, écume, reflets, lumière dans l'eau). Maquette d'abord.
- Elles doivent s'ouvrir dans un simple navigateur, sur iPhone (Safari) comme sur Android, quel que soit le modèle.
- Qualité réglée toute seule selon la fluidité : la maquette ajuste déjà la netteté ; reste à alléger aussi les vagues et l'écume sur les petits téléphones.
- À essayer sur un vrai iPhone et sur un Android modeste. Pas encore commencé.

## Vue du ciel des autres spots (29 décembre 2026)

La plage et la ville en 3D n'existent que pour Montalivet. Avant de montrer la vue du ciel sur un autre spot, il faut sa propre photo aérienne et ses bâtiments (IGN, France seulement), sinon on verrait Montalivet sous un autre nom. À trancher : bloquer la vue du ciel hors de Montalivet en attendant, ou préparer d'abord les autres spots.

Côte entière (voir `docs/COTE.md`) : 179 spots générés par script. Reste, après accord : où héberger les fichiers et les télécharger à la demande dans l'appli ; corriger les coordonnées de spots signalées ; autoriser les hôtes d'orthophotos (Espagne, Portugal) pour de meilleures images ; relire les côtes courbes et les estuaires.

## Longer toute la côte en 3D (idée du propriétaire, 29 décembre 2026)

- Naviguer au doigt de Montalivet au Verdon (environ 20 km). **Plus de points plantés** (décidé le 29 décembre) : le titre en haut à gauche change tout seul quand on arrive sur un spot (Montalivet, Le Gurp, L'Amélie, Soulac, Le Verdon). Puis toute la côte aquitaine.
- Vérifié : les photos aériennes IGN répondent au Gurp et à Soulac, ces cinq spots sont déjà dans l'appli avec leur position et leur orientation.
- À faire : suivre la courbe de la côte (la scène suppose une plage droite), charger photo, relief et bâtiments par morceaux au fil du trajet, prendre les prévisions du spot le plus proche. Maquette d'abord, sur ce tronçon.

## Ciel en thème clair (29 décembre 2026)

Le ciel doit suivre l'heure choisie et la pluie : sombre la nuit même en thème clair, gris quand il pleut.

## Pluie en vraies images (29 décembre 2026)

L'effet de pluie actuel (longs traits blancs) fait filtre. À faire : images générées (ChatGPT / Gemini) sur fond noir pur, puis maquette de trois pistes avant de coder : A pluie fine selon les millimètres, B rideaux de pluie sous les nuages (conseillée, avec C), C ronds sur l'eau seulement. Pas de pluie dessinée en code.

## Prochaine version de l'APK (code écrit sur `unified` en local, attendre le « go » pour envoyer)

- Écrit : vent de la vue avancée dans une pastille sous houle/période/vent ; barre des heures avancée réduite ; rangée de 7 jours ; « km/h » retiré ; grosses flèches de marée ; phrase « Cette nuit… » retirée ; température de l'eau remontée.
- Non écrit : soleils sur l'horizon (non validés ; le lever et le coucher sont dans la barre des heures).

## Retours du propriétaire sur la 1.0.1020 (29 décembre ; pas d'APK avant la fin de ses retours)
1. Webcam trop petite (un peu plus grande qu'avant la 1020). Barre du haut trop grosse et pas belle : propositions en maquette.
2. Engrenage de la carte Motivation : retirer « Unité du vent », « Taille de la semaine », « Taille de la webcam » ; garder « Fond ».
   (À confirmer : « Valeurs par défaut » ; « Masquée » disparaît avec la taille de la webcam.)
3. À voir plus tard : les fonds proposés dans l'engrenage (3D, Photos, Scène, Graphique, Météo seule).
4. Bloc 3D (houle, période, vent) : mal aligné, assez moche. Supprimer le « N » (il servait à la boussole). Revoir la disposition : houle principale tout en bas de l'encart, à ras ;
   houle secondaire AU-DESSUS, en plus petit. (Compris : trois gros chiffres alignés en bas, les détails au-dessus.)
5. Finalement (annule le 2) : supprimer complètement l'engrenage de la carte Motivation. À régler : sans lui, plus de choix du fond (ni de retour à la 3D après un échec) ni de « Valeurs par défaut ».
6. Capture de la 1020 (17 h 19, envoyée sans texte). Vu dessus, pas demandé par lui : noms de spots coupés (« Montaliv. », « Capbreto. ») ; « Now » en anglais sur la marée ; vent plus haut que houle et période ;
   pastille Modèles loin de la courbe, avec un grand vide au-dessus de la courbe de houle.
7. Carte marée/vent/houle : doit se redimensionner comme la webcam et la 3D. La poignée du haut de la carte existe dans la 1020 (Scene3D.dragCurves) : à vérifier avec lui si elle ne répond pas ou si on la voit mal. Si la carte grandit, toutes ses parties doivent grandir (pas seulement le vide au-dessus de la houle).
7 bis. Il confirme : la poignée répond mais il n'a l'impression de changer que la 3D. Code : la carte grandit d'autant (curvesDp), 40 % vers la marée, 60 % vers la zone de houle, qui reste presque vide les jours calmes. À corriger : marée, vent et houle doivent grandir visiblement (courbe de houle à l'échelle de la hauteur, flèches et chiffres de vent un peu plus grands).
8. Houle : remettre l'échelle sur le côté (1 à 4 m) ; au-delà de 2,5 m les mètres peuvent être tassés (échelle non régulière).
9. Chiffres sur la plage : on garde le déplacement (appui long) mais de la LIGNE ENTIÈRE, plus de blocs séparés ; taille : supposée pour la ligne entière aussi (le dire).

Fait en maquette, à valider : chiffres sur la plage en écriture continue (?bas=A, B ou C), sans le « N » ; engrenage de la carte Motivation retiré et pastille « Modèles » à sa place ; plus de lignes verticales ; échelle de houle 1 à 4 m tassée au-delà.
Pas encore traité : fonds (à voir plus tard), redimensionnement de la carte marée/vent/houle (7), déplacement de la ligne de chiffres entière (9), « Now » en anglais dans l'appli.

## À trancher / valider par le propriétaire

- **Thème clair, soleil dans la carte Motivation, phrase dans la couleur de la note** : dans la maquette (29 décembre), à valider avant de porter dans l'appli.
- **Barre du haut** (retour sur la 1.0.1020 : webcam trop petite, barre trop grosse et pas belle) : choisir A, B ou C dans la maquette, puis porter dans l'appli.
- **Nouvelles phrases** (`docs/maquettes/phrases-2.md`) : dans la maquette, à valider avant l'appli. « Pas terrible aujourd'hui » et les variantes sont proposées par Claude.
- **Trois vues** (demande du 29 décembre) : vue du ciel, « Dune » (un peu haut, plage et océan), « Bord » (pieds dans le sable). La vue « Vague » est supprimée. Disposition inspirée de sa capture, en cartes séparées : maquette validée et portée dans l'appli (APK 1.0.1020).
- **Revoir les phrases** avec le propriétaire (demande du 29 décembre).
- **Taille selon la marée : abandonnée** (31 décembre, « trop relou »). Ne plus la proposer ; `MAREE.md` reste comme archive.
- **Trois traits de couleur sous chaque jour** (matin, milieu, après-midi) : dans la maquette 3D ; à valider, puis à porter dans l'appli.
- **Modèles à la volée** (publié le 14 décembre) : essai sur téléphone (bouton « Modèles », bande des heures, 7 boutons dans la barre) ; plus tard, si utile, compter EWAM et GWAM dans la moyenne après comparaison aux bouées.
- **Journal de session : choix du spot** (en ligne le 7 décembre, choix dans le titre) : essai sur téléphone (enregistrer une session à un autre spot et la retrouver dans le journal).
- **Safari 27 (iPhone), écrans dessinés au mauvais endroit** : correctif prêt le 4 décembre (réécriture des fonctions de passage de skiko). À confirmer sur un vrai iPhone : choisir un autre spot que celui touché d'abord, puis le questionnaire. Retirer le contournement quand skiko ou Safari le corrigeront.
- **Safari (iPhone), écran figé** : correctif publié le 4 décembre. À vérifier sur ton iPhone : premier lancement (choix du spot puis questionnaire), changement de spot, retour sur l'onglet. Plus tard : passer à Compose 1.13 (refonte des images sur le web) et retirer le contournement s'il n'est plus utile.
- **Mes pics et favoris de 1 à 5** : codé et publié le 3 décembre. À suivre : essai sur téléphone par le propriétaire (« Ma position » sur la plage, noms des pastilles) ; les points GPS de CHM, CM, virage de l'impasse, les impasses et Le Pin Sec pour vérifier les rapports.
- **Houle par pic avec SWAN** (essai du 3 décembre, résultats dans le journal) : à décider si on l'étend (autres houles et directions pour vérifier, puis Soulac–Montalivet avec la carte SHOM 20 m de la Gironde, puis toute la côte) et comment le montrer dans l'appli (maquette d'abord : liste directe des pics, sans nom de ville, décidé le 2 décembre). Tableau de coefficients Seignosse–Capbreton (13 pics, 11 directions × 6 périodes × 2 tailles) en calcul dans `swan-tableau.yml`, résultat dans `data/swan/tableau/`.
- **Vue satellite** (site et appli, 14 novembre) : la récupération des 12 mois (37 zones de 12 km) est finie ; vérifier sur téléphone et sur le site l'exploration libre de la côte (glisser, repères, « Poser ici », changement de zone) ; supprimer à la main la branche `sat` quand tu veux repartir sans les anciens dossiers de 8 km ; étendre à l'Espagne et au Portugal (liste de zones à ajouter, environ 0,5 Go) ; poser une zone sur un point hors des tuiles à la demande ; seuil de nuages (30 %) à ajuster.
- **Vue satellite, option « Haute qualité · IGN »** (21 novembre) : à vérifier sur téléphone et sur le site (chargement des tuiles, changement d'année, repères) ; idées : comparer deux dates côte à côte, rendu contrasté comme pour Copernicus, Espagne et Portugal (autres sources que l'IGN à trouver).
- **Ce que ça donne au bord** (codé le 13 novembre) : à vérifier sur téléphone et sur le site (petite ligne de l'encart Houle, feuille, curseurs) ; dire si les tailles collent à ce que tu vois ; corriger les types de spot par défaut si besoin.
- **Où surfer ? refait** (codé le 13 novembre) : à vérifier sur téléphone et sur le site (cadrage de la carte, lisibilité du bandeau, classement).
- **Écran webcam refait** (13 novembre) : à vérifier sur téléphone (plein écran en tournant le téléphone, lecteur Viewsurf qui démarre seul, vraies vignettes, pastille « ☆ Ajouter »). Droits d'utilisation du lecteur Viewsurf dans l'appli publique à vérifier (conditions Viewsurf ou leur poser la question). Page webcam sur le site : seulement si le propriétaire rouvre l'intégration (iframe).
- **Boussole « Où surfer ? »** (12 novembre, option A codée sur la branche) : à juger à l'usage, notamment si le point orange revient trop souvent.
- **Flèche 3 et icône de l'eau** : à juger à l'écran (l'icône de l'eau a été redessinée : thermomètre plein sur deux vagues).
- **Vent** : consensus de tous les modèles en ligne depuis le 21 octobre (médiane des vitesses, rafales les plus fortes). Décidé le 28 octobre : **on laisse tourner la collecte un mois de plus** (jusqu'à fin novembre) sans changer le vent. Bilan à mi-parcours dans le journal : les stations abritées donnent l'ancien consensus meilleur, mais la tempête de la semaine du 20 octobre a donné 60 km/h et rafales à 80 km/h et plus sur le front de mer (proche des 70 à 87 prévus par l'AROME HD). La station de Vendays est bonne pour la tendance, pas pour la direction du vent de plage. Idée : une **balise de plage** (anemomètre ouvert Windbird / Pioupiou, données publiques sans clé) chez le propriétaire, lue par la collecte puis par l'appli.
- **Coefficients de fréquence du volume** (+5 %, +10 %, +15 %) à valider.
- **Icônes B** de la semaine (le chiffre 1/2/3 règle aussi les segments) : à juger à l'usage.
- **Accueil en trois cartes et visite guidée courte** : à juger à l'usage.
- **Textes de l'échelle des niveaux** : à relire.
- **Liste des phrases** (`docs/maquettes/propositions-v3/phrases.html`) : dire lesquelles réécrire.
- **Marées de nuit sur la courbe** : aujourd'hui en texte « hors soleil » ; les mettre sur la courbe demande une bande de 24 h (à maquetter si voulu).

## À faire
- **Rapports de problème pour l'APK Android** (décidé le 12 novembre, « plus tard ») : le site les envoie déjà ; faire pareil dans l'appli (même relais `/api/report`). Pas de ntfy (décision du 12 novembre) : le propriétaire consulte la carte « Problèmes signalés ». Ancienne note : secret `NTFY_TOPIC` et appli ntfy sur le téléphone du propriétaire.
- **Page blanche iPhone** : une utilisatrice a toujours un écran blanc après la mise à jour d'iOS. Lui demander d'ouvrir `surflog.fr/diag.html`, « Copier le diagnostic » et de l'envoyer (navigateur, version d'iOS, WebGL), puis réparer selon ce qu'il montre.
- **Orientations des plages** : France faite à 27 spots sur 41 (voir le journal) ; à vérifier : les 14 spots incertains (jetées, embouchures, rochers) ; Espagne, Portugal et Maroc à mesurer avec une autre source (satellite de la NASA, environ ±10 à 15°).
- **Vue satellite récente du spot** (Copernicus Sentinel-2, niveau 1) : attend le compte Copernicus Data Space du propriétaire ; identifiants dans les secrets GitHub, jamais dans le dépôt.
- **Où surfer ? et mode surf trip** (19 octobre) : le calcul, l'écran jour par jour (option B), la ligne des réglages et l'encart sous la vue semaine sont codés (voir le journal). La **carte** est refaite façon carte météo (ruban + pastilles, jour + moment, conseil du coin) : à vérifier sur téléphone ; idée : affiner avec le propriétaire les orientations de plage du catalogue (Gironde d'abord). Reste aussi : la **pastille sous le nom du spot**, les **traductions** (EN, DE, NL, ES), la règle d'apparition à valider (3 jours sur 7 sous 2 étoiles), vérifier sur téléphone (durée du calcul, rayon 500 km, spots sans orientation), puis le cahier à développer ensemble dans `docs/CAHIER_SURF_TRIP.md`.
- **Vérifier sur téléphone le journal de session refait** (14 octobre) : barre de début, durée, « + Planche », « Prévu · Vécu » en couleur, « + » central de la barre du bas, anciennes sessions (étoiles lues comme des libellés), historique des relevés (Réglages > Aide). Le glisser des encarts (appui long) et les couleurs de la carte Météo aussi.
- **Journal de session, restes** : la photo qui remplit l'heure (idée de la maquette `journal-session-idees.html`, pas faite). Décidé le 14 octobre : pas de « Je pars surfer » ; le bandeau « Tu as surfé hier ? » existe déjà, on n'y touche pas.
- **Loupe de spot dans l'en-tête** (maquette `entete-spot-favoris.html` : 5 en-têtes et 5 façons de placer les favoris, à valider ; la première maquette `loupe-spot.html` est abandonnée : « 1 2 3 » pas compris) : loupe à gauche du nom, ouvre le choix du spot avec recherche active, pastilles 1 2 3 par spot pour choisir la place de favori.
- **Planche du jour, suite** : tenir compte de la marée. Décidé le 14 octobre : la planche par heure existe déjà, pas de phrase d'explication (trop long).
- **Vérifier sur téléphone** le trait de marée (collé au graphique, mot Montante/Descendante dessous, flèches, horaires).
- **Relecture des traductions (EN, DE, NL, ES)** : tout est traduit et relu une fois par l'assistant, pas par un humain ; certains textes composés (phrases du jour) peuvent sonner bizarre, et quelques libellés sont longs en néerlandais (ex. « Gemotiveerd » coupé). À relire par un locuteur ; tout texte français ajouté doit recevoir sa traduction.
- **Coefficient estimé** : comparer, quand api-maree.fr revient, le coefficient calculé (marnage de Brest d'Open-Meteo ÷ 6,1 m) aux vrais coefficients sur une quinzaine de jours, et ajouter un facteur de correction si l'écart est systématique. La copie des marées est faite depuis le 14 octobre dans le KV Cloudflare (voir JOURNAL).
- **Ligne « Mesuré » dans Actuellement** (à reprendre quand le propriétaire sera concentré dessus) : tout est codé sur la branche (relais `functions/api/obs`, `ObservedNow`, ligne sous la bouée) mais **pas publié**. Pour la mettre en ligne : ajouter la variable secrète `METEOFRANCE_API_KEY` dans le projet Cloudflare Pages (Settings, Variables and Secrets), puis le « go ».
- **Corriger le prévu avec le réel** (idée du 13 octobre) : décaler les 3 à 6 prochaines heures vers la mesure de la station ; à maquetter avant de coder.
- **Vent mesuré** (collecte en place depuis le 13 octobre) : après 3 à 4 semaines de relevés (`data/obs` sur la branche `data`), comparer chaque modèle de vent à la station la plus proche de chaque spot, choisir les poids du vent, puis afficher « mesuré » dans l'encart Actuellement. Lacanau n'a pas de station qui mesure le vent : choisir une station voisine.
- **Cheminées basses et ligne de temps** : codées le 13 octobre, vérifiées avec de fausses données ; à juger sur le téléphone (hauteur 32 dp, blocs de nuit, ligne de temps dans Actuellement, ligne d'infos de la météo).
- **Option « Bulletin marine »** de Météo-France (rubrique Prévisions du portail) : à regarder.
- **Vigilance Météo-France** (vent violent, vagues-submersion) : idée, pas de maquette.
- **`unified` (appli Android)** : en retard depuis `d2f3cff`. À publier seulement sur demande.
- **Légendes qui évitent le point** : fait pour la courbe de marée et le déroulé ; à étendre aux autres encarts (houle, vent, semaine) s'il en reste qui se recouvrent.
- **Taille des flèches de clapot** : taille moyenne fixe, pas de règle.
- **Windguru, Windy, Yadusurf** : pas lisibles automatiquement ; relever à la main si on veut les comparer.

## Idées gardées
- « Tu surfes sur quoi ? » en choix multiple dans le matériel.
- Nettoyer les anciens réglages inutilisés (`volume_level_idx`, `body_height_cm`, `body_fitness`, `stars_offset`, `show_*_card`).
- Nuages : transitions plus douces si un défaut revient.

## Bouées (13 octobre 2026, à décider)
- **Candhis (Cerema)** : réseau national de bouées, données sous licence ouverte Etalab 2.0 (citer le Cerema et l'organisme de la campagne, la date de mise à jour, ne pas altérer les données). Bouée temps réel la plus proche des spots de Gironde : **03302 Cap Ferret [TR]** (mesure toutes les 30 min : H1/3, Hmax, Th1/3, direction au pic, étalement, température de l'eau). Une API existe (clé gratuite à demander au Cerema, voir `docs/HOULE_AU_BORD_RECHERCHE.md`) ; aujourd'hui les chiffres sont dans la page web de la station. Le serveur n'autorise pas l'appel direct depuis le navigateur (pas d'en-tête CORS) : il faudrait un petit relais. À étudier : demander un accès propre au Cerema, ou regarder les jeux de données sur data.gouv.fr.
- **Mesure de l'appli contre la bouée** (premier essai, 11 au 13 octobre, Cap Ferret) : le mélange actuel (hauteur de MF-WAM + période de GFS Wave) donne environ 845 kJ à 7 h le 13, la bouée environ 534 kJ ; MF-WAM seul ou ECMWF seul sont à environ 10 % de la bouée, avec leurs propres périodes. La période de GFS Wave est plus longue d'environ 2 s que celle de la bouée (définitions un peu différentes, à vérifier).
- **WaveWatch III** : c'est le modèle derrière GFS Wave (déjà utilisé). Pas d'autre source WW3 nécessaire pour l'instant.
- **Consensus des modèles de vagues** (validé dans le principe le 13 octobre) : test sur 48 h contre la bouée de Cap Ferret, écart moyen d'énergie : appli actuelle +95 %, GFS Wave +84 %, MF-WAM +43 %, médiane des 3 modèles +32 %, ECMWF seul +20 %. Tous les modèles surestiment ; le consensus est bien meilleur que le mélange actuel, mais ECMWF seul est meilleur sur cet échantillon (une seule bouée, 48 h, périodes de définitions différentes). À refaire sur plusieurs semaines avant de coder.
- **Bouée de référence par spot** : liste des 27 bouées Candhis temps réel dans `docs/BOUEES_CANDHIS.md`. Choisir la bouée à la main pour chaque spot (exposition, profondeur), pas la plus proche automatiquement : par exemple Royan (14 m de fond, à l'entrée de l'estuaire) est la plus proche de Montalivet mais ne voit pas la même houle que la côte ouverte. Afficher le nom de la bouée et la distance. Spots sans bouée raisonnable : ne rien afficher.
- **Deux consensus** (idée du propriétaire, 13 octobre) : un consensus court terme (J+0, J+1) qui pèse davantage les modèles fins et ceux qui collent le mieux à la bouée de référence du spot, et un consensus long terme (J+2 et plus) fait des modèles globaux ; fondu entre les deux autour de J+2 pour éviter un saut. Les poids viennent de la comparaison avec les bouées, pas d'un a priori. Départ proposé tant qu'on n'a pas l'historique : court terme = MF-WAM + ECMWF (GFS Wave écarté, il surestimait de +84 % sur le test) ; long terme = médiane des trois.
- **Phase de test et journal de fiabilité** (idée du propriétaire, 13 octobre) : l'appli garde déjà un journal de prévisions sur le téléphone (2 jours, seulement quand l'appli s'ouvre). Proposition : une collecte automatique côté dépôt (tâche planifiée GitHub) qui enregistre, pour chaque spot de référence, les prévisions de chaque modèle à J, J+1, J+2 (et plus) et la mesure de la bouée, puis une page « Fiabilité » dans l'appli qui compare prévu et réel. Phase de test de 3 à 4 semaines, puis poids figés et suivi léger. Aucune clé ni donnée personnelle dans le dépôt public (sources à citer : Open-Meteo, Cerema).

## Reste après la refonte (13 octobre, soir)
- **Restyler les pages internes** Profil (questionnaire) et Matériel avec `SettingsKit`.
- **Aperçu avec les vraies valeurs de chaque modèle** sous le choix manuel (maquette `modeles-prevision`) : demande de récupérer les modèles non choisis pour les afficher ; pour l'instant, une fiche (finesse, portée, usage).
- **Séparer vent et météo** en manuel (aujourd'hui un seul choix « Vent et météo » règle le vent et le ciel).
- **Recaler les seuils d'énergie des profils** après le passage au consensus (les kJ sont plus bas) : à faire avec les premiers relevés contre la bouée.
- **Bouées hors de France** (Espagne, Portugal, Royaume-Uni) pour les spots sans bouée proche.
- **Bilan de la phase de test** (relevés des prévisions et des bouées) : à faire dans 3 à 4 semaines.



## Statistiques anonymes : réglage Cloudflare à faire par le propriétaire
1. Cloudflare > Workers & Pages > KV : créer un espace nommé `surflog-stats`.
2. Projet Pages `surflog` > Settings > Bindings : ajouter une liaison KV, nom `STATS`, espace `surflog-stats` (production).
3. Settings > Variables and Secrets : ajouter le secret `STATS_KEY` avec une longue clé de ton choix (ne jamais l'écrire dans le dépôt ni dans le chat).
4. Redéployer (un nouveau push suffit), puis ouvrir `https://surflog.fr/api/stats/` et entrer la clé.

- **Vraies prévisions par commune** (3 décembre) : IBI (Copernicus Marine, 1/36°, environ 3 km) essayé pour lundi 30 novembre et mardi 1er décembre : **même houle à Capbreton (La Piste), Hossegor (La Gravière) et Seignosse (Les Bourdaines)**, environ 2,1 m à 13-14 s de nord-ouest ; la grille de 3 km ne voit pas l'effet de la fosse sur la plage. IBI ne règle donc pas le problème. Pistes restantes : coefficients par spot calés sur les observations du propriétaire (journal de sessions), ou modèle de vagues côtier maison (bathymétrie SHOM, gros chantier). Collecte d'essai : `scripts/collect/ibi.py`, `collect-ibi.yml` (sur `main`), résultats dans `data/ibi/` (branche `data`). Les 13 pics du sud des Landes restent sur la branche, pas en ligne.

## Maquette 3D de Montalivet : étapes suivantes (après validation de la houle)

1. Vent : fait en maquette le 29 décembre, à valider (jamais « side-shore »).
2. Couleurs et lumière de l'eau, faces des vagues moins noires, sable humide.
3. Vue depuis la dune (4 à 5 m de haut), échelle verticale facultative tous les 20 cm.
4. Direction de houle et marée en réglages ; distinguer hauteur au large et au bord.
5. Téléphone : qualité qui s'adapte, reprise si le rendu 3D est coupé, image de secours, essai iPhone.
6. Idée à trancher : ouvrir la vue 3D depuis « Ce que ça donne au bord » (vue avancée), avec la taille au bord déjà calculée par l'appli.

## Ciel de l'appli : une seule heure à la fois

Maquette `docs/maquettes/ciel-heure/` à valider avant de coder. Disparaîtrait : le ciel de toute la journée étalé de gauche à droite, remplacé par la bande d'icônes heure par heure.

## Houle et vent dans le décor 3D (maquette `docs/maquettes/journee-3d/`, 29 décembre)
- À valider par le propriétaire sur son téléphone : lisibilité, fluidité (ciel et mer 3D ensemble).
- Régler la taille des vagues d'après son ressenti (curseurs taille et période).
- Si validé : décider comment porter la 3D dans l'appli Android et sur le site, et que faire sur les téléphones trop lents.
- Maquette : ciel (gen45) à valider ; eau, écume et oyats (gen46) à valider ; mode « Placer » (tout déplacer et redimensionner, « C'est OK » enregistré) à faire.

## Note : houles croisées (idée gardée, pas validée)

La houle secondaire ne fait qu'ajouter de l'énergie, même quand elle croise la primaire. Essayer une pénalité de croisement sur ses sessions, lui montrer l'effet, puis attendre son go. Détails : `docs/IDEES_NOTE_HOULE.md`.

## Vue 2D : estampe japonaise à la place des photos (30 décembre)
- Il préfère une estampe générée par IA à une photo réaliste. Première image reçue, validée par lui comme 1 m sans vent : `docs/maquettes/estampe/1m-sans-vent.webp`. Un seul décor (ciel, plage, herbes, surfeur), seul le plan d'eau change.
- `docs/maquettes/estampe/tailles.py` en tire 0,5 / 1,5 / 2 / 2,5 m (`planche.webp`), décor au pixel près ; attend son avis. Le 0,5 m ressemble plutôt à 0,7 m.
- À générer : offshore fort, vent de travers, onshore modéré, onshore fort ; puis mer plate et 3 à 3,5 m. Le bouton 2D / 3D vient après.
- Essai avec un surfeur dans le tube et un longboardeur en hang five : raté, abandonné (« pas ouf tant pis »). La deuxième vague de cet essai est gardée, sans les surfeurs : `1m-sans-vent-2-vagues.webp`, proposée comme nouvelle base, attend son avis.
- Offshore fort reçu (`1m-offshore-fort.webp`), décor identique au sans vent. `tailles.py` refait : les deux vagues grandissent, la principale passe devant ; 1,5 et 2 m sont maintenant à la vraie proportion (la première planche les faisait trop petites). À 2 m la deuxième vague est presque cachée. Au-delà de 2 m, il faut une image à part. Prochain : onshore fort, puis travers et onshore modéré.
- Textes pour Gemini : commencer par ce qui change ; « garde exactement » en tête lui fait presque tout garder. Joindre l'image sans vent.
- Premier essai d'onshore : plan d'eau bon, mais la vague creuse encore ; gardé pour l'onshore modéré (`1m-onshore-modere.webp`), attend son avis. Gemini recopie la vague de l'image jointe : pour l'onshore fort et le travers, joindre `decor-sans-vagues.webp` (vagues effacées) et décrire les vagues.
- Remarque de lui : sans vent et offshore se ressemblent trop (creux tous les deux). Proposé : l'image sans vent actuelle devient l'offshore léger, et un vrai sans vent à part (miroir, vague ronde).
- À sa demande, le plan d'eau de l'onshore modéré est gardé, vagues effacées : `decor-onshore-sans-vagues.webp`, à joindre pour les prochains onshore. Sert aussi pour « pas de vagues, vent onshore ».
- Onshore fort reçu (`onshore-fort.webp`) : vagues molles qui sectionnent, réussi. La vague y est plus petite que sur les autres (60 px contre 110 : environ 0,6 m), à agrandir pour faire le 1 m. La méthode marche : joindre un décor sans vagues et décrire la vague. Suivant : vent de travers, puis vrai sans vent, puis grosses vagues.
- Vent de travers reçu (`vent-de-travers.webp`) : la vague sectionne, face debout. Plan d'eau proche de celui de l'onshore. Vague un peu petite (environ 0,75 m), à agrandir. Suivant : vrai sans vent, puis grosses vagues.
- Vent de travers refait par lui avec le décor calme (`vent-de-travers.webp`) : sections sur les deux vagues, presque pas de moutons, bien distinct de l'onshore ; la partie centrale creuse encore un peu. L'ancienne version, avec les moutons, devient `vent-de-travers-fort.webp` (proposé, attend son avis).
- Vrai sans vent reçu (`sans-vent.webp`) : eau miroir, réussi. L'ancien sans vent (`1m-sans-vent-2-vagues.webp`) devient l'offshore léger. Tous les vents sont là. Reste : grosses vagues (3 m et plus, crête au ras de l'horizon, cassant plus loin), puis mettre les vagues à la même taille et maquetter l'encart 2D.
- Grosses vagues offshore reçues (`grosses-offshore.webp`) : très réussi, casse plus loin, mousse au bord. À l'échelle du 1 m de référence (perspective du surfeur et de l'horizon), elle fait environ 2 à 2,5 m : à agrandir un peu pour 3 m et plus. Reste la même par vent onshore, puis échelle commune et maquette de l'encart 2D.
- Grosses vagues onshore reçues (`grosses-onshore.webp`) : plus rien à générer. Maquette à toucher `docs/maquettes/estampe/vue-2d-estampe.html` : 7 tailles (0,5 à 3,5 m) x 7 vents, 6 ciels en calque (dégagé, nuageux, couvert, pluie, coucher, nuit), environ 3 Mo d'images. Attend son accord avant tout code.
- Ses remarques, prises en compte : la grosse vague cachait le plan d'eau, donc on ne lisait plus le vent dès 2 m. Horizon remonté, crête toujours sous l'horizon, texture propre à chaque vent (miroir, rides, traits obliques, moutons). Conséquence : de 2 à 3,5 m la hauteur dessinée est resserrée, elle n'est plus à l'échelle exacte.
- Outils : `docs/maquettes/estampe/outils/` (`serie.py` fait les images, `ciels.py` les ciels et la pluie, `maq.py` la page) ; ils lisent les images d'origine sous leurs noms de travail : base = 1m-sans-vent, base2 = 1m-sans-vent-2-vagues, off = 1m-offshore-fort, on = 1m-onshore-modere, onfort = onshore-fort, travers = vent-de-travers-fort, travers2 = vent-de-travers, miroir = sans-vent, gros = grosses-offshore, groson = grosses-onshore.
- Retour : à partir de 2 m on ne voyait qu'une vague ; ajouté une deuxième vague décalée et une ligne au loin, tirées de l'image du même vent. Les nuages dessinés par le code sont refusés (« immondes ») : deux planches à générer par lui (nuages de beau temps ; nuages gris, soleils, lune, éclair) sur fond magenta uni, que je découpe et place au hasard pour ne jamais avoir le même ciel. Ne pas coder avant son accord.
- Planche 1 de nuages reçue (`planche-nuages.webp`) : 9 nuages sur 12 utilisables, posés au hasard (`essai-nuages.webp`). Les 3 volutes en plumes sont proposées à écarter : elles ressemblent à des petites vagues et gardent un reste de rose. Attend la planche 2 (gris, soleils, lune, éclair, brume, mouettes).
- Planche 2 reçue (`planche-mauvais-temps.webp`), les deux planches sont dans la maquette (`vue-2d-estampe.html`, aperçu `meteo.webp`) : 9 ciels (dégagé, peu nuageux, nuageux, couvert, pluie, orage avec éclair, brume, coucher de soleil, nuit), nuages tirés au hasard, mouettes de temps en temps. Les 3 volutes en plumes ne sont pas utilisées. Attend son accord avant de coder.
- Retour : le surfeur dénotait (noir pur) et la brume faisait des taches sur l'eau. Surfeur passé en indigo, cheveux bruns, trait adouci (`outils/surfeur.py`) ; brume refaite en voile dégradé qui efface l'horizon, sans nuages posés sur l'eau (le banc de brume de la planche 2 n'est plus utilisé). Aperçu `retouches.webp`. Attend son accord avant de coder.
- Il trouve le surfeur trop générique : six personnages qui changent selon les conditions (planche reçue `planche-personnages.webp`). Planches de surf redessinées par `outils/persos.py` après ses remarques : une seule dérive sur le longboard, planches debout plantées le nez dans le sable avec les dérives en haut, longueurs réalistes (`personnages-corriges.webp`). L'ancien surfeur est effacé du décor (`outils/efface.py`). Règle provisoire : nuit = lanterne ; pluie ou orage = parapluie ; 2,5 m et plus = poncho ; onshore ou travers fort = assis avec son chien ; 1 m et moins = longboardeuse ; sinon = court à l'eau. Attend son accord avant de coder.
- Planche de personnages RETENUE : `planche-personnages-retenue.webp` (planches vues de dessus avec pad, debout nez en l'air). Utilisée telle quelle, découpée par `outils/persos2.py`. Les planches redessinées par `outils/persos.py` ne servent plus.
- Son idée : quand on ne surfe pas, le personnage fait autre chose. Planche `planche-activites.webp` reçue et dans la maquette : trop gros pour le niveau = filme ; trop de vent et pas gros (1,5 m et moins) = cerf-volant (il bouge, fil dessiné) ; plat = balle avec le chien ; moyen (onshore) = balade avec le chien ; nuit = regarde les étoiles. Bon = court à l'eau ou longboardeuse. Chien : golden roux caramel, jamais le shiba. Retirés : poncho debout, assis avec shiba, planche et lanterne. Mer plate ajoutée (`<vent>-00`). Dans la maquette « trop gros » suit trois niveaux d'essai (1 m, 2 m, 3,5 m) ; dans l'appli, utiliser la note et les réglages de la personne. Attend le parapluie sans planche, puis son accord avant de coder.
- Son idée : des surfeurs dans l'eau. Planche 1 reçue (`planche-surfeurs-1.webp`) et placée : une personne sur le nose jusqu'à 1 m (gauche ou droite au hasard), une ou deux assises au large dès que ça surfe ; personne si plat, gros vent, orage ou nuit (`dans-leau.webp`). À recevoir : planche 2 (tube, cutback, top turn) et planche de baigneurs pour le plat (demandée aussi par le propriétaire), plus le parapluie sans planche.
- Planche 2 reçue (`planche-surfeurs-2.webp`) et placée (`manoeuvres.webp`) : tube (sans vent ou offshore, 1,5 m et plus), cutback et top turn (1 m et plus), au hasard, à droite ou à gauche en retournant l'image. Les surfeurs sont vus de face, donc backside ; il le sait, pas gênant à cette taille. Restent à recevoir : baigneurs, parapluie sans planche.
- Ses corrections sur les surfeurs : nose loin du curl, en milieu ou haut de vague (fait) ; à 1,5 m plus de tube, la personne est en bas de vague et prépare son bottom (fait, `placement-surfeurs.webp`) ; à 2 m le tube va ; cutback refusé (posture), retiré en attendant de nouvelles postures d'après ses photos : cutback, bottom, top turn frontside et backside, homme et femme, AVEC la gerbe dessinée par le générateur pour ne plus la faire en code. Ne pas enregistrer ses photos de référence dans le dépôt.
- Planche 3 reçue (`planche-surfeurs-3.webp`) : cutback et bottom avec leur gerbe, homme et femme, placés (`cutback-bottom.webp`). Visages plus réalistes que les autres personnages, invisibles à la taille réelle. Anciens top turns retirés en attendant les nouveaux (frontside et backside). Restent aussi : baigneurs, parapluie sans planche.
- Planche 4 reçue (`planche-surfeurs-4.webp`) : top turns frontside et backside avec gerbe, placés près de la lèvre (`top-turns.webp`). Il refait la planche cutback et bottom avec des visages simplifiés. Restent : cette planche, les baigneurs, le parapluie sans planche.
- Planche 5 reçue (`planche-surfeurs-5-baigneurs.webp`) : cutback et bottom avec têtes simplifiées, et baigneurs. À sa demande, scène ANIMÉE et peuplée (`scene-vivante.webp`) : jusqu'à deux surfeurs par côté sur la grande vague, d'autres sur la vague de derrière, chacun enchaîne ses manœuvres du curl vers l'épaule (boucle de 11 s, décalages calculés pour ne jamais se superposer) ; 4 à 6 personnes au line-up ; baigneurs, paddle, chien qui nage ; promenade avec le chien ; nuages et mouettes qui passent ; l'eau ondule. Baigneurs seulement si plat, beau et vent faible (dans l'appli : ajouter la température de l'eau). Si le téléphone demande moins d'animations, tout est fixe. À prévoir dans l'appli : arrêter l'animation quand la vue n'est pas visible (batterie). Reste : le parapluie sans planche.
- Il veut 3 vagues par image, de formes différentes : la creuse au bord (gardée, découpée à part), une moyenne et une petite au large, qui avancent vers la plage et changent de modèle et de sens à chaque passage (`trois-vagues.webp`). Planches reçues : `planche-vagues-vent.webp` (de face, parfaite, 5 modèles pour onshore et travers) et `planche-vagues-propres-1.webp` (modèles 2, 3 et 5 utilisés ; 1 et 4 écartés, dessinés de profil). À regénérer : vagues propres vues de face, avec la planche ventée comme référence.
- Il trouve moches les traits de vent dessinés par le code : ceux du vent de travers sont retirés. À générer : quatre plans d'eau (travers, travers fort, offshore, onshore) pour remplacer tous les traits.
- Plans d'eau générés reçus (`planche-eaux.webp`) et posés (`plans-deau.webp`) : travers léger, travers fort, offshore, onshore. TOUS les traits de vent et moutons dessinés par le code sur l'eau sont retirés. Offshore léger et fort partagent le même plan d'eau (plus marqué en fort, avec les embruns sur la vague), onshore léger et fort aussi. Les personnes au line-up montent sur les vagues qui passent. À 0,5 m par vent de travers, les rides près du bord sont presque aussi hautes que la vague. Reste à recevoir : planche B (vagues propres de face), parapluie sans planche.
- Planche B reçue (`planche-vagues-propres-2.webp`) et posée : 7 modèles de vagues propres (5 nouveaux de face + vague molle et fermante de la planche 1 ; l'ancien pic, de profil, retiré) et 5 modèles ventés, chacun en droite ou en gauche. La maquette 2D attend son « go » pour être codée. Seul dessin manquant : le parapluie sans planche. (Reçu et maquetté dans `docs/refonte-suite/parapluie/` : dès qu'il pleut ; **validé et codé** (`parapluie.patch`), attend le prochain APK.)
- **DÉCISION : la vue 2D est une image FIXE** (« le but du dessin c'était de plus avoir d'animation, pour le moment laisse tout statique »). Rien ne bouge : chaque heure a sa scène composée une fois (`scenes-fixes.webp`, `vue-2d-estampe.html`). La version animée est gardée dans `outils/maq-anime.html`, non utilisée.
- **DÉCISION : priorité respectée** (« pas le zbeul sur la vague avec des règles de priorité ignorées ») : une seule personne par côté du pic ; deux sur la même vague seulement si l'une part à droite et l'autre à gauche. Personne au line-up sur la trajectoire d'un surfeur.
- **Vue 2D codée dans l'appli** (31 décembre, branche `claude/loving-archimedes-odjqrg`, PAS d'APK, pas vue sur téléphone) : bouton 2D / 3D, image fixe d'après l'heure choisie, personnage d'après la note de la personne, baigneurs si plat, beau, moins de 20 km/h et eau à 18 °C ou plus. Détail dans `docs/JOURNAL.md` de cette branche. Reste : l'APK, seulement sur son ordre ; le parapluie sans planche.

## Carte Europe (maquette)
- Attend son avis sur les trois changements ; vrai vent sur la mer mis le 1er janvier.
- Questions sans réponse : toucher la mer pour lire les valeurs ; terre en gris avec frontières et villes ; fond OpenStreetMap.
- Carte Europe : choisir avec lui les spots par niveau de zoom ; vue Espagne sans spots du nord.
- Carte Europe : avis du propriétaire attendu sur les dix points du 1er janvier (maquette) ; modèle par défaut à trancher (ECMWF ou le consensus de l'appli).
- Carte Europe : revoir avec lui les secteurs hors Aquitaine ; relancer `modeles.py` pour le vent des six spots ajoutés ; avant l'appli, choisir des photos à licence sûre hors de France (Sentinel-2).
- Carte Europe : plus tard, 4e choix « Pression » (lignes, D et A, flèches), après les contours de houle.
