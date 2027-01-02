# La scène 3D pour l'appli : le ciel, la mer, la pluie et les villes de la maquette, sans les textes (l'appli les pose par-dessus).
# L'appli envoie la journée avec maj(...), l'heure avec heure(h), le zoom avec zoom(v) (0 ciel, 1 dune, 2 bord), pivote en vue du ciel avec tourne(radians) et longe la côte avec longe(d) puis elan(v).
# Usage : python3 -I app.py src.html dossier_assets
import base64,json,os,re,sys
s=open(sys.argv[1]).read();S=sys.argv[2];ICI=os.path.dirname(os.path.abspath(sys.argv[1]))
def entre(a,b):
    i=s.index(a); return s[i:s.index(b,i)]
def rep(t,a,b,n=1):
    assert t.count(a)==n,(a[:90],t.count(a)); return t.replace(a,b)
def coupe(t,a,b,c=''):
    i=t.index(a);j=t.index(b,i);return t[:i]+c+t[j:]
uri=lambda f:'data:image/webp;base64,'+base64.b64encode(open(os.path.join(ICI,f),'rb').read()).decode()
tete='''<!doctype html><html><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><style>
html,body{margin:0;height:100%;overflow:hidden;background:#0d1a22}canvas{position:absolute;left:0;top:0;width:100%}
#mer{height:100%;opacity:0;transition:opacity .5s}#rain{height:100%;visibility:hidden}
#oy{height:100%}
</style></head><body><canvas id="sky"></canvas><canvas id="mer"></canvas><canvas id="rain"></canvas><canvas id="oy"></canvas><script>
const Q=new URLSearchParams(location.search),$=i=>document.getElementById(i),App=window.App||{pret(){},souci(m){console.log('SOUCI',m)}};
const H0=0,N=24,nul=v=>Array(N).fill(v),VILLES={};
// Une journée neutre en attendant celle de l'appli.
let cover=nul(30),rain=nul(0),wind=nul(8),gust=nul(12),dir=nul(280),HO=nul(1.2),PE=nul(10),RISE=8,SET=19,FA=278,MAR=[];
let hour=12,shown=12,long=()=>{},elan=()=>{};
window.__levre=true;const SR={on:false};let cap=0,tour=0,tourV=0;const card={style:{}};
// La carte fait 868 unités de large ; sa hauteur suit la place que l'appli lui donne, l'horizon reste à la même proportion.
let HC=698,S=375;const mesure=()=>{HC=868*Math.max(60,innerHeight)/Math.max(60,innerWidth);S=HC*375/698;$('sky').style.height=(S+11)/HC*100+'%';};mesure();
const niveau=h=>{const k=MAR.findIndex(m=>m[0]>h);if(k<1)return .5;const [a,u]=MAR[k-1],[b,v]=MAR[k];return u+(v-u)*(.5-.5*Math.cos(Math.PI*(h-a)/(b-a)));};
const at=(a,h)=>{const i=Math.max(0,Math.min(N-1,h-H0)),k=Math.min(N-2,i|0);return a[k]+(a[k+1]-a[k])*(i-k)};
'''
ciel=entre("const cv=$('sky')","function tint()")
pluie=entre("// Une seule petite toile","function draw(t){gl.viewport(0,0,cv.width").replace('__AVERSE__',uri('pluie_averse.webp')).replace('__BATTANTE__',uri('pluie_battante.webp'))
dess=entre("function draw(t){gl.viewport(0,0,cv.width","// Les nuages suivent")
vit=entre("const allure=","// Hauteur au moment")
cas=entre("const ecart=(dx,k,c)","let houle=")
mer=entre("const M=(()=>{","/* ---- Choix du jour dans la semaine ---- */")
pluie=rep(pluie,"-a.y*349.","-a.y*hy");pluie=rep(pluie,"attribute vec2 a;varying vec2 p;void","attribute vec2 a;uniform float hy;varying vec2 p;void")
pluie=rep(pluie,"868*stage.getBoundingClientRect().width/(window.__zoom||1)/896*","innerWidth*");pluie=rep(pluie,"Math.round(w*698/868);if(c.width!==w)","Math.round(w*HC/868);if(c.width!==w||c.height!==h)")
pluie=rep(pluie,"g.uniform2f(g.getUniformLocation(P,'inc')","g.uniform1f(g.getUniformLocation(P,'hy'),HC/2);g.uniform2f(g.getUniformLocation(P,'inc')")
j=ciel+pluie+dess+vit+cas
j=rep(j,"cv.height=193*q|0","cv.height=Math.max(40,193*q*(S+11)/386|0)")
j=rep(j,"(X(shown)-14)/868",".29+.48*(shown-RISE)/(SET-RISE)");j=rep(j,"tint();}","}")
j+="let houle=1.2,periode=10,vents1=wind.slice();\nlet off=[3,2];const pousse=(dt,dh)=>{const k=dt+1.6*dh;off[0]+=at(vx,shown)*k;off[1]+=at(vz,shown)*k;};\n"
# --- La mer et la terre ---
mer=coupe(mer,"// Le repère : un trait","/* notre vague + lèvre : 1)")
mer=rep(mer,"sim,pin,surfeur,land","sim,land")
mer=rep(mer,"const HC=698;let FY","let FY")
# L'horizon est à 29 % de la scène en vues Dune et Bord (règle de la maquette, scène de 566 unités) ; en vue du ciel il sort par le haut.
mer=rep(mer,"hor=m[4]-190*bas;FY=m[5]*(1-.22*bas);","{const h0=m[4]-190*bas,w=Math.max(0,Math.min(1,zc));hor=(w*.29*566+(1-w)*(h0-128))*HC/566;}FY=m[5]*(1-.22*bas)*698/HC;")
mer=rep(mer,"'translateY('+(hor-S+(S-hor)*.035).toFixed(1)+'px)'","'translateY('+((hor-S+(S-hor)*.035)*innerWidth/868).toFixed(1)+'px)'")
mer=coupe(mer,"const li=$('lieu')","const n=Math.round(za)")
mer=rep(mer,"const n=Math.round(za);if(n!==nomV){nomV=n;$('vue').textContent=VUES[n][0];}","")
mer=coupe(mer,"$('vue').onpointerdown","const ecran=(x,z)")
i=mer.index("const ecran=(x,z)");k=mer.index("const comps=");mer=mer[:i]+mer[k:]
mer=rep(mer,"Math.min(2,Math.max(0,v))","Math.min(2,Math.max(landG&&landG.photo?0:1,v))")
# Sans photo du spot, il ne reste que le sable devant l'œil, et pas de vue du ciel.
mer=rep(mer,"uniform sampler2D grain;uniform vec3 JR,HZ,eye;","uniform sampler2D grain;uniform vec3 JR,HZ,eye;uniform float PH;")
mer=rep(mer,"smoothstep(-448.,-430.,P.y);","smoothstep(-448.,-430.,P.y)*PH;")
mer=rep(mer,"function ville(G,im){if(landG)for(const b of[landG.vb,landG.ub,landG.gb,landG.ib,terr,bpos,bsh,tpos,tcol])gl.deleteBuffer(b);","""function ville(G,im){if(landG)for(const b of[landG.vb,landG.ib,terr,bpos,bsh,tpos,tcol])if(b)gl.deleteBuffer(b);
 if(!G){landG=grid(lin(-1100,1100,3),lin(-60,150,3));terr=buf(new Float32Array(9).fill(-.3));bpos=bsh=tpos=tcol=null;bn=tn=0;cx=vx=dec=0;if(za<1)zc=za=1;return;}""")
