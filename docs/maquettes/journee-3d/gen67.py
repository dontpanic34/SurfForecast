# Toucher l'encart Houle le coupe en deux : primaire à gauche, secondaire à droite, même présentation.
# Retoucher revient à la houle seule. Remplace l'échange kJ / houle secondaire de gen64.
# Usage (après gen66) : python3 -I gen67.py page.html [...]
import sys
CSS = """<style>
#tri .duo{display:none;grid-template-columns:1fr 1fr;width:100%;height:112px;position:relative}
#tri.sec .duo{display:grid}
#tri.sec #t3h>.ti,#tri.sec #t3h>.gr,#tri.sec #t3h>.so{display:none!important}
#tri.sec #t3h .duo{height:138px}
#tri .duo::before{content:'';position:absolute;left:50%;top:32px;bottom:8px;width:1.5px;background:#ffffff66}
#tri .duo>div{display:flex;flex-direction:column;align-items:center;min-width:0}
#tri .duo .gr{height:62px;line-height:62px;margin:7px 0 3px;grid-template-columns:1fr auto 1fr}
#tri .duo .gr>b{font-size:50px;letter-spacing:-1px}
#tri .duo .gr>small{font-size:22px;margin-left:4px}
#tri .duo .fl{margin-right:7px}
#tri .duo .fl svg{width:25px;height:29px}
#tri .duo .so{font-size:23px;white-space:nowrap}
#tri .duo .deux{color:#d3c2ff}
</style>"""
def fleche(attr, couleur):
    return '<span class="fl"><svg viewBox="-17 -20 34 40"><path %s d="M0-20L14 18 0 9-14 18Z" fill="%s" stroke="#0a141c" stroke-width="2.5" paint-order="stroke"/></svg></span>' % (attr, couleur)
DUO = ('<div class="duo"><div><span class="ti">Primaire</span><div class="gr">' + fleche('transform="rotate(115)"', '#fff')
  + '<b class="vh"></b><small>m</small></div><span class="so"><span class="vt"></span>&nbsp;s&ensp;<span class="kj"></span>&nbsp;kJ</span></div>'
  + '<div class="deux"><span class="ti">Secondaire</span><div class="gr">' + fleche('id="d2f"', '#d3c2ff')
  + '<b id="d2h"></b><small>m</small></div><span class="so"><span id="d2p"></span>&nbsp;s&ensp;<span id="d2k"></span>&nbsp;kJ</span></div></div>')
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    assert 'class="duo"' not in h, f + ' : déjà fait'
    a = h.index('<span class="so s2">'); b = h.index('</div><div class="co" id="t3m">', a)
    h = h[:a] + DUO + h[b:]
    # kJ de la secondaire : même formule que la primaire
    a = h.index("$('t3s').setAttribute("); fin = "$('t3s2').textContent=vg(a)+' m '+b+' s';"; b = h.index(fin, a) + len(fin)
    h = h[:a] + "$('d2f').setAttribute('transform','rotate('+(d+180)+')');$('d2h').textContent=vg(a);$('d2p').textContent=b;$('d2k').textContent=Math.round(1192*a*a*b*b/676);" + h[b:]
    i = h.rindex('</body>')
    h = h[:i] + CSS + h[i:]
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
