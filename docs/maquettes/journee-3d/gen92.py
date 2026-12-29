# Deux houles : l'encart descend jusqu'au niveau de « Basse », taille et période plus grosses (sa demande).
# Usage (après gen91) : python3 -I gen92.py page.html [...]
import sys
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    h = remplace(h, "#tri.sec #t3h .duo{height:138px}", "#tri.sec #t3h .duo{height:156px}")
    h = remplace(h, "justify-content:center;height:46px;line-height:46px;white-space:nowrap}", "justify-content:center;height:58px;line-height:58px;margin-top:3px;white-space:nowrap}")
    h = remplace(h, "#tri .duo .l1 b{font-size:42px;font-weight:800;letter-spacing:-1px}#tri .duo .l1 small{font-size:20px;margin-left:2px}#tri .duo .l1 small+b{margin-left:8px}",
      "#tri .duo .l1 b{font-size:48px;font-weight:800;letter-spacing:-1.5px}#tri .duo .l1 small{font-size:19px;margin-left:2px}#tri .duo .l1 small+b{margin-left:6px}")
    h = remplace(h, "justify-content:center;height:31px;font-size:24px;font-weight:600", "justify-content:center;height:34px;font-size:26px;font-weight:600")
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
