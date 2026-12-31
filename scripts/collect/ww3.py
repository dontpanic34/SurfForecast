#!/usr/bin/env python3
"""Relève la houle du modèle côtier WAVEWATCH III de Météo-France et du Shom (Licence Ouverte 2.0) devant chaque spot de France.

Les fichiers font environ 200 Mo par façade : on ne lit que la hauteur, la période et la direction (requêtes partielles),
et on ne garde que les points devant les spots (`ww3_points.json`, environ 12 m de fond). Rien de lourd n'est écrit sur le disque.
Écrit `ww3/AAAA-MM-JJ/HHZ.json.gz` : pour les spots, les 6 premières heures de chaque calcul, les plus sûres (elles servent à recalculer les
parts) ; pour les bouées, les 3 jours de prévision (ils servent à juger le modèle contre la mesure, échéance par échéance).
Avec `--previsions`, écrit aussi `ww3/dernier.json` : les 3 jours de prévision (seulement si l'appli lit WW3 directement).
Hauteur en cm, période moyenne en dixièmes de seconde, direction en degrés. -1 : pas de valeur (à sec).
Usage : ww3.py <dossier de sortie> [AAAA-MM-JJTHH] [--previsions]     Dépendances : numpy, h5py
"""
import datetime as dt, gzip, hashlib, io, json, os, sys, time, urllib.error, urllib.request
import h5py, numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))
URL = "https://meteofrance-pnt.s3.rbx.io.cloud.ovh.net/pnt/{t}:00:00Z/vague-surcote/WW3-{m}/001/SP1/vague-surcote-WW3-{m}__001__SP1__000H999H__{t}:00:00Z.nc"
SOURCE = "Météo-France / Shom, WAVEWATCH III côtier, Licence Ouverte 2.0"


def demande(url, debut=None, fin=None, essais=5):
    for k in range(essais):
        try:
            q = urllib.request.Request(url, headers={} if debut is None else {"Range": f"bytes={debut}-{fin}"}, method="HEAD" if debut is None else "GET")
            with urllib.request.urlopen(q, timeout=90) as r:
                if debut is None:
                    return int(r.headers["Content-Length"])
                b = r.read()
                if r.status != 206 or len(b) != fin - debut + 1:
                    raise OSError(f"lecture partielle refusée ({r.status}, {len(b)} octets)")
                return b
        except urllib.error.HTTPError as e:
            if e.code == 404:
                raise FileNotFoundError(url)
            err = e
        except OSError as e:
            err = e
        time.sleep(2 + 4 * k)
    raise err


class Distant(io.RawIOBase):
    """Un fichier distant lu par blocs de 4 Mo, assez pour que h5py n'en charge que les parties utiles."""
    BLOC = 4 << 20

    def __init__(self, url):
        self.url, self.pos, self.blocs, self.taille = url, 0, {}, demande(url)

    def readable(self): return True
    def seekable(self): return True
    def tell(self): return self.pos

    def seek(self, n, d=0):
        self.pos = n + (0, self.pos, self.taille)[d]
        return self.pos

    def readinto(self, b):
        n = min(len(b), self.taille - self.pos)
        fait = 0
        while fait < n:
            i, o = divmod(self.pos, self.BLOC)
            if i not in self.blocs:
                self.blocs[i] = demande(self.url, i * self.BLOC, min((i + 1) * self.BLOC, self.taille) - 1)
            p = self.blocs[i][o:o + n - fait]
            b[fait:fait + len(p)] = p
            fait += len(p)
            self.pos += len(p)
        return n


def lire(d, nom, i, n):
    v = d[nom]
    x = v[i][n].astype("f8")
    x[x == v.attrs["_FillValue"][0]] = np.nan
    return x * v.attrs["scale_factor"][0] + v.attrs["add_offset"][0]


