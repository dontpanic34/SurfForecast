"""Va chercher ce qu'il faut pour noter les modèles : prévisions gardées par échéance et mesures.

- Prévisions : Open-Meteo garde, pour chaque heure, ce qui était annoncé N × 24 h plus tôt (variables « _previous_dayN »).
  Ce sont les vraies prévisions de l'époque, pas une analyse recollée. Vagues : marine-api ; vent : previous-runs-api.
- Mesures : archives officielles des bouées (Candhis / Cerema, Etalab 2.0) et fichiers horaires des stations
  (Météo-France, data.gouv.fr, Licence Ouverte 2.0). Aucune clé.
"""
import base64, csv, datetime as dt, gzip, http.cookiejar, io, json, re, sys, time, urllib.error, urllib.parse, urllib.request

UA = {"User-Agent": "SurfLog-collector (https://surflog.fr)"}
PAS = 3                          # une valeur toutes les 3 heures (0, 3, … 21 h UTC)
ECHEANCES = range(8)             # J à J+7
POIDS = {"total": 0.0, "minute": []}   # demandes Open-Meteo comptées comme eux (10 variables × 14 jours = 1)
MAX_MINUTE, MAX_HEURE, MAX_TOTAL = 450, 4500, 9000


class QuotaEpuise(Exception):
    pass


def poids(lieux, variables, jours):
    return lieux * max(1.0, variables / 10) * max(1.0, jours / 14)


def open_meteo(url, p, essais=4):
    """Une demande à Open-Meteo, en restant sous la limite par minute ; s'arrête net si le quota du jour est épuisé."""
    if POIDS["total"] + p > MAX_TOTAL:
        raise QuotaEpuise(f"budget de {MAX_TOTAL} appels atteint")
    fait = lambda s: sum(x for t, x in POIDS["minute"] if time.monotonic() - t < s)
    while fait(61) and fait(61) + p > MAX_MINUTE or fait(3660) + p > MAX_HEURE:
        time.sleep(2)
    err = None
    for k in range(essais):
        try:
            r = json.loads(urllib.request.urlopen(urllib.request.Request(url, headers=UA), timeout=180).read())
            POIDS["total"] += p
            POIDS["minute"].append((time.monotonic(), p))
            return r if isinstance(r, list) else [r]
        except urllib.error.HTTPError as e:
            corps = e.read()[:300].decode("utf-8", "replace")
            if "Daily" in corps or "Hourly" in corps:
                raise QuotaEpuise(corps)
            err = f"{e.code} {corps}"
            if e.code == 400:
                break
        except (OSError, ValueError) as e:
            err = e
        time.sleep(15 * (k + 1))
    raise RuntimeError(f"Open-Meteo : {err}")


def previsions(famille, modele, lieux, debut, fin):
    """{échéance: {variable: {lieu: {"AAAA-MM-JJTHH": valeur}}}} pour un modèle, une valeur toutes les 3 h."""
    if famille == "vagues":
        base, V = "https://marine-api.open-meteo.com/v1/marine", {"h": "wave_height", "t": "wave_period", "d": "wave_direction"}
    else:
        base, V = "https://previous-runs-api.open-meteo.com/v1/forecast", {"v": "wind_speed_10m", "r": "wind_gusts_10m", "d": "wind_direction_10m"}
    noms = {(c, n): v + (f"_previous_day{n}" if n else "") for c, v in V.items() for n in ECHEANCES}
    codes = list(lieux)
    q = {"latitude": ",".join(str(lieux[c]["lat"]) for c in codes), "longitude": ",".join(str(lieux[c]["lon"]) for c in codes),
         "hourly": ",".join(noms.values()), "models": modele, "start_date": debut, "end_date": fin, "timezone": "GMT"}
    jours = (dt.date.fromisoformat(fin) - dt.date.fromisoformat(debut)).days + 1
    R = open_meteo(base + "?" + urllib.parse.urlencode(q, safe=","), poids(len(codes), len(noms), jours))
    out = {}
    for code, r in zip(codes, R):
        h = r["hourly"]
        for (c, n), nom in noms.items():
            s = h.get(nom) or []
            g = {t[:13]: x for t, x in zip(h["time"], s) if x is not None and int(t[11:13]) % PAS == 0}
            if g:
                out.setdefault(n, {}).setdefault(c, {})[code] = g
    return out


# ---------------------------------------------------------------- bouées
CANDHIS = "https://candhis.cerema.fr/_public_/campagne.php"


