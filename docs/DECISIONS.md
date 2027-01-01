# Décisions et règles de travail

## Comment travailler avec le propriétaire
- **Maquette d'abord** (HTML), puis validation du propriétaire, puis code. On ne code pas avant le « go » sur la maquette.
- **Ne rien retirer sans le demander** (29 décembre 2026) : avant d'enlever ou de cacher quoi que ce soit à l'écran (texte, repère, bouton, réglage), le dire et attendre l'accord. Chaque annonce d'APK ou de maquette liste ce qui disparaît.
- **Position et orientation d'un spot : ne jamais poser la question au propriétaire** (31 décembre 2026) : pour chaque spot, ajouté ou déjà là, on regarde soi-même sur l'IGN (photo aérienne et trait de côte) son vrai emplacement et sa vraie orientation, on corrige et on déplace si besoin, puis on le note dans le journal.
- **La Sud** (Hossegor, 31 décembre 2026) : juste à côté de la digue du port, face à la Fédération française de surf.
- **Rien n'est mis en ligne sans « go » explicite.** « En ligne » veut dire le site ET l'appli (APK).
- **Règle du 12 octobre 2026 : quand le propriétaire dit « go », on publie et on met en ligne tout de suite, sans redemander.** Sans « go », rien n'est publié.
- **Ordre de publication (changé le 12 octobre 2026) : `web` (le site) d'abord, `unified` (l'appli) seulement si le propriétaire le demande.** Cela gagne du temps. Attention : la construction du site fabrique l'APK à partir de `unified` ; tant que `unified` n'est pas poussé, l'APK téléchargeable sur surflog.fr reste celui de la dernière version de `unified`. Pour les deux branches : reprendre les commits par cherry-pick (les historiques divergent), vérifier que le code est identique à celui validé, et contrôler que la construction est verte.
- Pas de compilation en local possible : on compile et teste par l'intégration continue (`workflow_dispatch` de `build-kmp.yml` sur une branche de travail ; le déploiement ne se fait que pour les branches `web` et `unified`).
- Une publication = `unified` (fusion de la branche de travail) puis `web` (avance rapide). Les pushs sur ces branches compilent et testent avant de déployer.
- Parler simplement, en français, sans jargon.
- **En cas de doute, poser la question** au propriétaire avant de publier ou de trancher.
- **Le ressenti avant le prévu** (règle générale, 11 octobre 2026) : l'appli montre et note ce qu'on sent sur place, pas la valeur brute de la prévision. Vaut pour le vent (déjà fait : vent ressenti), les nuages, la température, la houle, etc. À chaque chiffre affiché, se demander « qu'est-ce qu'on ressent vraiment ? » et, si c'est différent du prévu, afficher le ressenti (le prévu au plus en détail). Les cas restants sont dans `A_FAIRE.md`. **Exception tranchée : la houle reste la donnée brute** (hauteur et période comme sur tous les sites) ; la marée et son effet sur le spot, c'est au surfeur de les connaître. Le ressenti vaut pour le vent, la température et la couverture nuageuse.

## Règles de produit déjà tranchées
- **Taille au bord** (31 décembre 2026) : maquette **A** (la taille au bord en grand, le large en petit). Avec la part WW3 par spot, **plus de multiplicateur par type de spot** (bancs, récif) ; son calage de Montalivet reste. Pas encore de « go » pour coder.
- **Modèles** (31 décembre 2026) : les juger à la mesure des bouées et savoir lesquels ne servent à rien (`MODELES.md`).
- **Spots nommés par leur pic** (2 décembre 2026) : la liste montre directement les pics (La Piste, Les Océanides, Santocha, Le Prévent, La Gravière…), comme Il y a du surf, sans passer par un nom de ville ni par un niveau « commune → pics ». Un pic n'entre dans la liste que s'il a sa **vraie** prévision (coefficients SWAN calculés avec la carte des fonds pour sa plage), jamais une copie de la prévision du voisin.
- **Pluie** : on garde le dessin actuel, seulement plus visible, avec des fondus d'apparition et de disparition. Pas de gouttes ni de traînées.
- **Pluie en 3D et 2D** (31 décembre 2026) : version « Fine » (gouttes rares, pâles, lentes, qui s’effacent vers la plage). Maquettes `docs/refonte-suite/pluie/`, 3D et 2D validées ; code prêt dans `pluie.patch`, pas encore sur `unified`.
- **Vent** : toujours heure par heure, aucune option de pas. Même flèche (pointe fine du déroulé, agrandie) dans le déroulé et la semaine. L'heure choisie descend un peu et est soulignée.
- **Vent en affichage Simple** (29 décembre 2026, remplace « toutes les 2 heures ») : la rangée de la vue avancée (une flèche par case), dans la pastille du haut, sur le même axe des heures que la courbe et la barre des heures ; la nuit regroupée comme en avancé.
- **Réglages de la personne** (29 décembre 2026) : sur l'appli comme sur le site, tout ce qu'elle a configuré est toujours gardé d'une ouverture à l'autre.
- **Nuages** (29 décembre 2026) : ceux du modèle européen (ECMWF) ; pluie et température restent celles de Météo-France.
- **Courbe de marée** (29 décembre 2026) : mer haute en haut, comme un graphique ; flèche vers le haut à la pleine mer, vers le bas à la basse mer.
- **Échelle de houle** : fixe (2 m à une hauteur fixe, resserrée au-delà), jamais ajustée à la houle du jour ; les graduations s'arrêtent à la houle atteinte.
- **Marée** : une ligne sous la jauge avec le coefficient et les deux marées qui correspondent le mieux aux heures d'ensoleillement ; repères sur la ligne des heures.
- **Thème** : un seul bouton « Thème » dans la barre du bas, l'icône montre le thème vers lequel on bascule.
- **Phrases** : jamais décourageantes, jamais de « trop gros / trop petit / trop creux pour toi ». Les phrases ne disent pas une taille absolue (les seuils dépendent du profil). Nouvelles phrases : « Taille limite », « Taille un peu juste », « Gros jour, à jauger sur place », « Creux et puissant ».
- **Profil** : plus de questions sur la taille, la période, le clapot ou le vent. À la place, des exemples concrets (4 tailles de vague x 3 vents : de terre, de côté, de mer) avec 5 réponses : Je reste à terre, J'y vais quand même, Parfait, Je me challenge, Trop gros pour moi. Peu de couleurs.
- **Nuages** : rendu réaliste, couverture continue le long de l'axe, soleil derrière, couvrent toute la hauteur et passent derrière l'eau (opaque). Ne pas re-passer 3 jours dessus : si l'approche actuelle échoue, passer au plan B (images de ciel générées, fondues).

