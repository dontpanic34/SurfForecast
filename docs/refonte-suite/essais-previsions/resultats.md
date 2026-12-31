# Essai réel des prévisions de houle (31 décembre 2026)

Open-Meteo, modèle MFWAM, 7 jours, heure par heure. « Mêmes prévisions » : écart de 0,1 m au plus en hauteur et 0,5 s en période de houle.
**Vent non comparé** (service injoignable). Modèle long terme non comparé. Mêmes prévisions ne veut pas dire même vague.
La liste des spots essayés n'est pas dans le dépôt : seuls les comptes sont donnés (sauf Vendée et Bretagne, spots déjà dans l'appli).

| Secteur | Spots | Prévisions différentes | Écart max en hauteur |
|---|---|---|---|
| Nord Médoc | 7 | 3 | 1,98 m |
| Hourtin-Carcans | 3 | 2 | 1,90 m |
| Lacanau | 4 | 1 | 0,00 m |
| Porge-Ferret | 7 | 4 | 1,28 m |
| La Salie | 3 | 2 | 0,12 m |
| Biscarrosse-Mimizan | 6 | 2 | 0,38 m |
| Contis-St-Girons | 4 | 3 | 0,76 m |
| Moliets-V.Boucau | 5 | 2 | 0,58 m |
| Seignosse | 5 | 2 | 0,76 m |
| Hossegor-Capbreton | 10 | 1 | 0,00 m |
| Labenne-Ondres | 2 | 1 | 0,00 m |
| Anglet | 12 | 3 | 0,82 m |
| Biarritz | 5 | 1 | 0,00 m |
| Bidart | 4 | 2 | 0,64 m |
| Guéthary | 3 | 1 | 0,00 m |
| St-Jean-de-Luz | 4 | 1 | 0,00 m |
| Hendaye | 2 | 1 | 0,00 m |
| Vendée | 5 | 5 | 0,90 m |
| Bretagne | 5 | 5 | 3,24 m |

Total : 96 spots, 42 prévisions différentes (34 cellules du modèle).

## Reprise sur les 108 spots placés (appli + `spots-liste.json`), houle seule
`comparer.py`. Vent toujours non comparé (quota Open-Meteo du jour). Landes : 30 spots, 12 prévisions différentes. Pays basque : 16 spots, 7 (plus Tarnos, Boucau, La Digue : 1). Gironde : 17 spots, 12. Total : 108 spots, 65 prévisions (56 cellules). Aucun spot retiré.

## Avec le calcul des fonds (SWAN, 6 m), `fonds.py`
Par secteur, même houle du large sur 99 jours, multipliée par le coefficient de chaque spot. « Pareils » : écart de 0,2 m au plus 9 heures sur 10 (entre parenthèses : 0,3 m). Vent non compris, calcul non validé par des mesures.
Landes : 30 spots → 14 (11). Pays basque : 19 → 11 (10).
Hossegor · Capbreton (12 → 7), moyenne en m : Culs Nus 2,34, La Nord 2,29 / La Gravière 2,16 / Hossegor 2,05 / La Centrale, La Sud, L'Estacade 0,9 / Le Prévent, Santocha 1,2 / Capbreton, La Piste 1,6 / Les Océanides 1,7.
