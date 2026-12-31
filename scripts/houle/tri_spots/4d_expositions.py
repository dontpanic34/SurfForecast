"""python3 4d_expositions.py <dossier travail> : écrit expositions.csv, l'exposition de chaque plage mesurée par 4c_terrain.py à côté de celle de l'appli.
« sûre » : le spot est à 300 m du rivage au plus et les trois longueurs de côte donnent la même valeur à moins de 10° près. Sinon « à vérifier » :
côte courbe, jetée, embouchure ou position fausse ; il faut alors regarder la photo aérienne."""
import sys, csv, json
from commun import spots, ecart
def sure(t):
    e = [t[k] for k in ("expo", "expo600", "expo2400") if t[k] is not None]
    return t["trait"] <= 300 and max(float(ecart(a, b)) for a in e for b in e) < 10
if __name__ == "__main__":
    R = json.load(open(sys.argv[1] + "/terrain.json")); n = [0, 0, 0]
    with open(__file__.rsplit("/", 1)[0] + "/expositions.csv", "w", newline="") as f:
        w = csv.writer(f, delimiter=";", lineterminator="\n")
        w.writerow("région;spot;latitude;longitude;exposition appli;mesurée sur 600 m de côte;mesurée sur 1,2 km (retenue);mesurée sur 2,4 km;écart avec l'appli;distance au rivage (m);fiabilité".split(";"))
        for s in spots():
            t = R.get(s["nom"])
            if not t: print("pas mesuré :", s["nom"]); continue
            e = float(ecart(t["expo"], s["face"])); n[0] += sure(t); n[1] += e >= 10; n[2] += sure(t) and e >= 10
            w.writerow([s["region"], s["nom"], s["lat"], s["lon"], s["face"], t["expo600"], t["expo"], t["expo2400"], round(e, 1), t["trait"], "sûre" if sure(t) else "à vérifier"])
    print("sûres :", n[0], "; écart de 10° ou plus :", n[1], "dont sûres", n[2])
