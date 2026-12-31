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
function scene(W, dx) {
  const x = 6, y = 127, h = 398, R = x + W;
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
const TOUCHES = [["Gear", "Réglages"], ["Journal", "Carnet"], ["Theme", "Thème"]];
const touches = (x, y, fond) => TOUCHES.map(([n, l], i) => box(x, y + i * 49, 48, 45, `border-radius:13px;border:1px solid #ffffff38;box-shadow:0 2px 4px #0006;background:${fond};display:flex;flex-direction:column;align-items:center;justify-content:center`, icon(n) + `<span style="font-size:8.5px;font-weight:700;line-height:11px">${l}</span>`)).join("");
const bas = crop(0, 529, 400, 316);
const ecran = (mode) => {
  let o = header(mode === "actuel") + bas;
  if (mode === "actuel") o += motivation(388) + scene(388, 0);
  if (mode === "A") o += motivation(388) + scene(388, 54) + touches(340, 135, "linear-gradient(#173343e0,#0e1f2ae0)");
  if (mode === "B") o += motivation(332) + scene(332, 0) + box(342, 68, 52, 457, "border-radius:14px;background:#10232f") + touches(344, 70, "linear-gradient(#173343,#0e1f2a)");
  return box(0, 0, 400, 845, "background:#08141c;overflow:hidden", o);
};
const titres = [["actuel", "Actuel"], ["A", "A : boutons posés sur la scène"], ["B", "B : colonne à côté"]];
const html = `<!doctype html><meta charset=utf-8><style>${face}*{box-sizing:border-box;margin:0;padding:0;font-family:B;color:inherit}body{color:#fff;width:1264px;height:900px;background:#d9dee2;position:relative}</style>`
  + titres.map(([m, t], i) => box(16 + i * 416, 10, 400, 24, "font-size:18px;font-weight:700;color:#111;white-space:nowrap", t) + box(16 + i * 416, 42, 400, 845, "", ecran(m))).join("");
(async () => {
  const b = await chromium.launch(), p = await b.newPage({ deviceScaleFactor: 2, viewport: { width: 1264, height: 900 } });
  await p.setContent(html); await p.evaluate(() => document.fonts.ready);
  await p.screenshot({ path: __dirname + "/maquette.png" }); await b.close();
})();
