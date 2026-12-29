# Assemble le ciel (maquette « ciel-heure ») et la mer 3D (maquette « montalivet-3d ») dans la carte de l'appli.
import sys
C,V=sys.argv[1:3]
s=open(C).read(); v=open(V).read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a,s.count(a)); s=s.replace(a,b)
def cut(a,b): # texte de la mer entre deux repères
    i=v.index(a); return v[i:v.index(b,i)]
rep("<title>Le ciel à l'heure choisie</title>","<title>Houle et vent posés dans le décor</title>")
rep('#sky{left:0;top:0;width:868px;height:668px}','#sky{left:0;top:0;width:868px;height:506px}#mer{left:0;top:0;width:868px;height:912px}#g,#haut,.rep{z-index:2}#g{z-index:1}')
rep('#rain{left:0;top:0;width:868px;height:668px;','#rain{left:0;top:0;width:868px;height:912px;')
a=s.index('#pill{'); b=s.index('.mot{',a)
s=s[:a]+'''#haut{left:8px;top:8px;width:852px;height:320px;--n:255,154,31}
#haut>*{position:absolute;white-space:nowrap;text-shadow:0 2px 5px #000a,0 0 2px #0009}
#vent{left:0;right:0;top:120px;text-align:center;font-size:54px;font-weight:700}#vent small{font-size:30px;font-weight:600}#vent svg{vertical-align:-6px;margin-right:14px}
.rep{transform:translateX(-50%);background:rgba(8,16,24,.62);border:5px solid rgb(var(--n));box-shadow:0 0 0 4px #05090e;border-radius:22px;padding:6px 20px 8px;text-align:center;white-space:nowrap;--n:255,154,31}
.rep span{display:block;font-size:22px;color:#e3eaf0;line-height:26px}.rep b{font-size:48px;line-height:50px}.rep b small{font-size:28px;font-weight:600}
'''+s[b:]
rep('.mot{left:22px;top:23px;border:2px solid #ffffff3a;','.mot{left:14px;top:12px;border:2px solid #ffffff5a;background:#08101855;')
rep('.met{right:44px;top:24px;','.met{right:18px;top:14px;'); rep('.ph{left:22px;top:70px;','.ph{left:16px;top:62px;')
rep('<canvas id="sky"></canvas>','<canvas id="sky"></canvas><canvas id="mer"></canvas>')
rep('<div id="pill">','<div id="haut">')
a=s.index('<div class="lb" style="left:140px">'); b=s.index('<svg id="w"',a)
s=s[:a]+'<div id="vent"></div>\n'+s[b:]
rep('style="left:0px;top:222px"' if 'style="left:0px;top:222px"' in s else 'style="left:0;top:222px"></svg></div></div>','''style="left:0;top:184px"></svg></div>
<div class="rep" id="rH"><span>Houle · <i id="kj" style="font-style:normal"></i> kJ</span><b><i id="vH" style="font-style:normal"></i> <small>m</small> <svg width="34" height="30" viewBox="-17 -15 34 30"><path transform="rotate(115)" d="M0-16L11 14 0 7-11 14Z" fill="#fff"/></svg></b></div>
<div class="rep" id="rT"><span>Période</span><b><i id="vT" style="font-style:normal"></i> <small>s</small></b></div></div>''')
# essais
rep('<div id="essai"><b>Essai de la note</b>','<div id="essai"><b>Essai de la houle</b> <output id="oH"></output><input id="iH" type="range" min="0.4" max="5" step="0.2" value="2"><b>Essai de la période</b> <output id="oT"></output><input id="iT" type="range" min="6" max="18" step="1" value="13"><b>Essai de la note</b>')
rep('<output>vent du jour</output><input type="range"','<output id="oW">vent du jour</output><input id="iW" type="range"')
rep("document.querySelector('#essai input').oninput","$('iW').oninput"); rep("document.querySelector('#essai output').textContent","$('oW').textContent")
rep("1795*k+215+'px'","1795*k+370+'px'")
# vent dans le ciel
a=s.index("$('mW').innerHTML="); b=s.index('\n',a)
s=s[:a]+"""const wc=[0,5,6,7].includes(i)?'#ffd83b':'#ff9a1f';$('vent').innerHTML=`<svg width="50" height="54" viewBox="-20 -22 40 44"><path transform="rotate(${dir[i]})" d="M0-20L14 18 0 9-14 18Z" fill="${wc}" stroke="#0a141c" stroke-width="3" paint-order="stroke"/></svg>${names[Math.round(from/45)%8]} ${wv(i)} <small>km/h</small> <small>raf. ${force===null?gust[i]:Math.round(force*1.4)}</small>`;"""+s[b:]
rep('const S=668; // la ligne d\'eau','const S=500; // l\'horizon')
a=s.index(' g.push(`<path d="${swell}V912H14Z" fill="url(#pe)"/>'); b=s.index('\n',a); s=s[:a]+s[b+1:]
rep("$('pill').style","$('haut').style"); rep("const note=i=>{","const note=i=>{noteC=NOTES[i][1].split(',').map(x=>x/255);for(const r of ['rH','rT'])$(r).style.setProperty('--n',NOTES[i][1]);")
rep("const card=$('card');let down","const card=$('card');let down")
rep("// Couleurs exactes","let noteC=[1,.6,.12];\n// Couleurs exactes")
rep('cv.height=334*q|0','cv.height=253*q|0')
# la mer
K='''// ---- La mer 3D ----
const M=(()=>{const cv=$('mer'),gl=cv.getContext('webgl',{antialias:false,alpha:true,preserveDrawingBuffer:Q.has('h')});
'''+cut('const NOISE=`','const landVS=')+cut('// Embruns : chaque','let sea,land')+cut('function grid(','const wideG=')+'''for(const g of [nearG,seaG]){'''+cut('const nx=g.xs.length','const G=__GEO__')+cut('const buf=d=>','const gx=')+cut('const EN=24000','const img=new')+'''
// Le repère : un trait qui part de la surface. Son pied monte et descend avec la vague (relue dans l'image du calcul).
const pVS=`attribute vec2 k;uniform mat4 m;uniform vec2 a,u,px;uniform float top,ty;varying vec2 q;varying float Tq;${LIT}
void main(){float y=un(A(u).xy)*60.;vec4 c=m*vec4(a.x,y,a.y,1.);vec2 b=c.xy/c.w;q=k;Tq=ty;
 gl_Position=vec4(ty<.5?vec2(b.x+k.x*px.x*4.5,mix(b.y,top,k.y*.5+.5)):b+k*px*(ty<1.5?vec2(46.,15.):vec2(17.)),0.,1.);}`;
const pFS=`precision mediump float;varying vec2 q;varying float Tq;uniform vec3 col;void main(){float r=length(q);vec4 c;
 if(Tq<.5){c=abs(q.x)<.5?vec4(1.):vec4(.02,.04,.06,.85);}
 else if(Tq<1.5){float o=smoothstep(.62,.72,r)*(1.-smoothstep(.9,1.,r));c=vec4(1.,1.,1.,o*.8);}
 else c=r<.42?vec4(1.):r<.78?vec4(col,1.):vec4(.02,.04,.06,1.-smoothstep(.93,1.,r));
 gl_FragColor=c;}`;
let sea,emb,sim,pin,pret=false;const kb=buf(new Float32Array([-1,-1,1,-1,-1,1,1,1]));
'''+cut('const sub=(a,b)','function camera')+'''
// Œil posé au-dessus du bord, l'horizon calé sur celui du ciel (y=S dans la carte).
const HC=912,FY=1/Math.tan(52*Math.PI/360),eye=[0,19,-4],yaw=.10,pitch=Math.atan((S-HC/2)/(HC/2*FY));
const MV=(()=>{const f=[-Math.sin(yaw)*Math.cos(pitch),Math.sin(pitch),Math.cos(yaw)*Math.cos(pitch)],s=norm(cross(f,[0,1,0])),u=cross(s,f),fx=FY/(868/HC),n=8,F=30000,A=(F+n)/(n-F),B=2*F*n/(n-F);
 const V=[[...s,-dot(s,eye)],[...u,-dot(u,eye)],[-f[0],-f[1],-f[2],dot(f,eye)],[0,0,0,1]],P=[[fx,0,0,0],[0,FY,0,0],[0,0,A,B],[0,0,-1,0]],M=new Float32Array(16);
 for(let r=0;r<4;r++)for(let c=0;c<4;c++){let x=0;for(let k=0;k<4;k++)x+=P[r][k]*V[k][c];M[c*4+r]=x;}return M;})();
const ecran=(x,z)=>{const c=i=>MV[i]*x+MV[8+i]*z+MV[12+i];return 434*(1+c(0)/c(3));};
// Chaque repère se pose sur un point du maillage, au large de la zone où ça casse.
const pose=(sx,z)=>{const l=nearG.zs.reduce((b,v,i)=>Math.abs(v-z)<Math.abs(nearG.zs[b]-z)?i:b,0);const c=nearG.xs.reduce((b,v,i)=>Math.abs(ecran(v,nearG.zs[l])-sx)<Math.abs(ecran(nearG.xs[b],nearG.zs[l])-sx)?i:b,0);return{a:[nearG.xs[c],nearG.zs[l]],u:[c,l],x:ecran(nearG.xs[c],nearG.zs[l])};};
const pins=[pose(225,150),pose(645,185)];$('rH').style.left=pins[0].x+'px';$('rT').style.left=pins[1].x+'px';for(const r of['rH','rT'])$(r).style.top='322px';
'''+cut('const comps=T=>','let CY=')+'''
let CY=null,last=0,qual=Q.has('h')?1:.5;
const ss=(a,b,x)=>{x=Math.min(1,Math.max(0,(x-a)/(b-a)));return x*x*(3-2*x)},mx=(a,b,k)=>a.map((v,i)=>v+(b[i]-v)*k);
const DV=dir.map(d=>{const r=Math.PI/180,D=d+180;return[Math.cos((D-8)*r),Math.cos((D-98)*r)];});
// Lumière de l'heure : la même que celle du ciel, pour que l'horizon se raccorde.
function lumiere(){const el=elev(shown),cov=at(cover,shown)/100,ra=Math.min(1,at(rain,shown)*1.6),day=ss(-.34,.3,el),dusk=ss(-.42,-.04,el)*(1-ss(.1,.42,el)),gris=ss(.55,1,cov);
 let lo=mx(mx([.03,.055,.105],[.62,.78,.9],day),[.95,.52,.28],dusk*.75*(1-gris*.75));const g0=mx([.1,.125,.16],[.68,.72,.76],day);
 let c=mx(mx(lo,g0,gris),mx(lo,g0,Math.max(gris,.3)).map(v=>v*(1-.22*ra)),.55);const l=(c[0]+c[1]+c[2])/3;c=mx(c,[l*.92,l*.98,l*1.05],.45*ra).map(v=>Math.pow(1-Math.exp(-v*(2.3+(1.55-2.3)*day)),1.06));
 return{hz:c,jr:mx(mx([.13,.17,.25],[1,1,1],day),[.95,.72,.6],dusk*.4*(1-gris)).map(v=>v*(1-.16*gris)*(1-.2*ra)),gris:gris*.5+.2*ra};}
function draw(t){if(!pret)return;const H=houle,T=periode,cp=comps(T);CY=CY?CY.map((c,i)=>c+Math.min(.1,Math.max(0,t-last))/cp.TT[i]):cp.TT.map(x=>t/x);last=t;
 const k=stage.getBoundingClientRect().width/896*Math.min(devicePixelRatio||1,2)*qual,w=868*k|0,h=912*k|0;if(cv.width!==w||cv.height!==h){cv.width=w;cv.height=h;}
 gl.clearColor(0,0,0,0);gl.clear(16640);const L=lumiere(),W=at(vents1,shown),d=norm([at(DV.map(v=>v[0]),shown),at(DV.map(v=>v[1]),shown)]);
 const clean=()=>{for(let i=0;i<6;i++)gl.disableVertexAttribArray(i);},at2=(p,n,b,z)=>{const l=gl.getAttribLocation(p,n);if(l<0)return;gl.enableVertexAttribArray(l);gl.bindBuffer(34962,b);gl.vertexAttribPointer(l,z,5126,false,0,0);};
 const reg=(p,g)=>{gl.useProgram(p);const U=n=>gl.getUniformLocation(p,n);gl.uniform1f(U('t'),t);gl.uniform2fv(U('WD'),d);gl.uniform4fv(U('TT'),cp.TT);gl.uniform4fv(U('KX'),cp.KX);gl.uniform4fv(U('CY'),CY);
  gl.uniform1f(U('H'),H);gl.uniform1f(U('T'),T);gl.uniform1f(U('W'),W);gl.uniform3fv(U('eye'),eye);gl.uniformMatrix4fv(U('m'),false,MV);gl.uniform2fv(U('dim'),g.dim);gl.uniform3fv(U('JR'),L.jr);gl.uniform3fv(U('HZ'),L.hz);gl.uniform1f(U('GR'),L.gris);
  gl.activeTexture(33987);gl.bindTexture(3553,p===sim?null:g.tx[0].t);gl.activeTexture(33988);gl.bindTexture(3553,p===sim?null:g.tx[1].t);gl.activeTexture(33986);gl.bindTexture(3553,grain);gl.activeTexture(33984);gl.uniform1i(U('tA'),3);gl.uniform1i(U('tB'),4);gl.uniform1i(U('grain'),2);return U;};
 for(const g of [seaG,nearG]){clean();const U=reg(sim,g);at2(sim,'a',g.vb,2);at2(sim,'u',g.ub,2);gl.disable(3042);gl.disable(2929);gl.viewport(0,0,...g.dim);g.tx.forEach((x,i)=>{gl.bindFramebuffer(36160,x.f);gl.uniform1f(U('pass'),i);gl.drawArrays(0,0,g.dim[0]*g.dim[1]);});gl.bindFramebuffer(36160,null);}
 gl.viewport(0,0,w,h);gl.enable(2929);gl.enable(3042);gl.blendFuncSeparate(770,771,1,771);
 for(const g of [seaG,nearG]){clean();const U=reg(sea,g);gl.uniform1f(U('hole'),g===seaG?1:0);at2(sea,'a',g.vb,2);at2(sea,'u',g.ub,2);at2(sea,'g',g.gb,2);gl.bindBuffer(34963,g.ib);gl.drawElements(4,g.n,5123,0);}
 gl.depthMask(false);if(H>.2){clean();const U=reg(emb,nearG);gl.uniform1f(U('px'),h*FY*.5);at2(emb,'a',eb,3);at2(emb,'u',eu,2);gl.drawArrays(0,0,EN);}
 clean();gl.disable(2929);const U=reg(pin,nearG);at2(pin,'k',kb,2);gl.uniform2f(U('px'),2/868,2/912);gl.uniform3fv(U('col'),noteC);
 for(const p of pins){gl.uniform2fv(U('a'),p.a);gl.uniform2fv(U('u'),p.u);gl.uniform1f(U('top'),1-2*424/912);for(const ty of[0,1,2]){gl.uniform1f(U('ty'),ty);gl.drawArrays(5,0,4);}}
 gl.depthMask(true);}
// Préparation morceau par morceau, notée avant chaque étape (journal gardé après un plantage).
let lignes=[];const ecrit=x=>{lignes.push(Math.round(performance.now())+' ms '+x);try{localStorage.setItem('journalRepere',lignes.join('\\n'))}catch(e){}};
try{const j=localStorage.getItem('journalRepere');if(j&&!/PRÊT/.test(j)){const b=document.createElement('button');b.textContent='La page a planté : copier le journal';b.style.cssText='position:fixed;z-index:9;left:14px;right:14px;top:14px;background:#3a2313;color:#ffc957;border:0;border-radius:12px;padding:12px;font:600 14px system-ui';b.onclick=async()=>{try{await navigator.clipboard.writeText(j);b.textContent='Journal copié';}catch(e){b.textContent=j;b.style.whiteSpace='pre-line';}};document.body.append(b);}}catch(e){}
async function demarre(){const pas=async(n,f)=>{if(!Q.has('h')){ecrit(n);await new Promise(r=>setTimeout(r,30));}f();};
 await pas('calcul des vagues',()=>{sim=prog(simVS,simFS);});await pas('mer',()=>{sea=prog(seaVS,seaFS);});await pas('embruns',()=>{emb=prog(eVS,eFS);});await pas('repères',()=>{pin=prog(pVS,pFS);});
 pret=true;await pas('première image',()=>draw(+Q.get('t')||0));}
cv.addEventListener('webglcontextlost',e=>{e.preventDefault();pret=false;ecrit('contexte 3D perdu');});
return{draw,demarre,ecrit,moins:m=>{qual=Math.max(.4,qual*m);},plus:()=>{qual=Math.min(1,qual*1.12);},get q(){return qual},get w(){return cv.width+' x '+cv.height}};})();
'''
x="col=mix(col,vec3(.62,.72,.80),smoothstep(700.,9000.,far)*.85);"
assert K.count(x)==1
K=K.replace(x,"col=mix(col,vec3(dot(col,vec3(.3,.5,.2)))*vec3(.90,1.,1.05),GR)*JR; col=mix(col,HZ,smoothstep(500.,7000.,far));")
K=K.replace("uniform vec3 eye;uniform float hole;","uniform vec3 eye,JR,HZ;uniform float hole,GR;")
i=s.index("// 30 images par seconde ;"); j=s.index("// Les nuages suivent",i); s=s[:i]+s[j:]
rep("vents();\nlet off","vents();\nlet houle=2,periode=13,houleV=+Q.get('H')||2,periodeV=+Q.get('T')||13;const vents1=wind.slice();\nconst reglages=()=>{const f=x=>x.toFixed(1).replace('.',',');$('vH').textContent=f(houleV);$('vT').textContent=periodeV;$('kj').textContent=Math.round(1192*houleV*houleV*periodeV*periodeV/676);$('oH').textContent=f(houleV)+' m';$('oT').textContent=periodeV+' s';};\n$('iH').value=houleV;$('iT').value=periodeV;$('iH').oninput=e=>{houleV=+e.target.value;reglages();};$('iT').oninput=e=>{periodeV=+e.target.value;reglages();};reglages();houle=houleV;periode=periodeV;\nlet off")
i=s.index("let lastT=0,som=0"); j=s.index("cv.addEventListener('webglcontextlost'",i)
s=s[:i]+K+'''// La mer à chaque image, le ciel une image sur deux. Si le téléphone peine, on dessine moins de pixels ; s'il est à l'aise, plus.
let lastT=0,som=0,nb=0,n=0,calme=0,plafond=1;function loop(ms){const dt=Math.min(ms-lastT,200);if(ms-lastT>1500)som=nb=0;lastT=ms;
 som+=dt;if(++nb>=20||som>1200){const m=som/nb;if(m>34){if(calme<4)plafond=Math.max(.4,M.q*.95);if(M.q>.4)M.moins(.82);else if(q>.5){q=Math.max(.5,q*.82);taille();}calme=0;}else if(m<22&&++calme>2&&M.q<plafond){M.plus();calme=0;}som=nb=0;}
 const e=1-Math.exp(-dt/260),av=shown;shown+=(hour-shown)*e;houle+=(houleV-houle)*e;periode+=(periodeV-periode)*e;for(let i=0;i<N;i++)vents1[i]+=(wv(i)-vents1[i])*e;
 pousse(dt/1000,shown-av);if(n%2===0)draw(ms/1000);M.draw(ms/1000);if(++n===90)M.ecrit('PRÊT, '+M.w);requestAnimationFrame(loop);}
'''+s[j:]
rep("if(!Q.has('h'))requestAnimationFrame(loop);","for(let i=0;i<N;i++)vents1[i]=wv(i);M.demarre().then(()=>{if(!Q.has('h'))requestAnimationFrame(loop);});")
open('src.html','w').write(s)
