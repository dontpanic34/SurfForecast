# Comparer les modèles, de J à J+7 (protocole en place depuis le 1er janvier 2027)

Demande du propriétaire : « une vraie étude entre les prévisions à J+1, J+2, J+3 et plus pour savoir quel est le modèle le plus intéressant, pour les vagues et pour le vent », avec un test automatique.

**La réponse du jour se lit ici** : [`bilan-modeles.md`, branche `data`](https://github.com/dontpanic34/surfforecast/blob/data/bilan-modeles.md). Dix lignes en tête, le détail dessous. Rien ne change dans l'appli ni dans les poids sans son accord.

## Premiers résultats (1er janvier 2027)
Vagues : 1er décembre 2025 au 31 décembre 2026 (trous de mesure en novembre et décembre 2026). Vent : pareil à partir de J+4, mais depuis août 2026 seulement de J+1 à J+3.

| Aquitaine | J+1 | J+2 | J+3 | J+4 | J+5 | J+6 | J+7 |
|---|---|---|---|---|---|---|---|
| Vagues | ECMWF | ECMWF | ECMWF | ECMWF | ECMWF | ECMWF | ECMWF |
| Vent | AROME HD, ARPEGE ou GFS | ARPEGE, GFS ou ECMWF | ARPEGE, GFS ou ECMWF | ECMWF ou GFS | ECMWF ou GFS | ECMWF | ECMWF ou GFS |

- **Vagues** : ECMWF se trompe de 0,20 m à J+1, 0,24 m à J+3, 0,31 m à J+5, 0,46 m à J+7. La moyenne actuelle de l'appli fait pareil jusqu'à J+3, 5 % mieux environ de J+4 à J+6.
- **Vent** : la moyenne actuelle de l'appli bat tous les modèles seuls, de J+1 (9 %) à J+7 (5 %).
- **Ailleurs, vagues** : MF-WAM en Bretagne jusqu'à J+6, ECMWF en Méditerranée, EWAM ou GWAM en Vendée-Charente à J+1. **Vent** : AROME HD à J+1 sur les autres côtes (à égalité avec AROME en Bretagne), ECMWF dès J+4.
- **Bon créneau en Aquitaine** : l'appli tombe juste environ 8 jours sur 10 jusqu'à J+3, 7 sur 10 à J+5 ; « comme la veille », 6 sur 10.
- **GEFS (vagues)** : battu partout en Aquitaine, n'ajoute rien au mélange. Seule sa hauteur a été jugée, pas l'usage de l'écart entre ses calculs comme indice de confiance.

**Conseil, en attente de son accord** :
- Vent : ne rien changer, à aucune échéance.
- Vagues, J+1 et J+2 : 60 % ECMWF, 20 % GFS, 20 % EWAM ferait 7 % d'erreur en moins ; J+3 et J+4, la même chose avec GWAM, 6 % ; J+5, 4 %. Cela ne fait qu'**1 cm** environ : pas pressé.
- Ces poids sont ceux de l'Aquitaine. Sur toutes les côtes, le meilleur mélange est différent : le bilan donne les deux.

**Quand conclure** : vagues, dès maintenant pour les cinq modèles d'Open-Meteo et GEFS. Vent de J+1 à J+3, tendance seulement : confirmer au printemps, puis en août 2027 (une année). WW3 côtier et IBI : vers la mi-février 2027. MARC : 45 jours après la fin de sa panne.

## Ce qui tourne (sur `main`)
| Tâche | Quand | Fait |
|---|---|---|
| `collect-forecasts.yml` | un relevé par quart de journée (présenté toutes les 2 h) | prévisions aux spots, aux bouées (8 jours) et aux stations de vent, mesures |
| `notes-modeles.yml` | un bilan par jour (présenté trois fois) | `relever.py`, `gefs_archive.py`, `noter.py`, puis le bilan et `data/notes/` |

- Passage manqué : les 12 derniers jours sont refaits à chaque fois, rien à faire.
- Collecte cassée : la tâche finit en rouge (GitHub prévient par mail) et la panne est écrite en tête du bilan.
- Modèle nouveau dans la collecte : noté dès qu'il est dans `buoy_models` (vagues) ou `station_models` (vent), sans toucher au calcul.
- Rattraper une période : lancer « Notes des modèles » à la main avec `debut` et `fin`.

## Règles
- Mêmes heures et mêmes lieux pour tous les modèles d'un tableau. Un modèle qui n'a pas toutes les heures a son tableau à part, sur les siennes.
- **Pas de gagnant sous 45 jours et 300 cas** : le bilan écrit « pas encore assez de recul ».
- Marge à 95 % par tirage de semaines entières ; « ou » entre deux modèles : impossible de les départager.
- Toujours à côté : la moyenne actuelle de l'appli et la persistance (« comme il y a N jours »).
- Vagues : hauteur, période, direction, jours surfables (0,8 à 2,5 m), grosse mer (3 m et plus). Vent : écart de vecteur (vitesse et direction), rafales, vent fort, offshore et onshore comme dans l'appli (135° et 45°).
- Mélange conseillé : choisi sur une quinzaine sur deux, noté sur les autres.
- Par côte : Aquitaine, Vendée-Charente, Bretagne, Manche, Méditerranée.

## D'où viennent les prévisions, et le piège
Deux pistes, jamais mélangées :
1. **Archive** (depuis le 1er décembre 2025) : Open-Meteo garde ce que chaque calcul annonçait N × 24 h avant ; la NOAA garde les fichiers de GEFS. Jamais d'analyse ni de prévisions recollées.
2. **Nos lectures** (depuis le 31 décembre 2026 aux bouées, le 1er janvier 2027 aux stations) : heure de lecture et heure visée gardées.

**Le piège** : l'archive compte depuis le départ du calcul, pas depuis sa parution. Comparée à nos lectures, sa case J+N était lisible 12 à 24 h de moins à l'avance, pour tous, **sauf MF-WAM, un jour plus tard**. Sans correction (`decalage_archive` dans `lieux.json`), MF-WAM gagne à tort. Le classement du 31 décembre (`MODELES.md`) a ce défaut. Le bilan recontrôle ce décalage dès qu'il a assez de lectures.

**Sans archive par échéance** : WW3 côtier, IBI, MARC (Ifremer, suite de Previmer ; en panne chez eux depuis le 25 décembre, donc pas encore lu). Seules nos lectures les jugeront. EWAM s'arrête à J+2, GWAM à J+6, AROME et AROME HD à J+1, MF-WAM à J+6 une fois corrigé. La case « J » de l'archive est en partie connue après coup : ne pas s'en servir pour décider.

## Le vent, vérifié le 1er janvier 2027
- Stations Météo-France : vent moyen sur 10 minutes, à 10 m, rafale sur 3 secondes, heures UTC, direction d'où il vient. Nos relevés sont identiques aux fichiers officiels (écart nul).
- Trous : environ un quart des heures manquaient (on ne relisait que 8 h en arrière). Réparé : la collecte relit depuis le dernier relevé, et le bilan prend le fichier officiel complet.
- Prévisions et mesures ne se recouvraient pas : prévisions prises aux spots, pas aux stations. Réparé (`vent_stations.py`, 23 stations, 5 modèles).
- Sans vent mesuré : Lacanau, Soorts-Hossegor, Camaret. Hors classement : Biarritz (aéroport, en hauteur), Vendays (dans les terres), Lanvéoc (rade), Sète (colline).
- Limite : une station à terre n'est pas la mer. L'écart entre modèles compte plus que l'erreur brute.

## Les vagues, vérifiées
- Candhis : le direct date la fin de la demi-heure mesurée, l'archive son début (30 minutes d'écart) ; le direct donne H1/3, l'archive Hm0, celle que les modèles calculent (facteur 1,065). Corrigé.
- L'archive officielle paraît un à deux mois après : novembre et décembre 2026 entreront tout seuls.
- Le direct de Candhis est resté bloqué au 29 décembre 14 h 30 pour la plupart des bouées (panne chez eux, vue le 1er janvier).

## Pourquoi 2 ou 3 relevés au lieu de 4
GitHub retarde ses tâches planifiées, parfois de plusieurs heures, et en saute. Sur 202 passages regardés, 2 passages planifiés ont échoué. La collecte est donc présentée toutes les 2 h et une garde n'en laisse passer qu'une par quart de journée. Effet à vérifier sur quelques jours (le bilan compte les relevés faits sur 28).

## Quota Open-Meteo
Environ 490 appels comptés par bilan et 140 par jour pour le vent aux stations, soit 630 sur 10 000 (estimation). Ils partent de GitHub, pas des téléphones. Garde-fou dans `sources.py` : 450 par minute, 4 500 par heure, arrêt net à 9 000. La NOAA, Candhis et Météo-France ne comptent pas.
