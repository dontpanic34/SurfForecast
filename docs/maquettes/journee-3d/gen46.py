# Eau et écume : les images générées par le propriétaire, posées sur la mer en 3D (raccords corrigés, deux échelles).
import base64,io
import numpy as np
from PIL import Image,ImageFilter
def raccord(n,eau):
    im=Image.open(n).convert('RGB').resize((512,512),Image.LANCZOS)
    a=np.asarray(im).astype(float)
    if eau: a=a-np.asarray(im.filter(ImageFilter.GaussianBlur(60))).astype(float)+a.mean((0,1))  # plus de dégradé
    u=np.abs(np.arange(512)-255.5)/255.5
    w=1-np.clip((u-.6)/.4,0,1); W=(w[None,:]*w[:,None])[...,None]
    b=np.roll(a,(256,256),(0,1))
    m=a.mean((0,1)); o=(a-m)*W+(b-m)*(1-W); o=o/np.sqrt(W**2+(1-W)**2)+m
    x=io.BytesIO();Image.fromarray(np.clip(o,0,255).astype('uint8')).save(x,'WEBP',quality=82)
    return 'data:image/webp;base64,'+base64.b64encode(x.getvalue()).decode(),o
E,oe=raccord('eau_gemini.webp',True);F,of=raccord('ecume_gemini.webp',False)
moy=oe.mean((0,1))/255
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a,s.count(a));s=s.replace(a,b)
rep("const seaFS=`precision highp float;","const seaFS=`precision highp float;uniform sampler2D eau,ecm;")
# la surface : le détail de la photo, teinté par la profondeur ; deux tailles croisées qui glissent avec le vent
rep("vec3 v=normalize(eye-P), sun=normalize(vec3(-.35,.55,.62));",
 "vec2 ew=vec2(dot(p,WD),dot(p,vec2(-WD.y,WD.x)));vec3 t1=texture2D(eau,ew/110.+vec2(-t*.016,t*.003)+n.xz*.05).rgb,t2=texture2D(eau,vec2(.8*p.x-.6*p.y,.6*p.x+.8*p.y)/41.+vec2(t*.006,-t*.024)).rgb;\n"
 "  vec3 det=(t1+t2)*.5/vec3(%.3f,%.3f,%.3f);det=max(vec3(0.),1.+(det-1.)*4.2);col*=mix(vec3(1.),det,.9);\n"%tuple(moy)+
 "  vec3 v=normalize(eye-P), sun=normalize(vec3(-.35,.55,.62));")
rep("col=mix(col, sky(rr), clamp(fr*1.15+.04,0.,.75));","col=mix(col, sky(rr)*mix(vec3(1.),det,.55), clamp(fr*1.15+.04,0.,.68));")
# l'écume : la dentelle de la photo remplace les cellules calculées
a=s.index("vec2 w=p*.23+vec2(fn,lace)*1.6+vec2(0.,t*.12);");b=s.index("float dense=",a)
s=s[:a]+"""vec2 w=p+vec2(fn,lace)*5.+vec2(0.,t*.5);
    float tex1=texture2D(ecm,w/23.).g, tex2=texture2D(ecm,vec2(.8*w.x+.6*w.y,-.6*w.x+.8*w.y)/9.5+.37).g;
    float web=smoothstep(.06,.72,max(tex1,tex2*.85));
    """+s[b:]
rep("float torn=clamp(foam*(.5+1.1*web)+dense*.6,0.,1.);","float torn=clamp(foam*(.18+1.75*web)+dense*.55,0.,1.);")
rep("col=mix(col, white, foam);","white*=.80+.28*texture2D(ecm,p/6.5+vec2(t*.03,t*.11)).g;\n  col=mix(col, white, foam);\n  // Dentelle qui traîne entre les vagues et au bord.\n  float tr=texture2D(ecm,p/31.+vec2(t*.004,t*.02)).g*texture2D(ecm,p/13.+.5).g;\n  col=mix(col,vec3(.90,.94,.95),smoothstep(.12,.55,tr+.35*zone*tex0(p))*(1.-smoothstep(25.,90.+40.*H,p.y))*.8*smoothstep(0.,.3,H));")
rep("void main(){\n  vec2 p=B; float e=1.2;","float tex0(vec2 p){return texture2D(ecm,p/19.+vec2(0.,t*.03)).g;}\nvoid main(){\n  vec2 p=B; float e=1.2;")
# chargement
rep("const sabT=gl.createTexture(),sabPret=","""const photo=(u,src)=>{const x=gl.createTexture(),i=new Image();i.onload=()=>{gl.activeTexture(33984+u);gl.bindTexture(3553,x);gl.texImage2D(3553,0,6407,6407,5121,i);gl.generateMipmap(3553);for(const [k,v] of [[10241,9987],[10240,9729],[10242,10497],[10243,10497]])gl.texParameteri(3553,k,v);const an=gl.getExtension('EXT_texture_filter_anisotropic');an&&gl.texParameterf(3553,an.TEXTURE_MAX_ANISOTROPY_EXT,8);gl.activeTexture(33984);};i.src=src;};photo(14,'__E__');photo(15,'__F__');
const sabT=gl.createTexture(),sabPret=""".replace('__E__',E).replace('__F__',F))
open('src.html','w').write(s)
s=open('src.html').read()
rep("const U=reg(sea,g);gl.uniform1f(U('hole'),g===seaG?1:0);","const U=reg(sea,g);gl.uniform1i(U('eau'),14);gl.uniform1i(U('ecm'),15);gl.uniform1f(U('hole'),g===seaG?1:0);")
open('src.html','w').write(s)
# Vue Dune : plus de ville ni de photo aérienne floue devant, du vrai sable et des oyats.
s=open('src.html').read()
rep("uniform float TZ,H,GR;\n// Deux","uniform float TZ,H,GR,PL;\n// Deux")
rep("float zs=smoothstep(-34.,-16.,P.y); if(P.y>-34.) c=mix(c,sableVrai(),zs);",
    "float zs=max(smoothstep(-34.,-16.,P.y),PL*smoothstep(-240.,-200.,P.y)); if(zs>0.) c=mix(c,sableVrai(),zs);")
