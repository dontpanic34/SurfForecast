"""Contrôle indépendant de l'ombre des digues : équation de pente douce (Berkhoff), qui calcule vraiment la diffraction,
avec déferlement de Dally pour houle irrégulière. Maille de 5 m, Lambert 93, zone du port de Capbreton.
  python3 pente_douce.py <mosaique z1.npz> <fonds.npz> <tp> <hs au bord ouest> <direction moyenne au bord ouest> <etalement deg> <niveau> <sortie.npz>
Houle : somme de 5 périodes (JONSWAP) et de directions tous les 6 degrés. Bords : couches absorbantes ; plage : absorption sous 0,5 m d'eau."""
import sys, os, math, numpy as np, scipy.sparse as sp, scipy.sparse.linalg as sl
from scipy import ndimage as nd
from pyproj import Transformer
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import json
g = 9.81
def onde(T, h):
    w = 2 * math.pi / T; k = np.full(h.shape, w * w / g) / np.sqrt(np.tanh(w * w / g * h))
    for _ in range(40): k = w * w / (g * np.tanh(k * h))
    c = w / k; n = .5 * (1 + 2 * k * h / np.sinh(np.minimum(2 * k * h, 500))); return k, c, n * c
def dist(X, Y, P):
    d = np.full(X.shape, 1e9)
    for (ax, ay), (bx, by) in zip(P[:-1], P[1:]):
        u = np.clip(((X - ax) * (bx - ax) + (Y - ay) * (by - ay)) / ((bx - ax) ** 2 + (by - ay) ** 2), 0, 1); d = np.minimum(d, np.hypot(X - ax - u * (bx - ax), Y - ay - u * (by - ay)))
    return d
def main():
    TP, HS0, DM, ET, NIV = map(float, sys.argv[3:8]); dx = 5.
    x = np.arange(340700, 341600, dx); y = np.arange(6293000, 6295600, dx); X, Y = np.meshgrid(x, y)
    t = Transformer.from_crs(2154, 4326, always_xy=True); lo, la = t.transform(X, Y); F = np.load(sys.argv[2])
    z = nd.map_coordinates(F["z"], [(la - F["lat"][0]) / (F["lat"][1] - F["lat"][0]), (lo - F["lon"][0]) / (F["lon"][1] - F["lon"][0])], order=1)
    O = json.load(open(os.path.dirname(os.path.abspath(__file__)) + "/ouvrages.json"))["z1"]
    D = [(v["l"], dist(X, Y, v["p"])) for v in O.values()]; q = np.min([d - l / 2 for l, d in D], axis=0)
    from scipy.interpolate import griddata
    zs = z.copy(); trou = q < 15; b = (q >= 15) & (q < 45); zs[trou] = griddata(np.argwhere(b), z[b], np.argwhere(trou), "linear", fill_value=0.)
    # profondeur du bord ouest ramenée à une valeur constante dans la couche absorbante d'entrée
    rot = math.degrees(math.atan2(t.transform(341200, 6294200 + 1000)[0] - t.transform(341200, 6294200)[0], .009))   # convergence des méridiens
    fr = np.array([.8, .92, 1., 1.12, 1.3]) / TP; s = np.where(fr < 1 / TP, .07, .09); S = fr ** -5. * np.exp(-1.25 * (TP * fr) ** -4.) * 3.3 ** np.exp(-(fr * TP - 1) ** 2 / 2 / s ** 2); wf = S * np.gradient(fr); wf /= wf.sum()
    an = np.arange(-42, 43, 6.); wa = np.exp(-.5 * (an / ET) ** 2); wa /= wa.sum(); RES = {}
    for nom, zz in (("avec", np.where(q <= 0, 6., z)), ("sans", zs)):
        h = NIV - zz; eau = h > .15; h = np.maximum(h, .15); h = np.minimum(h, 60); W = np.zeros(h.shape); N = h.size; ny, nx = h.shape; I = np.arange(N).reshape(ny, nx)
        epL = 30; sg = np.zeros(h.shape)          # couches absorbantes nord, sud, ouest
        r = np.maximum.reduce([(epL - np.arange(nx))[None, :].repeat(ny, 0), (epL * 1. - np.arange(ny))[:, None].repeat(nx, 1), (np.arange(ny) - (ny - 1 - epL))[:, None].repeat(nx, 1)]) / epL; r = np.clip(r, 0, 1)
        for it in range(4):
            E = np.zeros(h.shape)
            for f, p in zip(fr, wf):
                k, c, cg = onde(1 / f, h); w = 2 * math.pi * f; A = np.where(eau, c * cg, 0.)
                fe = 2 * A[:, 1:] * A[:, :-1] / np.maximum(A[:, 1:] + A[:, :-1], 1e-9); fn = 2 * A[1:] * A[:-1] / np.maximum(A[1:] + A[:-1], 1e-9)
                am = W * cg + 2.5 * w * r ** 3 * .35 + np.where(h < .5, .25 * w, 0)
                diag = k ** 2 * c * cg + 1j * w * am; dg = np.where(eau, diag * dx * dx, 1.).astype(complex)
                dg[:, 1:] -= fe; dg[:, :-1] -= fe; dg[1:] -= fn; dg[:-1] -= fn; dg = np.where(eau, dg, 1.)
                M = sp.csc_matrix(sp.coo_matrix((np.concatenate([dg.ravel(), fe.ravel(), fe.ravel(), fn.ravel(), fn.ravel()]), (np.concatenate([I.ravel(), I[:, 1:].ravel(), I[:, :-1].ravel(), I[1:].ravel(), I[:-1].ravel()]), np.concatenate([I.ravel(), I[:, :-1].ravel(), I[:, 1:].ravel(), I[:-1].ravel(), I[1:].ravel()]))), shape=(N, N)))
                lu = sl.splu(M, permc_spec="MMD_AT_PLUS_A", options=dict(SymmetricMode=True), diag_pivot_thresh=.01); js = epL + 1
                for a, pa in zip(an, wa):
                    th = math.radians(270 - (DM + a) + rot)            # direction de propagation, repère mathématique
                    ph = np.concatenate([[0], np.cumsum(.5 * (k[1:, js] + k[:-1, js]) * dx)]) * math.sin(th)
                    s0 = np.zeros((ny, nx), complex); s0[:, js] = -2j * (c * cg * k)[:, js] * math.cos(th) * np.exp(1j * ph) * dx * np.sqrt(np.median(cg[:, js]) / cg[:, js]) * (r[:, js + 5] <= 0)
                    u = lu.solve(s0.ravel()).reshape(ny, nx); E += p * pa * np.abs(u) ** 2
            Hs = HS0 * np.sqrt(E) * eau; W = .5 * W + .5 * np.where((Hs > .42 * h) & eau, .15 / h * (1 - (.42 * h / np.maximum(Hs, 1e-3)) ** 2), 0)
            m = (r <= 0); print(nom, it, "Hs bord ouest", round(float(np.median(Hs[60:-60, epL + 6])), 2), "max", round(float(Hs[m].max()), 2), flush=True)
        RES[nom] = Hs.astype("float32")
    np.savez_compressed(sys.argv[8], x=x, y=y, h=(NIV - z).astype("float32"), **RES)
main()
