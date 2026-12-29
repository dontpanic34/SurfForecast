# Lueur de la flèche de marée : même vitesse, pause de 0,5 s au lieu de 1 s (sa demande).
# Usage (après gen87) : python3 -I gen88.py page.html [...]
import sys
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    h = remplace(h, "animation:lueur 3s linear infinite", "animation:lueur 2.55s linear infinite")
    h = remplace(h, "animation:pointe 3s ease-out infinite", "animation:pointe 2.55s ease-out infinite")
    h = remplace(h, "6%{opacity:1}38%{opacity:1}42%,100%{stroke-dashoffset:-100", "7%{opacity:1}44.7%{opacity:1}49.4%,100%{stroke-dashoffset:-100")
    h = remplace(h, "0%,30%{opacity:0}42%{opacity:1}68%,100%{opacity:0}", "0%,35.3%{opacity:0}49.4%{opacity:1}80%,100%{opacity:0}")
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
