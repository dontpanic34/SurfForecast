// Lancer depuis ce dossier : mkdir tiles && node maquette.js (git fetch origin claude/refonte avant)
const {chromium}=require("playwright"),fs=require("fs"),{execFileSync}=require("child_process");
const REF="origin/claude/refonte";
const uri=(f,t)=>`data:${t};base64,`+fs.readFileSync(f).toString("base64");
const show=f=>execFileSync("git",["show",REF+":"+f],{maxBuffer:1e8});
const eau="data:image/webp;base64,"+show("shared/src/commonMain/composeResources/drawable/bg_eau.webp").toString("base64");
const git=f=>show("docs/refonte/assets/polices/"+f);
const face=[[500,"500Medium"],[700,"700Bold"],[800,"800ExtraBold"]].map(([w,n])=>`@font-face{font-family:X;font-weight:${w};src:url(data:font/ttf;base64,${git("Barlow_"+n+".ttf").toString("base64")})}`).join("");
const px=(lat,lon,z)=>{const n=256*2**z,r=lat*Math.PI/180;return[(lon+180)/360*n,(1-Math.log(Math.tan(r)+1/Math.cos(r))/Math.PI)/2*n]};
// carte : (lat,lon) placé en (X,Y), rotation en degrés
function map(lat,lon,X,Y,z,s,rot=0){const [ax,ay]=px(lat,lon,z),x0=ax-X/s,y0=ay-Y/s,t=[],r=rot*Math.PI/180,m=rot?1100:0;
for(let tx=Math.floor((x0-m/s)/256);tx<=Math.floor((x0+(400+m)/s)/256);tx++)for(let ty=Math.floor((y0-m/s)/256);ty<=Math.floor((y0+(893+m)/s)/256);ty++){const f=`tiles/${z}_${tx}_${ty}.jpg`;
if(!fs.existsSync(f)){try{execFileSync("curl",["-s","-f","-o",f,`https://data.geopf.fr/wmts?SERVICE=WMTS&REQUEST=GetTile&VERSION=1.0.0&LAYER=ORTHOIMAGERY.ORTHOPHOTOS&STYLE=normal&TILEMATRIXSET=PM&FORMAT=image/jpeg&TILEMATRIX=${z}&TILECOL=${tx}&TILEROW=${ty}`])}catch(e){continue}}
t.push([uri(f,"image/jpeg"),(tx*256-x0)*s,(ty*256-y0)*s,256*s+.8])}
return{t,rot:r,X,Y,at:(a,o)=>{const[x,y]=px(a,o,z),dx=(x-x0)*s-X,dy=(y-y0)*s-Y;return[X+dx*Math.cos(r)-dy*Math.sin(r),Y+dx*Math.sin(r)+dy*Math.cos(r)]}}}
const C=k=>k<20?"#22c55e":k<35?"#f59e0b":"#ef4444",hc=v=>v<1.8?"#22c55e":v<3?"#f59e0b":"#ef4444",sz=v=>v<1.5?.55:v<2.8?.75:.95,fr=v=>v.toFixed(1).replace(".",",");
const dn=d=>["N","NNE","NE","ENE","E","ESE","SE","SSE","S","SSO","SO","OSO","O","ONO","NO","NNO"][Math.round(d/22.5)%16];
const arr=(d,k,z)=>`<svg width=${z} height=${z} viewBox="0 0 24 24" style="transform:rotate(${d+90}deg)"><path d="M2 3l21 9-21 9 5-9z" fill="${C(k)}"/></svg>`;
const W="C14 0 20 -18 34 -19 C42 -20 48 -14 45 -9 C43 -13 36 -13 36 -8 C36 -3 41 0 48 0";
const wave=v=>`<svg width=${48*sz(v)} height=${22*sz(v)} viewBox="-1 -21 50 22"><path d="M0 0 ${W} Z" fill="${hc(v)}" fill-opacity=".3"/><path d="M0 0 ${W}" fill="none" stroke="${hc(v)}" stroke-width="${2/sz(v)}" stroke-linecap="round"/></svg>`;
const page=(title,M,body)=>`<style>${face}*{box-sizing:border-box;margin:0;padding:0;font-family:X}body{width:400px;height:893px;background:#092c44;color:#fff;position:relative;overflow:hidden}</style>
<canvas id=c width=800 height=1786 style="position:absolute;width:400px;height:893px"></canvas><div style="position:absolute;inset:0;background:linear-gradient(90deg,#06223588,#06223533 60%,#0000)"></div>
<div style="position:absolute;left:0;right:0;top:0;height:118px;background:#08141ce8"></div><div style="position:absolute;top:58px;left:18px;font-size:28px;font-weight:700">‹</div><div style="position:absolute;top:66px;width:400px;text-align:center"><span style="font-size:20px;font-weight:700;border-bottom:3px solid #27c5e8;padding-bottom:5px">${title}</span></div><div style="position:absolute;top:62px;right:18px;font-size:22px">✕</div>
${body}<div style="position:absolute;right:8px;bottom:6px;font-size:11px;text-shadow:0 0 3px #000">© IGN</div>
<script>window.done=(async()=>{const g=c.getContext("2d");g.scale(2,2);g.fillStyle="rgb(9,44,68)";g.fillRect(0,0,400,893);g.translate(${M.X},${M.Y});g.rotate(${M.rot});g.translate(${-M.X},${-M.Y});for(const[u,x,y,s]of ${JSON.stringify(M.t)}){const i=new Image();i.src=u;await i.decode();const k=new OffscreenCanvas(256,256),q=k.getContext("2d");q.drawImage(i,0,0);const d=q.getImageData(0,0,256,256),a=d.data;for(let j=0;j<a.length;j+=4)if(a[j]>232&&a[j+1]>232&&a[j+2]>232&&x+(j/4%256)*s/256<250){a[j]=9;a[j+1]=44;a[j+2]=68}q.putImageData(d,0,0);g.drawImage(k,x,y,s,s)}})()</script>`;
// spots.json (hors dépôt) : {"G":[[nom,lat,lon],...],"L":[...],"B":[...]}, du nord au sud
const SPOTS=JSON.parse(fs.readFileSync("spots.json","utf8"));
const G=SPOTS.G;
const L=SPOTS.L;
const B=SPOTS.B;
// x de la côte à la hauteur y ; dots : hauteur réelle, écartée d'au moins min
const coast=(pts)=>{const c=[...pts].sort((a,b)=>a[1]-b[1]);return y=>{let i=c.findIndex(p=>p[1]>=y);if(i<0)i=c.length-1;i=Math.max(1,i);const[a,b]=[c[i-1],c[i]];return b[1]===a[1]?b[0]:a[0]+(b[0]-a[0])*Math.max(0,Math.min(1,(y-a[1])/(b[1]-a[1])))}};
const spread=(ys,min,lo,hi)=>{const o=[...ys];o[0]=Math.max(o[0],lo);for(let i=1;i<o.length;i++)o[i]=Math.max(o[i],o[i-1]+min);if(o[o.length-1]>hi){o[o.length-1]=hi;for(let i=o.length-2;i>=0;i--)o[i]=Math.min(o[i],o[i+1]-min)}return o};
const WP=`M0 0 ${W}`;
const wv=(x,y,v)=>{const s=sz(v),c=hc(v);return`<g transform="translate(${x-48*s},${y}) scale(${s})"><path d="${WP} Z" fill="${c}" fill-opacity=".32"/><path d="${WP}" fill="none" stroke="${c}" stroke-width="${1.8/s}" stroke-linecap="round"/></g>`};
// un trait avec sa vague, qui va droit au point
const line=(x,y,v,len,label)=>`<line x1="${x-len}" y1="${y}" x2="${x-4}" y2="${y}" stroke="${hc(v)}" stroke-width="2" stroke-linecap="round"/>${wv(x-7,y,v)}<text x="${x-len+1}" y="${y-7}" font-family="X" font-weight="800" font-size="13.5" fill="#fff" style="paint-order:stroke;stroke:#06202c;stroke-width:3px">${label}</text><circle cx="${x}" cy="${y}" r="4.5" fill="#fff" stroke="#06202c" stroke-width="1.5"/>`;
const sh="text-shadow:0 1px 3px #000,0 0 6px #000";
function region(title,list,M,secs,north){let i=0,sv="",t="";const pt=list.map(([,a,o])=>M.at(a,o)),cx=coast(pt);
const ys=spread(secs.map(([,c])=>{const g=pt.slice(i,i+c);i+=c;return g.reduce((s,p)=>s+p[1],0)/c}),72,160,850);
if(i!==list.length)throw title+i;
secs.forEach(([n,c,lo,hi,d,k],j)=>{const y=ys[j],x=cx(y),len=112;sv+=line(x,y,hi,len,`${fr(lo)} à ${fr(hi)} m`);
t+=`<div style="position:absolute;right:${400-x+len+7}px;top:${y-21}px;text-align:right;white-space:nowrap;${sh}"><div style="font-size:15px;font-weight:700;line-height:19px">${n}</div><div style="font-size:12px;line-height:17px"><span style="color:#b9cbd6">${c} spots</span> &nbsp;<b>${k}</b> <span style="font-size:10px">km/h</span> ${arr(d+(north||0),k,9)} <b style="font-size:11px">${dn(d)}</b></div></div>`});
const N=north?`<div style="position:absolute;left:14px;bottom:14px;text-align:center;font-size:11px;font-weight:800;${sh}"><div style="transform:rotate(${north}deg)"><div>N</div><svg width=14 height=22 viewBox="0 0 14 22"><path d="M7 0L14 22 7 17 0 22Z" fill="#fff"/></svg></div></div>`:"";
return page(title,M,`<svg width=400 height=893 style="position:absolute;inset:0">${sv}</svg>${t}${N}`)}
const gir=region("Gironde",G,map(45.07,-1.17,335,513,10,.66),[["Nord Médoc",7,1.2,2.6,294,28],["Hourtin · Carcans",3,2.8,3.2,292,40],["Lacanau",4,3.0,3.2,290,43],["Le Porge · Cap Ferret",7,2.9,3.2,288,45],["La Salie",3,2.1,2.7,288,38]]);
const lan=region("Landes",L,map(44.03,-1.345,335,480,10,.8),[["Biscarrosse · Mimizan",6,2.7,3.4,295,28],["Contis · Saint-Girons",4,2.6,3.0,295,26],["Moliets · Vieux-Boucau",5,2.4,2.9,294,24],["Seignosse",5,2.3,2.8,292,22],["Hossegor · Capbreton",10,1.4,3.1,290,20],["Labenne · Ondres",2,2.0,2.4,290,22]]);
const bas=region("Pays Basque",B,map(43.4675,-1.634,266,500,12,.66,-46),[["Anglet",12,1.6,2.8,200,14],["Biarritz",5,1.8,2.6,205,13],["Bidart",4,1.9,2.5,200,12],["Guéthary",3,2.2,2.8,195,11],["Saint-Jean-de-Luz",4,1.6,2.4,190,10],["Hendaye",2,1.6,1.7,185,9]],-46);
const H=L.slice(20,30),Mz=map(43.649,-1.4445,368,480,14,.8),hp=H.map(([,a,o])=>Mz.at(a,o)),cx=coast(hp),ys=spread(hp.map(p=>p[1]),40,160,850);
const V=[[3.1,22],[2.6,21],[2.7,21],[2.4,20],[1.8,18],[1.4,16],[1.5,16],[2.0,19],[2.2,20],[2.4,22]];
let ln="",pl="";H.forEach(([n],j)=>{const y=ys[j],x=cx(y),[v,k]=V[j],len=84;ln+=line(x,y,v,len,`${fr(v)} m`);
pl+=`<div style="position:absolute;right:${400-x+len+5}px;top:${y-10}px;white-space:nowrap;font-size:13px;line-height:18px;${sh}"><svg width=15 height=15 viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="2" stroke-linejoin="round" style="vertical-align:-2px;margin-right:5px"><path d="M12 3l2.7 5.6 6 .8-4.4 4.2 1.1 6L12 16.7 6.6 19.6l1.1-6L3.3 9.4l6-.8z"/></svg><span style="font-weight:500">${n}</span> <b style="margin-left:4px">${k}</b> <span style="font-size:10px">km/h</span> ${arr(290,k,9)} <b style="font-size:11px">ONO</b></div>`});
const zoom=page("Hossegor · Capbreton",Mz,`<div style="position:absolute;left:0;right:0;top:118px;bottom:0;background:linear-gradient(90deg,#092c44 0,#092c44cc 45%,#092c4400 70%)"></div><svg width=400 height=893 style="position:absolute;inset:0">${ln}</svg>${pl}`);
(async()=>{const b=await chromium.launch(),p=await b.newPage({deviceScaleFactor:2,viewport:{width:400,height:893}}),S=[["1. Gironde",gir],["2. Landes",lan],["3. Pays Basque",bas],["4. Un secteur touché",zoom]];
for(let i=0;i<4;i++){await p.setContent(S[i][1]);await p.evaluate(async()=>{await done;await document.fonts.ready});await p.screenshot({path:`e${i}.png`})}
await p.setViewportSize({width:1664,height:940});await p.setContent(`<style>body{margin:0;background:#3a4348;color:#fff;font:700 18px sans-serif;padding:8px 14px;display:flex;gap:12px}div{width:400px;text-align:center}img{width:400px;margin-top:6px}</style>`+S.map(([t],i)=>`<div>${t}<br>(valeurs d'exemple)<img src="${uri(`e${i}.png`,"image/png")}"></div>`).join(""));
await p.screenshot({path:"secteurs.png",fullPage:true});await b.close()})();
