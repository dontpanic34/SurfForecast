import sys
s=open(sys.argv[1],encoding='utf-8').read()
ADD=r'''<style>
#hd,#essai,#plb,#tb,#vagueB,#phx,#tt{display:none!important}
#s{background:#0b1a26!important}
#vue::before{content:'Vue '}
#nh{position:absolute;left:0;top:0;width:896px;height:96px;display:flex;align-items:center;color:#fff;z-index:5}
#nh button,#nr button{background:none;border:0;color:inherit;font-family:inherit;cursor:pointer;padding:0}
#nh .lo{width:120px;display:flex;justify-content:center}
#nh button.on{color:#fff}
#nh .sp{flex:1;display:flex;justify-content:space-around}
#nh .sp button{font-size:29px;font-weight:700;color:#98a9b4;padding:14px 8px 12px}
#nh .sp button{border-bottom:6px solid transparent!important;outline:0!important;box-shadow:none!important;border-radius:0!important}#nh .sp button.on{color:#fff;border-bottom-color:#22d3ee!important}
#nr{position:absolute;left:768px;top:100px;width:124px;height:308px;display:flex;flex-direction:column;justify-content:space-around;align-items:center;z-index:5}
#nr button{color:#fff;display:flex;flex-direction:column;align-items:center;gap:4px;font-size:20px;font-weight:600;white-space:nowrap}
#cam{position:absolute!important;left:14px!important;top:100px!important;width:746px!important;height:308px!important;border-radius:28px!important;overflow:hidden;background-size:132% auto!important;background-position:50% 74%!important}
#cam .lv,#cam .nm{display:none}
#cam .nb{right:18px!important;top:16px!important;bottom:auto!important}
#cam .fs{right:14px!important;bottom:12px!important;top:auto!important;background:none!important;font-size:34px!important;text-shadow:0 1px 6px #000}
#cam i.rd{position:absolute!important;left:22px!important;top:auto!important;right:auto!important;bottom:22px!important;width:22px!important;height:22px!important;border:0!important;padding:0!important;transform:none!important;border-radius:11px!important;background:#ff453a!important;opacity:1!important}
#cam .pts{position:absolute;left:0;right:0;bottom:26px;display:flex;justify-content:center;gap:14px}
#cam .pts u{width:15px;height:15px;border-radius:8px;background:#ffffff80}
#cam .pts u:first-child{width:38px;background:#fff}
#haut{top:418px!important;left:0!important;width:896px!important;height:134px!important;background:none!important;border-radius:0!important}
#haut .mot{border:2px solid #2d5266!important;border-radius:30px;padding:6px 18px!important;left:16px!important;top:4px!important}
#haut .met{top:12px!important;right:24px!important}
#haut #ph{left:30px!important;top:58px!important}
#haut #ph2{left:30px!important;top:96px!important}
#haut #hsol{right:24px}
#card{top:560px!important;left:0!important;transform:scale(1.0323);transform-origin:0 0}
#card #scene{border-radius:0!important}
#card #bg3{border-radius:0!important}
#jours{top:1608px!important;left:14px!important;background:none!important;border-radius:0!important;border-top:2px solid #ffffff22!important;height:180px!important}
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
},300))</script>'''
i=s.rfind('</body>')
s=s[:i]+ADD+s[i:] if i>0 else s+ADD
open(sys.argv[2],'w',encoding='utf-8').write(s)
