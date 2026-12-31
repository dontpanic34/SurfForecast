const {chromium}=require("playwright"),fs=require("fs"),{execFileSync}=require("child_process");
const R="../../../..",D=JSON.parse(fs.readFileSync("out.json"));
const src=fs.readFileSync(R+"/docs/refonte-suite/secteurs/maquette.js","utf8");
var REF="origin/claude/refonte";
eval(src.slice(src.indexOf("const uri="),src.indexOf("// carte"))
 .replace(/execFileSync\("git",\[/,'execFileSync("git",["-C",R,').replace(/const /g,"var "));
eval(src.slice(src.indexOf("const px="),src.indexOf("const C=k=>")).replace("const px","var px"));
const H=1000,sh="text-shadow:0 1px 3px #000,0 0 6px #000",COL=["#fff","#5fd8f5"];
function region(title,secs,M,rot){
 const pts=secs.map(s=>s.pts.map(p=>M.at(...p)));
 let dots="";pts.forEach((g,i)=>g.forEach(([x,y])=>dots+=`<circle cx="${x}" cy="${y}" r="3.2" fill="${COL[i%2]}" stroke="#06202c" stroke-width="1"/>`));
 const N=rot?`<div style="position:absolute;left:14px;bottom:14px;font:800 11px X;text-align:center"><div style="transform:rotate(${rot}deg)">N<br><svg width=14 height=22 viewBox="0 0 14 22"><path d="M7 0L14 22 7 17 0 22Z" fill="#fff"/></svg></div></div>`:"";
 const blocks=secs.map((s,i)=>{const g=pts[i],y=g.reduce((a,p)=>a+p[1],0)/g.length,x=Math.min(...g.map(p=>p[0]));
  const lines=s.g.map(q=>`<div style="margin-top:2px">${q.map(n=>`<span style="white-space:nowrap">${n.replace(" (Arna)","").replace(" (Lacanau)","")}</span>`).join(" · ")}</div>`).join("")+
  (s.x.length?`<div style="margin-top:2px;color:#93a9b6">À placer : ${s.x.map(n=>n.replace(" (Lacanau)","").replace(" (Anglet)","")).join(" · ")}</div>`:"");
  return `<div class=b data-y="${y}" style="position:absolute;right:${400-x+14}px;width:${Math.min(245,x-22)}px;text-align:right;font-size:11.5px;line-height:14px;${sh}"><div style="font-size:14px;font-weight:800;color:${COL[i%2]}">${s.n} <span style="font-size:11px;font-weight:500;color:#b9cbd6">maquette ${s.c}</span></div>${lines}</div>`}).join("");
 return `<style>${face}*{box-sizing:border-box;margin:0;padding:0;font-family:X}body{width:400px;height:${H}px;background:#092c44;color:#fff;position:relative;overflow:hidden}</style>
<canvas id=c width=800 height=${2*H} style="position:absolute;width:400px;height:${H}px"></canvas><div style="position:absolute;inset:0;background:linear-gradient(90deg,#062235bb,#06223577 60%,#0000)"></div>
<div style="position:absolute;top:18px;width:400px;text-align:center"><span style="font-size:20px;font-weight:700;border-bottom:3px solid #27c5e8;padding-bottom:4px">${title}</span></div>
<svg width=400 height=${H} style="position:absolute;inset:0">${dots}</svg>${blocks}${N}<div style="position:absolute;right:8px;bottom:6px;font-size:11px;${sh}">© IGN</div>
<script>window.done=(async()=>{const g=c.getContext("2d");g.scale(2,2);g.translate(${M.X},${M.Y});g.rotate(${M.rot});g.translate(${-M.X},${-M.Y});for(const[u,x,y,s]of ${JSON.stringify(M.t)}){const i=new Image();i.src=u;await i.decode();g.drawImage(i,x,y,s,s)}
const B=[...document.querySelectorAll(".b")];let t=B.map(b=>+b.dataset.y-b.offsetHeight/2),lo=56,hi=${H-30};t[0]=Math.max(t[0],lo);for(let i=1;i<t.length;i++)t[i]=Math.max(t[i],t[i-1]+B[i-1].offsetHeight+9);let m=t.length-1;t[m]=Math.min(t[m],hi-B[m].offsetHeight);for(let i=m-1;i>=0;i--)t[i]=Math.min(t[i],t[i+1]-B[i].offsetHeight-9);B.forEach((b,i)=>b.style.top=t[i]+"px")})()</script>`}
// la carte de la maquette couvre 893 px : on demande les tuiles jusqu'à H
var mapH=eval("("+map.toString().replace(/893/g,String(H))+")");
const P=[["gironde","Gironde",D.Gironde,mapH(45.07,-1.17,335,570,10,.74),0],["landes","Landes",D.Landes,mapH(44.03,-1.345,335,540,10,.9),0],["pays-basque","Pays Basque",D["Pays basque"],mapH(43.4675,-1.634,262,560,12,.66,-46),-46]];
(async()=>{const b=await chromium.launch(),p=await b.newPage({deviceScaleFactor:2,viewport:{width:400,height:H}});
for(const[f,t,s,M,r]of P){await p.setContent(region(t,s,M,r));await p.evaluate(async()=>{await done;await document.fonts.ready});await p.screenshot({path:`decoupage-${f}.png`})}await b.close()})();
