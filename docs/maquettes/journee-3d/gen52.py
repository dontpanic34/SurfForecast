# Vague « Séries » (SurfLog-Series.html) au choix dans la 3D, pour la comparer à la nôtre.
# Usage : python3 -I gen52.py serie.html page.html [page2.html ...]
import re, sys
S = open(sys.argv[1], encoding='utf-8').read()

def entre(a, b):
    i = S.index(a); return S[i:S.index(b, i)]

forme = entre('const shape=`', 'const vs=common').split('`')[1]
ecume = re.search(r"bitmap\.src='(data:[^']+)'", S).group(1)
bruit = 'let randState=71621;' + entre('let randState=71621;', 'const detail=gl.createTexture')[len('let randState=71621;'):]
# l'ombrage de l'eau et de l'écume de « Séries », avec la lumière et l'horizon de notre ciel
corps = entre(' // Bruit de surface', " float rough=")
rough = entre(" float rough=", " vec3 r=reflect(-v,n);").replace('if(dot(v,n)<0.)n=-n;\n', 'if(dot(v,n)<0.)n=-n;\n')
ombre = entre(' float crest=smoothstep(.15,.83,P.y/H);', ' col=mix(col,sky(vec3(0.,0.,-1.))')
ombre = ombre.replace('pow(max(0.,dot(r,sun())),135.)*day', 'pow(max(0.,dot(r,SOL)),135.)*day')

