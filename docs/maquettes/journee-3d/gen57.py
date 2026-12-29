# La marée sur le sable, présentée comme le bloc du vent : flèche, temps restant aussi gros que la houle.
# Usage (après gen56) : python3 -I gen57.py page.html [...]
import sys
CSS = """<style>
body.bB #bx{column-gap:8px}
body.bB #bx #gw>b,body.bB #bx #li .vh,body.bB #bx #li .vt,body.bB #bx .mr1 b{font-size:62px!important;font-weight:800}
body.bB #bx #gw>small,body.bB #bx #li small,body.bB #bx .mr1 small{font-size:27px!important;font-weight:700}
body.bB #bx #li>.gh{margin-left:30px!important}
body.bB #bx #ex .kw,body.bB #bx #ex .se{margin-left:30px}
body.bB #bx #li>.gh::before{left:-27px!important}
body.bB #bx #ex .mr{display:none}
body.bB #bx #ex .mr1,body.bB #bx #ex .mr2,body.bB #bx #ex .mr3{display:flex;grid-column:4;justify-self:center;margin:0 0 0 22px;line-height:1.15;font-size:23px;font-weight:700;white-space:nowrap}
body.bB #bx #ex .mr1{grid-row:1;flex-direction:row;align-self:baseline;align-items:baseline;position:relative;line-height:1}
body.bB #bx #ex .mr1::before{content:'·';position:absolute;left:-30px;top:50%;transform:translateY(-50%);font-size:56px;font-weight:800}
body.bB #bx #ex .mr2{grid-row:2;align-self:start;font-size:24px}
body.bB #bx #ex .mr3{grid-row:3;color:#8fdcfb}
.mr1 .fm{display:flex;flex-direction:column;align-items:center;align-self:center;margin-right:8px;color:#8fdcfb;font-size:26px;font-weight:800;line-height:1}
.mr1 .fm svg{width:42px;height:50px;fill:#8fdcfb;stroke:#0a141c;stroke-width:2.5;paint-order:stroke}
.mr1,.mr2,.mr3{display:none}
</style>"""
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    assert 'class="mr mr1"' not in h, f + ' : déjà fait'
    h = remplace(h, '<span class="mr"><span id="mrs"></span><b id="mrt"></b><span>coef. 78</span></span>',
        '<span class="mr mr1"><span class="fm"><svg viewBox="-17 -20 34 40"><path id="mrf" d="M0-18L14 2H5V18H-5V2H-14Z"/></svg></span><span id="mrt"></span></span><span class="mr mr2" id="mrp"></span><span class="mr mr3" id="mrs"></span>')
    h = remplace(h, "const n=Math.round((m[0]-q)*60),H1=Math.floor(n/60),M1=n%60;$('mrs').textContent=m[1]?'▲ Montante':'▼ Descendante';$('mrt').textContent='encore '+(H1?H1+' h '+String(M1).padStart(2,'0'):M1+' min');",
        "const n=Math.round((m[0]-q)*60),H1=Math.floor(n/60),M1=n%60;$('mrf').setAttribute('transform','rotate('+(m[1]?0:180)+')');$('mrt').innerHTML=H1?'<b>'+H1+'</b><small>h</small><b>'+String(M1).padStart(2,'0')+'</b>':'<b>'+M1+'</b><small>min</small>';$('mrp').textContent=(m[1]?'pleine mer à ':'basse mer à ')+m[2];$('mrs').textContent='coef. 78';")
    i = h.rindex('</body>')
    h = h[:i] + CSS + h[i:]
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
