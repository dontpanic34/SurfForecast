# La scène 3D en haut (l'heure choisie), le tableau de la journée dessous, un seul curseur.
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a,s.count(a)); s=s.replace(a,b)
rep('width:868px;height:1016px;border-radius','width:868px;height:1016px;border-radius'); rep('<svg id="g" width="868" height="1016" viewBox="14 0 868 1016"','<svg id="g" width="868" height="1016" viewBox="14 0 868 1016"')
rep('height:506px}#mer{left:0;top:0;width:868px;height:912px}','height:386px}#mer{left:0;top:0;width:868px;height:660px}')
rep('#rain{left:0;top:0;width:868px;height:912px;','#rain{left:0;top:0;width:868px;height:660px;')
rep('cv.height=253*q|0','cv.height=193*q|0')
i=s.index('<svg id="w"'); j=s.index('</svg>',i)+6; s=s[:i]+s[j:]
rep('#vent{left:0;right:0;top:120px;','#vent{left:0;right:0;top:112px;')
rep(".style.top='322px'",".style.top='222px'")
rep("const S=500; // l'horizon","const S=375; // l'horizon")
rep("const HC=912,FY=1.7/Math.tan(52*Math.PI/360),eye=[10,7.5,-47]","const HC=660,FY=1700/330,eye=[10,7.5,-54]")
rep("2/868,2/912","2/868,2/HC"); rep("1-2*424/912","1-2*326/HC"); s=s.replace("h=912*k|0","h=HC*k|0")
i=s.index(" $('w').innerHTML=wind.map("); j=s.index(' const g=[];',i); s=s[:i]+s[j:]
# la courbe de houle quitte la scène
i=s.index("const Y=h=>"); j=s.index("\n",i)
s=s[:i]+"const Y=h=>694-h*13.5,sw=[[14,Y(HO[0])],...HO.map((h,k)=>[X(H0+k),Y(h)]),[882,Y(HO[N-1])]];"+s[j:]
i=s.index(" const g=[];"); j=s.index(" const seg=[];",i)
s=s[:i]+""" const g=[];
 g.push(`<defs><pattern id="ha" width="8" height="8" patternUnits="userSpaceOnUse" patternTransform="rotate(45)"><rect width="8" height="8" fill="#141a30"/><rect width="2" height="8" fill="#4a4f78"/></pattern><pattern id="pe" x="14" y="786" width="868" height="126" patternUnits="userSpaceOnUse"><image href="__MER__" width="868" height="245" preserveAspectRatio="none"/></pattern><pattern id="ps" x="14" y="800" width="868" height="112" patternUnits="userSpaceOnUse"><image href="__SABLE__" width="868" height="112" preserveAspectRatio="none"/></pattern><linearGradient id="gh" x1="0" x2="0" y1="0" y2="1"><stop offset="0" stop-color="#2a8c97" stop-opacity=".75"/><stop offset="1" stop-color="#0d3a47" stop-opacity=".55"/></linearGradient></defs>`);
 g.push('<rect x="14" y="602" width="868" height="414" fill="#0e1d26"/><rect x="14" y="600" width="868" height="3" fill="#ffffff22"/><rect x="14" y="772" width="868" height="94" fill="url(#pe)"/>');
 g.push(`<path d="${TD}V866H14Z" fill="url(#ps)"/><path d="${TD}" fill="none" stroke="#fff" stroke-width="4"/>`);
 const mk=k=>[1,HO.indexOf(Math.max(...HO)),N-2].includes(k);
 g.push(`<path d="${sw.map((p,k)=>{if(!k)return'M'+p;const a=sw[k-1],m=(a[0]+p[0])/2;return`C${m},${a[1]} ${m},${p[1]} ${p}`;}).join('')}V700H14Z" fill="url(#gh)"/>`);
"""+s[j:]
i=s.index(" T(20,Y(1)+30") if " T(20,Y(1)+30" in s else s.index("T(20,Y(1)+30"); j=s.index("T(62,836,'2:30')",i)
s=s[:i]+"""
 // La meilleure plage de la journée, d'après les notes.
 {const m=Math.max(...NI.map((n,k)=>n>=4&&n<=6?n:0));if(m){let a=NI.indexOf(m),b=a;while(NI[a-1]>=4)a--;while(NI[b+1]>=4)b++;T(448,588,'Meilleur moment : '+(H0+a)+' h à '+(H0+b+1)+' h',25,'middle','#fff');}}
 {const mx=HO.indexOf(Math.max(...HO));for(const k of[1,mx,N-2])if(Math.abs(k-i)>1)T(X(H0+k),Y(HO[k])-11,vg(HO[k])+' m',21);}
 wind.forEach((v,k)=>{const c=wcol(k),z=k===i,xx=X(H0+k);g.push(`<path transform="translate(${xx},724) rotate(${dir[k]}) scale(${z?1.45:1.05})" d="M0-13L9 12 0 6-9 12Z" fill="${c}"/>`);T(xx,760,v,z?27:21,'middle',z?'#fff':c);});
 """+s[j:]
