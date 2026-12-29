# Soulac, vues Dune et Bord : le point de vue passe 25 m plus au nord (à droite de l'écran). Au centre, l'oeil de la
# vue Dune (14 m) était enterré et une crête de 14,8 m se dressait devant ; à 25 m, la crête passe sous le regard.
# C'est le plus petit pas (de 5 en 5 m, des deux côtés) qui dégage la mer sur toute la largeur.
# Le décalage suit le zoom : la vue du ciel ne bouge pas. Montalivet et Le Verdon : décalage nul, rien ne change.
# Usage (après gen88) : python3 -I gen89.py page.html [...]
import sys
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    assert 'DECAL=' not in h, (f, 'gen89 déjà appliqué')
    # décalage le long de la côte, en mètres, par ville (négatif = nord) ; dec : part déjà appliquée à cx
    h = remplace(h, "let nomV=-1,cx=+Q.get('x')||0,vx=0;", "const DECAL={soulac:-25};let nomV=-1,cx=+Q.get('x')||0,vx=0,dec=0;")
    h = remplace(h, "upload(tex,im);cx=vx=0;", "upload(tex,im);cx=vx=dec=0;")
    # le glissement garde 550 m de chaque côté du point de vue
    h = remplace(h, "cx=Math.max(-LIM,Math.min(LIM,cx+dx*large()));", "cx=Math.max(dec-LIM,Math.min(dec+LIM,cx+dx*large()));")
    h = remplace(h, "(b[j]-v)*(j===0||j===2?e:k));\n if(vx)", "(b[j]-v)*(j===0||j===2?e:k));\n {const d=(DECAL[villeK]||0)*(i?1:e);cx+=d-dec;dec=d;}\n if(vx)")
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
