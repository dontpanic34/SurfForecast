# Jauge de marée (son idée) : elle se remplit toujours de gauche à droite jusqu'à la prochaine marée, puis repart à gauche.
# Plus de pointe : un simple trait lumineux au bout. La flèche en diagonale dit si ça monte ou si ça descend (en bas à droite).
# Usage (après gen85) : python3 -I gen86.py page.html [...]
import sys
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    h = remplace(h, "monte=pro[1]===1,plein=monte?part:1-part;", "monte=pro[1]===1,plein=part;")
    h = remplace(h, "s=monte?1:-1,gauche=x-(s<0?12:3)>L0-x-(s>0?12:3),", "gauche=x>L0/2,")
    h = remplace(h, "const pointe=(s<0)===gauche?12:3,tx=", "const pointe=4,tx=")
    h = remplace(h, "sans toucher la pointe", "sans toucher le trait")
    a = h.index("""<path d="M'+(x+s*2).toFixed(1)+'"""); b = h.index("/>", a) + 2
    h = h[:a] + h[b:]
    h = remplace(h, """<path d="M'+x.toFixed(1)+' 2V30" stroke="#fff" stroke-width="4"/>""", """<g clip-path="url(#tuc)" stroke="#fff"><path d="M'+x.toFixed(1)+' 2V30" stroke-width="12" stroke-opacity=".28"/><path d="M'+x.toFixed(1)+' 2V30" stroke-width="4"/></g>""")
    h = remplace(h, "rotate('+(monte?45:225)+')", "rotate('+(monte?45:135)+')")
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
