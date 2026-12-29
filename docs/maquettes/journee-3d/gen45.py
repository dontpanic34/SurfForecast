# Plus de ciel en vues Dune et Bord (horizon à 34 % de la scène) et vraies photos de nuages de l'appli.
import base64,io
from PIL import Image
R='/tmp/wt-unified/shared/src/commonMain/composeResources/drawable/'
def uri(n,w):
    im=Image.open(R+n+'.webp').convert('RGBA');im=im.resize((w,round(im.height*w/im.width)));x=io.BytesIO();im.save(x,'WEBP',quality=80)
    return 'data:image/webp;base64,'+base64.b64encode(x.getvalue()).decode()
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a,s.count(a));s=s.replace(a,b)
rep("[10,25,-90,.06,220,3]","[10,14,-90,.06,220,3]")
rep("[10,3.4,-34,.07,265,3.3]","[10,2.6,-34,.07,265,3.3]")
rep("gl.uniform1f(U('cov'),at(cover,shown)/100);","gl.uniform1f(U('cov'),0);")
rep('<canvas id="sky"></canvas>','<canvas id="sky"></canvas><canvas id="nua" width="868" height="386" style="left:0;top:0;width:868px;height:386px;pointer-events:none"></canvas>')
rep("MV=calcMV();$('sky').style.transform=","MV=calcMV();window.__hor=hor;window.__zc=zc;$('sky').style.transform=")
code=r"""/* nuages photo */
const NA=new Image(),NV=new Image();NA.src='__A__';NV.src='__V__';
const K=2048/1024,SP=b=>b.map(v=>v/K),BLANC=[[4,876,272,148],[288,876,296,176],[592,876,300,184],[8,468,496,400],[512,464,564,232],[1572,464,276,144],[1328,464,228,120]].map(SP),GRAND=[[0,0,1152,460],[1164,0,632,412]].map(SP),NOIR=[[900,876,304,112],[1216,876,288,196]].map(SP);
const hz=i=>{const v=Math.sin(i*127.1+31.7)*43758.5453;return v-Math.floor(v);};
function nuages(){const c=$('nua'),sea=$('sea'),sc=$('scene');if(!c||!NA.complete||!NV.complete)return;
 const hor=window.__hor||220,w=Math.max(0,Math.min(1,window.__zc==null?1:window.__zc)),H=sc.offsetHeight,e=546-H;
 sea.style.setProperty('top',((1-w)*(-178-(EC||0))+w*(.29*H-hor))+'px','important');
 c.style.transform=$('sky').style.transform;
 const g=c.getContext('2d'),el=elev(shown),cov=at(cover,shown)/100,ra=Math.min(1,at(rain,shown)*1.6),day=ss(-.34,.3,el),gris=Math.max(ss(.6,1,cov),ra);
 g.clearRect(0,0,868,386);
 const lum=(.16+.84*day)*(1-.42*ra),chaud=ss(-.3,-.05,el)*(1-ss(.1,.4,el));
 if(gris>0){g.globalAlpha=.92*gris;g.filter=`brightness(${lum*(1-.25*ra)})`;g.drawImage(NV,0,120,868,266);}
 const t=performance.now()/1000,n=Math.round(cov*16),v=at(wind,shown);
 for(let i=0;i<n;i++){const loin=hz(i+9),lst=ra>.25?(i%2?NOIR:GRAND):(cov>.55&&i%4==0?GRAND:BLANC),b=lst[(i*5+2)%lst.length];
  const gr=lst===GRAND,lw=(gr?430:lst===NOIR?300:200)*(.45+.55*(1-loin)),lh=lw*b[3]/b[2],y=366-loin*40-lh-(1-loin)*(60*hz(i+3));
  const x=((hz(i)*1300+t*(2+v*.15)*(1.2-loin))%1200)-260;
  g.globalAlpha=(ra>.25?.95:.97)*(1-.25*loin);g.filter=`brightness(${lum*(ra>.25?.72:1.08)}) sepia(${ra>.25?0:chaud*.55}) saturate(${ra>.25?0:1+chaud})`;
  g.drawImage(NA,b[0],b[1],b[2],b[3],x,y,lw,lh);}
 g.globalAlpha=1;g.filter='none';}
setInterval(nuages,120);
""".replace('__A__',uri('sky_atlas_nuages',1024)).replace('__V__',uri('sky_voile',1024))
rep("function lumiere(){",code+"function lumiere(){")
open('src.html','w').write(s)
