"""Assemble les calculs SWAN de toute la côte aquitaine en un seul tableau de coefficients par point de côte (tous les 500 m).

  python3 swan_aquitaine.py <dossier des relevés> <points.json> <coefficients.json> <carte.png>

Pour chaque point : sa position, la direction du large, le spot connu le plus proche, et ses coefficients (houle au bord / houle
du large) à 6 m et à 10 m de fond, pour chaque direction, période et taille de houle calculées. Une case vide (null) veut dire que
SWAN n'a rien rendu pour ce point (point à terre dans la grille, par exemple).
"""
import sys, os, json, glob, math

def main(src, pts_json, out, png):
    files = sorted(glob.glob(os.path.join(src, "**", "*.json"), recursive=True))
    # Les zones de vérification (V…) ne vont pas dans le tableau : on les compare aux zones principales.
    verif = [r for f in files if os.path.basename(f).startswith("V") for r in json.load(open(f))]
    rec = [r for f in files if not os.path.basename(f).startswith("V") for r in json.load(open(f))]
    pts = json.load(open(pts_json))
    # Relance partielle (quelques zones ou quelques directions) : le tableau existant complète les cases non recalculées.
    ancien = json.load(open(out)) if os.path.exists(out) else None
    dirs = sorted({r["dir"] for r in rec} | set(ancien["directions"] if ancien else []))
    tps = sorted({r["tp"] for r in rec} | set(ancien["periodes"] if ancien else []))
    hss = sorted({r["hs"] for r in rec} | set(ancien["tailles"] if ancien else []))
    by = {}
    first = {}
    for r in rec:
        by[(r["pic"], r["fond"], r["dir"], r["tp"], r["hs"])] = r
        first.setdefault((r["pic"], r["fond"]), r)
    res = {"methode": "SWAN stationnaire (université de Delft), carte des fonds Shom HOMONIM 100 m (Licence Ouverte 2.0), "
                      "houle JONSWAP étalée sur 20°, entrée par les bords ouest, nord et sud du domaine",
           "directions": dirs, "periodes": tps, "tailles": hss, "points": []}
    for p in pts:
        q = dict(p)
        for fond, key in ((6.0, "c6"), (10.0, "c10")):
            ex = first.get((p["id"], fond))
            if ex is None: continue
            q[key + "_pos"] = [ex["lat"], ex["lon"], ex["a_m"]]
            q[key] = {f"{h}": [[(by.get((p["id"], fond, d, t, h)) or {}).get("coef") for t in tps] for d in dirs] for h in hss}
        res["points"].append(q)
    if ancien:
        old = {q["id"]: q for q in ancien.get("points", [])}
        od, ot, oh = ancien["directions"], ancien["periodes"], ancien["tailles"]
        cases = 0
        for q in res["points"]:
            o = old.get(q["id"])
            if not o: continue
            for key in ("c6", "c10"):
                if key not in o: continue
                if key not in q:
                    q[key + "_pos"] = o.get(key + "_pos")
                    q[key] = {f"{h}": [[None for t in tps] for d in dirs] for h in hss}
                for h in hss:
                    if f"{h}" not in o[key] or h not in oh: continue
                    for a, d in enumerate(dirs):
                        for b, t in enumerate(tps):
                            if q[key][f"{h}"][a][b] is None and d in od and t in ot:
                                v = o[key][f"{h}"][od.index(d)][ot.index(t)]
                                if v is not None: q[key][f"{h}"][a][b] = v; cases += 1
        print(cases, "cases reprises du tableau existant")
    json.dump(res, open(out, "w"), ensure_ascii=False, separators=(",", ":"))
    ok = sum(1 for q in res["points"] if "c6" in q)
    print(len(rec), "relevés ;", ok, "points sur", len(pts), "avec des coefficients à 6 m")
    if verif:
        main = {(r["pic"], r["fond"], r["dir"], r["tp"], r["hs"]): r["coef"] for r in rec}
        comp = [{"point": r["pic"], "lat": r["lat"], "dir": r["dir"], "tp": r["tp"], "hs": r["hs"], "zone_verif": r["coef"],
                 "zone_principale": main.get((r["pic"], r["fond"], r["dir"], r["tp"], r["hs"]))} for r in verif if r["fond"] == 6.0]
        ec = [abs(c["zone_verif"] - c["zone_principale"]) for c in comp if c["zone_principale"] is not None]
        json.dump(comp, open(os.path.join(os.path.dirname(out), "verification.json"), "w"), ensure_ascii=False)
        if ec: print(f"vérification : {len(ec)} comparaisons, écart moyen {sum(ec)/len(ec):.3f}, écart max {max(ec):.3f}")
    import matplotlib; matplotlib.use("Agg"); import matplotlib.pyplot as plt
    cas = [(310, 12), (270, 12), (290, 16)]
    fig, axs = plt.subplots(1, len(cas), figsize=(15, 12), dpi=120, sharey=True)
    spots = {}
    for q in res["points"]:
        if q["a_m_du_spot"] < 700 and (q["spot_proche"] not in spots or q["a_m_du_spot"] < spots[q["spot_proche"]][2]):
            spots[q["spot_proche"]] = (q["lat"], q["lon"], q["a_m_du_spot"])
    sc = None
    for ax, (d, t) in zip(axs, cas):
        if d not in dirs or t not in tps: continue
        i, j = dirs.index(d), tps.index(t)
        xs, ys, cs = [], [], []
        for q in res["points"]:
            v = q.get("c6", {}).get("2.5", [[None]])[i][j] if "c6" in q else None
            if v is None: continue
            xs.append(q["lon"]); ys.append(q["lat"]); cs.append(v)
        sc = ax.scatter(xs, ys, c=cs, cmap="turbo", vmin=0.3, vmax=1.5, s=10)
        for n, (la, lo, _) in spots.items():
            ax.annotate(n, (lo, la), xytext=(-4, 0), textcoords="offset points", ha="right", fontsize=6)
        ax.set_title(f"houle 2,5 m, {t} s, du {d}°"); ax.set_aspect(1 / math.cos(math.radians(44.5))); ax.set_xlim(-1.95, -0.95)
    if sc is not None: fig.colorbar(sc, ax=axs, fraction=0.02, label="coefficient au bord (6 m de fond)")
    plt.savefig(png, bbox_inches="tight")

if __name__ == "__main__":
    main(*sys.argv[1:5])
