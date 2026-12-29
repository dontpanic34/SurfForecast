# Vue Bord (avec lèvre) : l'oeil est si bas que la première mousse cachait toute l'eau derrière.
# Une fois cassée, la vague baisse plus tôt et plus bas quand on descend vers Bord (BD : 0 en Dune, 1 en Bord), quelle que soit la houle.
# Même formule en GLSL et en JavaScript. Usage (après gen96) : python3 -I gen97.py page.html [...]
import sys
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    assert 'uniform float BD;' not in h, f + ' : déjà fait'
    h = remplace(h, "uniform float DR;\n", "uniform float DR;\nuniform float BD;\n")
    h = remplace(h, "gl.uniform1f(U('DR'),window.__levre?1:0);", "gl.uniform1f(U('DR'),window.__levre?1:0);gl.uniform1f(U('BD'),Math.min(1,Math.max(0,zc-1)));")
    h = remplace(h, "1.-smoothstep(8.,11.,T));\n    fond=mix(mix(.36,.17,gros),1.,", "1.-smoothstep(8.,11.,T)),creux=mix(mix(.36,.17,gros),.09,BD);gros=max(gros,BD);\n    fond=mix(creux,1.,")
    h = remplace(h, "*mi(.36-.19*gr,1,st(", "*mi(cr,1,st(")
    h = remplace(h, "gr=Math.max(st(4,5.6,HB),1-st(8,11,T)),", "bd=Math.min(1,Math.max(0,o.bd)),g0=Math.max(st(4,5.6,HB),1-st(8,11,T)),cr=(.36-.19*g0)*(1-bd)+.09*bd,gr=Math.max(g0,bd),")
    h = remplace(h, "nappe(reg,clean,at2,{t,", "nappe(reg,clean,at2,{bd:zc-1,t,")
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
