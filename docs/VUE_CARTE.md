# Vue « Carte » : voir la houle arriver (étude et maquette)

Troisième vue de l'encart d'accueil, après 2D et 3D. **Étude et maquette seulement, aucun code dans l'appli.** En attente de l'avis du propriétaire.

- Maquette : `docs/refonte-suite/vue-carte/vue-carte.html` (à ouvrir dans un navigateur ; toucher les heures, les jours, la lecture).
- Captures : `docs/refonte-suite/vue-carte/captures/`.
- Reconstruire : `python3 -I data.py` puis `python3 -I spots.py` (prévisions), puis `node build.js`, puis `node captures.js`.

## En bref (proposé)

1. Source : **Open-Meteo Marine**, comme le reste de l'appli, même style que « Où surfer ».
2. **Un seul fichier préparé à l'avance** (tâche GitHub Actions, 4 fois par jour), lu par tous les téléphones. Pas d'appel à la grille depuis le téléphone.
3. Deux cadrages : **Près** (golfe de Gascogne, 0,5°) et **Large** (Atlantique nord-est, 2°), par le bouton qui sert à « Vue large » en 3D.
4. Variable : houle du large (`swell_wave_height`, direction, période), donnée brute, comme décidé.

## Mesures (essai réel du 1er janvier 2027, 7 jours, un pas toutes les 3 h)

| | Près | Large | Les deux |
|---|---|---|---|
| Zone | 12° O à 1° E, 42 à 50° N | 36° O à 4° E, 30 à 60° N | |
| Pas | 0,5° (environ 50 km) | 2° (environ 200 km) | |
| Points demandés | 459 | 336 | 795 |
| Points en mer | 323 | 282 | 605 |

- Appels à Open-Meteo pour fabriquer le fichier : **9 requêtes HTTP** (100 points au plus chacune), soit **795 appels au sens du quota** si un point compte pour un appel (hypothèse prudente, voir plus bas).
- Réponses d'Open-Meteo (pour la machine qui fabrique) : environ 4,8 Mo, 0,4 Mo compressées (chiffres de l'essai, qui comptaient aussi une petite requête pour le spot).
- **Fichier pour le téléphone** (3 octets par point de mer et par pas : hauteur, direction, période) : **102 ko, 62 ko compressés** pour les deux cadrages et 7 jours. Près seul : environ la moitié.
- Fond de carte : des images à embarquer une fois dans l'appli (quelques centaines de ko), rien à télécharger ensuite.
- Le fichier JSON de la maquette (315 ko) est moins compact que le fichier proposé pour l'appli.

## Quota et licence d'Open-Meteo

