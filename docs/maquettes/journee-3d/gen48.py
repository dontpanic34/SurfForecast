# Oyats : la vraie image fournie par le propriétaire (détourée) remplace les touffes dessinées, en vue Dune.
import base64
u='data:image/webp;base64,'+base64.b64encode(open('oyats_detoure.webp','rb').read()).decode()
s=open('src.html').read()
a=s.index("/* oyats au premier plan de la vue Dune, dessinés */");b=s.index("setInterval(oyats,100);",a)
s=s[:a]+"""/* oyats : photo détourée, quatre touffes */
const OY=new Image();OY.src='__U__';
const OB=[[0,169,306,388],[310,0,345,557],[659,95,300,462],[963,150,300,407]];
/* la photo teintée est préparée à part : elle n'est recalculée que si la lumière change */
let OYT=null,OYF='';
/* force du vent de 0 (calme) à 1 (40 km/h et plus), rafales comprises */
const oyForce=(v,r)=>Math.min(1,Math.max(v,r*.7)/40);
/* de combien la pointe se couche et s'agite, en fraction de la hauteur de la touffe */
const oyPli=u=>({couche:.015*u+.43*Math.pow(u,1.6),agite:.006+.07*u*u,cadence:1.4+9*u});
function oyats(){const c=$('oy'),sea=$('sea'),sc=$('scene');if(!c||!OY.complete)return;const g=c.getContext('2d');g.setTransform(1,0,0,1,0,0);g.clearRect(0,0,868,698);
 const zc0=window.__zc==null?1:window.__zc,op=Math.max(0,1-Math.abs(zc0-1)*2.5);if(op<=0)return;
 const bas=sc.offsetHeight-(parseFloat(sea.style.top)||0),el=elev(shown),ra=Math.min(1,at(rain,shown)*1.6),day=ss(-.34,.3,el),chaud=ss(-.3,-.05,el)*(1-ss(.1,.4,el)),t=performance.now()/1000;
 const u=oyForce(at(wind,shown),at(gust,shown)),P=oyPli(u),comp=Math.sin((at(dir,shown)-270)*Math.PI/180),sens=(comp<0?-1:1)*(.4+.6*Math.abs(comp));
 const filtre=`brightness(${((.2+.8*day)*(1-.28*ra)).toFixed(2)}) saturate(${((1-.45*ra)*(.35+.65*day)+chaud*.25).toFixed(2)}) sepia(${(chaud*.35).toFixed(2)})`;
 if(filtre!==OYF){OYF=filtre;OYT=OYT||document.createElement('canvas');OYT.width=OY.width;OYT.height=OY.height;const q=OYT.getContext('2d');q.filter=filtre;q.drawImage(OY,0,0);}
 /* x, pied (depuis le bas), hauteur, touffe, miroir */
 for(const[x,dy,h,k,m]of[[118,-96,52,3,1],[752,-106,44,0,-1],[62,-30,104,2,-1],[806,-38,96,0,1],[22,-2,214,1,1],[858,2,200,1,-1],[108,10,124,3,-1],[768,8,114,2,1]]){
  const r=OB[k],w=h*r[2]/r[3],y=bas+dy,N=10,bouffee=.82+.18*Math.sin(t*(.7+1.6*u)-x*.006),
   dx=f=>h*f*f*(sens*P.couche*bouffee+P.agite*(Math.sin(t*P.cadence+x*.05-f*2.4)+.45*Math.sin(t*P.cadence*2.3+x*.11-f*5))),
   dv=f=>h*f*(1-.16*u*u*f);
  g.setTransform(1,0,0,1,0,0);g.globalAlpha=op;
  g.save();g.translate(x,y-3);g.scale(1,.2);const o=g.createRadialGradient(0,0,1,0,0,w*.52);o.addColorStop(0,`rgba(55,40,15,${.45*(.4+.6*day)})`);o.addColorStop(1,'rgba(55,40,15,0)');g.fillStyle=o;g.beginPath();g.arc(0,0,w*.52,0,7);g.fill();g.restore();
  /* par tranches : le pied tient, les pointes partent */
  for(let i=0;i<N;i++){const f0=i/N,f1=(i+1)/N,x0=dx(f0),x1=dx(f1),y0=dv(f0),y1=dv(f1),hs=r[3]/N,ky=(y1-y0)/(h/N),p=-(x1-x0)/(y1-y0);
   g.setTransform(m,0,p*ky,ky,x+x0+p*y0,y-y0);
   g.drawImage(OYT,r[0],r[1]+r[3]-(i+1)*hs,r[2],hs+1,-w/2,-h/N,w,h/N+.8);}}
 g.setTransform(1,0,0,1,0,0);g.globalAlpha=1;}
""".replace('__U__',u)+s[b:].replace('setInterval(oyats,100);','setInterval(oyats,40);')
open('src.html','w').write(s)
