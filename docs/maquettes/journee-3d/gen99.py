s=open('repere.html').read()
a='const casse=(H,T)=>.6157*Math.pow(T*H*H,.4);';assert s.count(a)==1
s=s.replace(a,'const casse=(H,T)=>1.6*Math.pow(T*H*H/(14*1.69),.4);')
bar='''<div id="sc" style="position:fixed;left:0;right:0;bottom:0;z-index:999;background:#08141ff2;padding:6px;display:grid;grid-template-columns:repeat(5,1fr);gap:5px;font:700 12px sans-serif"></div>
<script>(()=>{const L=[[.4,8],[.6,10],[.8,9],[1,11],[1.3,14],[1.6,12],[2,13],[2.5,14],[3.5,15],[5,17]],b=document.getElementById('sc'),f=x=>String(x).replace('.',',');
L.forEach(([h,p])=>{const e=document.createElement('button');e.innerHTML=f(h)+' m '+p+' s<br><small>bord '+(1.6*Math.pow(p*h*h/23.66,.4)).toFixed(1).replace('.',',')+' m</small>';
e.style.cssText='border:0;border-radius:12px;padding:6px 0;background:#1b3340;color:#fff;font:inherit';
e.onclick=ev=>{ev.stopPropagation();const i=document.getElementById('iH'),j=document.getElementById('iT');i.min=0;i.max=8;j.min=4;j.max=22;i.step=.1;i.value=h;j.value=p;i.oninput();for(const c of b.children)c.style.background='#1b3340';e.style.background='#2b7fb0';};
e.addEventListener('pointerdown',ev=>ev.stopPropagation());b.appendChild(e);});document.body.style.paddingBottom='110px';})();</script></body>'''
i=s.rindex('</body>');s=s[:i]+bar+s[i+7:]
open('maquette_tailles.html','w').write(s)