module = r"""
/* vague « Séries » (ChatGPT), au choix */
const SR=(()=>{
const lit=()=>{try{return localStorage.getItem('vagueSerie')==='1'}catch(e){return false}};
window.__serie=new URLSearchParams(location.search).has('serie')?new URLSearchParams(location.search).get('serie')==='1':lit();
const PH=+new URLSearchParams(location.search).get('ph')||.56;
const COMMUN=`precision highp float;
uniform float H,T,W,D,clock,run,spacing,cycle,side,off,ZB,TZ,X0,px;
uniform vec3 eye,JR,HZ;uniform mat4 m;uniform sampler2D tex,waterMap;
float age(){return clock/T-.48+cycle;}
`;
const FORME=`__FORME__`;
const monde='vec3 W3(vec3 p){return vec3(X0-(p.x-off),p.y,ZB-p.z+TZ);}';
const vs=COMMUN+FORME+monde+`
attribute vec2 a;varying vec3 P,N,state,V;
void main(){
 float x=a.x+off,s=a.y;
 P=surf(x,s);
 vec3 X=surf(x+.018,s)-P;
 vec3 S=s>4.99?P-surf(x,s-.003):surf(x,s+.003)-P;
 N=normalize(cross(S,X));state=vec3(s,stage(x),x);
 vec3 w=W3(P);vec3 d=eye-w;V=vec3(-d.x,d.y,-d.z);
 gl_Position=m*vec4(w,1.);
}`;
const fs=COMMUN+`
varying vec3 P,N,state,V;
const vec3 SOL=vec3(-.34,.58,-.74);
float day;
vec3 sky(vec3 r){return mix(HZ,vec3(.18,.48,.72)*JR,1.-exp(-4.6*max(0.,r.y)));}
void main(){
 day=clamp((JR.b-.45)/.55,0.,1.);
 vec3 n=normalize(N),v=normalize(V);
 n=normalize(mix(n,vec3(0.,1.,0.),max(smoothstep(4.5,5.,state.x)+(1.-smoothstep(0.,.42,state.x)),smoothstep(.85,1.52,state.y)*(1.-smoothstep(1.05,1.76,state.x)))));
 float s=state.x,a=state.y,x=state.z;
__CORPS____ROUGH__ vec3 r=reflect(-v,n);
 float fr=.025+.975*pow(clamp(1.-dot(n,v),0.,1.),4.);
 float lit=.14+.86*day;
__OMBRE__
 col=mix(col,HZ,smoothstep(150.,900.,length(V))*.8);
 // l'eau plate laisse voir la nôtre : seule la vague et son écume sont dessinées
 float voir=max(foam,smoothstep(.02,.16,abs(P.y)/max(H,.3)));
 voir*=1.-smoothstep(150.,200.,abs(x-off));
 if(voir<.03)discard;
 gl_FragColor=vec4(col,voir);
}`;
const evs=COMMUN+FORME+monde+`
attribute vec3 a;varying vec3 seed;
void main(){
 float x=a.x+off,ageLocal=stage(x),k=a.y,g=a.z;
 float pulse=(ageLocal-.975-.37*g)/(.51+.57*k);
 float life=clamp(pulse,0.,1.);
 float fade=smoothstep(0.,.09,life)*(1.-smoothstep(.35,1.,life));
 if(fade<.003||age()>.95){gl_Position=vec4(3.,3.,3.,1.);gl_PointSize=1.;seed=vec3(0.);return;}
 vec3 p=surf(x,2.);
 p.x+=life*H*sin(k*440.)*.52;
 p.y=max(p.y,.018*H)+H*life*(1.-life)*(.55+2.6*k*k);
 p.z+=H*(.07+life*(.08+.68*g)+life*life*W*D*1.35);
 gl_Position=m*vec4(W3(p),1.);
 gl_PointSize=clamp(px*H*(.014+.19*(1.-k)*(1.-k))*(1.+life)/max(.2,gl_Position.w),1.,48.);
 seed=vec3(k,g,fade*(1.-smoothstep(.74,.95,age())));
}`;
const efs=`precision mediump float;uniform sampler2D tex;uniform vec3 JR;varying vec3 seed;
void main(){
 vec2 uv=gl_PointCoord-.5;
 float m=texture2D(tex,seed.xy+uv*.12).r;
 gl_FragColor=vec4(vec3(.94,.976,.99)*JR,seed.z*(1.-smoothstep(.0,.25,dot(uv,uv)+.1*(m-.5)))*(.19+.8*m));
}`;
let gl,mer,emb,pts,maillages,eau,mousse,phase=PH,tour=0,avant=0;const loc=new Map();
function prep(g){gl=g;
 const prog=(v,f)=>{const p=gl.createProgram();for(const[t,c]of[[35633,v],[35632,f]]){const s=gl.createShader(t);gl.shaderSource(s,c);gl.compileShader(s);if(!gl.getShaderParameter(s,35713))console.log(gl.getShaderInfoLog(s));gl.attachShader(p,s);}gl.bindAttribLocation(p,0,'a');gl.linkProgram(p);if(!gl.getProgramParameter(p,35714))console.log(gl.getProgramInfoLog(p));return p;};
 mer=prog(vs,fs);emb=prog(evs,efs);
 const buf=(a,i)=>{const b=gl.createBuffer(),t=i?34963:34962;gl.bindBuffer(t,b);gl.bufferData(t,i?new Uint16Array(a):new Float32Array(a),35044);return b;};
 const mesh=(cols,counts)=>{const ss=[0],v=[],ix=[];counts.forEach((n,j)=>{for(let k=1;k<=n;k++)ss.push(j+k/n);});
  for(const s of ss)for(let i=0;i<=cols;i++){const k=v.length/2,x=2*i/cols-1;v.push(19*x+95*x**9+70*x**5,s);if(i&&k>cols)ix.push(k-cols-2,k-1,k,k-cols-2,k,k-cols-1);}
  return{vb:buf(v),ib:buf(ix,true),n:ix.length};};
 maillages=[mesh(240,[18,32,32,20,12]),mesh(144,[12,10,10,10,10]),mesh(96,[4,4,4,4,4])];
 let rng=593;const rnd=()=>((rng=16807*rng%2147483647)/2147483647);
 pts=buf(Array.from({length:5400*3},(_,i)=>i%3?rnd():rnd()*36-18));
 __BRUIT__
 eau=gl.createTexture();gl.activeTexture(33993);gl.bindTexture(3553,eau);gl.texImage2D(3553,0,6408,128,128,0,6408,5121,bytes);gl.generateMipmap(3553);gl.texParameteri(3553,10241,9987);
 mousse=gl.createTexture();gl.activeTexture(33994);gl.bindTexture(3553,mousse);gl.texImage2D(3553,0,6408,1,1,0,6408,5121,new Uint8Array([128,128,128,255]));gl.texParameteri(3553,10241,9729);
 const im=new Image();im.onload=()=>{gl.activeTexture(33994);gl.bindTexture(3553,mousse);gl.texImage2D(3553,0,6408,6408,5121,im);gl.generateMipmap(3553);gl.texParameteri(3553,10241,9987);gl.activeTexture(33984);};
 im.src='__ECUME__';gl.activeTexture(33984);}
function dessine(g,o){if(!mer)prep(g);
 const T=o.T,H=o.HB*1.9,dt=Math.min(.1,Math.max(0,o.t-avant));avant=o.t;
 phase+=dt/T;while(phase>=1){phase-=1;tour++;}
 const spacing=2+T*1.88+1.6*H,ZB=Math.max(30,Math.min(55,o.zb*.34));
 const v={H,T,W:o.W/60,D:o.onsh>0?1:-1,clock:phase*T,spacing,run:(tour+phase)*T,side:0,ZB,TZ:o.TZ,X0:o.x0,px:o.px};
 const regle=p=>{g.useProgram(p);if(!loc.has(p))loc.set(p,{});const L=loc.get(p),U=n=>n in L?L[n]:(L[n]=g.getUniformLocation(p,n));
  for(const k in v)g.uniform1f(U(k),v[k]);g.uniform3fv(U('eye'),o.eye);g.uniform3fv(U('JR'),o.JR);g.uniform3fv(U('HZ'),o.HZ);g.uniformMatrix4fv(U('m'),false,o.m);g.uniform1i(U('waterMap'),9);g.uniform1i(U('tex'),10);return U;};
 g.activeTexture(33993);g.bindTexture(3553,eau);g.activeTexture(33994);g.bindTexture(3553,mousse);g.activeTexture(33984);
 const vague=i=>{const id=i-tour;return{cycle:i,off:24*Math.sin(id*2.4)};};
 for(let i=0;i<6;i++)g.disableVertexAttribArray(i);g.enableVertexAttribArray(0);
 let U=regle(mer);
 for(let i=-7;i<=1;i++){const age=phase-.48+i;if(age>1.12)continue;
  const q=maillages[Math.abs(age)<.49?0:age>-.62?1:2],w=vague(i);g.uniform1f(U('cycle'),i);g.uniform1f(U('off'),w.off);
  g.bindBuffer(34962,q.vb);g.vertexAttribPointer(0,2,5126,false,0,0);g.bindBuffer(34963,q.ib);g.drawElements(4,q.n,5123,0);}
 g.depthMask(false);U=regle(emb);g.bindBuffer(34962,pts);g.vertexAttribPointer(0,3,5126,false,0,0);
 for(let i=0;i<=1;i++){if(phase-.48+i>.75)continue;g.uniform1f(U('cycle'),i);g.uniform1f(U('off'),vague(i).off);g.drawArrays(0,0,5400);}
 g.depthMask(true);}
return{dessine,get on(){return window.__serie===true&&window.__zc>.5;}};})();
"""
module = (module.replace('__FORME__', forme).replace('__CORPS__', corps).replace('__ROUGH__', rough)
          .replace('__OMBRE__', ombre).replace('__BRUIT__', bruit).replace('__ECUME__', ecume))

