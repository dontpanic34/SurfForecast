# Oyats : la vraie image fournie par le propriétaire (détourée) remplace les touffes dessinées, en vue Dune.
import base64
u='data:image/webp;base64,'+base64.b64encode(open('oyats_detoure.webp','rb').read()).decode()
s=open('src.html').read()
a=s.index("/* oyats au premier plan de la vue Dune, dessinés */");b=s.index("setInterval(oyats,100);",a)
s=s[:a]+"""/* oyats : photo détourée, quatre touffes */
const OY=new Image();OY.src='__U__';
const OB=[[0,169,306,388],[310,0,345,557],[659,95,300,462],[963,150,300,407]];
function oyats(){const c=$('oy'),sea=$('sea'),sc=$('scene');if(!c||!OY.complete)return;const g=c.getContext('2d');g.setTransform(1,0,0,1,0,0);g.clearRect(0,0,868,698);
 const zc0=window.__zc==null?1:window.__zc,op=Math.max(0,1-Math.abs(zc0-1)*2.5);if(op<=0)return;
 const bas=sc.offsetHeight-(parseFloat(sea.style.top)||0),el=elev(shown),ra=Math.min(1,at(rain,shown)*1.6),day=ss(-.34,.3,el),chaud=ss(-.3,-.05,el)*(1-ss(.1,.4,el)),
  v=Math.min(1,at(wind,shown)/45),t=performance.now()/1000,sens=Math.sin((at(dir,shown)+180-270)*Math.PI/180)>0?-1:1;
 const filtre=`brightness(${(.2+.8*day)*(1-.28*ra)}) saturate(${(1-.45*ra)*(.35+.65*day)+chaud*.25}) sepia(${chaud*.35})`;
 /* x, pied (depuis le bas), hauteur, touffe, miroir */
 for(const[x,dy,h,k,m]of[[118,-96,52,3,1],[752,-106,44,0,-1],[62,-30,104,2,-1],[806,-38,96,0,1],[22,-2,214,1,1],[858,2,200,1,-1],[108,10,124,3,-1],[768,8,114,2,1]]){
  const r=OB[k],w=h*r[2]/r[3],y=bas+dy,pli=sens*v*.16+Math.sin(t*(1.3+h*.004)+x)*(.012+.04*v);
  g.setTransform(1,0,0,1,0,0);g.globalAlpha=op;g.filter='none';
  g.save();g.translate(x,y-3);g.scale(1,.2);const o=g.createRadialGradient(0,0,1,0,0,w*.52);o.addColorStop(0,`rgba(55,40,15,${.45*(.4+.6*day)})`);o.addColorStop(1,'rgba(55,40,15,0)');g.fillStyle=o;g.beginPath();g.arc(0,0,w*.52,0,7);g.fill();g.restore();
  g.filter=filtre;g.transform(m,0,-pli,1,x,y);g.drawImage(OY,r[0],r[1],r[2],r[3],-w/2,-h,w,h);}
 g.setTransform(1,0,0,1,0,0);g.globalAlpha=1;g.filter='none';}
""".replace('__U__',u)+s[b:]
open('src.html','w').write(s)
