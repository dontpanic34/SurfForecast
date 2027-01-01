// node ciel-captures.js : la vue du ciel avec et sans houle secondaire, côte à côte à 412 px -> ciel-412.png
const {chromium}=require('playwright'),path=require('path'),fs=require('fs');
(async()=>{const b=await chromium.launch(),im=[];
for(const q of ['?p=ciel','?p=ciel&sec=0']){const p=await b.newPage({viewport:{width:412,height:500},deviceScaleFactor:2});p.on('pageerror',e=>console.log(e.message));
 await p.goto('file://'+path.join(__dirname,'maquette.html')+q);await p.waitForSelector('body[data-pret]');await p.waitForTimeout(400);
 im.push((await p.locator('#app').screenshot()).toString('base64'));await p.close()}
const p=await b.newPage({viewport:{width:848,height:500},deviceScaleFactor:2});
await p.setContent('<body style="margin:0;background:#000;display:flex;gap:24px;align-items:flex-start;font:700 15px sans-serif;color:#fff">'+im.map((d,i)=>`<div style="width:412px"><div style="padding:8px 0;text-align:center">${['Avec houle secondaire','Sans houle secondaire'][i]}</div><img width="412" src="data:image/png;base64,${d}"></div>`).join(''));
await p.screenshot({path:path.join(__dirname,'ciel-412.png'),fullPage:true});await b.close()})();
