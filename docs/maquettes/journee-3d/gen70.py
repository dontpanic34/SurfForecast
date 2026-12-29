# « Avec lèvre » refaite d'après les photos : un pic qui s'ouvre des deux côtés. Le ruban turquoise disparaît ;
# à sa place, une nappe d'écume par vague, qui épouse la face, tombe de la crête, rebondit et devient le rouleau.
# Sa place (crête, hauteur, âge de la casse) est calculée en JavaScript et passée en attributs de sommets :
# ni rendu vers une texture, ni lecture de texture au sommet, et un shader de moins à compiler.
# Usage (après gen63) : python3 -I gen70.py page.html [...]
import sys
module = r"""
/* notre vague + lèvre : 1) la ligne de crête de chaque vague, calculée ici avec les mêmes formules que le shader */
const LC=121,LR=[0,.12,.27,.45,.65,.85,1,1.2,1.6,2.7],LN=5,lvD=new Float32Array(LC*LR.length*LN*4),lvK=new Float32Array(LN);
const crete=(()=>{const S=.02,D0=.6,G=9.81,pi2=6.28318,fr=Math.fround,ff=v=>v-Math.floor(v),st=(a,b,x)=>{x=Math.min(1,Math.max(0,(x-a)/(b-a)));return x*x*(3-2*x);},mi=(a,b,k)=>a+(b-a)*k;
 // le bruit du shader, en simple précision comme lui
 const h21=(x,y)=>{x=ff(fr(fr(x-289*Math.floor(x/289))*fr(123.34)));y=ff(fr(fr(y-289*Math.floor(y/289))*fr(456.21)));const d=x*(x+45.32)+y*(y+45.32);return ff((x+d)*(y+d));};
 const vn=(x,y)=>{const i=Math.floor(x),j=Math.floor(y);let u=x-i,v=y-j;u*=u*(3-2*u);v*=v*(3-2*v);return mi(mi(h21(i,j),h21(i+1,j),u),mi(h21(i,j+1),h21(i+1,j+1),u),v);};
 const sn=(x,y)=>.65*vn(.8*x-.6*y,.6*x+.8*y)+.35*vn((.6*x+.8*y)*2.1+7.3,(-.8*x+.6*y)*2.1+7.3);
 let amp=1,P,TT,KX,CY;
 const cyc=(z,i)=>{const T=TT[i],h=S*Math.max(z,0)+D0,hs=G*T*T/39.478;return 2*Math.sqrt(G*Math.min(h,hs))/(G*S*T)+Math.max(h-hs,0)/(S*Math.sqrt(G*hs)*T)+CY[i];};
 const phase=(x,z)=>{const f=cyc(z,0)+x*KX[0];let a=1,b=0;for(let i=1;i<4;i++){const w=[0,.38,.29,.2][i],g=pi2*(cyc(z,i)+x*KX[i]-f+[0,.13,.47,.71][i]);a+=w*Math.cos(g);b+=w*Math.sin(g);}
  amp=mi(.28+.64*Math.hypot(a,b),.97,.68);return f+Math.atan2(b,a)/pi2+.19+.06*Math.sin(x*.026+z*.006+1)+.05*Math.sin(x*.011-z*.009+2.4);};
 // remplit lvD : pour chaque vague (la plus proche du bord d'abord), z, hauteur, âge ; rend les vagues à dessiner
 return(o)=>{({TT,KX}=o.cp);CY=o.CY.map(fr);const{t,H,HB,T,W,wd,hx,pas}=o,on=-wd[1]*st(3,14,W),fo=Math.min(W/45,1.3),ck=fo*(.55+.45*on),k0=Math.floor(phase(hx,0)),R=LR.length,vues=[];
  for(let l=0;l<LN;l++){const k=k0+l,id=((k%64)+64)%64,xp=12+22*Math.sin(k*2.4);lvK[l]=id*3.7;let z=0,vue=false;
   for(let c=0;c<LC;c++){const x=(c-(LC-1)/2)*pas+hx;
    if(!c){const C=Math.max(k-CY[0]-x*KX[0]-.3,0)*G*S*T*.5;z=Math.min(420,Math.max(-5,(C*C/G-D0)/S));if(l>2&&z>260+4*HB)break;} // trop au large : rien à dessiner
    for(let i=c?2:6;i--;){const a=phase(x,z+1),b=phase(x,z-1);z+=Math.max(-20,Math.min(20,(k-phase(x,z))*2/Math.max(a-b,.004)));}
    z=Math.max(-10,Math.min(440,z));phase(x,z);
    const Z0=Math.max(75,Math.min(150,62+17*HB*amp)),dx=x-xp,zb=Math.max(Z0-.72*Math.max(Math.abs(dx)-5,0),Z0*.42),
     q=(Math.sqrt(G*(S*(zb+1.1*Math.sin(x*.19+id*2.7)+.8*Math.sin(x*.37-id*1.9))+D0))-Math.sqrt(G*(S*Math.max(z,0)+D0)))*2/(G*S)/(.4+.95*Math.sqrt(HB)),s=Math.min(1,Math.max(0,q)),
     ha=1.28*HB*amp*(1.5-.5*st(zb,zb+40+25*H,z))*(1+.3*Math.exp(-dx*dx/4900)),
     bo=.5+.20*Math.sin(x*.11+t*.3)+.17*Math.sin(x*.23-t*.4+2)+.12*Math.sin(x*.41+t*.6+4);
    let Y=mi(ha,ha*(1.05+.09*Math.exp(-dx*dx/1764)+.2*(bo-.32)),st(.35,1,s))*mi(.36,1,st(.44,.76,z/Z0))*mi(.6,1,st(0,.35*Z0,z));
    if(ck>.05&&q>-3&&q<29){const a=x*wd[0]+z*wd[1],b=-x*wd[1]+z*wd[0];Y+=st(4,90,z)*ck*(sn(a*.11-t*.55,b*.045)*2.6*(1-.5*s)+vn(a*.23-t*.8,b*.1+4)*1.2);}
    Y*=st(-7,6+6*H,z);
    if(z>3&&q>-2.6&&q<28)vue=true;
    for(let r=0,i=(l*R*LC+c)*4;r<R;r++,i+=LC*4){lvD[i]=z;lvD[i+1]=Y;lvD[i+2]=q;lvD[i+3]=x;}}
   if(vue)vues.unshift(l);}
  return vues;};})();
/* 2) la nappe : a.y=0 au pied de la face, 1 à la crête, au-delà les embruns */
const lvVS=`attribute vec2 a;attribute vec4 c;uniform mat4 m;uniform vec3 eye;uniform vec2 WD;uniform float t,T,W,TZ;varying vec4 N;varying vec2 I;
void main(){
  float z=c.x,Y=c.y,q=c.z,x=c.w,v=a.y,on=-WD.y*smoothstep(3.,14.,W);
  float D=T*sqrt(9.81*(.02*max(z,0.)+.6))*.045,br=smoothstep(0.,1.2,q);
  float w=min(v,1.),av=D*sqrt(-log(max(w,.035)));
  // la lèvre part en avant, puis le rouleau garde le ventre rond
  av+=Y*(.30*sin(3.1416*clamp(q*.8,0.,1.))*(1.-w)*w*3.+br*.30*sin(3.1416*w)*(1.+.3*sin(x*.31+t*.8)));
  float hs=max(v-1.,0.);
  av+=hs*Y*(on*.7-.15);
  vec3 o=vec3(x,Y*w+hs*(Y*.75+.8)+.1,z-av+TZ),vers=eye-o;
  N=vec4(x,v,q,Y);
  I=vec2(smoothstep(3.,22.,z)*smoothstep(.25,.9,Y)*smoothstep(-2.6,-1.6,q)*(1.-smoothstep(20.,28.,q)),length(vers));
  gl_Position=m*vec4(o,1.);
  // un peu d'avance vers l'oeil : la nappe est plus fine que le maillage de la mer
  vec4 b=m*vec4(o+vers/I.y*4.,1.);gl_Position.z=b.z/b.w*gl_Position.w;
}`;
const lvFS=`precision highp float;uniform sampler2D grain;uniform vec3 JR,HZ;uniform float GR,t,W,RW,VF,TF,CH,EC;uniform vec2 WD;varying vec4 N;varying vec2 I;
float vt(vec2 p){vec2 i=floor(p),f=p-i;f=f*f*(3.-2.*f);return texture2D(grain,(i+f+.5)/256.).r;}
// bouillons de mousse : trois tailles, plis sombres et ventres clairs
const mat2 RO=mat2(.8,.6,-.6,.8);
float billow(vec2 p){float a=.55,s=0.;p=RO*p;
  for(int i=0;i<3;i++){float w=vt(p),n=abs(2.*w-1.);s+=a*(.45*n*(2.-n)+.55*w+.06);p=RO*p*2.15+9.2;a*=.5;}return s;}
void main(){
  if(I.x<.01)discard;
  float x=N.x,v=N.y,q=N.z,Y=N.w,h=v*Y,on=-WD.y*smoothstep(3.,14.,W),g=RW;
  float loin=1./(1.+I.y/900.);
  // une seule vitesse, VF (m/s), avant, pendant et après la chute : CH est le chemin parcouru, compté en JavaScript.
  // L'échelle du grain ne dépend pas de la hauteur du moment : sinon le motif glisserait quand la vague baisse.
  vec2 pf=vec2(x*EC,h*EC+CH);
  float d1=vt(vec2(pf.x*.55+g,pf.y*.32)),gros=vt(vec2(x*.16+g,g*.37)),corps=0.,emb=0.,refl=0.;
  vec3 c=vec3(1.);
  if(v<1.22){
  float fin=vt(pf*vec2(2.1,.42)),doigt=.75*d1+.25*fin;
  // bas de l'écume : reste à la crête, tombe à la vitesse VF, touche l'eau vers q=1 ; bord fondu et effiloché, pas découpé
  float qq=clamp((q+(gros-.5)*.4)*TF*VF/Y,0.,1.02),bas=1.-qq;
  float jag=(doigt-.5)*.50+(fin-.5)*.17,tombe=smoothstep(0.,.25,qq),flou=1.-smoothstep(.9,1.5,q);
  corps=smoothstep(bas-.05-.07*flou*tombe,bas+.09+.15*flou,v+jag*mix(.12,1.,tombe)*step(.001,bas+.02))*smoothstep(-.35,.15,q+(doigt-.5)*.5);
  // bouillons
  vec2 bp=pf*vec2(.70,.66)+g;
  float b0=billow(bp);
  // haut du rouleau : bosselé, jamais une ligne droite
  float bos=.6*gros+.4*d1,haut=.98+.20*bos*smoothstep(.6,2.,q);
  corps*=1.-smoothstep(haut-.03,haut+.12,v+(fin-.5)*.05+(b0-.55)*.10);
  // pied : la gerbe du rebond, puis une frange qui s'effiloche
  corps*=mix(1.,smoothstep(-.4,.5,h+(doigt-.55)*1.1),smoothstep(.8,1.3,q));
  // reflet pâle de l'écume sur la face, juste sous la lèvre qui tombe
  refl=.16*smoothstep(.05,.9,q)*(1.-smoothstep(1.,1.6,q))*smoothstep(0.,.5,v)*(1.-smoothstep(.8,1.,v))*(.6+.4*d1);
  // relief de la mousse : bouillons éclairés d'en haut, creux bleutés
  float lit=(b0-billow(bp+vec2(-.16,.34)))*loin;
  vec2 gp=mat2(.8,.6,-.6,.8)*pf*vec2(.21,.20)+3.;float g0=vt(gp),lit2=g0-vt(gp+vec2(-.12,.42));
  // relief : un peu d'ombre bleutée dans les creux et au-dessus du pied
  float yp=v+(g0-.5)*.5,bourr=(1.-smoothstep(.10,.30,yp))*.10-.14*smoothstep(.12,.34,yp)*(1.-smoothstep(.34,.66,yp));
  float jour=.69+1.25*lit+1.15*lit2+.5*(b0-.55)+.28*(fin-.5)*loin+(.40*(clamp(v,0.,1.)-.5)+bourr)*smoothstep(.3,1.5,q);
  // à la chute, des filets verticaux
  jour+=.45*(d1-.5)*(1.-smoothstep(1.,2.2,q));
  jour=2.*jour-.95;jour=.48+.62*jour/sqrt(1.+jour*jour); // ni bleu bouché, ni blanc brûlé
  c=mix(vec3(.43,.585,.67),vec3(1.,.995,.975),clamp(jour,0.,1.));
  // la dentelle s'ouvre avec l'âge
  float trou=smoothstep(.30,.62,b0+.40-smoothstep(5.,18.,q)*.55);
  corps*=mix(1.,trou,smoothstep(3.,9.,q));
  // liseré : la crête blanchit d'abord, en avance sur la chute
  float lis=smoothstep(.90,.97,v)*(1.-smoothstep(1.,1.07,v))*smoothstep(-1.9,-.2,q+(doigt-.5)*1.6)*(1.-smoothstep(.3,1.,q));
  corps=max(corps,lis*.9);
  }
  if(v>.78){
  // embruns : un voile que le vent arrache à la crête, par paquets, et qui s'effiloche en montant
  float s=(v-1.)*(Y*.75+.8),pousse=.25+WD.x*.9,lean=x-s*pousse-t*.35;
  float paq=vt(vec2(lean*.075+g,t*.22)),pan=.75*paq+.25*gros;
  vec2 np=mat2(.8,.6,-.6,.8)*vec2(lean*.42,s*.40-t*.75)+g;
  float nue=.58*vt(np)+.42*vt(np*2.1+5.3);
  float vie=smoothstep(-.7,.6,q)*(1.-smoothstep(1.3,5.5,q)),ht=(.25+1.9*pan*pan)*(1.05+.40*max(-on,0.)-.45*max(on,0.))*smoothstep(.4,2.4,Y);
  float r=max(v-.95,0.)/max(ht*vie,.02);
  emb=vie*smoothstep(.80,1.03,v)*(1.-smoothstep(2.2,2.65,v))*smoothstep(1.25,.0,r)*smoothstep(.12,.72,nue+.42-.52*r)*(.55+.45*smoothstep(.2,.6,pan));
  }
  float A=corps;
  c=mix(vec3(.93,.965,.98),c,A/max(A+emb*(1.-A),.001));
  A=A+emb*(1.-A);
  c=mix(vec3(.62,.80,.82),c,A/max(A+refl*(1.-A),.001));A=A+refl*(1.-A);
  A*=smoothstep(0.,.5,I.x);
  if(A<.012)discard;
  c=mix(c,vec3(dot(c,vec3(.3,.5,.2)))*vec3(.90,1.,1.05),GR)*JR;c=mix(c,HZ,smoothstep(500.,7000.,I.y));
  gl_FragColor=vec4(c,A);
}`;
let lv=null,lvG,lvB,chute=null,chT=0;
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
    # rien n'est compilé tant que « avec lèvre » n'est pas choisi
    h = remplace(h, "lv=prog(lvVS,lvFS);lvG=grid(lin(-260,260,521),lin(0,1,18));", "")
    # le dessin : une nappe par vague, du large vers le bord ; elle remplace aussi les points d'embruns
    a = h.index(" if(window.__levre){clean();const U=reg(lv,nearG);"); b = h.index("\n", a)
    h = h[:a] + (" if(window.__levre)nappe(reg,clean,at2,{t,cp,CY,H,HB:casse(H,T),T,W,wd:d});") + h[b:]
    # la nappe : du large vers le bord, sans écrire la profondeur ; tous les attributs sont rendus après
    h = remplace(h, "let camT=0;function draw(t){", """function nappe(reg,clean,at2,o){
 if(!lv){lv=prog(lvVS,lvFS);lvG=grid(lin(0,LC-1,LC),LR);lvB=gl.createBuffer();const v=new Float32Array(LC*LR.length*2);for(let r=0,i=0;r<LR.length;r++)for(let c=0;c<LC;c++){v[i++]=c;v[i++]=LR[r];}gl.bindBuffer(34962,lvG.vb);gl.bufferData(34962,v,35044);gl.bindBuffer(34962,lvB);gl.bufferData(34962,lvD.byteLength,35048);}
 // colonnes serrées de près (dune, bord), larges vues du ciel
 const z=Math.min(1,Math.max(0,zc)),vues=crete(Object.assign(o,{hx:maille(),pas:4.4-2.2*z*z*(3-2*z)}));if(!vues.length)return;
 clean();const U=reg(lv,nearG),n=LC*LR.length;at2(lv,'a',lvG.vb,2);gl.bindBuffer(34962,lvB);gl.bufferSubData(34962,0,lvD);
 // durée de la chute, vitesse qui va avec, et chemin parcouru (ajouté image par image : changer d'heure ne le fait pas sauter)
 const tf=.4+.95*Math.sqrt(o.HB),vf=2.5*o.HB/tf,ec=1/(1+.25*o.HB);chute=chute===null?o.t*vf*ec:chute+Math.min(.1,Math.max(0,o.t-chT))*vf*ec;chT=o.t;
 gl.uniform1f(U('TF'),tf);gl.uniform1f(U('VF'),vf);gl.uniform1f(U('EC'),ec);gl.uniform1f(U('CH'),chute);
 const c=gl.getAttribLocation(lv,'c');gl.enableVertexAttribArray(c);gl.bindBuffer(34963,lvG.ib);gl.depthMask(false);
 for(const l of vues){gl.vertexAttribPointer(c,4,5126,false,16,l*n*16);gl.uniform1f(U('RW'),lvK[l]);gl.drawElements(4,lvG.n,5123,0);}
 gl.depthMask(true);clean();gl.bindBuffer(34962,null);gl.bindBuffer(34963,null);
}
let camT=0;function draw(t){""")
    h = remplace(h, "if(H>.2&&!SR.on){clean();const U=reg(emb,nearG);", "if(H>.2&&!SR.on&&!window.__levre){clean();const U=reg(emb,nearG);")
    # --- la forme de la vague ---
    # la crête ondule avec des sinus (et non le bruit haché) : JavaScript retrouve exactement la même
    h = remplace(h, "  ph=f.x + atan(z.y,z.x)/6.28318 + ", "  if(DR>.5)ph=f.x+atan(z.y,z.x)/6.28318+.19+.06*sin(p.x*.026+p.y*.006+1.)+.05*sin(p.x*.011-p.y*.009+2.4);\n  else ph=f.x + atan(z.y,z.x)/6.28318 + ")
    # âge de la casse : <0 avant, 0 à 1 la lèvre tombe, >1 le rouleau. Lu à la crête pour toute la face.
    h = remplace(h, "// d : place dans la vague (0 à la crête, négatif devant, côté plage).", """float zPic(float x,float ph,float amp){float Z0=clamp(62.+17.*HB*amp,75.,150.);return max(Z0-.72*max(abs(x-xpic(ph))-5.,0.),Z0*.42);}
float casseQ(vec2 p,float d,float ph,float amp){
  float zc=p.y-d*T*sqrt(G*(S*max(p.y,0.)+D0));
  // âge en temps de trajet (vitesse racine(g.h)), pas en distance : il avance aussi vite au large qu'au bord
  float i=mod(floor(ph+.5),64.),zp=zPic(p.x,ph,amp)+1.1*sin(p.x*.19+i*2.7)+.8*sin(p.x*.37-i*1.9);
  return (sqrt(G*(S*zp+D0))-sqrt(G*(S*max(zc,0.)+D0)))*2./(G*S)/(.4+.95*sqrt(HB));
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
    bore=.86*haut*prof*(1.05+.09*exp(-pow(dx/42.,2.))+.20*(.18+.20*sin(p.x*.11+t*.3)+.17*sin(p.x*.23-t*.4+2.)+.12*sin(p.x*.41+t*.6+4.)));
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
    // la même eau : juste avant de blanchir, le haut s'amincit et s'éclaircit
    fa=mix(fa,vec3(.150,.400,.420),smoothstep(.55,1.,hr)*smoothstep(.0,.35,SW.y)*.7);
    // devant l'écume, l'eau est laiteuse, pas noire
    col=mix(col,vec3(.50,.68,.72),.75*smoothstep(.75,1.,SW.y)*smoothstep(.0,.25,hz/e));
    col=mix(col,fa*(.86+.28*mix(.5,str,k)),fz*.9);
  }
  vec3 rr=reflect(-v,n); rr.y=abs(rr.y);""")
    h = remplace(h, "  float foam=clamp(max(levre,roll)+trail*.9,0.,1.)", "  if(DR>.5){levre=0.;curtain=0.;trail*=1.-.95*smoothstep(-.24,-.15,d0)*(1.-smoothstep(-.02,.03,d0))*(1.-smoothstep(.2,.9,st));}\n  float foam=clamp(max(levre,roll)+trail*.9,0.,1.)")
    h = remplace(h, "  float zone=mix(st, ", "  if(DR>.5){float id=floor(ph)+floor(CY.x);zm=max(62.+17.*HB*amp-.72*max(abs(p.x-12.-22.*sin(id*2.4))-5.,0.),30.);}\n  float zone=mix(st, ")
    h = remplace(h, "col*=1.-.45*smoothstep(.0,.35,st)", "col*=1.-(.45-.30*DR)*smoothstep(.0,.35,st)")
    # accrochage de l'écume. pp : posé sur l'eau, dérive de 0,3 m/s vers la plage ; pv : repère de la crête, roule de 1 m/s vers la plage
    h = remplace(h, "lace=fbt(p*.7-vec2(t*.2,t*.3));", """lace=DR>.5?0.:fbt(p*.7-vec2(t*.2,t*.3));
  float acc=0.;vec2 pp=p+vec2(0.,t*.3),pv=p;
  if(DR>.5){
    pv=vec2(p.x+7.3*mod(floor(ph+.5)+floor(CY.x),64.),d0*T*sqrt(G*(S*max(p.y,0.)+D0))+t);
    acc=smoothstep(-.11,-.07,d0)*(1.-smoothstep(.05,.12,d0))*smoothstep(.3,.8,st);
    fn=fbt(pp*.22);lace=fbt(pp*.7);
    if(acc>0.){fn=mix(fn,fbt(pv*.22),acc);lace=mix(lace,fbt(pv*.7),acc);}
  }""")
    h = remplace(h, "+vec2(0.,t*.12);\n    float web", "+vec2(0.,DR>.5?t*.07:t*.12);\n    float web")
    h = remplace(h, "    foam=mix(torn,foam,smoothstep(500.,1400.,far));", "    foam=mix(DR>.5?max(torn,foam*acc):torn,foam,smoothstep(500.,1400.,far));")
    h = remplace(h, "vec2 bp=p*.34+vec2(t*.35,t*.9);", "vec2 bp=DR>.5?pp*.34:p*.34+vec2(t*.35,t*.9);")
    h = remplace(h, "lit=bb-billow(bp+vec2(-.22,.38)); }", "lit=bb-billow(bp+vec2(-.22,.38));\n    if(acc>0.){float b1=billow(pv*.34);lit=mix(lit,b1-billow(pv*.34+vec2(-.22,.38)),acc);bb=mix(bb,b1,acc);} }")
    h = remplace(h, "vt(p*1.7+vec2(t*2.,t*3.))", "vt(DR>.5?(acc>.5?pv:pp)*1.7:p*1.7+vec2(t*2.,t*3.))")
    # pas de moutons du vent plaqués sur la face lisse
    h = remplace(h, "fbt(vec2(wp.x*.13-t*.9,wp.y*.06)))*.85);", "fbt(vec2(wp.x*.13-t*.9,wp.y*.06)))*.85*(1.-DR*smoothstep(-.30,-.20,d0)*(1.-smoothstep(.0,.06,d0))*(1.-smoothstep(220.,420.,p.y))));")
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
