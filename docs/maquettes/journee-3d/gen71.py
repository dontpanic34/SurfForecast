# Courbe de houle plus haute (+32 %) : le vent remonte dans la bande vide du haut de la carte, la 3D garde sa taille.
# La pastille « Modèles », qui occupait cette bande, passe dans la 3D, en haut à gauche sous « Meilleur ». Traits d'échelle presque effacés,
# et seulement les deux chiffres qui encadrent la houle de l'heure regardée.
# Usage (après gen70) : python3 -I gen71.py page.html [...]
import sys
def remplace(h, a, b, n=1):
    assert h.count(a) == n, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    # le vent remonte de 43 et la zone de la houle (752 à 888) s'étire d'autant
    h = remplace(h, "BT=Z0(588)", "BT=Z0(545)")
    h = remplace(h, "E2=Math.round(EC+D),Z=y=>y>=668?Z0(y)+D:Z0(y);", "E2=Math.round(EC+D+43),Z=y=>(y>=668?Z0(y)+D:Z0(y))+43*Math.max(0,Math.min(1,(y-752)/136));")
    a = h.index("for(const m of[0,.5,1,1.5,2,2.5,3,3.5,4])g.push(`<path"); b = h.index("g.push(`<path d=\"${d}V", a)
    h = h[:a] + """const bas=Math.floor(HO[i]+1e-6),cadre=[bas,bas+1];
 for(const m of[0,1,2,3,4,5,6])if(m<5||HO[mx]>4.6)g.push(`<path d="M${cadre.includes(m)?48:14} ${YS(m)}H882" stroke="#ffffff${cadre.includes(m)?'2e':'0d'}" stroke-width="1.5"/>`);
 """ + h[b:]
    # deux chiffres, sauf au-delà de 4 m où l'échelle est trop serrée : un seul
    h = remplace(h, "for(const m of[0,1,2,3,4])g.push(`<text", "for(const m of cadre)if(m===bas||YS(bas)-YS(m)>=20)g.push(`<text")
    h = remplace(h, 'fill="#c3d2db" font-size="18"', 'fill="#e6eef2" font-size="22"')
    h = remplace(h, '<text x="26" y="${YS(m)+6}"', '<text x="26" y="${YS(m)+8}"')
    i = h.rindex('</body>')
    h = h[:i] + '<style>#card #pas{left:22px!important;right:auto!important;top:116px!important}</style>' + h[i:]
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
