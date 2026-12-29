# Troisième choix du bouton « Vague » : la nôtre, avec une lèvre qui se jette et s'enroule.
# Usage (après gen52) : python3 -I gen53.py page.html [...]
import sys
module = r"""
/* notre vague + lèvre : un ruban posé sur la crête qui casse */
const lvVS=`attribute vec2 a;uniform mat4 m;uniform vec3 eye;uniform float TZ,HX;varying float V,E,K,D;varying vec2 Q;uniform float GB;
${NOISE}${BASE}${WAVE}
float phase(float x,float z){float ph,amp;swell(vec2(x,z),ph,amp);return ph;}
void main(){
  float x=a.x+HX, s=a.y, d,st,zb,ph,amp, len=12.+13.*H;
  zb=zBreak(x,90.,1.); surf(vec2(x,zb),d,st,zb,ph,amp);
  float z=zb-.3*len, k=floor(phase(x,z)+.5);
  for(int i=0;i<5;i++){float e=phase(x,z+1.)-phase(x,z-1.);z+=clamp((k-phase(x,z))*2./max(e,.004),-14.,14.);}
  vec2 p=vec2(x,z); surf(p,d,st,zb,ph,amp);
  float Y=wave(p,0.,st,zb,ph,amp);
  float go=smoothstep(.0,.65,st), env=smoothstep(.0,.1,st)*(1.-smoothstep(.75,1.,st))*smoothstep(-2.,14.,z)*smoothstep(.7,1.6,Y)
    *mix(.35,1.,smoothstep(6.,12.,T))*(1.-.4*onsh()*min(force()*1.8,1.));
  // profil (distance vers la plage, hauteur), en parts de la hauteur de la vague
  vec2 A=vec2(-.45,.93), B=vec2(.35+.55*go,1.5), C=vec2(.25+1.6*go, 1.1-1.05*go*go);
  float r=1.-s; vec2 q=r*r*A+2.*r*s*B+s*s*C;
  q=mix(vec2(-.45*r,.93),q,env);
  float jag=(sn(vec2(x*.55,t*3.+s*5.))-.5)*smoothstep(.55,1.,s);
  float lance=Y*.9*amp;
  vec3 o=vec3(x, q.y*Y+jag*.22*Y+.12, z-q.x*max(Y,lance)*1.15-jag*.3*Y+TZ);
  V=s;E=env;K=k-floor(CY.x);D=length(eye-o);Q=vec2(x,s);
  if(GB>.5){
    float boum=smoothstep(.45,.65,st)*(1.-smoothstep(.72,1.,st))*smoothstep(-2.,14.,z)*smoothstep(.7,1.6,Y)*mix(.35,1.,smoothstep(6.,12.,T));
    float h=sin(3.14159*s)*(.25+.7*sn(vec2(x*.3,t*2.2)))+.25*sn(vec2(x*1.3,t*4.+s*6.))*s;
    o=vec3(x, Y*boum*h+.1, z-max(Y,lance)*(1.0+1.1*s)*1.15+TZ);
    E=boum; D=length(eye-o);
  }
  gl_Position=m*vec4(o,1.);
}`;
const lvFS=`precision highp float;uniform float t;uniform vec3 JR,HZ;varying float V,E,K,D;varying vec2 Q;uniform float GB;
${NOISE}
void main(){
  if(E<.04||abs(K-floor(K+.5))>.004)discard;
  if(GB>.5){
    float b=fbm(vec2(Q.x*.8,V*4.-t*3.));
    float a=.75*smoothstep(.05,.45,E)*smoothstep(.4,.75,b+.3*(1.-V));
    if(a<.04)discard;
    gl_FragColor=vec4(mix(vec3(.82,.9,.93),vec3(1.),b)*JR,a); return;
  }
  float n=fbm(vec2(Q.x*.9,V*5.-t*2.4)), fil=vn(vec2(Q.x*2.6,V*3.-t*3.));
  // eau verte à contre-jour : plus claire là où la nappe est mince, filets verticaux
  vec3 eau=mix(vec3(.015,.2,.25),vec3(.15,.64,.58),smoothstep(.1,.7,V));
  eau+=vec3(.20,.28,.24)*smoothstep(.55,.9,fil)*V;
  eau=mix(eau,vec3(.55,.74,.82),.35*pow(1.-abs(V-.42)*1.8,3.)*step(abs(V-.42),.55));
  float ecume=clamp(smoothstep(.8,.98,V+(n-.5)*.4)+smoothstep(.035,.0,abs(V-.46+(n-.5)*.08))*.6,0.,1.);
  vec3 c=mix(eau,vec3(.96,.98,.99),ecume)*JR;
  c=mix(c,HZ,smoothstep(150.,900.,D)*.7);
  gl_FragColor=vec4(c,smoothstep(.04,.35,E)*(.9+.1*ecume));
}`;
let lv,lvG;
"""
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    assert 'const lvVS' not in h, f + ' : déjà fait'
    h = remplace(h, "let sea,emb,sim,pin,surfeur,land", module + "let sea,emb,sim,pin,surfeur,land")
    h = remplace(h, "emb=prog(eVS,eFS);", "emb=prog(eVS,eFS);lv=prog(lvVS,lvFS);lvG=grid(lin(-260,260,521),lin(0,1,18));")
    h = remplace(h, "gl.depthMask(false);if(H>.2&&!SR.on){clean();",
        "if(window.__levre){clean();const U=reg(lv,nearG);gl.uniform1f(U('HX'),maille());at2(lv,'a',lvG.vb,2);gl.bindBuffer(34963,lvG.ib);for(const g of[0,1]){gl.uniform1f(U('GB'),g);gl.drawElements(4,lvG.n,5123,0);}}\n gl.depthMask(false);if(H>.2&&!SR.on){clean();")
    h = remplace(h, "uniform vec2 WD;\nfloat sn(", "uniform vec2 WD;\nuniform float DR;\nfloat sn(")
    h = remplace(h, "return 420.*(1.-exp(-z/420.));\n}", "float tri=abs(fract(x/150.+.13)*2.-1.);\n  return 420.*(1.-exp(-z/420.))*(1.+DR*(tri-.5)*.7);\n}")
    h = remplace(h, "gl.uniform1f(U('OX'),g===nearG?maille():0);", "gl.uniform1f(U('DR'),window.__levre?1:0);gl.uniform1f(U('OX'),g===nearG?maille():0);")
    # le bouton passe à trois choix
    h = remplace(h, """const lit=()=>{try{return localStorage.getItem('vagueSerie')==='1'}catch(e){return false}};
window.__serie=new URLSearchParams(location.search).has('serie')?new URLSearchParams(location.search).get('serie')==='1':lit();""",
        """const lit=()=>{const u=new URLSearchParams(location.search).get('serie');if(u!==null)return u;try{return localStorage.getItem('vagueSerie')||'0'}catch(e){return '0'}};
window.__vague=lit();window.__serie=window.__vague==='1';window.__levre=window.__vague==='2';""")
    h = remplace(h, "const nom=()=>b.textContent=window.__serie?'Vague : Séries':'Vague : la nôtre';nom();",
        "const nom=()=>b.textContent='Vague : '+({1:'Séries',2:'avec lèvre'}[window.__vague]||'la nôtre');nom();")
    h = remplace(h, "window.__serie=!window.__serie;try{localStorage.setItem('vagueSerie',window.__serie?'1':'0')}catch(x){}nom();",
        "window.__vague={0:'2',2:'1',1:'0'}[window.__vague]||'0';window.__serie=window.__vague==='1';window.__levre=window.__vague==='2';try{localStorage.setItem('vagueSerie',window.__vague)}catch(x){}nom();")
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
