# Carte de région : maquette interactive

Maquette seulement : aucun code dans l'appli. Une page HTML autonome, à essayer au doigt sur téléphone,
de la pointe de Grave à Hendaye en sept zones, pour choisir le zoom de départ et le dessin des spots
(A : pastilles ; B : trait avec la vague, repris de `RegionMapPage.kt` ; C : des deux côtés de la côte). Hauteurs et notes inventées.

## Fabriquer la page
Depuis ce dossier (Python avec Pillow, numpy, scipy, fonttools, brotli ; branche `claude/refonte` récupérée) :

    python3 spots.py                                # spots.json, lu dans SurfSpotsData.kt
    python3 tuiles.py /tmp/travail                  # photos IGN (quelques minutes), hors dépôt
    python3 construire.py /tmp/travail carte.out.html
    node verifier.js $PWD/carte.out.html /tmp/captures vues    # puis vuesB, vuesC, lent, gestes (dossier à créer)

## Règle de regroupement
Une pastille par ligne, rangées du nord au sud. Dès qu'il faudrait écarter une pastille de plus de 15 px de son
spot, les deux voisins les plus proches se réunissent. Calculée une fois pour tous les zooms, avec une petite
marge entre ouverture et fermeture (pas de clignotement). Les favoris et le meilleur spot ne se réunissent jamais.

## Placement du choix C
Calculé à l'écran pour la zone affichée. Chaque pastille peut se mettre n'importe où (mer ou terre), avec un trait de
longueur et d'angle libres jusqu'à son point. On essaie des places tous les 7 px de haut ; une pastille gênée (contact,
trait croisé ou posé sur une pastille) prend la place la moins gênée, et une gêne qui dure pèse de plus en plus lourd.
Au recalcul, chaque pastille préfère rester où elle était ; si sa place change beaucoup, elle réapparaît à la nouvelle
au lieu de glisser à travers les autres. Un groupe seulement si aucune solution n'est trouvée (écran 360 × 640 en Sud-Landes).
