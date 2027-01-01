# Planches d'ensemble : assemble les captures côte à côte (captures/planche-*.png).
from PIL import Image, ImageDraw
import glob, os
GROUPES = {"1-niveaux": ["niveaux-a", "niveaux-b", "niveaux-vide"], "2-planche": ["planche-a", "planche-b"],
           "3-reglages": ["reg-plus", "reg-sources-auto", "reg-sources-court", "reg-sources-manuel", "reg-historique"],
           "3-reglages-suite": ["reg-langue", "reg-widget", "reg-appli", "reg-comprendre", "reg-chapitre", "reg-lecon"],
           "4-clair": ["clair-a", "clair-b"]}
for nom, ids in GROUPES.items():
    ids = [i for i in ids if os.path.exists(f"captures/{i}.png")]
    if not ids:
        continue
    ims = [Image.open(f"captures/{i}.png").convert("RGB").resize((390, 844), Image.LANCZOS) for i in ids]
    c = Image.new("RGB", (len(ims) * 402 + 12, 868), "#3a4348")
    for n, im in enumerate(ims):
        c.paste(im, (12 + n * 402, 12))
    c.save(f"captures/planche-{nom}.png", optimize=True)
    print(nom, len(ids))
