# Écran 4 : vue Nouveau en thème clair. Même composition que la maquette validée 09, seules les couleurs changent.
# La scène et la webcam sont des images d'exemple (docs/maquettes/photos-dune).
from kit import *

PHOTO = lire("docs/maquettes/photos-dune/2m-glassy.webp", "HEAD")
SCENE = image(PHOTO, 900)
CAM = image(PHOTO, 700, (0.35, 0.2, 0.95, 0.52), 65)

# A : la « Brume marine » du thème clair actuel (ui/theme/Color.kt). B : blanc et bleu pâle.
CSS = """
.clA{--fond:#c5d3e2;--carte:#d9e3ee;--creux:#c9d6e4;--encre:#0c2433;--gris:#45606f;--bord:#a9bccd;--bleu:#134b73;--courbe:#1c6f9c;--plein:#1c6f9c33;--nuit:#b7c8d9}
.clB{--fond:#eef4f8;--carte:#ffffff;--creux:#e8f0f6;--encre:#0a2233;--gris:#53707f;--bord:#d3e0e9;--bleu:#0b6e99;--courbe:#1286b8;--plein:#27c5e82b;--nuit:#dfe8ef}
.tel.cl{background:var(--fond);color:var(--encre);padding:0 5px;gap:5px}
.cl .bloc{background:var(--carte);border:1px solid var(--bord);border-radius:14px;flex:none;position:relative;overflow:hidden}
.tete{display:flex;align-items:center;height:52px;flex:none;padding-top:4px}
.fav{flex:1;display:flex;flex-direction:column;align-items:center;white-space:nowrap}.fav+.fav{border-left:1px solid var(--bord)}
.fav n{font-size:15px;font-weight:700;color:var(--gris);border-bottom:3px solid transparent;line-height:1.25}.fav.on n{color:var(--encre);border-color:var(--bleu)}
.fav s{text-decoration:none;font-size:11px;font-weight:700;display:flex;gap:3px;align-items:center;margin-top:1px}.fav s b{font-size:13px;font-weight:800}
.haut{display:flex;gap:5px;flex:none;height:148px}
.cam{flex:1;border-radius:14px;position:relative;overflow:hidden;background:center/cover;color:#fff}
.direct{position:absolute;left:8px;top:8px;display:flex;align-items:center;gap:5px;background:#08141ccc;border-radius:14px;padding:3px 9px;font-size:12px;font-weight:700}
.rond{position:absolute;bottom:8px;width:28px;height:28px;border-radius:14px;background:#08141ccc;display:flex;align-items:center;justify-content:center}
.rail{width:52px;display:flex;flex-direction:column;gap:3px}.rail div{flex:1;background:var(--carte);border:1px solid var(--bord);border-radius:11px;display:flex;flex-direction:column;align-items:center;justify-content:center;font-size:9.5px;font-weight:700}
.motiv{height:57px;padding:4px 9px}.motiv .l{display:flex;align-items:center;gap:8px;font-size:12px;font-weight:700;white-space:nowrap}
.pastille{border:1px solid var(--bord);background:var(--creux);border-radius:11px;padding:1px 8px;font-size:11.5px;font-weight:700;display:flex;align-items:center;gap:5px}
.scene{height:246px;border-radius:14px;position:relative;overflow:hidden;flex:none;background:center 45%/cover;color:#fff;text-shadow:0 1px 3px #000,0 0 7px #000a}
.scene .p{position:absolute;text-shadow:none;background:#ffffffd9;color:#0a2233;border-radius:12px;padding:2px 9px;font-size:11.5px;font-weight:700;display:flex;gap:5px;align-items:center}
.col3{position:absolute;bottom:7px;display:flex;flex-direction:column;align-items:center;white-space:nowrap;font-weight:700}
.col3 h4{font-size:11px;font-weight:700}
.heures{height:148px}.cl .bloc.semaine{flex:1;margin-bottom:8px}
.abs{position:absolute;white-space:nowrap;font-weight:700}
"""

