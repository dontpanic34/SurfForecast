"""Écrit PeakCoefficientsData.kt (tableau SWAN compact embarqué dans l'appli) à partir de data/swan/aquitaine/coefficients.json.

  python3 coefs_kotlin.py <coefficients.json> <PeakCoefficientsData.kt>

Pour chaque point de côte (tous les 500 m) : latitude, longitude, direction du large, et le coefficient à 6 m de fond
pour chaque taille (1 m puis 2,5 m), direction et période, en centièmes écrits sur 2 chiffres hexadécimaux (0 à 2,55).
"""
import sys, json

def main(src, out):
    d = json.load(open(src))
    pts = [p for p in d["points"] if "c6" in p]
    H = [f"{h}" for h in d["tailles"]]
    vals = []
    for p in pts:
        s = ""
        for h in H:
            for row in p["c6"][h]:
                for v in row:
                    s += "%02x" % max(0, min(255, round((v if v is not None else 0) * 100)))
        vals.append(s)
    per = 100
    chunks = ["".join(vals[i:i + per]) for i in range(0, len(vals), per)]
    L = []
    L.append("package com.surfcast.surfforecast\n")
    L.append("// Fichier généré par scripts/houle/coefs_kotlin.py à partir de data/swan/aquitaine/coefficients.json : ne pas modifier à la main.")
    L.append("// Calcul SWAN (université de Delft), carte des fonds Shom HOMONIM 100 m (Licence Ouverte 2.0).\n")
    L.append("internal object PeakCoefficientsData {")
    L.append(f"    val directions = intArrayOf({', '.join(str(x) for x in d['directions'])})")
    L.append(f"    val periods = intArrayOf({', '.join(str(x) for x in d['periodes'])})")
    L.append(f"    val sizes = doubleArrayOf({', '.join(str(x) for x in d['tailles'])})")
    def arr(kind, xs, fmt):
        out = []
        for i in range(0, len(xs), 12):
            out.append("        " + ", ".join(fmt(x) for x in xs[i:i + 12]) + ",")
        return f"    val {kind} = {'doubleArrayOf' if fmt is not str else 'intArrayOf'}(\n" + "\n".join(out) + "\n    )"
    L.append(arr("lat", [p["lat"] for p in pts], lambda x: repr(float(x))))
    L.append(arr("lon", [p["lon"] for p in pts], lambda x: repr(float(x))))
    L.append(arr("large", [p["large"] for p in pts], str))
    L.append("    /** Les coefficients, un bloc de " + str(len(H) * len(d["directions"]) * len(d["periodes"]) * 2) + " caractères par point. */")
    L.append("    val coefs: List<String> = listOf(")
    for c in chunks:
        L.append(f'        "{c}",')
    L.append("    )")
    L.append("}")
    open(out, "w").write("\n".join(L) + "\n")
    print(len(pts), "points,", len(chunks), "morceaux,", max(len(c) for c in chunks), "caractères au plus")

if __name__ == "__main__":
    main(*sys.argv[1:3])
