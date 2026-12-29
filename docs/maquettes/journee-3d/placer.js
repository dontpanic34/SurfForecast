(()=>{const $=i=>document.getElementById(i),Q=s=>[...document.querySelectorAll(s)];
/* [clé, nom, sélecteur, hauteur réglable] */
const E=[['onglets','Choix du spot','#tabs'],['motivation','Motivation (titre et jauge)','.mot'],['meteo','Météo, eau, UV','.met:not(g)'],['phrase','Phrase','#ph'],['phrase2','Ligne vagues et vent','#ph2'],['soleil','Lever et coucher du soleil','#hsol'],
['heure','Heure (sur la 3D)','#hp b'],['meilleur','Meilleur créneau','#hp span'],['vue','Bouton de vue (Dune)','#vue'],
['houle2h','Houle secondaire : hauteur','#ex .s2h'],['houle2p','Houle secondaire : période','#ex .s2p'],['houle2f','Houle secondaire : flèche','#ex .f2'],['kj','Kilojoules','#ex .kw'],['rafales','Rafales','#raf'],
['houle1','Houle primaire','#gh'],['periode1','Période primaire','#li .gp'],['ventf','Vent : flèche','#gw .fv'],['ventd','Vent : direction','#gw .di'],['ventv','Vent : vitesse','#gw>b'],['ventu','Vent : unité','#gw>small'],
['modeles','Pastille Modèles','#pas'],['coef','Coefficient','#g [data-p=coef]'],['maree','Courbe de marée','#g [data-p=maree]',1],['vent','Flèches de vent de la journée','#g [data-p=vent]',1],['houle','Courbe de houle','#g [data-p=houle]',1],
['icones','Icônes météo des heures','#g [data-p=icones]',1],['pastilles','Pastilles des heures','#g [data-p=pastilles]',1],['heures','Heures (chiffres)','#g [data-p=heures]',1],
['semcourbe','Semaine : courbe de houle','#jours>svg',1],['semvent','Semaine : flèches de vent','#jours .vj',1],['semjours','Semaine : choix du jour','#jours .r',1]];
/* hauteurs : [clé, nom, pas, min, max, défaut] */
const H=[['h_cam','HAUTEUR webcam',20,-160,200,0],['h_courbes','HAUTEUR bloc des courbes',10,0,150,0],['h_maree','HAUTEUR marée',.05,.6,1.3,1],['h_horizon','HAUTEUR de l’horizon (ciel)',.02,.15,.5,.29]];
const vide=()=>({v:1,el:{},h:{}});let S=vide(),on=false,sel=null,bas=true;
try{const s=JSON.parse(localStorage.getItem('placer'));if(s&&s.el&&s.h)S=s;}catch(e){}
const garde=()=>{try{localStorage.setItem('placer',JSON.stringify(S))}catch(e){}};
const trouve=s=>Q(s).filter(e=>{const r=e.getBoundingClientRect();return r.width&&r.height;});
function pose(){for(const[k,,q]of E){const o=S.el[k],els=Q(q);if(!els.length)continue;let org=null;
 for(const e of els){if(!o){if(e.dataset.pl){e.style.translate=e.style.scale=e.style.transformOrigin=e.style.transformBox=e.style.display='';delete e.dataset.pl;}continue;}
  e.dataset.pl=1;if(e instanceof SVGElement&&e.tagName!=='svg'){const b=org||(org=e.getBBox());e.style.transformBox='view-box';e.style.transformOrigin=`${b.x+b.width/2}px ${b.y+b.height/2}px`;}
  else{if(getComputedStyle(e).display==='inline')e.style.display='inline-block';e.style.transformOrigin='center';}
  e.style.translate=`${o.x||0}px ${o.y||0}px`;e.style.scale=`${o.s||1} ${(o.s||1)*(o.h||1)}`;}}}
function hauteurs(){const h=S.h,cam=$('cam'),b=document.body;
 if(h.h_cam!=null){if(b.dataset.d0==null)b.dataset.d0=parseFloat(getComputedStyle(b).getPropertyValue('--d'))||0;b.style.setProperty('--d',(+b.dataset.d0+h.h_cam)+'px');cam.style.setProperty('height',(400+h.h_cam)+'px','important');
  /* l'image de la webcam grandit avec l'encart, sans montrer le reste de la capture */
  const f=Math.max(1,(400+h.h_cam)/400);cam.style.setProperty('background-size',1200*f+'px','important');cam.style.setProperty('background-position',(-150*f-434*(f-1))+'px '+(-282*f)+'px','important');}
 else if(b.dataset.d0!=null){b.style.removeProperty('--d');cam.style.removeProperty('height');cam.style.removeProperty('background-size');cam.style.removeProperty('background-position');delete b.dataset.d0;}
 window.__hz=h.h_horizon;if(window.regle)window.regle(h.h_courbes,h.h_maree);}
/* échelle écran -> unités de l'élément */
function ratio(e){if(e instanceof SVGElement&&e.tagName!=='svg'){const m=e.parentNode.getScreenCTM();return m?m.a:1;}let p=e.parentElement;while(p&&!p.offsetWidth)p=p.parentElement;return p?p.getBoundingClientRect().width/p.offsetWidth:1;}
function boite(q){let b=null;for(const e of trouve(q)){const r=e.getBoundingClientRect();b=b?{l:Math.min(b.l,r.left),t:Math.min(b.t,r.top),r:Math.max(b.r,r.right),b:Math.max(b.b,r.bottom)}:{l:r.left,t:r.top,r:r.right,b:r.bottom};}return b;}
const css=document.createElement('style');css.textContent=`#plb{position:fixed;left:232px;top:122px;z-index:40;height:30px;border-radius:14px;border:0;background:#0a151de0;color:#8fdcfb;font:600 14px sans-serif;padding:0 14px}
#plo{position:fixed;inset:0;z-index:50;touch-action:none}#plo i{position:absolute;box-sizing:border-box;border:1px dashed #9be0ff99;border-radius:6px;pointer-events:none}#plo i.on{border:2px solid #ffd43b;background:#ffd43b22}
#plt{touch-action:none;position:fixed;left:4px;right:4px;bottom:4px;z-index:60;background:#08131bf2;border:1px solid #8fdcfb66;border-radius:14px;padding:8px;color:#fff;font:600 14px sans-serif;display:flex;flex-wrap:wrap;gap:6px}#plt.haut{bottom:auto;top:4px}
#plt button,#plt select{font:600 14px sans-serif;color:#fff;background:#1b3544;border:0;border-radius:10px;min-height:38px;padding:0 10px}#plt select{flex:1 1 100%;min-width:0}#plt .ok{background:#1f9d55}#plt p{margin:0;width:100%;font-weight:500;color:#9be0ff;font-size:13px}#plt textarea{width:100%;height:60px;font-size:11px}`;document.head.append(css);
const bouton=document.createElement('button');bouton.id='plb';bouton.textContent='Placer';document.body.append(bouton);
let O,T,msg;
/* zoom de la page en mode Placer : écran = Z × point d'origine + (ox,oy). La barre et le voile sont hors de <body>, ils ne zooment pas. */
let Z=1,ox=0,oy=0,tx=0,ty=0;
function vue(z,x,y){const B=document.body,r=B.getBoundingClientRect(),bx=r.left-tx,by=r.top-ty;
 Z=Math.max(1,Math.min(4,z));const marge=Z>1&&T&&bas?T.offsetHeight:0;
 ox=Math.max(innerWidth*(1-Z),Math.min(0,x));oy=Math.max(innerHeight*(1-Z)-marge,Math.min(Z>1&&T&&!bas?T.offsetHeight:0,y));
 if(Z<1.01){Z=1;ox=oy=0;}
 tx=Z>1?ox+(Z-1)*bx:0;ty=Z>1?oy+(Z-1)*by:0;window.__zoom=Z;
 B.style.transformOrigin=Z>1?'0 0':'';B.style.transform=Z>1?`translate(${tx}px,${ty}px) scale(${Z})`:'';cadres();}
const entiere=()=>vue(1,0,0);
function cadres(){if(!on)return;O.innerHTML='';for(const[k,,q]of E){const b=boite(q);if(!b)continue;const i=document.createElement('i');if(k===sel)i.className='on';Object.assign(i.style,{left:b.l+'px',top:b.t+'px',width:(b.r-b.l)+'px',height:(b.b-b.t)+'px'});O.append(i);}}
const dire=t=>{msg.textContent=t;};
function choisir(k){sel=k;T.querySelector('select').value=k||'';const h=H.find(x=>x[0]===k),e=E.find(x=>x[0]===k);
 T.querySelector('[data-g=h]').hidden=T.querySelector('[data-g=h2]').hidden=!(e&&e[3]);T.querySelector('[data-g=s]').textContent=h?'−':'− Taille';T.querySelector('[data-g=s2]').textContent=h?'+':'Taille +';
 dire(h?h[1]+' : '+(Math.round((S.h[k]??h[5])*100)/100):e?e[1]+' : glisse pour déplacer':'Touche un cadre, puis glisse.');cadres();}
function taille(dir,vertical){if(!sel)return;const h=H.find(x=>x[0]===sel);
 if(h){S.h[sel]=Math.round(Math.max(h[3],Math.min(h[4],(S.h[sel]??h[5])+dir*h[2]))*100)/100;hauteurs();}
 else{const o=S.el[sel]||(S.el[sel]={}),c=vertical?'h':'s';o[c]=Math.round(Math.max(.4,Math.min(3,(o[c]||1)*(dir>0?1.08:1/1.08)))*1000)/1000;pose();}
 garde();if(h)setTimeout(()=>choisir(sel),60);else cadres();}
function defaut(k){const h=H.find(x=>x[0]===k);delete S.h[k];if(window.regle&&(k==='h_courbes'||k==='h_maree'))window.regle(k==='h_courbes'?h[5]:null,k==='h_maree'?h[5]:null);}
function remettre(tout){if(tout){S=vide();H.forEach(h=>defaut(h[0]));try{localStorage.removeItem('hMaree')}catch(e){}}else if(sel){delete S.el[sel];if(sel in S.h)defaut(sel);}
 hauteurs();pose();garde();setTimeout(()=>choisir(tout?null:sel),80);}
const texte=()=>JSON.stringify(Object.assign({},S,{date:new Date().toISOString(),ecran:[innerWidth,innerHeight]}));
async function ok(){garde();dire('Enregistrement…');let fait=false,pourquoi='';
 try{const db=window.claude&&await window.claude.use('db');if(db){await db.doc('reglages/base').set(JSON.parse(texte()));fait=true;}else pourquoi='base indisponible ici';}catch(e){pourquoi=(e&&(e.code||e.message))||'erreur';}
 dire(fait?'Enregistré ✓ Dis « OK » dans le chat.':'Pas enregistré en ligne ('+pourquoi+'). Touche « Copier » et colle dans le chat.');}
async function copier(){const t=texte();try{await navigator.clipboard.writeText(t);dire('Copié. Colle-le dans le chat.');}catch(e){let a=T.querySelector('textarea');if(!a){a=document.createElement('textarea');T.append(a);}a.value=t;a.select();dire('Sélectionne le texte ci-dessous et copie-le.');}}
function ouvrir(){on=true;document.documentElement.style.overflow='hidden';bouton.hidden=true;O=document.createElement('div');O.id='plo';T=document.createElement('div');T.id='plt';if(!bas)T.className='haut';
 T.innerHTML='<select><option value="">— choisir —</option>'+E.concat(H).map(e=>`<option value="${e[0]}">${e[1]}</option>`).join('')+'</select><button data-g="v">Vue entière</button><button data-g="pos">⇅</button><button data-g="q">✕</button><button data-g="s">− Taille</button><button data-g="s2">Taille +</button><button data-g="h" hidden>− Haut.</button><button data-g="h2" hidden>Haut. +</button><button data-g="r">Remettre</button><button data-g="rt">Tout remettre</button><button data-g="c">Copier mes réglages</button><button data-g="ok" class="ok">C’est OK</button><p></p>';
 msg=T.querySelector('p');document.documentElement.append(O,T);
 T.querySelector('select').onchange=e=>choisir(e.target.value||null);
 T.onclick=e=>{const g=e.target.dataset&&e.target.dataset.g;if(!g)return;({pos:()=>{bas=!bas;T.classList.toggle('haut');},q:fermer,v:entiere,s:()=>taille(-1),s2:()=>taille(1),h:()=>taille(-1,1),h2:()=>taille(1,1),r:()=>remettre(),rt:()=>remettre(true),c:copier,ok})[g]();};
 for(const n of['pointerdown','pointermove','pointerup','click','touchstart','touchmove'])T.addEventListener(n,e=>e.stopPropagation());
 /* un doigt : élément (ou la vue s'il touche le vide) ; deux doigts : zoom et déplacement de la vue */
 const doigts=new Map();let pince=null,geste=null;
 const deux=()=>{const[a,b]=[...doigts.values()];return{d:Math.hypot(a[0]-b[0],a[1]-b[1])||1,x:(a[0]+b[0])/2,y:(a[1]+b[1])/2};};
 O.onpointerdown=e=>{e.stopPropagation();e.preventDefault();try{O.setPointerCapture(e.pointerId)}catch(x){}doigts.set(e.pointerId,[e.clientX,e.clientY]);
  if(doigts.size===2){ /* le premier doigt a pu bouger l'élément avant l'arrivée du second : on annule */
   if(geste&&geste.k&&geste.bouge){const o=S.el[geste.k];if(geste.avant)Object.assign(o,{x:geste.ox,y:geste.oy});else delete S.el[geste.k];pose();}
   geste=null;const m=deux();pince={d:m.d,z:Z,x:(m.x-ox)/Z,y:(m.y-oy)/Z};return;}
  if(doigts.size>2||pince)return;
  const dedans=(b,m)=>b&&e.clientX>=b.l-m&&e.clientX<=b.r+m&&e.clientY>=b.t-m&&e.clientY<=b.b+m,surf=b=>(b.r-b.l)*(b.b-b.t);
  let mieux=null,aire=1e12;for(const[k,,q]of E){const b=boite(q);if(dedans(b,6)&&surf(b)<aire){mieux=k;aire=surf(b);}}
  /* un élément déjà choisi reste pris, sauf si l'on touche un bien plus petit posé dessus */
  const x=E.find(x=>x[0]===sel),bs=x&&boite(x[2]);if(dedans(bs,6)&&!(aire<surf(bs)*.35))mieux=sel;
  geste={k:mieux,x:e.clientX,y:e.clientY,vx:ox,vy:oy,bouge:false};
  if(!mieux)return;choisir(mieux);const o=S.el[mieux];Object.assign(geste,{avant:!!o,ox:o&&o.x||0,oy:o&&o.y||0,r:ratio(trouve(E.find(x=>x[0]===mieux)[2])[0])||1});};
 O.onpointermove=e=>{e.stopPropagation();if(!doigts.has(e.pointerId))return;doigts.set(e.pointerId,[e.clientX,e.clientY]);
  if(pince){if(doigts.size<2)return;const m=deux(),z=Math.max(1,Math.min(4,pince.z*m.d/pince.d));vue(z,m.x-z*pince.x,m.y-z*pince.y);return;}
  if(!geste)return;const dx=e.clientX-geste.x,dy=e.clientY-geste.y;if(!geste.bouge&&Math.hypot(dx,dy)<5)return;geste.bouge=true;
  if(!geste.k){vue(Z,geste.vx+dx,geste.vy+dy);return;}
  const o=S.el[geste.k]||(S.el[geste.k]={});o.x=Math.round((geste.ox+dx/geste.r)*4)/4;o.y=Math.round((geste.oy+dy/geste.r)*4)/4;pose();cadres();};
 O.onpointerup=O.onpointercancel=e=>{e.stopPropagation();doigts.delete(e.pointerId);if(!doigts.size){if(geste&&!geste.k&&!geste.bouge)choisir(null);geste=null;pince=null;garde();}};
 for(const n of['click','touchstart','touchmove','touchend','wheel'])O.addEventListener(n,e=>e.stopPropagation());
 choisir(null);}
function fermer(){entiere();document.documentElement.style.overflow='';on=false;garde();O.remove();T.remove();bouton.hidden=false;}
bouton.onclick=e=>{e.stopPropagation();ouvrir();};bouton.onpointerdown=e=>e.stopPropagation();
let prevu=false;const bientot=()=>{if(prevu)return;prevu=true;requestAnimationFrame(()=>{prevu=false;pose();});};
for(const i of['g','jours'])$(i)&&new MutationObserver(bientot).observe($(i),{childList:true,subtree:true});
setTimeout(()=>{if(Object.keys(S.h).length)hauteurs();pose();},400);setInterval(()=>{pose();cadres();},400);
})();
