import sys
s=open(sys.argv[1],encoding='utf-8').read()
ADD=r'''<style>
#hd,#essai,#plb,#tb,#vagueB,#phx,#tt{display:none!important}
body,#s{background:#08121a!important}
#vue::before{content:'Vue '}
#nh{position:absolute;left:0;top:0;width:896px;height:96px;display:flex;align-items:center;color:#fff;z-index:5}
#nh button,#nr button{background:none;border:0;color:inherit;font-family:inherit;cursor:pointer;padding:0}
#nh .lo{width:120px;display:flex;justify-content:center}
#nh button.on{color:#fff}
#nh .sp{flex:1;display:flex;justify-content:space-around}
#nh .sp button{font-size:29px;font-weight:700;color:#98a9b4;padding:14px 8px 12px}
#nh .sp button{border-bottom:6px solid transparent!important;outline:0!important;box-shadow:none!important;border-radius:0!important}#nh .sp button.on{color:#fff;border-bottom-color:#22d3ee!important}
#nr{position:absolute;left:770px;top:100px;width:112px;height:308px;background:#10222d;border-radius:28px;display:flex;flex-direction:column;justify-content:space-around;align-items:center;z-index:5}
#nr button{color:#fff;display:flex;flex-direction:column;align-items:center;gap:4px;font-size:20px;font-weight:600;white-space:nowrap}
#cam{position:absolute!important;left:14px!important;top:100px!important;width:746px!important;height:308px!important;border-radius:28px!important;overflow:hidden;background-size:132% auto!important;background-position:50% 74%!important}
#cam .lv,#cam .nm{display:none}
#cam .nb{right:18px!important;top:16px!important;bottom:auto!important}
#cam .fs{right:14px!important;bottom:12px!important;top:auto!important;background:none!important;font-size:34px!important;text-shadow:0 1px 6px #000}
#cam i.rd{position:absolute!important;left:22px!important;top:auto!important;right:auto!important;bottom:22px!important;width:22px!important;height:22px!important;border:0!important;padding:0!important;transform:none!important;border-radius:11px!important;background:#ff453a!important;opacity:1!important}
#cam .pts{position:absolute;left:0;right:0;bottom:26px;display:flex;justify-content:center;gap:14px}
#cam .pts u{width:15px;height:15px;border-radius:8px;background:#ffffff80}
#cam .pts u:first-child{width:38px;background:#fff}
#haut{top:420px!important;left:14px!important;width:868px!important;height:134px!important;background:#10222d!important;border-radius:32px!important}
#haut .mot{border:2px solid #2d5266!important;border-radius:30px;padding:4px 16px!important;left:16px!important;top:8px!important}
#haut .met{top:12px!important;right:24px!important}
#haut #ph{left:24px!important;top:60px!important}
#haut #ph2{left:24px!important;top:96px!important}
#haut #hsol{right:24px}
#card{top:564px!important}
#card #scene{border-radius:32px!important}
#card #bg3{border-radius:0 0 32px 32px!important}
#jours{top:1562px!important;left:14px!important;width:868px!important;background:#10222d!important;border:0!important;border-radius:32px!important;height:312px!important;overflow:hidden}
#jours>*:not(#sem){visibility:hidden}
#s{height:1886px!important}
</style>
<script>addEventListener('load',()=>setTimeout(()=>{
const S=document.getElementById('s'),q=x=>document.querySelector(x);
const I=(d,t=40)=>`<svg width="${t}" height="${t}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">${d}</svg>`;
const h=document.createElement('div');h.id='nh';h.innerHTML=`<button class="lo">${I('<circle cx="11" cy="11" r="7"/><path d="M21 21l-4.5-4.5"/>',46)}</button><div class="sp"></div>`;S.appendChild(h);
h.querySelector('.lo').onclick=()=>q('#lp').click();
const sp=h.querySelector('.sp'),tabs=q('#tabs');
const peint=()=>{sp.innerHTML='';[...tabs.children].forEach(t=>{const b=document.createElement('button');b.textContent=t.textContent;b.className=t.classList.contains('on')?'on':'';b.onclick=()=>t.click();sp.appendChild(b)})};
new MutationObserver(peint).observe(tabs,{subtree:true,childList:true,attributes:true});peint();
const r=document.createElement('div');r.id='nr';S.appendChild(r);
const hr=()=>[...document.querySelectorAll('#hr button')];
[['Réglages','<circle cx="12" cy="12" r="3"/><path d="M12 2.5l1.2 2.6 2.8-.7.8 2.8 2.8.8-.7 2.8 2.6 1.2-2.6 1.2.7 2.8-2.8.8-.8 2.8-2.8-.7L12 21.5l-1.2-2.6-2.8.7-.8-2.8-2.8-.8.7-2.8L2.5 12l2.6-1.2-.7-2.8 2.8-.8.8-2.8 2.8.7z"/>',()=>hr()[2]],
['Où surfer','<path d="M2 18c2-7 7-12 13-12 4 0 6 2.500 6 5-2-1.500-5-1.500-6 .5s0 4 3 4c-4 4-11 4-16 2.500z"/>',()=>q('#lp')],
['Carnet','<rect x="5" y="3" width="14" height="18" rx="2"/><path d="M9 8h6M9 12h6M9 16h4"/>',()=>hr()[1]],
['Thème','<circle cx="12" cy="12" r="4"/><path d="M12 2v3M12 19v3M2 12h3M19 12h3M5 5l2 2M17 17l2 2M19 5l-2 2M7 17l-2 2"/>',()=>hr()[0]]].forEach(([t,d,c])=>{const b=document.createElement('button');b.innerHTML=I(d)+t;b.onclick=()=>c()&&c().click();r.appendChild(b)});
q('#cam').insertAdjacentHTML('beforeend','<i class="rd"></i><span class="pts"><u></u><u></u><u></u></span>');
const J=q('#jours');
const sem=()=>{if(J.querySelector('#sem'))return;const R=[...J.querySelectorAll('.r>div')],V=[...J.querySelectorAll('.vj>div')],s0=J.querySelector('svg');if(R.length!==7||!s0)return;
const T=[...s0.querySelectorAll('text')].map(t=>t.textContent),H=T.filter((t,i)=>i%2===0),P=T.filter((t,i)=>i%2===1),h=H.map(t=>parseFloat(t.replace(',','.')));
const W=856/7,X=k=>6+W*(k+.5),min=Math.min(...h),max=Math.max(...h),Y=v=>170-124*v/(max||1),on=Math.max(0,R.findIndex(d=>d.classList.contains('on')));
const pts=[[0,Y(h[0])],...h.map((v,k)=>[X(k),Y(v)]),[868,Y(h[6])]],d='M'+pts[0]+pts.slice(1).map((p,i)=>{const a=pts[i],m=(a[0]+p[0])/2;return`C${m},${a[1]} ${m},${p[1]} ${p}`}).join('');
const tx=(x,y,t,z,c,w=700)=>`<text x="${x}" y="${y}" text-anchor="middle" font-size="${z}" font-weight="${w}" fill="${c}">${t}</text>`;
let o=`<svg id="sem" viewBox="0 0 868 312" width="868" height="312" style="visibility:visible;position:absolute;left:0;top:0;pointer-events:none"><defs><linearGradient id="eau" x1="0" y1="0" x2="0" y2="1"><stop stop-color="#3aa9c4" stop-opacity=".5"/><stop offset="1" stop-color="#3aa9c4" stop-opacity=".04"/></linearGradient></defs>`;
o+=`<rect x="${6+W*on}" y="0" width="${W}" height="312" rx="18" fill="#92dcfb" opacity=".11"/><path d="${d}V196H0Z" fill="url(#eau)"/><path d="${d}" fill="none" stroke="#8fdcfb" stroke-width="4.5"/>`;
for(let k=1;k<7;k++)o+=`<path d="M${6+W*k} 44V262" stroke="#ffffff55" stroke-width="2" stroke-dasharray="3 7"/>`;
o+=`<rect x="${6+W*on+2}" y="250" width="${W-4}" height="58" rx="16" fill="#92dcfb"/>`;
R.forEach((r,k)=>{const x=X(k),y=Y(h[k]),v=V[k],c=v.style.color||getComputedStyle(v).color,rot=(v.querySelector('path').getAttribute('transform')||'').match(/-?[\d.]+/)[0],vit=v.textContent.trim(),lab=[...r.childNodes].filter(n=>n.nodeType===3).map(n=>n.textContent).join('').trim(),noir=k===on?'#08141f':'#fff';
o+=`<circle cx="${x}" cy="${y}" r="${k===on?10:5}" fill="#fff"/>`+tx(x,y-15,H[k]+' m',27,'#fff',800)+tx(x,y+31,P[k],23,'#b7ccd8',500);
o+=`<path transform="translate(${x-22},221) rotate(${rot}) scale(1.15)" d="M0-13L9 12 0 6-9 12Z" fill="${c}"/>`+tx(x+14,230,vit,26,c,800)+tx(x,278,lab,25,noir,800);
[...r.querySelectorAll('i')].forEach((i,n)=>o+=`<rect x="${x-46+32*n}" y="289" width="28" height="8" rx="4" fill="${i.style.background}" ${k===on?'stroke="#08141f" stroke-width="1.2"':''}/>`)});
J.insertAdjacentHTML('beforeend',o+'</svg>')};
new MutationObserver(()=>{if(!J.querySelector('#sem'))sem()}).observe(J,{childList:true,subtree:true});sem();
const G=document.getElementById('g');
const voile=()=>{const p=[...G.querySelectorAll('rect')].find(r=>r.getAttribute('fill')==='#92dcfb'&&r.getAttribute('width')==='74');if(!p)return;
const fond=G.querySelector('rect[y="522"]');let v=G.querySelector('#voile');const x=+p.getAttribute('x')+37-34;
if(!v){v=document.createElementNS('http://www.w3.org/2000/svg','rect');v.id='voile';[['y',528],['width',68],['height',398],['rx',18],['fill','#92dcfb'],['opacity','.11']].forEach(a=>v.setAttribute(...a));fond.after(v)}
if(v.getAttribute('x')!=String(x))v.setAttribute('x',x)};
new MutationObserver(voile).observe(G,{subtree:true,childList:true,attributes:true});voile();
},300))</script>'''
assert 'innerHeight/1795' in s
s=s.replace('innerHeight/1795','innerHeight/1886')
i=s.rfind('</body>')
s=s[:i]+ADD+s[i:] if i>0 else s+ADD
open(sys.argv[2],'w',encoding='utf-8').write(s)
