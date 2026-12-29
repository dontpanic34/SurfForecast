# Mise au propre de ses réglages « Placer » : courbes de bord à bord, colonnes symétriques, étiquettes dégagées.
# Ses déplacements enregistrés sont repris ici en dur ; les réglages d'avant (v < 3) sont vidés à l'ouverture, à sa demande.
# Usage (après gen59) : python3 -I gen60.py page.html [...]
import sys
CSS = """<style>
body.bB #bx{grid-template-columns:262px 212px 128px 262px;padding-left:0;padding-right:0}
body.bB #bx #li>.gh{margin-right:10px!important}
#jours>svg{margin-top:12px}
</style>"""
def remplace(h, a, b):
    assert h.count(a) == 1, (h.count(a), a)
    return h.replace(a, b)
for f in sys.argv[1:]:
    h = open(f, encoding='utf-8').read()
    assert 'S.v>=3' not in h, f + ' : déjà fait'
    # marée : de bord à bord, comme la houle
    h = remplace(h, "return Math.max(34,Math.min(860,q))+','+YT(q)", "return q+','+YT(q)")
    h = remplace(h, 'V${BT}H34Z"', 'V${BT}H14Z"')
    h = remplace(h, "maree:[34,860]", "maree:[14,882]")
    # heures des marées : posées hors de la courbe, même au bord
    h = remplace(h, "for(const[h,u,t]of MAR)if(t)T(Math.max(62,Math.min(832,X(h))),u&&X(h)<690?YT(X(h))-10:YT(X(h))+25,t,",
        "for(const[h,u,t]of MAR)if(t){const xx=Math.max(62,Math.min(834,X(h))),y=[xx-26,xx,xx+26].map(YT);T(xx,u&&X(h)<690&&(X(h)>190)?Math.min(...y)-10:Math.max(...y)+24,t,")
    h = remplace(h, "19,'middle',u?'#fff':'#9fb1bd',700);", "19,'middle',u?'#fff':'#9fb1bd',700);}")
    # houle : les hauteurs ne recouvrent plus l'échelle de gauche
    h = remplace(h, "T(Math.max(48,Math.min(848,X(k))),k===N-2", "T(Math.max(106,Math.min(848,X(k))),k===N-2")
    # semaine : la ligne va d'un bord à l'autre, les points restent sur les jours
    h = remplace(h, """<polyline points="${H.map((h,k)=>x(k)+','+y(h)).join(' ')}\"""", """<polyline points="0,${y(H[0])} ${H.map((h,k)=>x(k)+','+y(h)).join(' ')} 868,${y(H[6])}\"""")
    h = remplace(h, "const vide=()=>({v:2,", "const vide=()=>({v:3,")
    a = h.index("if(!(S.v>=2)){for(const k of['houle1',"); b = h.index("\n", a)
    h = h[:a] + "if(!(S.v>=3)){S=vide();try{localStorage.removeItem('placer')}catch(e){}}" + h[b:]
    i = h.rindex('</body>')
    h = h[:i] + CSS + h[i:]
    open(f, 'w', encoding='utf-8').write(h)
    print('ok', f)
