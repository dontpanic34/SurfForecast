# Flèche de marée (son idée) : une lueur part des deux bouts arrière, suit les bords et se rejoint à la pointe, puis pause.
# La flèche ne bouge pas. Rien ne s'anime si le téléphone réduit les animations.
# Usage (après gen86) : python3 -I gen87.py page.html [...]
import sys
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    assert 'class="lu"' not in h, f + ' : déjà fait'
    a = h.index("""<path transform="rotate('+(monte?45:135)+')\""""); b = h.index("/>", a) + 2
    p = h[a:b].replace(""" transform="rotate('+(monte?45:135)+')\"""", "")
    bords = '<path pathLength="100" d="M-14 18L0-20"/><path pathLength="100" d="M14 18L0-20"/>'
    h = h[:a] + """<radialGradient id="lug"><stop stop-color="#fff"/><stop offset=".35" stop-color="#5cd0ff" stop-opacity=".9"/><stop offset="1" stop-color="#5cd0ff" stop-opacity="0"/></radialGradient><g transform="rotate('+(monte?45:135)+')">""" + p + '<g class="lu"><g stroke-width="11" stroke-opacity=".4">' + bords + '</g><g stroke-width="5">' + bords + '</g></g><circle class="lp" cy="-19" r="15" fill="url(#lug)"/></g>' + h[b:]
    h = remplace(h, "#tri #t3q .fl{width:26px;height:26px}", """#tri #t3q .fl{width:29px;height:29px}
#t3q .lu{fill:none;stroke:#35b8ff;stroke-linecap:round}#t3q .lu path{stroke-dasharray:34 200;stroke-dashoffset:35;animation:lueur 3s linear infinite}#t3q .lp{opacity:0;animation:pointe 3s ease-out infinite}
@keyframes lueur{0%{stroke-dashoffset:35;opacity:0}6%{opacity:1}38%{opacity:1}42%,100%{stroke-dashoffset:-100;opacity:0}}
@keyframes pointe{0%,30%{opacity:0}42%{opacity:1}68%,100%{opacity:0}}
@media (prefers-reduced-motion:reduce){#t3q .lu,#t3q .lp{display:none}}""")
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