Pages lues le 1er janvier 2027 : [conditions](https://open-meteo.com/en/terms), [tarifs](https://open-meteo.com/en/pricing).

- Gratuit pour un usage **non commercial** : moins de 10 000 appels par jour, 5 000 par heure, 600 par minute ; 300 000 par mois. Limites par adresse IP. Aucune garantie de service.
- « Non commercial » exclut les applis avec **abonnement ou publicité**. Les dons volontaires sont admis.
- Données sous **CC BY 4.0** : citer la source (« Houle : Open-Meteo.com ») et signaler qu'on la transforme (carte interpolée).
- Comptage : plus de 10 variables ou plus de 2 semaines comptent plusieurs fois (pas notre cas). Les pages **ne disent pas** comment compter une requête de 100 points : on suppose 100 appels.

| Façon de faire | Appels par jour | Téléchargé par personne |
|---|---|---|
| **Fichier préparé, 4 fois par jour (proposé)** | environ 3 200, quel que soit le nombre d'utilisateurs | 62 ko, puis rien tant qu'il n'a pas changé |
| Chaque téléphone appelle la grille Près | 459 par ouverture de la carte | environ 200 ko ; 21 ouvertures par jour et par adresse IP au plus, et le quota sert aussi à l'appli |

Le direct depuis le téléphone est donc écarté. Avec le fichier préparé, reste un point à surveiller : les machines de GitHub partagent leurs adresses avec d'autres, et le relevé `scripts/collect` y consomme déjà du quota. Demandes par paquets de 100 avec une pause, et on garde le dernier fichier si l'une échoue.

## Autres sources regardées

| Source | Finesse | Accès | Licence | Avis |
|---|---|---|---|---|
| Open-Meteo Marine | celle de MF-WAM, ECMWF, GFS | JSON, sans clé | CC BY 4.0, gratuit non commercial | **Retenu** : déjà utilisé, aucun décodage |
| NOAA GFS-Wave (NOMADS) | 0,16° Atlantique | GRIB2, découpage par zone | Domaine public | Plan de secours si l'appli devient commerciale. Décodage GRIB à écrire. Non essayé (hôte fermé dans cette session) |
| Copernicus Marine IBI | environ 3 km | fichiers, compte gratuit | « free, open » (texte non lu) | Trop fin et lourd pour cette vue |
| WW3 côtier Météo-France / Shom | 200 m à 1 km à la côte | NetCDF, environ 200 Mo par façade, 3 jours | Licence Ouverte 2.0 | Utile pour la taille au bord, pas pour voir arriver du large |
| MF-WAM sur data.gouv.fr | 0,025 à 0,5° | GRIB | Licence Ouverte 2.0 | Même modèle que par Open-Meteo, plus de travail |

## Constat à trancher : la houle seule en pleine tempête

Montalivet, 1er janvier 2027 (Open-Meteo, un modèle) :

| Heure | Mer totale | Houle seule | Mer du vent |
|---|---|---|---|
| 9 h | 4,4 m | 2,6 m | 3,5 m |
| 13 h | 5,5 m | **0,8 m** | 5,4 m |
| 19 h | 5,5 m | 5,3 m | 0,7 m |

À 13 h le modèle range presque toute la mer dans le « vent » : la carte (et, avec un seul modèle, le chiffre de l'appli, qui prend `swell_wave_height`) affiche 0,8 m alors que la mer est démontée. Trois choix : **garder la houle seule** (cohérent avec l'appli, fait dans la maquette) ; **colorer la mer totale** et garder le chiffre de l'appli au spot ; un bouton Houle / Mer totale. Les deux derniers ajoutent une variable au fichier (environ un tiers de plus).

## La maquette

- L'encart garde **tout** ce qu'il affiche : spot et heure, Modèles, Réglages, Où surfer, Carnet, Thème, Vent / Houle / Marée, poignée. **Seul change** : la vague dessinée devient la carte, et le bouton « 2D » devient **2D / 3D / Carte**.
- L'heure est celle de l'appli : on la change dans la courbe ou la semaine, la carte suit. La lecture avance l'heure partout.
- La houle avance vers le spot : des crêtes se déplacent dans le sens de la houle, plus vite et plus espacées quand la période est longue.
- Une ligne annonce le plus gros des 48 h à venir (« Pic 3,1 m sam. 09 h ») ; on la touche pour y aller. **Nouveau, proposé.**
- Couleurs : l'échelle de « Où surfer » (à la Surfline).

### Deux variantes (bouton sous le téléphone)

- **A, mer colorée** (recommandée) : la couleur remplit la mer, crêtes blanches. La taille se lit d'un coup d'œil.
- **B, crêtes colorées** : photo de la mer, seules les crêtes prennent la couleur. Plus calme, mais la taille se lit moins bien.

## Choix faits sans le propriétaire (à confirmer)

- Variante A et cadrage Près à l'ouverture.
- Houle du large seule : le clapot levé par le vent n'est pas dessiné.
- La ligne « Pic … » sous le nom du spot.
- La rangée Vent / Houle / Marée reste posée sur la carte ; elle en cache le bas. Agrandir l'encart avec la poignée redonne de la place.

## Limites de la maquette

- Trois spots (Montalivet, Hourtin, Hossegor), prévisions figées du 1er au 7 janvier 2027.
- Marée, coefficient, phrase de motivation, planches, températures : **inventés** pour remplir l'écran. Houle et vent : vrais.
- Les hauteurs viennent d'un seul modèle, pas du consensus de l'appli : la carte peut différer un peu du chiffre affiché. À régler avant de coder (reprendre le chiffre de l'appli au spot, comme ici en bas de l'encart).
- Vérifié dans un navigateur à 390 px, pas sur téléphone.

## Si « go »

1. Script qui fabrique le fichier, et tâche GitHub Actions (4 fois par jour), publié avec le site.
2. Vue dans l'appli (le même dessin sert au site).
3. Vérifier la fluidité et la batterie sur téléphone ; arrêter l'animation quand la vue n'est pas visible, et la figer si le téléphone demande moins d'animations.
