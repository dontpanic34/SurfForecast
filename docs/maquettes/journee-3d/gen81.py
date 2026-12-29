# Encart marée (son dessin) : pleines mers en haut, jauge couchée au milieu, basses mers en bas.
# Flèche basse à gauche, flèche haute à droite. L'eau va vers la droite quand ça monte, vers la gauche quand ça descend.
# Un trait marque le niveau, avec une pointe dans le sens où ça va. Le temps restant est écrit dans la partie la plus large.
# Remplace la petite jauge de gen80. Usage (après gen80) : python3 -I gen81.py page.html [...]
import sys
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    assert 'class="jl' not in h, f + ' : déjà fait'
    a = h.index(" $('t3q').innerHTML=[1,0].map("); b = h.index("function chiffres(i){", a)
    h = h[:a] + r""" const av=[...MAR].reverse().find(m=>m[0]<=q),deb=av?av[0]:pro[0]-6.2,part=Math.max(0,Math.min(1,(q-deb)/(pro[0]-deb))),monte=pro[1]===1,plein=monte?part:1-part;
 const L0=160,x=Math.max(3,Math.min(L0-3,plein*L0)),s=monte?1:-1,gauche=x-(s<0?12:3)>L0-x-(s>0?12:3),min=Math.max(0,Math.round((pro[0]-q)*60)),reste=min<60?min+' min':Math.floor(min/60)+' h '+String(min%60).padStart(2,'0');
 // le texte est centré dans la partie la plus large, sans toucher la pointe
 const pointe=(s<0)===gauche?12:3,tx=gauche?(x-pointe)/2+3:(x+pointe+L0)/2-3;
 const heures=u=>'<div class="lh">'+V.filter(m=>m[1]===u).map(m=>{const n=Math.round(m[0]*60)%1440;return'<em'+(m===pro?' class="pro"':'')+'>'+(m[2]||Math.floor(n/60)+':'+String(n%60).padStart(2,'0'))+'</em>';}).join('')+'</div>';
 const fl=u=>'<svg class="fl" viewBox="-17 -20 34 40" role="img" aria-label="'+(u?'haute':'basse')+'"'+(u===pro[1]?'':' style="opacity:.6"')+'><path transform="rotate('+(u?0:180)+')" d="M0-20L14 18 0 9-14 18Z" fill="#fff" stroke="#0a141c" stroke-width="2.5" paint-order="stroke"/></svg>';
 $('t3q').innerHTML=heures(1)+'<div class="jl">'+fl(0)+'<svg class="tu" viewBox="0 0 160 32" role="img" aria-label="'+(monte?'monte':'descend')+', encore '+reste+'"><clipPath id="tuc"><rect width="160" height="32" rx="16"/></clipPath><g clip-path="url(#tuc)"><rect width="160" height="32" fill="#0a141c" fill-opacity=".72"/><rect width="'+x.toFixed(1)+'" height="32" fill="#1c86c9"/></g><rect x="1" y="1" width="158" height="30" rx="15" fill="none" stroke="#fff" stroke-width="2"/><path d="M'+x.toFixed(1)+' 2V30" stroke="#fff" stroke-width="4"/><path d="M'+(x+s*2).toFixed(1)+' 9l'+s*9+' 7l'+-s*9+' 7Z" fill="#fff"/><text x="'+tx.toFixed(1)+'" y="23.5" text-anchor="middle">'+reste+'</text></svg>'+fl(1)+'</div>'+heures(0);};
""" + h[b:]
    a = h.index("<style>#tri .ma{position:relative}"); b = h.index("</style>", a) + 8
    h = h[:a] + """<style>#tri #t3q{display:flex;flex-direction:column;justify-content:space-between;align-items:center;width:216px;height:112px}
#tri #t3q .lh{display:grid;grid-template-columns:1fr 1fr;width:196px;height:37px;align-items:center;justify-items:center;line-height:37px}
#tri #t3q .jl{display:flex;align-items:center;gap:6px;height:32px}#tri #t3q .tu{width:160px;height:32px}#tri #t3q .fl{width:20px;height:24px}
#tri #t3q .tu text{font-family:inherit;font-size:21px;font-weight:700;fill:#fff}</style>""" + h[b:]
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
