# Disposition « cartes » (capture du propriétaire) et trois vues : Vue du ciel, Dune, Bord (plus de vue Vague).
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a[:80],s.count(a)); s=s.replace(a,b)
# --- Les vues ---
i=s.index("const VUES=[");j=s.index("\n",i)
s=s[:i]+"const VUES=[['Vue du ciel',()=>[120,190,-430,.16,120,2.3]],['Dune',()=>[10,25,-90,.06,220,3]],['Bord',()=>[10,3.4,-34,.07,265,3.3]]];"+s[j:]
# --- La scène : la toile de 698 garde ses mesures, on coupe 188 de ciel ---
rep('<canvas id="sky"></canvas>','<div id="scene"><div id="sea"><canvas id="sky"></canvas>')
rep('<canvas id="mer"></canvas><canvas id="rain"></canvas>','')
rep('<canvas id="sky"></canvas>','<canvas id="sky"></canvas><canvas id="mer"></canvas><canvas id="rain"></canvas></div></div><div id="hp"><b></b><span></span></div><div id="bg3"></div>')
a='<div id="lieu"><b><i id="lg">‹ </i><span id="ln"></span><i id="ld"> ›</i></b><u></u><s></s></div>'
rep(a,'');rep('<canvas id="rain"></canvas></div></div>','<canvas id="rain"></canvas>'+a+'</div></div>')
# La météo, Motivation et la phrase : leur propre carte, au-dessus de la 3D.
i=s.index('<div id="haut">');j=s.index('<div id="gv">',i);haut=s[i:j];s=s[:i]+s[j:]
rep('<div id="card">',haut+'<div id="cam"><b class="lv">● LIVE</b><b class="fs">⛶</b><b class="nm">Montalivet</b><b class="nb">1/3 ›</b></div><div id="card">')
rep('<img src="__HAUT__" style="left:0;top:0;width:896px">','<img src="__HAUT__" style="left:0;top:0;width:896px;clip-path:inset(0 0 calc(100% - 90px) 0)">')
rep('bottom=innerHeight-576*k+\'px\'','bottom=innerHeight-346*k+\'px\'')
rep('</style></head>','''#s{background:#0a151c}#cam{left:14px;top:96px;width:868px;height:256px;border-radius:32px;background:url(__HAUT__) -14px -168px/896px}#cam b{position:absolute;font-size:22px;background:#08141fc0;border-radius:18px;padding:6px 16px;color:#fff}#cam .lv{left:22px;top:18px;background:#e2453e}#cam .fs{right:22px;top:18px}#cam .nm{left:22px;bottom:16px}#cam .nb{right:22px;bottom:16px;color:#8fdcfb}
#haut{left:14px!important;top:362px!important;width:868px!important;height:130px!important;background:#10222d;border-radius:32px;--n:255,154,31}#haut>*{text-shadow:none!important}#haut .mot{position:absolute;left:24px;top:10px;background:none;border:0;padding:0}#haut .met{position:absolute;right:20px;top:12px}
#haut #ph{position:absolute;left:24px;top:54px;font-size:29px;line-height:34px}#haut #ph::before{display:inline-block}#haut #ph2{position:absolute;left:24px;top:91px;font-size:23px;line-height:28px;color:#b9c8d2}#haut #vent{display:none}
#card{top:500px!important;height:1012px!important;border-radius:0!important;background:none}
#card #scene{left:0;top:0;width:868px;height:510px;overflow:hidden;border-radius:32px}#sea{position:absolute;left:0;top:-188px;width:868px;height:698px}#sea>*{position:absolute}#sea #lieu{position:absolute}
#card #g{height:1012px;pointer-events:none}#card #vue{top:20px!important;right:20px!important}
#card #hp{left:20px;top:20px;z-index:3}#hp b{display:inline-block;background:#08141fbb;border-radius:26px;padding:9px 20px;font-size:25px}#hp span{display:block;margin:8px 0 0 4px;font-size:22px;font-weight:700;text-shadow:0 1px 4px #000,0 0 3px #000}
#card #bas{display:none!important}#card #bg3{left:0;top:340px;width:868px;height:170px;z-index:1;border-radius:0 0 32px 32px;background:linear-gradient(#0000,#06101880 50%,#061018d0);pointer-events:none}
#card #dos{top:340px!important;height:170px!important;padding:0!important;background:none!important;align-items:flex-start!important;justify-content:flex-start!important}
#card #dos>div[class^=g]{flex:1;width:33.3%;height:170px;text-align:center!important;min-width:0;position:relative}#card #dos .gh{order:1}#card #dos .gp{order:2;border-left:1.5px solid #ffffff26;border-right:1.5px solid #ffffff26}
#card #dos .gw{order:3;position:static!important;transform:none;display:flex!important;flex-wrap:wrap;justify-content:center;align-content:flex-start;align-items:center;gap:0 8px!important;padding-top:34px}
#card #dos .gw::before{content:'VENT';position:absolute;top:8px;right:0;width:33.3%;font-size:21px;letter-spacing:1px;color:#c3d0d8;font-weight:700}
#card #dos .gw>div{order:-1;width:100%;justify-content:center}#card #dos .gw b{font-size:62px!important;line-height:66px!important}#card #dos .gw svg{width:40px;height:52px}#card #dos .gw p{font-size:23px!important;line-height:30px!important;margin:0}
#card #dos span{font-size:21px;letter-spacing:1px;color:#c3d0d8;text-transform:uppercase}#card #dos .gh>span,#card #dos .gh .se,#card #dos .gh b{margin-left:0!important;width:100%;text-align:center}#card #dos .gp>span:first-child,#card #dos .gh>span{display:block;padding-top:8px}
#card #dos .gp>span:last-child{font-size:22px;text-transform:none;letter-spacing:0;line-height:28px}#card #dos b{font-size:62px!important;line-height:66px!important}#card #dos .gh .fh{left:34px!important;top:56px!important;width:34px;height:34px}
#card #dos .gp .se{font-size:23px;line-height:28px}#card #det{bottom:auto;top:-130px}
#card #pas{left:22px!important;top:754px!important;transform:none!important}
#jours{left:14px!important;top:1520px!important;width:868px!important;height:178px!important;display:block!important;background:#10222d!important;border-radius:32px!important;padding:0!important}#jours .r{display:flex;padding:0 6px}#jours .r>div{flex:1;border-radius:20px;text-align:center;font-size:22px;line-height:28px;font-weight:700;padding:6px 0 8px;white-space:nowrap}#jours .r span{display:flex;gap:4px;margin:6px 14px 0}#jours .r i{flex:1;height:9px;border-radius:5px}#jours .on{background:#92dcfb;color:#08141f}#jours .on i{outline:1.5px solid #08141f}#jours svg{display:block}
</style></head>''')
# --- Les jours, avec la courbe de la semaine ---
i=s.index("const jours=()=>{");j=s.index("\n",i)
s=s[:i]+r"""const PJ=[13,12,15,16,14,9,11],jours=()=>{const H=JOURS.map(q=>+q[1].replace(',','.')),x=k=>6+856*(k+.5)/7,y=h=>64-h*8;
 let v=`<svg width="868" height="92" viewBox="0 0 868 92"><polyline points="${H.map((h,k)=>x(k)+','+y(h)).join(' ')}" fill="none" stroke="#38bdf8" stroke-width="3.5"/>`;
 H.forEach((h,k)=>{v+=`<circle cx="${x(k)}" cy="${y(h)}" r="${k?4:8}" fill="${k?'#38bdf8':'#9be0ff'}" stroke="#08141f" stroke-width="2"/><text x="${x(k)}" y="${y(h)-12}" text-anchor="middle" font-size="21" font-weight="700" fill="#fff">${JOURS[k][1]} m</text><text x="${x(k)}" y="${y(h)+25}" text-anchor="middle" font-size="17" fill="#8ea3b0">${PJ[k]} s</text>`;});
 const h=v+'</svg><div class="r">'+JOURS.map(([j,m,t],k)=>`<div class="${k?'':'on'}">${j}<span>${(t||tiers()).map(n=>`<i style="background:rgb(${NOTES[n][1]})"></i>`).join('')}</span></div>`).join('')+'</div>';if($('jours').dataset.h!==h){$('jours').dataset.h=h;$('jours').innerHTML=h;}};"""+s[j:]
