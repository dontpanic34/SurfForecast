# Les jours : trois traits de couleur sous la hauteur (matin, milieu de journée, après-midi). Le jour choisi se calcule avec les notes affichées,
# entre le lever et le coucher ; les autres jours sont inventés. Chaque trait prend la note qui dure le plus longtemps dans son tiers.
s=open('src.html').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,(a[:80],s.count(a)); s=s.replace(a,b)
rep('style="left:0;top:1610px;width:896px">','style="left:0;top:1610px;width:896px"><div id="jours"></div>')
rep('</style></head>','''#jours{position:absolute;left:14px;top:1610px;width:868px;height:81px;box-sizing:border-box;padding:3px 4px 5px;background:#14252f;border-radius:0 0 32px 32px;display:flex}#jours>div{flex:1;border-radius:20px;text-align:center;color:#fff;font-size:22.5px;line-height:26px;font-weight:600;padding-top:6px;white-space:nowrap}#jours p{margin:0;font-size:19.5px;line-height:23px;color:#9fb1bd}#jours span{display:flex;gap:4px;margin:5px 14px 0}#jours i{flex:1;height:8px;border-radius:4px}#jours .on{background:#92dcfb;color:#08141f}#jours .on p{color:#08141f}#jours .on i{outline:1.5px solid #08141f}</style></head>''')
rep('function ui(){','''const tiers=()=>[0,1,2].map(k=>{const a=RISE+(SET-RISE)*k/3,b=RISE+(SET-RISE)*(k+1)/3,n={};for(let i=0;i<N;i++){const d=Math.min(b,i+1)-Math.max(a,i);if(d>0)n[NI[i]]=(n[NI[i]]||0)+d;}return +Object.keys(n).sort((x,y)=>n[y]-n[x]||x-y)[0];});
const JOURS=[['mar. 29','2,0'],['mer. 30','2,0',[6,6,5]],['jeu. 31','4,4',[3,1,0]],['ven. 1','5,3',[0,0,0]],['sam. 2','3,4',[1,3,4]],['dim. 3','2,1',[4,5,6]],['lun. 4','2,0',[5,3,1]]];
const jours=()=>{const h=JOURS.map(([j,m,t],k)=>`<div class="${k?'':'on'}">${j}<p>${m} m</p><span>${(t||tiers()).map(n=>`<i style="background:rgb(${NOTES[n][1]})"></i>`).join('')}</span></div>`).join('');if($('jours').innerHTML!==h)$('jours').innerHTML=h;};
function ui(){''')
rep('if(i===sel)return;sel=i;','if(i===sel)return;sel=i;jours();')
open('src.html','w').write(s)
