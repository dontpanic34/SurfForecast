# Vue Dune : hauteur d'oeil par spot (mètres). 14 m partout, sauf où une dune trop haute cache la mer.
# Quand l'oeil monte, le zoom s'ouvre d'autant (3 x 14 / hauteur) : l'horizon et le bord de l'eau restent à la même
# place à l'écran, avec le même sable libre pour les encarts. Montalivet, Soulac et Le Verdon : rien ne change.
# DECAL : déplacement le long de la côte (m, négatif = à droite face à la mer). Celui de Soulac vaut pour le relief
# de la maquette ; avec le relief refait (cote/out), mettre 0.
# Usage (après gen94) : python3 -I gen95.py page.html [...]
import sys
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
OEIL = dict(morgat=20.5, bidart=22.5, carcans=19, porspoder=15, contis=20, guethary=22.5, mimizan=20, le_cap_ferret=16,
            lacanau=17, le_porge=16.5, biscarrosse=20.5, le_gurp=21.5, messanges=25, hourtin=26, quiberon=28.5, capbreton=16.5)
DECAL = dict(soulac=-25, le_truc_vert=-20, seignosse=20, bidart=-25, porspoder=20, contis=-20, guethary=25, le_porge=15, quiberon=-25)
js = lambda d: '{' + ','.join('%s:%g' % (k, v) for k, v in d.items()) + '}'
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    assert 'OEIL=' not in h, f + ' : déjà fait'
    h = remplace(h, "DECAL={soulac:-25}", "DECAL=" + js(DECAL))
    h = remplace(h, "const VUES=[", "const OEIL=" + js(OEIL) + ";\nconst VUES=[")
    h = remplace(h, "['Dune',()=>[10,14,-90,.06,220,3]]", "['Dune',()=>{const o=OEIL[villeK];return[10,o||14,-90,.06,220,o?42/o:3];}]")
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
