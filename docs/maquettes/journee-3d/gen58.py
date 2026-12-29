# La marée sur le sable : coef en gros, puis les deux prochaines marées.
# Usage (après gen57) : python3 -I gen58.py page.html [...]
import sys
CSS = """<style>
body.bB #bx #gw>b,body.bB #bx #li .vh,body.bB #bx #li .vt,body.bB #bx .mr1 b{font-size:68px!important}
body.bB #bx #ex .mr1 small{margin-right:8px}
body.bB #bx #ex .mr2,body.bB #bx #ex .mr3{font-size:27px;color:#fff;flex-direction:row;align-items:baseline;align-self:baseline}
body.bB #bx #ex .mr2 i,body.bB #bx #ex .mr3 i{font-style:normal;color:#8fdcfb;margin-right:8px}
</style>"""
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    assert 'const deuxMarees' not in h, f + ' : déjà fait'
    a = h.index('<span class="mr mr1">'); b = h.index('<span class="mr mr2"', a)
    h = h[:a] + '<span class="mr mr1"><small>coef</small><b>78</b></span>' + h[b:]
    a = h.index("{const q=H0+i,m=MAR.find("); b = h.index("{const v=Math.round(wv(i)", a)
    h = h[:a] + "deuxMarees(H0+i);" + h[b:]
    h = remplace(h, "function chiffres(i){", """const deuxMarees=q=>{const L=MAR.filter(m=>m[0]>q).slice(0,2);
 // au-delà des données de la maquette : la marée suivante, environ 6 h 12 plus tard
 while(L.length<2){const d=L[L.length-1]||MAR[MAR.length-1];L.push([d[0]+6.2,1-d[1],'']);}
 L.forEach((m,k)=>{const n=Math.round(m[0]*60)%1440;$(k?'mrs':'mrp').innerHTML='<i>'+(m[1]?'pleine':'basse')+'</i>'+(m[2]||Math.floor(n/60)+':'+String(n%60).padStart(2,'0'));});};
function chiffres(i){""")
    i = h.rindex('</body>')
    h = h[:i] + CSS + h[i:]
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
