# Largeurs des trois encarts : vent 210, houle 390, marée 268 (au lieu de 256 / 356 / 256). Houle plus grosse, kJ plus petits.
# Calé sur ses valeurs extrêmes : vent 110 ONO, houle 4,5 m 21 s et 3,5 m 15 s, coef 129.
# Usage (après gen93) : python3 -I gen94.py page.html [...]
import sys
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    assert '/*larg94*/' not in h, f + ' : déjà fait'
    h = remplace(h, "(COEFS[JS]>99?' style=\"font-size:19px\"':'')", "(COEFS[JS]>99?' style=\"font-size:22px\"':'')")
    h = remplace(h, "width:240px;height:137px;margin:3px 0 -10px}", "width:256px;height:137px;margin:3px 0 -10px}")
    h = remplace(h, "#tri #t3q .cj{width:36px;", "#tri #t3q .cj{width:44px;")
    # trois chiffres de vent : un peu plus petits
    h = remplace(h, "quatreMarees(H0+i);{const v=", "quatreMarees(H0+i);{$('t3v').classList.toggle('cent',wv(i)>=99.5);const v=")
    i = h.index('#tri .deux .fl i{color:#d3c2ff}')
    h = h[:i] + """/*larg94*/body.bB #tri{grid-template-columns:210px 390px 268px}
#tri #t3v{padding-left:40px}#tri #t3v .fl{left:-32px}#tri #t3v.cent .gr>b{font-size:62px}
#tri #t3h>.gr{height:92px;line-height:92px;margin:4px 0 2px;position:relative;left:9px}#tri #t3h>.gr>b{font-size:78px;letter-spacing:-2px}
#tri #t3h>.gr .fl svg{width:36px;height:41px}#tri #t3h>.gr .fl i{font-size:20px}#tri #t3h>.gr .fl{margin-right:7px}
#tri #t3h>.so{font-size:23px;height:30px;line-height:30px}
#tri .duo .l1 b{font-size:52px}#tri .duo .l3{font-size:22px}
""" + h[i:]
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
