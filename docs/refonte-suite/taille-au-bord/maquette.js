// Maquette « taille au bord ». Depuis la racine du dépôt : node docs/refonte-suite/taille-au-bord/maquette.js
// Chiffres réels : houle de nos modèles (Open-Meteo), taille au bord calculée (docs/TAILLE_AU_BORD.md), vent relevé dans la branche data,
// semaine du 30 novembre 2026. Horaires de marée estimés d'après la hauteur d'eau. Exemples : coefficient, planches, couleurs de la note, pluie, UV.
const { chromium } = require("playwright"), { execFileSync } = require("child_process"), fs = require("fs");
const git = f => execFileSync("git", ["show", "origin/claude/refonte:" + f], { maxBuffer: 1e8 });
const uri = (f, t) => `data:${t};base64,` + git(f).toString("base64");
const DON = JSON.parse(fs.readFileSync(__dirname + "/donnees.json"));
const A = "app/src/main/assets/estampe/", ciel = uri(A + "fond-jour.webp", "image/webp"), vague = { p: uri(A + "offleger-15.webp", "image/webp"), g: uri(A + "offleger-20.webp", "image/webp") };
const face = [[400, "400Regular"], [500, "500Medium"], [700, "700Bold"], [800, "800ExtraBold"]].map(([w, n]) => `@font-face{font-family:B;font-weight:${w};src:url(${uri(`docs/refonte/assets/polices/Barlow_${n}.ttf`, "font/ttf")})}`).join("");
const kt = git("shared/src/commonMain/kotlin/com/surfcast/surfforecast/SettingsKit.kt").toString();
const icon = (name, z = 20) => `<svg width="${z}" height="${z}" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round">${[...kt.match(new RegExp(`val ${name} = icon\\(([\\s\\S]*?)\\n    \\)`))[1].matchAll(/"([^"]+)"/g)].slice(1).map(m => `<path d="${m[1]}"/>`).join("")}</svg>`;
const box = (x, y, w, h, css = "", c = "") => `<div style="position:absolute;left:${x}px;top:${y}px;width:${w}px;height:${h}px;${css}">${c}</div>`;
const txt = (x, y, t, s, w = 700, col = "#fff", extra = "") => box(x, y, 0, 0, "", `<span style="position:absolute;white-space:nowrap;font-size:${s}px;line-height:1.15;font-weight:${w};color:${col};text-shadow:0 1px 3px #000c;${extra}">${t}</span>`);
const mid = (cx, y, t, s, w, col, e = "") => txt(cx, y, t, s, w, col, "transform:translateX(-50%);" + e);
const tri = (from, z, col) => `<svg width="${z}" height="${z}" viewBox="0 0 24 24" style="transform:rotate(${from + 180}deg);vertical-align:middle"><path d="M12 1L21 22L12 17L3 22Z" fill="${col}"/></svg>`;
const svg = (w, h, c) => `<svg width="${w}" height="${h}" style="position:absolute;left:0;top:0;overflow:visible">${c}</svg>`;
const f1 = v => (Math.round(v * 10) / 10).toFixed(1).replace(".", ","), kj = h => Math.round(1.962 * h.l * h.l * h.t * h.t);
const L16 = ["N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSO", "SO", "OSO", "O", "ONO", "NO", "NNO"], pts16 = d => L16[Math.round(d / 22.5) % 16];
const JAUNE = "#ffd84a", OR = "#ff9a1f", VERT = "#2bd47a", BORD = "#8FD8FF", GRIS = "#b4c5ce";
const midi = 12;                       // 12 h UTC = 13 h à Paris
const carte = (y, h, c) => box(6, y, 388, h, "border-radius:14px;background:#10232f;overflow:hidden", c);
const courbe = p => p.reduce((d, [x, y], i) => { if (!i) return `M${x} ${y}`; const [a, b] = p[i - 1], m = (a + x) / 2; return d + ` C${m} ${b} ${m} ${y} ${x} ${y}`; }, "");

