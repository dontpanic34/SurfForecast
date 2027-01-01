# Passation : suite de la refonte graphique (31 décembre 2026)

À lire en premier. **Le propriétaire n'a rien à fournir** : tout est dans le dépôt. Ne lui redemande ni maquette, ni capture, ni outil.

## Bande sous l'image (1er janvier 2027) : maquettes envoyées, avis attendu
`docs/refonte-suite/bande-sous-image/` (`LISEZMOI.md`) : marées, chevrons, lever et coucher, vue du ciel, et la **maquette interactive** qui réunit les corrections, avec 2D / 3D / Carte (artefact privé https://claude.ai/artifact/9pWJqDTsBrxVZ6xKCHrGe3). Aucun code dans l'appli avant son « go ».

## MF-WAM en Bretagne : codé, pas en ligne (1er janvier 2027)
Sa demande : MF-WAM pour les vagues en Bretagne s'il est meilleur, la moyenne ailleurs. Branche `claude/bretagne-mfwam` (partie de `web`) : MF-WAM seul jusqu'à J+3, mode Auto seulement ; compilation et tests verts. **Attend son « go »** pour `web` puis, s'il le demande, `unified`. Après publication : `noter.py` (`appli`, sur `main`) et `scripts/carte/carte.py` (`poids`) doivent suivre la même règle. À trancher : en Vendée, EWAM ou GWAM battent la moyenne de J à J+2 (22 cm contre 30).

## Comparer les modèles de J à J+7 (1er janvier 2027) : tourne seul sur `main`
« Alors, quel modèle ? » : lire `bilan-modeles.md` sur la branche `data` (dix lignes en tête). Protocole, pièges et quota : `docs/COMPARER_MODELES.md`. Code : `scripts/notes/` et `notes-modeles.yml` sur `main`. Rien dans l'appli ni dans les poids. Si la tâche est rouge : la panne est écrite en tête du bilan.

## Vue Carte : maquette 2 envoyée (1er janvier 2027), avis attendu
`docs/VUE_CARTE.md` et `docs/refonte-suite/vue-carte/` (ses retours, appliqués). Aucun code dans l'appli.

## Taille au bord et vent : codés sur claude/refonte (1er janvier 2027)
- App : `ShoreSize.kt` + `ShoreSizeData.kt` (généré par `scripts/houle/taille_bord/vers_kotlin.py` depuis `parts.json`). Vent : `fetchRegionScan(allWindModels)`. Détail et écrans pas encore alignés : `docs/JOURNAL.md` de `claude/refonte`.
- Ni APK ni site. En attente du propriétaire : aligner les autres écrans ? mettre les nouvelles positions dans `ww3_points.json` de `main` (le relevé utilise encore les anciennes) ?
- Vérifier le web dans le conteneur : JDK 25 (apt), miroir Maven `maven-central.storage-download.googleapis.com`, `bash ./gradlew :shared:wasmJsBrowserDistribution -I miroir.gradle` ; relayer les appels réseau dans Playwright.

## Essai « fonds fins » (1er janvier 2027) : fini, décision attendue

`docs/ESSAI_FONDS_FINS.md`, scripts `scripts/houle_fine/`, cartes `docs/maquettes/fonds/fins/`. Aucun code dans l'appli, pas d'APK. SWAN avec Litto3D et les digues, trois zones (Hossegor à Labenne, Anglet à Ilbarritz, Hendaye). **Contrôle principal raté** (La Gravière > La Piste dans 18 cas sur 54) ; La Sud freinée par le gouffre, pas par le port (chiffres refaits à la position confirmée, 43,65847 / -1,44353 ; rien de déplacé dans l'appli). Proposé : ne pas étendre aux autres ports. Attendre sa décision.

## Carte de région : maquette interactive (31 décembre)
Envoyée au propriétaire, **en attente de son avis** (dont son zoom préféré). Source et mode d'emploi : `docs/refonte-suite/carte-regions/`. Rien dans l'appli, pas d'APK. Demandé : regrouper les pastilles qui se toucheraient (règle générale), favoris et meilleur spot toujours visibles avec leur nom. Deuxième version envoyée : sept zones (noms et limites dans `DECISIONS.md`) et interrupteur entre le dessin A (pastilles) et B (trait avec la vague de l'appli) ; il hésite. Troisième version : choix C, des deux côtés de la côte. Quatrième (son retour : « les traits sont dynamiques, ils vont là où il y a de la place ») : en C, pastilles n'importe où à l'écran ; tous les spots des sept zones nommés à l'ouverture en 390 px. Cinquième : en C plus aucun groupe (traits croisés permis si nécessaire) et nouveau choix D, liste à gauche et trait de côte à droite. Il a essayé D (« pas mal ») et demandé que la carte ne montre que les spots de la liste : fait. Puis il a demandé d'essayer une proposition de Gemini : choix E (points et feuille). Ajouté à sa demande : plein écran (masque le bandeau du bas). Puis, sur E : la carte suit la liste, et les noms s'écrivent au zoom serré. **Il a choisi E** (voir `DECISIONS.md`) : la maquette s'ouvre dessus, ne plus améliorer A à D ; date et heure en haut, vent et direction sur chaque ligne ; boutons Tous, Top, Favoris par secteur ; flèche du vent colorée selon l'orientation ; aucune parenthèse dans les noms ; mer unie par-dessus les photos IGN (méthode dans `docs/refonte-suite/carte-regions/LISEZMOI.md`), noms collés aux points (petit trait en dernier recours, aucun masqué). Pas de « go » pour coder.

## Tri des 403 spots (31 décembre, refait à quatre critères, décision attendue)

`docs/TRI_SPOTS.md`, scripts dans `scripts/houle/tri_spots/` (mode d'emploi dans `LISEZMOI.md`). Un spot est un doublon si houle, exposition (10°), forme de la côte (50 m de creux) et abri (5 m de crête, terrain derrière, digue) sont pareils que chez un voisin à 10 km au plus : 26 doublons, dont 12 nets, 7 douteux, 7 de Hossegor à Hendaye qui attendent l'essai à fonds fins. Les 41 spots d'origine ne sont pas proposés au retrait. Expositions mesurées sur l'IGN : `expositions.csv` (« sûre » ou « à vérifier »). Rien dans l'appli. À refaire quand les positions seront corrigées dans `SurfSpotsData.kt` (Siouville, Tronoën, La Palue, Parée Préneau et d'autres sont loin du rivage) ; les fichiers du modèle (25 Go) sont effacés du serveur après deux semaines.

## Houle au bord (31 décembre, recherche faite, décision attendue)

Test sur les jours sans tempête fait (section 7 de `docs/HOULE_AU_BORD_RECHERCHE.md`) : l'écart entre WW3 et notre SWAN est constant à La Gravière, aux Cavaliers et à Anglet. Fait aussi : sept jours calmes de l'archive Shom (un jour par demande, reçu par mail ; dont les 30/11 et 1er/12/2026 observés : à Capbreton, WW3 donne environ 1,5 m, comme l'observation), reste à départager La Gravière à la plage.
Tout est dans `docs/HOULE_AU_BORD_RECHERCHE.md`. Proposé : prendre le WW3 côtier de Météo-France / Shom pour la France, geler notre SWAN (ni jeté ni étendu), vérifier 6 semaines aux bouées puis à Montalivet et Capbreton **avant** tout code dans l'appli. Ne rien lancer sans son accord. À savoir : les fichiers ne restent qu'environ deux semaines sur le serveur ; le point de calcul le plus proche d'un spot n'est pas toujours le bon (Lacanau).

## Refaire la pluie (31 décembre 2026)

Maquette seulement (vue 3D), aucun code dans l’appli, pas d’APK. Reproche du propriétaire : quand il pleut c’est illisible, trop rapide, envahissant, fatigant et pas crédible.
Deux propositions comparées à l’actuelle dans `docs/refonte-suite/pluie/` (`sh video.sh`) : A « Au large » (rideaux sous les nuages, aucune goutte), B « Fine » (gouttes rares, pâles, lentes).
État : **B « Fine » retenue pour la 3D**, et il demande la même chose en 2D : maquette `pluie-2d.jpg` (`node maquette2d.js`), **validée en 2D** aussi. **Codée** dans `docs/refonte-suite/pluie/pluie.patch` (à appliquer sur `unified`, base `b3867d93` : `git apply --index` ; s’applique avec celui de la bouée 3D). Rendu vérifié dans un navigateur, pas sur téléphone. Ni poussé sur `unified` ni en APK. Les rideaux de A sont calculés : à valider, il avait écrit « pas de pluie dessinée en code ».

## Comparaison des 403 spots de France (provisoire)
- `essais-previsions/comparer403.py` et `resultats-403.txt` : houle seule 403 → 208 . Comparaison du vent **abandonnée** (relayé par la conversation principale : même vent à 5 ou 10 km) ; ne pas relancer ni redemander.
- **Calcul des fonds (SWAN) : ne pas aller plus loin** (relayé par la conversation principale : recherche de méthode d'abord, autre session). Ne proposer aucun retrait sur ces seuls essais.

## Découpage des secteurs (31 décembre, soir, priorité du propriétaire : « je veux voir le découpage »)
- Images avec les noms : `docs/refonte-suite/secteurs/decoupage/` (envoyées, **pas validées**). Noms = spots de l'appli et `docs/spots-liste.json`, regroupés sur la houle seule.
- **La liste exacte de la maquette (86 spots) n'est pas dans le dépôt** : ne rien inventer. La retrouver dans la conversation « secteurs de la carte des spots » (fichier `spots.json`), à montrer dans la conversation, pas dans le dépôt.
- Hors secteur, à trancher : Tarnos, Boucau, La Digue, La Garonne, Le Pélican Mort, Belharra.
- **Avec le calcul des fonds** (`essais-previsions/fonds.py`, sa demande) : Landes 30 → 14, Pays basque 19 → 11 ; Hossegor · Capbreton 12 → 7. Ne rien retirer ; en pause (voir ci-dessus).
- Secteurs à un seul spot (essai complet, houle seule) : Lacanau, Hossegor · Capbreton, Labenne · Ondres, Biarritz, Guéthary, Saint-Jean-de-Luz, Hendaye.
- Vent **toujours pas comparé** : quota du jour Open-Meteo dépassé (429) ; relancer après 0 h UTC, `essais-previsions/essai.py`.
- Comparaison reprise sur les 108 spots placés (`essais-previsions/comparer.py`, houle seule : Landes 30 → 12, Pays basque 16 → 7). Sa demande : « on met tous les spots, on allégera en suivant » (ajout fait par une autre session, sur `claude/refonte`) ; ne rien retirer. Le même script prend le vent dès que le service répond.
- Capbreton : **290° retenu** (il m'a laissé vérifier) : 288° sur la limite terre-mer à 1,2 km, photo aérienne d'accord (`essais-previsions/capbreton.png`). L'appli est encore à 300° : à changer avec le prochain code.
- Houle sur 99 jours (30 septembre au 6 janvier) : mêmes groupes que sur 7 jours (MFWAM). Proposé : un point par groupe sur la carte, tous les spots dans la liste ; en attente.

## Parapluie sans planche (vue 2D estampe)
Prompt et image de référence dans `docs/refonte-suite/parapluie/`. Planche reçue (`planche-parapluie.webp`), découpée (`persos/`) et placée (`maquette.png`, `maquette.py` fait la page à toucher). Sa règle : le parapluie **dès qu'il pleut** (pluie ou orage). **Validé par le propriétaire et codé** (son « coder les deux, sans APK ») : `parapluie.patch`, à appliquer sur `unified` (base `b3867d93` : `git apply --index --3way`, essayé aussi avec `bouee-3d.patch` par-dessus). Contenu : parapluie dès qu'il pleut (6 poses) et nouveau tirage à chaque affichage (`printSeed` supprimé), aléatoire mais cohérent (`DECISIONS.md`). Compilation Android et web et tests verts, page vérifiée dans Chromium (`controle-appli.png`). Pas poussé sur `unified`, pas d'APK, pas vu sur téléphone. `index.html` et les images ont été modifiés directement : ne pas relancer `outils/appli.py` sans y reporter ces changements.

## Bouée dans la vue du ciel (31 décembre)
**Go donné sur la maquette** (`docs/refonte-suite/bouee-3d/`), avec « un peu plus loin et moins grosse » : fait. Elle doit bouger.
Code prêt dans `docs/refonte-suite/bouee-3d/bouee-3d.patch` (à appliquer sur `unified`, base `b3867d93` : `git apply --index`). Compilation Android et web et tests verts. **Bouée validée par lui.** Codée sur `claude/refonte` (commit `3dfcd1a5`, le correctif y est appliqué). Pas sur `unified` ni en APK : il fera l’APK plus tard, quand il aura tout fini. Le site n'a pas la 3D. Bulle et toucher non essayés sur un téléphone.

## Spot sans webcam (vue Nouveau)
Maquette seule dans `docs/refonte-suite/sans-webcam/` (actuel, A : boutons sur la scène, B : colonne à côté). **A validée par lui**, avec « Où surfer » parmi les boutons comme avec webcam. La scène étant trop haute à son goût, **il a choisi A2** (`maquette-2.png`, colonne de droite : scène d'environ 275 dp au lieu de 398, heures et semaine remontées et agrandies). **Codé sur son « go », sans APK** : sur `claude/refonte` (`e1d18855`, `ff1a8838`, faits par une autre session). Vérifié sur `ff1a8838` : compilation Android et web et tests verts, vu sur la version web avec des prévisions inventées (`a2-web.png`). Pas sur `unified` ni `web`. Compiler ici : JDK 25 et miroir Maven Central de Google (Maven Central renvoie 429).

## État au 31 décembre, 17 h 30 UTC : tout ce qui est lancé ou en attente
Il a demandé d'arrêter la suite des lots et la tâche de 12 h 41. Ne rien relancer sans son accord.

**Secteurs et spots** (conversation « secteurs de la carte des spots »)
- Maquette sans traits : `docs/refonte-suite/secteurs/`, **pas validée**. Pays basque pivoté (flèche N). Le zoom d'un secteur n'est pas dans le dépôt (il affiche la liste) ; la source le redessine.
- Essais : `docs/refonte-suite/essais-previsions/`. En attente : comparer le vent, puis lui demander s'il regroupe. Si oui, certains secteurs tombent à un seul spot : l'écran du secteur n'y sert plus.

**Refonte codée** (aucun APK, rien sur `unified` ni `web`)
- Lots 1 à 3 : poussés sur `claude/refonte` (`096fb4c`) ; compilation et tests verts d'après leurs sessions, non revérifiés.
- Lot 4 : arrêté avant compilation, **code non poussé**, seulement dans le conteneur de sa conversation (peut être perdu). Il attend « reprends » ou « pousse tel quel ». Consigne envoyée : ne pas créer le lot 5.
- Lot 5 : pas lancé à ma connaissance.
- Lot 6 : un commit est arrivé sur `claude/refonte-lot6` à 17 h 22 UTC, d'une conversation que je ne vois pas : **ni arrêtée ni vérifiée**. Notes dans son `docs/refonte/QUESTIONS.md`.
- Points à lui montrer : `docs/refonte/QUESTIONS.md` (branche `claude/refonte`).

**Autres conversations**
- « maquettes (suite) » : maquette de la carte Europe et des spots avec vraies prévisions. Attend sa réponse : la mettre à jour (échelle de couleurs, lecture automatique à plusieurs vitesses, choix houle / période / vent, toucher en mer, terre en gris).
- « Surflog » (principale) : lui a remis un zip de reprise et conseillé d'arrêter les autres conversations (quota).
- « todo list » : à jour, rien en attente connu.

**Tâches planifiées** : toutes désactivées, dont l'observation Montalivet de 12 h 41.

- 31 décembre : la taille selon la marée par spot est abandonnée par le propriétaire ; ne plus la proposer.

- Carte Europe, 1er janvier : dix demandes appliquées dans la maquette (contours sur les trois cartes, bulle en touchant un chiffre, textes sans pastille, choix du modèle, quatre zooms, « maintenant », passage automatique à l’Atlantique), détail en fin de `DEMANDES.md`. Puis : photos nettes au x3, toucher une zone ou un secteur sans zoomer (`secteurs.py`). À valider, rien de codé dans l’appli. Données : `modeles.py`.
- 1er janvier : essai des fonds fins arrêté par le propriétaire (non concluant), ne pas le relancer.

## Maquette carte Europe (31 décembre)

- 1er janvier : encart du pays refait (sans spot choisi « Meilleur en France », avec spot de référence « Reste à X » ou « Ça vaut le déplacement »). Attend son avis.
- Sources et images : `docs/refonte-suite/europe/` ; demandes dans `DEMANDES.md`. Barre de temps à vitesses, choix houle / période / vent, échelle façon Surfline, contours, spots repères avec leur chiffre sur la vue Europe, zooms x0,5 à x3, vrai vent sur la mer, modèle au choix (modeles.py), légende cachable et filtrée : faits dans la maquette, pas validés, rien de codé.
- Reste : vrai vent sur la mer (`python3 vent.py` puis `node build.js`, hôtes `api.open-meteo.com` et `data.geopf.fr` autorisés) ; reposer les trois points « Proposé, sans réponse ».

## Secteurs et spots français (31 décembre)
- Demandé par lui : **essais réels** ; dans un même secteur, les spots qui ont les mêmes prévisions sont regroupés en un seul (partout, Bretagne comprise).
- Demandé par lui : sur les cartes, **pas de trait de rappel ni de surlignage** de la côte ; le trait de la vague va droit au point.
- Fait : premier essai sur la houle (MFWAM, 7 jours) : 96 spots essayés, 42 prévisions différentes. Reste : comparer le vent (service injoignable ce jour-là), le modèle long terme, puis proposer les spots gardés. Deux spots aux prévisions identiques peuvent casser différemment : le lui dire.
- Maquette des secteurs refaite sans traits, envoyée : **pas encore validée**.

## Ton rôle
Continuer avec lui les **maquettes** (pas le code). Commence par un message très court : où on en est et « par quoi on continue ? ». Ne lance rien sans son accord.

## Règles en plus de celles plus bas
- Français, réponses courtes ; répondre avant d'agir ; dire franchement quand tu n'es pas d'accord.
- Maquette en image, comparée à l'actuel ; annoncer tout ce qui disparaît ou se déplace.
- Peu d'infos ; principales en grand, secondaires en petit et grisé.
- Pas d'emoji, chevron au trait (jamais ▾), pas d'icône de planche dessinée « moche » dans l'encart, pas de planche justifiée par une phrase.
- Aucun APK sans accord. Économiser le quota (celui de la semaine est en alerte ; remise à zéro vers le 4 janvier). Pas d'agents.

## Maquettes validées
Sur `claude/refonte` : `git fetch origin claude/refonte` puis `docs/refonte/maquettes/` (13 images), `sources/*.js` (code HTML + Node Playwright, `require("playwright")`), `assets/` (police Barlow, icônes, planche d'icônes du propriétaire). Pour une nouvelle maquette, repartir de ces sources (police : `npm pack @expo-google-fonts/barlow`). Les captures d'origine citées par les sources ne sont pas dans le dépôt : partir des maquettes validées.

## À maquetter (rien n'est validé sur ces points)
1. **Où surfer** (dossier à part ; « la présentation ne va pas »). Images : `docs/refonte-suite/ou-surfer-actuel.png`, `ou-surfer-proposition.png` (proposition ChatGPT).
2. **Profil, comparer les niveaux** : il préfère la version ChatGPT (`profil-niveaux-proposition-preferee.png`) et veut aussi voir les niveaux autour du sien. Actuel : `profil-actuel.png`.
3. Visite guidée à compléter avec les favoris ; formulaire d'une planche ; sous-pages des réglages ; thème clair.

Envoyer à la session todo list (`session_01Rm26fysCQKfYwT7fDaH7du`) ce qu'il demande en todo et ce qui est fait.

## En attente
- Ajouter les 15 spots Gironde / Landes manquants ? (sans réponse)
- Observation Montalivet du jour : tâche arrêtée à sa demande le 31 décembre.

---

# Passation : reprendre Surf Log

État au 31 décembre 2026. À lire en premier, les autres fichiers seulement quand la tâche le demande (`JOURNAL.md` et `A_FAIRE.md` sont longs : n'en lire que le haut). L'ancienne passation est dans `PASSATION_ANCIENNE.md`.

## Règles du propriétaire

- Français, réponses **courtes**. Pronom neutre. S'il demande si c'est fait : « non, en cours ».
- **Répondre avant d'agir** quand il pose une question.
- **Ne rien lancer sans lui en parler** (« tu lance rien avant de m'en parler »).
- **Maquette d'abord**, puis son « go », puis le code. **Aucun APK sans accord explicite.**
- **Ne rien retirer sans le demander** ; annoncer tout ce qui disparaît ou se déplace. Ne rien ajouter qu'il n'a pas demandé.
- Des images plutôt que des descriptions.
- **Pas de phrases** dans l'appli pour compenser : il veut des prévisions précises.
- La page d'accueil lui convient telle quelle : ne pas la retoucher sans demande.
- Économiser le quota. Il avait demandé « un agent par mission de la todo » ; un agent coûte plus de quota : je lui ai proposé de faire les petites tâches moi-même, **pas encore de réponse**.
- Vent : « glassy, offshore, side-off, side-on, onshore » ou « vent de travers », jamais « sideshore ».
- Ne pas lire `mer3d.html` ni `repere.html` en entier. Ne pas demander de secret ; ne pas lire `/api/report`. Dépôt public : aucun identifiant ni donnée personnelle.

## Branches

- `web` : le site surflog.fr, ne rien changer sans accord.
- `unified` : l'appli Android ; pousser dessus fabrique l'APK signé (numéro 1000 + run), sur son ordre seulement.
- `claude/loving-archimedes-odjqrg` : le code en cours (en avance sur `unified`).
- `claude/elegant-franklin-gjwm1y` : la documentation (dont ce fichier).

## Où on en est

- 31 décembre : maquette A choisie (taille au bord), sans multiplicateur par type ; pas encore de « go ». Sur `main`, la collecte relève aussi WW3 côtier (`scripts/collect/ww3.py`), 21 bouées, les 5 modèles aux bouées et IBI. Classement des modèles : `docs/MODELES.md`. Vérifié en réel le 1er janvier : tout est enregistré sur la branche `data` ; IBI prend 20 minutes (limite 30, une fois par jour, 22 points ; est-Méditerranée hors zone), à accélérer si ça gêne ; Candhis peut cesser de répondre : une bouée à la fois, abandon après 3 échecs.

- **Taille au bord** (31 décembre) : calcul, relevé WW3 et deux maquettes prêts (`TAILLE_AU_BORD.md`, `scripts/houle/taille_bord/`, `scripts/collect/ww3.py`). Rien dans l’appli. Relevé sur `main` depuis. Reste : part partout ou WW3 en direct, puis son « go ».
- **Dernier APK : 1029** (vue 2D, vue du ciel nette, note prévue relue, nouvelles phrases, spots déplacés, orientations). **Rien de vérifié sur téléphone**, sauf les captures de l'audit. Il devait dire ce que ça donne.
- **Codé, pas encore en APK** (prochain : 1030) : barre des spots (`SpotHeader.kt`), boutons webcam en touches avec globe (`CamRail.kt`). 312 tests, 0 échec. Jamais vus à l'écran. Dernière question posée : « Je lance un APK avec la barre et les boutons ? », pas de réponse.
- **Audit et refonte** : `AUDIT_REFONTE_1029.md`.
- **Marée** : calcul de la taille selon la marée pour 41 spots, non vérifié, non codé (`MAREE.md`, `maree-regles.json`). Il a répondu « plus ou moins » : à grosse marée haute il y a parfois trop d'eau, ce que le calcul ne voit pas.
- **Observations Montalivet** : question de 12 h 41 arrêtée le 31 décembre, réponses dans `OBSERVATIONS_MONTALIVET.md`.
- **Spots** : il peut faire lui-même un fichier « région ; nom ; position » à ajouter. Liste provisoire de 144 noms d'autres annuaires (`SPOTS_LISTE.md`, `spots-liste.json`). Sa décision (31 décembre) : ajouter des noms et positions relevés sur Duckrew est possible, sans leurs textes. Recherche dans OpenStreetMap proposée (hôte `overpass-api.de` à autoriser), pas de réponse.
- **Todo et audits** : haut de `A_FAIRE.md` et `AUDITS.md` (Litto3D, bouée dans la 3D, troisième vue carte).
- **Liste courante** : `TODO.md`, complétée le 31 décembre (refonte, comparaison des spots, « Ouvrir dans Brave »).
- **Connu** : Porspoder montre toujours le bourg en 3D ; Capbreton réglé à 300° alors que la mesure donne environ 290° (question restée sans réponse ; du sud au nord : Les Océanides, La Piste, Santosha, Le Prévent).

## Compiler

Le SDK Android n'est pas fourni : il faut le réinstaller, puis
`bash gradlew --max-workers=2 --console=plain --continue :app:compileReleaseKotlin :shared:testAndroidHostTest :shared:compileKotlinWasmJs`

- 1er janvier 2027 : houle en tempête corrigée sur claude/refonte (7d08458d, OffshoreSea.kt : passage progressif de la houle seule à la mer totale) ; pas en APK, pas vu à l'écran. « Taille au bord partout, large seulement sur la vue » : décidé, en cours de code sur claude/refonte.

# À reporter dans PASSATION.md (branche `claude/elegant-franklin-gjwm1y`)

- **1er janvier 2027, la même taille partout** : « go » du propriétaire. Codé sur `claude/refonte`, pas en APK, pas en ligne. La taille au bord est montrée partout ; « Large » seulement sur la page de la vue ; les spots sans part gardent le large avec le mot « large ». Détails dans `DECISIONS.md`, `JOURNAL.md` et `A_FAIRE.md` de `claude/refonte`.
- 1er janvier : « Où surfer » et le choix du spot (mode E) validés ; deux sessions codent sur claude/refonte.
- 1er janvier : favoris en haut, conditions de maintenant au lieu de ce soir (codé sur claude/refonte).
- 1er janvier : visites guidées remplacées par une bulle par page, en cours de code sur claude/refonte.
- **Carte des secteurs (1er janvier 2027)** : Gironde, Landes et Pays basque ouvrent la carte d'un des sept secteurs (SurfSectors.kt, openSector(id) ; SectorMap*.kt, SectorPage.kt, SectorSea.kt ; contours de mer refaits par scripts/carte/contours_mer.py). Noms affichés sans parenthèses (spotLabel, appliqué par le Text du paquet). Sur claude/refonte, ni APK ni en ligne ; à voir sur téléphone.
- **Où surfer ? (1er janvier 2027)** : codé sur claude/refonte, fichiers WhereMap*.kt (moteur, lieux, source, état, dessin, page) et SeaGrid.kt. La houle vient de huit petits fichiers communs (scripts/carte/carte.py, carte-houle.yml, quatre fois par jour, branche « carte »), pas encore activés : tant que WhereMapSource.FILES_URL est vide, l'appli lit l'exemple embarqué du 31 décembre. Les chiffres des spots viennent en direct de loadMapSpots (shownHeight). Photos embarquées ESA WorldCover 2021 (licence à confirmer) ; IGN en direct en France seulement, au x3. Étapes d'activation : A_FAIRE.md de claude/refonte.
- **1er janvier 2027, petites bulles** : la visite en cinq bulles de la vue Nouveau et le bouton « Visite guidée » sont retirés ; une petite bulle par page (PageHint.kt : Nouveau, carte d'un secteur, Où surfer), montrée une fois, fermée au toucher. La visite de la vue Classique reste. Codé sur claude/refonte, pas en APK, pas en ligne.

1er janvier 2027, petites bulles : toutes les visites guidées sont retirées (Nouveau et Classique) ; une bulle par page, montrée une fois, fermée au toucher, avec légende des couleurs (curseur sur le liseré en Nouveau), icônes Top et Favori sur la carte d'un secteur. Sur claude/refonte (f2314474, CI verte), pas en APK, pas en ligne.
- **GEFS et MARC, ex-Previmer (1er janvier 2027)** : relevés sur `main` par `scripts/collect/modeles_plus.py` (étape à part de `collect-forecasts.yml`), notés seuls par `scripts/notes/`. Open-Meteo ne fournit pas GEFS vagues (valeurs vides) : lu chez la NOAA, et recopié pour l'appli dans `data/gefs/dernier.json` (branche `data`). MARC à l'arrêt jusqu'en février 2027 peut-être : regarder `modeles_ajoutes` dans le dernier relevé. Trancher les poids vers le 15 février (GEFS), 45 jours après son retour (MARC). Chiffres : `docs/MODELES_PAR_SITE.md`.

Réglage « Modèle » (1er janvier 2027, claude/refonte, pas en APK, pas en ligne). Plus de réglages, Modèle : Auto par défaut, ou un site parmi huit. `ForecastSites.kt` décrit chaque site et pose ses modèles par-dessus Auto (fondu de 12 h pour la houle, 6 h pour le vent ; Auto finit la semaine). Même fonction pour la page du spot et les relevés. `SeaPoints.kt` : où lire GFS Wave quand sa case est sur la terre ; quand des spots s'ajoutent, relancer `scripts/modeles/points_de_mer.py`, puis `scripts/gefs/gefs.py --cases`. GEFS : activation en trois étapes en tête de `.github/workflows/gefs.yml`, puis `GefsFile.ACTIVE`. Previmer : à brancher dans `ForecastSite.YADUSURF` et `SurfRepository.fetchSiteWave`. `AutoInchangeTest` bloque tout changement involontaire d'Auto.
Notre modèle s'affiche « Surflog » (le code dit toujours Auto) ; la description de chaque site est le champ `how` de `ForecastSites.kt`, celle de Surflog est `SURFLOG_HOW` dans `ModelePage.kt`.

Webcam (06639ef3) : à essayer sur téléphone à la prochaine APK (barre sur accueil, page webcam, plein écran ; glissement de jour ; passage à GoSurf). Le secours GoSurf rediffuse parfois le même flux que Viewsurf ; le site web n'a ni barre ni détection de panne.

Formulaire de planche (ajout et modification) : version A à curseurs faite sur claude/refonte (BoardForm.kt), ni en APK ni en ligne ; vu sur la version web à 412 et 360 px, reste à essayer sur téléphone. À confirmer : hors fourchette, le verdict reste en blanc.

Vue Carte (SceneMap.kt) à côté de 2D/3D dans Nouveau, lit les fichiers de la branche carte ; le pic de houle remplace les planches dans l'encart Motivation ; plus aucune suggestion de planche ; planche la plus surfée dans le Carnet. Sur claude/refonte (22f71b4), à voir sur téléphone à la prochaine APK ; choix à confirmer dans DECISIONS.md (fond ESA et non IGN, boutons en ligne sans webcam, rien sans pic).

Profil, comparaison des niveaux version A (1er janvier 2027) : en place sur claude/refonte, ni APK ni en ligne ; photos d'un surfeur sur une vague tout à la fin ; choix à confirmer dans DECISIONS (toucher un voisin ou une vignette).

Sous-pages des réglages codées (sources en résumés B), sur claude/refonte. Textes corrigés d'après le code : AROME HD compte dans le vent, nuages ECMWF, historique gardé 14 jours. À trancher : doublon Modèle / Sources des prévisions (rien retiré) ; en Choisir moi-même, le modèle de vent choisi ne décide pas du vent affiché (médiane).

Bande sous l'image codée (SceneBand.kt) sur claude/refonte (3f982cd), plus de pic de houle ni de blocs déplaçables ; pas d'APK ni en ligne, pas essayé sur téléphone ni en 3D.

APK 1.0.1032 (1er janvier 2027, soir) : toute la refonte est sur `unified` (0a1474b7). Site `web` inchangé. On attend les retours du propriétaire sur téléphone.

APK 1.0.1033 (1er janvier 2027) sur `unified` (6d63d457), site `web` inchangé. Retours téléphone attendus. Houle au bord hors de France : abandonnée pour l'instant, « large » suffit.
