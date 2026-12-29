# Grosses vagues (avec lèvre) : une fois cassée, la vague baisse plus tôt et plus bas en venant vers le bord,
# pour laisser voir de l'eau et la vague de derrière au lieu d'un seul bloc de mousse.
# Toute la vague baisse ensemble : le pic ne passe jamais sous les épaules. Rien ne change sous 3 m environ.
# Même formule dans le dessin de la mer (GLSL) et dans la nappe d'écume (JavaScript).
# Usage (après gen77) : python3 -I gen78.py page.html [...]
import sys
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    h = remplace(h, "    fond=mix(.36,1.,smoothstep(.44,.76,p.y/Z0))*",
        "    float gros=smoothstep(4.,5.6,HB);\n    fond=mix(mix(.36,.17,gros),1.,smoothstep(.44+.04*gros,.76+.20*gros,p.y/Z0))*")
    h = remplace(h, "*mi(.36,1,st(.44,.76,z/Z0))*", "*mi(.36-.19*gr,1,st(.44+.04*gr,.76+.20*gr,z/Z0))*")
    h = remplace(h, "k0=Math.floor(phase(hx,0)),R=LR.length,vues=[];", "k0=Math.floor(phase(hx,0)),R=LR.length,vues=[],gr=st(4,5.6,HB);")
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
