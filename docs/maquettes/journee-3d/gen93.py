# Vent (sa disposition) : flèche plus grosse, à gauche et décollée ; chiffre sous le titre ; km/h sous le chiffre ; rafales tout en bas.
# Deux houles : kJ en deuxième ligne, direction en troisième, dans la même taille que « Haute » et « Basse ».
# Usage (après gen92) : python3 -I gen93.py page.html [...]
import re, sys
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    assert '/*vent93*/' not in h, f + ' : déjà fait'
    a = h.index('<div class="duo">'); b = h.index('<div class="co" id="t3m">', a); d = h[a:b]
    d, n = re.subn(r'(<div class="l2">.*?</span></div>)(<div class="l3">.*?&nbsp;kJ</div>)', r'\2\1', d); assert n == 2, n
    h = h[:a] + d + h[b:]
    i = h.index('#tri .deux .fl i{color:#d3c2ff}')
    h = h[:i] + """/*vent93*/#tri #t3v{height:166px;margin-bottom:-10px}
#tri #t3v .gr{display:block;position:relative;width:100%;height:106px;margin:0;left:0}
#tri #t3v .gr>b{position:absolute;left:0;right:0;top:5px;text-align:center;font-size:72px;line-height:66px;margin:0}
#tri #t3v .gr>small{position:absolute;left:0;width:100%;top:71px;text-align:center;font-size:24px;line-height:26px;margin:0}
#tri #t3v .fl{position:absolute;left:12px;top:10px;width:52px;margin:0;display:flex;flex-direction:column;align-items:center}
#tri #t3v .fl svg{width:42px;height:49px}#tri #t3v .fl i{font-size:21px;line-height:22px;margin:0}
#tri #t3v .so{height:30px;line-height:30px;margin-top:2px}
#tri.sec #t3h .duo{height:166px;margin-bottom:-10px}#tri .duo .l1{margin-top:6px}#tri .duo .l3{height:34px;margin-top:2px}#tri .duo .l2{height:22px;margin-top:11px;font-size:18px;font-weight:700}#tri .duo .l2 svg{width:17px;height:20px;margin-right:6px}
""" + h[i:]
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
