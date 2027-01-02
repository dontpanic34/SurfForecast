const {chromium}=require("playwright"),fs=require("fs");
const D=process.argv[2],F="../fonts/";
const uri=(f,t)=>`data:${t};base64,`+fs.readFileSync(f).toString("base64");
const eau=uri(D+"/bg_eau.webp","image/webp"),home=uri("pixel/01.png","image/png");
const dir=fs.readdirSync(F).find(d=>d.startsWith("fontsource-barlow")&&!d.endsWith("tgz"));
const face=[500,700,800].map(w=>`@font-face{font-family:X;font-weight:${w};src:url(${uri(F+dir+"/package/files/barlow-latin-"+w+"-normal.woff2","font/woff2")})}`).join("");
// titre, texte, trou [x,y,l,h], haut de la bulle
const S=[["Tes spots","Touche un nom. La loupe pour en chercher un.",[6,62,388,38],114],
["La webcam","Le spot en direct.",[4,108,338,154],276],
["La scène","Vent, houle et marée à l’heure choisie. Le bouton en haut change 2D / 3D.",[4,330,392,242],180],
["La semaine","Touche un jour pour voir ses heures.",[4,720,392,148],560],
["Le carnet","Note ta session : l’appli garde les conditions.",[344,189,52,38],244]];
const phone=([t,x,h,y],i)=>`<div class=ph><img src="${home}"><div style="position:absolute;left:${h[0]}px;top:${h[1]}px;width:${h[2]}px;height:${h[3]}px;border-radius:14px;box-shadow:0 0 0 2000px #02080dcc;border:2px solid #4fb8cc"></div>
<div class=bu style="top:${y}px"><div style="font-size:21px;font-weight:800">${t}</div><div style="font-size:16px;font-weight:500;line-height:21px;margin-top:4px;color:#dbe9ef">${x}</div>
<div style="display:flex;align-items:center;margin-top:12px"><span style="font-size:15px;font-weight:700;color:#9fb0bb">Passer</span><span style="display:flex;gap:6px;margin:0 auto">${S.map((_,k)=>`<i style="width:${k==i?18:7}px;height:7px;border-radius:4px;background:${k==i?"#8FD8FF":"#ffffff44"}"></i>`).join("")}</span><span class=ok>${i==S.length-1?"C’est parti":"Suivant"}</span></div></div></div>`;
const html=`<style>${face}*{box-sizing:border-box;margin:0;padding:0;font-family:X,sans-serif}body{width:2080px;background:#3a4348;color:#fff;padding:20px;display:flex;gap:10px}
.c{width:400px;text-align:center;font-size:22px;font-weight:800}.ph{width:400px;height:893px;position:relative;overflow:hidden;margin-top:8px;text-align:left;font-size:16px}.ph img{width:400px;display:block}
.bu{position:absolute;left:24px;width:352px;padding:16px;border-radius:18px;border:1px solid #4fb8cc88;background:linear-gradient(160deg,#0a2a3af2,#0a1c2afa),url(${eau}) center/cover;box-shadow:0 8px 24px #000a}
.ok{padding:9px 18px;border-radius:20px;border:1px solid #4fb8cc;background:linear-gradient(#0e6f8266,#06223599),url(${eau}) center 35%/cover;font-weight:700;font-size:15px}</style>`+S.map((s,i)=>`<div class=c>${i+1} / 5${phone(s,i)}</div>`).join("");
(async()=>{const b=await chromium.launch(),p=await b.newPage({deviceScaleFactor:1.2,viewport:{width:2080,height:960}});await p.setContent(html);await p.evaluate(()=>document.fonts.ready);await p.screenshot({path:"visite.png",fullPage:true});await b.close()})();
