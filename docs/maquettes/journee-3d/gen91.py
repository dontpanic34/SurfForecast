# Houle primaire et secondaire (sa disposition) : 1. taille et période collées ; 2. flèche, direction et degrés ; 3. kJ.
# gen89 (Soulac) et gen90 (eau) sont réservés aux agents ; ce script ne dépend pas d'eux.
# Usage (après gen88) : python3 -I gen91.py page.html [...]
import re, sys
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
FL = '<svg viewBox="-17 -20 34 40"><path %sd="M0-20L14 18 0 9-14 18Z" fill="%s" stroke="#0a141c" stroke-width="2.5" paint-order="stroke"/></svg>'
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    assert 'class="l1"' not in h, f + ' : déjà fait'
    a = h.index('<div class="duo">'); fin = '<span id="d2k"></span>&nbsp;kJ</span></div></div>'; b = h.index(fin, a) + len(fin)
    h = h[:a] + ('<div class="duo"><div><span class="ti">Primaire</span><div class="l1"><b class="vh"></b><small>m</small><b class="vt"></b><small>s</small></div>'
      '<div class="l2">' + FL % ('transform="rotate(115)" ', '#fff') + '<span class="dh"></span>&nbsp;<span id="d1g"></span></div><div class="l3"><span class="kj"></span>&nbsp;kJ</div></div>'
      '<div class="deux"><span class="ti">Secondaire</span><div class="l1"><b id="d2h"></b><small>m</small><b id="d2p"></b><small>s</small></div>'
      '<div class="l2">' + FL % ('id="d2f" ', '#d3c2ff') + '<span id="d2d"></span>&nbsp;<span id="d2g"></span></div><div class="l3"><span id="d2k"></span>&nbsp;kJ</div></div></div>') + h[b:]
    h = remplace(h, "$('d2d').textContent=nomDir(d);", "$('d2d').textContent=nomDir(d);$('d2g').textContent=Math.round(d)+'°';$('d1g').textContent=Math.round(HD)+'°';")
    i = h.index('#tri .deux .fl i{color:#d3c2ff}')
    h = h[:i] + """#tri .duo .l1{display:flex;align-items:baseline;justify-content:center;height:46px;line-height:46px;white-space:nowrap}
#tri .duo .l1 b{font-size:42px;font-weight:800;letter-spacing:-1px}#tri .duo .l1 small{font-size:20px;margin-left:2px}#tri .duo .l1 small+b{margin-left:8px}
#tri .duo .l2,#tri .duo .l3{display:flex;align-items:center;justify-content:center;height:31px;font-size:24px;font-weight:600;white-space:nowrap}
#tri .duo .l2 svg{width:21px;height:25px;margin-right:7px;overflow:visible}
""" + h[i:]
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
