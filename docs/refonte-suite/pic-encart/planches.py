# Assemble les captures en planches : python3 planches.py <dossier des captures>
import sys, pathlib
from PIL import Image, ImageDraw, ImageFont
ici = pathlib.Path(__file__).parent; cap = pathlib.Path(sys.argv[1])
font = ImageFont.truetype('DejaVuSans-Bold.ttf', 30)
def planche(nom, vues, haut=None):
    for w in (412, 360):
        ims = []
        for f, titre in vues:
            im = Image.open(cap / f'{f}-{w}.png').convert('RGB')
            if haut: im = im.crop((0, haut[0], im.width, haut[1]))
            c = Image.new('RGB', (im.width, im.height + 56), 'white'); c.paste(im, (0, 56))
            ImageDraw.Draw(c).text((8, 10), titre, font=font, fill='black'); ims.append(c)
        out = Image.new('RGB', (sum(i.width for i in ims) + 24 * (len(ims) - 1), max(i.height for i in ims)), 'white')
        x = 0
        for i in ims: out.paste(i, (x, 0)); x += i.width + 24
        out.save(ici / f'{nom}-{w}.png', optimize=True)
planche('avant-apres', [('avant', "Aujourd'hui"), ('apres', 'Avec le pic'), ('apres-touche', 'Pic touché'), ('etoile', 'Carnet > Mon matériel')])
# les cas : du haut de l'encart au début de la scène
planche('cas-1', [('baisse', 'Houle en baisse : rien'), ('baisse-mot', 'Variante « En baisse »'), ('bientot', 'Pic dans 2 h')], (452, 590))
planche('cas-2', [('long-avant', "Texte long, aujourd'hui"), ('long', 'Texte long, avec le pic')], (452, 590))
