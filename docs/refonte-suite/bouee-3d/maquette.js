// Maquette : la bouée la plus proche dans la vue du ciel. Rien de tout cela n'est dans l'appli.
// La scène est la vraie (mer3d.html), la bouée et la fiche sont dessinées par-dessus. Mesures : exemples.
// Usage : git worktree add --detach /chemin/uni origin/unified
//         node maquette.js /chemin/uni   (écrit scene.png et toucher.png à côté de ce fichier)
const fs = require('fs'), os = require('os'), path = require('path');
const { chromium } = require('playwright');
const uni = process.argv[2], ici = __dirname;
const tmp = fs.mkdtempSync(path.join(os.tmpdir(), 'bouee-'));
fs.cpSync(path.join(uni, 'app/src/main/assets'), tmp, { recursive: true });
const page3d = path.join(tmp, 'mer3d.html');
const html = fs.readFileSync(page3d, 'utf8');
if (!html.includes('MV=calcMV();window.__hor=hor;')) throw new Error('mer3d.html a changé');
fs.writeFileSync(page3d, html.replace('MV=calcMV();window.__hor=hor;', 'MV=calcMV();window.__MV=MV;window.__hor=hor;'));
const police = n => 'data:font/ttf;base64,' + fs.readFileSync(path.join(uni, `shared/src/commonMain/composeResources/font/barlow_${n}.ttf`)).toString('base64');

// Distance réelle, même calcul que BuoyCatalog : Montalivet -> Cap Ferret.
const km = (a, b, c, d) => { const r = Math.PI / 180, x = Math.sin((c - a) * r / 2) ** 2 + Math.cos(a * r) * Math.cos(c * r) * Math.sin((d - b) * r / 2) ** 2; return Math.round(2 * 6371 * Math.asin(Math.sqrt(x))); };
const DIST = km(45.38, -1.159, 44.6525, -1.4467);

const s = v => Array(24).fill(v);
const jour = { cle: 'Montalivet', heure: 15, h: s(1.4), p: s(11), wind: s(9), raf: s(13), dir: s(90), cover: s(15), rain: s(0), lever: 8.6, coucher: 17.4, face: 270, ville: 'montalivet', maree: [[5, 0], [11.2, 1], [17.4, 0], [23.6, 1]], coef: 70, zoom: 0 };

function poser([dist, f]) {
  const css = document.createElement('style');
  css.textContent = `@font-face{font-family:B;font-weight:400;src:url(${f.r})}@font-face{font-family:B;font-weight:500;src:url(${f.m})}@font-face{font-family:B;font-weight:700;src:url(${f.b})}@font-face{font-family:B;font-weight:800;src:url(${f.x})}
  .o{position:fixed;font-family:B;color:#eef6fa;z-index:99}`;
  document.head.append(css);
  // La bouée : un point de la mer, loin vers l'horizon. Dessin provisoire, en attendant l'image générée.
  const M = window.__MV, p = [-190, 1, 850, 1], q = [0, 1, 2, 3].map(r => p.reduce((t, v, c) => t + M[c * 4 + r] * v, 0));
  const box = document.getElementById('sky').parentElement.querySelector('canvas:not(#sky)')?.getBoundingClientRect() || { left: 0, top: 0, width: innerWidth, height: innerHeight };
  const cv = document.getElementById('mer').getBoundingClientRect();
  const x = cv.left + (q[0] / q[3] + 1) / 2 * cv.width, y = cv.top + (1 - q[1] / q[3]) / 2 * cv.height;
  const b = document.createElement('div'); b.className = 'o'; b.id = 'bouee';
  b.style.cssText = `left:${x - 6}px;top:${y - 13}px;width:12px;height:16px;opacity:.9`;
  b.innerHTML = `<svg width="12" height="16" viewBox="0 0 12 16">
    <ellipse cx="6" cy="13.4" rx="5.5" ry="1.4" fill="#eaf6fa" fill-opacity=".45"/>
    <path d="M6 8V2" stroke="#24333d" stroke-width="1"/><circle cx="6" cy="2" r="1" fill="#f2f6f8"/>
    <path d="M2.5 11.5a3.500 4 0 0 1 7 0c0 1.200-1.500 2-3.500 2s-3.500-.8-3.500-2z" fill="#e8ad1c"/></svg>`;
  document.body.append(b);
  console.log('bouee', Math.round(x), Math.round(y));
  const c = document.createElement('div'); c.className = 'o';
  c.style.cssText = 'right:7px;bottom:5px;font-size:10px;opacity:.85;text-shadow:0 1px 2px #000'; c.textContent = '© IGN';
  document.body.append(c);
}

function fiche(dist) {
  const b = document.getElementById('bouee').getBoundingClientRect(), x = b.left + 6;
  const c = document.createElement('div'); c.className = 'o';
  c.style.cssText = `left:${Math.max(8, Math.min(x - 85, innerWidth - 178))}px;top:${b.bottom + 6}px;width:170px;box-sizing:border-box;padding:6px 10px 7px;border-radius:10px;border:1px solid rgba(47,106,122,.45);background:rgba(10,32,46,.84);text-align:center;white-space:nowrap`;
  c.innerHTML = `<div style="font-weight:500;font-size:13px">1,6 m · 11 s · ONO</div>
    <div style="color:#9fb0bb;font-size:10.5px;margin-top:2px">Cap Ferret · ${dist} km · 14 h 30</div>`;
  document.body.append(c);
}

(async () => {
  const nav = await chromium.launch({ args: ['--use-gl=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist', '--allow-file-access-from-files'] });
  const p = await nav.newPage({ viewport: { width: 400, height: 430 }, deviceScaleFactor: 2 });
  p.on('pageerror', e => console.log(e.message));
  await p.goto('file://' + page3d + '?q=1&essai=' + encodeURIComponent(JSON.stringify(jour)));
  await p.waitForFunction(() => window.__MV && window.__zc < 0.01, null, { timeout: 90000 });
  await p.waitForTimeout(6000);
  p.on('console', m => console.log(m.text()));
  await p.evaluate(poser, [DIST, { r: police('regular'), m: police('medium'), b: police('bold'), x: police('extrabold') }]);
  await p.screenshot({ path: path.join(ici, 'scene.png') });
  await p.evaluate(fiche, DIST);
  await p.screenshot({ path: path.join(ici, 'toucher.png') });
  await nav.close();
  fs.rmSync(tmp, { recursive: true, force: true });
  console.log(DIST, 'km');
})();
