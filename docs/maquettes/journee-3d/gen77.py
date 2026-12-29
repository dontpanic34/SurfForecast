# Vue du ciel : plus de point ni d'étiquette plantés dans la mer. Le nom du spot devient un titre,
# en haut à gauche de la 3D, devant l'heure ; il suit la ville affichée.
# Usage (après gen76) : python3 -I gen77.py page.html [...]
import sys
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    h = remplace(h, "$('hp').firstChild.textContent=(H0+i)+':00'", "$('hp').querySelector('b').textContent=(H0+i)+':00'")
    h = remplace(h, '<div id="hp"><b></b>', '<div id="hp"><em id="titre">Montalivet</em><b></b>')
    h = remplace(h, "FA=V.face;sel=-1;ui();vise();vents();ville(V,im);", "FA=V.face;$('titre').textContent=V.nom;sel=-1;ui();vise();vents();ville(V,im);")
    i = h.rindex('</body>')
    h = h[:i] + "<style>#lieu{display:none!important}#titre{font-style:normal;font-size:33px;font-weight:800;line-height:44px;margin:0 14px 0 4px;color:#fff;text-shadow:0 1px 5px #000,0 0 4px #0009;vertical-align:middle}#card #hp b{vertical-align:middle}#card #hp{white-space:nowrap}</style>" + h[i:]
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
