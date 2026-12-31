// Maquette « spot sans webcam » (vue Nouveau). Lancer depuis la racine du dépôt :
//   node docs/refonte-suite/sans-webcam/maquette.js
// Images et police lues dans origin/unified ; horaires, semaine et chiffres sont des exemples.
const { chromium } = require("playwright"), { execFileSync } = require("child_process");
const git = f => execFileSync("git", ["show", "origin/unified:" + f], { maxBuffer: 1e8 });
const uri = (f, t) => `data:${t};base64,` + git(f).toString("base64");
const ref = uri("docs/refonte/maquettes/09-vue-nouveau.png", "image/png");
const mer = uri("app/src/main/assets/estampe/onfort-35.webp", "image/webp");
const face = [[400, "400Regular"], [500, "500Medium"], [700, "700Bold"], [800, "800ExtraBold"]]
  .map(([w, n]) => `@font-face{font-family:B;font-weight:${w};src:url(${uri(`docs/refonte/assets/polices/Barlow_${n}.ttf`, "font/ttf")})}`).join("");
const kt = git("shared/src/commonMain/kotlin/com/surfcast/surfforecast/SettingsKit.kt").toString();
const icon = (name, z = 20) => {
  const bloc = kt.match(new RegExp(`val ${name} = icon\\(([\\s\\S]*?)\\n    \\)`))[1];
  const d = [...bloc.matchAll(/"([^"]+)"/g)].slice(1).map(m => `<path d="${m[1]}"/>`).join("");
  return `<svg width="${z}" height="${z}" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round">${d}</svg>`;
};
const box = (x, y, w, h, css = "", c = "") => `<div style="position:absolute;left:${x}px;top:${y}px;width:${w}px;height:${h}px;${css}">${c}</div>`;
const txt = (x, y, t, s, w = 700, col = "#fff", extra = "") => box(x, y, 0, 0, "", `<span style="position:absolute;white-space:nowrap;font-size:${s}px;line-height:1.15;font-weight:${w};color:${col};text-shadow:0 1px 3px #000a;${extra}">${t}</span>`);
const mid = (cx, y, t, s, w, col) => txt(cx, y, t, s, w, col, "transform:translateX(-50%)");
// un morceau exact de la maquette 09 (coordonnées en 400 x 845)
const crop = (x, y, w, h) => box(x, y, w, h, `background:url(${ref}) -${x}px -${y}px/400px 845px`);
const tri = (deg, z, col) => `<svg width="${z}" height="${z}" viewBox="0 0 24 24" style="transform:rotate(${deg}deg);vertical-align:middle"><path d="M12 1L21 22L12 17L3 22Z" fill="${col}"/></svg>`;
const pill = (x, y, t, w) => box(x, y, w, 24, "border-radius:12px;background:#08141faa;border:1px solid #fff5;font-size:12px;font-weight:700;line-height:22px;text-align:center;white-space:nowrap", t);

