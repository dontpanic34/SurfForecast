// node prise.js <page.html> <dossier_images> <heure> <nb_images> : images à 30 par seconde, forte pluie (2 mm/h), vent 28.
const {chromium}=require('playwright');const fs=require('fs');
const [,,page_,out,heure,nf]=process.argv;
(async()=>{const b=await chromium.launch({args:['--allow-file-access-from-files','--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader','--ignore-gpu-blocklist']});
const p=await b.newPage({viewport:{width:412,height:600},deviceScaleFactor:1});
await p.addInitScript(()=>{let q=[],T=0;window.requestAnimationFrame=f=>(q.push(f),1);performance.now=()=>T;window.pas=dt=>{T+=dt;const l=q;q=[];l.forEach(f=>f(T));};});
const v=x=>Array(24).fill(x);
const d={cle:'a',heure:+heure,cover:v(95),rain:v(2),wind:v(28),dir:v(250),h:v(1.8),p:v(11),lever:8.7,coucher:17.4,face:280,maree:[[-4,0],[2,1],[8,0],[14,1],[20,0],[26,1]],coef:70};
await p.goto('file://'+page_+'?essai='+encodeURIComponent(JSON.stringify(d)));
await p.waitForTimeout(4000);
for(let i=0;i<60;i++){await p.evaluate(()=>pas(33));await p.waitForTimeout(10);}
fs.mkdirSync(out,{recursive:true});
for(let i=0;i<+nf;i++){await p.evaluate(()=>pas(1000/30));await p.screenshot({path:out+'/'+String(i).padStart(3,'0')+'.png'});}
await b.close();})();
