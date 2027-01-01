# Écran 2 : formulaire de planche. Champs : QuiverUi.kt (les mêmes, aucun ajouté).
from kit import *

FAMILLES = ["Longboard", "Mousse", "Mid-length", "Twin", "Groveler", "Fish", "Shortboard", "Autre"]
CSS = """
.champ{border:1px solid #2a5566;background:#102a3a;border-radius:12px;height:46px;display:flex;align-items:center;padding:0 14px;font-size:16px;font-weight:700}
.champ .u{margin-left:auto;color:#9fb0bb;font-weight:500;font-size:14px}
.puces{display:grid;grid-template-columns:repeat(4,1fr);gap:6px}.puces span{text-align:center;padding:8px 0;border-radius:12px;font-size:13.5px;font-weight:700;white-space:nowrap}
.cote{padding:7px 14px 8px}.cote+.cote{border-top:1px solid #ffffff14}
.cote .t{display:flex;align-items:baseline;gap:8px}.cote .t b{margin-left:auto;font-size:26px;font-weight:800;line-height:1.05}
.cote .t span{font-size:14px;font-weight:700;color:#9fb0bb}.cote .t em{font-style:normal;font-size:12px;color:#8c9ea9;font-weight:500}
.piste{height:4px;border-radius:2px;background:#ffffff1f;position:relative;margin:9px 4px 7px}
.piste b{position:absolute;left:0;top:0;bottom:0;background:#27c5e8;border-radius:2px}.piste i{position:absolute;top:-7px;width:18px;height:18px;margin-left:-9px;border-radius:9px;background:#8FD8FF;border:3px solid #0a2233}
.bornes{display:flex;justify-content:space-between;font-size:11px;color:#8c9ea9}
.molettes{display:grid;grid-template-columns:1fr 1fr 1fr;gap:6px}
.molette{display:flex;flex-direction:column;align-items:center;padding:8px 2px 9px;text-align:center}
.molette span{font-size:13px;font-weight:700;color:#9fb0bb}.molette b{font-size:28px;font-weight:800;line-height:1.1;white-space:nowrap}
.molette em{font-style:normal;font-size:11.5px;color:#8c9ea9;line-height:1.25}
.molette .v{font-size:13px;color:#ffffff55;font-weight:700;height:18px}
.vol{display:flex;align-items:center;justify-content:center;flex-direction:column;padding:8px 12px 10px}
.deux{display:grid;grid-template-columns:1fr 1.4fr;gap:8px}
"""

def haut():
    c = entete("Mon matériel") + '<div class="pile">'
    c += '<div class="champ">Xero Gravity</div>'
    c += '<div class="lab">Type de planche</div><div class="puces">'
    c += "".join(f'<span class="{"choisi" if f == "Shortboard" else "non"}">{f}</span>' for f in FAMILLES) + '</div>'
    return c

def volume_exact():
    return (f'<div class="lab" style="display:flex;align-items:center;gap:6px">Je connais le volume précis de ma planche {ic("info",17,"#8FD8FF",2)}</div>'
            '<div class="champ" style="font-weight:500;color:#8c9ea9">Ex. 31,5<span class="u">Litres</span></div>')

def ailerons():
    return '<div class="lab">Ailerons</div><div class="champ">Thruster</div>'

def bas():
    return ('</div><div class="bas"><div class="carte vol" style="margin-bottom:8px">'
            '<div style="font-size:38px;font-weight:800;line-height:1.05">≈ 31,5 <span style="font-size:20px">L</span></div>'
            '<div class="g" style="font-size:12.5px;font-weight:500">Calculé à partir des cotes (± 5 %)</div>'
            '<div style="font-size:14px;font-weight:700;color:#6FD3A5">Dans ta fourchette.</div></div>'
            '<div class="deux"><div class="bouton non">Annuler</div><div class="bouton choisi">Ajouter</div></div></div>')

def cote(nom, grand, detail, pos, mini, maxi):
    return (f'<div class="cote"><div class="t"><span>{nom}</span><em>{detail}</em><b>{grand}</b></div>'
            f'<div class="piste"><b style="width:{pos}%"></b><i style="left:{pos}%"></i></div><div class="bornes"><span>{mini}</span><span>{maxi}</span></div></div>')

def variante_a():
    c = haut() + '<div class="carte">'
    c += cote("Longueur", "5\'8\"", "172,7 cm · 68 pouces", 13.6, "5\'0\"", "9\'11\"")
    c += cote("Largeur", "20 3/8\"", "20,375 po · 51,8 cm", 48, "17\"", "24\"")
    c += cote("Épaisseur", "2 1/2\"", "2,500 po · 6,35 cm", 25, "2\"", "4\"")
    c += '</div>' + volume_exact() + ailerons() + bas()
    return ecran("planche-a", "A · Curseurs (le geste d'aujourd'hui)", c)

def molette(nom, avant, grand, apres, detail):
    return (f'<div class="carte molette"><span>{nom}</span>{ic("haut",30,"#8FD8FF",2)}<div class="v">{avant}</div><b>{grand}</b><div class="v">{apres}</div>'
            f'{ic("bas",30,"#8FD8FF",2)}<em>{detail}</em></div>')

def variante_b():
    c = haut() + '<div class="molettes">'
    c += molette("Longueur", "5\'9\"", "5\'8\"", "5\'7\"", "172,7 cm<br>68 pouces")
    c += molette("Largeur", "20 1/2\"", "20 3/8\"", "20 1/4\"", "20,375 po<br>51,8 cm")
    c += molette("Épaisseur", "2 9/16\"", "2 1/2\"", "2 7/16\"", "2,500 po<br>6,35 cm")
    c += '</div>' + volume_exact() + ailerons() + bas()
    return ecran("planche-b", "B · Molettes à chevrons (comme l'ajout de session)", c)

def ecrans():
    return variante_a() + variante_b()
