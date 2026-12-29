# Courbe de houle : vraie échelle régulière qui part de 0 (0, 1, 2, 3, 4 m ; plus haut les jours de grosse houle).
# Usage (après gen64) : python3 -I gen65.py page.html [...]
import sys
def remplace(h, a, b, n=1):
    assert h.count(a) == n, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    h = remplace(h, "YS=h=>Z(h<=2.5?888-34*h:h<=4?803-18*(h-2.5):Math.max(764,776-6*(h-4)))",
        "HM=Math.max(4.4,HO[mx]*1.04),GR=Array.from({length:Math.floor(HM)+1},(_,m)=>m).filter(m=>HM<=7||m%2===0),YS=h=>Z(877-109*h/HM)")
    h = remplace(h, "for(const m of[1,2,3,4])g.push(`<path d=\"M70", "for(const m of GR)g.push(`<path d=\"M70")
    h = remplace(h, "g.push(`<path d=\"M70 ${YS(m)}H860", "g.push(`<path d=\"M48 ${YS(m)}H860")
    a = h.index('for(const m of[1,2,3,4])g.push(`<text x="28"'); b = h.index("const xs=", a)
    h = h[:a] + """for(const m of GR)g.push(`<text x="26" y="${YS(m)+6}" fill="#c3d2db" font-size="18" font-weight="700" stroke="#10222d" stroke-width="5" paint-order="stroke">${m}</text>`);
 """ + h[b:]
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
