const {chromium}=require("playwright"),fs=require("fs");
const D=process.argv[2],F="../fonts/";
const uri=(f,t)=>`data:${t};base64,`+fs.readFileSync(f).toString("base64");
const eau=uri(D+"/bg_eau.webp","image/webp"),bar=uri("pixel/01.png","image/png");
const dir=fs.readdirSync(F).find(d=>d.startsWith("fontsource-barlow")&&!d.endsWith("tgz"));
const face=[500,700,800].map(w=>`@font-face{font-family:X;font-weight:${w};src:url(${uri(F+dir+"/package/files/barlow-latin-"+w+"-normal.woff2","font/woff2")})}`).join("");
const card=`border-radius:16px;border:1px solid #2f6a7a66;background:linear-gradient(160deg,#0a2a3acc,#0a1c2af2),url(${eau}) center/cover`;
const on=`background:linear-gradient(#0e6f8266,#06223599),url(${eau}) center 35%/cover;border-color:#4fb8cc;color:#fff`;
const off="border-color:#2a5566;background:#102a3a";
const I=p=>`<svg width=19 height=19 viewBox="0 0 24 24" fill="none" stroke="#9fb0bb" stroke-width="1.700" stroke-linecap="round" stroke-linejoin="round">${p}</svg>`;
const pen=I('<path d="M4 20h4L19 9l-4-4L4 16z"/>'),bin=I('<path d="M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13"/>');
const S=[["Sam. 26","8 h 00 → 9 h 05","Montalivet","Médiocre","#ff5a54","Gros jour","#f59e0b","2,4 m","9 s","O 28","Montante · 2 h avant marée haute · coef 78","Spun","","ONO 285°"],
["Mar. 15","17 h 10 → 18 h 30","Montalivet","Correct","#ffd21f","Bon","#3fd1b0","1,6 m","11 s","SE 12","Descendante · 1 h avant marée basse · coef 64","G-Skate","","O 275°"],
["Lun. 14","9 h 00 → 10 h 20","Hourtin","Bon","#3fd1b0","Bon","#3fd1b0","1,4 m","12 s","E 7","Montante · 3 h avant marée haute · coef 57","Xero","Des séries propres à gauche.","ONO 290°"],
["Mer. 9","14 h 00 → 15 h 30","Montalivet","Correct","#ffd21f","Correct","#ffd21f","1,1 m","9 s","NE 15","Descendante · 2 h avant marée basse · coef 70","G-Skate","","NO 310°"]];
const KJ={"Sam. 26":620,"Mar. 15":410,"Lun. 14":350,"Mer. 9":150};
const one=([d,h,spot,v,c,p,pc,hs,per,w,m,bd,note,sd])=>`<div style="${card};padding:10px 12px 9px;position:relative;overflow:hidden"><i style="position:absolute;left:0;top:0;bottom:0;width:4px;background:${c}"></i>
<div style="display:flex;justify-content:space-between;align-items:baseline"><b style="font-size:18px;font-weight:800">${d} <span style="font-size:14px;font-weight:500;color:#c5d5dd">${spot}</span></b><b style="font-size:16px;font-weight:800;color:${c}">${v}</b></div>
<div style="display:flex;justify-content:space-between;font-size:13px;font-weight:500;color:#9fb0bb;margin-top:1px"><span>${h}</span><span>Prévu <b style="color:${pc}">${p}</b></span></div>
<div style="display:flex;margin-top:8px;white-space:nowrap">${[[`${hs} <span style="font-size:14px">${per}</span>`,`${sd} · ${KJ[d]} kJ`,1.15],[`${w} <span style="font-size:11px;color:#9fb0bb">km/h</span>`,"vent",.8],[m.split(" · ")[0],`${m.split(" · ")[1].replace("marée ","")} · coef ${m.split("coef ")[1]}`,1.3]].map(([t,u,f],i)=>`<div style="flex:${f};${i?"border-left:1px solid #ffffff1f;padding-left:10px":""}"><div style="font-size:18px;font-weight:800;line-height:22px">${t}</div><div style="font-size:12px;font-weight:500;color:#8c9ea9">${u}</div></div>`).join("")}</div>
${note?`<div style="font-size:13.5px;font-weight:500;margin-top:6px;color:#c5d5dd">${note}</div>`:""}
<div style="display:flex;justify-content:space-between;align-items:center;margin-top:7px"><span style="font-size:13px;font-weight:700;color:#8FD8FF">${bd}</span><span style="display:flex;gap:22px">${pen}${bin}</span></div></div>`;
const chip=(t,k)=>`<span style="height:36px;padding:0 13px;display:flex;align-items:center;border-radius:18px;border:1px solid;${k?on:off};font-size:14px;font-weight:700;white-space:nowrap">${t}</span>`;
const btn=(t,p)=>`<span style="flex:1;height:44px;border-radius:22px;border:1px solid #2a5566;display:flex;align-items:center;justify-content:center;gap:8px;font-size:15px;font-weight:700">${I(p)}${t}</span>`;
const html=`<style>${face}*{box-sizing:border-box;margin:0;padding:0;font-family:X,sans-serif}body{width:400px;height:893px;background:#08141c;color:#fff;position:relative;overflow:hidden}</style>
<div style="height:48px;background:url(${bar}) 0 0/400px 893px"></div>
<div style="position:absolute;top:54px;left:18px;right:18px;display:flex;justify-content:space-between;align-items:center;height:42px"><span style="font-size:28px;font-weight:700">‹</span><span style="font-size:20px;font-weight:700;border-bottom:3px solid #27c5e8;padding-bottom:5px;margin-top:6px">Sessions</span><span style="font-size:22px">✕</span></div>
<div style="position:absolute;top:108px;left:8px;width:384px;display:flex;flex-direction:column;gap:9px">
<div style="display:flex;gap:6px;overflow:hidden">${chip("Tout",1)}${chip("Bon et mieux")}${chip("Motivation")}${chip("G-Skate")}${chip("Spun")}</div>
${S.map(one).join("")}
<div style="display:flex;gap:8px;margin-top:4px">${btn("Sauvegarder",'<path d="M12 4v11M7 11l5 5 5-5M5 20h14"/>')}${btn("Restaurer",'<path d="M12 16V5M7 9l5-5 5 5M5 20h14"/>')}</div></div>`;
(async()=>{const b=await chromium.launch(),p=await b.newPage({deviceScaleFactor:2,viewport:{width:400,height:893}});await p.setContent(html);await p.evaluate(()=>document.fonts.ready);await p.screenshot({path:"liste.png"});await b.close()})();
