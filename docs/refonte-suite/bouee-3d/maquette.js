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
  // La bouée : un point de la mer, projeté avec la caméra de la scène.
  const M = window.__MV, p = [62, 1, 95, 1], q = [0, 1, 2, 3].map(r => p.reduce((t, v, c) => t + M[c * 4 + r] * v, 0));
  const box = document.getElementById('cv')?.getBoundingClientRect() || document.getElementById('mer').getBoundingClientRect();
  const x = box.left + (q[0] / q[3] + 1) / 2 * box.width, y = box.top + (1 - q[1] / q[3]) / 2 * box.height;
  const b = document.createElement('div'); b.className = 'o'; b.id = 'bouee';
  b.style.cssText = `left:${x - 30}px;top:${y - 46}px;width:60px;height:62px`;
  b.innerHTML = `<svg width="60" height="62" viewBox="0 0 60 62">
    <ellipse cx="30" cy="47" rx="19" ry="5.5" fill="none" stroke="#eaf6fa" stroke-opacity=".75" stroke-width="1.4"/>
    <ellipse cx="33" cy="49" rx="13" ry="3.6" fill="#04202e" fill-opacity=".4"/>
    <path d="M30 27V12" stroke="#2b3a44" stroke-width="2.2"/><circle cx="30" cy="11" r="3" fill="#fff" stroke="#2b3a44" stroke-width="1.2"/>
    <path d="M17 41a13 14 0 0 1 26 0c0 4-6 6.500-13 6.500s-13-2.500-13-6.500z" fill="#ffc21a" stroke="#5a3d00" stroke-width="1.100"/>
    <path d="M18 39c7 3 17 3 24 0" fill="none" stroke="#8a5d00" stroke-width="1.600"/>
    <path d="M22 33c2-3 4-4 6-4.500" fill="none" stroke="#fff" stroke-opacity=".8" stroke-width="2" stroke-linecap="round"/></svg>`;
  document.body.append(b);
  const n = document.createElement('div'); n.className = 'o';
  n.style.cssText = `left:${x}px;top:${y + 8}px;transform:translateX(-50%);text-align:center;line-height:1.15;white-space:nowrap;text-shadow:0 1px 3px #000,0 0 6px rgba(0,0,0,.6)`;
  n.innerHTML = `<div style="font-weight:700;font-size:13px">Cap Ferret</div><div style="font-weight:500;font-size:11px;color:#d3e0e7">${dist} km</div>`;
  document.body.append(n);
  const c = document.createElement('div'); c.className = 'o';
  c.style.cssText = 'right:7px;bottom:5px;font-size:10px;opacity:.85;text-shadow:0 1px 2px #000'; c.textContent = '© IGN';
  document.body.append(c);
}

function fiche(dist) {
  const b = document.getElementById('bouee').getBoundingClientRect();
  const halo = document.createElement('div'); halo.className = 'o';
  halo.style.cssText = `left:${b.left + 9}px;top:${b.top + 40}px;width:38px;height:11px;border-radius:50%;border:2px solid #8FD8FF;box-shadow:0 0 10px #27c5e8`;
  document.body.append(halo);
  const c = document.createElement('div'); c.className = 'o';
  c.style.cssText = 'left:10px;right:10px;bottom:22px;padding:12px 16px 13px;border-radius:16px;border:1px solid rgba(47,106,122,.6);background:linear-gradient(rgba(10,42,58,.93),rgba(10,28,42,.97))';
  const g = 'color:#9fb0bb;font-size:12px';
  c.innerHTML = `<div style="display:flex;justify-content:space-between;align-items:baseline"><span style="font-weight:700;font-size:17px">Bouée Cap Ferret</span><span style="${g}">${dist} km</span></div>
    <div style="display:flex;justify-content:space-between;align-items:flex-end;margin-top:8px">
      <div><div style="font-weight:800;font-size:32px;line-height:1">1,6 m</div><div style="${g};margin-top:4px">max 2,7 m</div></div>
      <div><div style="font-weight:800;font-size:32px;line-height:1">11 s</div><div style="${g};margin-top:4px">période</div></div>
      <div style="text-align:right"><div style="font-weight:800;font-size:32px;line-height:1;display:flex;align-items:center;gap:6px">
        <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="#8FD8FF" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="transform:rotate(112deg)"><path d="M12 20V4M6 10l6-6 6 6"/></svg>ONO</div>
        <div style="${g};margin-top:4px">292°</div></div>
    </div>
    <div style="${g};margin-top:10px">mesuré à 14 h 30</div>`;
  document.body.append(c);
}

(async () => {
  const nav = await chromium.launch({ args: ['--use-gl=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist', '--allow-file-access-from-files'] });
  const p = await nav.newPage({ viewport: { width: 400, height: 430 }, deviceScaleFactor: 2 });
  p.on('pageerror', e => console.log(e.message));
  await p.goto('file://' + page3d + '?q=1&essai=' + encodeURIComponent(JSON.stringify(jour)));
  await p.waitForFunction(() => window.__MV && window.__zc < 0.01, null, { timeout: 90000 });
  await p.waitForTimeout(6000);
  await p.evaluate(poser, [DIST, { r: police('regular'), m: police('medium'), b: police('bold'), x: police('extrabold') }]);
  await p.screenshot({ path: path.join(ici, 'scene.png') });
  await p.evaluate(fiche, DIST);
  await p.screenshot({ path: path.join(ici, 'toucher.png') });
  await nav.close();
  fs.rmSync(tmp, { recursive: true, force: true });
  console.log(DIST, 'km');
})();
