# Trois dispositions de la houle, de la période et du vent, à comparer.
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a,s.count(a)); s=s.replace(a,b)
rep('<canvas id="mer">','<div id="dos"><div class="gh"><span>Houle · <i class="kj"></i> kJ</span><b><i class="vh"></i><small>m</small><svg width="50" height="50" viewBox="-17 -17 34 34" style="margin-left:8px"><path transform="rotate(115)" d="M0-16L11 14 0 7-11 14Z" fill="#fff"/></svg></b></div><div class="gp"><span>Période</span><b><i class="vt"></i><small>s</small></b></div></div><canvas id="mer">')
rep('<div id="bas">','''<div id="gv"></div><div id="un"><div><span>Houle · <i class="kj"></i> kJ</span><b><i class="vh"></i><small>m</small><svg width="34" height="34" viewBox="-17 -17 34 34"><path transform="rotate(115)" d="M0-16L11 14 0 7-11 14Z" fill="#fff"/></svg></b></div><hr><div><span>Période</span><b><i class="vt"></i><small>s</small></b></div></div>
<div id="cad"></div><div id="bas">''')
rep('#bas{left:0;','''#dos,#gv,#un,#cad{display:none;color:#fff;white-space:nowrap}i{font-style:normal}
.s1 #dos,.s1 #gv,.s2 #un,.s2 #cad{display:flex}.s1 .rep,.s2 .rep,.s1 #vent,.s2 #vent{display:none}
#dos{left:0;top:224px;width:868px;height:180px;padding:0 34px;box-sizing:border-box;justify-content:space-between}
#dos span,#un span{display:block;font-size:23px;font-weight:600;color:#fff;text-shadow:0 1px 4px #000a}#dos .gp{text-align:right}
#dos b{display:block;font-size:138px;line-height:134px;font-weight:800;letter-spacing:-5px;text-shadow:0 4px 18px #0007,0 1px 3px #0006}#dos b small{font-size:58px;letter-spacing:0;margin-left:10px;font-weight:700}
#gv{left:0;right:0;top:112px;justify-content:center;align-items:center;gap:16px;text-shadow:0 2px 8px #000a;z-index:2}#gv b{font-size:82px;line-height:82px;font-weight:800;letter-spacing:-2px}#gv p,#cad p{margin:0;font-size:25px;line-height:31px;font-weight:600}
#un{left:30px;top:214px;align-items:flex-end;gap:22px;z-index:2;text-shadow:0 2px 8px #000a}#un b{font-size:76px;line-height:76px;font-weight:800;letter-spacing:-2px}#un b small{font-size:34px;letter-spacing:0;margin:0 10px 0 6px}#un hr{width:2px;height:84px;border:0;margin:0 0 6px;background:#ffffff80}
#cad{right:26px;top:150px;align-items:center;gap:18px;z-index:2;text-shadow:0 2px 8px #000a;text-align:right}#cad b{font-size:62px;line-height:62px;font-weight:800}
#ph::before{content:'';display:none;width:20px;height:20px;border-radius:50%;background:rgb(var(--n));border:3px solid #05090e;margin-right:12px;vertical-align:1px}.s1 #ph::before,.s2 #ph::before{display:inline-block}
#sty{display:flex;gap:6px;margin:0 0 8px}#sty button{flex:1;border:0;border-radius:10px;padding:8px 0;background:#ffffff1c;color:#fff;font:600 13px Inter,Roboto,sans-serif}#sty .on{background:#7cc3ec;color:#08141f}
#bas{left:0;''')
rep('<label>Houle<input','<div id="sty"><button>1 · Dans l\'eau</button><button>2 · Repère</button><button>Avant</button></div><label>Houle<input')
rep("$('pli').onclick=","""let style=Q.get('s')?+Q.get('s'):1;const poseStyle=n=>{style=n;card.className='s'+n;[...$('sty').children].forEach((b,k)=>b.className=(k+1)%3===n?'on':'');};
$('pli').onclick=""")
rep("const card=$('card');let down=false;","let down=false;"); rep("let style=Q.get","const card=$('card');\nlet style=Q.get")
rep("// ---- Le ciel ----","[...$('sty').children].forEach((b,k)=>b.onclick=()=>poseStyle((k+1)%3));poseStyle(style);\n// ---- Le ciel ----")
# valeurs
rep("$('oH').textContent=vg(h)+' m';","document.querySelectorAll('.vh').forEach(e=>e.textContent=vg(h));document.querySelectorAll('.vt').forEach(e=>e.textContent=p);document.querySelectorAll('.kj').forEach(e=>e.textContent=$('kj').textContent);$('oH').textContent=vg(h)+' m';")
i=s.index("const wc=wcol(i);"); s=s[:i]+"""{const f=wcol(i),n=names[Math.round(from/45)%8],r=force===null?gust[i]:Math.round(force*1.4),fl=(t,k)=>`<path transform="rotate(${dir[i]}) scale(${k})" d="M0-20L14 18 0 9-14 18Z" fill="${f}" stroke="#0a141c" stroke-width="2.5" paint-order="stroke"/>`;
 $('gv').innerHTML=`<svg width="84" height="84" viewBox="-42 -42 84 84">${fl(0,1.75)}</svg><b>${wv(i)}</b><div><p>km/h ${n}</p><p>raf. ${r}</p></div>`;
 $('cad').innerHTML=`<div><b>${wv(i)}</b><p>km/h ${n}</p><p>raf. ${r}</p></div><svg width="136" height="136" viewBox="-68 -68 136 136"><circle r="62" fill="#08101833" stroke="#fff" stroke-opacity=".75" stroke-width="2.5"/>${[...Array(24)].map((_,k)=>`<path transform="rotate(${k*15})" d="M0-62V${k%6?-56:-50}" stroke="#fff" stroke-width="${k%6?1.5:3}" stroke-opacity=".8"/>`).join('')}<text y="-34" text-anchor="middle" font-size="17" font-weight="700" fill="#fff">N</text>${fl(0,1.35)}</svg>`;}
"""+s[i:]
# repères dans l'eau selon la disposition
rep("for(const p of pins){","for(const p of style===1?[]:style===2?[seul]:pins){")
rep("gl.uniform1f(U('top'),1-2*326/HC)","gl.uniform1f(U('top'),1-2*(style===2?330:326)/HC)")
rep("const pins=[","const seul=pose(150,78),pins=[")
# les chiffres montent avec la houle : la vague peut lécher leur pied, jamais cacher la virgule
rep("gl.clearColor(0,0,0,0);gl.clear(16640);const L=","$('dos').style.transform=`translateY(${-Math.min(66,Math.max(0,casse(H,T)-2.6)*17).toFixed(1)}px)`;gl.clearColor(0,0,0,0);gl.clear(16640);const L=")
open('src.html','w').write(s)
