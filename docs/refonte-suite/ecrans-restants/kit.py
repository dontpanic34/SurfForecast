# Style commun des maquettes « écrans restants » (repris de docs/refonte/LISEZMOI.md, branche claude/refonte).
import base64, io, subprocess
from PIL import Image

REF = "origin/claude/refonte"

def lire(chemin, ref=REF):
    return subprocess.run(["git", "show", f"{ref}:{chemin}"], capture_output=True, check=True).stdout

def uri(donnees, type_):
    return f"data:{type_};base64," + base64.b64encode(donnees).decode()

def image(donnees, largeur, boite=None, qualite=80):
    im = Image.open(io.BytesIO(donnees))
    if boite:
        w, h = im.size
        im = im.crop((int(boite[0]*w), int(boite[1]*h), int(boite[2]*w), int(boite[3]*h)))
    im.thumbnail((largeur, 3000))
    s = io.BytesIO(); im.save(s, "WEBP", quality=qualite)
    return uri(s.getvalue(), "image/webp")

def app_image(nom, largeur=780):
    return image(lire(f"shared/src/commonMain/composeResources/drawable/{nom}.webp"), largeur)

def polices():
    css = ""
    for poids, nom in ((400, "400Regular"), (500, "500Medium"), (700, "700Bold"), (800, "800ExtraBold")):
        d = lire(f"docs/refonte/assets/polices/Barlow_{nom}.ttf")
        css += f"@font-face{{font-family:Barlow;font-weight:{poids};src:url({uri(d,'font/ttf')})}}"
    return css

TRAITS = {
 "gauche": '<path d="M15 5l-7 7 7 7"/>', "droite": '<path d="M9 5l7 7-7 7"/>',
 "bas": '<path d="M5 9l7 7 7-7"/>', "haut": '<path d="M5 15l7-7 7 7"/>',
 "x": '<path d="M6 6l12 12M18 6L6 18"/>', "coche": '<path d="M4 12.5l5 5L20 6.5"/>',
 "loupe": '<circle cx="10" cy="10" r="6.5"/><path d="M15 15l6 6"/>',
 "couches": '<path d="M12 3l9 4.5-9 4.5-9-4.5zM3 12l9 4.5 9-4.5M3 16.5l9 4.5 9-4.5"/>',
 "horloge": '<circle cx="12" cy="12" r="9.5"/><path d="M12 7v5l3.5 2"/>',
 "code": '<path d="M8 7l-5 5 5 5M16 7l5 5-5 5"/>',
 "widget": '<rect x="3" y="3" width="8" height="8" rx="2"/><rect x="13" y="3" width="8" height="8" rx="2"/><rect x="3" y="13" width="8" height="8" rx="2"/><path d="M17 13.5v7M13.5 17h7"/>',
 "info": '<circle cx="12" cy="12" r="9.5"/><path d="M12 11v6M12 7.5v.2"/>',
 "vague": '<path d="M3 17c1-7 6-11 12-10-3 .5-4 4-1 5.5s5 1 7-.5M3 20.5c2-1.5 3.500-1.5 5.5 0s3.500 1.5 5.5 0 3.500-1.5 5.500 0"/>',
 "vent": '<path d="M3 8h11a2.5 2.5 0 1 0-2.5-2.5M3 12h15a2.5 2.5 0 1 1-2.500 2.500M3 16h7a2 2 0 1 1-2 2"/>',
 "nuage": '<path d="M7 18a4 4 0 0 1-.5-8 6 6 0 0 1 11.500 1.5 3.300 3.300 0 0 1-1 6.500z"/>',
 "reglage": '<path d="M4 7h10M18 7h2M4 17h2M10 17h10"/><circle cx="16" cy="7" r="2"/><circle cx="8" cy="17" r="2"/>',
 "alerte": '<path d="M12 4l9.500 16h-19zM12 10v4.500M12 17.500v.1"/>',
 "gear": '<circle cx="12" cy="12" r="3"/><path d="M12 2.500v3M12 18.500v3M2.500 12h3M18.500 12h3M5.300 5.300l2.100 2.100M16.600 16.600l2.100 2.100M5.300 18.700l2.100-2.100M16.600 7.400l2.100-2.100"/><circle cx="12" cy="12" r="6.500"/>',
 "ou": '<path d="M16 2.500a3.500 3.500 0 0 1 3.500 3.500c0 2.500-3.500 6-3.500 6s-3.500-3.500-3.500-6A3.500 3.500 0 0 1 16 2.500zM3 16c1.500-4 5-6.500 8-6-2.500 1-3 3.500-.5 4.500s4.500 1.500 7 .5M3 20c2-1.500 3.500-1.500 5.500 0s3.500 1.500 5.500 0 3.500-1.500 5.500 0"/>',
 "carnet": '<rect x="4" y="3" width="14" height="18" rx="2"/><path d="M8 7.500h6M8 11h4M12 18l1-3 7-7 2 2-7 7z"/>',
 "theme": '<path d="M13 3a9 9 0 0 1 0 18zM13 7a5 5 0 0 0 0 10M3 12h2.500M5 6l2 2M5 18l2-2"/>',
 "actualiser": '<path d="M20 12a8 8 0 1 1-2.500-5.800M20 3v4.500h-4.500"/>',
 "plein": '<path d="M4 9V4h5M15 4h5v5M20 15v5h-5M9 20H4v-5"/>',
}

def ic(nom, t=22, c="currentColor", ep=1.6, style=""):
    return (f'<svg width="{t}" height="{t}" viewBox="0 0 24 24" fill="none" stroke="{c}" stroke-width="{ep}" '
            f'stroke-linecap="round" stroke-linejoin="round" style="flex:none;{style}">{TRAITS[nom]}</svg>')

def entete(titre):
    return (f'<header>{ic("gauche",26,ep=2.2)}<h1>{titre}</h1>{ic("x",22,ep=2.2)}</header>')

def ecran(ident, titre, corps, classes=""):
    return f'<figure><figcaption>{titre}</figcaption><div class="tel {classes}" id="{ident}">{corps}</div></figure>'
