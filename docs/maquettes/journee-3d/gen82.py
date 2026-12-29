# Encart marée : « Haute » et « Basse » écrits devant les heures (son choix). Heures un peu plus petites pour tenir.
# Usage (après gen81) : python3 -I gen82.py page.html [...]
import sys
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    h = remplace(h, """'<div class="lh">'+V.filter(""", """'<div class="lh"><span class="mo">'+(u?'Haute':'Basse')+'</span>'+V.filter(""")
    h = remplace(h, "align-items:center;width:216px;height:112px}", "align-items:center;width:240px;height:112px}")
    h = remplace(h, "grid-template-columns:1fr 1fr;width:196px;", "grid-template-columns:62px 82px 92px;width:240px;")
    h = remplace(h, "#tri #t3q .jl{", "#tri #t3q .mo{font-size:19px;font-weight:700;justify-self:start;opacity:.95}#tri #t3q em{font-size:26px}#tri #t3q em.pro{font-size:32px}\n#tri #t3q .jl{")
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
