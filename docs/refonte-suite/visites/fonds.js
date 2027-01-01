// Photographie les maquettes d'origine (mode E, carte Europe) et relève les zones à éclairer.
// Usage : node fonds.js <carte.out.html> <ou-surfer-maquette.html>   ->  fonds/*.png + fonds.json
const {chromium}=require('playwright'),fs=require('fs'),path=require('path');
const [carte,europe]=process.argv.slice(2).map(f=>'file://'+path.resolve(f));
(async()=>{const b=await chromium.launch(),p=await b.newPage({viewport:{width:390,height:844},deviceScaleFactor:2}),Z={};
const boite=async(sel)=>p.evaluate(s=>{const r=[...document.querySelectorAll(s)].map(e=>e.getBoundingClientRect());const x=Math.min(...r.map(a=>a.left)),y=Math.min(...r.map(a=>a.top));return[x,y,Math.max(...r.map(a=>a.right))-x,Math.max(...r.map(a=>a.bottom))-y].map(Math.round)},sel);
const vue=async(n,zones)=>{for(const[k,s]of Object.entries(zones))Z[k]=await boite(s);await p.screenshot({path:`fonds/${n}.png`})};
const ote=css=>p.addStyleTag({content:css});
await p.goto(carte);await p.waitForTimeout(2500);await p.click('#plein');await p.waitForTimeout(2500);
await ote('#plein{visibility:hidden}');
await vue('spot',{liste:'#se',secteur:'header nav'});
await p.click('#se-l .c >> nth=1');await p.waitForTimeout(1200);
await ote('#fiche>:last-child:not(button){visibility:hidden}');
await vue('fiche',{favori:'#bfav'});
await p.goto(europe);await p.waitForTimeout(3000);
await vue('europe',{temps:'#days',reglages:'#head'});
await p.locator('#zoom button',{hasText:'x2'}).click();await p.waitForTimeout(3000);
await ote('#ref{visibility:hidden}');
await vue('france',{meilleur:'#worth'});
fs.writeFileSync('fonds.json',JSON.stringify(Z));console.log(Z);await b.close()})();
