// Captures : node captures.js <dossier de sortie>
const {chromium}=require('playwright'),path=require('path');
(async()=>{const out=process.argv[2]||__dirname,b=await chromium.launch();const errs=[];
for(const w of [412,360]){const p=await b.newPage({viewport:{width:w,height:900},deviceScaleFactor:2});p.on('pageerror',e=>errs.push(e.message));
 await p.goto('file://'+path.join(__dirname,'maquette.html'));await p.evaluate(()=>document.fonts.ready);await p.waitForTimeout(500);
 const shot=async(n,f)=>{await p.evaluate(f);await p.waitForTimeout(150);await p.locator('#app').screenshot({path:`${out}/${n}-${w}.png`})};
 await shot('avant',()=>choisir('v','avant'));
 await shot('apres',()=>choisir('v','apres'));
 await shot('apres-touche',()=>document.querySelector('.pk').click());
 await shot('baisse',()=>choisir('cas','baisse'));
 await shot('baisse-mot',()=>choisir('calme','dire'));
 await shot('bientot',()=>choisir('cas','bientot'));
 await shot('long',()=>choisir('cas','long'));
 await shot('long-avant',()=>choisir('v','avant'));
 await shot('etoile',()=>{choisir('v','apres');page('matos')});
 console.log(w,'débordement',await p.evaluate(()=>document.documentElement.scrollWidth>innerWidth));}
console.log(errs);await b.close()})();
