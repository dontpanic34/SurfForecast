# Décisions et règles de travail

## 2 janvier 2027 : dernier lot
- « Tu réduit le graph semaine tu augmentes le graph journée, le journal de bord doit être expliqué dans la visite guidée, ( il partage son encart avec la ressemblance détecté. Tu corriges tout le reste tu code tu compile et tu up sur site web + apk. Qd c'est fait tu éteins tout et on touche plus a rien ».
- Plus de volet ; visite guidée de sept encarts pour tous ; le modèle ne se choisit plus que sur la page « Modèles ».
- Vent = médiane des 5 modèles, gardée.
- `analyse.py` ne compare le vent qu'à 3 spots : constaté, non corrigé.
- Choix de l'assistant, à confirmer : le questionnaire de niveau n'est plus imposé au premier lancement ; « Noter » ouvre la saisie d'une session, l'icône ouvre le carnet ; sur la page « Modèles », le grand chiffre du vent est le ressenti, comme sur l'accueil, et chaque colonne le vent du modèle.

## 2 janvier 2027 : la ressemblance en bandeau
- Maquette B validée : bandeau fin entre la courbe du jour et la semaine, sur la page principale, sans doublon.

## 2 janvier 2027 : « Spots » en lignes, volet en icônes
- « Bcp trop gros mdr remet la vue icône, comme ça même déplié ça gêne pas ».
- « je veux d'abord voir pays basque puis landes puis gironde puis bretagne et après le reste ». Puis validé (« Oui ») : 10 lignes pour la France, avec une petite carte satellite faite avec nos fonds, rien repris d'une autre appli.
- « pour la carte je veux un icône qui montre le plein écran ».

## 2 janvier 2027 : carte fixe et vue Nouveau pour tous
- « carte fixe, code tout et lance sur apk et sur le site ! On met par défaut la vue nouvelle pour tous même les anciens ».
- La carte de l'accueil ne se déplace plus : la toucher ouvre « Où surfer ? ». La vue Nouveau est imposée une seule fois ; on peut revenir à Classique dans les réglages.
- Le modèle « Moyenne » s'appelle « Surflog ».
- Choix de l'assistant, à confirmer : « Où surfer ? » s'ouvre toujours à x0,5, sans reprendre la dernière position.

## 1er janvier 2027 : bouée dans Motivation, webcam nue, widget en trois colonnes
- La bouée quitte la webcam pour l'encart Motivation. La barre de lecture de la webcam ne se montre qu'au toucher.
- Le widget se présente comme la bande, sans fond ni emoji, en une seule taille, et donne les mêmes marées que l'appli.
- Vue du ciel : ce réglage (village à gauche, forêt derrière) ne concerne que Montalivet. « La vue ciel concerne juste Montalivet en vrai. »
- Choix de l'assistant, à confirmer : barre cachée seulement sur la webcam de l'accueil (en plein écran elle reste) ; une seule pastille de vitesse qui passe de x1 à x2 puis x4.

## 1er janvier 2027 : tout sur un écran, bouée sur la webcam
- La vue Nouveau tient sur un écran, sans défiler, en 2D, 3D et Carte ; c'est l'image qui prend la place restante.
- La bouée la plus proche s'écrit en pastille sur la webcam.
- Choix de l'assistant, à confirmer : relevé de plus de 12 heures masqué ; sans webcam, pas de pastille ; sur un écran bas, webcam et courbes rapetissent aussi.

## 1er janvier 2027 : bande sous l'image, plus de pic
- Le pic de houle est retiré (« Donc oui, on continue de retirer, le pic. ») ; cela remplace ce qui a été décidé le même jour sur le pic dans Motivation. Les planches ne reviennent pas.
- Bande sous l'image d'après `docs/refonte-suite/bande-sous-image/` (branche des documents), chevron de marée à côté de l'heure (« Oui code avec le chevron à côté »).
- Choix de l'assistant, à confirmer : la bande est sous la Carte comme sous la 2D et la 3D ; quand la taille au bord est connue, la colonne s'intitule « Au bord » et garde la taille au large ; le détail de la houle s'ouvre toujours sur l'image.

## 1er janvier 2027 : « Modèles » dans l'encart, les boutons derrière une languette
- Validé par le propriétaire (maquettes `docs/refonte-suite/vue-3d/` et `encart-boutons/`, variante C, branche des documents) : « Oui code les deux ». « Modèles » est à côté de « Motivation » et n'est plus sur la scène ; Réglages, Où surfer, Carnet et Thème sont dans un encart qui glisse depuis le bord droit, ouvert par une languette à la hauteur de la webcam, au même endroit sans webcam ; la webcam prend la largeur libérée ; toucher ailleurs referme ; bulle montrée une fois : « Tout est ici : réglages, où surfer, carnet et thème. »
- Choix de l'assistant, à confirmer : la bulle des outils arrive à l'ouverture qui suit celle des couleurs (une seule bulle à la fois) ; le retour d'Android referme l'encart ; le point orange de « Où surfer » se voit aussi sur la languette ; en thème clair, l'encart prend les couleurs claires.

## 1er janvier 2027 : sous-pages des réglages, variante B pour les sources
- Validé par le propriétaire : « Oui code avec les résumés ». Maquette : `claude/nuit-ecrans`, `docs/refonte-suite/ecrans-restants/` (section 3 du LISEZMOI).
- Sources, Surflog : un résumé par ligne, le texte entier au toucher. Le titre « Sources des prévisions » reprend le nom de la ligne qui y mène.
- Pages pleines pour Langue, Widget, Application, Historique des relevés et Comprendre ; le titre de section répété est retiré (Widget, Application).
- Deux résumés de la maquette étaient faux et ont été corrigés : AROME HD n'est pas « en coulisses » (son vent entre dans la médiane aujourd'hui et demain) ; les nuages viennent d'ECMWF, pas de Météo-France.