def fleche(c, angle=24, t=10):
    return f'<svg width="{t}" height="{t}" viewBox="0 0 24 24" style="transform:rotate({angle}deg);flex:none"><path d="M2 3l21 9-21 9 5-9z" fill="{c}"/></svg>'

ROUGE, ORANGE, OR, VERT = "#c62828", "#d35400", "#a87700", "#2e7d32"

def entete_favoris():
    f = [("Montalivet", "2,1 m", ORANGE, "ONO 24", True), ("Hourtin", "2,3 m", ORANGE, "ONO 26", False), ("Hossegor", "1,6 m", VERT, "ESE 9", False)]
    c = f'<div class="tete"><div style="width:40px;display:flex;justify-content:center">{ic("loupe",22,"currentColor",1.8)}</div>'
    for n, h, col, v, on in f:
        c += f'<div class="fav {"on" if on else ""}"><n>{n}</n><s><b style="color:{col}">{h}</b>{fleche(col, 24 if "O" in v[:3] else 200, 9)}{v}</s></div>'
    return c + '</div>'

def webcam():
    rail = "".join(f'<div>{ic(i,21)}{t}</div>' for i, t in (("gear", "Réglages"), ("ou", "Où surfer"), ("carnet", "Carnet"), ("theme", "Thème")))
    return (f'<div class="haut"><div class="cam" style="background-image:url({CAM})"><div class="direct"><span style="width:7px;height:7px;border-radius:4px;background:#ff3b30"></span>Direct{ic("bas",13,"#fff",2.4)}</div>'
            '<div style="position:absolute;right:9px;top:8px;font-size:12px;font-weight:700;text-shadow:0 1px 3px #000">1/3</div>'
            f'<div class="rond" style="right:42px">{ic("actualiser",16,"#fff",2)}</div><div class="rond" style="right:8px">{ic("plein",16,"#fff",2)}</div></div>'
            f'<div class="rail">{rail}</div></div>')

def motivation():
    barres = '<span style="display:flex;gap:2px;align-items:flex-end;height:11px">' + "".join(f'<i style="width:4px;height:{h}px;background:{c};display:block"></i>' for h, c in ((5, "var(--bleu)"), (8, "var(--bleu)"), (11, "var(--bord)"))) + '</span>'
    planche = lambda n, c, p: (f'<span style="display:inline-block;font-size:12px;font-weight:700;color:{c}">{n}<span style="display:block;height:3px;border-radius:2px;background:var(--bord)">'
                               f'<i style="display:block;height:3px;width:{p}%;background:{c}"></i></span></span>')
    return (f'<div class="bloc motiv"><div class="l"><span class="pastille">Motivation{barres}</span><span style="margin-left:auto;display:flex;gap:3px;align-items:center">{ic("nuage",15)}14°</span>'
            f'<span style="color:var(--bleu)">Eau 12°</span><span style="display:flex;gap:3px;align-items:center">{ic("nuage",15,"var(--bleu)",2)}0,2 mm</span><span>UV 2</span></div>'
            f'<div style="display:flex;align-items:flex-end;gap:8px"><div style="white-space:nowrap"><div style="font-size:14px;font-weight:800;color:{ORANGE};margin-top:1px">Gros jour, à jauger sur place</div>'
            '<div style="font-size:11.5px;font-weight:500;color:var(--gris)">Houle puissante · Onshore modéré</div></div>'
            f'<div style="margin-left:auto;display:flex;gap:10px;padding-bottom:3px">{planche("Xero","var(--bleu)",80)}{planche("Spun","var(--gris)",55)}</div></div></div>')

