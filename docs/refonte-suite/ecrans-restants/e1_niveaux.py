# Écran 1 : comparaison des niveaux du profil. Textes des niveaux : LADDER (LevelQuestionnaireUi.kt).
from kit import *

PHOTOS = {"Débutant": "bg_vague_petite_on", "Intermédiaire": "bg_vague_petite_side", "Confirmé": "bg_vague_petite_off",
          "Avancé": "bg_vague_grosse_off", "Expert": "bg_vague_massive_off"}
URI = {n: app_image(f, 640) for n, f in PHOTOS.items()}

CSS = """
.photo{position:relative;background-color:#5b93ab;background-repeat:no-repeat;background-position:center bottom;background-size:cover;flex:none}
.photo i{position:absolute;right:6px;top:5px;font-style:normal;font-size:10px;font-weight:700;padding:1px 6px;border-radius:8px;border:1px dashed #ffffffaa;color:#fff;text-shadow:0 1px 2px #000}
.xp{height:9px;border-radius:5px;background:#ffffff1f;overflow:hidden}.xp b{display:block;height:100%;width:78%;background:linear-gradient(90deg,#8FD8FF,#6FD3A5)}
.acquis p{font-size:15px;font-weight:700;line-height:1.25}
.avenir p{font-size:13px;font-weight:500;color:#9fb0bb;line-height:1.3}
.niv{overflow:hidden}.niv .txt{padding:8px 14px 10px}.niv .txt p+p{margin-top:3px}
.niv h3{position:absolute;left:12px;bottom:6px;font-size:21px;font-weight:800;text-shadow:0 1px 4px #000c}
.badge{position:absolute;right:8px;bottom:8px;font-size:12px;font-weight:700;background:#062235e6;border:1px solid #4fb8cc;border-radius:10px;padding:2px 8px}
.travail{margin-top:8px;border-top:1px solid #ffffff1f;padding-top:7px}
.travail b{display:block;font-size:12px;color:#8FD8FF;font-weight:700}.travail span{font-size:13px;font-weight:500;line-height:1.3;display:block}
.mini{flex:1;overflow:hidden;display:flex;align-items:center;gap:7px;height:46px;font-size:14px;font-weight:700;padding-right:4px}
.mini .photo{width:40px;height:100%}.mini svg{margin-left:auto}
.col{flex:1;min-width:0;overflow:hidden;display:flex;flex-direction:column}
.col .txt{padding:8px 8px 10px}.col h3{font-size:16px;font-weight:800;margin-bottom:6px;white-space:nowrap}
.col p{font-size:12.5px;line-height:1.28;margin-top:5px}.col p.fort{font-weight:700;color:#fff}.col p.faible{color:#9fb0bb;font-size:12px}
"""

def photo(n, h, extra="", tag=True):
    return f'<div class="photo" style="height:{h}px;background-image:url({URI[n]})">{"<i>photo</i>" if tag else ""}{extra}</div>'

def tete():
    return ('<div class="carte" style="padding:10px 14px 11px"><div class="lab" style="margin:0">Ton niveau</div>'
            '<div style="font-size:34px;font-weight:800;line-height:1.15;margin-bottom:6px">Avancé +</div><div class="xp"><b></b></div>'
            f'<div class="a" style="display:flex;align-items:center;gap:4px;margin-top:9px;font-size:14px;font-weight:700">Comment ça marche ?{ic("bas",16,ep=2)}</div></div>')

def mini(n):
    return f'<div class="carte mini">{photo(n,46,tag=False).replace("height:46px;","width:40px;height:46px;")}{n}{ic("bas",16,"#9fb0bb",2)}</div>'

def bouton(t="Refaire le questionnaire"):
    return f'<div class="bas"><div class="bouton choisi">{t}</div></div>'

