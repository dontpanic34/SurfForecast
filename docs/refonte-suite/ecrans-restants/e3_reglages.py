# Écran 3 : sous-pages des réglages. Textes repris de ForecastSourcesPage.kt, ForecastHistoryScreen.kt,
# PreferencesDialog.kt, AppLanguages.kt et ComprendreScreen.kt (branche claude/refonte).
from kit import *

CSS = """
.note{font-size:14px;font-weight:500;color:#9fb0bb;line-height:1.3;padding:0 4px}
.det{display:flex;gap:11px;padding:7px 14px}.det+.det{border-top:1px solid #ffffff14}.det b{font-size:15.5px;display:block}.det p{font-size:12.5px;color:#b9c8d0;line-height:1.27;font-weight:500}
.det svg{margin-top:2px}
.terme{padding:10px 12px 12px}.terme .t{display:flex;justify-content:space-between;font-size:15px;font-weight:700;margin-bottom:6px}
.fiche{margin-top:8px;border-radius:12px;background:#06131c99;padding:8px 11px;font-size:13px;line-height:1.3;font-weight:500}.fiche b{display:block;font-size:13.5px}.fiche .v{color:#8FD8FF;font-weight:700;margin-top:4px}
.releve{padding:9px 14px}.releve b{font-size:15px;display:block}.releve small{font-size:12.5px;color:#9fb0bb;display:block;font-weight:500}
.releve .al{display:flex;align-items:center;gap:5px;color:#ff8a80;font-size:12.5px;font-weight:700;margin-top:2px}
table{width:100%;border-collapse:collapse;margin-top:6px;font-size:12.5px;font-weight:500}td{padding:1.5px 0;white-space:nowrap}td.h{color:#9fb0bb;width:34px}td.v{font-weight:700;width:98px}td.s{color:#9fb0bb;width:76px}
.jour{font-size:12.5px;font-weight:700;color:#8FD8FF;margin-top:6px}
.drap{width:30px;height:21px;border-radius:4px;flex:none}
.lecon{font-size:15.5px;line-height:1.38;font-weight:500;color:#e3edf2;padding:0 4px}.lecon b{color:#fff;font-weight:800}
.outil{padding:8px 14px 10px}.outil .r{display:flex;justify-content:space-between;font-size:13.5px;font-weight:700;margin-top:3px}.outil .r b{color:#8FD8FF;font-weight:800}
.outil .piste{margin:8px 9px 5px}
.retenir{border-radius:14px;padding:8px 13px;background:#0e6f8240;border:1px solid #4fb8cc66;font-size:15px;font-weight:700;line-height:1.3}.retenir small{display:block;color:#8FD8FF;font-size:12px}
"""

CHEV = ic("droite", 18, ep=2)

def page(ident, legende, titre, corps, bas=""):
    return ecran(ident, legende, entete(titre) + f'<div class="pile">{corps}</div>' + (f'<div class="bas">{bas}</div>' if bas else ""))

def ligne(icone, titre, valeur="", sous=""):
    i = ic(icone, 24) if icone else ""
    v = f'<span class="a" style="font-size:14px">{valeur}</span>' if valeur else ""
    s = f"<small>{sous}</small>" if sous else ""
    return f'<div class="ligne">{i}<div>{titre}{s}</div><span class="d">{v}{CHEV}</span></div>'

def carte(x, style=""):
    return f'<div class="carte" style="{style}">{x}</div>'

def segments(noms, choisi):
    return '<div class="seg">' + "".join(f'<span class="{"choisi" if n == choisi else "non"}">{n}</span>' for n in noms) + '</div>'

def plus():
    c = carte(ligne("couches", "Sources des prévisions", "Auto") + ligne("horloge", "Historique des relevés")) + carte(ligne("code", "Développeur"))
    return page("reg-plus", "Plus de réglages (déjà validé, pour repère)", "Plus de réglages", c)

