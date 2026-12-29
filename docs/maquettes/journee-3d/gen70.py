# « Avec lèvre » refaite d'après les photos : un pic qui s'ouvre des deux côtés. Le ruban turquoise disparaît ;
# à sa place, une nappe d'écume par vague, qui épouse la face, tombe de la crête, rebondit et devient le rouleau.
# Sa place (crête, hauteur, âge de la casse) est calculée une fois par image dans une petite texture.
# Usage (après gen63) : python3 -I gen70.py page.html [...]
import sys
module = r"""
/* notre vague + lèvre : 1) la ligne de crête de chaque vague, calculée dans une petite image */
const NC=261,NV5=5;
const lcVS=`attribute vec2 k;void main(){gl_Position=vec4(k,0.,1.);}`;
const lcFS=`precision highp float;uniform float HX;${NOISE}${BASE}${WAVE}
vec2 deux(float v){v=clamp(v,0.,.99999)*255.;return vec2(floor(v)/255.,fract(v));}
float phase(float x,float z){float ph,amp;swell(vec2(x,z),ph,amp);return ph;}
void main(){
  vec2 c=floor(gl_FragCoord.xy);float x=(c.x-130.)*2.+HX,l=floor(c.y*.5);
  // rang 0 : la vague qui finit au bord ; les suivantes arrivent du large
  float k=floor(phase(HX,0.))+l;
  // départ : formule de l'eau peu profonde, puis quatre corrections
  float C=max(k-CY.x-x*KX.x-.19,0.)*G*S*TT.x*.5,z=clamp((C*C/G-D0)/S,-5.,420.);
  for(int i=0;i<4;i++){float e=phase(x,z+1.)-phase(x,z-1.);z+=clamp((k-phase(x,z))*2./max(e,.004),-20.,20.);}
  z=clamp(z,-10.,440.);
  float d,st,zb,ph,amp;vec2 p=vec2(x,z);surf(p,d,st,zb,ph,amp);
  if(c.y-2.*l<.5){float Y=wave(p,0.,st,zb,k,amp);gl_FragColor=vec4(deux((z+10.)/460.),deux(Y/60.));}
  else gl_FragColor=vec4(deux((casseQ(p,0.,k,amp)+8.)/64.),mod(k,64.)/255.,exp(-pow((x-xpic(k))/32.,2.)));
}`;
/* 2) la nappe : V=0 au pied de la face, 1 à la crête, au-delà les embruns */
const lvVS=`attribute vec2 a;uniform sampler2D tC;uniform mat4 m;uniform vec3 eye;uniform float TZ,HX,RW;varying vec4 N;varying vec3 I;
${NOISE}${BASE}
float un(vec2 c){return c.x+c.y/255.;}
void main(){
  float x=(a.x-130.)*2.+HX,v=a.y;
  vec4 c=texture2D(tC,vec2((a.x+.5)/261.,(RW*2.+.5)/10.)),e=texture2D(tC,vec2((a.x+.5)/261.,(RW*2.+1.5)/10.));
  float z=un(c.xy)*460.-10.,Y=un(c.zw)*60.,q=un(e.xy)*64.-8.,on=onsh();
  float D=T*sqrt(G*(S*max(z,0.)+D0))*.045,br=smoothstep(0.,1.2,q);
  float w=min(v,1.),av=D*sqrt(-log(max(w,.035)));
  // la lèvre part en avant, puis le rouleau garde le ventre rond
  av+=Y*(.30*sin(3.1416*clamp(q*.8,0.,1.))*(1.-w)*w*3.+br*.30*sin(3.1416*w)*(.7+.6*sn(vec2(x*.16,t*.8))));
  float hs=max(v-1.,0.),y=Y*w+hs*(Y*.75+.8);
  av+=hs*Y*(on*.7-.15);
  vec3 o=vec3(x,y+.1,z-av+TZ);
  N=vec4(x,v,q,Y);
  I=vec3(smoothstep(3.,22.,z)*smoothstep(.25,.9,Y)*smoothstep(-2.6,-1.6,q)*(1.-smoothstep(14.,22.,q)),length(eye-o),floor(e.z*255.+.5)*3.7); // le grain suit la vague, pas son rang
  gl_Position=m*vec4(o,1.);
  // un peu d'avance vers l'oeil : la nappe est plus fine que le maillage de la mer
  vec4 b=m*vec4(o+normalize(eye-o)*4.,1.);gl_Position.z=b.z/b.w*gl_Position.w;
  if(I.x<.004&&abs(q-3.)>3.)gl_Position=vec4(2.,2.,2.,1.);
}`;
const lvFS=`precision highp float;uniform sampler2D grain;uniform vec3 JR,HZ;uniform float GR;varying vec4 N;varying vec3 I;
${BASE.replace('float sn(','float vn(vec2 p){return 0.;}\nfloat sn(')}
float vt(vec2 p){vec2 i=floor(p),f=p-i;f=f*f*(3.-2.*f);return texture2D(grain,(i+f+.5)/256.).r;}
float fb2(vec2 p){return .62*vt(p)+.38*vt(p*2.03+17.1);}
float billow(vec2 p){float a=.55,s=0.;mat2 r=mat2(.8,.6,-.6,.8);p=r*p;
  for(int i=0;i<3;i++){float w=vt(p),n=abs(2.*w-1.);s+=a*(.45*n*(2.-n)+.55*w+.06);p=r*p*2.15+9.2;a*=.5;}return s;}
void main(){
  if(I.x<.01)discard;
  float x=N.x,v=N.y,q=N.z,Y=N.w,h=v*Y,on=onsh(),g=I.z;
  float ech=1./(1.+.10*Y),loin=1./(1.+I.y/900.);
  // la chute : la matière descend avec la lèvre, puis le rouleau tourne sur place (vitesse constante : rien ne se cisaille avec le temps)
  float ch=t*1.2+Y*.9*clamp(q,0.,1.2);
  vec2 pf=vec2(x,h+ch)*ech;
  float gros=vt(vec2(x*.16+g,t*.25)),doigt=fb2(vec2(x*.55*ech+g,(h+ch)*.16)),fin=vt(vec2(x*2.1*ech,(h+ch)*.42*ech));
  // bas de l'écume : reste à la crête, tombe en s'accélérant, touche l'eau à q=1
  float qq=clamp(q+(gros-.5)*.5,0.,1.),bas=1.-1.02*pow(qq,1.6);
  float jag=(doigt-.5)*.42+(fin-.5)*.14,tombe=smoothstep(0.,.25,qq);
  float corps=smoothstep(bas-.05,bas+.09+.08*(1.-qq),v+jag*mix(.12,1.,tombe)*step(.001,bas+.02))*smoothstep(-.35,.15,q+(doigt-.5)*.5);
  // haut du rouleau : bosselé, jamais une ligne droite
  float bos=billow(vec2(x*.13*ech+g,t*.13+q*.05)),haut=1.03+max(bos-.45,-.06)*.40*smoothstep(.6,2.,q);
  corps*=1.-smoothstep(haut-.02,haut+.13,v+(fin-.5)*.16);
  // pied : la gerbe du rebond, puis une frange qui s'effiloche
  corps*=mix(1.,smoothstep(-.4,.5,h+(doigt-.55)*1.1),smoothstep(.8,1.3,q));
  // embruns : fibres dressées au-dessus de la crête, couchées par le vent
  float s=(v-1.)*(Y*.75+.8),lean=x+s*(.12+WD.x*.45);
  float fib=.40*vt(vec2(lean*1.1+g,s*.24-t*1.1))+.30*vt(vec2(lean*2.7,s*.55-t*2.1))+.30*fb2(vec2(lean*.8+s*.3,s*.8-t*1.6)+g),pan=.55*vt(vec2(lean*.13+g,s*.1-t*.35))+.45*vt(vec2(lean*.47,s*.2-t*.8));
  float vie=smoothstep(-.7,.6,q)*(1.-smoothstep(1.3,5.5,q)),ht=(.45+1.5*pan*pan+.35*pan)*(1.05+.40*max(-on,0.)-.45*max(on,0.))*smoothstep(.4,2.4,Y);
  float r=max(v-.93,0.)/max(ht*vie,.02);
  float emb=vie*smoothstep(.74,1.02,v)*(1.-smoothstep(2.2,2.65,v))*exp(-1.5*r*r)*smoothstep(-.05,.90,fib*1.25+.45*(1.-1.5*r));
  // reflet pâle de l'écume sur la face, juste sous la lèvre qui tombe
  float refl=.16*smoothstep(.05,.9,q)*(1.-smoothstep(1.,1.6,q))*smoothstep(0.,.5,v)*(1.-smoothstep(.8,1.,v))*(.6+.4*vt(vec2(x*.6,h*.05)));
  // relief de la mousse : bouillons éclairés d'en haut, creux bleutés
  vec2 bp=pf*vec2(.70,.66)+g;
  float b0=billow(bp),lit=(b0-billow(bp+vec2(-.16,.34)))*loin;
  vec2 gp=mat2(.8,.6,-.6,.8)*pf*vec2(.27,.25)+3.;float g0=vt(gp),lit2=g0-vt(gp+vec2(-.1,.45));
  float jour=.67+1.25*lit+.95*lit2+.5*(b0-.55)+.28*(fin-.5)*loin+.45*(clamp(v,0.,1.)-.5)*smoothstep(.3,1.5,q);
  // à la chute, des filets verticaux
  float fil=vt(vec2(x*1.5*ech,(h+ch)*.11));jour+=.45*(fil-.5)*(1.-smoothstep(1.,2.2,q));
  vec3 c=mix(vec3(.45,.60,.68),vec3(1.,.995,.975),clamp(jour,0.,1.));
  // la dentelle s'ouvre avec l'âge
  float trou=smoothstep(.30,.62,b0+.40-smoothstep(5.,18.,q)*.55);
  corps*=mix(1.,trou,smoothstep(3.,9.,q));
  // liseré : la crête blanchit d'abord, en avance sur la chute
  float lis=smoothstep(.90,.97,v)*(1.-smoothstep(1.,1.07,v))*smoothstep(-1.9,-.2,q+(doigt-.5)*1.6)*(1.-smoothstep(.3,1.,q));
  corps=max(corps,lis*.9);
  float A=corps;
  c=mix(vec3(.93,.965,.98),c,A/max(A+emb*(1.-A),.001));
  A=A+emb*(1.-A);
  c=mix(vec3(.62,.80,.82),c,A/max(A+refl*(1.-A),.001));A=A+refl*(1.-A);
  A*=smoothstep(0.,.5,I.x);
  if(A<.012)discard;
  c=mix(c,vec3(dot(c,vec3(.3,.5,.2)))*vec3(.90,1.,1.05),GR)*JR;c=mix(c,HZ,smoothstep(500.,7000.,I.y));
  gl_FragColor=vec4(c,A);
}`;
let lv,lvG,lc,lcT,lcF;
"""
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    assert 'casseQ' not in h, f + ' : déjà fait'
    # l'ancien ruban s'en va
    a = h.index("\n/* notre vague + lèvre : un ruban"); b = h.index("let lv,lvG;\n", a)
    h = h[:a] + module.rstrip('\n') + h[b + len("let lv,lvG;"):]
    h = remplace(h, "lvG=grid(lin(-260,260,521),lin(0,1,18));",
        "lc=prog(lcVS,lcFS);lvG=grid(lin(0,260,261),[0,.12,.25,.4,.55,.7,.82,.92,1,1.15,1.35,1.65,2.1,2.7]);"
        "lcT=gl.createTexture();gl.bindTexture(3553,lcT);gl.texImage2D(3553,0,6408,NC,2*NV5,0,6408,5121,null);"
        "for(const[k,v]of[[10241,9728],[10240,9728],[10242,33071],[10243,33071]])gl.texParameteri(3553,k,v);"
        "lcF=gl.createFramebuffer();gl.bindFramebuffer(36160,lcF);gl.framebufferTexture2D(36160,36064,3553,lcT,0);gl.bindFramebuffer(36160,null);")
    # la ligne de crête, avant le dessin
    h = remplace(h, "\n gl.viewport(0,0,w,h);gl.enable(2929);gl.disable(3042);",
        "\n if(window.__levre){clean();reg(lc,nearG);gl.activeTexture(33989);gl.bindTexture(3553,null);gl.activeTexture(33984);at2(lc,'k',kb,2);gl.bindFramebuffer(36160,lcF);gl.viewport(0,0,NC,2*NV5);gl.drawArrays(5,0,4);gl.bindFramebuffer(36160,null);}"
        "\n gl.viewport(0,0,w,h);gl.enable(2929);gl.disable(3042);")
    # le dessin : une nappe par vague, du large vers le bord ; elle remplace aussi les points d'embruns
    a = h.index(" if(window.__levre){clean();const U=reg(lv,nearG);"); b = h.index("\n", a)
    h = h[:a] + (" if(window.__levre){clean();const U=reg(lv,nearG);gl.activeTexture(33989);gl.bindTexture(3553,lcT);gl.activeTexture(33984);gl.uniform1i(U('tC'),5);"
        "at2(lv,'a',lvG.vb,2);gl.bindBuffer(34963,lvG.ib);gl.depthMask(false);for(let g=NV5-1;g>=0;g--){gl.uniform1f(U('RW'),g);gl.drawElements(4,lvG.n,5123,0);}}") + h[b:]
    h = remplace(h, "if(H>.2&&!SR.on){clean();const U=reg(emb,nearG);", "if(H>.2&&!SR.on&&!window.__levre){clean();const U=reg(emb,nearG);")
    # --- la forme de la vague ---
    # âge de la casse : <0 avant, 0 à 1 la lèvre tombe, >1 le rouleau. Lu à la crête pour toute la face.
    h = remplace(h, "// d : place dans la vague (0 à la crête, négatif devant, côté plage).", """float zPic(float x,float ph,float amp){float Z0=clamp(62.+17.*HB*amp,75.,150.);return max(Z0-.72*max(abs(x-xpic(ph))-5.,0.),Z0*.42);}
float casseQ(vec2 p,float d,float ph,float amp){
  float zc=p.y-d*T*sqrt(G*(S*max(p.y,0.)+D0));
  return (zPic(p.x,ph,amp)-zc+4.*(sn(vec2(p.x*.07,floor(ph+.5)*.9))-.5))/(4.5+1.4*HB);
}
// d : place dans la vague (0 à la crête, négatif devant, côté plage).""")
    a = h.index("    float Z0=clamp(62.+17.*HB*amp,75.,150.);\n"); b = h.index("  }", a)
    h = h[:a] + "    zb=zPic(p.x,ph,amp);\n    st=clamp(casseQ(p,d,ph,amp),0.,1.);\n" + h[b:]
    a = h.index("  bore*=1.+DR*(.95*exp("); b = h.index("\n", a)
    h = h[:a] + """  float fond=1.;
  if(DR>.5){
    // l'amas de mousse garde la hauteur de la crête, un peu plus haut au centre : jamais sous les épaules.
    // Il ne baisse qu'avec toute la vague, une fois qu'elle a cassé partout et qu'elle approche du bord.
    float dx=p.x-xpic(ph),Z0=clamp(62.+17.*HB*amp,75.,150.);
    float haut=1.28*HB*amp*(1.+.5*steep)*(1.+.3*exp(-pow(dx/70.,2.)));
    bore=haut*prof*(1.+.05*exp(-pow(dx/45.,2.))+.14*(boil-.35));
    fond=mix(.36,1.,smoothstep(.44,.76,p.y/Z0))*mix(.6,1.,smoothstep(0.,.35*Z0,p.y));
  }""" + h[b:]
    h = remplace(h, ",bore,smoothstep(.35,1.,st));", ",bore,smoothstep(.35,1.,st))*fond;")
    h = remplace(h, "  y+=H*1.1*smoothstep(.2,.55,st)", "  y+=(1.-DR)*H*1.1*smoothstep(.2,.55,st)")
    h = remplace(h, "  float crest=exp(-pow(d/.07,2.));\n", "  if(DR>.5)return 0.;\n  float crest=exp(-pow(d/.07,2.));\n")
    # --- la couleur de la mer, seulement avec la lèvre ---
    h = remplace(h, "  vec3 rr=reflect(-v,n); rr.y=abs(rr.y);", """  if(DR>.5){
    // la face : sombre au pied, vert d'eau vers la crête où le jour traverse, stries de l'eau aspirée
    float fz=smoothstep(.03,.40,hz/e)*(1.-.85*smoothstep(.75,1.,SW.y)),hr=clamp(h/(2.*HB*SW.w),0.,1.);
    float str=vt(vec2(p.x*.45,h*.22-t*.5))*.6+vt(vec2(p.x*1.3,h*.4-t*.7))*.4;
    vec3 fa=mix(vec3(.030,.135,.180),vec3(.050,.225,.275),smoothstep(0.,.75,hr));
    fa=mix(fa,vec3(.085,.310,.340),smoothstep(.55,1.05,hr)*.75);
    // la lèvre sort de la même eau : juste avant de blanchir, le haut s'amincit et s'éclaircit
    fa=mix(fa,vec3(.150,.400,.420),smoothstep(.55,1.,hr)*smoothstep(.0,.35,SW.y)*.7);
    // devant l'écume, l'eau est laiteuse, pas noire
    col=mix(col,vec3(.50,.68,.72),.75*smoothstep(.75,1.,SW.y)*smoothstep(.0,.25,hz/e));
    col=mix(col,fa*(.86+.28*mix(.5,str,k)),fz*.9);
  }
  vec3 rr=reflect(-v,n); rr.y=abs(rr.y);""")
    h = remplace(h, "  float foam=clamp(max(levre,roll)+trail*.9,0.,1.)", "  if(DR>.5){levre=0.;curtain=0.;trail*=1.-.95*smoothstep(-.24,-.15,d0)*(1.-smoothstep(-.02,.03,d0))*(1.-smoothstep(.2,.9,st));}\n  float foam=clamp(max(levre,roll)+trail*.9,0.,1.)")
    h = remplace(h, "  float zone=mix(st, ", "  if(DR>.5){float id=floor(ph)+floor(CY.x);zm=max(62.+17.*HB*amp-.72*max(abs(p.x-12.-22.*sin(id*2.4))-5.,0.),30.);}\n  float zone=mix(st, ")
    h = remplace(h, "col*=1.-.45*smoothstep(.0,.35,st)", "col*=1.-(.45-.30*DR)*smoothstep(.0,.35,st)")
    # pas de moutons du vent plaqués sur la face lisse
    h = remplace(h, "fbt(vec2(wp.x*.13-t*.9,wp.y*.06)))*.85);", "fbt(vec2(wp.x*.13-t*.9,wp.y*.06)))*.85*(1.-DR*smoothstep(-.30,-.20,d0)*(1.-smoothstep(.0,.06,d0))*(1.-smoothstep(220.,420.,p.y))));")
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
