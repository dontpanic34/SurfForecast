"""Lit les pages temps réel CANDHIS (Cerema, licence Etalab 2.0) enregistrées en HTML et apparie Anglet et Saint-Jean-de-Luz.
  python3 bouees.py <dossier des pages> <sortie.json>"""
import re, json, sys
def lire(c):
    t = open(f"{sys.argv[1]}/{c}.html", encoding="utf8").read(); o = {}
    for i, k in ((0, "h"), (1, "t"), (2, "d"), (3, "e")):
        s = re.search(r"arrDataPHP\[%d\] = eval\('(.*?)'\);" % i, t).group(1)
        for m in re.finditer(r'\["(\d{4}-\d\d-\d\d \d\d:\d\d)",(-?[\d.]+)', s): o.setdefault(m[1], {})[k] = float(m[2])
    return {a: b for a, b in o.items() if len(b) == 4}
A, B = lire("06402"), lire("06403"); C = sorted(set(A) & set(B)); json.dump([[t, A[t], B[t]] for t in C], open(sys.argv[2], "w"))
import statistics as st
print(len(A), len(B), len(C), C[0], C[-1]); print("Hs Anglet", min(A[t]["h"] for t in C), max(A[t]["h"] for t in C)); r = [B[t]["h"] / A[t]["h"] for t in C]; print("SJL/Anglet mesuré médiane", st.median(r), sorted(r)[len(r) // 10], sorted(r)[9 * len(r) // 10])
import collections; print("direction Anglet", sorted(collections.Counter(int(A[t]["d"] // 10 * 10) for t in C).items())); print("période", sorted(collections.Counter(int(A[t]["t"]) for t in C).items()))
