# Courbe de houle : échelle à la manière de Yadusurf, relevée sur sa capture. La même tous les jours :
# régulière et large de 0 à 2,5 m, resserrée jusqu'à 4 m, très serrée au-delà. Un trait tous les 50 cm.
# Plus de « m » sur la courbe du jour ni sur celle de la semaine (les secondes restent, pour ne pas confondre).
# Usage (après gen65) : python3 -I gen66.py page.html [...]
import sys
def remplace(h, a, b, n=1):
    assert h.count(a) == n, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    a = h.index("HM=Math.max(4.4,HO[mx]*1.04)"); b = h.index(",YT=x=>", a)
    # espacements de Yadusurf par mètre : 330, puis 184 au-dessus de 2,5 m, puis 70 au-dessus de 4 m
    h = h[:a] + "ech1=h=>330*Math.min(h,2.5)+184*Math.max(0,Math.min(h,4)-2.5)+70*Math.max(0,Math.min(h,6)-4),YS=h=>Z(880-110*ech1(h)/1171)" + h[b:]
    a = h.index("for(const m of GR)g.push(`<path"); b = h.index("g.push(`<path d=\"${d}V", a)
    h = h[:a] + """for(const m of[0,.5,1,1.5,2,2.5,3,3.5,4])g.push(`<path d="M48 ${YS(m)}H882" stroke="#ffffff${m%1?'12':'26'}" stroke-width="1.5"/>`);
 """ + h[b:]
    h = remplace(h, "for(const m of GR)g.push(`<text", "for(const m of[0,1,2,3,4])g.push(`<text")
    h = remplace(h, "vg(HO[k])+' m',20)", "vg(HO[k]),20)")
    h = remplace(h, "vg(HO[i])+' m',26,", "vg(HO[i]),26,")
    h = remplace(h, "${JOURS[k][1]} m</text>", "${JOURS[k][1]}</text>")
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
