addEventListener('load',()=>setTimeout(function lance(){
if(!document.querySelector('#jours .r')){setTimeout(lance,300);return;}
const S=document.getElementById('s'),NB=7,NC=CASES.length,LARG=868,LC=LARG/NC,MIL=448,TOT=NB*NC;
// les sept jours, lus dans la maquette elle-même : la frise et la 3D ont les mêmes chiffres
if(typeof lire==="function")lire(false);
const h0=Math.floor(hour),J=[];for(let d=0;d<NB;d++){choisirJour(d);J.push({houle:[...HO],vent:[...wind],dir:[...dir],note:[...NI],ciel:periodes()});}
choisirJour(0);hour=h0;sel=-1;ui();
const CEL=[];for(let d=0;d<NB;d++)for(let q=0;q<NC;q++){const h=milieu(q);CEL.push({d,q,h,houle:J[d].houle[h],vent:J[d].vent[h],dir:J[d].dir[h],note:J[d].note[h]});}
const couleur=n=>`rgb(${NOTES[n][1]})`,wc=v=>v<=10?'#ffd83b':v<=20?'#ff9a1f':'#ff5a55';
const Y=v=>913.5-40.8*Math.min(v,3)-15.455*Math.max(0,Math.min(v,6)-3),X=k=>(k+.5)*LC;
const T=(x,y,t,s,c='#fff',w=600,a='middle',e='')=>`<text x="${x}" y="${y}" text-anchor="${a}" fill="${c}" font-size="${s}" font-weight="${w}" ${e}>${t}</text>`;
const F=(x,y,a,e,c)=>`<path transform="translate(${x},${y}) rotate(${a}) scale(${e})" d="M0-13L9 12 0 6-9 12Z" fill="${c}"/>`;
const P=[[0,Y(CEL[0].houle)],...CEL.map((c,k)=>[X(k),Y(c.houle)]),[NB*LARG,Y(CEL[TOT-1].houle)]];
const seg=(a,b)=>`C${(a[0]+b[0])/2},${a[1]} ${(a[0]+b[0])/2},${b[1]} ${b}`;
let o=`<linearGradient id="feau" x1="0" y1="0" x2="0" y2="1"><stop stop-color="#3aa9c4" stop-opacity=".5"/><stop offset="1" stop-color="#3aa9c4" stop-opacity=".04"/></linearGradient><path d="M${P[0]}${P.slice(1).map((p,i)=>seg(P[i],p)).join('')}V924H0Z" fill="url(#feau)"/>`;
const cn=k=>couleur(CEL[Math.max(0,Math.min(TOT-1,k))].note);
for(let k=0;k<P.length-1;k++){const a=P[k],b=P[k+1];o+=`<linearGradient id="fq${k}" gradientUnits="userSpaceOnUse" x1="${a[0]}" x2="${b[0]}" y1="0" y2="0"><stop stop-color="${cn(k-1)}"/><stop offset="1" stop-color="${cn(k)}"/></linearGradient><path d="M${a}${seg(a,b)}" fill="none" stroke="url(#fq${k})" stroke-width="5"/>`;}
for(let d=1;d<NB;d++)o+=`<path d="M${d*LARG} 676V1004" stroke="#fff" stroke-opacity=".45" stroke-width="2.5" stroke-dasharray="3 9" stroke-linecap="round"/>`;
CEL.forEach((c,k)=>{const x=X(k),l=Math.max(0,Math.sin(Math.PI*(c.h+.5-RISE)/(SET-RISE)));
 if(k%2===0)o+=`<g data-v="${k}">${F(x,657,c.dir,.92,wc(c.vent))}${T(x,689,uv2(c.vent),22,'#dbe7ee',700)}</g>`;
 o+=`<rect x="${x-LC/2+3}" y="974" width="${LC-6}" height="14" rx="4" fill="${l>0?`rgb(${70+185*l|0},${62+138*l|0},${45+37*l|0})`:'#1a2d38'}"/>`;
 const [a,b]=CASES[c.q];for(const h of[0,3,6,9,12,15,18,21])if(h>=a&&h<b)o+=`<g data-h="${k}">${T(x,1025,h+' h',22,'#9fb1bd')}</g>`;});
J.forEach((j,d)=>j.ciel.forEach(([pos,ic])=>{o+=T(d*LARG+(pos+.5)*LC,954,ic,ic==='🌙'?17:26);}));
const box=document.createElement('div');box.id='frise';S.appendChild(box);
box.innerHTML=`<svg viewBox="14 638 868 410" width="868" height="410" style="display:block;touch-action:none;user-select:none"><clipPath id="fcl"><rect x="14" y="638" width="868" height="410" rx="32"/></clipPath><rect x="14" y="638" width="868" height="410" rx="32" fill="#10222d"/><g clip-path="url(#fcl)"><g id="fv"></g><g id="ff">${o}</g><g id="fe"></g><g id="fc"></g></g></svg>`;
const q=i=>box.querySelector(i),g=q('svg'),FF=q('#ff'),VE=[...FF.querySelectorAll('[data-v]')],HE=[...FF.querySelectorAll('[data-h]')];
const fond=document.querySelector('#g rect[y="522"]');
const pose=()=>{const r=fond.getBoundingClientRect(),s=S.getBoundingClientRect(),k=s.width/896;Object.assign(box.style,{position:'absolute',zIndex:3,left:(r.x-s.x)/k+'px',top:(r.y-s.y)/k+'px',width:r.width/k+'px'});g.setAttribute('width',r.width/k);g.setAttribute('height',r.width/k*410/868);};
pose();addEventListener('resize',()=>setTimeout(pose,50));
const haut=x=>{const k=Math.max(0,Math.min(TOT-2,Math.floor(x/LC-.5))),f=Math.max(0,Math.min(1,(x-X(k))/LC));let a=0,b=1;for(let i=0;i<18;i++){const t=(a+b)/2,u=1-t,px=1.5*u*u*t+1.5*u*t*t+t*t*t;if(px<f)a=t;else b=t;}const t=(a+b)/2,s=t*t*(3-2*t),y0=Y(CEL[k].houle),y1=Y(CEL[k+1].houle);return y0+(y1-y0)*s;};
let p=X(CEL.findIndex(c=>c.d===0&&h0<CASES[c.q][1])),anim=0,pris=null,vu=-1,jour=0;
function dessine(){
 const dx=MIL-p;FF.setAttribute('transform',`translate(${dx},0)`);
 const k=Math.max(0,Math.min(TOT-1,Math.floor(p/LC))),c=CEL[k],y=haut(p),col=wc(c.vent),from=(c.dir+180)%360;
 for(const e of VE)e.setAttribute('opacity',Math.max(0,Math.min(1,(Math.abs(X(+e.dataset.v)-p)/LC-1.05)/.6)));
 for(const e of HE)e.setAttribute('opacity',Math.max(0,Math.min(1,(Math.abs(X(+e.dataset.h)-p)/LC-1.05)/.4)));
 const vus=J[c.d].houle,hm=Math.max(...vus),bm=Math.min(...vus),gauche=[];for(let s=26;s<=82;s+=8){const t=s-dx;if(t>=0&&t<=NB*LARG)gauche.push(haut(t));}
 let e='';for(const m of[1,2,3,4,5])e+=`<path d="M15 ${Y(m)}H23" stroke="#ffffff66" stroke-width="2.5"/>`;
 const yh=Math.min(Y(hm),...gauche)-11;let yb=Math.max(Y(bm),...gauche)+29;if(yb>920)yb=Math.min(Y(bm),...gauche)-12;
 const halo='stroke="#10222d" stroke-width="5" paint-order="stroke"';e+=T(30,yh,vg(hm),23,'#e6eef2',700,'start',halo);if(Math.abs(yb-yh)>24)e+=T(30,yb,vg(bm),23,'#e6eef2',700,'start',halo);q('#fe').innerHTML=e;
 q('#fc').innerHTML=F(MIL,657,c.dir,1.15,col)+T(MIL,688,ROSE[Math.round(from/22.5)%16],21,col,800)+T(MIL,713,uv2(c.vent),25,'#fff',800)+`<path d="M${MIL-24} 722H${MIL+24}" stroke="${col}" stroke-width="5" stroke-linecap="round"/><path d="M${MIL} ${y}V974" stroke="#fff" stroke-width="2.5" opacity=".75"/><rect x="${MIL-LC/2+3}" y="974" width="${LC-6}" height="14" rx="4" fill="none" stroke="#fff" stroke-width="4"/><circle cx="${MIL}" cy="${y}" r="10" fill="#fff" stroke="#0b1820" stroke-width="4"/>`+T(MIL,y<836?y+36:y-17,vg(c.houle),26,'#fff',800,'middle','stroke="#10222d" stroke-width="6" paint-order="stroke"')+`<rect x="${MIL-37}" y="1002" width="74" height="33" rx="14" fill="#92dcfb"/>`+T(MIL,1026,c.h+' h',23,'#08141f',800);
 // la 3D, la marée et les chiffres suivent le curseur
 if(k!==vu){vu=k;if(c.d!==jour){jour=c.d;choisirJour(c.d);}hour=c.h;sel=-1;ui();}
}
const stop=()=>{cancelAnimationFrame(anim);anim=0;},borne=x=>Math.max(X(0),Math.min(X(TOT-1),x)),cran=x=>X(Math.max(0,Math.min(TOT-1,Math.floor(x/LC))));
function vers(c,duree){stop();const de=p,t0=performance.now();const pas=t=>{const f=Math.max(0,Math.min(1,(t-t0)/duree));p=de+(c-de)*(1-Math.pow(1-f,3));anim=f<1?requestAnimationFrame(pas):0;dessine();};anim=requestAnimationFrame(pas);}
function elan(v){stop();if(Math.abs(v)<.15){vers(cran(p),180);return;}const c=borne(cran(p+v*325)),d=c-p,t0=performance.now();const pas=t=>{const e=Math.exp(-Math.max(0,t-t0)/325);p=c-d*e;if(Math.abs(c-p)<.5){p=c;anim=0;}else anim=requestAnimationFrame(pas);dessine();};anim=requestAnimationFrame(pas);}
const ech=()=>868/g.getBoundingClientRect().width;
for(const t of['pointerdown','pointermove','pointerup','pointercancel','click','touchstart','touchmove'])box.addEventListener(t,e=>e.stopPropagation());
g.addEventListener('pointerdown',e=>{stop();pris={id:e.pointerId,x:e.clientX,p,t:[[e.timeStamp,e.clientX]],loin:false};g.setPointerCapture(e.pointerId);});
g.addEventListener('pointermove',e=>{if(!pris||e.pointerId!==pris.id)return;const d=e.clientX-pris.x;if(Math.abs(d)>6)pris.loin=true;if(!pris.loin)return;p=borne(pris.p-d*ech());pris.t.push([e.timeStamp,e.clientX]);while(pris.t.length>2&&e.timeStamp-pris.t[0][0]>100)pris.t.shift();dessine();});
const lache=e=>{if(!pris||e.pointerId!==pris.id)return;const s=pris;pris=null;if(e.type==='pointercancel'){vers(cran(p),180);return;}
 if(!s.loin){vers(borne(cran(p+14+(e.clientX-g.getBoundingClientRect().left)*ech()-MIL)),320);return;}
 const [t0,x0]=s.t[0],[t1,x1]=s.t[s.t.length-1];elan(e.timeStamp-t1>80||t1===t0?0:-(x1-x0)/(t1-t0)*ech());};
g.addEventListener('pointerup',lache);g.addEventListener('pointercancel',lache);
// un jour touché dans la semaine : la frise y va, à la même heure
setInterval(()=>{if(!pris&&!anim&&JS!==jour){const q0=CEL[vu<0?0:vu].q;jour=JS;vu=-1;p=X(JS*NC+q0);dessine();}},200);
// une seule houle : hauteur, kJ, puis flèche, direction et degrés en dessous
const ho=document.querySelector('#t3h'),ref=ho.querySelector('.duo .l2'),lig=document.createElement('div');lig.id='dir1';ho.querySelector('.kjl').after(lig);
const lig1=()=>{const h=ref.innerHTML;if(lig.innerHTML!==h)lig.innerHTML=h;const deux=getComputedStyle(ho.querySelector('.duo')).display!=='none';lig.style.display=deux?'none':'flex';ho.querySelector('.gr .fl').style.display=deux?'':'none';ho.classList.toggle('seule',!deux);};
new MutationObserver(lig1).observe(ho,{subtree:true,childList:true,attributes:true,characterData:true,attributeFilter:['transform','class']});lig1();
const css=document.createElement('style');css.textContent='#dir1{justify-content:center;align-items:center;gap:6px;font-size:22px;font-weight:700;color:#fff;line-height:26px;text-shadow:0 1px 4px #000c,0 0 3px #000a}#dir1 svg{width:24px;height:28px}#card #tri #t3h.seule .gr{display:flex!important;justify-content:center!important}#card #tri #t3h.seule .gr>b{position:static!important;transform:none!important;margin:0!important;left:auto!important;right:auto!important;width:auto!important}';document.head.appendChild(css);
window.frise=()=>({jour,heure:CEL[vu].h,JS,hour,p});
dessine();
},1800));