def scene():
    return (f'<div class="scene" style="background-image:url({SCENE})">'
            '<div class="abs" style="left:10px;top:7px;font-size:17px">Montalivet <span style="font-size:14px">à 14 h</span></div>'
            f'<div class="p" style="left:10px;top:33px"><span style="width:7px;height:7px;border-radius:4px;background:#c62828"></span>Modèles</div><div class="p" style="right:10px;top:8px">3D</div>'
            f'<div class="col3" style="left:12px;width:76px"><h4>Vent</h4><div style="display:flex;align-items:center;gap:3px">{fleche("#ff6b5e",24,20)}<span style="font-size:36px;font-weight:800;line-height:1">24</span></div>'
            '<span style="font-size:10px">ONO · km/h</span><span style="font-size:11px">rafales 38</span></div>'
            '<div class="col3" style="left:98px;width:150px"><h4>Houle</h4><div><span style="font-size:38px;font-weight:800;line-height:1">2,1</span><span style="font-size:12px"> m </span>'
            f'<span style="font-size:38px;font-weight:800;line-height:1">12</span><span style="font-size:12px"> s</span></div><span style="font-size:11px">2140 kJ</span><span style="font-size:11px;display:flex;gap:4px;align-items:center">{fleche("#fff",18,9)}ONO 290°</span></div>'
            '<svg class="abs" style="right:124px;bottom:16px" width="18" height="34" viewBox="0 0 18 34" fill="none" stroke="#fff" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M2 14l7-7 7 7M2 26l7-7 7 7"/></svg>'
            '<div class="col3" style="right:9px;width:112px"><h4>Marée · Haute</h4><div style="font-size:12px">11:03 <b style="font-size:17px">17:25</b></div>'
            '<div style="width:96px;height:10px;border:1px solid #fff;border-radius:3px;margin:2px 0;display:flex"><i style="width:55%;background:#4fc3f7;display:block"></i></div>'
            '<span style="font-size:11px">3 h 25 · coef 78</span><span style="font-size:10px">04:58 · 23:12 · Basse</span></div></div>')

def heures():
    xs = [17 + i * 49 for i in range(8)]
    vents = [(9, VERT), (11, VERT), (14, OR), (17, OR), (20, ORANGE), (24, ORANGE), (22, ORANGE), (18, OR)]
    c = '<div class="bloc heures">'
    for i, (x, (v, col)) in enumerate(zip(xs, vents)):
        sel = i == 5
        c += f'<div class="abs" style="left:{x-14}px;top:{5 if not sel else 8}px;width:28px;display:flex;flex-direction:column;align-items:center;font-size:11px;line-height:1.1;color:{col};{"border-bottom:2.5px solid "+col if sel else ""}">{fleche(col,24,11)}{v}</div>'
    c += ('<svg class="abs" style="left:0;top:38px" width="378" height="58" viewBox="0 0 378 58" fill="none"><path d="M0 40C40 38 60 30 100 28S170 20 215 19s90 4 163 9V58H0z" fill="var(--plein)"/>'
          f'<path d="M0 40C40 38 60 30 100 28" stroke="{VERT}" stroke-width="2.5"/><path d="M100 28C140 26 170 20 215 19s90 4 163 9" stroke="{ORANGE}" stroke-width="2.5"/>'
          '<circle cx="262" cy="20" r="4.500" fill="#fff" stroke="var(--encre)" stroke-width="2"/></svg>'
          '<div class="abs" style="left:250px;top:64px;font-size:12px">2,1</div><div class="abs" style="left:4px;top:58px;font-size:11px;color:var(--gris)">1,4</div><div class="abs" style="left:4px;top:40px;font-size:11px;color:var(--gris)">2,5</div>')
    for x in (47, 145, 243, 340):
        c += f'<div class="abs" style="left:{x}px;top:94px;color:var(--gris)">{ic("nuage",15)}</div>'
    for i, o in enumerate([0, 0, 0, .35, .6, .85, 1, 1, .85, .6, .35, 0]):
        bg = f"background:rgba(240,176,32,{o})" if o else "background:var(--nuit)"
        bord = "border:2px solid var(--encre)" if i == 7 else ""
        c += f'<div class="abs" style="left:{5+i*31}px;top:114px;width:28px;height:13px;border-radius:3px;{bg};{bord}"></div>'
    for x, t, col in ((6, "0 h", "var(--gris)"), (37, "3 h", "var(--gris)"), (66, "6 h", "var(--gris)"), (96, "8 h 43", OR), (150, "11 h", "var(--gris)"), (280, "17 h 30", OR), (344, "21 h", "var(--gris)")):
        c += f'<div class="abs" style="left:{x}px;top:129px;font-size:11.5px;color:{col}">{t}</div>'
    c += '<div class="abs" style="left:218px;top:129px;font-size:11.5px;background:var(--bleu);color:#fff;border-radius:8px;padding:0 8px">14 h</div>'
    return c + '</div>'

