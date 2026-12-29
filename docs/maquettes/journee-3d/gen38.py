# Lot des retours sur la 1.0.1020 : flèche de l'heure choisie qui monte (comme la vue avancée : direction, trait, sans cadre), autres flèches
# plus petites ; plus de « Marée » ni « Montante / Descendante », la pastille Modèles prend la place ; échelle tassée au-delà de 2,50 m ;
# poignée de la carte (marée, vent et houle grandissent ensemble) ; ligne de chiffres déplaçable et agrandissable (appui long).
import re
s=open("src.html").read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a[:80],s.count(a)); s=s.replace(a,b)
# --- La hauteur ajoutée par la poignée (EC) : tout ce qui est entre l'en-tête de la carte et la courbe s'étire ensemble. ---
rep(" const g=[];const T=", " const Z=y=>y<=572?y:y<888?572+(y-572)*(316+EC)/316:y+EC,ZK=1+EC/500;\n const g=[];const T=")
rep("top=Math.max(4.5,HO[mx]),YS=h=>h<=2?888-32*h:h<=4?824-22*Math.min(1,h-2)-18*Math.max(0,h-3):Math.max(770,784-6*(h-4)),YT=x=>592+(Yx(x)-788)*1.5,",
    "top=Math.max(4.5,HO[mx]),YS=h=>Z(h<=2.5?888-34*h:h<=4?803-18*(h-2.5):Math.max(764,776-6*(h-4))),YT=x=>Z(590+(Yx(x)-788)*1.1),")