bouton = """<script>(()=>{const v=document.getElementById('vue');if(!v)return;const b=v.cloneNode(false);b.id='vagueB';b.removeAttribute('style');
b.style.cssText=v.style.cssText+';top:92px;right:20px;background:#08141fdd;color:#8fd8f8';v.after(b);
setInterval(()=>{b.style.display=window.__zc<=.5?'none':''},200);
const nom=()=>b.textContent=window.__serie?'Vague : Séries':'Vague : la nôtre';nom();
for(const n of['pointerdown','pointerup','touchstart'])b.addEventListener(n,e=>e.stopPropagation());
b.onclick=e=>{e.stopPropagation();window.__serie=!window.__serie;try{localStorage.setItem('vagueSerie',window.__serie?'1':'0')}catch(x){}nom();};})();</script>"""

def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)

for f in sys.argv[2:]:
    h = open(f, encoding='utf-8').read()
    assert 'vague « Séries »' not in h, f + ' : déjà fait'
    h = remplace(h, "const M=(()=>{const cv=$('mer')", module + "\nconst M=(()=>{const cv=$('mer')")
    # notre mer reste plate (juste un petit bord) sous la vague « Séries »
    h = remplace(h, "gl.uniform1f(U('H'),H);gl.uniform1f(U('HB'),casse(H,T));",
                 "gl.uniform1f(U('H'),H*(SR.on?.12:1));gl.uniform1f(U('HB'),casse(H,T)*(SR.on?.3:1));")
    h = remplace(h, "gl.depthMask(false);if(H>.2){clean();",
                 "if(SR.on){clean();SR.dessine(gl,{t,HB:Math.max(.3,casse(H,T)),T,W,onsh:-d[1],zb:rupture(casse(H,T),1),TZ:22-32*niveau(shown),x0:10+cx,eye,m:MV,JR:L.jr,HZ:L.hz,px:h*FY*.5});}\n gl.depthMask(false);if(H>.2&&!SR.on){clean();")
    i = h.rindex('</body>')
    h = h[:i] + bouton + h[i:]
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
