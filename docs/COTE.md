# Vues aériennes de la côte : un fichier « ville » par spot

Essai et génération faits le 29/12/2026 (date de la machine). **Rien n'est branché dans l'appli** : ni l'APK ni le site n'ont changé.

## Ce qui est couvert
179 spots sur 180, 70 Mo au total (environ 26 Mo compressés). Manque : Legzira (Maroc), dont le point dans la base est à plus de 4 km dans les terres.

| Pays | Spots | Poids | Moyenne |
|---|---|---|---|
| France | 41 / 41 | 38 Mo | 948 Ko |
| Espagne | 64 / 64 | 17 Mo | 276 Ko |
| Portugal | 47 / 47 | 11 Mo | 242 Ko |
| Maroc | 27 / 28 | 4 Mo | 155 Ko |

Les trois villes actuelles de l'appli font environ 2 Mo chacune. Version légère ici : photo réduite et plus compressée, 2 500 bâtiments au plus, arbres plus espacés (Lacanau : 1,4 Mo au lieu de 1,9 Mo).

## Sources et mentions obligatoires
| Pays | Photo | Relief | Bâtiments | Mention à afficher |
|---|---|---|---|---|
| France | IGN BD ORTHO (`data.geopf.fr`), 50 cm | IGN | IGN BD TOPO | « © IGN » (Licence Ouverte Etalab 2.0) |
| Espagne, Portugal, Maroc | Sentinel-2 (`sentinel-cogs…amazonaws.com`), 10 m | Copernicus GLO-30 (`copernicus-dem-30m.s3.amazonaws.com`), 30 m | aucun | « Contient des données Copernicus Sentinel modifiées » et « © DLR e.V. 2010-2014 et © Airbus Defence and Space GmbH 2014-2018, fourni par Copernicus (Union européenne et ESA) » |

**Qualité hors de France.** À 10 m par pixel, la plage, la mer, les dunes, les champs et la forme de la ville se reconnaissent vu d'en haut. Les maisons sont floues et, sans bâtiments, la ville est plate. Correct pour la vue « ciel » vue de loin, nettement moins beau que la France, insuffisant pour la vue « bord ».

## Hôtes à autoriser pour faire mieux (refusés par le proxy, non contournés)
- Espagne (orthophoto PNOA de l'IGN espagnol, licence annoncée CC BY 4.0, à vérifier) : `www.ign.es`, `tms-pnoa-ma.idee.es`
- Portugal (orthophotos de la DGT, licence à vérifier) : `ortos.dgterritorio.gov.pt`, `cartografia.dgterritorio.gov.pt`, `servicos.dgterritorio.gov.pt`
- Bâtiments hors de France (OpenStreetMap, licence ODbL) : `overpass-api.de`

## À vérifier avant de brancher
- **Coordonnées de la base à corriger** (le rivage a été pris à plus de 1,5 km du point) : Mirleft (5.3 km), Imi Ouaddar (4.1 km), Xagó (3.8 km), Bouznika (3.2 km), Montalvo (2.4 km), Consolação (2.3 km), Cala Mesquida (2.3 km), Dakhla (2.1 km), Los Lances (1.9 km), Killer Point (1.8 km), Famara (1.8 km), Furadouro (1.8 km), Puerto de la Cruz (1.8 km), Longeville (1.7 km), Sagres (1.7 km), Gijón (1.7 km), Banana Beach (1.6 km).
- **Estuaires, baies, presqu'îles** (eau derrière la plage) : Rodiles, Montalvo, Isla Canela, Cabo de Gata, Menorca Cavalleria, Las Canteras, El Médano, Puerto de la Cruz, Esposende, Póvoa de Varzim, Baleal, Cascais, Faro, Tavira, Dar Bouazza, Essaouira.
- **Côtes courbes** (109 spots) : la photo est redressée pour que le rivage soit droit (130 m de correction au plus), d'où de légères déformations, ou de l'eau sur les bords.
- Le cap du rivage est **mesuré sur l'image** et s'écarte parfois beaucoup de celui de la base (`info.json` donne les deux). Le soleil et la houle de la scène devront utiliser le cap mesuré.
- Contrôle visuel fait sur des planches d'environ 70 spots, pas sur les 179.

## Pour les télécharger à la demande (au lieu de les mettre dans l'APK)
1. Héberger les `.js` et un index (spot, fichier, cap mesuré, poids) à part : fichiers d'une « release » GitHub, dépôt de données séparé ou dossier de surflog.fr (ce dernier demande ton accord).
2. Dans l'appli : remplacer `seaTown()` par une lecture de l'index, télécharger à la première ouverture d'un spot, garder sur le téléphone (avec les favoris d'avance), afficher la mer et le sable seuls en attendant ou sans réseau.
3. Afficher la mention de la source sur la vue.

## Refaire les fichiers
Scripts dans `docs/maquettes/journee-3d/cote/`. Les fichiers produits ne sont pas dans le dépôt (trop lourds, et la machine de travail est effacée) : ils se refont en une dizaine de minutes.

```
pip install rasterio numpy pillow
python3 -I spots.py <SurfSpotsData.kt>          # écrit spots.json
python3 -I tout.py spots.json out/              # reprend où il s'est arrêté, 4 à la fois
python3 -I bilan.py                              # poids et doutes
python3 -I planche.py out planche.jpg lacanau somo   # contrôle visuel
```
