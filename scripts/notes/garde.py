#!/usr/bin/env python3
"""garde.py <data> : dit « oui » si le bilan est à refaire. garde.py <data> --archive : dit « oui » si l'archive des bouées est à relire.
garde.py <data> --alerte : échoue si une collecte est cassée (liste dans notes/etat.json)."""
import datetime as dt, json, os, sys

f = os.path.join(sys.argv[1], "notes", "etat.json")
etat = json.load(open(f, encoding="utf-8")) if os.path.exists(f) else {}
if "--archive" in sys.argv:      # Candhis publie le mois écoulé vers le 20 : on relit l'archive toutes les deux semaines
    vu = etat.get("archive_bouees")
    print("oui" if not vu or (dt.date.today() - dt.date.fromisoformat(vu)).days >= 14 else "non")
    sys.exit()
if "--alerte" in sys.argv:
    for a in etat.get("alertes", []):
        print("::error::" + a)
    sys.exit(1 if etat.get("alertes") else 0)
try:
    age = dt.datetime.now(dt.timezone.utc) - dt.datetime.strptime(etat["passage"], "%Y-%m-%dT%H:%MZ").replace(tzinfo=dt.timezone.utc)
    print("non" if age < dt.timedelta(hours=20) and etat.get("bilan") == etat["passage"] and not etat.get("manques") else "oui")
except KeyError:
    print("oui")
