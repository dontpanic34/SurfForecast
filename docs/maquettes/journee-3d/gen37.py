# Retours sur la 1.0.1020 : plus de blocs « Houle / Période / Vent » : une écriture continue, simple à lire, sur le sable, à ras du bas,
# sans le « N » (trois typographies : ?bas=A, B ou C, bouton « Chiffres »). Engrenage de la carte Motivation supprimé, la pastille
# Modèles prend sa place. Plus aucune ligne verticale dans la carte marée / vent / houle.
import re
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a[:80],s.count(a)); s=s.replace(a,b)
i=s.index('<div id="dos">');j=s.index('<div id="det" hidden></div></div>',i)+len('<div id="det" hidden></div></div>')
fl='<svg class="f2" viewBox="-17 -17 34 34"><g id="f2"><path d="M0-16L11 14 0 7-11 14Z" fill="#c9b3ff"/></g></svg>'
s=s[:i]+f'<div id="bx"><div id="ex"><span class="se">{fl}<i id="h2"></i> m <i id="p2"></i> s</span><span class="kw"><i class="kj"></i> kJ</span><span id="raf"></span></div><div id="li"><div class="gh" id="gh"><svg class="fh" viewBox="-17 -17 34 34"><g transform="rotate(115)"><path d="M0-16L11 14 0 7-11 14Z" fill="#fff"/></g></svg><b><i class="vh"></i><small>m</small></b></div><div class="gp"><b><i class="vt"></i><small>s</small></b></div><div class="gw" id="gw"></div></div><div id="det" hidden></div></div>'+s[j:]
a=s.index("$('gw').innerHTML=`");b=s.index("`;",a)+2
idx=re.search(r'<p class="di">\$\{(.*?)\}</p>',s[a:b]).group(1)
s=s[:a]+"""$('gw').innerHTML=`<svg class="fv" viewBox="-19 -23 38 46"><g id="gfl" transform="rotate(${flA})"><path d="M0-20L14 18 0 9-14 18Z" fill="${f}" stroke="#0a141c" stroke-width="2.5" paint-order="stroke"/></g></svg><b>${uv2(wv(i))}</b><small>${UN[un][0]}</small><i class="di">${"""+idx+"""}</i>`;$('raf').textContent='raf. '+uv2(r);"""+s[b:]
rep("if(dans('gh',e))return;","if(dans('gh',e)||dans('ex',e))return;")
rep("else if(dans('gh',e))$('det').hidden=false;","else if(dans('gh',e)||dans('ex',e))$('det').hidden=false;")
# L'engrenage de la carte Motivation disparaît ; la pastille Modèles passe à sa place, au bout de la ligne météo.
rep('<div id="pas"><i></i>Modèles</div>','')
a=s.index('<span id="mU"></span><svg',s.index('<div id="haut">'))+len('<span id="mU"></span>');b=s.index('</svg>',a)+6
s=s[:a]+'<div id="pas"><i></i>Modèles</div>'+s[b:]
# Plus de lignes verticales : ni celles des heures, ni le trait de l'heure choisie (les points et la case d'heure suffisent).
a=s.index(" for(const h of[3,6,9,12,15,18,21])g.push(`<path");b=s.index("\n",a);s=s[:a]+s[b+1:]
a=s.index('g.push(`<path d="M${x} ${YS(HO[i])}V888M');b=s.index('<circle',a);s=s[:a]+'g.push(`'+s[b:]
# L'échelle de la houle revient sur le côté : 1 à 4 m, mètres bien espacés jusqu'à 2,5 m, tassés au-delà (la courbe reste visible plus haut).
rep(",YS=h=>884-h/top*84,",",YS=h=>h<=2?888-32*h:h<=4?824-22*Math.min(1,h-2)-18*Math.max(0,h-3):Math.max(770,784-6*(h-4)),")
rep(" g.push(`<path d=\"${d}V888H14Z\""," for(const m of[1,2,3,4])g.push(`<path d=\"M70 ${YS(m)}H860\" stroke=\"#ffffff1a\" stroke-width=\"1.5\" stroke-dasharray=\"3 7\"/>`);\n g.push(`<path d=\"${d}V888H14Z\"")
rep(" const xs=Math.max(58,Math.min(838,x));"," for(const m of[1,2,3,4])g.push(`<text x=\"28\" y=\"${YS(m)+(m===1?19:6)}\" fill=\"#a9bcc8\" font-size=\"18\" font-weight=\"700\" stroke=\"#10222d\" stroke-width=\"5\" paint-order=\"stroke\">${m} m</text>`);\n const xs=Math.max(58,Math.min(838,x));")
# Tout en haut de l'échelle, la hauteur écrite passe sous le point pour ne pas toucher le vent.
rep("T(xs,YS(HO[i])-17,","T(xs,YS(HO[i])<800?YS(HO[i])+36:YS(HO[i])-17,")
css='''#haut .met{right:14px!important;top:7px!important;align-items:center}
#haut #pas{position:relative!important;left:auto!important;top:auto!important;transform:none!important;height:42px;border-radius:21px}
#bx{position:absolute;left:0;width:868px;top:calc(346px - var(--d));height:200px;z-index:2;display:flex;flex-direction:column;justify-content:flex-end;box-sizing:border-box;padding:0 28px 8px;color:#fff;white-space:nowrap;text-shadow:0 1px 3px #000,0 0 6px #000c,0 0 18px #0009}
#card #bg3{display:none!important}
#li{display:flex;align-items:baseline}#li>div{display:flex;align-items:baseline}#li>.gp{margin-left:26px}#li>.gw{margin-left:auto}
#li b{font-size:76px;line-height:80px;font-weight:800;letter-spacing:-2px}#li small{font-size:34px;font-weight:700;margin-left:7px;letter-spacing:0}#li i{font-style:normal}
#li svg{align-self:center;flex:none;margin-right:11px;filter:drop-shadow(0 1px 3px #000c)}#li .fh{width:38px;height:38px}#li .fv{width:42px;height:52px}#li .di{font-size:36px;font-weight:800;margin-left:13px}
#ex{display:flex;align-items:baseline;gap:20px;font-size:28px;line-height:34px;font-weight:700}#ex i{font-style:normal}#ex{text-shadow:0 0 3px #000,0 1px 3px #000,0 0 10px #000,0 0 16px #000c}.bB #ex{text-shadow:0 0 3px #000,0 1px 3px #000,0 0 10px #000,0 0 16px #000c}#ex .se{color:#d3c2ff}#ex .f2{width:23px;height:23px;vertical-align:-2px;margin-right:8px}
/* A : chaque détail juste au-dessus de son chiffre */
.bA #raf{margin-left:auto}
/* B : tout centré, comme une phrase : les détails au-dessus, les chiffres séparés par un point */
.bB #ex{justify-content:center;gap:0;font-size:27px}.bB #ex>span+span::before{content:'·';margin:0 14px;color:#fff}
.bB #li{justify-content:center}.bB #li>.gp{margin-left:0}.bB #li>.gp::before,.bB #li>.gw::before{content:'·';font-size:56px;font-weight:800;margin:0 20px;align-self:center}.bB #li>.gw{margin-left:0}
/* C : la houle en très grand, le vent à la suite en plus petit, les rafales au bout */
.bC #bx{display:grid;grid-template-columns:auto 1fr;grid-template-rows:auto auto;align-content:end;align-items:baseline}
.bC #ex,.bC #li{display:contents}
.bC #ex .se{grid-column:1;grid-row:1;justify-self:start}.bC #ex .kw{grid-column:2;grid-row:1;justify-self:start;margin-left:22px;font-size:25px}
.bC #gh,.bC .gp,.bC #gw,.bC #raf{display:none}
.bC #li{display:flex;grid-column:1/3;grid-row:2;align-items:baseline}.bC #gh,.bC .gp,.bC #gw{display:flex}
.bC #li>.gw{margin-right:128px}.bC #li>.gw{margin-left:auto!important}
.bC #li b{font-size:96px;line-height:98px}.bC #li>.gw b{font-size:52px;line-height:60px}.bC #li>.gw small,.bC #li>.gw .di{font-size:30px}.bC #li .fv{width:32px;height:40px}
.bC #li>.gp{margin-left:22px}.bC #raf{display:block;position:absolute;right:28px;bottom:22px;font-size:27px;font-weight:700}
#det{bottom:auto!important;top:-150px!important;text-shadow:none}
#tb{position:absolute;left:50%;transform:translateX(-50%);top:20px;z-index:5;font-size:22px;font-weight:700;font-family:inherit;color:#8fdcfb;background:#08141fd9;border:1.5px solid #8fdcfb66;border-radius:20px;padding:12px 18px}
'''
rep('</style></head>',css+'</style></head>')
rep('</body>','''<script>(()=>{const L=['A','B','C'],t=document.createElement('button');t.id='tb';document.getElementById('card').appendChild(t);
let k=Math.max(0,L.indexOf((new URLSearchParams(location.search).get('bas')||'A').toUpperCase()));
const mets=()=>{document.body.classList.remove('bA','bB','bC');document.body.classList.add('b'+L[k]);t.textContent='Chiffres '+L[k]+' ⇄';};
for(const n of['pointerdown','pointerup','touchstart'])t.addEventListener(n,e=>e.stopPropagation());t.onclick=e=>{e.stopPropagation();k=(k+1)%3;mets();};mets();})();</script></body>''')
open('src.html','w').write(s)
