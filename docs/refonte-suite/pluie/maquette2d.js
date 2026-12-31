// node maquette2d.js <dossier estampe de unified> <sortie.png> : vue 2D, pluie actuelle | pluie B « Fine » (maquette, aucun code de l'appli modifié).
const {chromium}=require('playwright'),fs=require('fs'),path=require('path'),{execFileSync}=require('child_process');
const [,,dir,out]=process.argv;
const src=fs.readFileSync(path.join(dir,'index.html'),'utf8');
const ligne='if(d.pluie)for(let y=0;y<H;y+=1000)g.drawImage(A[3],0,y,1600,1000);';
if(!src.includes(ligne))throw new Error('ligne de pluie introuvable');
// B : mêmes gouttes photo, pâles, et qui s'effacent de l'horizon vers la plage.
const fine=`if(d.pluie){const p=toile(1600,H),q=p.getContext('2d');for(let y=0;y<H;y+=1000)q.drawImage(A[3],0,y,1600,1000);q.globalCompositeOperation='destination-in';const m=q.createLinearGradient(0,o+150,0,o+650);m.addColorStop(0,'rgba(0,0,0,.45)');m.addColorStop(1,'rgba(0,0,0,.12)');q.fillStyle=m;q.fillRect(0,0,1600,H);g.drawImage(p,0,0);}`;
fs.writeFileSync(path.join(dir,'b.html'),src.replace(ligne,fine));
(async()=>{const b=await chromium.launch({args:['--allow-file-access-from-files']});const images=[];
for(const [page,nom] of [['index.html','Actuelle'],['b.html','B · Fine']]){const p=await b.newPage({viewport:{width:412,height:600},deviceScaleFactor:2});p.on('pageerror',e=>console.log(e.message));
 await p.addInitScript(()=>{window.App={pret(){window.fini=1},souci(m){console.log(m)}}});
 await p.goto('file://'+path.resolve(dir,page));await p.evaluate(()=>scene({t:'15',w:'on',c:'pluie',couv:0,pluie:1,k:'parapluie',bain:0,vide:0,g:3}));
 await p.waitForFunction(()=>window.fini);const f=out+'.'+images.length+'.png';await p.screenshot({path:f});images.push([f,nom]);await p.close();}
await b.close();
const t=n=>`drawbox=0:0:iw:80:black@0.75:t=fill,drawtext=text='${n}':x=(w-tw)/2:y=22:fontsize=40:fontcolor=white`;
execFileSync('ffmpeg',['-loglevel','error','-y','-i',images[0][0],'-i',images[1][0],'-filter_complex',`[0]${t(images[0][1])}[a];[1]${t(images[1][1])}[b];[a][b]hstack`,out]);
images.forEach(i=>fs.unlinkSync(i[0]));})();
