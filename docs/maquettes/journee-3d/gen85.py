# Les trois encarts remontent de 18 unités sur le sable (son accord) ; la marée prend cette hauteur pour respirer.
# Usage (après gen84) : python3 -I gen85.py page.html [...]
import sys
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    a = "width:240px;height:122px;margin-bottom:-10px}"
    assert h.count(a) == 1
    h = h.replace(a, "width:240px;height:137px;margin:3px 0 -10px}")
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
