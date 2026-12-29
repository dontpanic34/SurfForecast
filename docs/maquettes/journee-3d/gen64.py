# Ligne sur le sable refaite (Chiffres B) : trois colonnes, chaque valeur principale centrée sous son titre.
# Vent : flèche à gauche, vitesse au centre, unité à droite, rafales juste dessous.
# Houle : hauteur et période centrées, kJ dessous ; toucher la houle montre la houle secondaire à la place des kJ.
# Marée : plus de coef ; les 4 heures en grand, flèches de la même forme que le vent et la houle, en blanc.
# Usage (après gen63) : python3 -I gen64.py page.html [...]
import sys
CSS = """<style>
#tri{display:none}
body.bB #bx{display:flex!important;flex-direction:column;justify-content:flex-end;align-items:stretch;padding:0 0 18px!important}
body.bB #bx #ex,body.bB #bx #li,body.bB #bx::before,body.bB #bx::after{display:none!important}
body.bB #tri{display:grid;grid-template-columns:256px 1fr 256px;color:#fff;font-weight:700}
#tri .co{position:relative;display:flex;flex-direction:column;align-items:center;min-width:0}
#tri .co+.co::before{content:'';position:absolute;left:0;top:6px;bottom:4px;width:2px;border-radius:1px;background:linear-gradient(#fff0,#ffffffb0 18%,#ffffffb0 82%,#fff0)}
#tri .ti{font-size:23px;line-height:26px;opacity:.92}
/* valeur au milieu, flèche et unité de part et d'autre : la valeur reste sur l'axe du titre */
#tri .gr{display:grid;grid-template-columns:1fr auto 1fr;align-items:baseline;width:100%;height:68px;line-height:68px;margin:4px 0 8px}
#tri .gr>b{font-size:64px;font-weight:800;letter-spacing:-1.5px}
#tri .gr>small{font-size:24px;justify-self:start;margin-left:7px}
#tri .fl{align-self:center;justify-self:end;margin-right:9px;display:flex;flex-direction:column;align-items:center;line-height:1}
#tri .fl svg{width:31px;height:35px;overflow:visible}
#tri .fl i{font-style:normal;font-size:22px;line-height:22px;font-weight:800;text-shadow:0 0 3px #000,0 1px 3px #000,0 0 10px #000}
#tri .ho b small{font-size:24px;font-weight:700;letter-spacing:0;margin-left:4px}
#tri .ho b small:first-of-type{margin-right:12px}
#tri .so{height:32px;line-height:32px;font-size:26px;display:flex;align-items:center;justify-content:center}
#tri .so b{font-weight:800;margin-left:7px}
#tri .so svg{width:22px;height:22px;margin-right:8px}
#tri .s2{color:#d3c2ff;display:none}
#tri.sec .s2{display:flex}#tri.sec .kjl{display:none}
#tri .ma{display:grid;grid-template-columns:22px 86px 94px;column-gap:7px;align-items:center;height:112px;grid-template-rows:56px 56px;font-variant-numeric:tabular-nums;text-align:center}
#tri .ma svg{width:22px;height:25px;overflow:visible}
#tri .ma em{font-style:normal;font-size:29px;opacity:.86}
#tri .ma em.pro{font-size:37px;font-weight:800;opacity:1;letter-spacing:-1px}
</style>"""
HTML = """<div id="tri"><div class="co" id="t3v"><span class="ti">Vent</span><div class="gr"><span class="fl"><svg viewBox="-17 -20 34 40"><g id="gfl3"><path id="t3f" d="M0-20L14 18 0 9-14 18Z" stroke="#0a141c" stroke-width="2.5" paint-order="stroke"/></g></svg><i id="t3d"></i></span><b id="t3n"></b><small id="t3u"></small></div><span class="so">rafales<b id="t3r"></b></span></div><div class="co ho" id="t3h"><span class="ti">Houle</span><div class="gr"><span class="fl"><svg viewBox="-17 -20 34 40"><path transform="rotate(115)" d="M0-20L14 18 0 9-14 18Z" fill="#fff" stroke="#0a141c" stroke-width="2.5" paint-order="stroke"/></svg></span><b><span class="vh"></span><small>m</small><span class="vt"></span><small>s</small></b><small></small></div><span class="so kjl"><span class="kj"></span>&nbsp;kJ</span><span class="so s2"><svg viewBox="-17 -20 34 40"><path id="t3s" d="M0-20L14 18 0 9-14 18Z" fill="#d3c2ff"/></svg><span id="t3s2"></span></span></div><div class="co" id="t3m"><span class="ti">Marée</span><div class="ma" id="t3q"></div></div></div>"""
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    assert 'id="tri"' not in h, f + ' : déjà fait'
    h = remplace(h, '<div id="bx"><div id="ex">', '<div id="bx">' + HTML + '<div id="ex">')
    # marées : mêmes 4 heures, dans la grille ; flèche de l'appli, tête en haut ou en bas
    a = h.index("for(const[id,u]of[['mrp',1],['mrs',0]])"); b = h.index("function chiffres(i){", a)
    h = h[:a] + """$('t3q').innerHTML=[1,0].map(u=>'<svg viewBox="-17 -20 34 40" role="img" aria-label="'+(u?'haute':'basse')+'"><path transform="rotate('+(u?0:180)+')" d="M0-20L14 18 0 9-14 18Z" fill="#fff" stroke="#0a141c" stroke-width="2.5" paint-order="stroke"/></svg>'+V.filter(m=>m[1]===u).map(m=>{const n=Math.round(m[0]*60)%1440;return'<em'+(m===pro?' class="pro"':'')+'>'+(m[2]||Math.floor(n/60)+':'+String(n%60).padStart(2,'0'))+'</em>';}).join('')).join('');};
""" + h[b:]
    # houle secondaire
    h = remplace(h, "$('f2').setAttribute('transform','rotate('+(d+180)+')');", "$('f2').setAttribute('transform','rotate('+(d+180)+')');$('t3s').setAttribute('transform','rotate('+(d+180)+')');$('t3s2').textContent=vg(a)+' m '+b+' s';")
    # vent
    h = remplace(h, "$('raf').innerHTML='<b>'+uv2(r)", "$('t3f').setAttribute('fill',f);$('t3d').style.color=f;$('t3d').textContent=ROSE[Math.round(from/22.5)%16];$('t3n').textContent=uv2(wv(i));$('t3u').textContent=UN[un][0];$('t3r').textContent=uv2(r);$('gfl3').setAttribute('transform','rotate('+flA+')');$('raf').innerHTML='<b>'+uv2(r)")
    h = remplace(h, "$('gfl').setAttribute('transform','rotate('+flA.toFixed(1)+')');", "for(const g of['gfl','gfl3'])$(g).setAttribute('transform','rotate('+flA.toFixed(1)+')');")
    # toucher : vent = unité (comme avant), houle = houle secondaire
    h = remplace(h, "const tape=e=>{", "const tape=e=>{if(document.body.classList.contains('bB')){if(dans('t3v',e)){un=(un+1)%3;try{localStorage.setItem('uniteVent',un)}catch(x){}sel=-1;ui();}else if(dans('t3h',e))$('tri').classList.toggle('sec');return;}")
    # « Placer » : les nouveaux blocs
    for x, y in (("'#ex .mr'", "'#t3m'"), ("'#gh'", "'#gh,#t3h'"), ("'#raf'", "'#raf,#t3v .so'"), ("'#gw .fv'", "'#gw .fv,#t3v .fl svg'"), ("'#gw .di'", "'#gw .di,#t3d'"), ("'#gw>b'", "'#gw>b,#t3n'"), ("'#gw>small'", "'#gw>small,#t3u'"), ("'#ex .kw'", "'#ex .kw,#tri .kjl'")):
        i = h.index("['houle2h','Houle secondaire"); j = h.index("['barre',", i); z = h[i:j]
        assert z.count(x + ']') == 1, x
        h = h[:i] + z.replace(x + ']', y + ']') + h[j:]
    i = h.rindex('</body>')
    h = h[:i] + CSS + h[i:]
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
