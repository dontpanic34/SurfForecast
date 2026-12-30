// Joue camvagues.js en accéléré contre une fausse caméra (mêmes vitesse et pauses que Montalivet). node simule.js
const fs = require('fs'), path = require('path');
const src = fs.readFileSync(path.join(__dirname, '../../app/src/main/assets/camvagues.js'), 'utf8')
  .replace(/function lis\(\) \{.*\}\n/, 'function lis() { return { c: .8, p: __pos(V.currentTime) }; }\n').replace("var R = null, total = 1", "var R = [1], total = 1573");
const CYC = []; { let p = 0; const pause = n => { for (let i = 0; i < n; i++) CYC.push(p); }, va = (c, v) => { while (Math.abs(c - p) > v / 2) { p += Math.sign(c - p) * v; CYC.push(p); } p = c; };
  pause(12); va(467, 10); pause(12); va(1093, 10); pause(12); va(467, 10); pause(10); va(0, 10); }
function essai(a, b, depart, z) {
  let now = 0, tick, v = { videoWidth: 1920, videoHeight: 1080, readyState: 4, seeking: false, currentTime: 70, play() {}, getBoundingClientRect: () => ({ left: 0, top: 0, width: 360, height: 161 }) };
  const fin = () => 120 + Math.floor(now / 10) * 10; v.seekable = { length: 1, start: () => fin() - 120, end: fin }; v.buffered = { length: 1, start: () => 0, end: fin };
  const fige = { style: {}, getContext: () => ({ drawImage() {} }) };
  const w = {}; new Function('window', 'document', 'setInterval', 'innerWidth', 'Date', '__pos', src)(w, { querySelector: () => v, createElement: () => fige, body: { appendChild() {} } }, f => { tick = f; }, 360, { now: () => now * 1000 }, t => CYC[((Math.floor(t) + depart) % CYC.length + CYC.length) % CYC.length]);
  let n = 0, hors = 0, fig = 0, dir = 0, max = 0;
  for (let i = 0; i < 3600 / .4; i++) {
    now += .4; v.currentTime = Math.min(v.currentTime + .4, fin() - .5);
    w.CamVagues.regle(true, a, b, z, 0, false); tick();
    if (now < 15) continue;                            // ouverture
    n++; const f = fige.style.cssText && /display:block/.test(fige.style.cssText) && fige.style.display !== 'none'; if (/display:block/.test(fige.style.cssText || '') === false) {}
    const cache = fige.vu(); if (cache) fig++; else {
      const p = CYC[((Math.floor(v.currentTime) + depart) % CYC.length + CYC.length) % CYC.length], l = (p + 240) / 1573, larg = 480 * 1 / z / 1573 / 2;
      if (l - larg < a - .02 || l + larg > b + .02) hors++; }
    const e = w.CamVagues.etat().split(';'); if (e[0] === 'direct') dir++; max = Math.max(max, +e[1]);
  }
  return { hors, fig, dir, n, max };
}
// l'affichage de l'image figée : cssText la montre, display='none' la cache
const style = () => { let vu = false; return { s: { set cssText(x) { vu = true; }, get cssText() { return ''; }, set display(x) { vu = x !== 'none'; }, get display() { return vu ? 'block' : 'none'; } }, vu: () => vu }; };
const brut = essai.toString().replace("{ style: {}, getContext", "{ ...(s => ({ style: s.s, vu: s.vu }))(style()), getContext"); eval('var essai2=' + brut);
for (const [a, b, z] of [[.1, .82, 1], [.1, .82, 2], [.05, .7, 1], [.25, .6, 2]]) {
  let t = { hors: 0, fig: 0, dir: 0, n: 0, max: 0 };
  for (let d = 0; d < CYC.length; d += 29) { const r = essai2(a, b, d, z); for (const k in t) t[k] = k === 'max' ? Math.max(t[k], r[k]) : t[k] + r[k]; }
  const pc = x => (100 * x / t.n).toFixed(1) + ' %'; console.log(`zone ${a}-${b} zoom ${z} : hors zone ${pc(t.hors)}, image figée ${pc(t.fig)}, direct ${pc(t.dir)}, retard max ${t.max} s`);
}
