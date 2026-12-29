# Icônes de météo : une règle combinée. 1. périodes de même temps ; 2. un temps sans danger d'une heure rejoint son voisin (pluie, orage, tempête : jamais) ;
# 3. icône au milieu de sa période ; 4. répétée si la période est longue (plus de 6 cases) ; 5. jamais deux icônes collées, la plus grave gagne ; 6. au moins 4.
s=open('src.html').read()
i=s.index(" for(let k=1;k<g.length-1;k++)if(!['T'");j=s.index("\n return p;}",i)
s=s[:i]+""" const grave={'🌧️':3,'⛈️':4,'T':5},poids=x=>grave[x]||1,nuages={'☀️':0,'⛅':1,'☁️':2,'🌙':9};
 let p=[];g.forEach((x,k)=>{const d=p[p.length-1];if(d&&d.x===x)d.n++;else p.push({k,x,n:1});});
 for(;;){const a=p.findIndex(q=>poids(q.x)===1&&q.x!=='🌙'&&q.n===1&&CASES[q.k][1]-CASES[q.k][0]===1);if(a<0||p.length<2)break;
  const cout=b=>!b?99:b.x==='🌙'?50:poids(b.x)>1?20:Math.abs(nuages[b.x]-nuages[p[a].x])+b.n/100,b=cout(p[a-1])<=cout(p[a+1])?a-1:a+1,A=p[Math.min(a,b)],B=p[Math.max(a,b)],v=p[b],m=p[a];
  const x=v.n>m.n||poids(v.x)>1||v.x==='🌙'?v.x:nuages[v.x]>nuages[m.x]?v.x:m.x;p.splice(Math.min(a,b),2,{k:A.k,x,n:A.n+B.n});
  p=p.reduce((l,q)=>{const d=l[l.length-1];if(d&&d.x===q.x)d.n+=q.n;else l.push(q);return l;},[]);}
 const parts=p.map(q=>Math.ceil(q.n/6));while(parts.reduce((a,b)=>a+b)<4){let m=0;p.forEach((q,k)=>{if(q.n/parts[k]>p[m].n/parts[m])m=k;});if(p[m].n<=parts[m])break;parts[m]++;}
 let l=[];p.forEach((q,k)=>{for(let e=0;e<parts[k];e++)l.push([q.k+q.n*(e+.5)/parts[k]-.5,q.x]);});
 for(let a=0;a<l.length-1;)if(l[a+1][0]-l[a][0]<1.4)l.splice(poids(l[a+1][1])>poids(l[a][1])?a:a+1,1);else a++;
 while(l.length<4){let m=0;for(let a=1;a<l.length-1;a++)if(l[a+1][0]-l[a][0]>l[m+1][0]-l[m][0])m=a;const x=(l[m][0]+l[m+1][0])/2,q=p.find(q=>x+.5>=q.k&&x+.5<=q.k+q.n);if(l[m+1][0]-l[m][0]<2.8||!q)break;l.splice(m+1,0,[x,q.x]);}
 return l;}"""+s[j+len("\n return p;}"):]
i=s.index("pe=per.find(p=>p[0]===q);if(pe){");j=s.index("</text>`);}",i)+len("</text>`);}")
s=s[:i]+"rien=0;"+s[j:]
a=" const per=periodes();";assert s.count(a)==1
s=s.replace(a," for(const [q,ic] of periodes()){const xx=XC(q),lune=ic==='🌙';if(ic==='T')g.push(TEMP(xx,887,1.05));else g.push(`<text x=\"${xx}\" y=\"${lune?896:898}\" text-anchor=\"middle\" font-size=\"${lune?18:27}\" ${lune?'opacity=\".55\"':''}>${ic}</text>`);}\n ")
open('src.html','w').write(s)
