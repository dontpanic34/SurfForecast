const {chromium}=require('playwright');(async()=>{const b=await chromium.launch();const ctx=await b.newContext({viewport:{width:412,height:789},deviceScaleFactor:2,hasTouch:true,isMobile:true});const p=await ctx.newPage();const err=[];p.on('pageerror',e=>err.push(e.message));
await p.addInitScript(()=>{if(!sessionStorage.f){sessionStorage.f=1;localStorage.setItem('placer',JSON.stringify({v:1,el:{kj:{x:20,y:-10,s:1.2}},h:{}}))}window.__db={};window.claude={use:async()=>({doc:k=>({set:async v=>{window.__db[k]=v}})})}});
const url='file://'+__dirname+'/repere.html?h=10&v=1';await p.goto(url);await p.waitForTimeout(3500);await p.click('#plb');await p.waitForTimeout(500);
const boite=()=>p.evaluate(()=>{const i=document.querySelector('#plo i.on');if(!i)return null;const r=i.getBoundingClientRect();return[Math.round(r.left),Math.round(r.right),Math.round(r.height)]});
const cles=await p.$$eval('#plt option',o=>o.map(x=>x.value).filter(v=>v&&!v.startsWith('h_')));
const bas=async r=>{const haut=await p.evaluate(()=>!!document.querySelector('#plt').className);if((r>500)!==!haut)return;await p.click('#plt [data-g=pos]')};
const rien=[],ecarts=[];
for(const k of cles){await p.selectOption('#plt select',k);await p.waitForTimeout(450);const a=await boite();if(!a){rien.push(k+' (sans cadre)');continue}
 if(!await p.isVisible('#plt [data-g=w2]')){rien.push(k+' (pas de largeur)');continue}
 for(let i=0;i<3;i++){await p.click('#plt [data-g=w2]');await p.waitForTimeout(60);}await p.waitForTimeout(450);const z=await boite();if(z[1]-z[0]<=a[1]-a[0]+2)rien.push(k+' inchangé '+a+' / '+z);else ecarts.push(k+' '+(z[0]-a[0])+'/+'+(z[1]-a[1]));
 await p.click('#plt [data-g=r]');await p.waitForTimeout(550);const r=await boite();if(r&&(Math.abs(r[0]-a[0])>1||Math.abs(r[1]-a[1])>1))rien.push(k+' remettre '+a+' / '+r);}
console.log('éléments',cles.length,'\nélargis (gauche/droite px)',ecarts.join(' | '),'\nà part',rien);
const cdp=await ctx.newCDPSession(p);const T=(type,pts)=>cdp.send('Input.dispatchTouchEvent',{type,touchPoints:pts.map(([x,y],i)=>({x,y,id:i+1}))});
const glisse=async(de,a)=>{await T('touchStart',[de]);for(let i=1;i<=6;i++)await T('touchMove',[[de[0]+(a[0]-de[0])*i/6,de[1]+(a[1]-de[1])*i/6]]);await T('touchEnd',[]);await p.waitForTimeout(600);};
const poign=()=>p.$$eval('#plo b',l=>l.map(e=>{const r=e.getBoundingClientRect();return[r.x+r.width/2,r.y+r.height/2]}));
await p.selectOption('#plt select','maree');await p.waitForTimeout(450);const a=await boite();let h=await poign();await glisse(h[0],[h[0][0]-60,h[0][1]]);h=await poign();await glisse(h[1],[h[1][0]+60,h[1][1]]);
console.log('poignées marée',a.join(),'->',(await boite()).join());
for(const[k,g,n]of[['modeles','b2',3],['ligne','w2',2],['phrase2','w2',3],['vent','w2',3],['semvent','w2',1]]){await p.selectOption('#plt select',k);await p.waitForTimeout(150);for(let i=0;i<n;i++){await p.click(`#plt [data-g=${g}]`);await p.waitForTimeout(80);}}
await p.waitForTimeout(500);await p.screenshot({path:'l1.png'});await p.click('#plt [data-g=ok]');await p.waitForTimeout(400);console.log(JSON.stringify(await p.evaluate(()=>window.__db['reglages/base'].el)));
await p.selectOption('#plt select','maree');await p.waitForTimeout(450);const av=await boite();await p.click('#plt [data-g=q]');await p.waitForTimeout(500);await p.screenshot({path:'l2.png'});await p.reload();await p.waitForTimeout(3500);await p.click('#plb');await p.selectOption('#plt select','maree');await p.waitForTimeout(600);console.log('après rechargement',av.join(),(await boite()).join(),'erreurs',err);await b.close();})();
