# À faire

## 2 janvier 2027, dernier lot
- Publier (`unified` puis `web`) : fait par la session coordinatrice.
- Pas vu sur téléphone : visite guidée, bouton « Où surfer » en 3D, page Modèles, retour d'Android.
- Fin de chantier demandée par le propriétaire : plus rien à toucher ensuite.

## 2 janvier 2027 (soir)
- Carte d'une région très fournie (Finistère Sud) : beaucoup de traits entre les noms et les points, défaut déjà là avant les lignes. À revoir si ça gêne.

## 2 janvier 2027
- Encart « Nouveautés » : remplacé par la visite guidée.
- Sur téléphone : toucher de la carte de l'accueil, étiquettes de « Où surfer ? ».

## Taille au bord hors de France (1er janvier 2027)
- 138 spots étrangers gardent « large ». Quand RESOURCECODE (Ifremer) rouvre : demander l'accès et refaire le calcul pour l'Espagne atlantique et le Portugal. Rien en vue pour le Maroc et les îles.
- À trancher : la licence de RESOURCECODE oblige à partager les parts aux mêmes conditions (CC BY-SA).
- Hondarribia : le point est à l'entrée du port, pas à la plage ; à déplacer ?

## Lot du 1er janvier au soir : à voir sur téléphone
- Widget (largeur selon la grille du lanceur, décompte, lisibilité sur la photo) ; il faut le retirer et le remettre après la mise à jour.
- Barre de lecture de la webcam (toucher, glisser le point), boutons de « Où surfer ? », vue du ciel en bougeant au doigt, bouée dans Motivation sur petit écran.