rep("y=\"522\" width=\"868\" height=\"490\"","y=\"522\" width=\"868\" height=\"${490+EC}\"")
rep("g.push('<rect x=\"14\" y=\"522\" width=\"868\" height=\"${490+EC}\" rx=\"32\" fill=\"#10222d\"/>');","g.push(`<rect x=\"14\" y=\"522\" width=\"868\" height=\"${490+EC}\" rx=\"32\" fill=\"#10222d\"/>`);")
rep("T(184,559,'MARÉE',20,'start','#8ea3b0',700);T(286,559,(up?'↗ Montante':'↘ Descendante'),22,'start','#dbe7ee');","")
rep("V668H34Z","V${Z(668)}H34Z")
# --- Le vent : l'heure choisie monte, avec sa direction et un trait ; les autres flèches un quart plus petites. ---
a=s.index(" sep(674);");b=s.index(" sep(752);",a)
s=s[:a]+""" wind.forEach((v,k)=>{const c=wcol(k),z=k===i,q=caseDe(k);if(k!==milieu(q)||(!z&&(q%2||Math.abs(q-cc)<2)))return;const xx=Math.max(44,Math.min(852,XC(q))),
  from=(dir[k]+180)%360,ar=(y,e)=>g.push(`<path transform="translate(${xx},${y}) rotate(${dir[k]}) scale(${e*ZK})" d="M0-13L9 12 0 6-9 12Z" fill="${c}"/>`);
  if(z){ar(Z(676),1.15);T(xx,Z(707),ROSE[Math.round(from/22.5)%16],21*ZK,'middle',c,800);T(xx,Z(732),uv2(v),25*ZK,'middle','#fff',800);g.push(`<path d="M${xx-24} ${Z(741)}H${xx+24}" stroke="${c}" stroke-width="5" stroke-linecap="round"/>`);}
  else{ar(Z(707),.92);T(xx,Z(739),uv2(v),22*ZK,'middle','#dbe7ee',700);}});
"""+s[b:]
rep(" sep(752);"," sep(Z(752));")
rep("T(860,779,'HOULE',20,'end','#8ea3b0',700);","T(860,Z(779),'HOULE',20,'end','#8ea3b0',700);")
rep("V888H14Z","V${Z(888)}H14Z")
rep("YS(HO[i])<800?","YS(HO[i])<Z(800)?")
rep("M${x} ${YS(HO[i])}","M${x} ${YS(HO[i])}",s.count("M${x} ${YS(HO[i])}"))
rep("g.push(TEMP(xx,911,1));else T(xx,lune?918:922,","g.push(TEMP(xx,911+EC,1));else T(xx,(lune?918:922)+EC,")
rep('y="938" width="${LC-6}"','y="${938+EC}" width="${LC-6}"')
rep("T(XC(caseDe(h)),989,","T(XC(caseDe(h)),989+EC,")
rep('y="966" width="74"','y="${966+EC}" width="74"')
rep("T(c,990,","T(c,990+EC,")
rep("'<g transform=\"translate(0,36)\">'","`<g transform=\"translate(0,${36-EC})\">`")
rep("function ui(){","let EC=+Q.get('ec')||0;\nfunction ui(){")
# --- La pastille Modèles : dans l'en-tête de la carte, entre le coef et le soleil. ---
rep('<div id="pas"><i></i>Modèles</div>','')
rep('<div id="hp">','<div id="pg"><i></i></div><div id="pas"><i></i>Modèles</div><div id="hp">')
css='''#card #pas{position:absolute!important;left:330px!important;top:calc(567px - var(--d) - var(--e))!important;transform:none!important;z-index:3;height:40px;border-radius:20px}
#card #scene{height:calc(546px - var(--d) - var(--e))!important}#sea{top:calc(-178px - var(--e))!important}.tC #sea{top:calc(-216px - var(--e))!important}
#bx{top:calc(346px - var(--d) - var(--e))!important}
#pg{position:absolute;left:300px;width:268px;height:52px;top:calc(526px - var(--d) - var(--e));z-index:6;touch-action:none;cursor:ns-resize}
#pg i{position:absolute;left:84px;top:22px;width:100px;height:9px;border-radius:5px;background:#dfe7eccc;box-shadow:0 1px 4px #000a}
body{--e:0px}
#bx{transform-origin:50% 100%}#bx.ed{z-index:8;outline:3px dashed #8fdcfb;outline-offset:-4px;border-radius:24px;cursor:move;touch-action:none}
#bx .hz,#bx .rz{display:none;position:absolute;text-shadow:none}#bx.ed .hz,#bx.ed .rz{display:flex;align-items:center;justify-content:center}
#bx .hz{right:6px;top:6px;width:54px;height:54px;border-radius:27px;background:#8fdcfb;color:#08141f;font-size:30px;font-weight:800;touch-action:none}
#bx .rz{left:8px;top:8px;height:46px;padding:0 18px;border-radius:23px;background:#08141fe0;color:#8fdcfb;font-size:22px;font-weight:700}
'''
rep('</style></head>',css+'</style></head>')
rep('</body>','''<script>(()=>{const root=document.body,bx=document.getElementById('bx'),pg=document.getElementById('pg'),lit=k=>{try{return JSON.parse(localStorage.getItem(k))}catch(e){return null}},ecrit=(k,v)=>{try{localStorage.setItem(k,JSON.stringify(v))}catch(e){}};
const unite=()=>bx.getBoundingClientRect().width/bx.offsetWidth/(P.s||1);
// La carte : glisser la poignée vers le haut l'agrandit, la 3D rétrécit d'autant.
var P,pose;const mets=e=>{EC=Math.max(0,Math.min(150,Math.round(e)));root.style.setProperty('--e',EC+'px');sel=-1;ui();if(typeof pose==='function'&&P)pose();};
let h0=null;pg.addEventListener('pointerdown',e=>{e.stopPropagation();pg.setPointerCapture(e.pointerId);h0={y:e.clientY,e:EC,k:document.getElementById('card').getBoundingClientRect().width/document.getElementById('card').offsetWidth};});
pg.addEventListener('pointermove',e=>{if(h0){e.stopPropagation();mets(h0.e+(h0.y-e.clientY)/h0.k);}});
pg.addEventListener('pointerup',e=>{e.stopPropagation();h0=null;ecrit('ec',EC);});
// La ligne de chiffres : appui long, puis on la glisse ; le rond change sa taille ; « Remettre en place ».
P=lit('li')||{x:0,y:0,s:1};let edit=false,t=null,d=null,mange=false;
const haut=()=>-Math.max(0,Math.round(document.getElementById('scene').offsetHeight-245));
pose=()=>bx.style.transform=(P.y=Math.max(haut(),P.y),0)||P.x||P.y||P.s!==1?`translate(${P.x}px,${P.y}px) scale(${P.s})`:'';
bx.insertAdjacentHTML('beforeend','<span class="rz">Remettre en place</span><span class="hz">⤡</span>');
const mode=v=>{edit=v;bx.classList.toggle('ed',v);};
addEventListener('pointerdown',e=>{const dedans=bx.contains(e.target);if(!dedans){if(edit){mode(false);}return;}
 const k=unite();d={x:e.clientX,y:e.clientY,px:P.x,py:P.y,s:P.s,k,taille:e.target.classList.contains('hz')};
 if(edit){e.stopImmediatePropagation();e.preventDefault();if(e.target.classList.contains('rz')){P={x:0,y:0,s:1};pose();ecrit('li',P);d=null;mode(false);mange=true;}}
 else t=setTimeout(()=>{mode(true);mange=true;},600);},true);
addEventListener('pointermove',e=>{if(!d)return;const dx=e.clientX-d.x,dy=e.clientY-d.y;if(!edit){if(Math.hypot(dx,dy)>9)clearTimeout(t);return;}e.stopImmediatePropagation();
 if(d.taille)P.s=Math.max(.6,Math.min(1.3,d.s+dx/300));else{P.x=Math.max(-300,Math.min(300,d.px+dx/d.k));P.y=Math.max(haut(),Math.min(0,d.py+dy/d.k));}pose();},true);
addEventListener('pointerup',e=>{clearTimeout(t);if(d&&edit){e.stopImmediatePropagation();ecrit('li',P);}else if(mange)e.stopImmediatePropagation();d=null;},true);
addEventListener('click',e=>{if(mange){e.stopImmediatePropagation();e.preventDefault();mange=false;}},true);
addEventListener('touchstart',e=>{if(edit&&bx.contains(e.target))e.stopImmediatePropagation();},true);
addEventListener('contextmenu',e=>e.preventDefault());
pose();mets(Q.has('ec')?+Q.get('ec'):lit('ec')||0);if(Q.has('edit'))mode(true);})();</script></body>''')
open('src.html','w').write(s)

