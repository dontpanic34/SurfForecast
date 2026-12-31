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
const lbl=t=>`<div style="font-size:14px;font-weight:700;color:#9fb0bb;margin:4px 2px -2px">${t}</div>`;
const star=f=>`<svg width=20 height=20 viewBox="0 0 24 24" fill="${f?"#FFD21F":"none"}" stroke="${f?"#FFD21F":"#9fb0bb"}" stroke-width="1.700" stroke-linejoin="round"><path d="M12 3l2.700 5.700 6.300.900-4.500 4.400 1 6.200L12 17.300 6.500 20.200l1-6.200L3 9.600l6.300-.900z"/></svg>`;
const chv=(c,z)=>`<svg width=${z} height=${z} viewBox="0 0 24 24" fill="none" stroke="${c}" stroke-width="2.200" stroke-linecap="round" stroke-linejoin="round" style="vertical-align:-3px"><path d="M6 9.500l6 6 6-6"/></svg>`;
const board=([n,type,vol,when,main])=>`<div style="${card};padding:11px 14px"><div style="display:flex;justify-content:space-between;align-items:center"><span style="display:flex;align-items:center;gap:9px">${star(main)}<b style="font-size:20px;font-weight:800">${n}</b></span><b style="font-size:18px;font-weight:800">${vol}</b></div>
<div style="display:flex;justify-content:space-between;align-items:center;margin-top:6px"><span style="font-size:12.5px;font-weight:500;color:#8c9ea9">${type}</span><span style="display:flex;gap:22px">${pen}${bin}</span></div></div>`;
const tile=(l,v,u)=>`<div style="${card};flex:1;padding:8px 14px;display:flex;justify-content:space-between;align-items:center"><span style="font-size:14px;font-weight:700;color:#9fb0bb">${l}</span><span style="display:flex;align-items:center;gap:10px"><b style="font-size:22px;font-weight:800">${v} <span style="font-size:12px;color:#9fb0bb">${u}</span></b>${pen}</span></div>`;
const html=`<style>${face}*{box-sizing:border-box;margin:0;padding:0;font-family:X,sans-serif}body{width:400px;height:893px;background:#08141c;color:#fff;position:relative;overflow:hidden}</style>
<div style="height:48px;background:url(${bar}) 0 0/400px 893px"></div>
<div style="position:absolute;top:54px;left:18px;right:18px;display:flex;justify-content:space-between;align-items:center;height:42px"><span style="font-size:28px;font-weight:700">‹</span><span style="font-size:20px;font-weight:700;border-bottom:3px solid #27c5e8;padding-bottom:5px;margin-top:6px">Mon matériel</span><span style="font-size:22px">✕</span></div>
<div style="position:absolute;top:110px;left:8px;width:384px;display:flex;flex-direction:column;gap:10px">
<div style="${card};padding:14px 16px;text-align:center"><div style="font-size:14px;font-weight:700;color:#9fb0bb;display:flex;justify-content:center;align-items:center;gap:7px">Ton volume <i style="font-style:normal;width:17px;height:17px;border-radius:9px;border:1.500px solid #8FD8FF;color:#8FD8FF;font-size:11px;display:flex;align-items:center;justify-content:center">i</i></div>
<div style="font-size:48px;font-weight:800;line-height:56px">32 à 36 <span style="font-size:24px">L</span></div>
<div style="height:8px;border-radius:4px;background:#ffffff1f;position:relative;margin:6px 4px 10px"><i style="position:absolute;left:23%;width:6%;top:0;bottom:0;border-radius:4px;background:#27c5e8"></i></div>
<div style="font-size:13px;font-weight:500;color:#8c9ea9">Shortboard</div>
<div style="font-size:14px;font-weight:700;color:#8FD8FF;margin-top:8px">Aller plus loin ${chv("#8FD8FF",16)}</div></div>
<div style="display:flex;gap:8px">${tile("Poids","70","kg")}${tile("Âge","30","ans")}</div>
${lbl("Mes planches")}
${[["G-Skate","Autre","32,5 L","mou",1],["Spun","Autre","34 L","creux, puissant",0],["Xero","Shortboard","31,5 L","petit, mou",0]].map(board).join("")}</div>
<div style="position:absolute;left:8px;width:384px;bottom:30px;height:52px;border-radius:26px;border:1px solid;${on};display:flex;align-items:center;justify-content:center;font-size:17px;font-weight:700">+ Ajouter une planche</div>`;
(async()=>{const b=await chromium.launch(),p=await b.newPage({deviceScaleFactor:2,viewport:{width:400,height:893}});await p.setContent(html);await p.evaluate(()=>document.fonts.ready);await p.screenshot({path:"mat.png"});
const q=await b.newPage({deviceScaleFactor:1.5,viewport:{width:848,height:960}});
await q.setContent(`<style>body{margin:0;background:#3a4348;color:#fff;font:700 20px "DejaVu Sans";padding:16px;display:flex;gap:16px;width:848px}div{text-align:center;width:400px}img{width:400px;height:893px;display:block;margin-top:8px}</style>`+[["AUJOURD’HUI","pixel/10.png"],["PROPOSÉ","mat.png"]].map(([t,f])=>`<div>${t}<img src="${uri(f,"image/png")}"></div>`).join(""));
await q.screenshot({path:"materiel.png",fullPage:true});await b.close()})();
