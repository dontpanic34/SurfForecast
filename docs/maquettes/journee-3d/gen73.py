# À gauche de la courbe de houle : le plus haut et le plus bas de la journée, chacun à son niveau.
# Le plus haut s'écrit au-dessus de son niveau, le plus bas en dessous : ils ne touchent jamais la courbe ni l'autre chiffre.
# L'échelle ne dépend pas du jour (1 m toujours en bas, 5 m toujours en haut) ; cinq petits repères au bord, un par mètre.
# Usage (après gen72) : python3 -I gen73.py page.html [...]
import sys
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    def coupe(debut, neuf):
        global h
        assert h.count(debut) == 1, (h.count(debut), debut)
        a = h.index(debut); b = h.index("\n", a)
        h = h[:a] + neuf + h[b + 1:]
    coupe(" const bas=Math.floor(HO[i]+1e-6),cadre=[bas,bas+1];", "")
    coupe(" for(const m of cadre)if(m===bas||YS(bas)-YS(m)>=20)g.push(`<path", " for(const m of[1,2,3,4,5])g.push(`<path d=\"M15 ${YS(m)}H23\" stroke=\"#ffffff66\" stroke-width=\"2.5\"/>`);\n")
    coupe(" for(const k of[mx])if(", "")
    coupe(" for(const m of cadre)if(m===bas||YS(bas)-YS(m)>=20)g.push(`<text", """ {const vus=CASES.map((_,q)=>HO[milieu(q)]),hm=Math.max(...vus),bm=Math.min(...vus),yi=YS(HO[i]),yl=yi<Z(800)?yi+36:yi-17;
 for(const[v,y]of[[hm,YS(hm)-11],[bm,YS(bm)+29]])if(x>110||Math.abs(y-yl)>26)g.push(`<text x="30" y="${y}" fill="#e6eef2" font-size="23" font-weight="700">${vg(v)}</text>`);}
""")
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
