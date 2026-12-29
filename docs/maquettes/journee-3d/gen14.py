# La nuit entière en blocs de 3 h (jour heure par heure de 9 h à 17 h), icônes de météo plus petites, lune discrète.
import re
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a[:80],s.count(a)); s=s.replace(a,b)
rep("const H0=4,N=18,X=h=>45+(h-H0)*47.35;","""const H0=0,N=24,CASES=[[0,3],[3,6],[6,9],...Array.from({length:9},(_,k)=>[9+k,10+k]),[18,21],[21,24]],LC=868/CASES.length,
 X=h=>{const t=Math.max(0,Math.min(23.999,h+.5)),k=CASES.findIndex(c=>t<c[1]),[a,b]=CASES[k];return 14+LC*(k+(t-a)/(b-a));},XC=k=>14+LC*(k+.5),caseDe=h=>CASES.findIndex(c=>h<c[1]),milieu=k=>(CASES[k][0]+CASES[k][1])/2|0;""")
def ext(nom,av,ap):
    global s
    s,n=re.subn(r"(\b"+nom+r"=\[)([^\]]*)\]",lambda m:m[1]+av+','+m[2]+','+ap+']',s,count=1); assert n==1,nom
ext('cover','5,5,5,5','5,5');ext('rain','0,0,0,0','0,0');ext('wind','5,5,6,6','6,6');ext('from','100,100,100,100','95,100');ext('gust','8,8,9,9','9,9')
ext('temp','7,7,7,6','7,6');ext('uv','0,0,0,0','0,0');ext('HO','.9,.9,.9,1','2.6,2.4');ext('PE','9,9,9,9','13,13');ext('NI','3,3,3,3','2,2')
p="'Trop petit pour bien marcher'";ext('PHR',','.join([p]*4),"'Gros, creux et puissant','Gros, creux et puissant'")
s=s.replace('i===14','i===18').replace('i!==14','i!==18')
# La marée, lissée à l'écran : la nuit resserrée ne casse pas la courbe.
i=s.index("const Ym=h=>");j=s.index("\n",i)
s=s[:i]+"""const hDe=x=>{const p=Math.max(0,Math.min(CASES.length-.001,(x-14)/LC)),k=p|0,[a,b]=CASES[k];return a+(p-k)*(b-a);};
const Yx=x=>{let t=0,w=0;for(let d=-70;d<=70;d+=5){const g=Math.exp(-d*d/1800);t+=g*niveau(hDe(x+d));w+=g;}return 820-32*t/w;},TD='M'+Array.from({length:125},(_,k)=>{const x=14+k*7;return x+','+Yx(x).toFixed(1);}).join('L');"""+s[j:]
rep("function ui(){const i=Math.max(0,Math.min(N-1,Math.round(hour)-H0));if(i===sel)return;sel=i;const x=X(H0+i);","function ui(){const cc=caseDe(Math.max(0,Math.min(N-1,Math.round(hour)))),i=milieu(cc);if(i===sel)return;sel=i;const x=XC(cc);")
rep("for(const h of[6,9,12,15,18,21])g.push(`<path d=\"M${X(h)} 606","for(const h of[3,6,9,12,15,18,21])g.push(`<path d=\"M${XC(caseDe(h))} 606")
rep("for(const k of[1,mx,N-2])if(Math.abs(k-i)>1)","for(const k of[4,mx,N-2])if(Math.abs(X(k)-x)>80)")
rep("if(!z&&(k%2||Math.abs(k-i)<2))return;const xx=X(H0+k);","const q=caseDe(k);if(k!==milieu(q)||(!z&&(q%2||Math.abs(q-cc)<2)))return;const xx=XC(q);")
rep("if(t&&h>=H0-.3){if(Math.abs(X(h)-x)>44)","if(t){if(Math.abs(X(h)-x)>44)")
s,n=re.subn(r"if\(Math\.abs\(x-46\)>40\)T\(24,812,'‹ 2:30',19,'start','#d5ecfb'\);","",s); assert n==1
rep('cx="385" cy="${Ym(11.18)}"','cx="${X(10.68)}" cy="${Yx(X(10.68))}"');rep("cy=\"${Ym(H0+i)}\"","cy=\"${Yx(x)}\"")
rep("if(Math.abs(x-385)>50)T(400,Ym(11.18)-10","if(Math.abs(x-X(10.68))>50)T(X(10.68)+13,Yx(X(10.68))-10")
i=s.index(" for(let k=0;k<N;k++){const h=H0+k,xx=X(h);g.push(`<text");j=s.index(" {const c=Math.max(50,",i)
s=s[:i]+""" CASES.forEach(([a,b],q)=>{const k=milieu(q),xx=XC(q),ic=icon(k),lune=ic==='🌙';g.push(`<text x="${xx}" y="${lune?896:898}" text-anchor="middle" font-size="${lune?17:25}" ${lune?'opacity=".5"':''}>${ic}</text>`);
  const l=Math.max(0,Math.sin(Math.PI*(k+.5-RISE)/(SET-RISE)));g.push(`<rect x="${xx-LC/2+3}" y="910" width="${LC-6}" height="14" rx="4" fill="${l>0?`rgb(${70+185*l|0},${62+138*l|0},${45+37*l|0})`:'#0c151c'}" ${k===i?'stroke="#fff" stroke-width="4"':''}/>`);});
 for(const h of[0,3,6,9,12,15,18,21])if(Math.abs(caseDe(h)-cc)>1)T(XC(caseDe(h)),950,h+' h',23,'middle','#9fb1bd');
"""+s[j:]
rep("hour=Math.max(H0,Math.min(H0+N-1,H0+((e.clientX-r.left)/r.width*868+14-45)/47.35));","hour=milieu(Math.max(0,Math.min(CASES.length-1,(e.clientX-r.left)/r.width*868/LC|0)));")
rep('T(Math.max(40,Math.min(856,x)),y-15','T(Math.max(58,Math.min(838,x)),y-15')
rep('...HO.map((h,k)=>[X(H0+k),Y(h)])','...CASES.map((c,k)=>[XC(k),Y(HO[milieu(k)])])')
rep('NOTES[NI[Math.max(0,Math.min(N-1,k))]][1]','NOTES[NI[milieu(Math.max(0,Math.min(CASES.length-1,k)))]][1]')
assert 'Ym(' not in s and '47.35' not in s
open('src.html','w').write(s)
