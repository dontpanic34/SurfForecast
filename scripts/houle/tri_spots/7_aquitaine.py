"""python3 7_aquitaine.py <dossier travail> : nos coefficients SWAN (PeakCoefficientsData.kt, 6 m de fond) en face de WW3, et les tailles relatives
du nord au sud autour de Capbreton. Écrit swan.json. Ne dit pas lequel des deux calculs a raison."""
import sys, json, importlib, itertools, numpy as np
m = importlib.import_module("5_tri"); km = m.km
tr = sys.argv[1]; P, S, C = m.preparer(tr); W = P.W["WARP"]; sw = m.Swan(); s0 = m.SEUILS["moyen"][0]
i0 = int(km(44.0, -2.6, W["lat"], W["lon"]).argmin()); H0, T0, D0 = W["hs"][:, i0], W["ptp"][:, i0], W["dir"][:, i0]
ok = (D0 >= 235) & (D0 <= 345) & (H0 > .5) & np.isfinite(T0)
print(f"Au large (point à {km(44.0, -2.6, W['lat'][i0], W['lon'][i0]):.1f} km de 44,0 N 2,6 O) : {ok.sum()} heures sur {len(ok)} ; hauteur, centiles 5-50-95 :", np.round(np.percentile(H0[ok], [5, 50, 95]), 1), "; période pic :", np.round(np.percentile(T0[ok], [5, 50, 95]), 1), "; direction :", np.round(np.percentile(D0[ok], [5, 50, 95])))
petit = ok & (H0 < 3)
A = [i for i, s in enumerate(S) if s["region"] in ("Gironde", "Landes", "Pays Basque")]; K = {i: sw.point(S[i]) for i in A}
c = {i: sw.coef(K[i], D0, T0, H0) for i in A if K[i] is not None}
def hw(s, k=0):
    p = next(iter(s["jeux"].values()))[k]
    if p is None: return None
    a = P.serie("WARP", p); return np.where(a[3], a[0], np.nan)
out = {}; L = []
for i, j in C:
    if i in c and j in c and C[i, j]["p"]:
        g = lambda x, y, k: float(np.sqrt(np.nanmean((2 * (x[k] - y[k]) / (x[k] + y[k])) ** 2)))
        e = g(c[i], c[j], ok); L.append((i, j, e, float(C[i, j]["p"]["med"][0]), C[i, j]["km"])); out[f"{i}-{j}"] = e
json.dump(dict(coef={i: float(np.mean(c[i][ok])) for i in c}, paires=out), open(f"{tr}/swan.json", "w"))
v = np.array([(a > s0, b > s0) for _, _, a, b, _ in L])
print(f"\nHauteur, {len(L)} paires de voisins d'Aquitaine, seuil {s0:.0%} : d'accord {np.mean(v[:,0]==v[:,1]):.0%} ; SWAN seul voit une différence {np.mean(v[:,0]&~v[:,1]):.0%} ; WW3 seul {np.mean(~v[:,0]&v[:,1]):.0%}")
print("spots sans point SWAN à moins de 1,5 km :", [S[i]["nom"] for i in A if K[i] is None])
J = json.load(open(f"{tr}/tri.json"))["spots"]
print("\nRegroupés par WW3 mais SWAN voit une hauteur différente (écart SWAN, écart WW3) :")
for i in A:
    r = J[i]["avec"]
    if r is not None and (k := f"{min(i,r)}-{max(i,r)}") in out and out[k] > s0: print(f"  {S[i]['nom']} avec {S[r]['nom']} : {out[k]:.0%} / {C[min(i,r),max(i,r)]['p']['med'][0]:.0%} ; plus gros chez SWAN : {S[i]['nom'] if np.mean(c[i][ok])>np.mean(c[r][ok]) else S[r]['nom']}")
print("\nCapbreton, du nord au sud, taille relative à La Gravière = 1 (médiane des heures) ; WW3 : point retenu, étendue des points de contrôle au même fond ; houles de moins de 3 m au large ; SWAN idem")
N = "Les Casernes;Le Penon;Les Bourdaines;Seignosse;Les Estagnots;Les Culs Nus;La Gravière;Hossegor;La Centrale;La Sud;Notre Dame;L'Estacade;Le Prévent;Santosha;Capbreton;La Piste (VVF);Les Océanides;La Pointe;Labenne Océan".split(";")
I = {s["nom"]: i for i, s in enumerate(S)}; g = hw(S[I["La Gravière"]]); med = lambda x, k: float(np.nanmedian(x[k]))
print("spot ; lat ; km point ; fond ; WW3 ; contrôle min-max ; WW3 <3 m ; WW3 part du large ; SWAN ; SWAN <3 m ; SWAN part du large ; période WW3 ; direction WW3")
for n in N:
    s = S[I[n]]; p = next(iter(s["jeux"].values())); x = hw(s); cc = [med(hw(s, k) / g, ok) for k in (0, 1, 2) if p[k]]; q = c[I[n]] / c[I["La Gravière"]]; a = P.serie("WARP", p[0])
    print(n, s["lat"], round(p[0]["km"], 2), round(p[0]["fond"], 1), f"{med(x/g, ok):.2f}", f"{min(cc):.2f}-{max(cc):.2f}", f"{med(x/g, petit):.2f}", f"{med(x/H0, ok):.2f}", f"{med(q, ok):.2f}", f"{med(q, petit):.2f}", f"{med(c[I[n]], ok):.2f}", f"{np.mean(a[1][ok]):.1f}", f"{np.median(a[2][ok]):.0f}", sep=" ; ")
gg = [med(hw(S[I['La Gravière']], k) / g, ok) for k in (1, 2)]; print("heures <3 m :", int(petit.sum()))
pl = [hw(S[I[n]]) for n in N]; print("Heures où La Gravière est plus grosse (WW3 / SWAN) :", "; ".join(f"{n} {np.nanmean((g > x)[ok]):.0%} / {np.mean((c[I['La Gravière']] > c[I[n]])[ok]):.0%}" for n, x in zip(N, pl) if n != "La Gravière"))
f = {n: next(iter(S[I[n]]["jeux"].values())) for n in N}
print("Autres fonds (10 et 15 m), WW3 / La Gravière au même fond :", "; ".join(f"{n} " + " ".join(f"{med(hw(S[I[n]], k) / hw(S[I['La Gravière']], k), ok):.2f}" for k in (3, 4)) for n in N))