AUTO = [("vague", "Houle", "Consensus de MF-WAM, ECMWF Wave et GFS Wave : la hauteur et la période viennent du même calcul. Les modèles fins pèsent plus aujourd'hui et demain, GFS Wave s'y ajoute ensuite pour une petite part.", "3 modèles de vagues"),
        ("vague", "Au bord", "La taille des séries devant la plage, spot par spot, apprise sur le modèle côtier WAVEWATCH III de Météo-France et du Shom. Une estimation : compter à peu près 20 % d'écart. Les notes restent calculées sur la houle du large.", "WAVEWATCH III côtier, ± 20 %"),
        ("vent", "Vent", "Moyenne de ECMWF et de GFS, ressenti (rafales comprises), jusqu'à J+7.", "Ressenti, rafales comprises"),
        ("nuage", "Ciel, température, pluie", "Météo-France : AROME aujourd'hui et demain, puis ARPEGE jusqu'à environ 4 jours, puis ECMWF.", "Météo-France puis ECMWF"),
        ("couches", "Houle secondaire", "Affichée dès 0,2 m et 7 s, et ajoutée à l'énergie de la note.", "Dès 0,2 m et 7 s"),
        ("reglage", "AROME HD", "Calculé en coulisses pour comparer, pas affiché.", "En coulisses")]
PIED = "Les modèles viennent d'Open-Meteo. Un modèle qui ne couvre pas une heure est remplacé par le suivant : AROME s'arrête vers 2 jours, ARPEGE vers 4."
APPLIQUER = '<div class="bouton choisi">Appliquer et fermer</div>'

def sources_auto():
    c = segments(["Auto (conseillé)", "Choisir moi-même"], "Auto (conseillé)")
    c += '<div class="note">En Auto, l\'appli compare plusieurs modèles pour toi et affiche une seule valeur. Rien à régler.</div>'
    c += '<div class="lab">Ce que fait Auto</div>'
    c += carte("".join(f'<div class="det">{ic(i,22,"#8FD8FF")}<div><b>{t}</b><p>{x}</p></div></div>' for i, t, x, _ in AUTO))
    c += f'<div class="note" style="font-size:12px">{PIED}</div>'
    return page("reg-sources-auto", "Sources, Auto · A : textes d'aujourd'hui", "Sources des prévisions", c, APPLIQUER)

def sources_court():
    c = segments(["Auto (conseillé)", "Choisir moi-même"], "Auto (conseillé)")
    c += '<div class="note">En Auto, l\'appli compare plusieurs modèles pour toi et affiche une seule valeur. Rien à régler.</div>'
    c += '<div class="lab">Ce que fait Auto</div>'
    c += carte("".join(f'<div class="ligne">{ic(i,24)}<div>{t}<small>{s}</small></div><span class="d">{ic("bas",18,ep=2)}</span></div>' for i, t, _, s in AUTO))
    c += f'<div class="note" style="display:flex;gap:8px">{ic("info",20,"#8FD8FF",1.8)}<span>Les modèles viennent d\'Open-Meteo</span></div>'
    return page("reg-sources-court", "Sources, Auto · B : une ligne, le détail au toucher", "Sources des prévisions", c, APPLIQUER)

def fiche(nom, texte, valeur):
    return f'<div class="fiche"><b>{nom}</b>{texte}<div class="v">{valeur}</div></div>'

def sources_manuel():
    c = segments(["Auto (conseillé)", "Choisir moi-même"], "Choisir moi-même")
    c += segments(["Aujourd'hui, demain", "J+2 à J+7"], "Aujourd'hui, demain")
    c += carte('<div class="terme"><div class="t"><span>Houle</span><span class="a">MF-WAM</span></div>' + segments(["MF-WAM", "ECMWF", "GFS"], "MF-WAM") +
               fiche("MF-WAM (Météo-France)", "Modèle de vagues de Météo-France (8 km). Bon sur les côtes françaises : il tient compte des fonds et des effets côtiers, donc de la houle telle qu'elle arrive près du rivage.",
                     "Demain, 14 h : 1,4 m · 11 s<br>Les autres modèles : 1,3 m à 1,7 m") + '</div>')
    c += carte('<div class="terme"><div class="t"><span>Vent et météo</span><span class="a">AROME</span></div>' + segments(["AROME", "ARPEGE", "ECMWF", "GFS"], "AROME") +
               fiche("AROME (Météo-France)", "Modèle de vent à maille très fine (1,3 km sur la France) : il voit les brises côtières, les thermiques et les effets du relief. C'est le plus précis pour le vent d'aujourd'hui et de demain. Il ne regarde que 2 à 3 jours devant.",
                     "Demain, 14 h : ONO 18 km/h · 17° · nuages 40 %<br>Les autres modèles : 14 à 21 km/h") + '</div>')
    c += f'<div class="note" style="font-size:12px">{PIED}</div>'
    return page("reg-sources-manuel", "Sources, choisir moi-même", "Sources des prévisions", c, APPLIQUER)

