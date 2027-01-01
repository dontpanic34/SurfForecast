# Carte de région : maquette interactive

Maquette seulement : aucun code dans l'appli. Une page HTML autonome, à essayer au doigt sur téléphone,
de la pointe de Grave à Hendaye en sept zones, pour choisir le zoom de départ et le dessin des spots
(A : pastilles ; B : trait avec la vague, repris de `RegionMapPage.kt` ; C : des deux côtés de la côte ; D : liste du nord au sud et trait de côte à droite). Hauteurs et notes inventées.

## Fabriquer la page
Depuis ce dossier (Python avec Pillow, numpy, scipy, fonttools, brotli ; branche `claude/refonte` récupérée) :

    python3 spots.py                                # spots.json, lu dans SurfSpotsData.kt
    python3 tuiles.py /tmp/travail                  # photos IGN (quelques minutes), hors dépôt
    python3 construire.py /tmp/travail carte.out.html
    node verifier.js $PWD/carte.out.html /tmp/captures vues    # puis vuesB, vuesC, lent, gestes (dossier à créer)
    node verifier_liste.js $PWD/carte.out.html /tmp/captures   # dessin D

## Règle de regroupement
Une pastille par ligne, rangées du nord au sud. Dès qu'il faudrait écarter une pastille de plus de 15 px de son
spot, les deux voisins les plus proches se réunissent. Calculée une fois pour tous les zooms, avec une petite
marge entre ouverture et fermeture (pas de clignotement). Les favoris et le meilleur spot ne se réunissent jamais.

## Placement du choix C
Calculé à l'écran. Chaque pastille peut se mettre n'importe où (mer ou terre), avec un trait de longueur et d'angle libres
jusqu'à son point. Jamais de groupe, jamais deux pastilles l'une sur l'autre. Les traits ne se croisent que si c'est le
seul moyen de nommer les spots. Au zoom d'une zone : ses spots, plus les favoris et le meilleur spot visibles. Plus large :
tous les spots visibles, 34 pastilles au plus ; les points restants prennent un nom en zoomant. Au recalcul, chaque
pastille préfère rester où elle était ; si sa place change beaucoup, elle réapparaît à la nouvelle.

## Dessin D
Liste continue du nord au sud (environ 3/4 de la largeur) avec un titre par zone ; à droite, la carte cadre le bout de côte
des spots affichés, avec les points de ces spots seulement. Losange : meilleur spot ; étoile : favori ; anneau : spot choisi. Toucher une ligne allume son point,
un second toucher ouvre la fiche ; toucher un point fait défiler la liste.
