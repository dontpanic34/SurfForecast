# Retour sur l'APK 1.0.1020 : webcam trop petite, barre du haut trop grosse. Trois barres fines au choix (?tete=A, B ou C ; bouton sur la webcam),
# mêmes six fonctions (recherche, trois spots, thème, journal, réglages), zones à toucher de 92 (environ 40 px). La webcam passe à 400 (22 %), prise sur la 3D.
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a[:80],s.count(a)); s=s.replace(a,b)
css='''#hd{position:absolute;left:0;top:0;width:896px;height:0;z-index:6}#lpe,#rg,#jrn{display:none!important}
#hd button{font-family:inherit;border:0;padding:0;margin:0;background:none;color:#fff;cursor:pointer;height:92px;display:flex;align-items:center;justify-content:center;gap:8px}
#hd .ic{width:92px;flex:none}#hd svg{width:30px;height:30px;fill:none;stroke:currentColor;stroke-width:1.8;stroke-linecap:round;stroke-linejoin:round}
#hd .g{position:absolute;display:flex;align-items:center;height:54px;border-radius:27px}
#hd #tabs{position:static!important;width:auto!important;height:54px!important;display:flex;gap:0!important;background:none!important;align-items:center}
#hd #tabs b{display:flex;align-items:center;justify-content:center;height:92px;min-width:92px;padding:0!important;background:none!important;border-radius:0!important;font-size:25px!important;font-weight:600!important;cursor:pointer}
#hd #tabs b i{font-style:normal;display:block;padding:0 15px;line-height:44px;border-radius:22px}
/* A : deux capsules fines translucides */
.tA #hl{left:22px;top:30px;background:#08141f8c}.tA #hr{right:22px;top:30px;background:#08141f8c}.tA #hd .ic{width:92px}
.tA #tabs b{color:#e6f0f6!important}.tA #tabs b.on i{background:#7cc3ec;color:#0c1b24;font-weight:700}
/* B : une seule puce avec le nom du spot, liste des trois spots, icônes nues */
.tB #hl{left:22px;top:30px;background:#08141f99}.tB #hr{right:18px;top:30px}.tB #hr svg{filter:drop-shadow(0 1px 3px #000)}.tB #hd .ic{width:92px}
.tB #lp,.tB #tabs{display:none!important}#hd #chip{display:none;padding:0 20px 0 16px;font-size:28px;font-weight:700}.tB #hd #chip{display:flex}
#menu{position:absolute;left:22px;top:92px;width:380px;background:#0d1d27f5;border:1px solid #ffffff24;border-radius:26px;overflow:hidden;display:none;box-shadow:0 14px 34px #000a}
.tB #menu.o{display:block}#hd #menu button{width:100%;justify-content:flex-start;gap:16px;padding:0 24px;font-size:27px;font-weight:600}#menu button+button{border-top:1px solid #ffffff17}
#menu button.on{color:#7cc3ec;font-weight:700}#menu button.on::after{content:'✓';margin-left:auto}
/* C : bande fine au-dessus de la webcam, sans pastilles */
.tC #hl{left:6px;top:14px}.tC #hr{right:6px;top:14px}.tC #hd .ic{width:92px}.tC #hr{color:#c7d8e2}
.tC #tabs b{color:#8fa3ad!important;font-size:27px!important}.tC #tabs b i{border-radius:0;padding:0;margin:0 14px;border-bottom:4px solid transparent}.tC #tabs b.on i{color:#fff;font-weight:700;border-color:#7cc3ec}
#tt{position:absolute;right:30px;z-index:5;font-size:22px;font-weight:700;font-family:inherit;color:#8fdcfb;background:#08141fd9;border:1.5px solid #8fdcfb66;border-radius:20px;padding:12px 18px;cursor:pointer}
body{--d:60px}.tC{--d:128px}
#cam{top:12px!important;height:400px!important}#cam .lv,#cam .fs{top:96px!important}#tt{top:268px}#cam{background:url(__HAUT__) -150px -282px/1200px!important}body.mo #essai{visibility:hidden!important}
.tC #cam{top:84px!important;height:396px!important}.tC #cam .lv,.tC #cam .fs{top:16px!important}
#haut{top:calc(362px + var(--d))!important}#card{top:calc(500px + var(--d))!important;height:calc(1048px - var(--d))!important}#card #g{height:calc(1048px)!important;margin-top:calc(0px - var(--d))}
#card #scene{height:calc(546px - var(--d))!important}#sea{top:-178px!important}.tC #sea{top:-216px!important}
#card #bg3,#card #dos{top:calc(376px - var(--d))!important}#card #pas{top:calc(790px - var(--d))!important}
'''
rep('</style></head>',css+'</style></head>')
js='''<script>(()=>{const I={lp:'<circle cx="10.5" cy="10.5" r="6"/><path d="M15 15l5 5"/>',th:'<circle cx="12" cy="12" r="4.2"/><path d="M12 2.5v2.2M12 19.3v2.2M2.5 12h2.2M19.3 12h2.2M5.2 5.2l1.6 1.6M17.2 17.2l1.6 1.6M18.8 5.2l-1.6 1.6M6.8 17.2l-1.6 1.6"/>',
jo:'<rect x="5" y="3" width="15" height="18" rx="2.5"/><path d="M9.5 8h6M9.5 12h6M9.5 16h3.5M3.5 7.5h3M3.5 12h3M3.5 16.5h3"/>',re:'<circle cx="12" cy="12" r="3.2"/><path d="M19.4 13.5v-3l-2.2-.5-.7-1.6 1.2-1.9-2.2-2.2-1.9 1.2-1.6-.7-.5-2.3h-3l-.5 2.3-1.6.7-1.9-1.2-2.2 2.2 1.2 1.9-.7 1.6-2.3.5v3l2.3.5.7 1.6-1.2 1.9 2.2 2.2 1.9-1.2 1.6.7.5 2.3h3l.5-2.3 1.6-.7 1.9 1.2 2.2-2.2-1.2-1.9.7-1.6z"/>'};
const v=k=>'<svg viewBox="0 0 24 24">'+I[k]+'</svg>',t=document.getElementById('tabs'),h=document.createElement('div');h.id='hd';
h.innerHTML='<div class="g" id="hl"><button class="ic" id="lp" aria-label="Chercher">'+v('lp')+'</button><button id="chip"><span></span> ▾</button></div><div class="g" id="hr">'+['th','jo','re'].map(k=>'<button class="ic" aria-label="'+{th:'Thème',jo:'Journal',re:'Réglages'}[k]+'">'+v(k)+'</button>').join('')+'</div><div id="menu"></div>';
t.parentNode.appendChild(h);h.querySelector('#hl').appendChild(t);
const bs=[...t.querySelectorAll('b')],m=h.querySelector('#menu'),chip=h.querySelector('#chip');
bs.forEach(b=>b.innerHTML='<i>'+b.textContent+'</i>');
const maj=()=>{const on=bs.find(b=>b.classList.contains('on'))||bs[0];chip.firstChild.textContent=on.textContent;[...m.querySelectorAll('[data-s]')].forEach((x,i)=>x.className=bs[i]===on?'on':'');};
m.innerHTML=bs.map((b,i)=>'<button data-s="'+i+'">'+b.textContent+'</button>').join('')+'<button>'+v('lp')+'Chercher un spot…</button>';
m.querySelectorAll('[data-s]').forEach(x=>x.onclick=e=>{e.stopPropagation();bs[+x.dataset.s].click();m.classList.remove('o');document.body.classList.remove('mo');});
chip.onclick=e=>{e.stopPropagation();maj();m.classList.toggle('o');document.body.classList.toggle('mo',m.classList.contains('o'));};document.addEventListener('click',()=>{m.classList.remove('o');document.body.classList.remove('mo');});
new MutationObserver(maj).observe(t,{subtree:true,attributes:true,attributeFilter:['class']});maj();
const L=['A','B','C'],tt=document.createElement('button');tt.id='tt';h.appendChild(tt);
let k=Math.max(0,L.indexOf((new URLSearchParams(location.search).get('tete')||'A').toUpperCase()));
const mets=()=>{document.body.classList.remove('tA','tB','tC');document.body.classList.add('t'+L[k]);tt.textContent='Barre '+L[k]+' ⇄';m.classList.remove('o');dispatchEvent(new Event('resize'));};
tt.onclick=e=>{e.stopPropagation();k=(k+1)%3;mets();};mets();if(new URLSearchParams(location.search).has('menu'))chip.click();})();</script>'''
rep('</body>',js+'</body>')
open('src.html','w').write(s)
