// node estampes.js <dossier app/src/main/assets> : la vue 2D de l'appli (estampe) pour chaque jour de la maquette, jour et nuit
const {chromium}=require('playwright'),path=require('path');
// [taille au bord en dixièmes de mètre, plan d'eau, ciel, personne] : les mêmes règles que PrintScene.kt sur les chiffres de la maquette
const J=[['20','on','peu','court'],['20','onfort','pluie','parapluie'],['30','onfort','pluie','parapluie'],['25','travers','nuages','court'],['20','offleger','degage','court'],['15','offleger','degage','court'],['20','on','nuages','court']];
const NUIT=['etoiles','parapluie','parapluie','etoiles','etoiles','etoiles','etoiles'];
(async()=>{const b=await chromium.launch({args:['--allow-file-access-from-files']});
 for(let j=0;j<7;j++)for(const nuit of [false,true]){const[t,w,c,k]=J[j],pluie=c==='pluie';
  const p=await b.newPage({viewport:{width:400,height:245},deviceScaleFactor:2});p.on('pageerror',e=>console.log(e.message));
  await p.addInitScript(()=>{window.App={pret(){window.fini=1},souci(m){console.log(m)}}});p.on('console',m=>console.log(m.text()));
  await p.goto('file://'+path.resolve(process.argv[2],'estampe/index.html'));
  await p.evaluate(d=>scene(d),{t,w,c:nuit?'nuit':c,couv:nuit&&pluie,pluie,k:nuit?NUIT[j]:k,bain:false,vide:false,g:100+j});
  await p.waitForFunction(()=>window.fini,null,{timeout:60000});await p.waitForTimeout(200);
  await p.screenshot({path:path.join(__dirname,`scene-2d-${j}-${nuit?'nuit':'jour'}.jpg`),type:'jpeg',quality:80});await p.close()}
 await b.close()})();
