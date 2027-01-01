// Vérifie la page dans Chromium, format téléphone tactile.
// Usage : node verifier.js page.html dossier_captures [vues|vuesB|vuesC|lent|gestes]  (les parties peuvent tourner en même temps)
const {chromium,devices}=require('playwright'); const [,,page,out,partie]=process.argv;
(async()=>{
 const b=await chromium.launch(); const c=await b.newContext({viewport:{width:390,height:780},deviceScaleFactor:2,isMobile:true,hasTouch:true,offline:true});
 const p=await c.newPage(); const err=[]; p.on('pageerror',e=>err.push(e.message)); p.on('console',m=>m.type()=='error'&&err.push(m.text())); const ext=[]; p.on('request',r=>/^https?:/.test(r.url())&&ext.push(r.url()));
 await p.goto('file://'+page); await p.waitForSelector('body[data-pret]',{timeout:20000});await p.tap('[data-d=A]');await p.waitForTimeout(300);
 const calme=()=>p.waitForFunction(()=>!maquette.actif,null,{timeout:15000});
 const controle=(tot=true)=>p.evaluate(tot=>{const r=[],l=[...document.querySelectorAll('[data-pid]')].filter(e=>+e.style.opacity>.05).map(e=>({t:e.innerText.replace(/\n/g,' '),r:e.getBoundingClientRect(),o:+e.style.opacity}));
   for(let i=0;i<l.length;i++){const a=l[i].r;if(tot&&(a.left<0||a.right>innerWidth||a.top<92||a.bottom>innerHeight-64))r.push('coupée : '+l[i].t);for(let j=i+1;j<l.length;j++){const b=l[j].r;if(a.left<b.right-.5&&b.left<a.right-.5&&a.top<b.bottom-.5&&b.top<a.bottom-.5)r.push('chevauche : '+l[i].t+' / '+l[j].t)}}return r},tot);
 const photo=async n=>{await calme();const r=await controle();console.log(n,await p.textContent('#etat'),r.length?r:'ok');await p.screenshot({path:`${out}/${n}.png`})};
 const Z=['Nord-Medoc','Sud-Medoc','Bassin','Nord-Landes','Sud-Landes','BAB','Sud-PB'];
 if(partie=='vuesB'){await p.tap('[data-d=B]');for(let z=0;z<7;z++)for(const d of [0,1.3]){await p.evaluate(([z,d])=>{const v=maquette.vueZone(z),l=maquette.S.filter(s=>s.zone==z),q=l[l.length>>1],k=2**-d;maquette.aller({x:q.x+(v.x-q.x)*k,y:q.y+(v.y-q.y)*k,z:v.z+d},200)},[z,d]);await p.waitForTimeout(350);await photo('B-'+Z[z]+'-'+d)}}
 if(partie=='vuesC'){await p.tap('[data-d=C]');
   // croisements de traits et pastilles posées sur un point de la plage
   // croisements de traits, traits sur une pastille, points cachés, spots de la zone sans nom
   const traits=()=>p.evaluate(()=>{const M=maquette,l=[...M.P.values()].filter(q=>q.op>.5),V=M.V,e=256*2**V.z;let x=0,sur=0,pt=0;
     const seg=l.map(q=>{let bx,by;if(q.ax<q.px){bx=q.px;by=q.py}else if(q.ax>q.px+q.w){bx=q.px+q.w;by=q.py}else{bx=Math.max(q.px+13,Math.min(q.px+q.w-13,q.ax));by=q.ay<q.py?q.py-13:q.py+13}return [q.ax,q.ay,bx,by]});
     const o=(a,b,c,d,x,y)=>(c-a)*(y-b)-(d-b)*(x-a);for(let i=0;i<seg.length;i++){const [a,b,c,d]=seg[i];for(let j=0;j<seg.length;j++){if(j==i)continue;const [f,g,h,k]=seg[j];
       if(j>i&&o(a,b,c,d,f,g)*o(a,b,c,d,h,k)<0&&o(f,g,h,k,a,b)*o(f,g,h,k,c,d)<0)x++;
       const q=l[j];for(let t=.02;t<1;t+=.02){const X=a+(c-a)*t,Y=b+(d-b)*t;if(X>q.px+1&&X<q.px+q.w-1&&Y>q.py-12&&Y<q.py+12){sur++;break}}}}
     for(const q of l)for(const s of M.S){const sx=(s.x-V.x)*e+innerWidth/2,sy=(s.y-V.y)*e+(92+innerHeight-106)/2;if(sx>q.px+1&&sx<q.px+q.w-1&&sy>q.py-12&&sy<q.py+12)pt++}
     return {croisements:x,traitsSurPastille:sur,pointsCaches:pt,groupes:l.filter(q=>q.n.m.length>1).map(q=>q.n.m.length).join('+')||'aucun',noms:l.filter(q=>q.n.m.length==1).length,zone:M.S.filter(s=>s.zone==M.compte.c).length,maxTrait:Math.round(Math.max(0,...seg.map(s=>Math.hypot(s[2]-s[0],s[3]-s[1]))))}});
   for(let z=0;z<7;z++)for(const d of [0,1]){await p.evaluate(([z,d])=>{const v=maquette.vueZone(z),l=maquette.S.filter(s=>s.zone==z),q=l[l.length>>1],k=2**-d;maquette.aller({x:q.x+(v.x-q.x)*k,y:q.y+(v.y-q.y)*k,z:v.z+d},200)},[z,d]);await p.waitForTimeout(1800);await photo('C-'+Z[z]+'-'+d);console.log('   calcul',await p.evaluate(()=>{const t=performance.now();maquette.calculerC();return Math.round(performance.now()-t)}),'ms');console.log('  ',JSON.stringify(await traits()))}
   for(const [w,h] of [[360,640],[430,880]]){await p.setViewportSize({width:w,height:h});for(const z of [0,4,5,6]){await p.evaluate(z=>maquette.ouvrir(z,200),z);await p.waitForTimeout(1800);await photo('C'+w+'-'+z);console.log('  ',JSON.stringify(await traits()))}}}
 if(!partie||partie=='vues'){
 for(let z=0;z<7;z++)for(const d of [0,1.3]){await p.evaluate(([z,d])=>{const v=maquette.vueZone(z);maquette.aller({...v,z:v.z+d},200)},[z,d]);await p.waitForTimeout(350);await photo('A-'+Z[z]+'-'+d)}
 // Zoom continu aller-retour : aucun chevauchement à aucune image, VIP toujours là, fluidité
 const suivi=await p.evaluate(async()=>{const {aller,S}=maquette,res={im:0,chev:0,absent:0,sauts:0,exemples:[],dt:[]};let stop=false,prev=new Map(),t0=0;
   const f=t=>{if(t0)res.dt.push(t-t0);t0=t;res.im++;const l=[...document.querySelectorAll('[data-pid]')].map(e=>({e,o:+e.style.opacity,r:e.getBoundingClientRect()})).filter(q=>q.o>.02).sort((a,b)=>a.r.top-b.r.top);
     for(let i=1;i<l.length;i++)if(l[i].r.top<l[i-1].r.bottom-.5&&l[i].r.left<l[i-1].r.right&&l[i-1].r.left<l[i].r.right){res.chev++;res.exemples.push(l[i].e.innerText+'/'+l[i-1].e.innerText)}
     const g=S.find(s=>s.n=='La Gravière');const p1=maquette.P.get('s'+g.i);if(!p1||p1.h<1)res.absent++;
     const m=new Map();for(const [k,q] of maquette.P){m.set(k,[q.ay,q.py,q.op]);const a=prev.get(k);if(a&&q.op>.5&&a[2]>.5){const j=Math.abs((q.py-q.ay)-(a[1]-a[0]));if(j>12)res.sauts++}}prev=m;
     if(!stop)requestAnimationFrame(f)};requestAnimationFrame(f);
   const q=S.find(s=>s.n=='La Gravière');for(const z of [16,8,15,9.5]){aller({x:q.x,y:q.y,z},3000);await new Promise(r=>setTimeout(r,3150))}stop=true;res.dt.sort((a,b)=>a-b);res.med=res.dt[res.dt.length>>1];res.p95=res.dt[Math.floor(res.dt.length*.95)];delete res.dt;res.exemples=[...new Set(res.exemples)].slice(0,8);return res});
 console.log('zoom continu',JSON.stringify(suivi));
 }
 if(!partie||partie=='lent'){
 // Zoom lent : une pastille ne doit pas sauter d'une image à l'autre
 const lent=await p.evaluate(async()=>{const {aller,S,P}=maquette,q=S.find(s=>s.n=='La Gravière');aller({x:q.x,y:q.y,z:9},100);await new Promise(r=>setTimeout(r,700));let pire=0,qui='',prev=new Map(),stop=false,im=0;
   const f=()=>{im++;const m=new Map();for(const [k,p] of P){m.set(k,[p.py,p.op]);const a=prev.get(k);if(a&&p.op>.6&&a[1]>.6&&Math.abs(p.py-a[0])>pire){pire=Math.abs(p.py-a[0]);qui=p.el.textContent}}prev=m;if(!stop)requestAnimationFrame(f)};f();
   aller({x:q.x,y:q.y,z:12.5},9000);await new Promise(r=>setTimeout(r,9200));stop=true;return {im,pire:+pire.toFixed(1),qui}});console.log('zoom lent, plus grand déplacement en une image (px)',JSON.stringify(lent));
 }
 if(!partie||partie=='gestes'){
 // Gestes tactiles réels
 const cdp=await c.newCDPSession(p),t=(type,pts)=>cdp.send('Input.dispatchTouchEvent',{type,touchPoints:pts.map(([x,y],id)=>({x,y,id}))}); const vue=()=>p.evaluate(()=>({...maquette.V}));
 await p.evaluate(()=>maquette.aller({...maquette.vueZone(3),z:9.3},200));await p.waitForTimeout(400);await calme();let a=await vue();
 await t('touchStart',[[190,380],[210,420]]);for(let i=1;i<=20;i++){await t('touchMove',[[190-i*3,380-i*5],[210+i*3,420+i*5]]);await p.waitForTimeout(12)}
 let r=await controle(false);await t('touchEnd',[]);await calme();let d=await vue();console.log('pincer',a.z.toFixed(2),'->',d.z.toFixed(2),r.length?r:'ok');await photo('pincer');
 a=d;await t('touchStart',[[200,300]]);for(let i=1;i<=12;i++){await t('touchMove',[[200,300+i*14]]);await p.waitForTimeout(12)}await t('touchEnd',[]);await calme();d=await vue();console.log('glisser',((a.y-d.y)*256*2**d.z).toFixed(0),'px');
 a=await vue();for(let i=0;i<2;i++){await p.touchscreen.tap(20,200);await p.waitForTimeout(60)}await p.waitForTimeout(500);await calme();d=await vue();console.log('double toucher',a.z.toFixed(2),'->',d.z.toFixed(2));
 await p.evaluate(()=>maquette.aller({...maquette.vueZone(3),z:9.3},200));await p.waitForTimeout(400);await calme();a=await vue();
 const g=p.locator('.grp').filter({hasText:/spots/});const n=await g.count();let gros=0,mx=0;for(let i=0;i<n;i++){const v=+(await g.nth(i).textContent()).match(/(\d+) spots/)[1];if(v>mx&&+(await g.nth(i).evaluate(e=>e.style.opacity))>.9){mx=v;gros=i}}
 const bb=await g.nth(gros).boundingBox();await p.touchscreen.tap(bb.x+bb.width/2,bb.y+13);await p.waitForTimeout(900);await calme();d=await vue();console.log('groupe de',mx,a.z.toFixed(2),'->',d.z.toFixed(2));await photo('groupe-ouvert');
 await p.evaluate(()=>{const q=maquette.S.find(s=>s.n=='Les Estagnots');maquette.aller({x:q.x,y:q.y,z:12},200)});await p.waitForTimeout(350);await calme();const m=await p.locator('.top').boundingBox();await p.touchscreen.tap(m.x+30,m.y+13);await p.waitForTimeout(500);await calme();await p.screenshot({path:out+'/fiche.png'});console.log('fiche',await p.textContent('#fiche h2'));
 await p.tap('#bfav');console.log('4e favori',await p.textContent('#dit'));await p.tap('#fiche .x');await p.waitForTimeout(300);
 await p.tap('#garder');await p.waitForTimeout(350);await p.screenshot({path:out+'/memoriser.png'});console.log(await p.textContent('#liste div'));await p.tap('[data-f=copier]');await p.waitForTimeout(300);console.log(await p.textContent('[data-f=copier]'));await p.tap('#reglages .x');
 a=await vue();await p.mouse.move(200,400);await p.mouse.wheel(0,300);await calme();d=await vue();console.log('molette',a.z.toFixed(2),'->',d.z.toFixed(2));
 // Titre des zones : liste, chevrons
 await p.tap('#zone');await p.waitForTimeout(350);await p.screenshot({path:out+'/liste-zones.png'});await p.tap('#zones [data-z="5"]');await p.waitForTimeout(900);await calme();console.log('liste',await p.textContent('#zone'));await p.tap('#apres');await p.waitForTimeout(900);await calme();console.log('chevron',await p.textContent('#zone'));
 await p.tap('[data-d=B]');await p.waitForTimeout(500);await calme();const st=p.locator('.l [data-star]').first();const bs=await st.boundingBox();await p.touchscreen.tap(bs.x+14,bs.y+15);await p.waitForTimeout(300);console.log('étoile en B :',await p.textContent('#dit'));await p.tap('[data-d=A]');
 for(const [w,h] of [[360,640],[430,880],[1280,800]])for(const d of ['A','B']){await p.setViewportSize({width:w,height:h});await p.evaluate(d=>maquette.dessiner(d),d);for(const z of [0,4,6]){await p.evaluate(z=>maquette.ouvrir(z,200),z);await p.waitForTimeout(350);await calme();const r=await controle();console.log(w,d,z,await p.textContent('#etat'),r.length?r:'ok');await p.screenshot({path:`${out}/t${w}-${d}-${z}.png`})}}
 }
 console.log('erreurs',err,'requêtes externes',ext.length); await b.close();
})().catch(e=>{console.error(e);process.exit(1)});