# La hauteur écrite en bout de courbe passe dessous : elle ne touche plus « HOULE ».
rep("YS(HO[k])-12,vg(HO[k])+' m'","k===N-2?YS(HO[k])+30:YS(HO[k])-12,vg(HO[k])+' m'")
# Vue du ciel : plus au-dessus de l'eau, la ville reste en bordure basse.
rep("['Vue du ciel',()=>[120,190,-430,.16,120,2.3]]","['Vue du ciel',()=>[120,190,-340,.16,120,2.3]]")
# Disposition B par défaut ; la direction du vent passe sous la flèche, dans sa couleur.
i=s.index("$('gw').innerHTML=`");j=s.index("`;",i);t=s[i:j]
m=re.search(r'<i class="di">\$\{(.*?)\}</i>',t);assert m;t=t.replace(m.group(0),'')
t=t.replace('<svg class="fv"','<span class="fc"><svg class="fv"',1).replace('</svg>','</svg><i class="di" style="color:${f}">${'+m.group(1)+'}</i></span>',1)
s=s[:i]+t+s[j:]
rep("get('bas')||'A'","get('bas')||'B'")
rep('</style></head>','''#li .fc{display:flex;flex-direction:column;align-items:center;align-self:flex-end;min-width:62px;margin-right:9px;margin-bottom:5px}
#li .fc .fv{margin:0!important;width:38px!important;height:44px!important;align-self:center}#li .fc .di{margin:0;font-size:28px;line-height:30px;font-weight:800;letter-spacing:0;text-shadow:0 0 3px #000,0 1px 3px #000,0 0 10px #000,0 0 14px #000}
.bC #li .fc .fv{width:30px!important;height:36px!important}.bC #li .fc .di{font-size:24px;line-height:26px}
</style></head>''')
open('src.html','w').write(s)