mer=rep(mer,"tn=tP.length/3;upload(tex,im);cx=vx=dec=0;$('ln').textContent=G.nom;","tn=tP.length/3;landG.photo=true;upload(tex,im);cx=vx=dec=0;")
i=mer.index("let villeK=null;");k=mer.index("async function demarre(){");mer=mer[:i]+"""// La photo nette n'est demandée que si le sol se voit (vue du ciel, ou en y montant) : sinon ce serait des données pour rien.
let repere=null;const reclame=()=>{if(repere&&repere[0]===villeK&&vz3<.99&&App.ville){App.ville(...repere);repere=null;}};
let villeK;async function choisis(k){if(k===villeK)return;villeK=k;if(!VILLES[k]&&k)await new Promise(r=>{const x=document.createElement('script');x.onload=x.onerror=r;x.src='villes/'+k+'.js';document.head.append(x);});
 const V=VILLES[k];if(!V){if(villeK===k){ville(null);zoomer(vz3);}return;}const im=new Image();await new Promise(r=>{im.onload=im.onerror=r;im.src=V.img;});if(villeK!==k)return;ville(V,im);for(const x in VILLES)delete VILLES[x];zoomer(vz3);repere=V.cadre?[k,JSON.stringify(V.cadre)]:null;reclame();}
// La photo nette de la ville ouverte, téléchargée et redressée par l'appli : elle remplace l'embarquée, rien d'autre ne change.
window.nette=(k,src)=>{const im=new Image();im.onload=()=>{if(k===villeK&&landG&&landG.photo)upload(tex,im);};im.src=src;};
let vz3=1;const zoom=v=>{vz3=v;zoomer(v);reclame();};
"""+mer[k:]
mer=rep(mer,"await choisis(Q.get('ville')||'montalivet');","await choisis('');")
mer=rep(mer,"return{draw,demarre,choisis,","return{draw,demarre,choisis,zoom,vise,za:()=>za,")
mer=rep(mer,"gl.uniform1i(U('img'),0);","gl.uniform1i(U('img'),0);gl.uniform1f(U('PH'),landG.photo?1:0);")
mer=rep(mer,"if(zc<=.4){sol(bati);","if(zc<=.4&&bn){sol(bati);");mer=rep(mer," sol(trees);"," if(tn){sol(trees);");mer=rep(mer,"gl.drawArrays(4,0,tn);}","gl.drawArrays(4,0,tn);}}")
mer=rep(mer,"stage.getBoundingClientRect().width/(window.__zoom||1)/896*","innerWidth/868*")
i=mer.index("$('dos').style.transform") if "$('dos').style.transform" in mer else -1
if i>=0: k=mer.index("gl.clearColor(0,0,0,0)",i);mer=mer[:i]+mer[k:]
i=mer.index(" clean();gl.disable(2929);const U=reg(pin");k=mer.index(" gl.depthMask(true);}",i);mer=mer[:i]+mer[k:]
if "lisBancs" in mer:
    i=mer.index("lisBancs");i=mer.rindex(" if(",0,i);k=mer.index(" gl.depthMask(true);}",i);mer=mer[:i]+mer[k:]
