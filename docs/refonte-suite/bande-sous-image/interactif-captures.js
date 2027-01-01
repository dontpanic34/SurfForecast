// node interactif-captures.js <dossier> : essaie la maquette à 412 et 360 (heures, jours, vue, encart) et contrôle les coupures
const {chromium}=require('playwright'),path=require('path');const dest=process.argv[2]||__dirname;
(async()=>{const b=await chromium.launch();
for(const w of [412,360]){const p=await b.newPage({viewport:{width:w,height:900},deviceScaleFactor:2});const err=[];p.on('pageerror',e=>err.push(e.message));p.on('console',m=>m.type()==='error'&&err.push(m.text()));
 await p.goto('file://'+path.join(__dirname,'maquette-interactive.html'));await p.waitForSelector('body[data-pret]');await p.waitForTimeout(500);
 const controle=()=>p.evaluate(()=>{const o=[];document.querySelectorAll('.col').forEach(c=>{const r=c.getBoundingClientRect();c.querySelectorAll('*').forEach(e=>{const x=e.getBoundingClientRect();if(x.width&&(x.left<r.left+1||x.right>r.right-1))o.push((e.className.baseVal??e.className)+' '+e.textContent.slice(0,18))})});
  const W=document.documentElement.clientWidth;document.querySelectorAll('.bouee,.direct,.meteo,.a,.c,.mod,.spot div').forEach(e=>{if(e.getBoundingClientRect().right>W||e.scrollWidth>e.clientWidth+1&&e.clientWidth)o.push('coupé '+e.textContent)});
  const A=document.querySelector('.bouee').getBoundingClientRect(),D=document.querySelector('.direct').getBoundingClientRect(),m=document.querySelector('.meteo').getBoundingClientRect(),M=document.querySelector('.mod').getBoundingClientRect();if(A.left<D.right)o.push('bouée/direct');if(m.left<M.right)o.push('météo/modèles');return o});
 const pb=new Set();let n=0;
 for(let j=0;j<7;j++){await p.evaluate(j=>{st.j=j;tout()},j);for(let h=0;h<24;h++){await p.evaluate(h=>{st.h=h;tout()},h);(await controle()).forEach(x=>pb.add(j+'/'+h+' '+x));n++}}
 await p.evaluate(()=>{st.j=0;st.h=14;tout()});
 await p.screenshot({path:`${dest}/i-${w}.png`,fullPage:true});
 const box=await p.locator('#heures').boundingBox();await p.mouse.click(box.x+box.width*(7.5/24),box.y+60);
 const apres=await p.evaluate(()=>[document.querySelector('#titre').textContent,document.querySelector('.bouee').textContent]);
 await p.click('#vue');await p.locator('#semaine [data-j="2"]').click();await p.screenshot({path:`${dest}/i2-${w}.png`,fullPage:true});
 await p.click('#tab');await p.waitForTimeout(400);await p.screenshot({path:`${dest}/i3-${w}.png`});await p.click('#tab');

 await p.evaluate(()=>{st.j=0;st.h=14;st.ciel=false;tout()});
 for(const m of ['2D','Carte']){await p.click(`[data-m="${m}"]`);await p.waitForTimeout(1500);(await controle()).forEach(x=>pb.add(m+' '+x));await p.screenshot({path:`${dest}/v-${m}-${w}.png`,fullPage:true})}
 const avant=await p.evaluate(()=>Carte.etat()),r=await p.locator('#carte').boundingBox();await p.mouse.move(r.x+100,r.y+120);await p.mouse.down();await p.mouse.move(r.x+260,r.y+130,{steps:8});await p.mouse.up();await p.waitForTimeout(600);
 await p.screenshot({path:`${dest}/v-glisse-${w}.png`,fullPage:true});console.log('carte',avant,await p.evaluate(()=>Carte.etat()));await p.click('[data-m="3D"]');
 const ferme=await p.evaluate(()=>!document.querySelector('#menu').classList.contains('open'));
 console.log(w,n,'états',[...pb].slice(0,15),pb.size,apres,'encart refermé',ferme,err);await p.close()}
await b.close()})();
