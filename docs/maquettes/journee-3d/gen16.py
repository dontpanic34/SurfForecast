# La météo : une icône là où le temps change (nuit, soleil, variable, couvert, pluie), au moins 4 dans la journée. Essai : beau temps.
s=open('src.html').read()
def rep(a,b):
    global s
    assert s.count(a)==1,(a[:80],s.count(a)); s=s.replace(a,b)
rep("function ui(){const cc=","""const orage=Array(N).fill(0);
// Tempête : nuage noir, éclair et vent.
const TEMP=(x,y,k)=>`<g transform="translate(${x},${y}) scale(${k})"><path d="M-10 5a6.500 6.500 0 0 1 .5-13A9 9 0 0 1 7.500-9.500 7.300 7.300 0 0 1 10 5Z" fill="#020304" stroke="#dfe7ec" stroke-width="1.700"/><path d="M1.500-5L-4 4H0L-2.500 12 5.500 1.500H1.500L4-5Z" fill="#ff5a55" stroke="#020304" stroke-width=".8"/><path d="M-16 9H-7M-13 12.500H-6M7 9H15" stroke="#dfe7ec" stroke-width="1.700" stroke-linecap="round"/></g>`;
const genre=i=>{const c=cover[i],h=i+.5,nuit=h<RISE-.5||h>SET+.5;return gust[i]>=90?'T':orage[i]?'⛈️':rain[i]>.1?'🌧️':nuit?(c<50?'🌙':'☁️'):c<30?'☀️':c<70?'⛅':'☁️'};
// Les périodes de même temps. Une seule heure de nuages au milieu d'autre chose ne compte pas ; une heure de pluie, si.
function periodes(){const g=CASES.map((c,k)=>{const l=[];for(let h=c[0];h<c[1];h++)l.push(genre(h));return ['T','⛈️','🌧️'].find(x=>l.includes(x))||genre(milieu(k));});
 for(let k=1;k<g.length-1;k++)if(!['T','⛈️','🌧️'].includes(g[k])&&CASES[k][1]-CASES[k][0]===1&&g[k]!==g[k-1]&&g[k-1]===g[k+1])g[k]=g[k-1];
 const p=[];g.forEach((x,k)=>{if(!k||x!==g[k-1])p.push([k,x,1]);else p[p.length-1][2]++;});
 while(p.length<4){const l=p.reduce((a,b)=>b[2]>a[2]?b:a),m=l[2]>>1;if(!m)break;p.splice(p.indexOf(l)+1,0,[l[0]+l[2]-m,l[1],m]);l[2]-=m;}
 return p;}
function ui(){const cc=""")
i=s.index("ic=icon(k),lune=");j=s.index("</text>`);",i)+len("</text>`);")
s=s[:i]+"pe=per.find(p=>p[0]===q);if(pe){const lune=pe[1]==='🌙';if(pe[1]==='T')g.push(TEMP(xx,887,1.05));else g.push(`<text x=\"${xx}\" y=\"${lune?896:898}\" text-anchor=\"middle\" font-size=\"${lune?18:27}\" ${lune?'opacity=\".55\"':''}>${pe[1]}</text>`);}"+s[j:]
rep(" CASES.forEach(([a,b],q)=>"," const per=periodes();CASES.forEach(([a,b],q)=>")
rep('<rect x="${x-24}" y="868" width="48" height="66" rx="12" fill="#7cc3ec" opacity=".22"/>','')
import re
m=re.search(r'<button id="sai" style="width:100%;([^"]*)">Voir en juin</button>',s);assert m
rep(m[0],f'<div class="ch" style="display:flex;gap:8px"><button id="sai" style="flex:1;{m[1]}">Voir en juin</button><button id="beau" style="flex:1;{m[1]}">Voir par beau temps</button></div>')
rep("if(Q.has('juin'))","""{const cle={cover,rain,wind,gust,NI,PHR,orage},base={};for(const k in cle)base[k]=[...cle[k]];
 const jours=[['Voir par beau temps'],['Voir la tempête',i=>{cover[i]=[4,8,6,10][i%4];rain[i]=0;}],['Voir la journée normale',i=>{const c=i<8?20:i<10?15:i<12?50:95;cover[i]=c;rain[i]=i<13?0:i<15?.35:i<20?1:.3;orage[i]=i===15?1:0;if(i>14){wind[i]=[48,68,82,78,60,44,40,38,36][i-15];gust[i]=[74,98,121,112,92,70,62,58,55][i-15];NI[i]=0;PHR[i]=gust[i]>=90?'Tempête, reste chez toi !':i===15?'Orage, sors de l\\'eau':'Onshore fort, ça ferme';}}]];let j=0;
 const jour=n=>{j=n%3;for(const k in cle)for(let i=0;i<N;i++)cle[k][i]=base[k][i];if(j)for(let i=0;i<N;i++)jours[j][1](i);$('beau').textContent=jours[j][0];sel=-1;ui();};$('beau').onclick=()=>jour(j+1);if(Q.has('beau'))setTimeout(()=>jour(+Q.get('beau')||1),0);}if(Q.has('juin'))""")
rep("$('mT').textContent=icon(i)+' '+temp[i]+'°'","$('mT').innerHTML=(gust[i]>=90?'<svg width=\"34\" height=\"30\" viewBox=\"-17 -15 34 30\" style=\"vertical-align:-6px\">'+TEMP(0,0,1)+'</svg>':orage[i]?'⛈️':icon(i))+' '+temp[i]+'°'")
rep("</style>","#essai.plie .ch{display:none!important}\n</style>")
open('src.html','w').write(s)