## Vocabulaire du vent et du surf (décidé le 12 octobre 2026)
- **Quatre sortes de vent** : offshore, **side-off**, **side-on**, onshore. Le « côté » est coupé à **90° de la mer** : de 90° à 135° c'est du side-off (il reste de la famille offshore), de 45° à 90° du side-on (famille onshore). On ne dit plus « sideshore » (il a pourtant été publié le 12 octobre dans les phrases : à corriger, voir `A_FAIRE.md`).
- On dit **la barre** (pas « line-up »).
- **Pas de km/h dans les questions ni dans les exemples du profil** : beaucoup de surfeurs ne savent pas quelle force de vent ils surfent, ils savent seulement si c'est onshore, offshore, etc. La force se dit en mots, avec ce qu'on voit sur l'eau : léger (la surface est presque lisse), modéré (elle ride), soutenu (elle se froisse), fort (ça hache), très fort (c'est démonté). Le curseur « Vent maximum » devient cinq crans avec ces mots ; les km/h ne restent qu'en indication discrète. Dans les phrases du déroulé, il n'y a déjà aucun chiffre.
- **Profil** : la proposition « depuis mon journal » est abandonnée. Le sélecteur de niveau en quatre cases est gardé comme point de départ, suivi des exemples de vagues (jugés pas trop lourds). Questions possibles : « Qu'est-ce que tu surfes ? » (la mousse, les reformes, l'épaule, le peak, le tube), « Tu passes la barre ? », « La taille où tu t'éclates », « La plus grosse que tu surfes sans stress » ; plus de « Au large, tu te sens… ». **(Remplacé par la version 2 ci-dessous) Questionnaire « prof de surf » (12 octobre 2026)** : une question à la fois, la suite dépend des réponses. Depuis quand ; combien de fois par mois ; mousse, lisse ou les deux ; take-off dans la mousse (parfait en un seul temps / à travailler / en plusieurs temps) ; si mousse seule : « tu veux passer au lisse ? » ; take-off dans le lisse ; quelles vagues dans le lisse (reformes, épaule, peak, tube) ; **jusqu'à quelle taille tu passes la barre** puis comment on la passe (prêt à surfer / impressionné : je m'éloigne du pic, je me repose, j'analyse / je passe, mais en galère / je passe si c'est le bon moment) ; la rame (le physique) ; la taille où on s'éclate ; la plus grosse sans stress. **Physique** : « Ta rame » (je rame longtemps sans souci / ça va, je fatigue au bout d'un moment / je fatigue vite) et « Quand tu passes la barre… » (ça y est, je suis prêt à surfer / impressionné : je m'éloigne du pic, je me repose, j'analyse / mitigé / je ne passe pas la barre). Vent : un seul curseur « Vent maximum » en km/h (« au-delà, c'est pourri pour moi »), plus de « sensible / moyen / tolérant ».

## Les cinq niveaux (propriétaire, prof de surf, 12 octobre 2026)
Débutant, Intermédiaire, Confirmé, **Avancé** (nouveau), Expert. Définitions données par le propriétaire (tailles = repères à confirmer) :
1. **Débutant** : mousse (ou reformes), take-off à travailler ou en plusieurs temps, ne passe pas la barre ou seulement tout petit ; taille idéale genoux à taille. **Il n'a pas besoin d'offshore** : un peu d'onshore ou pas de vent lui convient mieux (« pas de vent » vaut pour tout le monde, inutile de le noter). **L'offshore, c'est du creux** : s'il dépasse un peu sa zone de confort, il risque de planter (take-off pas bon).
2. **Intermédiaire** : commence à surfer le lisse sur petites vagues ; passe la barre quand c'est petit ou au bon moment ; taille à poitrine. **Il se place en fonction des autres** : le monde le rassure.
3. **Confirmé** : autonome, **capable de localiser une vague même s'il n'y a personne** ; poitrine à tête.
4. **Avancé** : sa taille idéale est celle où il peut faire de vraies manœuvres et chercher l'endroit critique : environ 1,5 m jusqu'à 2 m, un peu plus ; au-dessus, c'est pour les sensations (à 2,5 m on ne fait pas les mêmes manœuvres). Cherche à être plus critique, radical, engagé. N'a pas vraiment besoin de l'appli pour lire les conditions.
5. **Expert** : pas de limite ; surfe le gros, le creux, le tube, **et surfe quand c'est pourri** (trouve le créneau de la journée où le vent est moins fort, les phases lisses, une reforme intéressante si c'est démonté au large) ; tient le courant à la rame ; n'a pas besoin de l'appli pour lire les conditions. « Pour l'appli, l'expert c'est à peu près l'avancé. »
- **(Remplacée par la version 2 ci-dessous) Règle du niveau (proposée le 12 octobre 2026)** : le niveau est **la marche la plus basse** parmi ce que le surfeur vise (« ce qu'il cherche sur la vague ») et les limites posées par ses réponses : mousse seule (Débutant, ou Intermédiaire si take-off parfait et envie de lisse), take-off dans le lisse (en plusieurs temps : Intermédiaire ; à travailler : Confirmé), vagues surfées (reformes : Intermédiaire, épaule : Confirmé, peak : Avancé, tube : Expert), taille où il passe la barre (je ne passe pas / genoux : Débutant, taille : Intermédiaire, poitrine : Confirmé, tête : Avancé, surcote : Expert ; une façon de la passer autre que « prêt » baisse la limite d'une marche), rame (fatigue vite : Intermédiaire, ça va : Avancé). « Depuis » et « combien de fois » ne changent pas le niveau. Voir `docs/maquettes/organigramme.html`.
- **Questionnaire du profil, version 4 (13 octobre 2026, à valider)** : propositions de l'assistant, demandées par le propriétaire.
  - **« Quelles vagues » est fusionnée dans « où tu te places »** (mêmes limites, donc doublon) : les reformes et l'épaule vont avec la première réponse (« j'ai du mal à localiser le pic, je me fie aux gens »).
  - **Question propre à l'Expert** (seulement si on cherche à exprimer ses manœuvres ou plus) : « Quand c'est pourri (vent fort, mer démontée, courant), tu… » : je reste à terre ou j'attends mieux / j'y vais, mais je subis (limite Avancé) / **je trouve le créneau de la journée, les phases lisses, une reforme intéressante, et je tiens le courant à la rame** (Expert). La réponse « encore au-dessus » devient « surfer partout, tout le temps, même quand c'est pourri ».
  - **Huit niveaux** (la liste du propriétaire) : Débutant, **Débutant +**, Intermédiaire, **Intermédiaire +**, Confirmé, **Confirmé +**, Avancé, Expert. **« + » = un seul point te retient** au niveau où tu es (une seule limite est la plus basse ; tout le reste est au niveau d'après). Pas de « Avancé + » ni « Expert + ». En mousse seulement : Débutant, ou **Débutant +** si le take-off est « tout le temps en un seul temps » et qu'on veut passer au lisse (plus de passage à Intermédiaire par la mousse).
  - **Le niveau change bien la note et la couleur** : mesuré sur le vrai calcul de l'appli (voir `JOURNAL.md`). Les « + » serviraient à adoucir les seuils entre deux niveaux (à brancher plus tard sur les profils du calcul : il n'y en a que quatre, beginner / intermediate / confirmed / expert, pas d'« avancé »).
- **Questionnaire du profil, version 3 (12 octobre 2026, nuit, à valider)** : corrections du propriétaire par rapport à la version 2 ci-dessous.
  - **« Ta rame pour passer la barre » sort du niveau** : c'est de la condition physique, elle ira avec le volume dans « Mon matériel ». « Ta rame pour prendre la vague » reste (c'est du niveau, même pour un débutant).
  - **Le take-off a trois réponses** (décidé par le propriétaire le 12 octobre, « option 2 ») : en un seul temps, **tout le temps** (aucune limite dans le lisse) / en un seul temps, **souvent** (Intermédiaire) / **parfois en un seul temps, ou en plusieurs temps** (Débutant : « parfois » et « en plusieurs temps » sont la même réponse, on peut avoir un moment de génie). En mousse seulement : Débutant, ou Intermédiaire si « tout le temps » et envie de lisse. (Remplace la version à quatre réponses.)
  - **Le pic** : les trois réponses parlent du pic : « j'ai du mal à localiser le pic, je me fie aux gens » (Intermédiaire) / « je repère le pic tout seul, j'y vais si c'est accessible » (Confirmé) / « je sais où est le pic, j'essaie d'être le mieux placé » (Avancé ou Expert).
  - **Mousse seulement : pas de question « ce que tu cherches »** (elle n'avait pas de sens pour un débutant) ; « tu veux passer au lisse ? » la remplace. Pour le lisse, la question n'a plus la réponse « te lever et garder la mousse ».
  - **Tailles** : genoux (environ 0,5 m, à confirmer), taille (environ 0,8 m), poitrine (environ 1,2 m), tête (environ 1,5 m), au-dessus de la tête (environ 2 m, « overhead »).
  - **On écrit « reformes »** (pas « reformes »).
  - **Avancé et Expert** : avec ces questions, ils ne se séparent que sur « ce que tu cherches » (« encore au-dessus », à définir) et sur la taille de la barre (au-dessus de la tête, prêt à surfer). À compléter avec des questions propres à l'expert (surfer quand c'est pourri, trouver le créneau, tenir le courant, le creux, le tube).
