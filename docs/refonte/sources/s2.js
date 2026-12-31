const {chromium}=require("playwright"),fs=require("fs");
const D=process.argv[2],F="../fonts/";
const uri=(f,t)=>`data:${t};base64,`+fs.readFileSync(f).toString("base64");
const eau=uri(D+"/bg_eau.webp","image/webp"),wave=uri(D+"/bg_vague_grosse_off.webp","image/webp"),bar=uri("pixel/01.png","image/png");
const dir=fs.readdirSync(F).find(d=>d.startsWith("fontsource-barlow")&&!d.endsWith("tgz"));
const face=[500,700,800].map(w=>`@font-face{font-family:X;font-weight:${w};src:url(${uri(F+dir+"/package/files/barlow-latin-"+w+"-normal.woff2","font/woff2")})}`).join("");
const sv=b=>`<svg width=26 height=26 viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round">${b}</svg>`;
const I={globe:'<circle cx="12" cy="12" r="9.5"/><path d="M2.500 12h19M12 2.500c-6 5-6 14 0 19M12 2.500c6 5 6 14 0 19"/>',
widget:'<rect x="3" y="3" width="8" height="8" rx="2"/><rect x="13" y="3" width="8" height="8" rx="2"/><rect x="3" y="13" width="8" height="8" rx="2"/><path d="M17 13.5v7M13.5 17h7"/>',
plus:'<path d="M4 7h10M18 7h2M4 17h2M10 17h10"/><circle cx="16" cy="7" r="2"/><circle cx="8" cy="17" r="2"/>',
book:'<path d="M12 6c-2-1.500-5-2-9-1.500v14c4-.5 7 0 9 1.500 2-1.500 5-2 9-1.500v-14c-4-.5-7 0-9 1.500zM12 6v14"/>',
layers:'<path d="M12 3l9 4.500-9 4.500-9-4.500zM3 12l9 4.500 9-4.500M3 16.500l9 4.500 9-4.500"/>',
clock:'<circle cx="12" cy="12" r="9.5"/><path d="M12 7v5l3.500 2"/>',
tour:'<circle cx="12" cy="12" r="9.5"/><path d="M15.500 8.500l-2 5-5 2 2-5z"/>',
code:'<path d="M8 7l-5 5 5 5M16 7l5 5-5 5"/>',
heart:'<path d="M12 20S3 14.5 3 8.5A4.5 4.5 0 0 1 12 6.500a4.500 4.500 0 0 1 9 2C21 14.500 12 20 12 20z"/>'};
const css=`<style>${face}*{box-sizing:border-box;margin:0;padding:0;font-family:X,sans-serif}body{width:400px;height:868px;background:#08141c;color:#fff;position:relative;overflow:hidden}
.card{border-radius:16px;border:1px solid #2f6a7a66;background:linear-gradient(160deg,#0a2a3acc,#0a1c2af2),url(${eau}) center/cover;margin-top:8px}
.row{display:flex;align-items:center;gap:14px;height:50px;padding:0 16px;font-size:17px;font-weight:700}.row+.row{border-top:1px solid #ffffff14}
.row em{margin-left:auto;font-style:normal;font-size:14px;color:#8FD8FF;font-weight:700}.row i{font-style:normal;color:#9fb0bb;font-size:20px;margin-left:auto}.row em+i{margin-left:0}
.lab{font-size:14px;font-weight:700;color:#9fb0bb;margin:0 2px 8px}.seg{display:flex;gap:6px}
.seg span{flex:1;text-align:center;padding:10px 0;border-radius:12px;border:1px solid #2a5566;background:#102a3a;font-weight:700;font-size:14px}
.seg span.on{background:linear-gradient(#0e6f8266,#06223599),url(${eau}) center 35%/cover;border-color:#4fb8cc}</style>
<div style="height:48px;background:url(${bar}) 0 0/400px 893px"></div>`;
const top=t=>`<div style="position:absolute;top:54px;left:18px;right:18px;display:flex;justify-content:space-between;align-items:center;height:42px"><span style="font-size:28px;font-weight:700">‹</span><span style="font-size:20px;font-weight:700;border-bottom:3px solid #27c5e8;padding-bottom:5px;margin-top:6px">${t}</span><span style="font-size:22px">✕</span></div><div style="position:absolute;top:108px;left:6px;width:388px">`;
const row=(i,t,v="")=>`<div class=row>${sv(I[i])}<span>${t}</span>${v?`<em>${v}</em>`:""}<i>›</i></div>`;
const main=css+top("Réglages")+`<div style="height:150px;border-radius:16px;background:#11222e url(${wave}) center 60%/cover;position:relative;text-shadow:0 1px 4px #000c"><div style="position:absolute;left:16px;top:12px;font-size:15px;font-weight:700">Profil</div><div style="position:absolute;left:16px;bottom:12px;font-size:36px;font-weight:800">Avancé +</div><div style="position:absolute;right:16px;bottom:18px;font-size:24px">›</div></div>
<div class=card><div style="padding:14px 14px 12px"><div class=lab>Affichage</div><div class=seg><span class=on>Nouveau</span><span>Classique</span></div><div style="height:14px"></div><div class=lab>Taille du texte</div><div class=seg><span class=on>Normal</span><span>Grand</span><span>Très grand</span></div></div><div style="border-top:1px solid #ffffff14">${row("globe","Langue","Français")}</div></div>
<div class=card>${row("book","Comprendre")}${row("tour","Visite guidée")}</div>
<div class=card>${row("widget","Widget")}${row("plus","Plus de réglages")}</div>
<div style="margin-top:10px;border:1.5px solid #5a6872;border-radius:26px;height:50px;display:flex;gap:8px;align-items:center;justify-content:center;font-weight:700;font-size:16px">${sv(I.heart)}Soutenir Surf Log</div>
<div style="text-align:center;font-size:12px;color:#9fb0bb;margin-top:10px">Surf Log v2.0.1029</div></div>`;
const more=css+top("Plus de réglages")+`<div class=card style="margin-top:0">${row("layers","Sources des prévisions","Auto")}${row("clock","Historique des relevés")}</div><div class=card>${row("code","Développeur")}</div></div>`;
(async()=>{const b=await chromium.launch(),p=await b.newPage({deviceScaleFactor:2,viewport:{width:400,height:868}});
for(const [n,h] of [["m",main],["p",more]]){await p.setContent(h);await p.evaluate(()=>document.fonts.ready);await p.screenshot({path:`s_${n}.png`})}
const q=await b.newPage({deviceScaleFactor:1.5,viewport:{width:848,height:900}});
await q.setContent(`<style>body{margin:0;background:#3a4348;color:#fff;font:700 20px "DejaVu Sans";padding:16px;display:flex;gap:16px;width:848px}div{text-align:center;width:400px}img{width:400px;display:block;margin-top:8px}</style>`+[["RÉGLAGES","m"],["PLUS DE RÉGLAGES","p"]].map(([t,n])=>`<div>${t}<img src="${uri(`s_${n}.png`,"image/png")}"></div>`).join(""));
await q.screenshot({path:"reglages-v4.png",fullPage:true});await b.close()})();