def facade(m, t, cfg):
    S = [s for s in cfg["spots"] + cfg["bouees"] if s["m"] == m]
    f = Distant(URL.format(m=m, t=t))
    with h5py.File(f, "r") as d:
        la, lo = d["latitude"][:].astype("<f4"), d["longitude"][:].astype("<f4")
        if hashlib.sha256(la.tobytes() + lo.tobytes()).hexdigest()[:16] != cfg["maille"][m]["signature"]:
            sys.exit(f"{m} : la maille du modèle a changé, refaire ww3_points.json (scripts/houle/taille_bord/)")
        n, w = np.array([s["n"] for s in S]), np.array([s["w"] for s in S])
        jours = d["time"][:]
        ref = dt.datetime(1990, 1, 1)
        heures = [ref + dt.timedelta(hours=int(round(x * 24))) for x in jours]
        H, T, D = [], [], []
        for i in range(len(heures)):
            h, p, a = (lire(d, v, i, n) for v in ("hs", "t0m1", "dir"))
            ok = np.isfinite(h) & np.isfinite(p) & np.isfinite(a)
            q = w * ok
            somme = q.sum(1)
            q = q / np.where(somme > .5, somme, np.nan)[:, None]
            h, p, a = np.nan_to_num(h), np.nan_to_num(p), np.radians(np.nan_to_num(a))
            e = q * h ** 2
            H.append(np.sqrt(e.sum(1)) * 100)
            T.append((q * p).sum(1) * 10)
            D.append(np.degrees(np.arctan2((np.sin(a) * e).sum(1), (np.cos(a) * e).sum(1))) % 360)
    ent = lambda X: np.where(np.isfinite(X), np.round(X), -1).astype(int)
    H, T, D = ent(np.array(H)), ent(np.array(T)), ent(np.array(D)) % 360
    return heures, {s["nom"]: {"h": H[:, k].tolist(), "t": T[:, k].tolist(), "d": D[:, k].tolist()} for k, s in enumerate(S)}, len(f.blocs) * f.BLOC


def main():
    tout = "--previsions" in sys.argv
    args = [a for a in sys.argv[1:] if a != "--previsions"]
    out = os.path.join(args[0] if args else os.path.join(HERE, "..", "..", "data"), "ww3")
    cfg = json.load(open(os.path.join(HERE, "ww3_points.json"), encoding="utf-8"))
    if len(args) > 1:
        essais = [dt.datetime.strptime(args[1], "%Y-%m-%dT%H")]
    else:                                     # le calcul le plus récent publié (environ 4 h 30 après son heure)
        n = dt.datetime.now(dt.timezone.utc).replace(tzinfo=None, minute=0, second=0, microsecond=0)
        n -= dt.timedelta(hours=n.hour % 6)
        essais = [n - dt.timedelta(hours=6 * k) for k in range(5)]
    for t in essais:
        chemin = os.path.join(out, t.strftime("%Y-%m-%d"), t.strftime("%H") + "Z.json.gz")
        if os.path.exists(chemin):
            print("déjà relevé :", chemin)
            return
        try:
            R = [facade(m, t.strftime("%Y-%m-%dT%H"), cfg) for m in ("WARP", "MARP")]
        except FileNotFoundError:
            print("pas encore publié :", t)
            continue
        if R[0][0] != R[1][0]:
            sys.exit("les deux façades n'ont pas les mêmes heures")
        bouees = {s["nom"] for s in cfg["bouees"]}
        series = {k: v for r in R for k, v in r[1].items()}
        heures = [int((x - t).total_seconds() // 3600) for x in R[0][0]]

        def texte(n, avec_bouees):
            doc = {"source": SOURCE, "calcul": t.strftime("%Y-%m-%dT%HZ"), "heures": heures[:n],
                   "spots": {k: {v: x[:n] for v, x in s.items()} for k, s in series.items() if k not in bouees}}
            if avec_bouees:
                doc["heures_bouees"] = heures
                doc["bouees"] = {k: s for k, s in series.items() if k in bouees}
            return json.dumps(doc, separators=(",", ":"), ensure_ascii=False).encode()
        os.makedirs(os.path.dirname(chemin), exist_ok=True)
        with open(chemin, "wb") as f:
            f.write(gzip.compress(texte(6, True), 9, mtime=0))
        if tout:
            with open(os.path.join(out, "dernier.json"), "wb") as f:
                f.write(texte(None, False))
        print(chemin, len(series), "points,", os.path.getsize(chemin), "octets ; lu sur le réseau :", sum(r[2] for r in R) >> 20, "Mo")
        return
    sys.exit("aucun calcul disponible")


if __name__ == "__main__":
    main()
