// Vérifie « cacher des spots » à 390 px et fait les captures.
// Usage : node verifier.js $PWD/cacher-spots.html $PWD/captures
const {chromium}=require('playwright');(async()=>{const b=await chromium.launch(),err=[],out=process.argv[3];
const verif=(c,t)=>{console.log(c?'ok   ':'ÉCHEC',t);if(!c)process.exitCode=1};
for(const [w,h,photos] of [[390,780,true],[360,640,false]]){
const c=await b.newContext({viewport:{width:w,height:h},deviceScaleFactor:2,isMobile:true,hasTouch:true,offline:true}),p=await c.newPage();
p.on('pageerror',e=>err.push(e.message));p.on('console',m=>m.type()=='error'&&err.push(m.text()));
await p.goto('file://'+process.argv[2]);await p.waitForSelector('body[data-pret]');
const calme=async()=>{await p.waitForTimeout(700);await p.waitForFunction(()=>!maquette.actif)};
const photo=async n=>{await calme();if(photos)await p.screenshot({path:`${out}/${n}.jpg`,type:'jpeg',quality:82})};
const noms=()=>p.locator('#se-l .r:not(.cac) .n>span').allTextContents();
const etat=()=>p.evaluate(()=>({m:Object.keys(maquette.masques),f:[...maquette.favoris]}));
const cdp=await c.newCDPSession(p),t=(type,pts)=>cdp.send('Input.dispatchTouchEvent',{type,touchPoints:pts.map(([x,y])=>({x,y,id:0}))});
const glisser=async(nom,dx)=>{const l=p.locator('#se-l .r',{hasText:nom}).first();await l.scrollIntoViewIfNeeded();await calme();const r=await l.boundingBox(),x=r.x+r.width-90,y=r.y+r.height/2;await t('touchStart',[[x,y]]);for(let i=1;i<=8;i++){await t('touchMove',[[x+dx*i/8,y]]);await p.waitForTimeout(16)}await t('touchEnd',[]);await p.waitForTimeout(400)};
await calme();const depart=await noms();await photo('01-depart');
// 1. glisser une ligne
await glisser('Les Estagnots',-130);verif(await p.locator('#se-l .r.ouvert').count()==1,'glisser ouvre le bouton Cacher');await photo('02-glisser');
await p.locator('#se-l .r.ouvert .k').tap();await calme();
verif((await etat()).m.includes('Les Estagnots')&&!(await noms()).includes('Les Estagnots'),'Les Estagnots caché, absent de la liste');
verif(await p.locator('#dit.o button').count()==1,'message avec Annuler');await photo('03-cache-annuler');
await p.locator('#dit button').tap();await calme();verif((await etat()).m.length==0&&(await noms()).length==depart.length,'Annuler le réaffiche');
await glisser('Les Estagnots',-130);await p.locator('#se-l .r.ouvert .k').tap();await calme();
// 2. par la fiche, sur un favori
await p.locator('#se-l .r',{hasText:'La Gravière'}).locator('.c').tap();await p.waitForTimeout(500);await photo('04-fiche');
await p.tap('#bcache');await p.waitForTimeout(500);verif(await p.locator('#conf.o').count()==1,'un favori demande confirmation');await photo('05-favori-confirmer');
await p.tap('#oui');await calme();let e=await etat();verif(e.m.includes('La Gravière')&&!e.f.includes('La Gravière'),'favori caché : retiré des favoris');
await p.waitForTimeout(6000);await photo('06-liste-et-carte');
// 3. retrouver (variante A)
verif(/2 spots cachés ici/.test(await p.textContent('#se-l .voir')),'ligne « 2 spots cachés ici »');
await p.locator('#se-l .voir').tap();await calme();verif(await p.locator('#se-l .r.cac').count()==2,'les deux lignes cachées se déplient');await photo('07-voir-les-caches');
await p.locator('#se-l .voir').tap();await calme();
// 4. Top et Favoris
await p.tap('#se-f [data-f=top]');await calme();const top=await noms();verif(top.length==5&&!top.includes('Les Estagnots')&&!top.includes('La Gravière'),'Top : 5 spots, sans les cachés ('+top.join(', ')+')');await photo('08-top');
await p.tap('#se-f [data-f=fav]');await calme();await photo('09-favoris');
await p.tap('#se-f [data-f=tous]');await calme();
// 5. Où surfer
await p.tap('#boussole');await p.waitForTimeout(400);const ou=await p.textContent('#ou ol');verif(!ou.includes('Estagnots')&&!ou.includes('Gravière')&&await p.locator('#ou li').count()==5,'Où surfer ne propose pas les cachés');await photo('10-ou-surfer');
await p.tap('#ou-c');await p.waitForTimeout(500);verif(await p.locator('#caches .re').count()==2,'liste de tous les spots cachés');await photo('11-tous-les-caches');
await p.tap('#caches .x');await p.waitForTimeout(400);await p.tap('#ou .x');
await p.tap('#zone');await p.waitForTimeout(500);await photo('12-zones');await p.tap('#zones .x');await p.waitForTimeout(400);
// 6. variante B
await p.tap('[data-v=B]');await calme();verif(await p.textContent('#se-f [data-f=cac]')=='Cachés 2'&&await p.locator('#se-l .voir').count()==0,'B : bouton « Cachés 2 »');await photo('13-B-bouton');
await p.tap('#se-f [data-f=cac]');await calme();await photo('14-B-caches');
// 7. réafficher
await p.locator('#se-l .r',{hasText:'La Gravière'}).locator('.re').tap();await calme();e=await etat();verif(!e.m.includes('La Gravière')&&e.f.includes('La Gravière'),'réaffiché : redevient favori');await photo('15-reaffiche');
await p.locator('#se-l .re').first().tap();await calme();verif((await etat()).m.length==0&&await p.locator('#se-f [data-f=cac]').isHidden()&&(await noms()).length==depart.length,'plus rien de caché : le bouton disparaît, liste complète');
// 8. gardé après rechargement, secteur entier caché
await p.tap('[data-v=A]');await p.evaluate(()=>{const m={};for(const s of maquette.S)if(s.zone==4)m[s.n]={fav:false,i:-1};localStorage.setItem('cacher-caches',JSON.stringify(m))});await p.reload();await p.waitForSelector('body[data-pret]');await calme();
verif(/Tous les spots de ce secteur sont cachés/.test(await p.textContent('#se-l')),'gardé après rechargement ; secteur entier caché annoncé');
verif(await p.evaluate(()=>document.documentElement.scrollWidth<=innerWidth&&document.querySelector('#se-f').scrollWidth<=document.querySelector('#se-f').clientWidth),w+' px : pas de débordement');
await c.close()}
verif(!err.length,'aucune erreur '+err.join(' | '));await b.close()})();
