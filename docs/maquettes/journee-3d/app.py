# La scène 3D pour l'appli : le ciel, la mer, le sable et le surfeur de la maquette, sans les textes.
# L'appli envoie les vraies prévisions avec maj(...) et l'heure choisie avec heure(h).
# Usage : python3 -I app.py src.html sky_rain.webp sortie.html
import base64,re,sys
s=open(sys.argv[1]).read()
def entre(a,b):
    i=s.index(a); return s[i:s.index(b,i)]
pluie='data:image/webp;base64,'+base64.b64encode(open(sys.argv[2],'rb').read()).decode()
tete='''<!doctype html><html><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><style>
html,body{margin:0;height:100%;overflow:hidden;background:#0d1a22}canvas,#rain{position:absolute;left:0;top:0;width:100%}
#mer{height:100%;opacity:0;transition:opacity .5s}#rain{height:100%;overflow:hidden;opacity:0}
#rain div{position:absolute;left:-20%;top:-10%;width:140%;height:120%;background:url(__PLUIE__);animation:r linear infinite;transform:skewX(-11deg)}
#rain div:nth-child(1){background-size:140px 206px;animation-duration:.75s;--h:206px;opacity:.75}
#rain div:nth-child(2){background-size:88px 130px;animation-duration:.62s;--h:130px;opacity:.5}
@keyframes r{from{background-position:0 0}to{background-position:0 var(--h)}}
</style></head><body><canvas id="sky"></canvas><canvas id="mer"></canvas><div id="rain"><div></div><div></div></div><script>
const Q=new URLSearchParams(location.search),$=i=>document.getElementById(i),App=window.App||{pret(){},souci(){}};
const H0=0,N=24,nul=v=>Array(N).fill(v);
// Une journée neutre en attendant celle de l'appli.
let cover=nul(30),rain=nul(0),wind=nul(8),dir=nul(280),HO=nul(1.2),PE=nul(10),RISE=8,SET=19,FA=278,MAR=[];
let hour=12,shown=12;
// La carte fait 868 unités de large ; sa hauteur suit la place que l'appli lui donne, l'horizon reste à la même proportion.
let HC=698,S=375;const mesure=()=>{HC=868*Math.max(60,innerHeight)/Math.max(60,innerWidth);S=HC*375/698;$('sky').style.height=(S+11)/HC*100+'%';};mesure();
const niveau=h=>{const k=MAR.findIndex(m=>m[0]>h);if(k<1)return .5;const [a,u]=MAR[k-1],[b,v]=MAR[k];return u+(v-u)*(.5-.5*Math.cos(Math.PI*(h-a)/(b-a)));};
const at=(a,h)=>{const i=Math.max(0,Math.min(N-1,h-H0)),k=Math.min(N-2,i|0);return a[k]+(a[k+1]-a[k])*(i-k)};
'''.replace('__PLUIE__',pluie)
ciel=entre("const cv=$('sky')","function tint()")
dess=entre("function draw(t){gl.viewport(0,0,cv.width","// Les nuages suivent")
vit=entre("const allure=","// Hauteur au moment")
cas=entre("const casse=","let houle=")
mer=entre("// ---- La mer 3D ----","// La mer à chaque image")
j=''.join([ciel,dess,vit,cas]);
def rep(t,a,b,n=1):
    assert t.count(a)==n,(a,t.count(a)); return t.replace(a,b)