def bouee_archive(code, annee):
    """Archive officielle d'une année : Hm0, périodes (pic, T02, énergie) et direction moyenne. Parue avec un à deux mois de retard."""
    cj = http.cookiejar.CookieJar()
    op = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(cj))
    op.addheaders = list(UA.items())
    lire = lambda u, d=None, t=90: op.open(u, d, timeout=t).read()
    lire(CANDHIS + "?" + base64.b64encode(f"camp={code}".encode()).decode())
    page = lire(CANDHIS, b"BtnTeleArch=").decode("utf-8", "replace")
    choix = {n: {x.strip(): v for v, x in re.findall(r'<option[^>]*value="(\d+)"[^>]*>\s*([^<]*)', b)}
             for n, b in re.findall(r'<select[^>]*name="(Lis\w+)"[^>]*>(.*?)</select>', page, re.S)}
    if str(annee) not in choix.get("LisAnn", {}):
        return {}
    form = {"LisAct": choix["LisAct"]["Autre"], "LisStr": choix["LisStr"]["Particulier"], "LisAnn": choix["LisAnn"][str(annee)], "BtnForm": ""}
    lire(CANDHIS, urllib.parse.urlencode(form).encode())
    return lire_bouee(lire("https://candhis.cerema.fr/_privC_/teleFic.php", t=240).decode("utf-8", "replace"))


def lire_bouee(texte):
    out = {}
    for r in csv.DictReader(io.StringIO(texte), delimiter=";"):
        t = r["DateHeure"]
        if t[14:16] != "00" or int(t[11:13]) % PAS:
            continue
        x = {}
        for c, k, bas, haut in (("h", "HM0", 0.05, 20), ("h13", "H13D", 0.05, 20), ("tp", "TP", 1.5, 30), ("t02", "T02", 1, 25), ("te", "TE", 1, 28),
                                ("th", "TH13D", 1, 28), ("d", "THETAM", 0, 360)):
            try:
                v = float(r[k])
            except (TypeError, ValueError, KeyError):
                continue
            if bas <= v <= haut:
                x[c] = v
        if "h" in x:
            out[t[:10] + "T" + t[11:13]] = x
    return out


# ---------------------------------------------------------------- stations
MF = "https://meteofrance.s3.sbg.io.cloud.ovh.net/data/synchro_ftp/BASE/HOR/H_{d}_{p}.csv.gz"


def fichiers_stations(dep):
    """Les adresses des deux fichiers en cours d'un département (les noms changent chaque année : on lit le catalogue)."""
    global _CATALOGUE
    try:
        _CATALOGUE
    except NameError:
        q = urllib.request.Request("https://www.data.gouv.fr/api/1/datasets/donnees-climatologiques-de-base-horaires/", headers=UA)
        _CATALOGUE = [r["url"] for r in json.load(urllib.request.urlopen(q, timeout=120))["resources"]]
    return [u for m in ("latest", "previous") for u in _CATALOGUE if re.search(rf"/H_{dep}_{m}-", u)]


def stations(dep, ids, debut, fin, fichiers=None):
    """{station: {"AAAA-MM-JJTHH": {"v","r","d"}}} en km/h et degrés : vent moyen sur 10 min à 10 m, rafale sur 3 s, direction d'où il vient."""
    out = {}
    for u in fichiers or fichiers_stations(dep):
        a, b = (int(x) for x in re.search(r"-(\d{4})-(\d{4})\.", u).groups())
        if int(debut[:4]) > b or int(fin[:4]) < a:
            continue
        for k in range(4):
            try:
                brut = urllib.request.urlopen(urllib.request.Request(u, headers=UA), timeout=240).read() if u.startswith("http") else open(u, "rb").read()
                break
            except OSError:
                if k == 3:
                    raise
                time.sleep(10 * (k + 1))
        d0, d1 = debut.replace("-", "") + "00", fin.replace("-", "") + "23"
        with gzip.open(io.BytesIO(brut), "rt", encoding="utf-8", errors="replace") as f:
            tete = next(f).rstrip("\n").split(";")
            I = {k: tete.index(k) for k in ("AAAAMMJJHH", "FF", "QFF", "DD", "FXI", "FXI3S")}
            for ligne in f:
                if ligne[:8] not in ids:
                    continue
                x = ligne.split(";")
                t = x[I["AAAAMMJJHH"]]
                if not d0 <= t <= d1 or int(t[8:10]) % PAS or not x[I["FF"]] or x[I["QFF"]] == "2":
                    continue
                m = {"v": round(float(x[I["FF"]]) * 3.6, 1)}
                raf = x[I["FXI3S"]] or (str(float(x[I["FXI"]]) / 1.09) if x[I["FXI"]] else "")   # la rafale « instantanée » dépasse de 9 % celle de 3 s
                if raf:
                    m["r"] = round(float(raf) * 3.6, 1)
                if x[I["DD"]] and 0 < float(x[I["DD"]]) <= 360:
                    m["d"] = float(x[I["DD"]]) % 360
                out.setdefault(x[0], {})[f"{t[:4]}-{t[4:6]}-{t[6:8]}T{t[8:10]}"] = m
    return out
