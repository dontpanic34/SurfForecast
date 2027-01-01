// node captures.js : écrans et planches à 412 et 360, avec contrôle des débordements
const {chromium}=require('playwright'),path=require('path');
(async()=>{const b=await chromium.launch();
for(const w of [412,360])for(const[nom,q]of[['ecran',''],['maree','?p=maree'],['heures','?p=heures'],['chevrons','?p=chevrons']]){
 const p=await b.newPage({viewport:{width:w,height:500},deviceScaleFactor:2});const err=[];p.on('pageerror',e=>err.push(e.message));
 await p.goto('file://'+path.join(__dirname,'maquette.html')+q);await p.waitForSelector('body[data-pret]');await p.waitForTimeout(300);
 const d=await p.evaluate(()=>[...document.querySelectorAll('.col')].flatMap(c=>{const r=c.getBoundingClientRect();return[...c.querySelectorAll('*')].filter(e=>{const x=e.getBoundingClientRect();return x.left<r.left+1||x.right>r.right-1}).map(e=>(e.className.baseVal??e.className)+' '+e.textContent.slice(0,20))}));
 console.log(w,nom,d.length?d:'ok',err);
 await p.locator('#app').screenshot({path:`${__dirname}/${nom}-${w}.png`});await p.close()}
await b.close()})();