j=rep(j,"cv.height=193*q|0","cv.height=Math.max(40,193*q*(S+11)/386|0)")
j=rep(j,"(X(shown)-14)/868",".29+.48*(shown-RISE)/(SET-RISE)"); j=rep(j,"tint();}","}")
# Vent selon l'orientation de la plage : la droite de l'écran est à +90° du regard.
j=rep(j,"r=dir[i]*Math.PI/180;vx[i]=v*Math.cos(r);vz[i]=-v*Math.sin(r);","r=(dir[i]-FA)*Math.PI/180;vx[i]=v*Math.sin(r);vz[i]=v*Math.cos(r);")
j=rep(j,"const wv","const wv") if "const wv" in j else j
j+="let houle=1.2,periode=10,vents1=wind.slice();\nlet off=[3,2];const pousse=(dt,dh)=>{const k=dt+1.6*dh;off[0]+=at(vx,shown)*k;off[1]+=at(vz,shown)*k;};\n"
mer=rep(mer,"[Math.cos((D-8)*r),Math.cos((D-98)*r)];})","[Math.cos((D-FA+270)*r),Math.cos((D-FA+180)*r)];})")
mer=rep(mer,"const DV=dir.map(","let DV;const vise=()=>DV=dir.map(").replace("Math.cos((D-FA+180)*r)];});","Math.cos((D-FA+180)*r)];});vise();")
# Le sable seul : depuis le bord on ne voit ni la photo, ni les maisons, ni les arbres.
i=mer.index("const bVS=");k=mer.index("const PHOTO=");mer=mer[:i]+mer[k:]
i=mer.index("const PHOTO=");k=mer.index("// Embruns :");mer=mer[:i]+'''const landFS=`precision highp float;varying vec2 P;varying float Y;uniform vec3 JR;void main(){
  vec3 c=vec3(.66,.58,.46)*vec3(.93,.91,.88);
  vec3 sable=vec3(.70,.61,.48)*(.93+.10*sin(P.y*.55+2.*sin(P.x*.05))*sin(P.x*.021+P.y*.13));
  c=mix(c,sable,smoothstep(-34.,-16.,P.y));
  gl_FragColor=vec4(c*mix(vec3(1.),vec3(.66,.67,.70),smoothstep(-14.,2.,P.y))*JR,1.);}`;
'''+mer[k:]
i=mer.index("const G=__GEO__");k=mer.index("const EN=24000");mer=mer[:i]+"const landG=grid(lin(-420,420,3),lin(-60,150,3)),terr=buf(new Float32Array(9).fill(-.3));\n"+mer[k:]
i=mer.index("// Le repère : un trait");k=mer.index("// Le surfeur : assis");mer=mer[:i]+mer[k:]
mer=rep(mer,"let sea,emb,sim,pin,surfeur,land,bati,trees,pret=false","let sea,emb,sim,surfeur,land,pret=false")
i=mer.index("const HC=698");k=mer.index("// Chaque repère se pose");cam=mer[i:k]
cam=rep(cam,"const HC=698,FY=1700/349,eye=[10,7.5,-54],yaw=.06,pitch=Math.atan((S-HC/2)/(HC/2*FY));","const eye=[10,7.5,-54],yaw=.06;let FY,MV;function vise3d(){FY=3400/HC;const pitch=Math.atan((S-HC/2)/1700);")
cam=rep(cam,"const MV=(()=>","MV=(()=>"); cam=rep(cam,"return M;})();","return M;})();}vise3d();")
k2=mer.index("const comps=");mer=mer[:i]+cam+mer[k2:]
mer=rep(mer,"stage.getBoundingClientRect().width/896*","innerWidth/868*")
i=mer.index("$('dos').style.transform");k=mer.index("gl.clearColor(0,0,0,0)",i);mer=mer[:i]+mer[k:]
i=mer.index(" sol(bati);");k=mer.index(" gl.enable(3042);gl.blendFuncSeparate");mer=mer[:i]+mer[k:]
mer=rep(mer,"gl.activeTexture(33984);gl.bindTexture(3553,tex);gl.uniform1i(U('img'),0);","")
i=mer.index(" clean();gl.disable(2929);const U=reg(pin");k=mer.index(" gl.depthMask(true);}",i);mer=mer[:i]+mer[k:]
i=mer.index("try{const j=localStorage");k=mer.index("async function demarre");mer=mer[:i]+mer[k:]
i=mer.index("await pas('photo de la plage'");k=mer.index("await pas('calcul des vagues'");mer=mer[:i]+"await pas('plage',()=>{land=prog(landVS,landFS);});"+mer[k:]
mer=rep(mer,"await pas('repères',()=>{pin=prog(pVS,pFS);surfeur=prog(sVS,sFS);});","await pas('surfeur',()=>{surfeur=prog(sVS,sFS);});")
# Le surfeur est retiré (demande du propriétaire, 29 décembre).
i=mer.index("// Le surfeur : assis");k=mer.index("let sea,emb,sim,surfeur");mer=mer[:i]+mer[k:]
mer=rep(mer,"sim,surfeur,land","sim,land")
i=mer.index("{if(!banc)lisBancs");i=mer.rindex(" if(",0,i);k=mer.index(" gl.depthMask(true);}",i);mer=mer[:i]+mer[k:]
mer=rep(mer,"await pas('surfeur',()=>{surfeur=prog(sVS,sFS);});","")
mer=rep(mer,"ecrit('contexte 3D perdu');","App.souci('contexte 3D perdu');")
mer=rep(mer,"console.log(gl.getProgramInfoLog(p))","(console.log(gl.getProgramInfoLog(p)),App.souci('programme'))")
mer=rep(mer,"return{draw,demarre,","return{draw,demarre,vise,vise3d,")
fin='''let lastT=0,som=0,nb=0,n=0,calme=0,plafond=1,pose=true;
function cale(){shown=hour;houle=at(HO,shown);periode=at(PE,shown);vents1=wind.slice();}
// La journée de l'appli. Nouveau jour ou nouveau spot : on s'y met d'un coup, sinon tout glisse en douceur.
window.maj=d=>{const neuf=d.cle!==window.cle;window.cle=d.cle;cover=d.cover;rain=d.rain;wind=d.wind;dir=d.dir;HO=d.h;PE=d.p;RISE=d.lever;SET=d.coucher;FA=d.face;MAR=d.maree;vents();M.vise();if(neuf){hour=d.heure;cale();}};
window.heure=h=>{hour=h;};
addEventListener('resize',()=>{mesure();taille();M.vise3d();});
function loop(ms){const dt=Math.min(ms-lastT,200);if(ms-lastT>1500)som=nb=0;lastT=ms;
 som+=dt;if(++nb>=20||som>1200){const m=som/nb;if(m>34){if(calme<4)plafond=Math.max(.4,M.q*.95);if(M.q>.4)M.moins(.82);else if(q>.5){q=Math.max(.5,q*.82);taille();}calme=0;}else if(m<22&&++calme>2&&M.q<plafond){M.plus();calme=0;}som=nb=0;}
 const e=1-Math.exp(-dt/260),av=shown,e2=1-Math.exp(-dt/400);shown+=(hour-shown)*e;houle+=(at(HO,shown)-houle)*e2;periode+=(at(PE,shown)-periode)*e2;for(let i=0;i<N;i++)vents1[i]+=(wind[i]-vents1[i])*e;
 pousse(dt/1000,shown-av);if(n%2===0)draw(ms/1000);M.draw(ms/1000);if(++n===40){M.ecrit('PRÊT, '+M.w);App.pret();}requestAnimationFrame(loop);}
cv.addEventListener('webglcontextlost',e=>{e.preventDefault();App.souci('ciel perdu');});
addEventListener('error',e=>App.souci(String(e.message)));
if(Q.has('essai'))maj(JSON.parse(Q.get('essai')));
draw(3);M.demarre().then(()=>{$('mer').style.opacity=1;requestAnimationFrame(loop);});
</script></body></html>
'''
out=tete+j+mer+fin
out=out.replace("Q.has('h')","false").replace("+Q.get('t')||0","0")
for m in re.findall(r"wv\(i\)",out): out=out.replace("wv(i)","wind[i]")
open(sys.argv[3],'w').write(out); print(len(out))
