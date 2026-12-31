const {chromium}=require("playwright"),fs=require("fs");
const D=process.argv[2],F="../fonts/";
const src=fs.readFileSync("r3.js","utf8").replace("top:392px;height:122px","top:392px;height:130px").replace("top:520px;height:128px","top:528px;height:138px").replace("top:654px;height:54px","top:672px;height:54px");
const [reg,jou,ou]=new Function("require","process",src.slice(0,src.indexOf("(async()=>{"))+";return [reg,jou,ou]")(require,{argv:["","",D]});
const eau="data:image/webp;base64,"+fs.readFileSync(D+"/bg_eau.webp").toString("base64");
const card='[style*="background:#11222e;border-radius"]';
const B=`.seg span{border:1px solid #2a5566;background:#102a3a}
.seg span.on{background:linear-gradient(#0e6f8266,#06223599),url(${eau}) center 35%/cover;color:#fff;border-color:#4fb8cc}
${card},.c:not([style*="reflet"]):not([style*="height:264px"]),.c.r{background-image:linear-gradient(160deg,#0a2a3acc,#0a1c2af2),url(${eau})!important;background-size:cover!important;border:1px solid #2f6a7a66}
.pill{border-color:#4fb8cc88}
div[style*="background:#8FD8FF;color:#06202c"]{background:linear-gradient(#0e6f8244,#06223577),url(${eau}) center 35%/cover!important;color:#fff!important;border:1px solid #4fb8cc}`;
const fonts=[["1. Inter","inter"],["2. Manrope","manrope"],["3. Outfit","outfit"],["4. Barlow","barlow"]];
const face=n=>{const dir=fs.readdirSync(F).find(d=>d.startsWith("fontsource-"+n)&&!d.endsWith("tgz"));return [500,700,800].map(w=>`@font-face{font-family:X;font-weight:${w};src:url(data:font/woff2;base64,${fs.readFileSync(F+dir+"/package/files/"+n+"-latin-"+w+"-normal.woff2").toString("base64")})}`).join("")};
(async()=>{const b=await chromium.launch(),p=await b.newPage({deviceScaleFactor:2,viewport:{width:400,height:868}});
for(const [name,h] of [["reg",reg],["jou",jou],["ou",ou]]){await p.setContent(h+`<style>${B}${face("barlow")}*{font-family:X,sans-serif!important}</style>`);await p.evaluate(()=>document.fonts.ready);await p.screenshot({path:`fin_${name}.png`})}
const q=await b.newPage({deviceScaleFactor:1.5,viewport:{width:1264,height:900}});
await q.setContent(`<style>body{margin:0;background:#3a4348;color:#fff;font:700 20px "DejaVu Sans";padding:16px;display:flex;gap:16px;width:1264px}div{text-align:center;width:400px}img{width:400px;display:block;margin-top:8px}</style>`+[["RÉGLAGES","reg"],["CARNET","jou"],["OÙ SURFER","ou"]].map(([t,n])=>`<div>${t}<img src="data:image/png;base64,${fs.readFileSync(`fin_${n}.png`).toString("base64")}"></div>`).join(""));
await q.screenshot({path:"refonte-v3.png",fullPage:true});
await b.close()})();
