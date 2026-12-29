# Chiffres B sur le sable, dans l'ordre du propriétaire : vent (rafales dessous), houle et période (secondaire dessous), kJ.
# Usage (après gen54) : python3 -I gen55.py page.html [...]
import sys
CSS = """<style>
body.bB #bx{grid-template-columns:auto auto auto auto;column-gap:14px;row-gap:2px}
body.bB #bx #li>.gw{grid-row:1;grid-column:1}
body.bB #bx #li>.gh{grid-row:1;grid-column:2;margin-left:44px!important}
body.bB #bx #li>.gp{grid-row:1;grid-column:3}
body.bB #bx #ex .kw{grid-row:1;grid-column:4;align-self:baseline;margin-left:44px}
body.bB #bx #ex #raf{grid-row:2;grid-column:1;justify-self:center}
body.bB #bx #ex .se{grid-row:2;grid-column:2 / span 2;justify-self:center;margin-left:44px}
body.bB #bx #li>.gw::before{content:none}
body.bB #bx #li>.gp::before{content:none}
body.bB #bx #li>.gh::before,body.bB #bx #ex .kw::before{content:'·';font-size:56px;font-weight:800;margin-right:0;position:absolute;left:-34px;top:0;line-height:80px}
body.bB #bx #ex .kw{position:relative}
body.bB #bx #ex .kw::before{top:50%;left:-40px;transform:translateY(-50%)}
</style>"""
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    assert 'S.v<2' not in h, f + ' : déjà fait'
    # les anciens déplacements de ces chiffres n'ont plus de sens dans la nouvelle ligne ; le reste des réglages est gardé
    h = remplace(h, "if(s&&s.el&&s.h)S=s;}catch(e){}",
        "if(s&&s.el&&s.h)S=s;}catch(e){}\nif(!(S.v>=2)){for(const k of['houle1','periode1','houle2f','houle2h','houle2p','kj','rafales','ventf','ventd','ventv','ventu'])delete S.el[k];S.v=2;try{localStorage.setItem('placer',JSON.stringify(S))}catch(e){}}")
    h = remplace(h, "const vide=()=>({v:1,", "const vide=()=>({v:2,")
    i = h.rindex('</body>')
    h = h[:i] + CSS + h[i:]
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