def semaine():
    jours = [("Auj. 1", "2,1 m", "12 s", 30, 24, ORANGE, [ORANGE, ORANGE, OR]), ("sam. 2", "1,8 m", "12 s", 40, 18, OR, [OR, VERT, VERT]), ("dim. 3", "1,4 m", "11 s", 53, 9, VERT, [VERT] * 3),
             ("lun. 4", "1,0 m", "10 s", 66, 12, VERT, [VERT, VERT, OR]), ("mar. 5", "1,7 m", "14 s", 44, 16, OR, [VERT, OR, OR]), ("mer. 6", "2,9 m", "15 s", 14, 34, ROUGE, [ORANGE, ROUGE, ROUGE]), ("jeu. 7", "2,4 m", "13 s", 24, 28, ORANGE, [ORANGE] * 3)]
    pts = [(27 + i * 54, j[3] + 20) for i, j in enumerate(jours)]
    d = "M0 %d " % pts[0][1] + " ".join(f"L{x} {y}" for x, y in pts) + f" L378 {pts[-1][1]}"
    c = '<div class="bloc semaine"><div class="abs" style="left:1px;top:0;width:52px;height:100%;background:var(--creux)"></div>'
    c += f'<svg class="abs" style="left:0;top:0" width="378" height="120" viewBox="0 0 378 120" fill="none"><path d="{d} V120H0z" fill="var(--plein)"/><path d="{d}" stroke="var(--courbe)" stroke-width="2"/>' + "".join(f'<circle cx="{x}" cy="{y}" r="{4 if i == 0 else 2.5}" fill="var(--encre)"/>' for i, (x, y) in enumerate(pts)) + '</svg>'
    for i, (j, h, p, _, v, col, seg) in enumerate(jours):
        x, y = pts[i]
        c += f'<div class="abs" style="left:{x-26}px;width:52px;top:{y-22}px;text-align:center;font-size:13px;font-weight:800">{h}</div><div class="abs" style="left:{x-26}px;width:52px;top:{y+4}px;text-align:center;font-size:11px;color:var(--gris)">{p}</div>'
        c += f'<div class="abs" style="left:{x-26}px;width:52px;bottom:36px;display:flex;justify-content:center;gap:3px;align-items:center;font-size:12px;color:{col}">{fleche(col,24,11)}{v}</div>'
        auj = "background:var(--bleu);color:#fff;border-radius:9px;" if i == 0 else ""
        c += f'<div class="abs" style="left:{x-25}px;width:50px;bottom:5px;text-align:center;font-size:12px;padding:2px 0;{auj}">{j}<div style="display:flex;justify-content:center;gap:2px;margin-top:2px">' + "".join(f'<i style="width:11px;height:4px;border-radius:2px;background:{s};display:block;{"outline:1px solid #fff" if i == 0 else ""}"></i>' for s in seg) + '</div></div>'
    return c + '</div>'

def vue(cls, ident, legende):
    return ecran(ident, legende, entete_favoris() + webcam() + motivation() + scene() + heures() + semaine(), "cl " + cls)

def ecrans():
    return vue("clA", "clair-a", "A · « Brume marine » (couleurs claires d'aujourd'hui)") + vue("clB", "clair-b", "B · Blanc et bleu pâle (plus lisible au soleil)")
