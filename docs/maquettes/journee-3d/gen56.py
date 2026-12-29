# Sur le sable : les kJ entre les deux houles ; à leur ancienne place, la marée (sens, temps restant, coef).
# Usage (après gen55) : python3 -I gen56.py page.html [...]
import sys
CSS = """<style>
body.bB #bx{column-gap:8px}
body.bB #bx #li>.gh{margin-left:26px!important}
body.bB #bx #ex .kw{grid-row:2;grid-column:2 / span 2;justify-self:center;margin-left:26px}
body.bB #bx #ex .kw::before{content:none}
body.bB #bx #ex .se{grid-row:3;margin-left:26px}
body.bB #bx #ex #raf{align-self:start}
.mr{display:none}
body.bB #bx #ex .mr{display:flex;flex-direction:column;align-items:center;grid-row:1 / span 3;grid-column:4;align-self:center;margin-left:14px;line-height:1.15;font-size:21px}
body.bB #bx #ex .mr b{font-size:26px;font-weight:800}
body.bB #bx #li>.gh::before{left:-24px!important}
</style>"""
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    assert 'class="mr"' not in h, f + ' : déjà fait'
    h = remplace(h, '<span id="raf"></span></div>', '<span id="raf"></span><span class="mr"><span id="mrs"></span><b id="mrt"></b><span>coef. 78</span></span></div>')
    h = remplace(h, "function chiffres(i){const [h,p]=essai||[HO[i],PE[i]];{",
        "function chiffres(i){const [h,p]=essai||[HO[i],PE[i]];{const q=H0+i,m=MAR.find(x=>x[0]>q);if(m){const n=Math.round((m[0]-q)*60),H1=Math.floor(n/60),M1=n%60;$('mrs').textContent=m[1]?'▲ Montante':'▼ Descendante';$('mrt').textContent='encore '+(H1?H1+' h '+String(M1).padStart(2,'0'):M1+' min');}}{")
    h = remplace(h, "['kj','Kilojoules','#ex .kw'],", "['kj','Kilojoules','#ex .kw'],['mareesable','Marée sur le sable','#ex .mr'],")
    i = h.rindex('</body>')
    h = h[:i] + CSS + h[i:]
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
