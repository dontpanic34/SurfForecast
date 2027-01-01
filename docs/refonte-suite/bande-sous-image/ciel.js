// node ciel.js <dossier app/src/main/assets> : la vue du ciel de Montalivet rendue par mer3d.html -> ciel-montalivet.jpg
const {chromium}=require('playwright'),path=require('path');
const s=v=>Array(24).fill(v);
const d={cle:'m',heure:14,h:s(1.8),p:s(10),wind:s(40),raf:s(55),dir:s(157),cover:s(30),rain:s(0),lever:8.72,coucher:17.55,face:270,ville:'montalivet',maree:[[1.83,1],[7.6,0],[14.32,1],[20.03,0]],coef:46,zoom:0};
(async()=>{const b=await chromium.launch({args:['--use-angle=swiftshader','--enable-unsafe-swiftshader','--allow-file-access-from-files']});
 const p=await b.newPage({viewport:{width:400,height:245},deviceScaleFactor:2});p.on('console',m=>console.log(m.text()));p.on('pageerror',e=>console.log(e.message));
 await p.goto('file://'+path.resolve(process.argv[2],'mer3d.html')+'?q=1&essai='+encodeURIComponent(JSON.stringify(d)));
 await p.waitForTimeout(45000);await p.screenshot({path:path.join(__dirname,'ciel-montalivet.jpg'),quality:88,type:'jpeg'});await b.close()})();
