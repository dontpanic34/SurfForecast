# Marées sur le sable : une flèche (monte / descend) à la place de « haute / basse », la prochaine en plus gros.
# Usage (après gen60) : python3 -I gen61.py page.html [...]
import sys
CSS = """<style>
body.bB #bx #ex .mr2,body.bB #bx #ex .mr3{align-items:center;line-height:1}
body.bB #bx #ex .mr2{font-size:38px;font-weight:800;align-self:center}
body.bB #bx #ex .mr3{font-size:26px;align-self:center}
#ex .mr2 svg,#ex .mr3 svg{height:.86em;width:.74em;margin-right:.28em;fill:#8fdcfb;stroke:#0a141c;stroke-width:2.5;paint-order:stroke;overflow:visible}
</style>"""
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    h = remplace(h, "'<i>'+(m[1]?'haute':'basse')+'</i>'+",
        "'<svg viewBox=\"-15 -18 30 36\" role=\"img\" aria-label=\"'+(m[1]?'haute':'basse')+'\"><path transform=\"rotate('+(m[1]?0:180)+')\" d=\"M0-18L14 1H5V18H-5V1H-14Z\"/></svg>'+")
    i = h.rindex('</body>')
    h = h[:i] + CSS + h[i:]
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