mer=coupe(mer,"try{const j=localStorage","let villeK;")
mer=re.sub(r"await pas\('repères',\(\)=>\{.*?\}\);","",mer)
mer=rep(mer,"if(P.y<-60.) c=","if(P.y<-60.&&PH>.5) c=")
mer=rep(mer,"ecrit('contexte 3D perdu');","App.souci('contexte 3D perdu');")
mer=rep(mer,"console.log(gl.getProgramInfoLog(p))","(console.log(gl.getProgramInfoLog(p)),App.souci('programme'))")
i=mer.index("/* nuages photo */");k=mer.index("/* oyats : photo");mer=mer[:i]+mer[k:]
mer=rep(mer,"const c=$('oy'),sea=$('sea'),sc=$('scene');if(!c||!OY.complete)return;const g=c.getContext('2d');g.setTransform(1,0,0,1,0,0);g.clearRect(0,0,868,698);","const c=$('oy');if(!c||!OY.complete)return;const ow=Math.round(868*Math.min(1.25,innerWidth*Math.min(devicePixelRatio||1,2)/868)),K=ow/868,oh=Math.round(HC*K);if(c.width!==ow||c.height!==oh){c.width=ow;c.height=oh;}const g=c.getContext('2d');g.setTransform(1,0,0,1,0,0);g.clearRect(0,0,ow,oh);")
mer=rep(mer,"const bas=sc.offsetHeight-(parseFloat(sea.style.top)||0),el=elev","const bas=HC,el=elev")
mer=rep(mer,"g.setTransform(1,0,0,1,0,0);g.globalAlpha=op;","g.setTransform(K,0,0,K,0,0);g.globalAlpha=op;")
mer=rep(mer,"g.setTransform(m,0,p*ky,ky,x+x0+p*y0,y-y0);","g.setTransform(m*K,0,p*ky*K,ky*K,(x+x0+p*y0)*K,(y-y0)*K);")
mer=rep(mer,"setInterval(oyats,40);","")
mer=rep(mer,"return{draw,demarre,","return{draw,oyats,demarre,")
# La photo du sol : 4096 si possible, couleurs pleines, filtrage anisotrope.
i=mer.index("function upload(tx,im){");k=mer.index("gl.texParameteri(3553,10243,33071);}",i)+len("gl.texParameteri(3553,10243,33071);}")
mer=mer[:i]+'''function upload(tx,im){gl.bindTexture(3553,tx);const c=document.createElement('canvas'),gros=im.width>2048&&gl.getParameter(3379)>=4096;
  const essai=(w,h)=>{c.width=w;c.height=h;c.getContext('2d').drawImage(im,0,0,w,h);gl.getError();gl.texImage2D(3553,0,6407,6407,5121,c);return !gl.getError();};
  // 4096 de large seulement si le téléphone l'accepte (et la photo le mérite), sinon 2048 ; couleurs pleines, netteté en vue rasante.
  if(!(gros&&essai(4096,im.height>1024?2048:1024)))essai(2048,1024);c.width=c.height=1;gl.generateMipmap(3553);gl.texParameteri(3553,10241,9987);gl.texParameteri(3553,10242,33071);gl.texParameteri(3553,10243,33071);
  const an=gl.getExtension('EXT_texture_filter_anisotropic');an&&gl.texParameterf(3553,an.TEXTURE_MAX_ANISOTROPY_EXT,8);}'''+mer[k:]