function entete(mode) {
  const x0 = 44, w = 352 / 3; let o = box(12, 24, 24, 24, "", icon("Search", 24));
  ["Santosha", "La Gravière", "Montalivet"].forEach((n, i) => {
    const h = DON[n][midi], cx = x0 + w * (i + .5), on = !i;
    if (i) o += box(x0 + w * i, 21, 1, 28, "background:linear-gradient(#0000,#8fd8ff55,#0000)");
    o += box(cx - w / 2, 15, w, 24, "text-align:center", `<span style="font-size:15px;font-weight:${on ? 700 : 500};color:${on ? "#fff" : "#9fb0bb"};${on ? "border-bottom:2.5px solid #27c5e8" : ""}">${n}</span>`);
    o += box(cx - w / 2, 42, w, 16, "display:flex;justify-content:center;align-items:center;white-space:nowrap", `<b style="font-size:12.5px;font-weight:800;color:${OR}">${f1(mode === "A" ? h.b : h.l)} m</b><span style="margin:0 3px">${tri(h.vd, 9, JAUNE)}</span><span style="font-size:11px;font-weight:500;color:#c5d5dd">${pts16(h.vd)} ${h.v}</span>`);
  });
  return o;
}
function motivation() {
  let o = box(6, 68, 388, 54, "border-radius:12px;background:#10232f");
  o += box(16, 74, 94, 17, "border:1px solid #fff3;border-radius:9px;font-size:12px;font-weight:700;line-height:15px;padding-left:7px", "Motivation " + [[5, BORD], [8, BORD], [11, "#456"]].map(([h, c]) => `<span style="display:inline-block;width:4px;height:${h}px;background:${c};margin-left:2px"></span>`).join(""));
  o += txt(16, 91, "Ça risque d'être chaud pour toi !", 14, 700, OR) + txt(16, 107, "Gros jour, à jauger sur place", 10, 500, "#c5d5dd");
  o += box(204, 74, 180, 16, "font-size:12px;font-weight:700;display:flex;justify-content:flex-end;gap:9px", "<span>9°</span><span>Eau 15°</span><span>0 mm</span><span>UV 1</span>");
  [["Xero", BORD], ["Spun", "#8c9ea9"], ["G-Skate", "#8c9ea9"]].forEach(([n, c], i) => { const x = 270 + [0, 33, 68][i]; o += txt(x, 92, n, 11.5, 700, c) + box(x, 108, [26, 29, 44][i], 3, `background:${c};border-radius:2px`); });
  return o;
}
// la scène ; note : petite mention grise sous la taille
function scene(n, mode, y, H, boutons = true, note = "") {
  const h = DON[n][midi], b = y + H, x = 6, c = boutons ? [57, 188, 325] : [57, 188, 325];
  let o = box(x, y, 388, H, `border-radius:14px;overflow:hidden;background:url(${ciel}) top/cover`, box(0, H - 243, 388, 243, `background:url(${h.b >= 1.8 ? vague.g : vague.p}) bottom/100% auto no-repeat`) + box(0, 0, 388, H, "background:linear-gradient(#0a1c2a55,#0a1c2a33 45%,#04101ae8 88%)"));
  o += txt(17, y + 9, `${n} <span style="font-weight:700;font-size:14px">à 13 h</span>`, 15, 800) + box(17, y + 33, 74, 22, "border-radius:12px;background:#08141faa;border:1px solid #fff5;font-size:12px;font-weight:700;line-height:20px;text-align:center", '<span style="display:inline-block;width:7px;height:7px;border-radius:4px;background:#5fd08a;margin-right:5px"></span>Modèles');
  if (boutons) o += [["Gear", "Réglages"], ["Where", "Où surfer"], ["Journal", "Carnet"], ["Theme", "Thème"]].map(([i, l], k) => box(340, y + 7 + k * 43, 48, 40, "border-radius:12px;border:1px solid #ffffff38;background:linear-gradient(#173343e0,#0e1f2ae0);display:flex;flex-direction:column;align-items:center;justify-content:center", icon(i, 19) + `<span style="font-size:8.5px;font-weight:700;line-height:10px;white-space:nowrap">${l}</span>`)).join("");
  [103, 273].forEach(v => o += box(v, b - 88, 1, 72, "background:#fff4"));
  o += mid(c[0], b - 95, "Vent", 11, 700) + txt(14, b - 72, tri(h.vd, 18, JAUNE), 12) + txt(16, b - 51, pts16(h.vd), 10, 800, JAUNE) + txt(42, b - 82, h.v, 36, 800) + mid(c[0] + 6, b - 43, "km/h", 10, 700) + mid(c[0], b - 29, `rafales <span style="font-size:17px;font-weight:800">${h.g}</span> km/h`, 9, 500);
  const gros = v => `${f1(v)}<span style="font-size:13px"> m</span>&nbsp; ${Math.round(h.t)}<span style="font-size:13px"> s</span>`, dir = `${tri(h.d, 10, "#fff")} ${pts16(h.d)} ${h.d}°`;
  if (mode === "actuel") o += mid(c[1], b - 95, "Houle", 11, 700) + mid(c[1], b - 83, gros(h.l), 36, 800) + mid(c[1], b - 38, `${kj(h)} kJ`, 10, 700) + mid(c[1], b - 23, dir, 10, 700);
  if (mode === "A") o += mid(c[1], b - 95, "Au bord", 11, 700) + mid(c[1], b - 83, gros(h.b), 36, 800) + mid(c[1], b - 41, `Large ${f1(h.l)} m`, 13, 700, "#dbe8ee") + mid(c[1], b - 22, `${kj(h)} kJ · ${dir}`, 9.5, 500, GRIS);
  if (mode === "B") o += mid(c[1], b - 95, "Houle", 11, 700) + mid(c[1], b - 83, gros(h.l), 36, 800) + mid(c[1], b - 42, `Au bord ${f1(h.b)} m`, 15, 800, BORD) + mid(c[1], b - 22, `${kj(h)} kJ · ${dir}`, 9.5, 500, GRIS);
  if (note) o += mid(c[1], b - 110, note, 10.5, 700, "#dbe8ee");
  const [ph, pb] = mer(DON[n]);
  o += mid(c[2], b - 95, "Marée", 11, 700) + mid(c[2], b - 82, "Haute", 9, 700) + mid(c[2] - 26, b - 70, ph[0], 12, 700, "#c5d5dd") + mid(c[2] + 25, b - 70, ph[1], 12, 700, "#c5d5dd") + box(c[2] - 40, b - 54, 72, 13, "border:1.5px solid #fff;border-radius:7px;background:linear-gradient(90deg,#1c7fc4 28%,#0006 28%);font-size:9px;font-weight:800;line-height:10px;text-align:right;padding-right:6px", "basse") + mid(c[2] + 43, b - 54, "75", 11, 800) + mid(c[2] - 26, b - 39, pb[0], 12, 700, "#c5d5dd") + mid(c[2] + 25, b - 39, pb[1], 13, 800, "#ffe08a") + mid(c[2], b - 23, "Basse", 9, 700);
  return o;
}
function mer(H) {                       // pleines et basses mers du jour, par la parabole des trois heures autour
  const m = H.map(h => h.mer), r = [[], []];
  for (let i = 1; i < 24; i++) for (const [k, s] of [[0, 1], [1, -1]]) if (s * m[i] >= s * m[i - 1] && s * m[i] > s * m[i + 1]) { const t = i + 1 + (m[i - 1] - m[i + 1]) / (2 * (m[i - 1] - 2 * m[i] + m[i + 1])), q = Math.round(t * 12) * 5; r[k].push(`${Math.floor(q / 60)}:${String(q % 60).padStart(2, "0")}`); }
  return r.map(l => [l[0] || "", l[1] || ""]);
}
function heures(n, mode, y, h) {
  const H = DON[n].slice(0, 24), v = H.map(q => mode === "A" ? q.b : q.l), X = i => (i + 1) * 388 / 24.5 - 8, g = h - 116, mx = 2.6, Y = k => 50 + (mx - k) / mx * g; let o = "";
  [1, 4, 7, 10, 15, 18, 21].forEach(i => o += mid(X(i), 3, tri(H[i].vd, 9, JAUNE), 10) + mid(X(i), 17, H[i].v, 10, 700));
  const k = midi; o += mid(X(k), 1, tri(H[k].vd, 12, JAUNE), 10) + mid(X(k), 16, pts16(H[k].vd), 8.5, 800, JAUNE) + mid(X(k), 26, H[k].v, 11, 800) + box(X(k) - 10, 40, 20, 2, `background:${JAUNE}`);
  const d = courbe(v.map((q, i) => [X(i), Y(q)]).filter((_, i) => !(i % 3)).concat([[392, Y(v[23])]])), id = mode + y;
  o += svg(388, h, `<defs><linearGradient id="h${id}" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#2a6e86" stop-opacity=".9"/><stop offset="1" stop-color="#2a6e86" stop-opacity="0"/></linearGradient></defs><path d="${d} L392 ${h - 46} L${X(0)} ${h - 46}Z" fill="url(#h${id})"/><path d="${d}" fill="none" stroke="${OR}" stroke-width="2.6"/><circle cx="${X(k)}" cy="${Y(v[k])}" r="4" fill="#fff" stroke="#10232f" stroke-width="1.5"/>`);
  o += mid(X(k), Y(v[k]) + 6, f1(v[k]), 11, 800);
  ["#1a2d38", "#1a2d38", "#1a2d38", "#1a2d38", "#554a33", "#937944", "#c79c48", "#efb950", "#ffc452", "#efb950", "#c79c48", "#937944", "#554a33", "#1a2d38", "#1a2d38", "#1a2d38"].forEach((c, i) => o += box(2 + i * 24.2, h - 34, 22, 11, `border-radius:3px;background:${c}`));
  [[1, "2 h"], [4, "5 h"], [18, "19 h"], [21, "22 h"]].forEach(([i, t]) => o += mid(X(i), h - 18, t, 10.5, 700, "#9fb0bb"));
  o += mid(X(7.1), h - 19, "8 h 20", 11.5, 800, "#ffc452") + mid(X(15.7), h - 19, "17 h 20", 11.5, 800, "#ffc452") + box(X(k) - 18, h - 18, 36, 14, "border-radius:6px;background:#92dcfb") + mid(X(k), h - 18, "13 h", 10.5, 800, "#08141c", "text-shadow:none");
  return carte(y, h, o);
}
function semaine(n, mode, y, h) {
  const J = [0, 1, 2, 3, 4, 5, 6].map(j => DON[n][j * 24 + midi]), v = J.map(q => mode === "A" ? q.b : q.l), g = h - (mode === "B" ? 128 : 112), P = v.map((q, i) => [27.5 + i * 55.5, 24 + (2.4 - q) / 1.5 * g]), d = courbe([[0, P[0][1]], ...P, [388, P[6][1]]]), id = "s" + mode + y;
  let o = box(0, 0, 55, h, "background:#ffffff0f") + svg(388, h, `<defs><linearGradient id="${id}" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#2a6e86" stop-opacity=".8"/><stop offset="1" stop-color="#2a6e86" stop-opacity="0"/></linearGradient></defs><path d="${d} L388 ${h - 40} L0 ${h - 40}Z" fill="url(#${id})"/>` + [1, 2, 3, 4, 5, 6].map(i => `<path d="M${i * 55.4} 14V${h - 30}" stroke="#ffffff30" stroke-dasharray="3 4"/>`).join("") + `<path d="${d}" fill="none" stroke="#92dcfb" stroke-width="2.4"/>` + P.map(p => `<circle cx="${p[0]}" cy="${p[1]}" r="3" fill="#fff"/>`).join(""));
  const env = i => i >= 4 ? '<span style="color:#9fb0bb;font-weight:500">≈ </span>' : "";
  P.forEach(([x, py], i) => {
    o += mid(x, py - 18, (mode === "A" ? env(i) : "") + f1(v[i]) + " m", 11.5, 800) + mid(x, py + 5, Math.round(J[i].t) + " s", 9.5, 700, GRIS);
    if (mode === "B") o += mid(x, py + 17, env(i) + f1(J[i].b), 11, 800, BORD);
    o += mid(x, h - 55, tri(J[i].vd, 10, JAUNE) + " " + J[i].v, 11, 800, JAUNE);
    if (!i) o += box(3, h - 37, 48, 34, "border-radius:10px;background:#92dcfb");
    o += mid(x, h - 33, ["Auj. 30", "Dem. 1", "mer. 2", "jeu. 3", "ven. 4", "sam. 5", "dim. 6"][i], 10.5, 800, i ? "#fff" : "#08141c", i ? "" : "text-shadow:none");
    for (let k = 0; k < 3; k++) o += box(x - 18 + k * 13, h - 13, 11, 3.5, `border-radius:2px;background:${i < 3 ? OR : VERT}`);
  });
  return carte(y, h, o);
}
const tel = (n, mode) => box(0, 0, 400, 845, "background:#08141c;overflow:hidden;border-radius:22px", entete(mode) + motivation() + scene(n, mode, 127, 330) + heures(n, mode, 462, 176) + semaine(n, mode, 643, 176) + box(147, 832, 106, 4, "border-radius:2px;background:#fff"));
const page = (w, h, c) => `<!doctype html><meta charset=utf-8><style>${face}*{box-sizing:border-box;margin:0;padding:0;font-family:B;color:inherit}body{color:#fff;width:${w}px;height:${h}px;background:#26343d;position:relative}</style>` + c;
const trois = page(1264, 906, [["actuel", "Aujourd'hui"], ["A", "Proposition A : la taille au bord en grand"], ["B", "Proposition B : la houle reste en grand"]].map(([m, t], i) => box(16 + i * 416, 12, 400, 24, "font-size:18px;font-weight:700", t) + box(16 + i * 416, 45, 400, 845, "", tel("Santosha", m))).join(""));
const quatre = page(832, 786, box(16, 10, 800, 26, "font-size:18px;font-weight:700", "Lundi 30 novembre à 13 h, avec la proposition A") + [["La Gravière", "L'appli affiche 2,2 m"], ["Santosha", "L'appli affiche 2,2 m"], ["Montalivet", "L'appli affiche 1,8 m"], ["La Sud", "L'appli affiche 2,2 m", "Abri du port non compté"]].map(([n, t, note], i) => box(10 + (i % 2) * 406, 46 + (i >> 1) * 368, 400, 360, "", box(6, 0, 388, 22, "font-size:14px;font-weight:500;color:#dbe8ee", t) + scene(n, "A", 26, 318, false, note))).join(""));
(async () => {
  const b = await chromium.launch();
  for (const [f, h, w, H] of [["propositions", trois, 1264, 906], ["comparaison", quatre, 832, 786]]) {
    const p = await b.newPage({ deviceScaleFactor: 2, viewport: { width: w, height: H } });
    await p.setContent(h); await p.evaluate(() => document.fonts.ready); await p.screenshot({ path: `${__dirname}/${f}.png` });
  }
  await b.close();
})();
