const fs=require("fs"),{execFileSync}=require("child_process");
const uri=(f,t)=>`data:${t};base64,`+fs.readFileSync(f).toString("base64");
const xy=(lat,lon,z)=>{const n=2**z,r=lat*Math.PI/180;return[Math.floor((lon+180)/360*n),Math.floor((1-Math.log(Math.tan(r)+1/Math.cos(r))/Math.PI)/2*n)]};
const sets=[[5,20,62,-44,22],[7,42.6,49.4,-6,0.8],[7,30,44.6,-10.5,-0.8],[3,-40,76,-90,20]];const T={};
for(const[z,la0,la1,lo0,lo1]of sets){const[x0,y0]=xy(la1,lo0,z),[x1,y1]=xy(la0,lo1,z);T[z]=T[z]||[];for(let x=x0;x<=x1;x++)for(let y=y0;y<=y1;y++){const f=`tiles/${z}_${x}_${y}.jpg`;if(T[z].some(t=>t[0]==x&&t[1]==y))continue;
if(!fs.existsSync(f))execFileSync("curl",["-s","-f","-o",f,`https://data.geopf.fr/wmts?SERVICE=WMTS&REQUEST=GetTile&VERSION=1.0.0&LAYER=ORTHOIMAGERY.ORTHOPHOTOS&STYLE=normal&TILEMATRIXSET=PM&FORMAT=image/jpeg&TILEMATRIX=${z}&TILECOL=${x}&TILEROW=${y}`]);T[z].push([x,y,uri(f,"image/jpeg")])}console.log(z,T[z].length)}
// photos nettes autour de chaque secteur (secteurs.py)
const sec=JSON.parse(fs.readFileSync("secteurs.json","utf8")),vus=new Set;T[10]=[];
for(const s of sec){const[a,b,c,d]=s.photos;for(let x=a;x<=b;x++)for(let y=c;y<=d;y++){const k=x+"_"+y;if(vus.has(k))continue;vus.add(k);T[10].push([x,y,uri(`legeres/${k}.webp`,"image/webp")])}delete s.photos}
console.log(10,T[10].length);
const P="docs/refonte/assets/polices/";
const face=[["500Medium",500],["700Bold",700],["800ExtraBold",800]].map(([n,w])=>`@font-face{font-family:X;font-weight:${w};src:url(${uri(P+"Barlow_"+n+".ttf","font/ttf")})}`).join("");
let h=fs.readFileSync("proto.html","utf8").replace("/*FACE*/",face).replace("/*TILES*/",JSON.stringify(T)).replace("/*SECTEURS*/",()=>JSON.stringify(sec)).replace("/*DATA*/",()=>fs.readFileSync("modeles.json","utf8"));fs.writeFileSync("ou-surfer-maquette.html",h);console.log((h.length/1e6).toFixed(1),"Mo")
