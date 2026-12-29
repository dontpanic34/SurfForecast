# Lisible en dix secondes (moins de creux, une vague qui casse à l'ouverture) et un surfeur à l'échelle.
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a,s.count(a)); s=s.replace(a,b)
rep("amp=.28+.64*length(z);","amp=mix(.28+.64*length(z),.97,.68); // séries adoucies : chaque vague montre la taille annoncée")
# à l'ouverture, une vague est sur le point de casser
rep("CY=CY?CY.map((c,i)=>c+Math.min(.1,Math.max(0,t-last))/cp.TT[i]):cp.TT.map(x=>t/x);last=t;",
"""if(!CY){const z=rupture(casse(H,T),1)+16;const cyc=P=>{const h=.02*z+.6,hs=9.81*P*P/39.478,hm=Math.min(h,hs);return 2*Math.sqrt(9.81*hm)/(9.81*.02*P)+Math.max(h-hs,0)/(.02*Math.sqrt(9.81*hs)*P);};
  CY=cp.TT.map((P,i)=>-.19-[0,.13,.47,.71][i]-cyc(P)+60+(Q.has('h')?t/P:0));}
 else CY=CY.map((c,i)=>c+Math.min(.1,Math.max(0,t-last))/cp.TT[i]);last=t;""")
rep("let CY=null,last=0","const rupture=(HB,b)=>{const z=Math.max((1.53*HB*b-.6)/.02,6);return 420*(1-Math.exp(-z/420));};\nlet CY=null,last=0")
rep("let sea,emb,sim,pin","""// Le surfeur : assis au large de la zone de déferlement, il part avec chaque vague puis y retourne. Il est agrandi autant
// que les vagues (1,8 fois), donc le rapport entre lui (1,75 m) et la vague est le bon.
const sVS=`attribute vec2 k;uniform mat4 m;uniform float c0,dr,zL,zE,mode;uniform vec2 pj;varying vec2 q;varying float al;${LIT}
float rang(float z){return 95.+(330.-z)/2.17877;}
float hp(vec2 k){return un(Bb(k).xy)*128.;} float hh(vec2 k){return un(A(k).xy)*60.;}
float phase(vec2 g){vec2 i=floor(g),f=g-i;return mix(mix(hp(i),hp(i+vec2(1.,0.)),f.x),mix(hp(i+vec2(0.,1.)),hp(i+1.),f.x),f.y);}
float haut(vec2 g){vec2 i=floor(g),f=g-i;return mix(mix(hh(i),hh(i+vec2(1.,0.)),f.x),mix(hh(i+vec2(0.,1.)),hh(i+1.),f.x),f.y);}
void main(){
  float a=phase(vec2(c0,rang(zL))),but=floor(a)-.035,z=zE-9.,av=a,zv=zL;
  for(int i=1;i<150;i++){float zi=zL-float(i)*1.5;if(zi<zE-8.)break;float p=phase(vec2(c0+dr*(zL-zi),rang(zi)));if(p<=but){z=mix(zi,zv,clamp((but-p)/max(av-p,.0001),0.,1.));break;}av=p;zv=zi;}
  float glisse=smoothstep(zE-2.,zE+8.,z); if(mode>.5){z=zL;al=1.-glisse;}else al=glisse;
  float c=c0+dr*(zL-z);vec4 p=m*vec4(-482.+c*964./149.,haut(vec2(c,rang(z))),z-3.,1.);
  q=vec2((dr>0.?-k.x:k.x)*.25+.25+.5*mode,.5-k.y*.5);
  gl_Position=p+vec4(k.x*2.34*pj.x,(k.y*.5+.42)*4.68*pj.y,0.,0.);if(al<.01)gl_Position=vec4(2.,2.,2.,1.);
}`;
const sFS=`precision mediump float;varying vec2 q;varying float al;uniform sampler2D surf;uniform vec3 JR;void main(){vec4 c=texture2D(surf,q);c.a*=al;if(c.a<.02)discard;gl_FragColor=vec4(c.rgb*(JR*.8+.2),c.a);}`;
// Deux poses dans une image : debout sur la planche, assis à attendre. 1 m = 98 pixels.
const texS=gl.createTexture();{const c=document.createElement('canvas');c.width=512;c.height=256;const x=c.getContext('2d');x.lineCap=x.lineJoin='round';
 const trait=(w,col,...p)=>{x.strokeStyle=col;x.lineWidth=w;x.beginPath();x.moveTo(p[0],p[1]);for(let i=2;i<p.length;i+=2)x.lineTo(p[i],p[i+1]);x.stroke();},rond=(X,Y,r,col)=>{x.fillStyle=col;x.beginPath();x.arc(X,Y,r,0,7);x.fill();};
 const N1='#15191d',N2='#272e35',P='#c99772';
 // debout : genoux fléchis, bras ouverts
 x.save();x.translate(128,222);x.rotate(-.07);x.fillStyle='#f1ead8';x.beginPath();x.moveTo(-96,2);x.quadraticCurveTo(-20,12,70,4);x.quadraticCurveTo(98,-2,108,-14);x.quadraticCurveTo(70,-7,-90,-5);x.fill();trait(2,'#c8553a',-80,1,70,-1);x.restore();
 trait(17,N1,112,150,86,180,92,214);trait(17,N2,122,150,152,176,150,208);trait(9,N1,86,215,102,215);trait(9,N2,145,209,162,207);
 trait(27,N1,116,146,128,112,134,94);trait(11,N2,132,96,164,110,188,100);trait(11,N1,128,96,98,104,72,90);rond(191,99,6,P);rond(69,88,6,P);rond(145,74,13,P);x.fillStyle='#3a2a1c';x.beginPath();x.arc(143,70,14,2.6,6.4);x.fill();
 // assis : buste hors de l'eau, nez de la planche relevé
 x.save();x.translate(384,226);x.fillStyle='#f1ead8';x.beginPath();x.moveTo(-46,4);x.lineTo(70,-14);x.quadraticCurveTo(86,-20,88,-24);x.quadraticCurveTo(60,-20,-46,-6);x.fill();x.restore();
 trait(18,N1,380,214,404,214,410,228);trait(28,N1,378,208,382,172);trait(11,N2,386,168,400,192,412,206);rond(413,207,6,P);rond(387,144,13,P);x.fillStyle='#3a2a1c';x.beginPath();x.arc(385,140,14,2.4,6.4);x.fill();
 gl.bindTexture(3553,texS);gl.texImage2D(3553,0,6408,6408,5121,c);gl.generateMipmap(3553);for(const [k,v] of [[10241,9987],[10240,9729],[10242,33071],[10243,33071]])gl.texParameteri(3553,k,v);}
let banc=null,sC=0,sD=0;
// Lu une seule fois : les bancs de sable sont fixes. Le surfeur part du banc et glisse vers le chenal.
function lisBancs(){const n=nearG.dim[0],r=nearG.zs.findIndex(z=>z<130),px=new Uint8Array(n*4);gl.bindFramebuffer(36160,nearG.tx[1].f);gl.readPixels(0,r,n,1,6408,5121,px);gl.bindFramebuffer(36160,null);
 banc=Array.from({length:n},(_,i)=>px[i*4+3]/127.5);let m=-9;for(let c=5;c<n-5;c++){const e=ecran(nearG.xs[c],150);if(e<330||e>560)continue;for(const d of[-1,1]){const f=ecran(nearG.xs[c+4*d],120);if(f<120||f>760)continue;const v=banc[c]-banc[c+4*d];if(v>m){m=v;sC=c;sD=d;}}}}
let sea,emb,sim,pin,surfeur""")
rep(" clean();gl.disable(2929);const U=reg(pin,nearG);",""" if(H>.35){if(!banc)lisBancs();clean();const U=reg(surfeur,nearG),b=(banc[sC]+banc[sC+2*sD])/2,zb=rupture(casse(H,T),b*.97),zL=Math.min(322,zb*1.12+10);at2(surfeur,'k',kb,2);
  gl.activeTexture(33989);gl.bindTexture(3553,texS);gl.uniform1i(U('surf'),5);gl.activeTexture(33984);gl.uniform1f(U('c0'),sC);gl.uniform1f(U('dr'),sD*.55/6.47);gl.uniform1f(U('zL'),zL);gl.uniform1f(U('zE'),zb*.78);gl.uniform2f(U('pj'),FY/(868/HC),FY);
  for(const k of[0,1]){gl.uniform1f(U('mode'),k);gl.drawArrays(5,0,4);}}
 clean();gl.disable(2929);const U=reg(pin,nearG);""")
rep("pin=prog(pVS,pFS);","pin=prog(pVS,pFS);surfeur=prog(sVS,sFS);")
open('src.html','w').write(s)
