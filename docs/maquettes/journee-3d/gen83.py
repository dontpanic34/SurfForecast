# Encart marée (son idée) : une seule flèche en diagonale à gauche de la jauge, le coef à droite.
# Monte : en haut à droite. Descend : en bas à gauche, comme l'eau dans la jauge.
# Usage (après gen82) : python3 -I gen83.py page.html [...]
import sys
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    a = h.index(" const fl=u=>'<svg class=\"fl\""); b = h.index("\n", a)
    h = h[:a] + """ const fl='<span class="cj"><svg class="fl" viewBox="-20 -20 40 40" role="img" aria-label="'+(monte?'monte':'descend')+'"><path transform="rotate('+(monte?45:225)+')" d="M0-20L14 18 0 9-14 18Z" fill="#fff" stroke="#0a141c" stroke-width="2.5" paint-order="stroke"/></svg></span>';""" + h[b:]
    h = remplace(h, "'<div class=\"jl\">'+fl(0)+'", "'<div class=\"jl\">'+fl+'")
    h = remplace(h, "</svg>'+fl(1)+'</div>'", "</svg><b class=\"cj\"'+(COEFS[JS]>99?' style=\"font-size:19px\"':'')+' aria-label=\"coefficient '+COEFS[JS]+'\">'+COEFS[JS]+'</b></div>'")
    h = remplace(h, "#tri #t3q .fl{width:20px;height:24px}", "#tri #t3q .fl{width:26px;height:26px}#tri #t3q .cj{width:36px;display:flex;justify-content:center;font-size:24px;font-weight:800;letter-spacing:-.5px}")
    h = remplace(h, "#tri #t3q .jl{display:flex;align-items:center;gap:6px;", "#tri #t3q .jl{display:flex;align-items:center;gap:4px;")
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