def historique():
    c = '<div class="note">Ce que l\'app annonçait à chaque actualisation (gardé 2 jours).</div>' + segments(["Montalivet", "Tous les spots"], "Montalivet")
    rangs = "".join(f'<tr><td class="h">{h} h</td><td class="v">{v}</td><td class="s">{m}</td><td>{w}</td></tr>' for h, v, m, w in [
        ("06", "ESE 9 km/h", "AROME", "1,2m 11s 288°"), ("07", "ESE 10 km/h", "AROME", "1,2m 11s 288°"), ("08", "E 10 km/h", "AROME", "1,3m 11s 289°"),
        ("09", "E 8 km/h", "AROME", "1,3m 11s 289°"), ("10", "NE 7 km/h", "AROME", "1,3m 11s 290°"), ("11", "N 8 km/h", "AROME", "1,4m 12s 290°"),
        ("12", "NO 12 km/h", "AROME", "1,4m 12s 290°"), ("13", "NO 15 km/h", "AROME", "1,5m 12s 291°"), ("14", "ONO 17 km/h", "AROME", "1,5m 12s 291°"),
        ("15", "ONO 18 km/h", "AROME", "1,5m 12s 292°"), ("16", "ONO 18 km/h", "AROME", "1,6m 12s 292°"), ("17", "O 15 km/h", "AROME", "1,6m 12s 292°")])
    modeles = "AROME, MF-WAM puis ECMWF"
    c += carte(f'<div class="releve"><div style="display:flex"><b>Montalivet · ven. 1 janv. à 07:10</b><span style="margin-left:auto">{ic("haut",18,ep=2)}</span></div><small>{modeles}</small>'
               f'<div class="jour">Ven. 1</div><table>{rangs}</table></div>')
    for quand, al in (("jeu. 31 déc. à 21:42", ""), ("jeu. 31 déc. à 13:05", "Vent manquant sur 6 h"), ("jeu. 31 déc. à 07:02", "")):
        a = f'<div class="al">{ic("alerte",15,ep=2)}{al}</div>' if al else ""
        c += carte(f'<div class="releve"><div style="display:flex"><b>Montalivet · {quand}</b><span style="margin-left:auto">{ic("bas",18,ep=2)}</span></div><small>{modeles}</small>{a}</div>')
    return page("reg-historique", "Historique des relevés", "Historique des relevés", c)

DRAPEAUX = {"Français": "linear-gradient(90deg,#1f4ea1 33%,#fff 33% 66%,#d8343f 66%)",
            "English": "linear-gradient(0deg,#0000 38%,#c8102e 38% 62%,#0000 62%),linear-gradient(90deg,#0000 42%,#c8102e 42% 58%,#0000 58%),linear-gradient(0deg,#0000 30%,#fff 30% 70%,#0000 70%),linear-gradient(90deg,#0000 36%,#fff 36% 64%,#0000 64%),linear-gradient(34deg,#0000 45%,#fff 45% 55%,#0000 55%),linear-gradient(-34deg,#0000 45%,#fff 45% 55%,#0000 55%),linear-gradient(#012169,#012169)",
            "Deutsch": "linear-gradient(#222 33%,#d00 33% 66%,#fc0 66%)",
            "Nederlands": "linear-gradient(#ae1c28 33%,#fff 33% 66%,#21468b 66%)",
            "Español": "linear-gradient(#c60b1e 25%,#ffc400 25% 75%,#c60b1e 75%)"}