## 1er janvier 2027 : vue Nouveau en thème clair
- Validé par le propriétaire (« Theme A ») : la variante A « Brume marine » de `docs/refonte-suite/ecrans-restants/` (branche `claude/nuit-ecrans`, capture `clair-a`). La variante B (blanc et bleu pâle) est écartée.
- Les chiffres posés sur l'image restent blancs avec une ombre ; les couleurs de note et de vent sont assombries.
- Choix de l'assistant, à confirmer : cinq verts et rouges distincts sont gardés pour la légende (la maquette n'en montrait que quatre) ; le vent garde ses trois couleurs (jaune, orange, rouge), assombries, sans le vert dessiné sur la maquette ; le choix « 2D / 3D / Carte » et la pastille « Modèles » sont blancs sur l'image ; la carte et les petites bulles posées sur l'image (bouée, détail de la houle) restent sombres.

## 1er janvier 2027 : profil, comparaison des niveaux (version A)
- Validé par le propriétaire : « Version A code , les vagues faudra plutôt mettre un surfeur sur une vague on met ça a la todo tout a la fin ! ». Maquette : `docs/refonte-suite/ecrans-restants/` (branche `claude/nuit-ecrans`), version A et « profil jamais renseigné ». Les autres écrans de cette maquette ne sont pas validés.
- Ton niveau et ses voisins en grand l'un sous l'autre, les autres en vignettes. Bouton du questionnaire fixé en bas.
- Retiré : les cinq noms sous la barre de niveau, sur cette page (le résultat du questionnaire les garde). L'encart « Pourquoi un profil » passe derrière « Comment ça marche ? » quand le niveau est connu.
- Images : les vagues de l'appli, provisoires, sans étiquette « photo ». Les photos d'un surfeur sur une vague viendront tout à la fin.
- Choix de l'assistant, à confirmer : toucher un voisin déplie « À travailler » et « Pour la marche d'après » ; toucher une vignette l'ouvre en entier, la retoucher la referme ; sur un profil jamais renseigné, les cinq images ne se touchent pas.

## 1er janvier 2027 : webcam, Viewsurf d'abord et une vraie barre de lecture
- Demande du propriétaire : toucher l'image ne change plus de caméra ; on doit pouvoir revenir en arrière pour revoir une vague ; priorité à Viewsurf ; GoSurf seulement quand Viewsurf ne marche pas ; la vue « Montalivet Nord » (même caméra) retirée.
- Choisi par la session : barre de l'appli sous l'image (pause, −10 s, curseur, retour au direct), la même sur les deux écrans. Elle pilote la vidéo du lecteur officiel, dans ce qu'il garde déjà en mémoire : rien n'est enregistré, ni téléchargé en plus, le logo et le lecteur restent.
- « Viewsurf ne marche pas » : lecteur en maintenance, vue disparue, page introuvable, dernière vidéo de plus de 24 h, ou aucune image 25 s après l'ouverture. Hors ligne : on ne conclut rien de la page. « Actualiser » redonne sa chance à Viewsurf.

