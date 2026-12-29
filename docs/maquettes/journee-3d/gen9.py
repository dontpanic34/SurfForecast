# Houle, vent, période : une seule rangée posée sur l'horizon.
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a,s.count(a)); s=s.replace(a,b)
rep('</b></div><div class="gp"><span>Période','</b></div><div class="gw" id="gw"></div><div class="gp"><span>Période')
rep('.s1 #dos,.s1 #gv,','.s1 #dos,')
rep('#dos .gp{text-align:right}','#dos .gp{text-align:right}#dos .gw{text-align:center;position:absolute;left:478px;transform:translateX(-50%)}')
rep('#dos b{display:block;font-size:138px;line-height:134px;','#dos b{display:block;font-size:112px;line-height:112px;'); rep('#dos b small{font-size:58px;letter-spacing:0;margin-left:10px;','#dos b small{font-size:44px;letter-spacing:0;margin-left:8px;')
rep('#dos .gp{text-align','#dos b small.kmh{font-size:32px}#dos .gp{text-align')
rep('#dos{left:0;top:224px;','#dos{left:0;top:246px;'); rep('width="50" height="50" viewBox="-17 -17 34 34" style="margin-left:8px"','width="42" height="42" viewBox="-17 -17 34 34" style="margin-left:6px"')
rep("$('gv').innerHTML=`","""$('gw').innerHTML=`<svg width="164" height="164" viewBox="-82 -82 164 164"><circle r="78" fill="#07121c" fill-opacity=".34" stroke="#fff" stroke-opacity=".85" stroke-width="3"/>${[...Array(24)].map((_,k)=>k%6?`<path transform="rotate(${k*15})" d="M0-77V${k%3?-70:-66}" stroke="#fff" stroke-width="2" stroke-opacity=".7"/>`:'').join('')}${[['N',0,-52],['E',61,8],['S',0,69],['O',-61,8]].map(a=>`<text x="${a[1]}" y="${a[2]}" text-anchor="middle" font-size="24" font-weight="800" fill="#fff" ${a[0]==='N'?'':'fill-opacity=".9"'}>${a[0]}</text>`).join('')}${fl(0,1.65)}</svg><div><b>${wv(i)}</b><p>km/h ${n}</p><p>raf. ${r}</p></div>`;$('gv').innerHTML=`""")
rep('#dos .gw{text-align:center;position:absolute;left:478px;transform:translateX(-50%)}','#dos .gw{position:absolute;left:478px;top:-36px;transform:translateX(-50%);display:flex;align-items:center;gap:14px;text-shadow:0 1px 4px #000a}#dos .gw b{font-size:78px;line-height:74px;letter-spacing:-3px}#dos .gw p{margin:0;font-size:24px;line-height:29px;font-weight:600}')
open('src.html','w').write(s)
# La phrase de marée disparaît ; coefficient, eau et marée de 2:30 passent sur la courbe.
s=open('src.html').read()
i=s.index(" {const h=H0+i,m=MAR.find("); j=s.index("\n",i); s=s[:i]+s[j+1:]
rep('<span id="mar"></span>',''); rep("justify-content:space-between;font-size:23px","justify-content:center;font-size:25px")
rep("T(26,794,'Marée',19,'start','#9fc3db');","T(24,790,'Marée 78',19,'start','#b9d8ea');if(Math.abs(x-46)>40)T(24,812,'‹ 2:30',19,'start','#d5ecfb');T(Math.abs(x-690)<50?620:690,790,'🌡️ 12°',19,'middle','#d5ecfb');")
open('src.html','w').write(s)
