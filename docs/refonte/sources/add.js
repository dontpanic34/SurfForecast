const {chromium}=require("playwright"),fs=require("fs");
const D=process.argv[2],F="../fonts/";
const uri=(f,t)=>`data:${t};base64,`+fs.readFileSync(f).toString("base64");
const eau=uri(D+"/bg_eau.webp","image/webp"),bar=uri("pixel/01.png","image/png");
const dir=fs.readdirSync(F).find(d=>d.startsWith("fontsource-barlow")&&!d.endsWith("tgz"));
const face=[500,700,800].map(w=>`@font-face{font-family:X;font-weight:${w};src:url(${uri(F+dir+"/package/files/barlow-latin-"+w+"-normal.woff2","font/woff2")})}`).join("");
const card=`border-radius:16px;border:1px solid #2f6a7a66;background:linear-gradient(160deg,#0a2a3acc,#0a1c2af2),url(${eau}) center/cover`;
const on=`background:linear-gradient(#0e6f8266,#06223599),url(${eau}) center 35%/cover;border-color:#4fb8cc;color:#fff`;
const off="border-color:#2a5566;background:#102a3a";
const seg=(a,i)=>`<div style="display:flex;gap:6px">${a.map((t,k)=>`<span style="flex:1;height:42px;display:flex;align-items:center;justify-content:center;border-radius:12px;border:1px solid;${k===i?on:off};font-weight:700;font-size:14px;white-space:nowrap">${t}</span>`).join("")}</div>`;
const round=s=>`<i style="font-style:normal;width:36px;height:36px;border-radius:18px;border:1px solid #2a5566;background:#102a3a;display:flex;align-items:center;justify-content:center;font-size:22px">${s}</i>`;
const chv=up=>`<span style="width:52px;height:30px;border-radius:10px;border:1px solid #2a5566;background:#102a3a;display:flex;align-items:center;justify-content:center"><svg width=18 height=18 viewBox="0 0 24 24" fill="none" stroke="#8FD8FF" stroke-width="2.400" stroke-linecap="round" stroke-linejoin="round"><path d="${up?"M6 15l6-6 6 6":"M6 9.500l6 6 6-6"}"/></svg></span>`;
const col=v=>`<div style="display:flex;flex-direction:column;align-items:center">${chv(1)}<b style="font-size:28px;font-weight:800;line-height:34px;margin:1px 0">${v}</b>${chv(0)}</div>`;
const step=(l,v)=>{const [h,m]=v.split(" h ");return `<div style="${card};flex:1;padding:7px 8px 9px;text-align:center"><div style="font-size:13px;font-weight:700;color:#9fb0bb;margin-bottom:5px">${l}</div><div style="display:flex;align-items:center;justify-content:center;gap:8px">${col(h)}<b style="font-size:22px;font-weight:800;color:#9fb0bb">h</b>${col(m)}</div></div>`};
const rate=[["Mauvais","#b91c1c"],["Médiocre","#ff5a54"],["Correct","#ffd21f"],["Bon","#3fd1b0"],["Très bon","#2bd47d"],["Parfait","#1fa866"],["Challengeant","#f59e0b"]];
const html=`<style>${face}*{box-sizing:border-box;margin:0;padding:0;font-family:X,sans-serif}body{width:400px;height:893px;background:#08141c;color:#fff;position:relative;overflow:hidden}</style>
<div style="height:48px;background:url(${bar}) 0 0/400px 893px"></div>
<div style="position:absolute;top:54px;left:18px;right:18px;display:flex;justify-content:space-between;align-items:center;height:42px"><span style="font-size:28px;font-weight:700">‹</span><span style="font-size:20px;font-weight:700;border-bottom:3px solid #27c5e8;padding-bottom:5px;margin-top:6px">Montalivet <svg width=20 height=20 viewBox="0 0 24 24" fill="none" stroke="#8FD8FF" stroke-width="2.200" stroke-linecap="round" stroke-linejoin="round" style="vertical-align:-3px;margin-left:2px"><path d="M6 9.500l6 6 6-6"/></svg></span><span style="font-size:22px">✕</span></div>
<div style="position:absolute;top:110px;left:8px;width:384px;display:flex;flex-direction:column;gap:10px">
${seg(["Avant-hier","Hier","Aujourd’hui","Plus tôt"],2)}
<div style="display:flex;gap:8px">${step("Début","8 h 00")}${step("Durée","1 h 20")}</div>
<div style="${card};display:flex;text-align:center;padding:10px 0">${[["Houle","3,9 m","12 s"],["Vent","Onshore","fort"],["Marée","Montante",""]].map(([l,v,s],i)=>`<div style="flex:1;${i?"border-left:1px solid #ffffff22":""}"><div style="font-size:13px;font-weight:700;color:#9fb0bb">${l}</div><div style="font-size:21px;font-weight:800;margin-top:2px;white-space:nowrap">${v} <span style="font-size:13px;color:#9fb0bb">${s}</span></div></div>`).join("")}</div>
<div><div style="font-size:14px;font-weight:700;color:#9fb0bb;margin:0 2px 7px">Planche</div>${seg(["G-Skate","Spun","Xero","+"],0)}</div>
<div><div style="display:flex;justify-content:space-between;font-size:14px;font-weight:700;color:#9fb0bb;margin:0 2px 7px"><span>C’était comment ?</span><span>Prévu <b style="color:#f59e0b">Gros jour</b></span></div>
<div style="display:flex;flex-wrap:wrap;gap:6px">${rate.map(([t,c],i)=>`<span style="width:${i>3?"124px":"91.5px"};height:44px;display:flex;align-items:center;justify-content:center;gap:6px;border-radius:12px;border:1px solid ${t==="Bon"?c:"#2a5566"};background:${t==="Bon"?c+"33":"#102a3a"};font-size:14px;font-weight:700"><i style="width:8px;height:8px;border-radius:4px;background:${c}"></i>${t}</span>`).join("")}</div></div>
<div style="${card};height:68px;padding:12px 14px;font-size:15px;font-weight:500;color:#9fb0bb">Une note</div>
<div style="height:44px;border-radius:22px;border:1px solid #2a5566;display:flex;align-items:center;justify-content:center;gap:8px;font-weight:700;font-size:15px"><svg width=20 height=20 viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="1.700" stroke-linejoin="round"><path d="M3 8h4l2-3h6l2 3h4v11H3z"/><circle cx="12" cy="13" r="3.500"/></svg>Photo ou vidéo</div></div>
<div style="position:absolute;left:8px;width:384px;bottom:30px;height:52px;border-radius:26px;border:1px solid;${on};display:flex;align-items:center;justify-content:center;font-size:17px;font-weight:700">Enregistrer</div>`;
(async()=>{const b=await chromium.launch(),p=await b.newPage({deviceScaleFactor:2,viewport:{width:400,height:893}});await p.setContent(html);await p.evaluate(()=>document.fonts.ready);await p.screenshot({path:"add_new.png"});
const q=await b.newPage({deviceScaleFactor:1.5,viewport:{width:848,height:960}});
await q.setContent(`<style>body{margin:0;background:#3a4348;color:#fff;font:700 20px "DejaVu Sans";padding:16px;display:flex;gap:16px;width:848px}div{text-align:center;width:400px}img{width:400px;height:893px;display:block;margin-top:8px}</style>`+[["AUJOURD’HUI","pixel/17.png"],["PROPOSÉ","add_new.png"]].map(([t,f])=>`<div>${t}<img src="${uri(f,"image/png")}"></div>`).join(""));
await q.screenshot({path:"session.png",fullPage:true});await b.close()})();