# curseur unique
i=s.index(" const y=sw.reduce("); j=s.index(" g.push(`<circle cx=\"372\"",i)
s=s[:i]+""" const y=Y(HO[i]);
 g.push(`<path d="M${x} ${y}V702M${x} 768V872" stroke="#fff" stroke-width="3"/><circle cx="${x}" cy="${y}" r="10" fill="#fff" stroke="#111" stroke-width="4"/>`);T(Math.max(40,Math.min(856,x)),y-15,vg(HO[i])+' m',26);
"""+s[j:]
rep('<rect x="14" y="912" width="868" height="104" fill="#13242e"/>','<rect x="14" y="866" width="868" height="150" fill="#13242e"/>');rep('y="914" width="48" height="96" rx="12"','y="868" width="48" height="66" rx="12"');rep('y="948" text-anchor="middle" font-size="31"','y="900" text-anchor="middle" font-size="31"');rep('y="956" width="42" height="26" rx="5"','y="910" width="42" height="14" rx="4"')
i=s.index(" T(244,1006,'8 h 42'"); j=s.index("\n",i)
s=s[:i]+""" for(const h of[6,12,15,21])if(Math.abs(h-H0-i)>1)T(X(h),950,h+' h',21,'middle','#9fb1bd');
 if(Math.abs(x-X(RISE))>85)T(X(RISE),950,'☀︎ 8 h 42',21,'middle','#ffc957');if(Math.abs(x-X(SET))>85)T(X(SET),950,'17 h 29 ☾',21,'middle','#ff8f5a');
 {const c=Math.max(50,Math.min(846,x));g.push(`<rect x="${c-37}" y="928" width="74" height="32" rx="12" fill="#92dcfb"/><text x="${c}" y="952" text-anchor="middle" font-size="24" font-weight="700" fill="#08141f">${H0+i} h</text>`);}"""+s[j:]
# marée compacte
rep("const tide=[[14,850],[62,858],[262,810],[545,866],[836,814],[882,818]]","const tide=[[14,824],[62,828],[262,800],[545,832],[836,802],[882,804]]")
rep("T(62,836,'2:30');T(262,788,'9:05');T(545,844,'15:04');T(836,792,'21:37');T(864,760,'🌡️ 12°',23,'end');","T(62,806,'2:30',20);T(318,794,'9:05',20);T(545,810,'15:04',20);T(780,794,'21:37',20);T(690,800,'🌡️ 12°',20);")
rep('M300 838Q400 872 520 892','M296 832Q400 850 520 860'); rep('font-size="22" font-weight="700" fill="#fff" stroke="#3a2c18"','font-size="20" font-weight="700" fill="#fff" stroke="#3a2c18"')
rep("[[62,858,0],[262,810,1],[545,866,0],[836,814,1]]","[[62,828,0],[262,800,1],[545,832,0],[836,802,1]]"); rep("scale(1,${up?1:-1})","scale(.85,${up?.85:-.85})")
rep('cx="372" cy="830" r="9"','cx="385" cy="815" r="8"'); rep("T(372,812,'Now',20","T(400,802,'Now',19")
# tout le tableau descend de 56 : la carte garde sa hauteur, la scène gagne la place
rep("$('g').innerHTML=g.join('');","$('g').innerHTML='<g transform=\"translate(0,56)\">'+g.join('')+'</g>';")
rep("pose(225,78),pose(645,98)","pose(170,78),pose(712,98)"); rep("if(e<330||e>560)continue;","if(e<300||e>580)continue;"); rep("if(f<120||f>760)continue;","if(f<270||f>610)continue;")
open('src.html','w').write(s)
s=open('src.html').read()
assert s.count('[.13,.17,.25],[1,1,1]')==1
open('src.html','w').write(s.replace('[.13,.17,.25],[1,1,1]','[.30,.38,.52],[1,1,1]'))
