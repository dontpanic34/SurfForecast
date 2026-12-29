const {chromium}=require('playwright');(async()=>{const b=await chromium.launch();const ctx=await b.newContext({viewport:{width:412,height:789},deviceScaleFactor:2,hasTouch:true,isMobile:true});const p=await ctx.newPage();const err=[];p.on('pageerror',e=>err.push(e.message));
await p.addInitScript(()=>{window.__db={};window.claude={use:async()=>({doc:k=>({set:async v=>{window.__db[k]=v}})})}});
const url='file://'+__dirname+'/repere.html?h=10&v=1';await p.goto(url);await p.waitForTimeout(3500);await p.click('#plb');await p.waitForTimeout(500);
const cdp=await ctx.newCDPSession(p);const T=(type,pts)=>cdp.send('Input.dispatchTouchEvent',{type,touchPoints:pts.map(([x,y],i)=>({x,y,id:i+1}))});
const glisse=async(de,a,n=6)=>{await T('touchStart',de);for(let i=1;i<=n;i++)await T('touchMove',de.map((d,j)=>[d[0]+(a[j][0]-d[0])*i/n,d[1]+(a[j][1]-d[1])*i/n]));await T('touchEnd',[]);await p.waitForTimeout(500);};
const rect=()=>p.evaluate(()=>{const e=document.querySelector('#ex .kw');const r=e.getBoundingClientRect();return{x:r.x+r.width/2,y:r.y+r.height/2,w:r.width}});
const etat=()=>p.evaluate(()=>({z:window.__zoom||1,t:document.body.style.transform,barre:document.getElementById('plt').getBoundingClientRect().width,cv:[...document.querySelectorAll('canvas')].map(c=>c.width).join(),s:localStorage.getItem('placer')}));
const r0=await rect(),e0=await etat();
/* pincer autour des kJ : écartement x3,2 */
await glisse([[r0.x-30,r0.y],[r0.x+30,r0.y]],[[r0.x-96,r0.y],[r0.x+96,r0.y]]);const r1=await rect(),e1=await etat();
console.log('avant',r0,e0.cv,'\nzoom',e1.z,'centre kJ resté à',Math.round(r1.x-r0.x),Math.round(r1.y-r0.y),'largeur x',(r1.w/r0.w).toFixed(2),'barre',e0.barre,e1.barre,'toiles',e1.cv,'élément modifié',e1.s);
await p.screenshot({path:'z1.png'});
/* un doigt sur l'élément : 64 px écran */
await glisse([[r1.x,r1.y]],[[r1.x+64,r1.y-32]]);const r2=await rect(),e2=await etat();console.log('glissé écran',(r2.x-r1.x).toFixed(1),(r2.y-r1.y).toFixed(1),JSON.parse(e2.s).el);
/* deux doigts parallèles : la vue se déplace, rien d'autre */
await glisse([[150,300],[250,300]],[[190,340],[290,340]]);const r3=await rect(),e3=await etat();console.log('vue à deux doigts',(r3.x-r2.x).toFixed(1),(r3.y-r2.y).toFixed(1),'réglages inchangés',e3.s===e2.s);
/* un doigt dans le vide : la vue suit */
const libre=await p.evaluate(()=>{const B=[...document.querySelectorAll('#plo i')].map(i=>i.getBoundingClientRect());for(let y=60;y<480;y+=10)for(let x=20;x<390;x+=10)if(!B.some(r=>x>r.left-20&&x<r.right+20&&y>r.top-20&&y<r.bottom+20))return[x,y]});
await glisse([libre],[[libre[0]-30,libre[1]-30]]);const r4=await rect(),e4=await etat();console.log('vide',libre,'vue',(r4.x-r3.x).toFixed(1),(r4.y-r3.y).toFixed(1),'inchangés',e4.s===e3.s);
await p.click('#plt [data-g=v]');await p.waitForTimeout(500);const r5=await rect(),e5=await etat();console.log('Vue entière',e5.z,JSON.stringify(e5.t),'décalage de kJ',(r5.x-r0.x).toFixed(1),(r5.y-r0.y).toFixed(1),'attendu',[(r2.x-r1.x)/e1.z,(r2.y-r1.y)/e1.z].map(v=>v.toFixed(1)));
await p.screenshot({path:'z2.png'});await p.click('#plt [data-g=ok]');await p.waitForTimeout(400);console.log(JSON.stringify(await p.evaluate(()=>window.__db['reglages/base'].el)));
await p.click('#plt [data-g=q]');await p.reload();await p.waitForTimeout(3500);const r6=await rect();console.log('après rechargement',(r6.x-r5.x).toFixed(1),(r6.y-r5.y).toFixed(1),'erreurs',err);await b.close();})();
