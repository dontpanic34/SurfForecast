#!/usr/bin/env python3
"""parts.json -> ShoreSizeData.kt (les parts sûres seulement : les spots « incertains » gardent l'affichage d'avant).
Usage : python3 vers_kotlin.py <ShoreSizeData.kt>"""
import json, os, sys
d = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "parts.json"), encoding="utf-8"))
S = [s for s in d["spots"] if "incertain" not in s]
lignes = ",\n".join('    "%s|%d|%s|%s|%s|%d"' % (s["nom"].replace('"', '\\"').replace("$", "\\$"), s["face"], ";".join(str(x) for x in s["c"]), s["min"], s["max"], s.get("digue", 0)) for s in S)
open(sys.argv[1], "w", encoding="utf-8").write(f'''package com.surfcast.surfforecast

// Fabriqué par scripts/houle/taille_bord/vers_kotlin.py (branche des documents) : ne pas modifier à la main.
// Sources : {d["source"]} ; heures du {d["periode"][0]} au {d["periode"][1]}.
internal const val SHORE_BREAK_FACTOR = {d["casse"]}

/** nom | orientation | c0;c1;c2;c3;c4 | part la plus petite | la plus grande | à côté d'une digue. */
internal val SHORE_PARTS: Array<String> = arrayOf(
{lignes}
)
''')
print(len(S), "spots")
