// le vrai lecteur + le vrai script : suit ce qui est montré pendant N s
const {chromium}=require('playwright'),fs=require('fs');const As='../nuit/ecran-wt/app/src/main/assets/',J=JSON.parse(fs.readFileSync('atlas.json'));
const N=+process.argv[2],a=+process.argv[3],b=+process.argv[4],nom=process.argv[5];
(async()=>{const br=await chromium.launch({args:['--autoplay-policy=no-user-gesture-required']});const p=await br.newPage({viewport:{width:360,height:161},userAgent:"Mozilla/5.0 (Linux; Android 13; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"});
await p.route(/ds\d-cache\.quanteec\.com/,r=>r.continue({url:r.request().url().replace(/ds\d-cache/,'deliverys5')}));
await p.goto('https://pv.viewsurf.com/1704/Vendays-Montalivet-Plage',{waitUntil:'domcontentloaded',timeout:20000}).catch(()=>{});
const js=fs.readFileSync(As+'camvagues.js','utf8')+"\nCamVagues.charge('data:image/png;base64,"+fs.readFileSync(As+'cam_montalivet_reperes.png').toString('base64')+"',"+JSON.stringify(J.pos)+","+J.total+");";
const cdp=await p.context().newCDPSession(p);await cdp.send('Runtime.evaluate',{expression:js});
const t0=Date.now();let der='',k=0;while(Date.now()-t0<N*1000){
const e=await p.evaluate(([a,b])=>{CamVagues.regle(true,a,b,1,0,true);const v=document.querySelector('video'),i=CamVagues._(),h=i.H.at(-1),f=[...document.querySelectorAll('canvas')].some(c=>c.style.display==='block'&&c.style.zIndex==='9999');return{e:CamVagues.etat(),t:v?+v.currentTime.toFixed(0):0,p:i.x&&Math.round(i.x),cache:f,perdu:i.perdu,buf:v?[...Array(v.buffered.length)].map((_,i)=>Math.round(v.buffered.start(i))+'-'+Math.round(v.buffered.end(i))).join(' '):''}},[a,b]);
const c=e.e.split(';')[0]+e.cache;if(c!==der||k++%12===0)console.log(((Date.now()-t0)/1000).toFixed(0)+'s',JSON.stringify(e));der=c;await p.waitForTimeout(700);}
await p.screenshot({path:nom+'.png'});await br.close();})().catch(e=>console.log(e.message.slice(0,300)));
