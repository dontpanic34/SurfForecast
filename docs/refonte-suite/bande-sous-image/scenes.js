// node scenes.js <dossier app/src/main/assets> : les quatre images de la maquette interactive (plage et ciel, jour et nuit)
const {chromium}=require('playwright'),path=require('path');
const s=v=>Array(24).fill(v);
const base={cle:'m',h:s(1.8),p:s(10),wind:s(11),raf:s(16),dir:s(157),cover:s(30),rain:s(0),lever:8.72,coucher:17.55,face:270,ville:'montalivet',maree:[[1.83,1],[7.6,0],[14.32,1],[20.03,0]],coef:46};
(async()=>{const b=await chromium.launch({args:['--use-angle=swiftshader','--enable-unsafe-swiftshader','--allow-file-access-from-files']});
 for(const[n,heure,zoom]of[['plage-jour',14,1],['ciel-jour',14,0],['plage-nuit',21,1],['ciel-nuit',21,0]]){
  const p=await b.newPage({viewport:{width:400,height:245},deviceScaleFactor:2});p.on('pageerror',e=>console.log(e.message));
  await p.goto('file://'+path.resolve(process.argv[2],'mer3d.html')+'?q=1&essai='+encodeURIComponent(JSON.stringify({...base,heure,zoom})));
  await p.waitForTimeout(40000);await p.screenshot({timeout:90000,path:path.join(__dirname,`scene-${n}.jpg`),quality:86,type:'jpeg'});await p.close();console.log(n)}await b.close()})();
