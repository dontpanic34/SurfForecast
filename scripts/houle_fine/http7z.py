import io, requests, py7zr
class Http(io.RawIOBase):
    """Fichier distant lu par morceaux (Range), pour ne prendre que les grilles sans les nuages de points."""
    def __init__(s, url):
        s.u = url; s.s = requests.Session(); s.p = 0; s.n = int(s.s.head(url, timeout=60).headers["Content-Length"]); s.lu = 0
    def seekable(s): return True
    def readable(s): return True
    def tell(s): return s.p
    def seek(s, o, w=0): s.p = o if w == 0 else (s.p + o if w == 1 else s.n + o); return s.p
    def readinto(s, b):
        if s.p >= s.n: return 0
        e = min(s.n, s.p + len(b)) - 1
        for k in range(5):
            try:
                r = s.s.get(s.u, headers={"Range": f"bytes={s.p}-{e}"}, timeout=120)
                if r.status_code == 206: break
                raise IOError(r.status_code)
            except Exception as ex:
                if k == 4: raise
        d = r.content; b[:len(d)] = d; s.p += len(d); s.lu += len(d); return len(d)
def ouvrir(url): return io.BufferedReader(Http(url), 1 << 22)
