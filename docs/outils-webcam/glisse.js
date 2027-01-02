// Glisse le doigt sur la fausse caméra de simule.js, sauts de 60 à 300 ms : arrive-t-on où on veut, et en combien de temps ? node glisse.js
const fs = require('fs'), path = require('path');
const src = fs.readFileSync(path.join(__dirname, '../../app/src/main/assets/camvagues.js'), 'utf8')
  .replace(/function lis\(\) \{.*\}\n/, 'function lis() { return { c: .8, p: __pos(V.currentTime) }; }\n').replace('var R = null, total = 1', 'var R = [1], total = 1573');
const CYC = []; { let p = 0; const pause = n => { for (let i = 0; i < n; i++) CYC.push(p); }, va = (c, v) => { while (Math.abs(c - p) > v / 2) { p += Math.sign(c - p) * v; CYC.push(p); } p = c; };
  pause(12); va(467, 10); pause(12); va(1093, 10); pause(12); va(467, 10); pause(10); va(0, 10); }
function essai(depart, z, a, b, ouverte) {
  const N = CYC.length, pos = t => { const u = ((t + depart) % N + N) % N, i = Math.floor(u); return CYC[i] + (CYC[(i + 1) % N] - CYC[i]) * (u - i); };
  let now = 0, tick, ct = 70, joue = true, saut = null, sauts = 0; const cb = [], fin = () => 120 + Math.floor(now / 10) * 10;
  const v = { videoWidth: 1920, videoHeight: 1080, readyState: 4, get seeking() { return saut !== null; }, get currentTime() { return ct; }, set currentTime(t) { ct = t; sauts++; saut = now + .06 + .24 * ((sauts * 7 % 5) / 5); },
    play() { joue = true; }, pause() { joue = false; }, addEventListener(n, f) { cb.push(f); }, getBoundingClientRect: () => ({ left: 0, top: 0, width: 286, height: 161 }) };
  v.seekable = { length: 1, start: () => fin() - 120, end: fin }; v.buffered = { length: 1, start: () => 0, end: fin };
  let vu = false; const fige = { style: { set cssText(x) { vu = true; }, set display(x) { vu = x !== 'none'; }, get display() { return vu ? 'block' : 'none'; } }, getContext: () => ({ drawImage() {} }) };
  const w = {}; new Function('window', 'document', 'setInterval', 'innerWidth', 'Date', '__pos', src)(w, { querySelector: () => v, createElement: () => fige, body: { appendChild() {} } }, f => { tick = f; }, 286, { now: () => now * 1000 }, pos);
  let der = 0; const passe = s => { for (const f = now + s; now < f;) { now += .02; if (saut !== null && now >= saut) { saut = null; cb.forEach(f => f()); } if (joue && saut === null) ct = Math.min(ct + .02, fin() - .5); if (now - der > .4) { der = now; w.CamVagues.regle(true, a, b, z, 0, false); tick(); } } };
  passe(ouverte); const R = [];
  for (const D of [-.7, -.7, .7, .7, .3]) {
    const i = w.CamVagues._(); if (i.phase === 'cherche' || i.phase === 'avance' || i.x === null) { passe(3); continue; }
    const x0 = pos(ct), l = 240 / z, but = Math.max(0, Math.min(1093, Math.max(a * 1573 + l - 240, Math.min(b * 1573 - l - 240, x0 - D * 480 / z))));
    for (let k = 1; k <= 10; k++) { w.CamVagues.glisse(D * k / 10); passe(.05); }
    const t0 = now; let arrive = null; while (now - t0 < 6) { if (saut === null && Math.abs(pos(ct) - but) < 9) { arrive = now - t0; break; } passe(.04); }
    const e = Math.abs(pos(ct) - but); const dans1 = CYC.some((_, i) => { const t = fin() - 118 + i; return t < fin() && Math.abs(pos(t) - but) < 9; });
    w.CamVagues.lache(); const f = vu; passe(1); R.push({ e, arrive, dans1, saute: Math.abs(pos(ct) - but), f }); passe(4);
  }
  return R;
}
for (const [a, b, z] of [[.1, .82, 1], [.1, .82, 2], [.25, .6, 2]]) for (const o of [15, 150]) {
  const T = []; for (let d = 0; d < CYC.length; d += 11) T.push(...essai(d, z, a, b, o));
  const P = T.filter(r => r.dans1), ok = P.filter(r => r.arrive !== null), t = ok.map(r => r.arrive).sort((x, y) => x - y), nb = P.length;
  console.log(`zone ${a}-${b} zoom ${z}, ouverte depuis ${o} s : ${T.length} gestes, ${nb} vers un endroit filmé, arrivé ${(100 * ok.length / nb).toFixed(0)} %, attente médiane ${(t[t.length >> 1] || 0).toFixed(2)} s, 95 % ${(t[Math.floor(t.length * .95)] || 0).toFixed(2)} s, saute après lâcher ${(100 * ok.filter(r => r.saute > 60).length / nb).toFixed(0)} %, écart des ratés ${P.filter(r => r.arrive === null).map(r => Math.round(r.e)).sort((x, y) => x - y).join(' ') || 0}, saut médian ${Math.round(ok.map(r => r.saute).filter(x => x > 60).sort((x, y) => x - y)[Math.floor(ok.filter(r => r.saute > 60).length / 2)] || 0)}, resté figé ${T.filter(r => r.f).length}`);
}