# --- Le tableau : marée, vent, houle, temps et heures ---
i=s.index("function pastille(i){");j=s.index("let modJ=0;",i)
s=s[:i]+"function pastille(i){$('pas').firstChild.style.background=accord(ECART[i])[0];}\n"+s[j:]
i=s.index(" const g=[];",s.index("function ui(){"));j=s.index("tint();}",i)+len("tint();}")
s=s[:i]+r""" const g=[];const T=(x,y,t,s=21,a='middle',c='#fff',w=600)=>g.push(`<text x="${x}" y="${y}" text-anchor="${a}" fill="${c}" font-size="${s}" font-weight="${w}">${t}</text>`);
 const mx=HO.indexOf(Math.max(...HO)),top=Math.max(4.5,HO[mx]),YS=h=>884-h/top*84,YT=x=>592+(Yx(x)-788)*1.5,sep=y=>g.push(`<path d="M36 ${y}H860" stroke="#ffffff1c" stroke-width="1.5"/>`);
 g.push('<rect x="14" y="522" width="868" height="490" rx="32" fill="#10222d"/>');
 const up=(MAR.find(q=>q[0]>H0+i)||[0,0])[1];
 g.push('<rect x="34" y="534" width="132" height="34" rx="17" fill="#163a4d"/>');T(100,559,'Coef. 78',21,'middle','#8fdcfb',700);T(184,559,'MARÉE',20,'start','#8ea3b0',700);T(286,559,(up?'↗ Montante':'↘ Descendante'),22,'start','#dbe7ee');T(860,559,$('sol').textContent,22,'end','#dbe7ee');
 const P=Array.from({length:125},(_,k)=>{const q=14+k*7;return Math.max(34,Math.min(860,q))+','+YT(q).toFixed(1);}).join('L');
 g.push(`<path d="M${P}V668H34Z" fill="#38bdf8" fill-opacity=".14"/><path d="M${P}" fill="none" stroke="#38bdf8" stroke-width="4"/>`);
 for(const[h,u,t]of MAR)if(t)T(Math.max(62,Math.min(832,X(h))),u?YT(X(h))-10:YT(X(h))+25,t,19,'middle',u?'#fff':'#9fb1bd',700);
 for(const h of[3,6,9,12,15,18,21])g.push(`<path d="M${XC(caseDe(h))} 682V946" stroke="#fff" stroke-opacity=".06" stroke-width="2"/>`);
 sep(674);
 wind.forEach((v,k)=>{const c=wcol(k),z=k===i,q=caseDe(k);if(k!==milieu(q)||(!z&&(q%2||Math.abs(q-cc)<2)))return;const xx=Math.max(44,Math.min(852,XC(q)));if(z)g.push(`<rect x="${xx-32}" y="680" width="64" height="66" rx="16" fill="#1d3947" stroke="#8fdcfb" stroke-width="2"/>`);
  g.push(`<path transform="translate(${xx},700) rotate(${dir[k]}) scale(1.25)" d="M0-13L9 12 0 6-9 12Z" fill="${c}"/>`);T(xx,739,uv2(v),z?27:23,'middle',z?'#fff':'#dbe7ee',700);});
 sep(752);
 T(860,779,'HOULE',20,'end','#8ea3b0',700);
 const pts=sw.map((p,k)=>[p[0],YS(HO[k?(k<=CASES.length?milieu(k-1):N-1):0])]);
 const d=pts.map((p,k)=>{if(!k)return'M'+p;const a=pts[k-1],m=(a[0]+p[0])/2;return`C${m},${a[1]} ${m},${p[1]} ${p}`;}).join('');
 g.push(`<path d="${d}V888H14Z" fill="#2a8c97" fill-opacity=".28"/>`);
 const cn=k=>`rgb(${NOTES[NI[milieu(Math.max(0,Math.min(CASES.length-1,k)))]][1]})`;
 for(let k=0;k<pts.length-1;k++){const[a,b]=pts[k],[c,e]=pts[k+1],m=(a+c)/2;g.push(`<linearGradient id="q${k}" gradientUnits="userSpaceOnUse" x1="${a}" x2="${c}" y1="0" y2="0"><stop stop-color="${cn(k-1)}"/><stop offset="1" stop-color="${cn(k)}"/></linearGradient><path d="M${a},${b}C${m},${b} ${m},${e} ${c},${e}" fill="none" stroke="url(#q${k})" stroke-width="6" stroke-linecap="round"/>`);}
 for(const k of[4,mx,N-2])if(Math.abs(X(k)-x)>80)T(Math.max(48,Math.min(848,X(k))),YS(HO[k])-12,vg(HO[k])+' m',20);
 const xs=Math.max(58,Math.min(838,x));
 g.push(`<path d="M${x} ${YS(HO[i])}V888M${x} 572V${YT(x)}" stroke="#fff" stroke-width="2.500" stroke-dasharray="6 5"/><circle cx="${x}" cy="${YS(HO[i])}" r="10" fill="#fff" stroke="#0b1820" stroke-width="4"/><circle cx="${x}" cy="${YT(x)}" r="9" fill="#fff" stroke="#0b1820" stroke-width="4"/>`);T(xs,YS(HO[i])-17,vg(HO[i])+' m',26,'middle','#fff',800);
 g.push(`<circle cx="${X(10.68)}" cy="${YT(X(10.68))}" r="8" fill="#2ecc71" stroke="#fff" stroke-width="3"/>`);
 for(const[q,ic]of periodes()){const xx=XC(q),lune=ic==='🌙';if(ic==='T')g.push(TEMP(xx,911,1));else T(xx,lune?918:922,ic,lune?17:26);}
 CASES.forEach(([a,b],q)=>{const k=milieu(q),xx=XC(q),l=Math.max(0,Math.sin(Math.PI*(k+.5-RISE)/(SET-RISE)));g.push(`<rect x="${xx-LC/2+3}" y="938" width="${LC-6}" height="14" rx="4" fill="${l>0?`rgb(${70+185*l|0},${62+138*l|0},${45+37*l|0})`:'#1a2d38'}" ${k===i?'stroke="#fff" stroke-width="4"':''}/>`);});
 for(const h of[0,3,6,9,12,15,18,21])if(Math.abs(caseDe(h)-cc)>1)T(XC(caseDe(h)),989,h+' h',22,'middle','#9fb1bd');
 {const c=Math.max(58,Math.min(838,x));g.push(`<rect x="${c-37}" y="966" width="74" height="33" rx="14" fill="#92dcfb"/>`);T(c,990,(H0+i)+' h',23,'middle','#08141f',800);}
 {const m=Math.max(...NI.map(n=>n>=4&&n<=6?n:0));let t='';if(m){let a=NI.indexOf(m),b=a;while(NI[a-1]>=4)a--;while(NI[b+1]>=4)b++;t='Meilleur : '+(H0+a)+' h à '+(H0+b+1)+' h';}$('hp').lastChild.textContent=t;$('hp').firstChild.textContent=(H0+i)+':00';}
 pastille(i);$('g').innerHTML=g.join('');tint();}"""+s[j:]
open('src.html','w').write(s)
