# La pastille « Modèles », posée près de la courbe de houle (elle remplace le bouton Modèles) : vert, orange ou rouge selon l'écart entre les modèles
# à l'heure choisie. Toujours cliquable : elle ouvre la fenêtre Modèles de l'appli (ModelsExplorerDialog), reproduite ici simplement.
# Et les trois traits des jours suivent la règle déjà dans l'appli (dayBandsInTimeOrder) : la meilleure heure de chaque tiers des heures de jour.
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a[:80],s.count(a)); s=s.replace(a,b)
i=s.index('const tiers=()=>');j=s.index('\n',i)
s=s[:i]+"const tiers=()=>{const n=NI.filter((_,h)=>H0+h>=RISE&&H0+h<=SET),l=n.length;return[0,1,2].map(c=>Math.max(...n.slice(c*l/3|0,(c+1)*l/3|0)));};"+s[j:]
rep('<div id="cad"></div>','<div id="cad"></div><div id="pas"><i></i>Modèles</div>')
rep('<div id="jours"></div>','<div id="jours"></div><div id="mod" hidden><div id="mf"></div></div>')
rep('</style></head>','''#pas{left:0;top:0;z-index:3;height:36px;box-sizing:border-box;display:flex;align-items:center;gap:9px;padding:0 15px 0 12px;border-radius:18px;background:#1b3340;border:1.5px solid #ffffff38;font-size:21px;font-weight:600;color:#fff;white-space:nowrap;cursor:pointer}#pas::after{content:'';position:absolute;inset:-26px -18px}#pas i{width:15px;height:15px;border-radius:50%}
#mod{left:0;top:0;width:896px;height:1795px;background:#0009;z-index:9}#mod[hidden]{display:none}#mf{position:absolute;left:22px;top:36px;width:852px;box-sizing:border-box;background:#101d26;border-radius:50px;padding:28px 34px 34px;color:#fff;font-size:32px}#mf h3{margin:0;font-size:43px;font-weight:800;display:flex;justify-content:space-between;align-items:center}#mf h3 u{text-decoration:none;font-size:40px;font-weight:400;color:#9fb1bd;padding:14px 22px;margin:-14px -14px -14px 0;cursor:pointer}#mf .js{display:flex;gap:12px;margin:18px 0 10px}#mf .js div{flex:1;text-align:center;border-radius:30px;background:#1f303b;padding:12px 0;font-size:25px;line-height:31px;font-weight:600;color:#9fb1bd;cursor:pointer}#mf .js b{display:block;font-size:36px;line-height:42px;font-weight:800;color:#fff}#mf .js .on{background:#92dcfb;color:#08141fd9}#mf .js .on b{color:#08141f}#mf .ac{display:flex;align-items:center;gap:14px;margin:20px 0 0;font-size:30px;font-weight:600}#mf .ac i{width:20px;height:20px;border-radius:50%}#mf h4{margin:24px 0 6px;font-size:27px;color:#9fb1bd;display:flex;justify-content:space-between}#mf h4 span{font-weight:400}#mf p{margin:0;padding:5px 0;line-height:42px;display:flex;justify-content:space-between}</style></head>''')
rep('function ui(){','''// ---- Les modèles ---- Écarts inventés pour l'essai : (plus haut - plus bas) / moyenne, comme modelSpread dans l'appli. 0,2 : d'accord ; 0,4 : partagés.
const ECART=[.1,.1,.1,.1,.12,.12,.1,.1,.12,.12,.14,.15,.18,.22,.26,.3,.32,.34,.36,.38,.42,.48,.52,.55],EJ=[0,.05,.1,.15,.25,.3,.4];
const accord=e=>e<.2?["#2bd47a","Les modèles sont d'accord"]:e<.4?['#ff9a1f','Les modèles divergent un peu']:['#ff5a55','Les modèles sont partagés'];
// La courbe et les hauteurs écrites, vues par la pastille : elle va en haut à gauche, sinon en haut à droite, sinon là où il reste le plus de place ; une journée géante la fait passer dessous.
function pastille(i){const p=$('pas'),w=p.offsetWidth,h=36,cy=x=>{let k=1;while(k<sw.length-1&&sw[k][0]<x)k++;const[a,b]=sw[k-1],[c,d]=sw[k],t=Math.max(0,Math.min(1,(x-a)/(c-a)));return b+(d-b)*(.5-.5*Math.cos(Math.PI*t));},x=XC(caseDe(i)),mx=HO.indexOf(Math.max(...HO));
 const mots=[[x,Y(HO[i])-15-20,46],...[4,mx,N-2].filter(k=>Math.abs(X(k)-x)>80).map(k=>[X(H0+k),Y(HO[k])-11-17,38])];
 const libre=(l,haut)=>{let m=999;for(let q=l-6;q<=l+w+6;q+=6)m=Math.min(m,haut?cy(q)-6-(608+h):660-cy(q)-6);if(haut)for(const[c,t,e]of mots)if(c+e>l-6&&c-e<l+w+6)m=Math.min(m,t-(608+h));if(!haut&&x>l-14&&x<l+w+14)m=-99;return m;};
 const L=[22];L.push(874-w);for(let l=36;l<874-w;l+=14)L.push(l);let r=[22,true,-999];for(const haut of[true,false])for(const l of L){const m=libre(l,haut);if(r[2]>=3)break;if(m>r[2])r=[l,haut,m];}
 p.style.transform='translate('+(r[0]-14)+'px,'+((r[1]?608:660)+94)+'px)';p.firstChild.style.background=accord(ECART[i])[0];}
let modJ=0;function modeles(){const i=milieu(caseDe(Math.max(0,Math.min(N-1,Math.round(hour))))),k=modJ,f=k?+JOURS[k][1].replace(',','.')/2.2:1,e=Math.min(.9,ECART[i]+EJ[k]),[c,t]=accord(e),h=HO[i]*f,dv=(dir[i]+180+k*20)%360;
 const H=[['MF-WAM',0,0,0],['ECMWF',.3,.4,4],['GFS',-.5,-.8,-9],['EWAM',.5,.6,7],['GWAM',-.2,-.3,-5]].map(([n,a,b,d])=>n==='EWAM'&&k>3?[n]:[n,h*(1+e*a),Math.round(PE[i]+b*(1+e*2)),ROSE[Math.round((HD+d*(1+e))/22.5)%16]]);
 const V=[['ECMWF',-.2,-6],['GFS',.45,15],['AROME HD',.1,3],['AROME',0,0],['ARPEGE',.2,8]].filter(v=>v[0][0]!=='A'||k<2||v[0]==='ARPEGE'&&k<4).map(([n,a,d])=>[n,Math.max(1,Math.round(wind[i]*(1+(.25+e)*a))),ROSE[Math.round(((dv+d+360)%360)/22.5)%16]]);
 const ec=l=>{const v=l.filter(x=>x[1]).map(x=>x[1]);return Math.max(...v)-Math.min(...v);},u=UN[un][0];
 $('mf').innerHTML=`<h3>Modèles · ${H0+i} h<u id="mx">✕</u></h3><div class="js">${JOURS.map((j,q)=>`<div data-j="${q}" class="${q===k?'on':''}">${q?j[0].split(' ')[0]:'Auj.'}<b>${j[0].split(' ')[1]}</b></div>`).join('')}</div><div class="ac"><i style="background:${c}"></i>${t}</div><h4>Houle<span>écart ${vg(ec(H))} m</span></h4>${H.map(v=>`<p>${v[0]}<b>${v[1]?vg(v[1])+' m · '+v[2]+' s · '+v[3]:'—'}</b></p>`).join('')}<h4>Vent<span>écart ${uv2(ec(V))} ${u}</span></h4>${V.map(v=>`<p>${v[0]}<b>${uv2(v[1])} ${u} ${v[2]}</b></p>`).join('')}`;}
function ui(){''')
rep("$('g').innerHTML='<g transform","pastille(i);$('g').innerHTML='<g transform")
rep("const card=$('card');","""const card=$('card');
// La pastille garde son toucher pour elle : ni l'heure ni la caméra ne bougent. Le défilement s'arrête pendant la lecture, puis reprend.
{let avantM=false;const ferme=()=>{$('mod').hidden=true;$('essai').style.visibility='';lire2(avantM);},lire2=x=>{auto=x;$('jour').textContent=x?'Pause':'Faire défiler la journée';};
 for(const n of['pointerdown','pointermove','pointerup','touchstart'])$('pas').addEventListener(n,e=>e.stopPropagation());
 $('pas').onclick=()=>{avantM=auto;lire2(false);modJ=0;modeles();$('mod').hidden=false;$('essai').style.visibility='hidden';};
 $('mod').onclick=e=>{if(e.target===$('mod')||e.target.id==='mx')return ferme();const j=e.target.closest('[data-j]');if(j){modJ=+j.dataset.j;modeles();}};}""")
open('src.html','w').write(s)
