"""Tableau des coefficients de houle par pic, calculé avec SWAN pour toutes les houles du large possibles.

  python3 swan_tableau.py calcul <bathy.tif> <swan.exe> <pics.json> <direction> <sortie.json>
      lance SWAN pour une direction, toutes les périodes et les deux tailles de houle (une minute environ par calcul)
  python3 swan_tableau.py assembler <dossier des sorties> <tableau.json> <graphique.png>

Les fonds bougent peu à l'échelle de la zone (la fosse, la pente) : le tableau se calcule une fois, puis l'appli n'a plus qu'à
multiplier la houle du large prévue par le coefficient du pic. Les bancs de sable du moment n'y sont pas (carte à 100 m).
"""
import sys, os, json, glob, subprocess, time
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import swan_essai

PERIODES = [8, 10, 12, 14, 16, 18]
TAILLES = [1.0, 2.5]

def calcul(tif, exe, pics, ddir, out):
    rec = []
    cas = os.environ.get("SWAN_CAS", "")      # essai : seulement certains cas « période:taille », séparés par des virgules
    cas = {(int(c.split(":")[0]), float(c.split(":")[1])) for c in cas.split(",") if c}
    for hs in TAILLES:
        for tp in PERIODES:
            if cas and (tp, hs) not in cas: continue
            d = f"run_{ddir}_{tp}_{hs}"
            nd = os.environ.get("SWAN_NEST_DIR")     # calcul imbriqué : bords donnés par le grand calcul du golfe
            if nd:
                zone = os.path.splitext(os.path.basename(tif))[0]
                os.environ["SWAN_NEST"] = os.path.join(nd, f"{ddir}_{tp}_{hs}", f"{zone}.nest")
                if not os.path.exists(os.environ["SWAN_NEST"]):
                    print("bord manquant :", os.environ["SWAN_NEST"]); continue
            swan_essai.prepare(tif, d, str(hs), str(tp), str(ddir), pics)
            t = time.time()
            subprocess.run([exe], cwd=d, stdout=open(os.path.join(d, "swan.log"), "w"), stderr=subprocess.STDOUT)
            names = json.load(open(os.path.join(d, "points_noms.json")))
            lines = open(os.path.join(d, "points.tab")).read().split("\n") if os.path.exists(os.path.join(d, "points.tab")) else []
            ok = 0
            for (name, want, dist), line in zip(names, lines):
                v = line.split()
                if len(v) < 6: continue
                h = float(v[3])
                rec.append({"dir": ddir, "tp": tp, "hs": hs, "pic": name, "fond": want, "a_m": dist, "lon": float(v[0]), "lat": float(v[1]),
                            "hs_bord": h, "coef": round(h / hs, 3), "tp_bord": float(v[4]), "dir_bord": float(v[5])})
                ok += 1
                if os.environ.get("SWAN_AFFICHER") and want == 6.0:
                    print(f"  {name} {float(v[1]):.4f} {float(v[0]):.4f} coef {h / hs:.2f}")
            print(f"dir {ddir} tp {tp} hs {hs} : {ok} points, {time.time() - t:.0f} s", flush=True)
            # Garder les messages d'erreur ou d'alerte de SWAN (fichier PRINT) pour comprendre un calcul raté.
            pr = os.path.join(d, "PRINT")
            if os.path.exists(pr):
                msgs = [l.rstrip() for l in open(pr, errors="replace") if any(k in l for k in ("rror", "arning", "SEVERE", "accuracy OK", "iteration"))]
                os.makedirs(os.path.dirname(out) or ".", exist_ok=True)
                with open(out.replace(".json", "_journal.txt"), "a") as f:
                    tail = [l.rstrip() for l in open(pr, errors="replace")][-12:]
                    vals = [float(l.split()[3]) for l in lines if len(l.split()) >= 6]
                    f.write(f"== dir {ddir} tp {tp} hs {hs} : Hs aux points min {min(vals, default=-1):.2f} max {max(vals, default=-1):.2f}\n"
                            + "\n".join(msgs[-25:]) + "\n-- fin de PRINT --\n" + "\n".join(tail) + "\n")
    os.makedirs(os.path.dirname(out) or ".", exist_ok=True)
    json.dump(rec, open(out, "w"), ensure_ascii=False)

def assembler(src, out, png):
    rec = [r for f in sorted(glob.glob(os.path.join(src, "**", "*.json"), recursive=True)) for r in json.load(open(f))]
    dirs = sorted({r["dir"] for r in rec}); pics = []
    for r in rec:
        if r["pic"] not in pics: pics.append(r["pic"])
    tab = {"methode": "SWAN 41.x stationnaire, carte des fonds Shom HOMONIM 100 m (Licence Ouverte 2.0), houle JONSWAP, étalement 20°",
           "fond_m": 6, "directions": dirs, "periodes": PERIODES, "tailles": TAILLES, "pics": {}}
    for p in pics:
        mine = [r for r in rec if r["pic"] == p and r["fond"] == 6.0]
        if not mine: continue
        grid = {f"{hs}": [[next((r["coef"] for r in mine if r["dir"] == d and r["tp"] == tp and r["hs"] == hs), None) for tp in PERIODES] for d in dirs]
                for hs in TAILLES}
        tab["pics"][p] = {"lat": mine[0]["lat"], "lon": mine[0]["lon"], "a_m_de_la_plage": mine[0]["a_m"], "coef": grid}
    json.dump(tab, open(out, "w"), ensure_ascii=False, indent=1)
    print(len(rec), "relevés,", len(tab["pics"]), "pics,", len(dirs), "directions")
    import matplotlib; matplotlib.use("Agg"); import matplotlib.pyplot as plt
    fig, axs = plt.subplots(1, 2, figsize=(13, 6), dpi=130, sharey=True)
    for ax, tp in zip(axs, (10, 14)):
        j = PERIODES.index(tp)
        for p, v in tab["pics"].items():
            ax.plot(dirs, [row[j] for row in v["coef"]["2.5"]], marker="o", ms=3, label=p.split(" ", 1)[-1] if p != "Labenne" else p)
        ax.set_title(f"houle de 2,5 m, {tp} s"); ax.set_xlabel("direction d'où vient la houle (°)"); ax.grid(alpha=0.3)
    axs[0].set_ylabel("coefficient au bord (6 m de fond)"); axs[1].legend(fontsize=7, ncol=2)
    plt.savefig(png, bbox_inches="tight")

if __name__ == "__main__":
    if sys.argv[1] == "calcul": calcul(sys.argv[2], sys.argv[3], sys.argv[4], int(sys.argv[5]), sys.argv[6])
    else: assembler(sys.argv[2], sys.argv[3], sys.argv[4])