rep("gl.uniform1i(U('img'),0);};","gl.uniform1i(U('img'),0);gl.uniform1f(U('PL'),zc>.4?1:0);};")
rep(" sol(bati);attr(bati,'a',bpos,3);"," if(zc<=.4){sol(bati);attr(bati,'a',bpos,3);")
rep("sol(trees);attr(trees,'a',tpos,3);attr(trees,'c',tcol,3,5121,true);gl.drawArrays(4,0,tn);","sol(trees);attr(trees,'a',tpos,3);attr(trees,'c',tcol,3,5121,true);gl.drawArrays(4,0,tn);}")
s=s.replace("const [k,v] of [[10241,9987],[10240,9729],[10242,10497],[10243,10497]])gl.texParameteri(3553,k,v);","const [k,v] of [[10241,9987],[10240,9729],[10242,10497],[10243,10497]])gl.texParameteri(3553,k,v);{const an=gl.getExtension('EXT_texture_filter_anisotropic');an&&gl.texParameterf(3553,an.TEXTURE_MAX_ANISOTROPY_EXT,8);}")
rep('<canvas id="rain"></canvas>','<canvas id="rain"></canvas><canvas id="oy" width="868" height="698" style="left:0;top:0;width:868px;height:698px;pointer-events:none"></canvas>')
rep("function lumiere(){","""/* oyats au premier plan de la vue Dune, dessinés */
function oyats(){const c=$('oy'),sea=$('sea'),sc=$('scene');if(!c)return;const g=c.getContext('2d');g.clearRect(0,0,868,698);
 const zc0=window.__zc==null?1:window.__zc,op=Math.max(0,1-Math.abs(zc0-1)*2.5);if(op<=0)return;
 const bas=sc.offsetHeight-(parseFloat(sea.style.top)||0),el=elev(shown),l=(.22+.78*ss(-.34,.3,el))*(1-.3*Math.min(1,at(rain,shown)*1.6)),v=Math.min(1,at(wind,shown)/45),t=performance.now()/1000;
 const r=i=>{const x=Math.sin(i*91.7+3.1)*43758.5453;return x-Math.floor(x);};let n=0;
 g.globalAlpha=op;g.lineCap='round';
 const touffe=(x,y,h,nb)=>{const o=g.createRadialGradient(x,y,2,x,y,h*.55);o.addColorStop(0,'rgba(60,45,20,.38)');o.addColorStop(1,'rgba(60,45,20,0)');g.fillStyle=o;g.save();g.translate(x,y);g.scale(1,.28);g.translate(-x,-y);g.beginPath();g.arc(x,y,h*.55,0,7);g.fill();g.restore();
  for(let k=0;k<nb;k++){n++;const a=r(n),b=r(n+.5),d=r(n+.9),x0=x+(a-.5)*h*.42,H=h*(.45+.62*b),p=(d-.5)*H*1.05+v*H*.45+Math.sin(t*(1.4+a)+n)*H*.025*(1+v*2),
    x1=x0+p,y1=y-H+Math.abs(p)*.34,cx=x0+p*.22,cy=y-H*.92,e=1.3+2.3*r(n+.2)*h/170,
    col=[[176,166,104],[143,142,82],[196,178,116],[108,116,66],[214,196,138]][(k*3+n)%5].map(q=>q*l|0);
   g.fillStyle=`rgb(${col})`;g.beginPath();g.moveTo(x0-e,y);g.quadraticCurveTo(cx-e*.7,cy,x1,y1);g.quadraticCurveTo(cx+e*.7,cy+e*.5,x0+e,y);g.fill();}};
 touffe(18,bas-4,190,75);touffe(96,bas+14,130,45);touffe(852,bas-2,176,70);touffe(770,bas+18,112,38);touffe(150,bas-92,50,22);touffe(726,bas-104,44,20);
 g.globalAlpha=1;}
setInterval(oyats,100);
function lumiere(){""")
open('src.html','w').write(s)