## « Modèles » et languette (1er janvier 2027)
- Codés sur `claude/refonte` : à voir sur téléphone à la prochaine APK (webcam élargie, languette à sa hauteur, glissement, retour d'Android, très grand texte).
- À confirmer : les choix notés dans `DECISIONS.md` (bulle à l'ouverture suivante).

## Sous-pages des réglages (1er janvier 2027)
- À voir sur téléphone à la prochaine APK (très grand texte compris).
- « Modèle » et « Sources des prévisions » : réglé, le choix se fait sur la page « Modèles ».
- Constaté dans le code, pas changé : en « Choisir moi-même », le modèle de vent choisi ne décide pas du vent affiché (toujours la médiane de cinq modèles) ; il change surtout le ciel, la température et la pluie.
- La leçon « Lire une carte » / « Pourquoi les prévisions se trompent » dit « les trois à égalité ensuite » ; le code donne un sixième à GFS Wave. « Lire les cartes de l'appli » décrit la vue Classique.

## Profil, niveaux (1er janvier 2027)
- **Tout à la fin** (demande du propriétaire) : remplacer les vagues provisoires par des photos d'un surfeur sur une vague, une par niveau (`LEVEL_PICTURES`, `LevelQuestionnaireUi.kt`).
- À voir sur téléphone à la prochaine APK.

## Webcam (1er janvier 2027)
- Au prochain APK, sur téléphone : barre de lecture (accueil, page webcam, plein écran), toucher l'image, glissement sur la plage de jour, passage à GoSurf quand Viewsurf est en panne.
- À vérifier un jour : la vue « Surf club » de Lacanau montre en fait la vidéo « Plage Centrale » de Viewsurf (`?i=` 2696 ; la vue Surf Club est la 2694).

## Vue « Carte » et bande sous l'image (1er janvier 2027)
- Codées sur `claude/refonte` : à voir sur téléphone à la prochaine APK (page sans défilement, pastille de bouée sur la webcam, glisser et pincer la carte sans gêner le défilement, fluidité, 2D / 3D / Carte, bande avec très grand texte, détail de la houle en 3D).
- À confirmer : les choix notés dans `DECISIONS.md` (fond ESA et non IGN, bande sous la Carte aussi).

## Réglage « Modèle » (1er janvier 2027)
- À voir sur téléphone à la prochaine APK (le widget aussi : il lit le même réglage, pas vu).
- **Accord attendu : mettre GEFS en service** pour Surf-Forecast. Une tâche GitHub deux fois par jour, gratuite, 150 Mo lus chez la NOAA, aucun appel à Open-Meteo ; le téléphone lit 35 Ko. Les trois étapes sont en tête de `.github/workflows/gefs.yml`. Autre voie, sans nouvelle tâche : le relevé écrit déjà GEFS sur la branche `data` (`data/gefs/dernier.json`, 400 spots) ; `GefsFile` devrait alors lire ce format.
- Yadusurf : brancher MARC (Ifremer), ex-Previmer, quand ses calculs reprennent (arrêts annoncés jusqu'en février 2027) ; à l'écran « MARC (Ifremer), ex-Previmer ». Endroit : `ForecastSite.YADUSURF`, `SurfRepository.fetchSiteWave`.
- À relire d'un clic, pages fermées à ce serveur : le modèle affiché par défaut par Surf-Forecast (GEFS ou GFS, pas tranché), Allosurf (WaveWatch III 27 km), Surf-report, et Windy (ECMWF par défaut, d'après des modérateurs du forum).
- Quand des spots s'ajoutent : relancer `scripts/modeles/points_de_mer.py`, puis `scripts/gefs/gefs.py --cases`.
- La fiche du modèle ECMWF écrit 9 km alors que la moyenne de l'appli lit la version à 25 km (`ecmwf_ifs025`) : corriger le texte, ou passer Auto au 9 km (ce qui changerait ses chiffres) ?

## Carte des secteurs (1er janvier 2027)
- Codée sur `claude/refonte` : à voir sur téléphone à la prochaine APK (gestes à deux doigts, liste qui fait suivre la carte, fluidité, fond IGN).
- À confirmer : les choix notés dans `DECISIONS.md` (meilleur spot par secteur, croix de fermeture, deux touchers pour ouvrir un spot).
- « Où surfer ? » l'ouvre par `openSector(id)` ; ses textes qui n'utilisent pas le `Text` de l'appli doivent passer les noms par `spotLabel`.

## « Où surfer ? », la carte de houle (1er janvier 2027)
- À vérifier au premier passage : le relevé du vent (jamais lancé en vrai, quota du jour épuisé) et la durée.
- À voir sur téléphone à la prochaine APK : pincement, fluidité, lecture.
- À confirmer : la licence des photos ESA WorldCover (CC BY 4.0 sur leur site, « autre » sur une fiche de catalogue).
- Nouveaux textes à traduire.

## Tempête, mer totale au large (1er janvier 2027)
- Codé sur `claude/refonte` : à voir à l'écran un jour de tempête, et sur téléphone à la prochaine APK (quand le propriétaire la demande).

## Taille au bord et vent (1er janvier 2027)
- Codés sur `claude/refonte` : à voir sur téléphone à la prochaine APK (quand le propriétaire la demande).
- La même taille partout : codé le 1er janvier sur `claude/refonte` (voir le journal).
- À décider : le texte de « Ce que ça donne au bord » parle encore du multiplicateur par type (+16 %, +25 %), qui ne sert plus aux spots qui ont une part : le réécrire ?
- Vu sur la version web, pas touché (existait avant) : si le service des marées est injoignable, toute la prévision échoue.

## Pluie, parapluie, spot sans webcam (31 décembre)
- Codés sur `claude/refonte` : à voir sur téléphone à la prochaine APK (quand le propriétaire la demande).
- « Now » et la hauteur se chevauchent sur la courbe des heures quand la houle est haute : à corriger si le propriétaire le veut.

## Carte compacte : à valider
- Maquette `docs/maquettes/carte-compacte.html` : attend le « go ».

## Liste complète des spots (31 décembre, `docs/SPOTS_AJOUTES.md`)
- Comparer les différences de prévision entre spots (demande du propriétaire).
- Maquette d'une carte de région qui reste une carte avec 30 à 40 spots (zoom, secteurs ou noms plus courts).
- Vérifier la fluidité sur téléphone des cartes chargées (Landes, Finistère Sud, Pays basque).

## Spots ajoutés le 31 décembre (`docs/SPOTS_AJOUTES.md`)
- Alléger la liste, suite (10 doublons retirés le 31 décembre) : doublons douteux et ceux du Pays basque, voir `docs/TRI_SPOTS.md` (branche `claude/elegant-franklin-gjwm1y`).
- Placer les 33 spots restants du premier ajout s'ils ne sont pas venus avec la liste complète.
- Voir dans l'appli les 17 vues 3D refaites (positions et orientations corrigées le 31 décembre).
- Vérifier sur téléphone la carte des Landes et la marée en Méditerranée (estimée).

Mis à jour le 13 octobre 2026 en fin de journée. Le lot du jour est en ligne sur `web` (1.0.333) et `unified` (voir le journal).

## Refonte, lot 5 (vue Nouveau) : à vérifier
- Compiler Android et web (pas fait : dépôt de Google bloqué), puis voir à l'écran l'en-tête, la webcam et sa colonne, le lever et le coucher dans la bande des heures.

## Refonte graphique (branche `claude/refonte`, pas d'APK)
- Lots 1 à 6 codés, réunis et en APK (`unified`) ; le site (`web`) n'est pas publié.
- Au prochain APK : vérifier sur téléphone le carnet, la saisie (glissement sur les chiffres, photo) et que les anciennes sessions sont toujours là (base en version 6).

## Réponses du propriétaire à la liste (30 décembre)

- Webcam : juger sur téléphone le bouton ↻, les pubs GoSurf et la netteté.
- **DÉCISION (31 décembre)** : deuxième houle croisée : abandonnée, on ne change ni la note, ni l'affichage, ni les sessions.
- Orientations des 14 plages incertaines : mesurées, huit emplacements et huit angles corrigés le 31 décembre (dans l'APK de ce jour, pas sur le site). Les phrases : choisies le 31 décembre à sa demande (voir le journal).
- Vues à corriger (Longeville, La Torche, Porspoder) : il s'en occupe et donnera les bons endroits.
- Pas de réglage de taille pour la webcam et la semaine. Le soleil de la 3D reste comme il est.
- Taille au bord selon la marée, à partir des relevés de fonds : proposition à faire d'abord.
- Android ne relit pas la note prévue d'une session : corrigé dans le code (voir le journal), à vérifier sur téléphone au prochain APK.
- Nouvel écran sur le site : à la fin, quand tout sera réglé.

## Vu en passant (1er janvier 2027, rien changé)

- Courbe des heures (vue Nouveau, clair et sombre) : quand la courbe est haute et l'heure choisie est l'heure en cours, « Now » et la hauteur s'écrivent l'un sur l'autre.

## Nouvelles vagues (30 décembre) : à juger sur téléphone

- L'échelle de la vue Dune (1,25), la fluidité et le mouvement des quatre vagues.
- L'amplitude de la marée selon le coefficient.
- « Vagues seulement » (webcam 1/3 de Montalivet) : dans l'APK, à juger sur téléphone, de jour et à la tombée de la nuit.
- Le nouvel A-frame, mélange des deux essais : le juger en mouvement.

## APK du nouvel écran (30 décembre) : à vérifier sur le téléphone

- Glisser la frise sous la 3D, toucher un jour de la semaine, changer de spot.
- Webcam : point rouge, « 1/3 », plein écran, zoom.
- Thème clair.
- La nouvelle taille des vagues au bord.

## Lisibilité sur la 3D (30 décembre, capture 1.0.1021)
- La direction du vent sous la flèche se lit mal sur le sable. Contour sombre ajouté dans le code (pas encore dans une APK, pas encore vu en image). À vérifier sur tous les fonds : sable, eau, ciel, nuit, pluie, toutes les couleurs de vent.

## À vérifier sur le téléphone (APK du 30 décembre)
- La 3D, la ligne sur le sable et les points de vue des 41 spots. Porspoder : le lieu photographié est toujours le bourg (tourné à 320° ; les vues de Penfoul sortent mal : crique et rochers), à choisir avec le propriétaire.
- Vue du ciel nette (31 décembre, dans l’APK demandé ce jour, avec 22 vues tournées au bon angle) : à vérifier sur téléphone (netteté, temps d’arrivée de la photo, mémoire, fluidité).

## À trancher / valider par le propriétaire
- **Page Jour en 3D** (1.0.1019, 29 décembre) : à essayer sur téléphone (fluidité avec la webcam, batterie, déplacement des blocs, poignées). Ensuite seulement : le site.
- **Revoir les phrases** avec le propriétaire (demande du 29 décembre) : une proposition en deux lignes est dans la maquette, pas dans l'appli.
- **Essayer la 1.0.1020 sur téléphone** : tout tient à l'écran, pivot à deux doigts, fluidité.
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
- **Petites bulles (1er janvier 2027)** : version avec légende et curseur à juger sur les captures.
- **Textes de l'échelle des niveaux** : à relire.
- **Liste des phrases** (`docs/maquettes/propositions-v3/phrases.html`) : dire lesquelles réécrire.
- **Marées de nuit sur la courbe** : aujourd'hui en texte « hors soleil » ; les mettre sur la courbe demande une bande de 24 h (à maquetter si voulu).

## À faire
- **Rapports de problème pour l'APK Android** (décidé le 12 novembre, « plus tard ») : le site les envoie déjà ; faire pareil dans l'appli (même relais `/api/report`). Pas de ntfy (décision du 12 novembre) : le propriétaire consulte la carte « Problèmes signalés ». Ancienne note : secret `NTFY_TOPIC` et appli ntfy sur le téléphone du propriétaire.
- **Page blanche iPhone** : une utilisatrice a toujours un écran blanc après la mise à jour d'iOS. Lui demander d'ouvrir `surflog.fr/diag.html`, « Copier le diagnostic » et de l'envoyer (navigateur, version d'iOS, WebGL), puis réparer selon ce qu'il montre.
- **Orientations des plages** : France faite à 27 spots sur 41 (voir le journal) ; les 14 spots incertains vérifiés le 31 décembre (voir le journal ; l'angle de Penfoul reste incertain) ; Espagne, Portugal et Maroc à mesurer avec une autre source (satellite de la NASA, environ ±10 à 15°).
- **Vue satellite récente du spot** (Copernicus Sentinel-2, niveau 1) : attend le compte Copernicus Data Space du propriétaire ; identifiants dans les secrets GitHub, jamais dans le dépôt.
- **Où surfer ? et mode surf trip** (19 octobre) : le calcul, l'écran jour par jour (option B), la ligne des réglages et l'encart sous la vue semaine sont codés (voir le journal). La **carte** est refaite façon carte météo (ruban + pastilles, jour + moment, conseil du coin) : à vérifier sur téléphone ; idée : affiner avec le propriétaire les orientations de plage du catalogue (Gironde d'abord). Reste aussi : la **pastille sous le nom du spot**, les **traductions** (EN, DE, NL, ES), la règle d'apparition à valider (3 jours sur 7 sous 2 étoiles), vérifier sur téléphone (durée du calcul, rayon 500 km, spots sans orientation), puis le cahier à développer ensemble dans `docs/CAHIER_SURF_TRIP.md`.
- **Vérifier sur téléphone le journal de session refait** (14 octobre) : barre de début, durée, « + Planche », « Prévu · Vécu » en couleur, « + » central de la barre du bas, anciennes sessions (étoiles lues comme des libellés), historique des relevés (Réglages > Aide). Le glisser des encarts (appui long) et les couleurs de la carte Météo aussi.
- **Journal de session, restes** : la photo qui remplit l'heure (idée de la maquette `journal-session-idees.html`, pas faite). Décidé le 14 octobre : pas de « Je pars surfer » ; le bandeau « Tu as surfé hier ? » existe déjà, on n'y touche pas.
- **Loupe de spot dans l'en-tête** (maquette `entete-spot-favoris.html` : 5 en-têtes et 5 façons de placer les favoris, à valider ; la première maquette `loupe-spot.html` est abandonnée : « 1 2 3 » pas compris) : loupe à gauche du nom, ouvre le choix du spot avec recherche active, pastilles 1 2 3 par spot pour choisir la place de favori.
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
- **Candhis (Cerema)** : réseau national de bouées, données sous licence ouverte Etalab 2.0 (citer le Cerema et l'organisme de la campagne, la date de mise à jour, ne pas altérer les données). Bouée temps réel la plus proche des spots de Gironde : **03302 Cap Ferret [TR]** (mesure toutes les 30 min : H1/3, Hmax, Th1/3, direction au pic, étalement, température de l'eau). Pas d'API publique documentée : les chiffres sont dans la page web de la station. Le serveur n'autorise pas l'appel direct depuis le navigateur (pas d'en-tête CORS) : il faudrait un petit relais. À étudier : demander un accès propre au Cerema, ou regarder les jeux de données sur data.gouv.fr.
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
- Au moment de publier l'APK sur le site (`web`) : l'APK du site est numérotée avec le numéro de construction du site (vers 600), plus bas que les APK d'essai (1000 et plus) : il faudra aligner la numérotation (par exemple SURFLOG_BUILD_NUMBER) pour que l'APK du site s'installe par-dessus.
