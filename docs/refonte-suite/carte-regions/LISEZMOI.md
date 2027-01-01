# Carte de région : maquette interactive

Maquette seulement : aucun code dans l'appli. Une page HTML autonome, à essayer au doigt sur téléphone,
de la pointe de Grave à Hendaye en sept zones (elle s'ouvre sur E, le choix retenu ; A à D restent pour mémoire), pour choisir le zoom de départ et le dessin des spots
(A : pastilles ; B : trait avec la vague, repris de `RegionMapPage.kt` ; C : des deux côtés de la côte ; D : liste du nord au sud et trait de côte à droite ; E : points et feuille qu'on tire, idée d'une autre IA). Hauteurs et notes inventées.

## Fabriquer la page
Depuis ce dossier (Python avec Pillow, numpy, scipy, fonttools, brotli ; branche `claude/refonte` récupérée) :

    python3 spots.py                                # spots.json, lu dans SurfSpotsData.kt
    python3 tuiles.py /tmp/travail                  # photos IGN (quelques minutes), hors dépôt
    python3 construire.py /tmp/travail carte.out.html
    node verifier.js $PWD/carte.out.html /tmp/captures vues    # puis vuesB, vuesC, lent, gestes (dossier à créer)
    node verifier_liste.js $PWD/carte.out.html /tmp/captures   # dessin D
    node verifier_feuille.js $PWD/carte.out.html /tmp/captures  # dessin E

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

## Plein écran
Bouton en haut à droite : masque le bandeau des outils pour essayer la carte comme dans l'appli ; le même bouton le fait revenir.

## Dessin D
Liste continue du nord au sud (environ 3/4 de la largeur) avec un titre par zone ; à droite, la carte cadre le bout de côte
des spots affichés, avec les points de ces spots seulement. Losange : meilleur spot ; étoile : favori ; anneau : spot choisi. Toucher une ligne allume son point,
un second toucher ouvre la fiche ; toucher un point fait défiler la liste.

## Vent et noms
Flèche du vent comme dans l'appli (forme, sens vers lequel il souffle, couleurs de `windFeelColor`), calculée avec
l'orientation de chaque spot lue dans `SurfSpotsData.kt` ; vents inventés, sans rafales. Aucune parenthèse dans les noms.

## Mer unie (les raccords des photos IGN se voyaient au large)
Méthode reprenable telle quelle par l'appli avec des tuiles chargées en direct :
1. `mer.py` lit le trait de côte IGN (`BDTOPO_V3:limite_terre_mer`, WFS de data.geopf.fr) et calcule une fois pour toutes
   des contours du large à 60, 70… 260 m de la côte (`mer.json`, environ 1 Mo). Au bord des digues, la bande de photo est
   plus étroite ; une retouche locale de même principe au nord de la digue du Boucau.
2. La carte peint ces contours par-dessus les tuiles, avec une seule couleur (`#0e5263`) et une opacité qui monte d'un
   contour à l'autre (`peindreMer`). Moins de contours en vue large, tous en vue serrée.

L'écume, les digues et la plage restent en photo. Il reste la différence de teinte entre deux photos sur le sable et dans
l'écume (au nord du Boucau, à fort zoom). La côte espagnole, absente de la couche IGN, est fermée à la main.

Noms (dès le zoom 12) : collés à leur point, à droite ou à gauche ; un court trait seulement quand deux noms se
toucheraient. Aucun nom masqué. Toucher un spot cadre au zoom 13,3 ; le défilement cadre les cinq premiers spots affichés.

## Dessin E
Essai d'une proposition de Gemini apportée par le propriétaire. Sur la carte, des points colorés selon la note, sans nom ni
trait ; regroupés seulement à moins de 25 px (favoris et meilleur spot jamais). En bas, une feuille à trois hauteurs
(aperçu, moitié, plein écran) avec la liste de la zone, une ligne par spot (hauteur, vitesse et direction du vent, inventées) et les filtres Tous, Top (les cinq meilleurs) et Favoris, sur le secteur affiché, nommé au-dessus. Faire défiler la liste déplace la carte, en douceur, sur les spots affichés (cinq au moins). À partir du zoom 12 (un spot ou
un point touché, ou le défilement), plus de groupes : les noms seuls à côté des points, le spot choisi en avant.
Non repris : le « Deux côtés » limité aux favoris.