- **Questionnaire du profil, version 2 (12 octobre 2026, soir, à valider)** : deux chemins seulement, **la mousse seulement** ou **le lisse** (« les deux » est supprimé : celui qui surfe le lisse surfe aussi la mousse).
  - Questions communes : depuis quand ; **à quelle fréquence** (quelques fois par an, 1 à 2 fois par mois, chaque semaine, plusieurs fois par semaine) ; **toute l'année ou surtout l'été** ; mousse seulement ou lisse. Ces trois-là ne changent pas le niveau.
  - **Lisse** : jusqu'à quelle taille on passe la barre (je ne passe pas encore, genoux, taille, poitrine, tête, **au-dessus de la tête** : on ne dit plus « surcote ») ; comment on la passe (prêt à surfer / impressionné : je m'éloigne du pic, je me repose, j'analyse / **je passe, mais en galère** = plus ou moins n'importe quand et n'importe où / **je passe si je suis au bon endroit, au bon moment** = entre les séries) ; **ta rame pour passer la barre** (sans souci / fatigue au bout d'un moment / fatigue vite / n'avance pas aussi vite qu'il devrait).
  - **Les deux chemins** : **ta rame pour prendre la vague** (assez de vitesse au take-off, à chaque fois / pas toujours / souvent non), **avant** le take-off, car on réussit un take-off si on a assez de vitesse ; puis le take-off : en un seul temps tout le temps / en un seul temps parfois / en plusieurs temps. Pour le lisse : quelles vagues (les reformes, l'épaule, le peak ; **le tube est retiré : c'est une manœuvre d'avancé ou d'expert**). Pour la mousse seule : « tu veux passer au lisse ? ».
  - **La planche (proposé le 12 octobre, à confirmer)** : « Tu surfes sur quoi ? » (ta planche principale) : une planche en mousse (type Décathlon, 50 litres) / un longboard ou un mid-length / un fish ou un twin / un shortboard. Une planche en mousse limite au niveau Débutant (les gens qui surfent en mousse sont des débutants) ; les autres ne limitent pas (un débutant peut avoir un grand longboard dur). L'appli a déjà la famille « Mousse » dans « Mon matériel » : la réponse pourrait y être préremplie.
  - **Mousse seulement : confirmé, aucune question sur la barre.**
  - **Le pic** (ajouté, lisse seulement) : « Où tu te places dans l'eau ? » : je me place là où il y a du monde (limite Intermédiaire) / je repère la vague tout seul et j'y vais si c'est accessible (Confirmé) / je sais où est le pic et j'y vais tout le temps (aucune limite : Avancé ou Expert). C'est ce qui sépare Confirmé, Avancé et Expert dans l'eau. Surfer le peak dans « quelles vagues » ne plafonne plus.
  - **À confirmer** : « ta rame pour prendre la vague : pas toujours » plafonne à Confirmé (le propriétaire n'a pas confirmé cette ligne). **La fréquence et la saison ne changent pas le niveau et ne sont pas évoquées dans le résultat** (décision du propriétaire : pas de message de prudence ; elles serviront plus tard au volume de planche : quelqu'un qui surfe quelques fois par an et surtout l'été a besoin de plus de volume, car la houle d'été est moins puissante et le physique suit moins ; sujet à traiter avec le volume, qui est compliqué). Les réponses sont simplement conservées dans le profil.
  - Dernière question : ce qu'on cherche sur la vague.
  - **Règle du niveau, version 2** : la marche la plus basse parmi ce qu'on vise et les limites : rame pour prendre la vague (assez de vitesse : aucune ; pas toujours : Confirmé ; souvent non : Intermédiaire) ; **mousse seulement** : Débutant, ou Intermédiaire si take-off « tout le temps en un seul temps » et envie de lisse ; **lisse** : take-off (tout le temps : aucune ; parfois : Confirmé ; en plusieurs temps : Intermédiaire), vagues (reformes : Intermédiaire ; épaule : Confirmé ; peak : aucune), barre (je ne passe pas / genoux : Débutant ; taille : Intermédiaire ; poitrine : Confirmé ; tête : Avancé ; au-dessus de la tête : Expert, baissée d'une marche si on ne la passe pas « prêt à surfer »), rame pour passer la barre (sans souci : aucune ; ça va : Avancé ; n'avance pas assez vite : Confirmé ; fatigue vite : Intermédiaire). Voir `docs/maquettes/organigramme.html` et `profil-questions.html`.
- **Ce que le surfeur cherche sur la vague** (question ajoutée le 12 octobre, une par niveau) : Débutant : se lever, et garder la mousse le plus longtemps possible ; Intermédiaire : avoir des take-off dans le lisse ; Confirmé : suivre la vague dans le lisse le plus longtemps possible ; Avancé : exprimer ses manœuvres, s'améliorer, être plus critique ; Expert : encore au-dessus (**définition à donner par le propriétaire**).
- **Le niveau se définit uniquement par des questions** (questionnaire de prof de surf) ; la rame et la barre plafonnent ce qui est accessible, le take-off dit la qualité. Les cas « challengeants » se définissent avec le niveau au-dessus (« ça me va / challengeant / trop gros »), pas par une taille abstraite.

## Règle du vent (décidée le 11 octobre 2026)
- **Un seul chiffre « ressenti »** pour le vent, comme une température ressentie : vent moyen + **35 %** de l'écart avec les rafales. Exemple : moyen 8 km/h, rafales 22 km/h donnent 13 km/h. Source du choix : pas de règle publiée pour le surf ; les rafales dépassent le vent moyen de 15 à 50 % sur l'eau (rapport 1,25 en moyenne), et la méthode du « vent moyen équivalent » (gust / 1,85) correspond à environ 28 % sur un cas très rafaleux. 35 % est une estimation à ajuster sur des jours connus. L'appli est faite pour le surf, pas pour le kitesurf.
- Ce chiffre sert à la couleur de la flèche, à la phrase et à la note. Il est affiché sous la direction dans la colonne des heures ; le détail (moyen et rafales) apparaît seulement pour l'heure choisie, dans l'encart du bas.
- **Cette règle et son calcul doivent figurer dans le « i » du vent** (voir `A_FAIRE.md`).
- Une règle unique pour la couleur et la phrase : facteur de vent 0,9 et plus = propre (jaune), de 0,6 à 0,9 = gêne (orange), sous 0,6 = fort (rouge), avec l'orientation réelle de la plage. Nouvelles courbes proposées (à valider) : vent de côté propre jusqu'à environ 12 km/h ressentis, vent de mer légèrement adouci.
- La mémoire du vent (le vent des heures d'avant pèse à 75 %) reste pour la note, mais quand elle change la phrase, la phrase le dit (formulation à choisir parmi A, B, C, voir `A_FAIRE.md`).

## Historique des nuages (ce qui a échoué et pourquoi)
1. Quatre photos étirées : échelle différente en largeur et hauteur, fondus brutaux.
2. Texture unique en bandes avec filtre de couleur par bande : étirée, en marches.
3. Colonnes d'un pixel de texture : pixelisé (texture trop petite agrandie), stries (bords de texture), lent (500 dessins).
4. 12 calques plein écran fondus par masque : bandes plus denses aux transitions (l'opacité de deux calques superposés se cumule), lent.
5. Images prêtes par paliers (publiée, jugée insuffisante par l'autre IA et par le propriétaire) : 14 images prêtes (5 paliers de couverture x 2 thèmes, plus 2 variantes pluie), fondues en **additionnant** (`BlendMode.Plus`, poids de somme 1). Brief pour demander conseil à une autre IA : voir `JOURNAL.md`.
6. **Actuel (à vérifier sur appareil)** : vrais nuages détourés (atlas de 12 sprites issus de 2 photos Gemini agrandies x4 par Real-ESRGAN puis ramenées à x2), posés un à un par `CloudPlan` (couverture ressentie en 4 états, candidats à graine fixe, visibilité progressive, brume floue, voile de couvert, couleurs sous la pluie), dessinés une seule fois dans une image en cache à la taille réelle. Interdits : seuils par colonne, calques plein écran, texture étirée, ColorFilter par bande, fondus de deux images, `BlendMode.Plus`. Scripts de fabrication de l'atlas : `scripts/nuages/`.

## Barre de niveau (XP) : proposé, à valider
- Le niveau s'affiche en barre qui se remplit avec le nom du niveau, sans chiffre.
- 9 tranches égales (16 points par niveau principal, 5 par « + »). « Avancé + » existe.
- Question « Tes manœuvres » pour distinguer Avancé et Expert.

## Questionnaire : retours du 14 octobre
- Plus de question sur la rame pour prendre la vague (doublon).
- Pas de nom de marque dans les réponses.
- Le niveau (note) et la tolérance aux conditions (motivation, vent, onshore) sont deux choses séparées : la tolérance ne change pas la note, elle sert aux recommandations.
- Tolérance aux conditions (vent, taille, motivation) : des questions à trois réponses, pas de curseur. Validé par le propriétaire.
- Condition physique (ressenti à la barre, entraînement hors surf, compétitions) : points qui font évoluer la note dans le niveau, sans changer le niveau. Taille de la barre : reste dans le niveau. Validé par le propriétaire.
- Score : jamais affiché en clair. Seule la barre d'XP avec le nom du niveau ; le chiffre est dans un « i ». Validé par le propriétaire.
- Compétitions : retirées (pas un indicateur de condition physique). Valable pour la maquette et pour l'appli.
- Matériel : page courte, un seul chiffre de volume en gros ; pros, calcul et autres planches seulement derrière « Aller plus loin ». Taille du surfeur retirée. Ne jamais afficher une donnée qu'on ne connaît pas (âge non renseigné = rien d'affiché). Validé par le propriétaire.

## Choix du propriétaire sur les maquettes à choisir (16 octobre 2026)
- **Encarts de l'écran principal** : on retire les options d'affichage et d'ordre des Réglages. Tous les encarts restent sur la page d'accueil ; chacun peut être **réduit** (par exemple « Heure par heure » et « Vent et mer / clapot »). Par défaut tous sont ouverts.
- **Réglages** : une seule page, **sans défilement**, mélange du cockpit et de la page unique. Le niveau avec le style de la page unique (barre d'XP plus jolie, volume écrit). La phrase « Pour passer Expert : tes manœuvres » est retirée de cette carte.
- **Étoiles** : on garde la semaine, proposition C (barre colorée), mais la barre n'est **pas dégradée** : trois segments (matin, midi, après-midi) qui montrent la tendance, colorés selon le niveau.
- **Encart Maintenant** : tuiles (proposition B) réduites en taille, **sans titres** (« Houle », « Vent », « Marée »), pas de mot « Marée descendante » : pour la marée, une phrase du genre « prochaine marée » avec l'heure et la flèche.
- **Vent** : proposition A (rafales : zone grise derrière la courbe ; mots et couleurs : offshore, side-off, side, side-on, onshore).
- **Directions toujours en abrégé** (29 décembre 2026) : ESE, SSO, ONO… jamais « ouest-nord-ouest » en toutes lettres, nulle part.
- **Houle secondaire** : dessous, en plus petit. Orientation écrite en lettres (OSO), les degrés sous la flèche, la puissance en kJ en dessous ; pareil pour la secondaire.
- **Matériel** : « Quand tu les sors » en grille. Planche du jour : à discuter (ne pas prendre de place à l'écran).
- **Tolérance aux conditions** : un interrupteur ; où le mettre reste à discuter. Peu d'infos sur l'accueil.
- **Comparer les niveaux** : l'échelle ; en touchant une marche, ce qui est acquis (plus gros, en gras) et ce qui manque (plus petit).
- **Badges** : proposition B (« Petit jour » / « Gros jour »).

## Choix du propriétaire, deuxième tour (17 octobre 2026)
- **Accueil** : proposition A. Réduire un encart existe déjà dans l'appli (bouton de chaque carte) : on le garde ; on retire seulement les options d'affichage et d'ordre des Réglages.
- **Réglages** : rangées denses. Le thème disparaît (déjà dans la barre du bas). Unité du vent : km/h, nœuds **et Beaufort**. « Graphique de houle » = une page avec les trois curseurs existants (place du graphique semaine, place du graphique jour, hauteur de l'eau) et un **rendu en temps réel**. « Prévisions » : à revoir plus tard (on peut garder un réglage par défaut et l'expliquer).
- **Semaine** : trois segments seuls, ni initiales ni flèche de tendance (on la prendrait pour le vent).
- **Maintenant** : encore plus réduit ; le mot « prochaine » est supprimé ; les mots « marée montante / descendante / pleine haute / basse » ne s'affichent plus (flèche + heure seulement).
- **Houle** : on ne change pas le skin de la carte (ligne hauteur et période à gauche, colonnes par heure). Bloc de direction à droite : « OSO 250° » côte à côte, flèche à la ligne, puissance en kJ à la ligne ; même chose en plus petit pour la secondaire.
- **Comparer les niveaux** : détail sous l'échelle. Le contenu de chaque marche est à retravailler (« take-offs sûrs en un seul temps » et « tu sais où est le pic » ne conviennent pas pour Avancé).
- **Planche du jour** : on met les deux emplacements (en-tête de la phrase et ligne Maintenant), avec une option provisoire dans les Réglages pour choisir. Interrupteur de tolérance : trois points ou mot écrit, à choisir.
- **Tolérance (17 octobre, suite)** : version avec le mot écrit (« Normal », qui passe à Prudent / Motivé au toucher) validée. Effets proposés (à régler sur de vraies journées) : le mode donne la valeur de départ d'après les trois réponses du profil ; il décale seulement les couleurs (tolérance vent et clapot ± 15 %, seuil « challengeant » de la taille ± 8 %, passage orange / jaune / vert ± 8 points), jamais le niveau, les étoiles, la planche du jour ni les volumes.
- **Maintenant, version C (17 octobre)** : une seule ligne « 1,2 m · 9 s · ESE 13 · **COEF 94** ▼ 13:16 », avec COEF et son chiffre en gras entre le vent et la marée, puis la flèche (▲ monte, ▼ descend) et l'heure de la prochaine marée.
- **Maintenant (17 octobre)** : version C validée (une ligne avec COEF en gras entre le vent et la marée, puis flèche et heure).
- **Résultat du questionnaire** : l'encart « Pour passer à… » dit une chose différente pour chacune des huit tranches (de Débutant à Avancé +) ; au sommet (Expert) il n'y en a pas. Pour un « + », on ajoute le seul point qui retient.


## Réponses du 13 octobre au soir (maquettes v3)
- **Marées** : solution A (toutes les marées entre lever et coucher). Pas d'horaires lever/coucher en plus (déjà dans le déroulé). COEF et heures de marée sur la même ligne.
- **Icônes par jour** : solution B à l'essai (le chiffre 1/2/3 règle aussi les segments) ; à juger à l'usage, à retirer si l'écran est trop chargé.
- **Prévisions** : mode Auto par défaut et « Choisir moi-même ». L'orientation de la plage ne change pas à Montalivet : à ranger dans le choix manuel plutôt qu'en premier.
- **Échelle des niveaux** : d'accord sur trois blocs par marche ; les textes sont à rédiger puis à relire.
- **Anciens bugs** : jugés corrigés par la refonte des phrases ; pas de bug de nuages vu ; la hauteur du soleil selon la saison est abandonnée (l'arc n'est que décoratif).
- **Journal** : mélange A + C : question « Tu as surfé ? » le lendemain + bouton « + Session » sur la ligne Maintenant. « Demain ressemble à ta session du 3 mars » : à placer quelque part (à maquetter).
- **Visite guidée** : à refaire, maquette dédiée ; les bulles doivent dire qu'elles suivent ton profil alors que les étoiles ne le font pas.
- **Météo** : validée, l'icône quitte la barre du bas pour l'encart Météo (ressenti, UV, pluie, nuages, eau, lever/coucher).
- **Barre du bas** : le Thème sort de la barre ; une icône « Thème » en haut à droite, à côté du choix des spots.

- **Mon matériel** (13 octobre) : trois onglets validés : « Moi » (poids, âge, niveau), « Mes planches » (conditions sur chaque planche, plus de grille ; le réglage de la planche du jour est ici), « Mon expérience » (depuis quand, fréquence, saison). Le volume reste fixé en haut et se met à jour en direct ; la fréquence agit sur le volume (coefficients proposés : +5 % une fois par semaine, +10 % une fois par mois, +15 % quelques fois par an, à valider).
- **Mon matériel, onglet Moi** : un sixième choix « Mon niveau » (celui calculé par l'appli) est sélectionné par défaut devant Débutant … Expert ; on peut toucher un autre niveau pour comparer le volume à son poids et son âge, et revenir à « Mon niveau » à tout moment.
- **Flèches** (13 octobre, soir) : modèle 3 « pointe de navigation » validé pour toute l'appli (vent, houle, clapot), trois tailles (vent : moins de 10, 10 à 20, plus de 20 km/h ; houle : taille selon l'orientation par rapport à la plage). À coder.
- **Icône de l'eau** : le thermomètre dans l'eau est la bonne idée, mais le dessin proposé est trop laid à côté de la flèche : à redessiner dans le même style (formes pleines, simples).
- **Vent** : le propriétaire pense qu'AROME HD n'est pas bon (relevé du 12 octobre à 14 h : 7,9 km/h contre 15 à 19 ailleurs) et propose la moyenne de deux modèles globaux (ECMWF et GFS). En attente de son accord sur le calcul exact.

## 13 octobre 2026 (soir)
- **Section « Comprendre » validée** (maquette `comprendre-houle`) : 3 chapitres, 11 leçons, 3 outils à manipuler, 3 portes d'entrée (accueil, ⚙ de chaque encart, Réglages). Contenu dans `docs/COMPRENDRE_HOULE.md`. Le chapitre « météo » viendra plus tard.
- **Principe pour la houle, le vent et la période** : l'appli doit être accessible à tous et fiable, sans qu'on aille comparer avec un autre site. Les modèles se comparent en coulisses ; à l'écran, un chiffre par donnée, et seul le détail technique est dans les réglages. On répond aux erreurs du compte-rendu (`docs/COMPTE_RENDU_APPLI.md`) avec ses suggestions. Les choix précis sont à trancher avant de coder.
- **Échelle des notes (13 octobre)** : Mauvais sous 25, Médiocre 25 à 44, Correct 45 à 61, Bon 62 à 79, Très bon 80 à 93, Parfait à partir de 94. Zone de tendance (« Correct à Bon ») : 3 points de part et d'autre d'une limite. Remplace 20 / 40 / 55 / 70 / 90 et ± 4.
- **Libellé de la tolérance** : Flemme, Normal, Motivé (jamais « Prudent »).
- **Consensus des modèles de vagues (13 octobre, validé)** : en Auto, la houle est le consensus de MF-WAM, ECMWF Wave et GFS Wave, heure par heure, la hauteur et la période venant du même calcul. Jusqu'à 36 h : MF-WAM et ECMWF à parts égales, GFS Wave écarté ; dès 60 h : les trois à parts égales ; fondu entre les deux. La houle secondaire s'ajoute à l'énergie de la note. En manuel, le modèle choisi s'applique comme avant. **Conséquence à surveiller** : les kJ sont plus bas qu'avant (l'ancien mélange était trop haut de plus de 100 % sur la bouée), donc les notes baissent un peu ; les seuils d'énergie des profils pourront être recalés après la phase de test.
- **Marée du déroulé : flèches au lieu des points (13 octobre)** : à chaque marée, une flèche posée sur le trait. Vers le haut et au-dessus du trait (bleue) après une marée basse, quand elle monte ; vers le bas et en dessous (verte) après une marée haute, quand elle descend. L'heure et le coef restent écrits dessous.
- **Accès à « Comprendre » (13 octobre)** : un cinquième onglet « Comprendre » dans la barre du bas, plus la ligne dans Réglages > Aide. Plus de carte au milieu de l'écran, plus de lien dans les ⚙ des encarts.
- **« Comprendre » à un seul endroit** (13 octobre 2026) : seul l'onglet « Comprendre » de la barre du bas ouvre les explications. Plus de lignes « Comprendre… » dans Réglages, dans la page Sources et modèles, ni de section « Comprendre » dans le ⚙ des encarts ; la page « Comprendre les prévisions » est supprimée. Les explications des cartes (barres, mer mélangée, rafales, modèles partagés, marée) sont dans la leçon « Lire les cartes de l'appli ».
- **Publication** (13 octobre 2026) : une fois un lot codé et testé, le propriétaire demande de publier sans attendre un nouveau « go » (site `web` puis appli `unified`), puis de lui donner la liste de ce qui reste à faire.

- **Traductions manquantes** (13 octobre 2026) : en allemand, néerlandais ou espagnol, un texte sans traduction s'affiche en anglais.

- **Comprendre dans Réglages** (13 octobre 2026, soir) : « Comprendre » n'est plus un onglet de la barre du bas ; il se trouve dans Réglages > Aide (une seule entrée, plus l'accès depuis les « i »). Remplace la décision précédente (onglet du bas).
- **En-tête du spot** (13 octobre 2026, soir) : loupe à gauche, favoris en pastilles au centre (pas de titre ni de chevrons), thème à droite ; les favoris se placent par un menu « Favori 1, 2, 3 » depuis l'étoile du choix du spot.

- **Vocabulaire de la marée** (13 octobre 2026, nuit) : partout dans l'appli, on dit « Montant » et « Descendant » (le vocabulaire du surf), avec une majuscule, comme les noms de planche (Xero, Grace). Pas « montante » ni « descendante ».


## Statistiques anonymes (14 octobre 2026)
Le niveau n'est pas une donnée sensible pour le propriétaire : envoi automatique, sans case à accepter, d'un identifiant aléatoire + version + langue + niveau + réponses au questionnaire. Aucune position, aucune identité. La page de statistiques n'est accessible qu'avec une clé secrète (`STATS_KEY`, dans Cloudflare uniquement).

## Taille au déferlement (14 octobre 2026)
Pas de taille « estimée au déferlement » affichée, ni de leçon chiffrée, ni de champ « taille observée » dans le journal. La formule théorique de Komar et Gaughan donne des tailles bien trop hautes sur nos côtes (1,3 m à 14 s ≈ 2,2 m, démenti par l'expérience du propriétaire : plutôt 1,6 m). La période compte déjà dans la note via l'énergie (hauteur² × période²).


## Où surfer ? et mode surf trip (19 octobre 2026)
Tendance sur 7 jours : option B de la maquette `ou-surfer-tendance.html` (une ligne par jour, étoiles ici, « → zone » quand ça vaut le déplacement, détail heure par heure au toucher). Rayons 50, 100, 300, 500 km ; fond de carte libre de droit (NASA Blue Marble). L'entrée « Où surfer ? » n'apparaît d'elle-même (sous la vue semaine et sous le nom du spot) que si la semaine est mauvaise ici (règle proposée : au moins 3 jours sur 7 à moins de 2 étoiles, à valider) ; la ligne des réglages est toujours là. Le mode surf trip complet (décision monter / attendre / changer, météo du séjour, conseils de van) se développe dans `docs/CAHIER_SURF_TRIP.md`.


## Vent : consensus de tous les modèles (21 octobre 2026)
Le vent affiché est la **médiane des vitesses** de tous les modèles qui ont l'heure (ECMWF, GFS, AROME HD, AROME, ARPEGE), la direction est la moyenne pondérée par la vitesse, et les **rafales** sont la moyenne des deux plus fortes annoncées. Raison : le 20 octobre, ECMWF et GFS donnaient 50 km/h de rafales à Montalivet contre 70 à 87 pour l'AROME HD et les sites de prévision ; la moyenne des deux modèles mondiaux (règle du 12 octobre) était trop faible ce jour-là. Hors de France et au-delà de quatre jours, il ne reste souvent que deux modèles (leur moyenne). Les notes baissent les jours de rafales fortes, voulu (remarque d'un ami sur le poids du vent).

## Orientations des plages mesurées, pas de spots secrets (22 octobre 2026)
Les orientations des spots français sont **mesurées** sur la limite terre-mer officielle de l'IGN (BDTOPO, service WFS de la Géoplateforme) : direction de la côte sur 1,2 km et sur 2,5 km autour du spot, orientation vers le large ; la valeur n'est retenue (arrondie à 5°) que si les deux mesures s'accordent à 15° près, sinon l'ancienne valeur du catalogue reste. Les spots que le propriétaire veut garder secrets ne sont jamais ajoutés au catalogue (le dépôt est public) ; il règle leur orientation à la main dans les réglages.

## Taille au bord : formule calée sur Montalivet (13 novembre 2026, proposé)
Pour l'outil « Ce que ça donne au bord » (encart Houle, maquette `docs/maquettes/houle-au-bord.html`), la formule brute de Rider Report (Komar et Gaughan) donne des tailles trop grosses à Montalivet (2,0 m pour 1,3 m à 14 s, même en plage douce) : refusée par le propriétaire. Proposé en version 2 : garder la forme de la formule mais la **caler sur l'observation du propriétaire** (1,3 m à 14 s = 1,6 m au bord, Montalivet = plage douce), types de spot proportionnels (bancs marqués × 1,16, récif × 1,25), affichage en **repères de surfeur** (« séries à la poitrine »), échelle des surfeurs qui surfent fléchis (règle du propriétaire : 1,5 m = taille d'homme, 2 m = overhead) : moins de 0,3 m chevilles, 0,6 genoux, 0,8 taille, 1,1 poitrine, 1,35 épaules, 1,7 taille d'homme, 2,5 overhead, 3,5 double overhead, avec la fourchette en mètres et six petites tuiles de chiffres. Retirés à la demande du propriétaire : le bonhomme, le long paragraphe, le graphique des 30 minutes et le réglage « Plus petit / Juste / Plus gros ». La note et les étoiles ne changent pas. En attente de validation.

## Où surfer ? : la carte en premier (13 novembre 2026)
Écran refait selon `docs/maquettes/ou-surfer-lisible.html` version 2, validée par le propriétaire : la carte d'abord avec la réponse du jour écrite dessus et les 5 meilleurs spots numérotés (noms juste dessous), puis les jours en pastilles, le pourquoi, le classement et le conseil du coin en plages. Les pastilles de jours remplacent les lignes par jour de l'option B (19 octobre). Plus de Matin / Midi / Après-midi : chaque spot a son meilleur moment. Un jour « vaut le déplacement » si ailleurs fait au moins 3 étoiles et 1,5 de plus qu'ici. Temps de route estimé (distance × 1,3 à 80 km/h).

## Rafales et houle ajustées d'après le bilan (14 novembre 2026)
Décidé par le propriétaire après le bilan du 14 novembre, sans attendre la fin du test : les **rafales** affichées sont le milieu entre la médiane des modèles et la moyenne des deux plus fortes (avant : la moyenne des deux plus fortes) ; **GFS Wave** compte pour un sixième au plus dans la houle dès 60 h (avant : un tiers). Le vent moyen reste la médiane des modèles : donner plus de poids aux AROME par vent fort a été testé sur les relevés et n'apporte rien. À revoir au bilan de fin novembre (`scripts/collect/analyse.py`).

## Mes pics et marée (3 décembre 2026)
- **Pas de niveaux de marée** (basse, mi-marée, haute) dans les coefficients SWAN : ce qui fait qu'une vague casse bien, ce sont les bancs de sable, qui bougent et que l'appli ne peut pas connaître. Ne pas surcharger l'appli.
- **Mes pics** : l'ajout se fait depuis le choix du spot (« Ajouter mon pic »), avec la position du téléphone ou un point GPS, puis un nom. Plus d'écran « Mes spots » à part. Les pics restent sur le téléphone.
- **Favoris** : de 1 à 5 en haut, au choix, en pastilles de même largeur. Le nom s'adapte à la place : entier s'il tient, sinon sans article, sinon les premiers mots entiers, sinon le début et un point (au moins 3 lettres ; à 5 favoris, « Mon. », « Lac. », « Cap. »). Pareil pour ses pics, sans nom court à saisir.
- **« Où surfer ? »** : la boussole quitte l'en-tête et passe dans le choix du spot, pour faire de la place aux 5 favoris.

## Couleurs de l'affichage Simple : palette « Sobre » (28 décembre 2026)
- **La couleur de la note** (rouge mauvais, orange moyen, vert bon, vert foncé parfait : le 29 décembre, le propriétaire garde les couleurs actuelles de l'appli, pas de bleu) ne sert qu'à la note : le titre, le liseré de la courbe, les cheminées des jours.
- **Le vent garde ses couleurs dans le graphique** (flèches et chiffres, selon sa force).
- **Houle, période et vent d'une seule couleur** dans les gros chiffres, en blanc ; tout ce qui est secondaire (kJ, houle et période secondaires, rafales, direction) en gris léger.
- **Un seul bleu pour l'interface** (onglets, choix). La marée et l'UV en blanc (la flèche ↗ ou ↘ suffit). Restent le jaune du jour dans la barre des heures et le rouge LIVE.

## Une seule phrase au lieu d'un titre et d'une phrase (28 décembre 2026)
- **Affichage Simple** : plus de titre (« Challengeant », « Bon »…) au-dessus de la phrase. La phrase seule, dans la couleur de la note, sous l'heure.
- **Les 45 phrases validées** sont dans `docs/maquettes/phrases.html` (colonne « Proposé »). Les cas à part sont dits dans la phrase (« Trop gros pour toi, à voir sur place », « Trop petit pour toi »), et chaque niveau a sa phrase quand rien ne gêne (« Conditions parfaites, fonce ! », « Très bon : bonne taille, vent propre », « Bonne taille, vent propre »).
- **Chaque phrase tient sur une ligne** : tester la longueur à chaque nouvelle phrase.

## Écran principal : tout sans défiler, lisible en dix secondes (29 décembre 2026)
- **Tout tient sur l'écran principal**, sans défiler vers le bas. Vaut aussi pour les maquettes.
- **Un coup d'œil suffit** : les gens ne regardent pas une série entière, toutes les infos doivent se lire en dix secondes.
- Le bas (la journée heure par heure) reste compact, la scène 3D garde la plus grande place.
- **Houle, période et vent** : disposition « Dans l'eau » choisie en maquette : grands chiffres blancs sans cadre, posés sur l'horizon derrière les vagues, vent dans une boussole (N, E, S, O, flèche au centre) entre la houle et la période. Pas de phrase de marée, la courbe suffit. La phrase de la note reste toujours visible.

## 29 décembre

- Le travail demandé est confié à d'autres agents pour que le propriétaire puisse continuer à discuter.
- Les trois traits de couleur des jours reprennent le code de la vue avancée (`dayBandsInTimeOrder`), sans le recoder.
- Affichage Simple : plus de menu du bas, plus de vues Jour et Semaine. Un seul écran.
- Fond : 3D seulement, plus de choix du fond.
- Chiffres sur la 3D : une seule ligne sur la plage, disposition B, sans blocs ; direction du vent sous la flèche, dans sa couleur.
- Carte marée, vent et houle : aucune ligne verticale.

## Carte Motivation (29 décembre, dans la maquette)

- Pas de pastille de couleur devant la phrase : la 1re ligne est écrite dans la couleur de la note, la 2e reste neutre.
- Lever et coucher du soleil tout en bas à droite de la carte Motivation, sans rien retirer de la 2e ligne.
- Pastille « Modèles » en haut à droite de la carte marée, en face du coef.

## Ligne de chiffres sur la plage (29 décembre, dit par le propriétaire)
- Chaque détail est centré au-dessus de SON chiffre, toujours à la même place : houle secondaire au-dessus de la houle primaire, kJ au-dessus de la période, rafales au-dessus du vent.
- Rafales : le chiffre d'abord, puis « rafales » en toutes lettres, comme une unité (« 18 rafales »).

## Vue 2D : personnages (31 décembre, dit par le propriétaire)
- Parapluie sans planche **validé** : dès qu'il pleut (pluie ou orage), une des six poses au hasard.
- Tout ce qu'on ajoute en surfeurs et personnages est **aléatoire mais cohérent** avec les conditions (taille, vent, météo, heure).
- **Une même heure doit pouvoir montrer plusieurs scènes** : nouveau tirage à chaque affichage, pas une scène fixe par heure.

## Zones de la carte de région (31 décembre 2026)
Noms validés par le propriétaire (retour relayé par la conversation principale) : **Nord-Médoc** (Le Verdon à Montalivet), **Sud-Médoc** (Le Pin Sec à Lacanau, Super Sud compris), **Le Bassin** (Le Porge au Wharf), **Nord-Landes** (Biscarrosse à Vieux-Boucau, Le Vivier compris), **Sud-Landes** (Les Casernes à La Digue de Tarnos), **Le BAB** (Tarnos et Boucau à Milady), **Sud Pays basque** (Ilbarritz à Hendaye). Le Pays basque espagnol reste à part, dans la liste Espagne.
- **Choix du spot (1er janvier 2027)** : le propriétaire part sur le choix E de la maquette des cartes (points colorés sur la carte, liste en feuille en bas avec Tous / Favoris / Top, la carte suit la liste, noms seuls quand elle est zoomée). Pas encore de « go » pour coder.
- **Noms de spots (1er janvier 2027)** : rien entre parenthèses à l'affichage (« Super Sud », « Sainte-Barbe », « Belharra »…), c'est trop long. Les noms enregistrés (favoris, carnet) ne changent pas : on retire la parenthèse à l'affichage, partout, favoris et carnet compris. À appliquer dans l'appli avec le prochain code du choix du spot.
- **Validé le 1er janvier 2027** : la maquette « Où surfer » (docs/refonte-suite/europe) et le choix du spot, mode E (docs/refonte-suite/carte-regions, 1a2b6cd). En cours de code sur claude/refonte, pas d'APK.
- **Visites guidées supprimées** (1er janvier 2027) : une seule petite bulle par page (vue Nouveau, choix du spot, Où surfer), montrée une fois, fermée d'un toucher ; le bouton « Visite guidée » des Réglages disparaît. Les maquettes de visites de la nuit ne servent plus.
- **Modèle du site habituel** (1er janvier 2027) : variante A, huit sites avec leur logo (Surfline, Surf-Forecast, Yadusurf, Windguru, Windy, Allosurf, Surf-report, Lacanau Surf Info) ; GEFS et Previmer ajoutés aux sources et à l'analyse des modèles.
- **Cacher des spots : abandonné** (1er janvier 2027) : inutile maintenant que la liste suit la carte. La maquette reste sur claude/nuit-cacher.

## 1er janvier 2027 : vue Carte, pic de houle, planches
- Vue Carte validée (dernière maquette), sans ligne « Pic » sur la carte : le pic va dans l'encart Motivation (validé, à coder).
- Plus aucune suggestion de planche. Les stats disent seulement quelle planche est la plus surfée.
- « Modèles » doit aller à côté de « Motivation » : maquette d'abord.
- Validé (« Oui code les deux ») : « Modèles » à côté de « Motivation » ; Réglages, Où surfer, Carnet, Thème dans un encart ouvert par une languette au bord droit (variante C). En code, pas d'APK.
- Bob (jeu de surf) : en pause, on y revient quand tout le reste sera fini (1er janvier).
- Niveaux du profil : version A validée (1er janvier), en code.
- Formulaire de planche : version A (curseurs) validée (1er janvier), en code.
- Sous-pages des réglages : maquette validée avec les résumés (B) pour les sources (1er janvier), en code.
- Thème clair : variante A « Brume marine » choisie (1er janvier).
- Installation neuve : la vue Nouveau s'ouvre par défaut (1er janvier), codé sur claude/refonte.
- Bob : à la demande du propriétaire (dans sa session), le jeu et le tracé Roundhouse sont réunis en ligne sur surflog.fr/game (page publique, /roundhouse y renvoie).
- GEFS : laissé de côté, Surf-Forecast reste sur GFS (1er janvier).
- « Ton volume » et les planches des pros sont gardés (1er janvier) : ce ne sont pas des suggestions dans les prévisions.
