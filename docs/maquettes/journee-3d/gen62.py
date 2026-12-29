# Les 4 marées sur le sable : flèche qui monte + ses 2 hautes, flèche qui descend + ses 2 basses ; la prochaine un peu plus grosse.
# Usage (après gen61) : python3 -I gen62.py page.html [...]
import sys
CSS = """<style>
body.bB #bx #ex .mr2,body.bB #bx #ex .mr3{font-size:27px;font-weight:700;align-items:baseline;align-self:baseline;line-height:32px;display:grid;grid-template-columns:22px 84px 94px;column-gap:8px;text-align:right;font-variant-numeric:tabular-nums}
#ex .mr2 svg,#ex .mr3 svg{height:26px;width:22px;margin:0;align-self:center}
#ex .mr2 em,#ex .mr3 em{font-style:normal;opacity:.85}
#ex .mr2 em.pro,#ex .mr3 em.pro{font-size:33px;font-weight:800;opacity:1;letter-spacing:-.5px}
</style>"""
JS = r"""const quatreMarees=q=>{const L=MAR.filter(m=>m[0]>=0).map(m=>[...m]);
 // au-delà des données de la maquette : la marée suivante, environ 6 h 12 plus tard
 while(L.length<4||L[L.length-1][0]<=q){const d=L[L.length-1];L.push([d[0]+6.2,1-d[1],'']);}
 const p=L.findIndex(m=>m[0]>q),V=L.slice(Math.max(0,p-3),Math.max(0,p-3)+4),pro=L[p];
 for(const[id,u]of[['mrp',1],['mrs',0]])$(id).innerHTML='<svg viewBox="-15 -18 30 36" role="img" aria-label="'+(u?'haute':'basse')+'"><path transform="rotate('+(u?0:180)+')" d="M0-18L14 1H5V18H-5V1H-14Z"/></svg>'+V.filter(m=>m[1]===u).map(m=>{const n=Math.round(m[0]*60)%1440;return'<em'+(m===pro?' class="pro"':'')+'>'+(m[2]||Math.floor(n/60)+':'+String(n%60).padStart(2,'0'))+'</em>';}).join('');};
"""
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    assert h.count('const deuxMarees=') == 1 and h.count('deuxMarees(H0+i)') == 1, f
    a = h.index('const deuxMarees='); b = h.index('function chiffres(i){', a)
    h = h[:a] + JS + h[b:]
    h = h.replace('deuxMarees(H0+i)', 'quatreMarees(H0+i)')
    i = h.rindex('</body>')
    h = h[:i] + CSS + h[i:]
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