# Point de vue propre à chaque plage : décalage le long de la côte (m) et hauteur de l'œil en vue Dune (yeux.json, par spot).
yeux=json.load(open(os.path.join(ICI,'yeux.json')))
mer=rep(mer,"const DECAL={soulac:-25};","const YEUX="+json.dumps(yeux,separators=(',',':'))+",vueDe=j=>{const v=VUES[j][1](),y=YEUX[villeK];if(j===1&&y){v[1]=y[1];v[5]=42/y[1];}return v;};")
mer=rep(mer,"a=VUES[i][1](),b=VUES[i+1][1]()","a=vueDe(i),b=vueDe(i+1)")
mer=rep(mer,"(DECAL[villeK]||0)","((YEUX[villeK]||[0])[0])")
# Vue du ciel : la côte file vers le haut à gauche (tour 1,4), le village et la forêt derrière. Quand la scène est basse, l'horizon
# remonte (VUES[0][4] de 120 à 212 unités de haut sur 398 de large, jusqu'à -200 à 150) pour garder le front de mer. Le doigt pivote.
mer=rep(mer,"const YEUX=","let enHaut=false;const TOUR=-1.4,YEUX=")
mer=rep(mer,"const v=VUES[j][1](),y=YEUX[villeK];","const v=VUES[j][1](),y=YEUX[villeK];if(j===0&&villeK==='montalivet')v[4]=-200+320*Math.min(1,Math.max(0,(innerHeight*398/Math.max(60,innerWidth)-150)/62));")
mer=rep(mer,"if(za>.5)tourV=Math.round(tour/6.28319)*6.28319;","{const ciel=za<=.5&&(villeK||true);if(!ciel)tourV=Math.round(tour/6.28319)*6.28319;else if(enHaut!==ciel)tourV=Math.round(tour/6.28319)*6.28319+(villeK==='montalivet'?TOUR:0);enHaut=ciel;}")
fin='''let lastT=0,som=0,nb=0,n=0,calme=0,plafond=1;
function cale(){shown=hour;houle=at(HO,shown);periode=at(PE,shown);vents1=wind.slice();}
// La journée de l'appli. Nouveau jour ou nouveau spot : on s'y met d'un coup, sinon tout glisse en douceur.
window.maj=d=>{const neuf=d.cle!==window.cle;window.cle=d.cle;cover=d.cover;rain=d.rain;wind=d.wind;gust=d.raf||d.wind.map(v=>v*1.4);dir=d.dir;HO=d.h;PE=d.p;RISE=d.lever;SET=d.coucher;FA=d.face;MAR=d.maree;vents();M.vise();if(neuf){hour=d.heure;cale();}demande=d.ville||'';if(prete)M.choisis(demande);};
let demande='',prete=false;
window.heure=h=>{hour=h;};window.tourne=a=>{if(M.za()<.3)tourV-=a;};window.zoom=v=>M.zoom(v);window.longe=d=>{elan(0);long(d);};window.lance=v=>elan(v);
addEventListener('resize',()=>{mesure();taille();n+=n%2;});
function loop(ms){const dt=Math.min(ms-lastT,200);if(ms-lastT>1500)som=nb=0;lastT=ms;
 som+=dt;if(++nb>=20||som>1200){const m=som/nb;if(m>34){if(calme<4)plafond=Math.max(.4,M.q*.95);if(M.q>.4)M.moins(.82);else if(q>.5){q=Math.max(.5,q*.82);taille();n+=n%2;}calme=0;}else if(m<22&&++calme>2&&M.q<plafond){M.plus();calme=0;}som=nb=0;}
 const e=1-Math.exp(-dt/260),av=shown,e2=1-Math.exp(-dt/400);shown+=(hour-shown)*e;houle+=(at(HO,shown)-houle)*e2;periode+=(at(PE,shown)-periode)*e2;for(let i=0;i<N;i++)vents1[i]+=(wind[i]-vents1[i])*e;
 pousse(dt/1000,shown-av);if(n%2===0)draw(ms/1000);else M.oyats();M.draw(ms/1000);pluie(ms/1000);if(++n===40){M.ecrit('PRÊT, '+M.w);App.pret();}requestAnimationFrame(loop);}
cv.addEventListener('webglcontextlost',e=>{e.preventDefault();App.souci('ciel perdu');});
addEventListener('error',e=>App.souci(String(e.message)));
if(Q.has('essai')){const d=JSON.parse(Q.get('essai'));maj(d);if(d.zoom!==undefined)zoom(d.zoom);}
draw(3);M.demarre().then(()=>{prete=true;M.choisis(demande);$('mer').style.opacity=1;requestAnimationFrame(loop);});
</script></body></html>
'''
out=tete+j+mer+fin
out=out.replace("Q.has('h')","false").replace("+Q.get('t')||0","0").replace("+Q.get('x')||0","0").replace("wv(i)","wind[i]")
os.makedirs(S+'/villes',exist_ok=True);open(S+'/mer3d.html','w').write(out)
print(len(out))
for x in("stage","$('card","card.","$('dos","surf'","H0+N-1","vz3"): print(x,out.count(x),end=' | ')
