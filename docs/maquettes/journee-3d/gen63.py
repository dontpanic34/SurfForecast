# Ligne marée retirée de la carte des courbes (pastille coef, courbe, heures, réglage de hauteur) : tout est sur le sable.
# La hauteur gagnée va à la vue 3D.
# Usage (après gen62) : python3 -I gen63.py page.html [...]
import sys
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
def enleve(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    i = h.index(a); j = h.index(b, i)
    return h[:i] + h[j:]
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    # pastille « Coef. 78 »
    h = enleve(h, "g.push('<g data-p=\"coef\">');", "$('hsol').textContent=$('sol').textContent;")
    # courbe et heures
    h = enleve(h, "g.push('<g data-p=\"maree\">');const P=", "g.push('<g data-p=\"vent\">');")
    # point de l'heure choisie et point « maintenant » sur la courbe
    h = enleve(h, "<g data-p=\"maree\"><circle cx=\"${x}\"", "<g data-p=\"houle\">`);T(xs,")
    h = enleve(h, "g.push('<g data-p=\"maree\">');if(!JS)", "g.push('<g class=\"met\" data-p=\"icones\">');")
    # zone de réglage de la hauteur
    h = enleve(h, "g.push(`<rect id=\"zm\"", "$('g').innerHTML=`<g transform=")
    h = remplace(h, "BT=Z0(572+96*TM)", "BT=Z0(__HT__)".replace('__HT__', '588'))
    h = remplace(h, "['h_maree','HAUTEUR marée',.05,.6,1.3,1],", "")
    h = remplace(h, "['coef','Coefficient','#g [data-p=coef]'],['maree','Courbe de marée','#g [data-p=maree]',1],", "")
    # vue du ciel : l'image de la mer descend avec le bas de la scène, 50 plus bas qu'avant (sinon bande noire)
    h = remplace(h, "(-178-(EC||0))", "(-128-(EC||0))")
    assert 'data-p="maree"' not in h and 'data-p="coef"' not in h
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
