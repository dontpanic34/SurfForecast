# Pluie dessinée en une passe (fini les quatre calques géants qui faisaient clignoter le téléphone),
# doigt sur la 3D = se déplacer le long de la côte, direction du vent en toutes lettres sous la flèche.
import re
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a[:80],s.count(a)); s=s.replace(a,b)
# --- Pluie ---
i=s.index('#rain{left:0');j=s.index('@keyframes r{');j=s.index('\n',j)
s=s[:i]+'#rain{left:0;top:0;width:868px;height:698px;pointer-events:none;visibility:hidden}'+s[j:]
rep('<div id="rain"><div class="inc" id="inc"><div class="a p2"></div><div class="a p1"></div><div class="b p2"></div><div class="b p1"></div></div></div>','<canvas id="rain"></canvas>')
i=s.index("const inc=$('inc')");j=s.index("function draw(t){gl.viewport(0,0,cv.width,cv.height);gl.uniform2f(U(")
s=s[:i]+r"""// Une seule petite toile, de la taille de l'écran : les deux photos de pluie (averse et battante) réunies dans une image, lues quatre fois.
const pluieGL=(()=>{const c=$('rain'),g=c.getContext('webgl',{antialias:false,preserveDrawingBuffer:Q.has('h')});let P=null,vu=false;if(!g)return{va(){}};
 const S=(k,x)=>{const o=g.createShader(k);g.shaderSource(o,x);g.compileShader(o);if(!g.getShaderParameter(o,35713))console.log(g.getShaderInfoLog(o));return o};
 const pret=()=>{P=g.createProgram();g.attachShader(P,S(35633,'attribute vec2 a;varying vec2 p;void main(){p=vec2(a.x*434.,-a.y*349.);gl_Position=vec4(a,0.,1.);}'));
  // p : le point de l'écran ; on remonte la perspective (vent de face ou de dos) puis l'inclinaison (vent de travers).
  g.attachShader(P,S(35632,`precision highp float;varying vec2 p;uniform vec2 inc;uniform vec4 op,ch;uniform sampler2D n;void main(){
  float y=1100.*p.y/(1100.*cos(inc.x)+p.y*sin(inc.x)), x=p.x*(1100.-y*sin(inc.x))/1100.-tan(inc.y)*y;vec2 q=vec2(x,y);
  float a=1.-(1.-op.x*texture2D(n,q/350.+vec2(.34,-ch.x)).r)*(1.-op.y*texture2D(n,q/600.-vec2(0.,ch.y)).r)*(1.-op.z*texture2D(n,q/350.+vec2(.34,-ch.z)).g)*(1.-op.w*texture2D(n,q/600.-vec2(0.,ch.w)).g);
  gl_FragColor=vec4(vec3(.892,.918,.941)*a,a);}`));
  g.linkProgram(P);g.useProgram(P);g.bindBuffer(34962,g.createBuffer());g.bufferData(34962,new Float32Array([-1,-1,3,-1,-1,3]),35044);const l=g.getAttribLocation(P,'a');g.enableVertexAttribArray(l);g.vertexAttribPointer(l,2,5126,false,0,0);};
 const im=['__AVERSE__','__BATTANTE__'].map(u=>new Promise(r=>{const x=new Image();x.onload=()=>r(x);x.src=u;}));
 const charge=()=>Promise.all(im).then(v=>{pret();const N=1024,k=document.createElement('canvas');k.width=k.height=N;const o=k.getContext('2d',{willReadFrequently:true}),z=new Uint8Array(N*N*4);
  v.forEach((x,j)=>{o.clearRect(0,0,N,N);o.drawImage(x,0,0,N,N);const d=o.getImageData(0,0,N,N).data;for(let i=0;i<N*N;i++)z[i*4+j]=d[i*4+3];});
  g.bindTexture(3553,g.createTexture());g.texImage2D(3553,0,6408,N,N,0,6408,5121,z);g.generateMipmap(3553);for(const[a,b]of[[10241,9987],[10240,9729],[10242,10497],[10243,10497]])g.texParameteri(3553,a,b);ok=true;});
 let ok=false;charge();c.addEventListener('webglcontextlost',e=>{e.preventDefault();ok=false;c.style.visibility='hidden';vu=false;});c.addEventListener('webglcontextrestored',charge);
 return{va(on,face,incl,op,ch){if(!ok||!on){if(vu){vu=false;c.style.visibility='hidden';}return;}
  const w=Math.round(868*stage.getBoundingClientRect().width/896*Math.min(devicePixelRatio||1,2)),h=Math.round(w*698/868);if(c.width!==w){c.width=w;c.height=h;}g.viewport(0,0,w,h);
  g.uniform2f(g.getUniformLocation(P,'inc'),face,incl);g.uniform4fv(g.getUniformLocation(P,'op'),op);g.uniform4fv(g.getUniformLocation(P,'ch'),ch);g.drawArrays(4,0,3);if(!vu){vu=true;c.style.visibility='visible';}}};})();
let incl=null,face=0,chute=[0,.3,.5,.8],tP=0;
function pluie(t){const r=at(rain,shown),dt=Math.min(.1,Math.max(0,t-tP));tP=t;if(r<=.02){incl=null;return pluieGL.va(false);}
 const i=Math.max(0,Math.min(N-1,Math.round(shown))),f=wv(i),av=Math.min(1,r*3),fo=Math.max(0,Math.min(1,(r-.4)/.5)),
 cote=278,ec=(dir[i]-cote)*Math.PI/180,v=Math.max(-34,Math.min(34,Math.atan(Math.sin(ec)*f/34)*57.3)),w=Math.max(-28,Math.min(34,-Math.cos(ec)*f*.8)),e=1-Math.exp(-dt*3);if(incl===null){incl=v;face=w;}face+=(w-face)*e;incl+=(v-incl)*e;
 const vit=1+Math.min(.5,f/160);chute=chute.map((c,k)=>(c+dt*vit/(k%2?.52:.46))%1);pluieGL.va(true,face/57.3,incl/57.3,[av*.8,av,fo*.65,fo*.95],chute);}
"""+s[j:]
rep("gl.drawArrays(4,0,3);pluie(r);tint();}","gl.drawArrays(4,0,3);tint();}")
rep("M.draw(ms/1000);if(++n===90)","M.draw(ms/1000);pluie(ms/1000);if(++n===90)")
rep("if(!Q.has('h'))requestAnimationFrame(loop);});","if(!Q.has('h'))requestAnimationFrame(loop);else setTimeout(()=>pluie(+Q.get('t')||0),600);});")
# Le ciel est redessiné tout de suite quand sa netteté change (sinon une image vide).
rep("q=Math.max(.5,q*.82);taille();}","q=Math.max(.5,q*.82);taille();n+=n%2;}")
# --- Le long de la côte : le maillage fin suit la caméra, au pas d'une maille ---
rep("const simVS=`attribute vec2 a,u;uniform vec2 dim;varying vec2 p;void main(){p=a;","const simVS=`attribute vec2 a,u;uniform vec2 dim;uniform float OX;varying vec2 p;void main(){p=a+vec2(OX,0.);")
rep("varying float BK;uniform float TZ;${LIT}\nvoid main(){vec4 q=A(u),r=Bb(u);float y=un(q.xy)*60.;B=a;P=vec3(a.x,","varying float BK;uniform float TZ,OX;${LIT}\nvoid main(){vec4 q=A(u),r=Bb(u);float y=un(q.xy)*60.;B=a+vec2(OX,0.);P=vec3(B.x,")
rep("uniform float hole,GR;","uniform float hole,GR,HX;")
rep("abs(p.x)<480.","abs(p.x-HX)<480.")
rep("uniform float px,t,H,W,TZ;","uniform float px,t,H,W,TZ,OX;")
rep("vec3 o=vec3(a.x+WD.x","vec3 o=vec3(a.x+OX+WD.x")
rep("gl.uniform1f(U('TZ'),22-32*niveau(shown));","gl.uniform1f(U('OX'),g===nearG?maille():0);gl.uniform1f(U('HX'),maille());gl.uniform1f(U('TZ'),22-32*niveau(shown));")
rep("let nomV=-1;","let nomV=-1,cx=+Q.get('x')||0,vx=0;const LIM=600,maille=()=>Math.round(cx/(964/149))*964/149;\n// Largeur de côte parcourue par un glissement d'un bord à l'autre de l'écran.\nconst large=()=>zc<1?520*Math.pow(150/520,zc):150*Math.pow(100/150,zc-1);\nlong=dx=>{cx=Math.max(-LIM,Math.min(LIM,cx+dx*large()));};elan=v=>{vx=v;};")
rep("eye=[m[0],m[1],m[2]];yaw=m[3];hor=m[4];","if(vx){long(vx*dt);vx*=Math.exp(-dt/260);if(Math.abs(vx)<2e-5)vx=0;}eye=[m[0]+cx,m[1],m[2]];yaw=m[3];hor=m[4];")
rep("let down=false;","let down=false,cote3=null,long=()=>{},elan=()=>{};")
i=s.index("card.onpointerdown=e=>{if(!e.isPrimary)return;");j=s.index("\n",i)
s=s[:i]+"""// Sur la 3D, le doigt déplace la caméra le long de la côte ; sur le tableau du dessous, il choisit l'heure.
card.onpointerdown=e=>{if(!e.isPrimary)return;elan(0);const r=$('mer').getBoundingClientRect();card.setPointerCapture(e.pointerId);if(e.clientY<r.bottom){avant=null;cote3={x:e.clientX,t:e.timeStamp,v:0,l:r.width};return;}avant=[hour,auto,essai];lire(false);down=true;move(e)};
card.onpointermove=e=>{if(!e.isPrimary)return;if(cote3){const d=(e.clientX-cote3.x)/cote3.l,dt=Math.max(1,e.timeStamp-cote3.t);long(d);cote3.v=cote3.v*.6+d/dt*.4;cote3.x=e.clientX;cote3.t=e.timeStamp;}else if(down)move(e);};
card.onpointerup=card.onpointercancel=e=>{if(!e.isPrimary)return;if(cote3&&e.timeStamp-cote3.t<60)elan(cote3.v);cote3=null;down=false;};"""+s[j:]
rep("const pince=()=>{down=false;","const pince=()=>{down=false;cote3=null;")
# --- Vent : la direction en toutes lettres sous la flèche, le chiffre et km/h à côté ---
rep("</g></svg><div><b>${wv(i)}</b><p>km/h ${n}</p><p>raf. ${r}</p></div>`;$('gv')","</g></svg><div><b>${wv(i)}</b><small>km/h</small></div><p class=\"di\">${ROSE[Math.round(from/22.5)%16]}</p><p>raf. ${r}</p>`;$('gv')")
rep("let auto=!Q.has('h'),juin=false;","const ROSE=['Nord','Nord-nord-est','Nord-est','Est-nord-est','Est','Est-sud-est','Sud-est','Sud-sud-est','Sud','Sud-sud-ouest','Sud-ouest','Ouest-sud-ouest','Ouest','Ouest-nord-ouest','Nord-ouest','Nord-nord-ouest'];\nlet auto=!Q.has('h'),juin=false;")
rep("#dos .gw{top:auto!important;bottom:18px;left:434px!important}","#dos .gw{top:auto!important;bottom:14px;left:434px!important;display:grid!important;grid-template-columns:200px 160px;gap:0 6px!important;align-items:center;justify-items:start}#dos .gw svg,#dos .gw .di{justify-self:center;white-space:nowrap}#dos .gw small{font-size:30px;font-weight:700;margin-left:8px}#dos .gw p{font-size:23px!important}")
rep("#dos .gw svg{width:106px;height:132px}","#dos .gw svg{width:92px;height:115px}")
open('src.html','w').write(s)