const meteo = (x, y, w, h) => `<span style="display:inline-block;width:${w}px;height:${h}px;margin-right:3px;background:url(${ref}) -${x}px -${y}px/400px 845px"></span>`;
function header(actions) {
  const x0 = 44, x1 = actions ? 294 : 396, w = (x1 - x0) / 3;
  let o = box(12, 24, 24, 24, "", icon("Search", 24));
  [["Montalivet", "5,0 m", "#ef4444", "45"], ["Hourtin", "5,2 m", "#ef4444", "48"], ["Hossegor", "3,8 m", "#f59e0b", "30"]].forEach(([n, h, c, v], i) => {
    const cx = x0 + w * (i + .5), on = n === "Hourtin", k = actions ? .82 : 1;
    if (i) o += box(x0 + w * i, 21, 1, 28, "background:linear-gradient(#0000,#8fd8ff55,#0000)");
    o += box(cx - w / 2, 16, w, 24, "text-align:center", `<span style="font-size:15px;font-weight:${on ? 700 : 500};color:${on ? "#fff" : "#9fb0bb"};${on ? "border-bottom:2.5px solid #27c5e8;padding-bottom:0" : ""}">${n}</span>`);
    o += box(cx - w / 2, 42, w, 16, "display:flex;justify-content:center;align-items:center;white-space:nowrap", `<b style="font-size:${12.5 * k}px;font-weight:800;color:${c}">${h}</b><span style="margin:0 ${3 * k}px">${tri(112, 9 * k, c)}</span><span style="font-size:${11 * k}px;font-weight:500;color:#c5d5dd">ONO ${v}</span>`);
  });
  if (actions) ["Journal", "Theme", "Gear"].forEach((n, i) => o += box(299 + i * 33, 26, 20, 20, "", icon(n)));
  return o;
}
function motivation(W) {
  if (W === 388) return crop(6, 227, 388, 55).replace("top:227px", "top:68px");
  let o = box(6, 68, W, 54, "border-radius:12px;background:#10232f");
  o += box(16, 74, 96, 17, "border:1px solid #fff3;border-radius:9px;font-size:12px;font-weight:700;line-height:15px;padding-left:7px", 'Motivation <span style="display:inline-block;width:4px;height:5px;background:#8FD8FF;margin-left:5px"></span><span style="display:inline-block;width:4px;height:8px;background:#8FD8FF;margin-left:2px"></span><span style="display:inline-block;width:4px;height:11px;background:#456;margin-left:2px"></span>');
  o += txt(16, 91, "Ça risque d'être chaud pour toi !", 14, 700, "#ff9a1f") + txt(16, 107, "Houle massive · Onshore violent et rafaleux", 10, 500, "#c5d5dd");
  o += box(W - 190, 74, 190, 16, "font-size:12px;font-weight:700;display:flex;justify-content:flex-end;gap:9px", `<span>${meteo(210, 235, 12, 12)}4°</span><span>Eau 12°</span><span>${meteo(296, 236, 13, 10)}0,9 mm</span><span>UV 0</span>`);
  [["Xero", "#8FD8FF"], ["Spun", "#8c9ea9"], ["G-Skate", "#8c9ea9"]].slice(0, W < 388 ? 1 : 3).forEach(([n, c], i) => {
    const x = W < 388 ? W - 32 : W - 118 + [0, 33, 68][i];
    o += txt(x, 92, n, 11.5, 700, c) + box(x, 108, [26, 29, 44][i], 3, `background:${c};border-radius:2px`);
  });
  return o;
}
// la scène, de y = 127 à 525 ; dx : place laissée à droite pour les boutons posés dessus
function scene(W, dx, h = 398) {
  const x = 6, y = 127, R = x + W;
  let o = box(x, y, W, h, `border-radius:14px;overflow:hidden;background:#12303f url(${mer}) center bottom/cover`);
  o += box(x, y + h - 170, W, 170, "border-radius:0 0 14px 14px;background:linear-gradient(#0000,#000b)");
  o += txt(17, y + 9, 'Hourtin <span style="font-weight:700;font-size:14px">à 20 h</span>', 15, 800) + pill(17, y + 34, '<span style="display:inline-block;width:7px;height:7px;border-radius:4px;background:#ff5a55;margin-right:5px"></span>Modèles', 76);
  o += pill(R - dx - 134, y + 8, "Vue large", 80) + pill(R - dx - 48, y + 8, "2D", 40) + txt(R - dx - 34, y + 38, "© IGN", 10, 500);
  const b = y + h, c = [x + W * .13, x + W * .46, x + W * .83];
  [x + W * .25, x + W * .69].forEach(v => o += box(v, b - 85, 1, 68, "background:#fff3"));
  o += mid(c[0], b - 92, "Vent", 11, 700) + txt(x + 4, b - 72, tri(112, 18, "#ef4444"), 12) + txt(x + 8, b - 51, "ONO", 10, 800, "#ef4444") + txt(x + 34, b - 80, "45", 36, 800) + mid(c[0] + 6, b - 42, "km/h", 10, 700) + mid(c[0], b - 29, 'rafales <span style="font-size:17px;font-weight:800">68</span> km/h', 9, 500);
  o += mid(c[1], b - 92, "Houle", 11, 700) + mid(c[1], b - 80, '5,0<span style="font-size:13px"> m</span>&nbsp; 14<span style="font-size:13px"> s</span>', 36, 800) + mid(c[1], b - 36, "9086 kJ", 10, 700) + mid(c[1], b - 22, tri(112, 10, "#fff") + " ONO 294°", 10, 700);
  o += mid(c[2], b - 92, "Marée", 11, 700) + mid(c[2], b - 80, "Haute", 9, 700) + mid(c[2] - 26, b - 68, "11:03", 12, 700, "#c5d5dd") + mid(c[2] + 25, b - 68, "23:39", 13, 800, "#ffe08a");
  o += box(c[2] - 40, b - 52, 72, 13, "border:1.5px solid #fff;border-radius:7px;background:linear-gradient(90deg,#1c7fc4 45%,#0006 45%);font-size:9px;font-weight:800;line-height:10px;text-align:right;padding-right:6px", "3 h 39") + mid(c[2] + 42, b - 52, "55", 11, 800);
  o += mid(c[2] - 26, b - 37, "4:19", 12, 700, "#c5d5dd") + mid(c[2] + 25, b - 37, "16:55", 12, 700, "#c5d5dd") + mid(c[2], b - 22, "Basse", 9, 700);
  return o + box(x + W / 2 - 21, b - 1, 42, 4, "border-radius:2px;background:#9aa9b3");
}
// Deuxième tour : A validée, « Où surfer » dans les boutons, scène moins haute, prévisions du bas remontées.
const QUATRE = [["Gear", "Réglages"], ["Where", "Où surfer"], ["Journal", "Carnet"], ["Theme", "Thème"]];
const quatre = () => QUATRE.map(([n, l], i) => box(340, 133 + i * 43, 48, 40, "border-radius:12px;border:1px solid #ffffff38;box-shadow:0 2px 4px #0006;background:linear-gradient(#173343e0,#0e1f2ae0);display:flex;flex-direction:column;align-items:center;justify-content:center", icon(n, 19) + `<span style="font-size:8.5px;font-weight:700;line-height:10px;white-space:nowrap">${l}</span>`)).join("");
const carte = (y, h, c) => box(6, y, 388, h, "border-radius:14px;background:#10232f;overflow:hidden", c);
const svg = (w, h, c) => `<svg width="${w}" height="${h}" style="position:absolute;left:0;top:0;overflow:visible">${c}</svg>`;
const courbe = (pts) => pts.reduce((d, [x, y], i) => { if (!i) return `M${x} ${y}`; const [a, b] = pts[i - 1], m = (a + x) / 2; return d + ` C${m} ${b} ${m} ${y} ${x} ${y}`; }, "");
// les heures : coordonnées dans la carte ; la courbe prend toute la hauteur gagnée
function heures(y, h) {
  let o = "";
  [46, 51, 43, 55, 50, 48, 52].forEach((v, i) => { const x = 12 + i * 48.5; o += mid(x, 3, tri([90, 112, 90, 90, 112, 90, 112][i], 9, "#e53935"), 10) + mid(x, 17, v, 10, 700); });
  o += mid(351, 1, tri(112, 12, "#e53935"), 10) + mid(351, 17, "ONO", 8.5, 800, "#ef4444") + mid(351, 27, "45", 11, 800) + box(341, 41, 20, 2, "background:#e53935");
  const g = h - 66 - 46, X = [0, 32, 70, 200, 300, 351, 388], Y = [1, .5, .3, .12, .1, .09, .12].map(k => 48 + k * g);
  const d = courbe(X.map((x, i) => [x, Y[i]]));
  o += svg(388, h, `<defs><linearGradient id="h${h}" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#2a6e86" stop-opacity=".9"/><stop offset="1" stop-color="#2a6e86" stop-opacity="0"/></linearGradient><linearGradient id="l${h}" gradientUnits="userSpaceOnUse" x1="0" x2="388" y1="0" y2="0"><stop offset=".1" stop-color="#e53935"/><stop offset=".2" stop-color="#ff9a1f"/></linearGradient></defs><path d="${d} L388 ${h - 52} L0 ${h - 52}Z" fill="url(#h${h})"/><path d="${d}" fill="none" stroke="url(#l${h})" stroke-width="2.5"/><circle cx="32" cy="${Y[1]}" r="3.5" fill="#92dcfb"/><circle cx="351" cy="${Y[5]}" r="4" fill="#fff"/>`);
  o += txt(6, 34, "5,0", 9.5) + txt(32, Y[1] - 17, "Now", 9.5, 700, "#92dcfb", "transform:translateX(-50%)") + mid(351, Y[5] + 5, "5,0", 10, 700) + txt(6, h - 68, "2,1", 9.5);
  [[48, "rain"], [134, "rain"], [219, "sun"], [315, "rain"]].forEach(([x, t]) => o += mid(x, h - 51, t === "sun" ? '<span style="display:inline-block;width:11px;height:6px;border-radius:5px;background:#b8c4cc"></span>' : meteo(210, 235, 12, 12), 10));
  ["#1a2d38", "#1a2d38", "#1a2d38", "#1a2d38", "#554a33", "#937944", "#c79c48", "#efb950", "#ffc452", "#efb950", "#c79c48", "#937944", "#554a33", "#1a2d38"].forEach((c, i) => o += box(2 + i * 24.2, h - 34, 22, 11, `border-radius:3px;background:${c}`));
  o += box(340, h - 35, 23, 13, "border:1.5px solid #fff;border-radius:4px");
  [[12, "0 h"], [36, "3 h"], [58, "6 h"], [182, "12 h"], [255, "15 h"]].forEach(([x, t]) => o += mid(x, h - 18, t, 10.5, 700, "#9fb0bb"));
  o += mid(101, h - 19, "8 h 43", 11.5, 800, "#ffc452") + mid(314, h - 19, "17 h 30", 11.5, 800, "#ffc452") + box(334, h - 18, 35, 14, "border-radius:6px;background:#92dcfb") + mid(351, h - 18, "20 h", 10.5, 800, "#08141c", "text-shadow:none");
  return carte(y, h, o);
}
function semaine(y, h) {
  const g = h - 66 - 36, H = [4.9, 4.6, 3.6, 2.1, 1.2, 2.7, 3.2], T = [13, 13, 13, 11, 9, 10, 14];
  const pts = H.map((v, i) => [27 + i * 55.6, 20 + (4.9 - v) / 3.7 * g]);
  const d = courbe([[0, pts[0][1]], ...pts, [388, pts[6][1]]]);
  let o = box(0, 0, 55, h, "background:#ffffff0f") + svg(388, h, `<defs><linearGradient id="s${h}" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#2a6e86" stop-opacity=".8"/><stop offset="1" stop-color="#2a6e86" stop-opacity="0"/></linearGradient></defs><path d="${d} L388 ${h - 40} L0 ${h - 40}Z" fill="url(#s${h})"/>` + [1, 2, 3, 4, 5, 6].map(i => `<path d="M${i * 55.4} 14V${h - 30}" stroke="#ffffff30" stroke-dasharray="2 5"/>`).join("") + `<path d="${d}" fill="none" stroke="#92dcfb" stroke-width="2"/>` + pts.map(([x, py], i) => `<circle cx="${x}" cy="${py}" r="${i ? 2 : 4}" fill="#fff"/>`).join(""));
  pts.forEach(([x, py], i) => o += mid(x, py - 17, String(H[i]).replace(".", ",") + " m", 11.5, 800) + mid(x, py + 4, T[i] + " s", 9.5, 700, "#b4c5ce"));
  ["Auj. 31", "Dem. 1", "sam. 2", "dim. 3", "lun. 4", "mar. 5", "mer. 6"].forEach((j, i) => {
    const x = pts[i][0], c = ["#e53935", "#e53935", "#e53935", "#ff9a1f", "#ff9a1f", "#e53935", "#e53935"][i];
    o += mid(x, h - 56, tri([112, 90, 135, 180, 200, 65, 90][i], 10, c) + " " + [50, 82, 26, 11, 18, 28, 26][i], 11, 800, c);
    if (!i) o += box(3, h - 37, 48, 34, "border-radius:10px;background:#92dcfb");
    o += mid(x, h - 33, j, 10.5, 800, i ? "#fff" : "#08141c", i ? "" : "text-shadow:none");
    const s = [["#ff9a1f", "#ff9a1f", "#ff9a1f"], ["#ff9a1f", "#ff9a1f", "#ff9a1f"], ["#ff9a1f", "#e53935", "#ff9a1f"], ["#2bd47a", "#2bd47a", "#2bd47a"], ["#1e9e8a", "#1e9e8a", "#1e9e8a"], ["#e53935", "#e53935", "#e53935"], ["#ff9a1f", "#e53935", "#e53935"]][i];
    s.forEach((k, n) => o += box(x - 18 + n * 13, h - 13, 11, 3.5, `border-radius:2px;background:${k}`));
  });
  return carte(y, h, o);
}
// S : hauteur de la scène (398 aujourd'hui)
function v2(S) {
  const D = 398 - S, hh = Math.round(140 + D * .45), y = 127 + S + 5, hs = 818 - y - hh - 6;
  return box(0, 0, 400, 845, "background:#08141c;overflow:hidden", header(false) + motivation(388) + scene(388, 54, S) + quatre() + heures(y, hh) + semaine(y + hh + 6, hs) + crop(0, 822, 400, 23));
}
const titres = [[398, "A : scène comme aujourd'hui"], [330, "A1 : scène un peu plus basse"], [275, "A2 : scène nettement plus basse"]];
const html = `<!doctype html><meta charset=utf-8><style>${face}*{box-sizing:border-box;margin:0;padding:0;font-family:B;color:inherit}body{color:#fff;width:1264px;height:900px;background:#d9dee2;position:relative}</style>`
  + titres.map(([S, t], i) => box(16 + i * 416, 10, 400, 24, "font-size:18px;font-weight:700;color:#111;white-space:nowrap", t) + box(16 + i * 416, 42, 400, 845, "", v2(S))).join("");
(async () => {
  const b = await chromium.launch(), p = await b.newPage({ deviceScaleFactor: 2, viewport: { width: 1264, height: 900 } });
  await p.setContent(html); await p.evaluate(() => document.fonts.ready);
  await p.screenshot({ path: __dirname + "/maquette-2.png" }); await b.close();
})();
