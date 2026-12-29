# Le découpage suit le soleil du jour : heure par heure des premières aux dernières lueurs, la nuit en blocs de 3 h. Essai : décembre / juin.
import re
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a[:80],s.count(a)); s=s.replace(a,b)
i=s.index("const H0=0,N=24,CASES=");j=s.index(" X=h=>{const t=",i)
s=s[:i]+"""let RISE=8.7,SET=17.48,CASES=[],LC=62;
function decoupe(){const a=Math.floor(RISE-.5),b=Math.floor(SET+.5);CASES=[];const nuit=(d,f)=>{for(let h=d;h<f;h+=3)CASES.push([h,Math.min(f,h+3)]);};nuit(0,a);for(let h=a;h<=b;h++)CASES.push([h,h+1]);nuit(b+1,24);LC=868/CASES.length;}decoupe();
const H0=0,N=24,"""+s[j:].lstrip()
rep("const RISE=8.7,SET=17.48;","")
rep("night=h<RISE-.3||h>SET+.3","night=h+.5<RISE-.5||h+.5>SET+.5")
rep("const Y=h=>694-h*13.5,sw=","const Y=h=>694-h*13.5,faitSw=()=>");rep("},TD='M'+","},faitTD=()=>'M'+")
rep("function ui(){","let sw=faitSw(),TD=faitTD();\nfunction ui(){")
rep("<span>☀️ 8 h 42 – 17 h 29</span>",'<span id="sol">☀️ 8 h 42 – 17 h 29</span>')
rep('<button id="jour"','<button id="sai" style="width:100%;border:1px solid #92dcfb66;border-radius:12px;background:#14303d;color:#bfe9fb;font:600 14px inherit;font-family:inherit;padding:5px;margin:2px 0 6px">Voir en juin</button><button id="jour"')
rep("let auto=!Q.has('h');","""let auto=!Q.has('h'),juin=false;const saison=v=>{juin=v;[RISE,SET]=v?[6.3,21.87]:[8.7,17.48];decoupe();sw=faitSw();TD=faitTD();$('sol').textContent=v?'☀️ 6 h 18 – 21 h 52':'☀️ 8 h 42 – 17 h 29';$('sai').textContent=v?'Voir en décembre':'Voir en juin';sel=-1;ui();};$('sai').onclick=()=>saison(!juin);if(Q.has('juin'))setTimeout(()=>saison(true),0);""")
open('src.html','w').write(s)