## 1er janvier 2027 : formulaire de planche
- Validé par le propriétaire : la maquette A, à curseurs (« Version A code »). La variante B à molettes est écartée.
- Choix de l'assistant, à confirmer : hors fourchette, le verdict reste en blanc (seul « Dans ta fourchette » est vert, comme sur la maquette).

## 1er janvier 2027 : vue Carte, pic dans l'encart Motivation, plus de suggestion de planche
- Validé par le propriétaire (maquettes `docs/refonte-suite/vue-carte/` et `pic-encart/`, branche des documents) : « Carte » devient le troisième choix de la vue Nouveau, à côté de 2D et 3D. Vue large seule, déplaçable et zoomable, mer colorée avec les contours et leurs chiffres, point jaune sans nom, mentions en minuscule ; pas de lecture, d'échelle, de boutons ni de ligne « Pic » sur la carte ; Vent, Au bord et Marée restent.
- Ses mots : « l'arrivée du [pic], on va le changer. Et on va le mettre là où il est normalement. Dans son onglet motivation. Les planches, on n'aura plus aucune suggestion de planche. On saura juste dans nos stats quelle planche on a le plus surfée. » Cette règle remplace tout ce qui concerne la « planche du jour ».
- Choix de l'assistant, à confirmer : fond ESA WorldCover (comme « Où surfer ? »), la mention nomme donc ESA, Copernicus et Open-Meteo, pas IGN ; toucher Vent ou Au bord ne fait rien sur la carte ; sans pic (montée de moins de 0,2 m sur 7 jours), rien à la place ; les heures de nuit comptent ; la statistique porte sur toutes les sessions ; les phrases « Sors la grosse planche ! » et « Jour de longboard ! » sont remplacées.
- Gardé, à trancher par le propriétaire : le volume conseillé de « Mon matériel » (« Ton volume ») et les planches des pros dans « Aller plus loin ».

## 1er janvier 2027 : une petite bulle par page au lieu des visites guidées
- Décidé par le propriétaire : plus aucune visite guidée à étapes (Nouveau et Classique) ; une seule petite bulle par page, montrée une fois, fermée en touchant n'importe où, sans « Suivant », « Passer », points ni fond assombri.
- Demandé après les premières captures : la bulle écrit la légende des couleurs ; dans la vue Nouveau, un trait et un curseur montrent que c'est le liseré de la houle (et pas les heures) ; sur la carte d'un secteur, les icônes avec leur légende au lieu d'une phrase.
- Légende : Parfait, Très bon, Bon, Correct, Taille limite (orange), Médiocre ou venté, Mauvais. Carte d'un secteur : losange « Top », étoile « Favori », puis les couleurs. « Où surfer ? » garde « Touche la côte ou la mer : la zone s'allume avec ses infos. »
- Choix de l'assistant, à confirmer : « Taille limite » pour l'orange (petit jour, gros jour, challengeant) ; en Classique le curseur vise le trait du jour sous les étoiles, avec « ★ : les mêmes pour tous » ; le toucher qui ferme la bulle agit aussi sur la page, sauf sur la bulle elle-même.

## 1er janvier 2027 : carte des secteurs (choix du spot)
- Décision du propriétaire (rapportée par la session principale) : « Oui au 2e toucher ». Le second toucher sur un spot (liste ou carte) ouvre directement ses prévisions ; le chevron garde la fiche, seul accès à l'ajout et au retrait d'un favori sur cette page.
- Validé par le propriétaire : le dessin E (points et feuille) pour la Gironde, les Landes et le Pays basque, en sept secteurs ; les autres régions gardent leur carte.
- Plus aucune parenthèse dans les noms affichés ; les noms enregistrés ne changent pas.
- Choix de l'assistant, à confirmer : « meilleur » = le meilleur du secteur ouvert (aucun quand tout est trop gros ou sans note) ; points gris pour les spots des secteurs non chargés ; une croix sous la flèche de droite pour fermer (absente de la maquette) ; en feuille plein écran, toucher une ligne redescend à la moitié pour voir le zoom ; la fiche ne dit pas « offshore / onshore ».

