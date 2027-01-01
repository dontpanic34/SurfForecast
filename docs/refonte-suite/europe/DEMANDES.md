# Carte Europe : dernières demandes de changements

Les trois demandes de « Demandé » sont appliquées dans la maquette (31 décembre), en attente d'avis. Référence donnée par le propriétaire : la carte Surfline (échelle verticale à paliers, « 1x » à côté de la lecture, choix par un bouton à chevron). Les images jointes à ce dossier : `europe-avant-apres.png`, `europe-houle-periode-vent.png`.

## Demandé
1. Barre de temps avec lecture automatique, à plusieurs vitesses.
2. Choix entre houle, période et vent sur la même carte.
3. Échelle de couleurs lisible comme celle de Surfline (« je pense qu'on va reprendre »). Cela remplace la demande précédente : peu de teintes, sans rouge, orange ni vert.

## Proposé par Claude, sans réponse
- Toucher la mer pour lire hauteur, période, direction et vent (à la place des chiffres par zone).
- Terre en gris uni, avec frontières et quelques villes.
- Fond issu d'OpenStreetMap plutôt que Google Maps (question posée : pourquoi pas les spots sur Google Maps ?).

## Demandé avant et déjà dans la maquette
- Zoom Europe, pays, région ; quelques spots au niveau pays, tous en zoomant.
- Choix du jour et curseur horaire.
- Houle animée, un chiffre par zone qui suit la zone.
- Vraies prévisions ; maquette animée et navigable.

## À savoir
- Données : Open-Meteo, semaine du 31 décembre, figée. Grille de 2° (houle du large), spots calculés avec la formule « au bord » de l'appli.
- Étoiles et classement simplifiés, ce ne sont pas ceux de l'appli.
- Recherche, favoris et « + » ne font rien. La Gironde seule est nette au zoom.
- Rien n'est validé ni codé dans l'appli.

## Demandé ensuite (31 décembre), fait dans la maquette, à valider
- Des zones fixes avec un chiffre chacune, à la place des chiffres qui suivent les vagues, et des chiffres au large. Remplace « un chiffre par zone qui suit la zone ». Liste dans `proto.html` (ZONES).
- 3 spots par pays avec leur nom sur la vue Europe (fait dans la maquette, à valider). Spots de référence cités : Lacanau plutôt que Montalivet, Hossegor plutôt que Capbreton, Biscarrosse entre les deux. Spots par niveau de zoom : à revoir avec le propriétaire.
- Trop de chiffres sur les côtes : vue Europe, seuls les spots affichés ont un chiffre, écrit côté terre ; les chiffres au large restent. Remplace les 14 zones côtières (fait dans la maquette, à valider).
- Encore trop chargé : vue Europe allégée à 6 spots, La Torche, Lacanau (ou Hossegor), Zarautz (à voir), Pantín, Peniche, Taghazout (fait dans la maquette, à valider).
- Ensuite : Sagres pour l’Algarve ; bouton de zoom x1 (vue la plus large lisible, validée par le propriétaire comme principe) puis x2, x3, x4 jusqu’à la vue par secteur, spots ajoutés sans chevauchement (fait dans la maquette, à valider). Peniche ou Ericeira : à confirmer.
- Vue x1 plus à l’ouest (voir l’Atlantique et les dépressions, côtes au bord droit) ; légende cachable, à gauche, loin des côtes, comme Surfline (fait dans la maquette, à valider). Question ouverte : une vue de tout l’Atlantique pour voir les dépressions se former.
- Vue de tout l’Atlantique et légende qui ne montre que les couleurs visibles à l’écran : demandées et faites dans la maquette (31 décembre), à valider. Vrai vent ajouté le 1er janvier, sur les deux vues.
- Les 5 niveaux de zoom visibles sous les jours, celui en cours plus gros et coloré, les autres grisés, accès direct (fait dans la maquette, à valider). Vue Atlantique validée sur le principe.
- Jours et barre horaire fusionnés en une seule barre en bas (fait dans la maquette, à valider). Loupe, favoris et « + » : le propriétaire n’en voit pas l’intérêt, réponse attendue avant de retirer. Le tutoyer.
- « + » et étoile retirés de la maquette, loupe gardée (demandé par le propriétaire).

## Refonte sur image du propriétaire (1er janvier, relayée par une autre session ; faite dans la maquette, à valider)
- En-tête : retour, titre, loupe ronde, croix. Houle / Période / Vent en trois boutons à icônes, toujours visibles, en bas à droite, empilés (précision du propriétaire).
- Spots en pastille sombre : repère bleu, nom et houle, période en dessous (en mode Vent : vent, direction en dessous). Au large : pastille hauteur et période avec flèche. Favoris gardés en jaune.
- Légende : fine barre en dégradé à gauche, ouverte, repliable ; couleurs visibles seulement ; affichée aux vues x0,5 et x1.
- En bas : zooms juste au-dessus de la barre du temps (jours et heures fusionnés). Encart du pays conservé.
- Aucune étiquette coupée ni superposée, vérifié à 390 × 780 et 360 × 640. À x3 et x4, les points glissent un peu le long de la côte pour tenir sans traits. Vues x1 et x2 recadrées selon la hauteur de l'écran.
- Disparus : dessins de vague colorés selon la qualité, vent sous chaque spot à x4 (visible en mode Vent), bouton « Houle » en bas, loupe en bas.
- Pastilles jugées trop grosses : réduites et rendues plus transparentes (1er janvier, à valider).
- 1er janvier : retirés les traits animés dans l'eau et le texte « Ven 1 · 10 h » ; zooms et choix Houle / Période / Vent (replié, s'ouvre vers le haut) rentrés dans la barre du bas (demandé par le propriétaire, fait dans la maquette, à valider).
- 1er janvier : contours des zones de houle (ligne et hauteur tous les mètres) avec flèches fixes de direction, à x0,5 et x1 : priorité du propriétaire, fait dans la maquette, à valider. La carte Pression viendra ensuite, en 4e choix.
- 1er janvier : pastilles de houle au large retirées de la carte Houle (les contours donnent la hauteur) ; gardées sur Période et Vent.

