// node captures.js : captures à 412 et 360 et contrôle des chevauchements
const {chromium}=require('playwright'),path=require('path');
(async()=>{const b=await chromium.launch();
for(const w of [412,360]){const p=await b.newPage({viewport:{width:w,height:900},deviceScaleFactor:2});const errs=[];p.on('pageerror',e=>errs.push(e.message));
 await p.goto('file://'+path.join(__dirname,'maquette.html'));await p.evaluate(()=>document.fonts.ready);await p.waitForTimeout(500);
 const controle=()=>p.evaluate(()=>{const S='.pill,.mod,.meteo span,.a,.c,.pk,.title,.best,#vues,.vue,.ign,#tab span,.direct,.count,.spot';
  const els=[...document.querySelectorAll(S)].map(e=>{let r=e.getBoundingClientRect();if(e.matches('.a,.c,.title')){const g=document.createRange();g.selectNodeContents(e);r=g.getBoundingClientRect()}return[e.className||e.parentNode.className||e.tagName,r,e]});
  const out=[];els.forEach(([n,a,x],i)=>els.slice(i+1).forEach(([m,c,y])=>{if(a.left<c.right-.5&&c.left<a.right-.5&&a.top<c.bottom-1.5&&c.top<a.bottom-1.5&&!x.contains(y))out.push(n+' / '+m)}));
  const m=document.querySelector('.meteo').getBoundingClientRect();if(m.right>document.querySelector('#mot').getBoundingClientRect().right)out.push('météo dépasse');return out});
 console.log(w,'repos',await controle());
 await p.locator('#app').screenshot({path:`${__dirname}/3d-${w}.png`});
 await p.click('#tab');await p.waitForTimeout(400);await p.locator('#app').screenshot({path:`${__dirname}/3d-languette-${w}.png`});await p.click('#tab');await p.waitForTimeout(400);
 await p.click('.pk');await p.waitForTimeout(200);console.log(w,'pic touché',await controle());
 // cas larges : météo à rallonge, phrase longue
 await p.evaluate(()=>{phrase=()=>['Mer encore marquée par le vent d’avant','Houle longue et puissante · Onshore violent et rafaleux'];tout();document.querySelector('.meteo').innerHTML='<span>-12°</span><span>Eau 12°</span><span>100 %</span><span>UV 10</span>'});
 console.log(w,'texte long',await controle(),errs);await p.close()}
await b.close()})();