## 1er janvier 2027 : « Où surfer ? », la carte de houle
- Maquette `docs/refonte-suite/europe/` (branche des documents) validée par le propriétaire, avec le choix du spot : x0,5 Atlantique, x1 Europe, x2 façade, x3 secteur ; houle, période ou vent. Un toucher renseigne, il ne zoome pas. La carte se rouvre où on l'avait laissée.
- Décisions du propriétaire : les chiffres des spots viennent de `shownHeight`, comme partout (« large » écrit quand la part au bord n'est pas sûre) ; la carte s'ouvre sur la moyenne des modèles, les modèles seuls restent au choix.
- Aucun téléphone ne télécharge la grille point par point : huit petits fichiers communs, refaits quatre fois par jour, sur une branche `carte` à un seul commit. Activé le 1er janvier 2027 (accord du propriétaire) ; la carte écrit l'heure du dernier relevé : « Update : 9h47 » (ses mots).
- Retour du propriétaire le même jour : « les titres en haut europe atlantique etc ca prend bcp trop de place ». Le nom du lieu disparaît ; une seule ligne dit le modèle et ce qu'il est (« ECMWF · modèle européen »), la toucher en change. Choix de l'assistant : la ligne est à gauche, à côté du retour, et la liste des modèles porte les mêmes explications.
- Arrivée de la houle (accord du propriétaire : « oui ajoute l'arrivée de la houle ») : toucher une zone de houle au large ajoute « Chez toi (Lacanau) vers dim. 15 h », pour le spot ouvert dans l'appli (son nom seul s'il n'est pas en favori), arrondi à 3 h. Rien si la houle ne va pas vers le spot (30° près) ou si une terre les sépare.
- Mesuré avant de coder : avec la période moyenne des fichiers, l'heure tombait 5 h trop tard ; on prend la période du pic (1,2 x moyenne ; GFS la donne déjà). La ligne se tait sous 12 s de période moyenne environ (estimation sans valeur) et au-delà de 48 h de trajet.
- Photos : ESA WorldCover 2021 (Sentinel-2), licence CC BY 4.0, embarquées, mention affichée. Les photos IGN ne sont demandées qu'en France, au x3.
- GFS donne 0 m sur ses cases de terre : on prend la case de mer voisine.
- Choix de l'assistant : spot de référence = celui ouvert dans l'appli, s'il est dans le pays affiché ; Hossegor remplace Capbreton parmi les repères ; au x3, tous les spots du secteur, et ceux trop serrés attendent un zoom plus fort ; toucher un spot ouvre un encart qui mène à sa prévision ; un fichier de plus de 36 h est refusé ; sans fichier, la carte le dit et garde photos et spots.
- Disparaît de l'ancien écran : rayons 50 à 500 km et ligne « Depuis… », carte NASA avec cercle et maison, réponse du jour, pastilles des 7 jours avec étoiles ici et ailleurs, « Pas la peine de bouger », distance et temps de route, meilleure heure et raison détaillée, ligne « chez toi », avertissement de fiabilité à 3-4 jours. Restent : le point orange et ses seuils, le classement (top 5), le conseil du coin en plus court.

## 1er janvier 2027 : tempête, mer totale au large
- Accordé par le propriétaire (« oui corrige ») : quand la houle seule s'effondre parce que le modèle range la mer en « mer du vent », « Large » et la note prennent la mer totale (hauteur, période et direction ensemble).
- Règle choisie par l'assistant (`OffshoreSea.kt`, `totalSeaShare`), la même partout où la houle est lue, modèle par modèle, avant la moyenne. Part de mer totale = trois rampes multipliées : mer totale de 2 à 3 m ; mer totale x période moyenne de la mer du vent de 16 à 24 ; mer du vent / mer totale de 25 à 50 %.
- Sous 2 m de mer totale, rien ne change jamais. Un passage progressif plutôt qu'un seuil : un seuil ajoutait des sauts d'une heure à l'autre.
- Le clapot reste affiché et compté dans la note ; la houle secondaire, déjà dans la mer totale, n'est pas ajoutée une seconde fois.
- La règle « la houle reste la donnée brute » tient toujours : on choisit entre deux valeurs du modèle, on n'en invente pas.

## 1er janvier 2027 : taille au bord et vent
- Maquette A validée ; chaque spot a sa part (calée sur WAVEWATCH III), la même toute la semaine ; plus de multiplicateur par type de spot. Notes inchangées.
- Vent de la carte, de la page Spots et de « Où surfer ? » : même calcul que l'écran principal.

## 1er janvier 2027 : la même taille partout
- Ses mots : « On affiche partout la même taille pour que ça soit crédible mais on met la taille au large visible seulement sur la page vue (sous la taille au bord) sinon ça va trop chargé de tout avoir partout ».
- La taille au bord est la taille montrée sur tous les écrans. La taille au large ne s'écrit que sur la page de la vue (Nouveau et Classique), en petit dessous.
- Spot sans part sûre : on n'invente rien, il garde le chiffre du large, avec un petit mot « large » dans les listes.
- Notes et couleurs inchangées (houle du large). Carnet : la valeur du large reste enregistrée telle quelle ; la taille au bord s'ajoute à côté pour les nouvelles sessions, les anciennes gardent leur chiffre.

## Comment travailler avec le propriétaire
- **Maquette d'abord** (HTML), puis validation du propriétaire, puis code. On ne code pas avant le « go » sur la maquette.
- **Rien n'est mis en ligne sans « go » explicite.** « En ligne » veut dire le site ET l'appli (APK).
- **Règle du 12 octobre 2026 : quand le propriétaire dit « go », on publie et on met en ligne tout de suite, sans redemander.** Sans « go », rien n'est publié.
- **Ordre de publication (changé le 12 octobre 2026) : `web` (le site) d'abord, `unified` (l'appli) seulement si le propriétaire le demande.** Cela gagne du temps. Attention : la construction du site fabrique l'APK à partir de `unified` ; tant que `unified` n'est pas poussé, l'APK téléchargeable sur surflog.fr reste celui de la dernière version de `unified`. Pour les deux branches : reprendre les commits par cherry-pick (les historiques divergent), vérifier que le code est identique à celui validé, et contrôler que la construction est verte.
- Pas de compilation en local possible : on compile et teste par l'intégration continue (`workflow_dispatch` de `build-kmp.yml` sur une branche de travail ; le déploiement ne se fait que pour les branches `web` et `unified`).
- Une publication = `unified` (fusion de la branche de travail) puis `web` (avance rapide). Les pushs sur ces branches compilent et testent avant de déployer.
- Parler simplement, en français, sans jargon.
- **En cas de doute, poser la question** au propriétaire avant de publier ou de trancher.
- **Le ressenti avant le prévu** (règle générale, 11 octobre 2026) : l'appli montre et note ce qu'on sent sur place, pas la valeur brute de la prévision. Vaut pour le vent (déjà fait : vent ressenti), les nuages, la température, la houle, etc. À chaque chiffre affiché, se demander « qu'est-ce qu'on ressent vraiment ? » et, si c'est différent du prévu, afficher le ressenti (le prévu au plus en détail). Les cas restants sont dans `A_FAIRE.md`. **Exception tranchée : la houle reste la donnée brute** (hauteur et période comme sur tous les sites) ; la marée et son effet sur le spot, c'est au surfeur de les connaître. Le ressenti vaut pour le vent, la température et la couverture nuageuse.

## Règles de produit déjà tranchées
- **Spots nommés par leur pic** (2 décembre 2026) : la liste montre directement les pics (La Piste, Les Océanides, Santocha, Le Prévent, La Gravière…), comme Il y a du surf, sans passer par un nom de ville ni par un niveau « commune → pics ». Un pic n'entre dans la liste que s'il a sa **vraie** prévision (coefficients SWAN calculés avec la carte des fonds pour sa plage), jamais une copie de la prévision du voisin.
- **Pluie** : on garde le dessin actuel, seulement plus visible, avec des fondus d'apparition et de disparition. Pas de gouttes ni de traînées.
- **Pluie en 3D et 2D** (31 décembre 2026, remplace la ligne du dessus pour ces deux vues) : version « Fine » (gouttes rares, pâles, lentes, qui s'effacent vers la plage).
- **Parapluie en 2D** (31 décembre 2026) : dès qu'il pleut, une des six poses au hasard ; personnages retirés au sort à chaque affichage.
- **Spot sans webcam** (31 décembre 2026) : maquette A2, scène nettement plus basse, les quatre boutons (dont « Où surfer ») à droite sur la scène, jamais dans l'en-tête.
- **Vent** : toujours heure par heure, aucune option de pas. Même flèche (pointe fine du déroulé, agrandie) dans le déroulé et la semaine. L'heure choisie descend un peu et est soulignée.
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

## 29 décembre : un seul écran en affichage Simple

- Plus de menu du bas ni de page Semaine ; journal et réglages en haut. L'affichage Avancé ne change pas.
- Trois vues : vue du ciel, dune, bord. Pas de vue « vague ».
- Le travail demandé est confié à d'autres agents pour que le propriétaire puisse continuer à discuter.
- Les trois traits des jours reprennent le code de la vue avancée (`dayBandsInTimeOrder`).
- **Favoris en haut** (1er janvier 2027) : sous chaque nom, les conditions de maintenant (l'heure en cours), et non celles de ce soir.

## Réglage « Modèle » (1er janvier 2027)
Décidé par le propriétaire : la maquette (une ligne « Modèle », la liste des sites), les huit sites, les logos, GEFS et Previmer à ajouter.

Choix de l'assistant, à confirmer :
- Auto reste le réglage par défaut et ne change pas d'un chiffre. Un site passe par-dessus Auto, qui finit la semaine quand le modèle du site s'arrête.
- Fondu de 12 h pour la houle et 6 h pour le vent entre deux modèles : pas de saut.
- Jamais le nom d'une source qui n'est pas lue : Surf-Forecast affiche « GFS Wave 25 km » et Yadusurf « GFS Wave (WaveWatch III) » tant que GEFS et Previmer ne sont pas branchés, avec une phrase qui le dit. La maquette écrivait « GEFS » et « Previmer, puis WaveWatch III ».
- Choisir un site, ou Auto, repart des modèles conseillés : un choix fait à la main dans « Sources des prévisions » est remplacé. L'inverse est vrai aussi.
- ECMWF ne donne que la mer totale : pour Windy, la houle affichée est la mer totale, et le clapot reste celui d'Auto.
- Yadusurf : AROME s'arrête à la fin de demain, comme ailleurs dans l'appli, puis ARPEGE, puis GFS.
- Un seul modèle affiché : pas de fourchette de périodes ni de vent. La fenêtre « Modèles » montre toujours ce que dit chaque modèle.
- « Où surfer ? » : la ligne « Moyenne » porte le nom du site ; la couleur de la mer prend le fichier commun le plus proche (ECMWF pour Windy, GFS pour les autres).
- Les jours passés ne suivent pas le réglage : ce sont des relevés, pas des prévisions.
- GEFS : la moyenne publiée par la NOAA, contrôlée contre les 31 calculs (hauteur et période égales). Sa direction est fausse près du nord (350 et 10 donnent 180) : au-delà de 40 degrés d'écart, on garde celle du calcul de contrôle.
- Point de mer : quand la case de GFS Wave donne moins de 70 % de la mer d'Auto par grosse houle, un site lit la case voisine, vers le large. Sans cela, « Windguru » montrait 2,2 m un jour à 4,7 m.
- Coût : un site ajoute une ou deux demandes à Open-Meteo par écran (vent d'ECMWF 9 km, modèle de houle en plus, point de mer). Surflog n'en ajoute aucune, sauf une par relevé de liste qui contient un spot de `SeaPoints.kt`.
- Notre modèle s'appelle « Surflog » (et non « Auto »), et chaque choix dit en deux lignes au plus comment il est calculé (**décidé par le propriétaire**). « Sources des prévisions » suit le même nom (choix de l'assistant).
- Le point de mer vaut aussi pour Surflog (**décidé par le propriétaire** : « Oui corrige »). Seuls 30 spots changent, au-delà de 36 h.

## Houle en Bretagne (1er janvier 2027)
Décidé par le propriétaire : MF-WAM seul en Bretagne jusqu'à J+3 (« Oui intègre ») ; la moyenne ailleurs, où elle est meilleure.
Choix de l'assistant, à confirmer : zone géographique (Loire au Mont-Saint-Michel, Vendée et Normandie exclues) ; retour à la moyenne en un jour après J+3 ; une phrase ajoutée dans « Sources des prévisions ».
