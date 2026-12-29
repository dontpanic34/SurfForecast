# Provenance de la houle écrite sous sa flèche (ONO, SO…), comme pour le vent : houle seule, primaire et secondaire.
# Usage (après gen67) : python3 -I gen68.py page.html [...]
import sys
CSS = """<style>
#tri .duo .fl{margin-right:3px}
#tri .duo .gr{position:relative;left:4px}
#tri .duo .gr>b{font-size:46px}
#tri .duo .gr>small{font-size:20px;margin-left:3px}
#tri .duo .fl i{font-size:18px;line-height:19px}
#tri .deux .fl i{color:#d3c2ff}
</style>"""
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    assert 'class="dh"' not in h, f + ' : déjà fait'
    a = h.index('id="t3h"'); b = h.index('id="t3m"', a); z = h[a:b]
    assert z.count('</svg></span>') == 3
    p = z.split('</svg></span>')
    z = p[0] + '</svg><i class="dh"></i></span>' + p[1] + '</svg><i class="dh"></i></span>' + p[2] + '</svg><i id="d2d"></i></span>' + p[3]
    h = h[:a] + z + h[b:]
    x = "$('d2h').textContent=vg(a);"
    assert h.count(x) == 1
    h = h.replace(x, x + "$('d2d').textContent=nomDir(d);document.querySelectorAll('.dh').forEach(e=>e.textContent=nomDir(HD));")
    i = h.rindex('</body>')
    h = h[:i] + CSS + h[i:]
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
