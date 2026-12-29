# Rafales (sa demande) : chiffre centré sous celui du vent, mot plus petit, chiffre plus gros, unité en petit derrière. gen95 est réservé à l'agent des points de vue.
# Usage (après gen94) : python3 -I gen96.py page.html [...]
import sys
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    assert 'id="t3ru"' not in h, f + ' : déjà fait'
    h = remplace(h, 'rafales<b id="t3r"></b>', '<span>rafales</span><b id="t3r"></b><small id="t3ru"></small>')
    h = remplace(h, "$('t3u').textContent=", "$('t3ru').textContent=$('t3u').textContent=")
    i = h.index('#tri .deux .fl i{color:#d3c2ff}')
    h = h[:i] + """#tri #t3v .so{display:grid;grid-template-columns:minmax(0,1fr) auto minmax(0,1fr);width:100%;align-items:baseline;font-size:17px;height:34px;line-height:34px;margin-top:-1px;white-space:nowrap}
#tri #t3v .so b{font-size:32px;letter-spacing:-.5px;margin:0 3px 0 6px}#tri #t3v .so small{font-size:15px}#tri #t3v .so span{justify-self:end}
""" + h[i:]
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