## Dix points demandés le 1er janvier : faits dans la maquette, à valider
1. Passage automatique en vue x0,5 quand on se déplace au bord.
2. Chiffres des contours sur la ligne, en haut de chaque zone, un peu plus petits.
3. L'heure à côté du jour ouvert.
4. Contours aussi sur Période et Vent.
5. Plus de chiffres au large.
6. Bulle (houle, période, direction, vent) en touchant le chiffre d'une zone.
7. Plus de pastilles : texte seul, ou fond très transparent sans contour.
8. Retour à « maintenant » ; journée en boucle aux vues rapprochées ; carte rouverte là où on l'avait laissée.
9. Bouton modèle en haut, avec son nom.
10. Quatre niveaux de zoom au lieu de cinq : x0,5 Atlantique, x1 Europe, x2 façade avec couleurs et contours, x3 secteur avec ses spots (validé).
Couleur de qualité sur le point du spot : à part, pas pour le moment.

Précisions sur ces dix points :
- Disparus : zoom x4 (l'ancien x4 devient x3, l'ancien x3 n'existe plus), toutes les pastilles, les chiffres au large de Période et Vent. Ajouté : bouton « maintenant » (horloge) à droite de la vitesse. La légende s'affiche aussi à x2.
- Houle : hauteur totale des vagues (houle et mer du vent), car la houle seule n'existe pas chez ECMWF dans Open-Meteo. C'est aussi ce que montrait déjà le calcul des spots. Les chiffres au large sont donc plus hauts qu'avant.
- Modèles : vagues ECMWF, MF-WAM, GFS ; vent ECMWF, GFS, ICON. ARPEGE et AROME absents : ils s'arrêtent avant la fin de la semaine. ECMWF affiché par défaut. Pas de consensus dans la maquette, alors que l'appli en a un : à trancher.
- Contours : Houle 1, 2, 3, 4, 5, 6, 8, 10, 12 m ; Période tous les 2 s ; Vent 21, 39, 61, 87 km/h. Une ligne trop courte ou coincée entre deux noms n'a pas de chiffre.
- GFS donne 0 m sur ses cases de terre, même au bord (Lacanau, La Torche, Pantín…) : `modeles.py` prend la case de mer voisine. À prévoir aussi si la carte est codée dans l'appli.

## 1er janvier, retours relayés par une autre session : faits dans la maquette, à valider
- « La terre est floue en x3 » : photos nettes (IGN, zoom 10) sur les 20 secteurs, tous pays.
- Un toucher ne zoome plus. Côte, terre proche ou spot : le secteur s'allume, encart en bas (nombre de spots, meilleur spot, taille au bord, période, vent), chevron pour l'ouvrir. Mer : toute la zone entre deux lignes s'allume, encart houle, période, direction, vent à l'endroit touché. Remplace la bulle sur le chiffre. Le détail suit l'heure ; croix pour fermer.
- Aquitaine : les sept secteurs du dessin E. Ailleurs, treize secteurs provisoires (`secteurs.py`), à revoir avec le propriétaire.
- x3 ouvre maintenant un secteur, plus toute la Gironde. Encart du pays caché pendant qu'une zone est choisie.
- Six spots ajoutés pour que chaque secteur ait le sien : Biscarrosse, Mimizan, Hossegor, Côte des Basques, Lafitenia, Hendaye. Leur vent est celui du spot voisin (quota du jour atteint) : relancer `modeles.py` pour le vrai.
- Nombre de spots : celui de l'appli. Meilleur spot : choisi seulement parmi les spots de la maquette.
- Licence : hors de France, ces images viennent du service de l'IGN mais leur origine et leur licence ne sont pas confirmées. Maquette seulement. Pour l'appli, l'option déjà connue est Sentinel-2 (Copernicus, 10 m, voir `docs/COTE.md`).
