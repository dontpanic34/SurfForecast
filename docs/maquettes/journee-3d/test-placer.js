const {chromium}=require('playwright');(async()=>{const b=await chromium.launch();const ctx=await b.newContext({viewport:{width:412,height:789},deviceScaleFactor:2,hasTouch:true});const p=await ctx.newPage();const err=[];p.on('pageerror',e=>err.push(e.message));
await p.addInitScript(()=>{window.__db={};window.claude={use:async n=>n==='db'?{doc:k=>({set:async v=>{window.__db[k]=v}})}:null}});
const url='file://'+__dirname+'/repere.html?h=10&v=1';await p.goto(url);await p.waitForTimeout(3500);
await p.screenshot({path:'p0.png'});await p.click('#plb');await p.waitForTimeout(600);await p.screenshot({path:'p1.png'});
const cadre=()=>p.evaluate(()=>{const i=document.querySelector('#plo i.on');if(!i)return null;const r=i.getBoundingClientRect();return{x:r.x,y:r.y,w:r.width,h:r.height,k:document.querySelector('#plt select').value}});
const cles=await p.$$eval('#plt option',o=>o.map(x=>x.value).filter(v=>v&&!v.startsWith('h_')));
let vide=[],ok=0,rate=[];
for(const k of cles){await p.selectOption('#plt select',k);await p.waitForTimeout(60);let r=await cadre();if(!r){vide.push(k);continue}
 const bas=await p.evaluate(()=>!document.querySelector('#plt').className);if((r.y+r.h/2>560)===bas){await p.click('#plt [data-g=pos]')}
 const cx=r.x+r.w/2,cy=r.y+r.h/2;await p.mouse.move(cx,cy);await p.mouse.down();await p.mouse.move(cx+14,cy-10,{steps:3});await p.mouse.up();await p.waitForTimeout(450);
 const a=await cadre();if(a&&a.k===k&&Math.abs(a.x-r.x-14)<4&&Math.abs(a.y-r.y+10)<4)ok++;else rate.push(k+' -> '+(a?a.k+' '+Math.round(a.x-r.x)+','+Math.round(a.y-r.y):'rien'));
 await p.selectOption('#plt select',k);await p.click('#plt [data-g=r]');await p.waitForTimeout(120);}
console.log('sans cadre',vide,'glissés',ok,'/',cles.length,'écarts',rate);
if(await p.evaluate(()=>!!document.querySelector('#plt').className))await p.click('#plt [data-g=pos]');
for(const[k,g,n]of[['kj','s2',3],['maree','h2',1],['houle','s',1],['h_cam','s2',2],['h_maree','s',3],['h_horizon','s2',2],['h_courbes','s2',3]]){await p.selectOption('#plt select',k);for(let i=0;i<n;i++){await p.click(`#plt [data-g=${g}]`);await p.waitForTimeout(150);}}
await p.waitForTimeout(500);await p.screenshot({path:'p2.png'});await p.click('#plt [data-g=ok]');await p.waitForTimeout(400);
console.log('message:',await p.textContent('#plt p'));console.log('base:',JSON.stringify(await p.evaluate(()=>window.__db)));
await p.click('#plt [data-g=q]');await p.waitForTimeout(300);await p.screenshot({path:'p3.png'});await p.goto(url);await p.waitForTimeout(4000);await p.screenshot({path:'p4.png'});
await p.click('#plb');await p.click('#plt [data-g=rt]');await p.waitForTimeout(300);await p.click('#plt [data-g=q]');await p.waitForTimeout(1500);await p.screenshot({path:'p5.png'});
console.log('erreurs',err);await b.close();})();