def langue():
    c = carte("".join(f'<div class="ligne {""}" style="min-height:58px"><span class="drap" style="background:{d}"></span>{n}<span class="d">{ic("coche",22,"#8FD8FF",2.4) if n == "Français" else ""}</span></div>' for n, d in DRAPEAUX.items()))
    return page("reg-langue", "Langue", "Langue", c)

def widget():
    return page("reg-widget", "Widget (appli Android)", "Widget", carte(ligne("widget", "Épingler le widget d'accueil", sous="Marée, houle et vent sur l'écran d'accueil du téléphone")))

def appli():
    return page("reg-appli", "Application (site, sur Android)", "Application", carte(ligne("widget", "Installer l'appli", sous="Plus complète que le site : photos, vidéos et widget")))

def comprendre():
    c = '<div class="note">Houle, vagues et prévisions, en leçons courtes.</div>'
    for icone, t, s in (("vague", "La houle", "Période, séries, arrivée · 5 leçons"), ("couches", "La vague et le spot", "Fond, bancs de sable, énergie · 3 leçons"), ("nuage", "Les prévisions", "Modèles, cartes, bouées · 4 leçons")):
        c += carte(ligne("", t, sous=s), "padding:10px 0")
    c += '<div class="note">La météo : bientôt.</div>'
    return page("reg-comprendre", "Comprendre : les chapitres", "Comprendre", c)

def chapitre():
    c = carte("".join(ligne("", t) for t in ("Houle et vague, pas la même chose", "La période, la vraie puissance", "Hauteur significative et séries", "Quand arrive la houle ?", "Les vagues vont plus vite que la houle")))
    return page("reg-chapitre", "Comprendre : un chapitre", "La houle", c)

def curseur(nom, v, pos):
    return f'<div class="r"><span>{nom}</span><b>{v}</b></div><div class="piste"><b style="width:{pos}%"></b><i style="left:{pos}%"></i></div>'

def lecon():
    c = '<div style="font-size:23px;font-weight:800;line-height:1.15;padding:0 4px">La période, la vraie puissance</div>'
    c += '<div class="lecon">Deux houles de même hauteur ne se valent pas : la période compte <b>au carré</b>. Une houle de 1,5 m à 8 s libère environ 283 kJ ; une houle de 1 m à 14 s environ 385 kJ, donc plus, alors qu\'elle est plus petite. Règle de poche : chaque seconde en plus, environ +20 % d\'énergie.</div>'
    c += carte('<div class="outil">' + curseur("Houle A : hauteur", "1,5 m", 44) + curseur("Houle A : période", "8 s", 20) + curseur("Houle B : hauteur", "1,0 m", 26) + curseur("Houle B : période", "14 s", 60) +
               '<div style="display:flex;justify-content:space-around;font-size:22px;font-weight:800;margin-top:2px"><span>A : 283 kJ</span><span>B : 385 kJ</span></div>'
               '<div class="g" style="font-size:12.5px;font-weight:500;text-align:center">La houle B a 36 % d\'énergie de plus que l\'autre.</div></div>')
    c += '<div class="retenir"><small>À retenir</small>Une petite houle longue peut valoir mieux qu\'une grosse houle courte.</div>'
    c += carte('<div style="padding:7px 13px"><div class="lab" style="font-size:12px;margin:0">Dans Surf Log</div><div style="font-size:14px;font-weight:500">Les kJ affichés tiennent déjà compte de la période.</div></div>')
    bas = (f'<div style="display:grid;grid-template-columns:1fr 1fr;gap:8px"><div class="bouton non">{ic("gauche",18,ep=2.2)}Précédente</div>'
           f'<div class="bouton choisi">Suivante{ic("droite",18,ep=2.2)}</div></div>')
    return page("reg-lecon", "Comprendre : une leçon", "La houle", c, bas)

def ecrans():
    return plus() + sources_auto() + sources_court() + sources_manuel() + historique() + langue() + widget() + appli() + comprendre() + chapitre() + lecon()