def variante_a():
    c = entete("Profil") + '<div class="pile">' + tete() + '<div class="lab" style="margin-top:2px">Comparer les niveaux</div>'
    c += '<div class="seg" style="gap:8px">' + mini("Débutant") + mini("Intermédiaire") + '</div>'
    c += ('<div class="carte niv">' + photo("Confirmé", 52, '<h3>Confirmé</h3>') +
          '<div class="txt acquis"><p>Tu es autonome et tu localises la vague seul.</p><p>Ton take-off est solide, tu passes la barre sans souci.</p></div></div>')
    c += ('<div class="carte niv" style="border:2px solid #4fb8cc">' + photo("Avancé", 62, '<h3>Avancé</h3><span class="badge">Ton niveau</span>') +
          '<div class="txt acquis"><p>Tu lis la vague : tes replacements sont naturels.</p><p>Tes manœuvres simples sont maîtrisées.</p>'
          '<div class="travail"><b>À travailler</b><span>manœuvres de pro régulières · chercher l\'endroit critique de la vague</span></div>'
          '<div class="travail"><b>Pour la marche d\'après</b><span>Toutes les manœuvres acquises, avec puissance et style.</span></div></div></div>')
    c += ('<div class="carte niv">' + photo("Expert", 46, '<h3>Expert</h3>') +
          '<div class="txt avenir"><p>Toutes les manœuvres sont acquises.</p><p>Le gros, le creux, le tube : pas de limite. Tu surfes aussi quand c\'est pourri.</p></div></div>')
    return ecran("niveaux-a", "A · Toi et tes voisins, l'un sous l'autre", c + '</div>' + bouton())

def colonne(n, titre, cls, lignes, mien=False):
    b = 'border:2px solid #4fb8cc' if mien else ''
    return (f'<div class="carte col" style="{b}">' + photo(n, 104) + f'<div class="txt"><h3>{titre}</h3>' +
            "".join(f'<p class="{cls}">{l}</p>' for l in lignes) + '</div></div>')

def variante_b():
    c = entete("Profil") + '<div class="pile">' + tete() + '<div class="lab" style="margin-top:2px">Comparer les niveaux</div>'
    c += '<div style="display:flex;gap:6px;align-items:stretch">'
    c += colonne("Confirmé", "Confirmé", "fort", ["Tu es autonome et tu localises la vague seul.", "Ton take-off est solide, tu passes la barre sans souci."])
    c += colonne("Avancé", "Avancé", "fort", ["Tu lis la vague : tes replacements sont naturels.", "Tes manœuvres simples sont maîtrisées."], True)
    c += colonne("Expert", "Expert", "faible", ["Toutes les manœuvres sont acquises.", "Le gros, le creux, le tube : pas de limite.", "Tu surfes aussi quand c'est pourri."])
    c += '</div>'
    c += ('<div class="carte" style="padding:4px 14px 12px"><div class="travail" style="border:0"><b>À travailler</b><span style="font-size:15px">manœuvres de pro régulières · chercher l\'endroit critique de la vague</span></div>'
          '<div class="travail"><b>Pour la marche d\'après</b><span style="font-size:15px">Toutes les manœuvres acquises, avec puissance et style.</span></div></div>')
    c += '<div class="seg" style="gap:8px">' + mini("Débutant") + mini("Intermédiaire") + '</div>'
    return ecran("niveaux-b", "B · Trois colonnes côte à côte", c + '</div>' + bouton())

def sans_profil():
    c = entete("Profil") + '<div class="pile">'
    c += ('<div class="carte" style="padding:14px"><div style="font-size:19px;font-weight:700">Tes notes, à ta mesure</div>'
          '<p class="g" style="font-size:15px;line-height:1.35;margin-top:4px">Dis-nous quelle vague tu cherches : les notes et le « trop gros » deviennent les tiens. Ça prend une minute.</p></div>')
    c += f'<div class="carte ligne" style="min-height:44px;padding:6px 14px;font-size:16px">Comment ça marche ?<span class="d">{ic("bas",18,ep=2)}</span></div>'
    c += '<div class="lab" style="margin-top:2px">Les niveaux</div>'
    for n in PHOTOS:
        c += f'<div class="carte niv">{photo(n, 84, f"<h3>{n}</h3>")}</div>'
    return ecran("niveaux-vide", "Profil jamais renseigné", c + '</div>' + bouton("Trouver mon niveau"))

def ecrans():
    return variante_a() + variante_b() + sans_profil()
