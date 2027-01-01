// Vérifie chaque bulle à 390 x 844 et fait les captures (captures/). Usage : node verifier.js
const {chromium}=require('playwright'),path=require('path');
(async()=>{const b=await chromium.launch(),p=await b.newPage({viewport:{width:390,height:844},deviceScaleFactor:2}),url='file://'+path.resolve('visites.html'),err=[];
p.on('pageerror',e=>err.push(e.message));
await p.goto(url);await p.evaluate(()=>document.fonts.ready);await p.screenshot({path:'captures/menu.png',fullPage:true});
for(const[v,n]of[['nouveau-a',5],['nouveau-b',5],['spot',4],['ou',4]]){await p.click(`[data-v="${v}"]`);
 for(let k=1;k<=n;k++){await p.waitForTimeout(450);
  const m=await p.evaluate(()=>{const a=document.getElementById('bulle').getBoundingClientRect(),t=document.getElementById('trou'),c=t.getBoundingClientRect();
   return{dans:a.top>=0&&a.bottom<=844&&a.left>=0&&a.right<=390,couvre:t.style.borderColor!='transparent'&&a.top<c.bottom&&a.bottom>c.top}});
  if(!m.dans||m.couvre)err.push(`${v}/${k} ${JSON.stringify(m)}`);
  await p.screenshot({path:`captures/${v}-${k}.png`});await p.click('#suite')}
 if(!await p.isVisible('#menu'))err.push(v+' : pas de retour au menu')}
await p.click('[data-v="spot"]');await p.click('#passer');await p.waitForTimeout(300);await p.screenshot({path:'captures/passer.png'});await p.waitForTimeout(2000);
if(!await p.isVisible('#menu'))err.push('Passer : pas de retour');
console.log(err.length?err:'tout va bien');await b.close()})();
