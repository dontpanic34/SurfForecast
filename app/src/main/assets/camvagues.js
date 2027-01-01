/*
 * « Vagues seulement » : quand une webcam qui tourne quitte les vagues, rejoue le dernier passage dessus, puis revient au direct.
 * Injecté dans le lecteur Viewsurf par InlineSpotCam. Rien n'est enregistré : on recule dans ce que le lecteur garde déjà (2 minutes).
 * La position est lue en comparant le bas de l'image (sable, barrières : ce qui ne bouge pas) à des images repères.
 * Positions en « points » : une image fait 480 points de large, la plage entière `total`.
 */
(function () {
  if (window.CamVagues) return;
  var LG = 120, HT = 22, PAS = 21, IMG = 480;           // image réduite ; décalages essayés de part et d'autre
  var SEUIL = .30, DIRECT = 20, BOUCLE = 90, REPRISE = 25; // ressemblance minimale ; marge du direct, longueur rejouée, puis reprises courtes (secondes)

  // Garde les détails (barrières, traces), efface la lumière du jour.
  function traits(g) {
    var o = new Float32Array(LG * HT), R = 4;
    for (var y = 0; y < HT; y++) for (var x = 0; x < LG; x++) {
      var s = 0, q = 0, n = 0;
      for (var j = Math.max(0, y - 2); j <= Math.min(HT - 1, y + 2); j++)
        for (var i = Math.max(0, x - R); i <= Math.min(LG - 1, x + R); i++) { var a = g[j * LG + i]; s += a; q += a * a; n++; }
      var m = s / n;
      o[y * LG + x] = (g[y * LG + x] - m) / (Math.sqrt(Math.max(0, q / n - m * m)) + 4);
    }
    return o;
  }
  function gris(d) { var g = new Float32Array(LG * HT); for (var i = 0; i < g.length; i++) g[i] = .3 * d[i * 4] + .59 * d[i * 4 + 1] + .11 * d[i * 4 + 2]; return g; }
  function ressemble(a, b, d) {                         // b décalée de d colonnes par rapport à a
    var ab = 0, aa = 0, bb = 0, x0 = Math.max(0, d), x1 = LG + Math.min(0, d);
    for (var y = 0; y < HT; y++) for (var x = x0, k = y * LG; x < x1; x++) { var p = a[k + x], q = b[k + x - d]; ab += p * q; aa += p * p; bb += q * q; }
    return ab / Math.sqrt(aa * bb + 1e-6);
  }
  // Position du bord gauche de l'image sur la plage, et ressemblance.
  function trouve(f, R) {
    var m = { c: -1, p: 0 };
    for (var r = 0; r < R.length; r++) for (var d = -PAS; d <= PAS; d++) { var c = ressemble(R[r].f, f, d); if (c > m.c) m = { c: c, p: R[r].p + d * IMG / LG }; }
    return m;
  }

  var R = null, total = 1, V = null, c = document.createElement('canvas'), g = c.getContext('2d', { willReadFrequently: true });
  c.width = LG; c.height = HT;
  var S = { on: false, a: 0, b: 1, z: 1, dx: 0, lire: false };
  var H = [], phase = 'direct', x = null, perdu = 0, dehors = 0, sonde = 0, essai = 0, fige = null, occupe = false, repli = 0, reprises = 0;

  function video() { V = document.querySelector('video'); return V && V.videoWidth && V.readyState >= 2 && V.seekable.length ? V : null; }
  function fin() { return V.seekable.end(V.seekable.length - 1); }
  function debut() {                                    // le plus loin où l'on peut reculer d'un trait jusqu'à t
    var d = V.seekable.start(0);
    d = Math.max(d, fin() - 118);
    for (var i = 0; i < V.buffered.length; i++) if (V.buffered.start(i) < d && V.buffered.end(i) >= d) d = V.buffered.start(i);
    return d + 1;
  }
  function lis() { g.drawImage(V, 0, V.videoHeight * 2 / 3, V.videoWidth, V.videoHeight / 3, 0, 0, LG, HT); return trouve(traits(gris(g.getImageData(0, 0, LG, HT).data)), R); }
  // Part de l'image réellement visible, selon le zoom de l'appli.
  function vue() {
    var r = V.getBoundingClientRect(), W = innerWidth || 1, h = Math.min(r.height, r.width * V.videoHeight / V.videoWidth), w = h * V.videoWidth / V.videoHeight, l = r.left + (r.width - w) / 2;
    function u(e) { return Math.min(1, Math.max(0, ((.5 + (e - .5 - S.dx) / S.z) * W - l) / w)); }
    return [u(0), u(1)];
  }
  function dans(p) {
    var v = vue(), g0 = (p + v[0] * IMG) / total, d0 = (p + v[1] * IMG) / total, m = (g0 + d0) / 2, l = (d0 - g0) / 2;
    var a = S.a + l, b = S.b - l, o = (S.a + S.b) / 2;
    if (b - a < .1) { a = o - .05; b = o + .05; }       // zone plus étroite que l'image : on garde son milieu
    a = Math.min(a, (total - IMG * (1 - v[0] / 2 - v[1] / 2)) / total - .02); b = Math.max(b, IMG * (v[0] + v[1]) / 2 / total + .02);
    return m >= a - .004 && m <= b + .004;
  }
  // Dernière image montrée, gardée le temps d'aller voir ailleurs : la dune n'apparaît pas.
  function cache(oui) {
    if (!oui) { if (fige) fige.style.display = 'none'; return; }
    if (fige && fige.style.display === 'block') return;
    if (!fige) { fige = document.createElement('canvas'); document.body.appendChild(fige); }
    var r = V.getBoundingClientRect(), h = Math.min(r.height, r.width * V.videoHeight / V.videoWidth), w = h * V.videoWidth / V.videoHeight;
    fige.width = 960; fige.height = 540;
    if (H.length && phase !== 'cherche') fige.getContext('2d').drawImage(V, 0, 0, 960, 540);
    fige.style.cssText = 'display:block;position:fixed;z-index:9999;pointer-events:none;background:#000;left:' + (r.left + (r.width - w) / 2) + 'px;top:' + (r.top + (r.height - h) / 2) + 'px;width:' + w + 'px;height:' + h + 'px';
  }
  function va(t) { occupe = Date.now(); V.currentTime = t; var p = V.play(); if (p && p.catch) p.catch(function () {}); }
  function direct() { phase = 'verifie'; va(fin() - DIRECT); }

  function recule() {
    var t = V.currentTime, i = H.length - 1;
    while (i >= 0 && (!H[i].ok || H[i].t >= t)) i--;
    if (i < 0) return false;
    var b = H[i].t, a = b;
    while (i >= 0 && H[i].ok && a - H[i].t < 4) a = H[i--].t;
    // `sur` : le début du passage a été vu. Sinon (ouverture récente), il a pu commencer plus tôt : on tente avant, puis on avance.
    var sur = i >= 0 && a - H[i].t < 4, bas = Math.max(debut(), b - (reprises++ ? REPRISE : BOUCLE));
    if (!sur && i >= 0) bas = Math.max(bas, H[i].t + 12);
    var but = sur ? Math.max(a, bas) : bas;
    if (b - but < 5) return false;
    repli = a; phase = but < a ? 'avance' : 'rejoue'; va(but); return true;
  }

  function note(t, p) {
    var ok = dans(p);
    H = H.filter(function (h) { return Math.abs(h.t - t) > .3 && h.t > fin() - 300; });
    H.push({ t: t, p: p, ok: ok }); H.sort(function (a, b) { return a.t - b.t; });
    return ok;
  }

  /*
   * Glisser sur l'image : aller à l'instant où la caméra filmait l'endroit voulu (`vise`), le plus proche de l'instant montré.
   * Un endroit est entre deux lectures si elles sont de part et d'autre : on coupe entre les deux. Sinon on sonde plus loin.
   */
  var tenu = false, vise = null, depart = 0, pose = null, suivi = null, essais = 0, attente = 0;
  function borne(p) {                                  // l'endroit voulu reste dans la zone gardée et là où la caméra peut aller
    var v = vue(), c = (v[0] + v[1]) / 2 * IMG, l = (v[1] - v[0]) / 2 * IMG, a = S.a * total + l - c, b = S.b * total - l - c;
    if (a > b) a = b = (a + b) / 2;
    return Math.max(0, Math.min(total - IMG, Math.max(a, Math.min(b, p))));
  }
  function sens() { return vise <= borne(-1e6) + 40 ? 1 : vise >= borne(1e6) - 40 ? -1 : 0; }   // bord gauche, bord droit, ou ailleurs
  function suis() {
    if (vise === null || !video() || V.seeking || !R) return;
    var t = V.currentTime, r = lis();
    if (r.c >= SEUIL) { x = r.p; note(t, r.p); if (Math.abs(r.p - vise) < 8) { cache(false); return; } }
    if (++essais > 24) { cache(false); return; }
    var but = null, d = 1e9, i;
    for (i = 1; i < H.length; i++) {
      var m = H[i - 1], n = H[i];
      if ((m.p - vise) * (n.p - vise) > 0 || n.t - m.t < .35) continue;
      var k = n.p === m.p ? .5 : Math.max(.12, Math.min(.88, (vise - m.p) / (n.p - m.p))), c = n.t - m.t > 14 && essais % 2 ? (m.t + n.t) / 2 : m.t + (n.t - m.t) * k;
      // Au bord de la zone, mieux vaut un passage où la caméra y entre : en lâchant, la vidéo continue sans sortir.
      var e = Math.abs(c - t) + (sens() * (n.p - m.p) < 0 ? 40 : 0);
      if (e < d) { d = e; but = c; }
    }
    if (but === null) {
      cache(true);
      for (var u = debut() + 1; u < fin() - 2; u += 10) {
        if (H.some(function (h) { return Math.abs(h.t - u) < 5; })) continue;
        if (Math.abs(u - t) < d) { d = Math.abs(u - t); but = u; }
      }
      if (but === null) {                              // jamais filmé dans ce qui reste : le plus près
        H.forEach(function (h) { var e = Math.abs(h.p - vise); if (h.ok && e < d && h.t >= debut()) { d = e; but = h.t; } });
        cache(false); essais = 99;
        if (but === null || Math.abs(but - t) < .5) return;
      }
    }
    V.currentTime = but;
  }
  function ecoute() { if (suivi !== V) { suivi = V; V.addEventListener('seeked', function () { try { if (phase === 'main') suis(); } catch (e) {} }); } }

  function tour() {
    if (!R || !(S.on || S.lire) || !video()) return;
    if (phase === 'main') { if (vise !== null && !V.seeking && Date.now() - attente > 300) suis(); return; }
    if (occupe) {                                       // un saut est en cours
      if (V.seeking || V.readyState < 3) { if (Date.now() - occupe < 8000) return; }
      occupe = false;
    }
    var r = lis(), t = V.currentTime;
    if (r.c < SEUIL) {                                  // nuit, buée, image changée : on ne devine pas
      if (++perdu >= 12) { x = null; if (S.on && phase !== 'perdu') { if (phase !== 'direct') va(fin() - DIRECT); phase = 'perdu'; } cache(false); }
      return;
    }
    perdu = 0; x = r.p;
    var ok = note(t, r.p);
    if (!S.on) return;
    if (phase === 'perdu') phase = 'direct';
    if (ok) {
      dehors = 0;
      if (phase === 'cherche') { if (!recule0(t)) phase = 'rejoue'; return; }
      if (phase === 'verifie' || phase === 'attend') { phase = 'direct'; }
      if (phase === 'direct') reprises = 0;
      if (phase === 'avance') phase = 'rejoue';
      cache(false); return;
    }
    if (phase === 'attend') { if (Date.now() - essai > 30000) phase = 'direct'; return; }
    if (phase === 'direct' && ++dehors < 2) return;     // une lecture isolée ne suffit pas
    if (pose !== null && t - pose < 6) {                // lâché juste avant la sortie : on garde l'endroit choisi un moment de plus
      var la = pose; pose = null; if (t - la > 0) { va(Math.max(debut(), la - 8)); return; }
    }
    pose = null;
    cache(true);
    if (phase === 'avance') { if (t < repli - 12) va(t + 12); else { phase = 'rejoue'; va(repli); } return; }    // reparti trop tôt : on avance jusqu'aux vagues
    if (phase === 'rejoue') { direct(); return; }
    if (phase === 'cherche') { sonde += 15; }
    else { if (recule()) return; phase = 'cherche'; sonde = 15; }
    var but = fin() - DIRECT - sonde;
    if (but < debut()) { phase = 'attend'; essai = Date.now(); va(fin() - DIRECT); cache(false); return; }
    va(but);
  }
  // Vagues retrouvées à l'ouverture : on repart un peu plus tôt pour en voir davantage.
  function recule0(t) { var but = Math.max(debut(), t - 60); if (t - but < 3) return false; repli = t; phase = 'avance'; va(but); return true; }

  window.CamVagues = {
    trouve: trouve, traits: traits, gris: gris,
    /** Images repères empilées dans `src` (une bande de HT points par position). */
    charge: function (src, positions, largeur) {
      var i = new Image();
      i.onload = function () {
        var k = document.createElement('canvas'); k.width = LG; k.height = HT * positions.length;
        var q = k.getContext('2d'); q.drawImage(i, 0, 0);
        R = positions.map(function (p, n) { return { p: p, f: traits(gris(q.getImageData(0, n * HT, LG, HT).data)) }; });
        total = largeur;
      };
      i.src = src;
    },
    regle: function (on, a, b, z, dx, lire) {
      var avant = S.on; if (on !== avant) tenu = false;
      S = { on: on, a: a, b: b, z: z || 1, dx: dx || 0, lire: lire };
      H.forEach(function (h) { if (V) h.ok = dans(h.p); });
      if (on !== avant) { dehors = 1; vise = null; pose = null; phase = 'direct'; if (video()) { cache(false); direct(); if (!on) phase = 'direct'; } }
    },
    /** Doigt sur l'image : `d`, le chemin depuis le début du geste, en largeurs du cadre de l'appli. */
    glisse: function (d) {
      if (!S.on || !R || !video() || x === null || phase === 'perdu') return;
      ecoute();
      if (phase !== 'main' || tenu) { tenu = false; if (phase === 'cherche' || phase === 'avance') return; phase = 'main'; depart = x; V.pause(); }
      var r = V.getBoundingClientRect(), w = Math.min(r.width, r.height * V.videoWidth / V.videoHeight);
      vise = borne(depart - d * innerWidth / S.z / w * IMG); essais = 0; attente = Date.now(); suis();
    },
    /** Doigt levé : la vidéo repart de l'endroit choisi. */
    lache: function () {
      if (phase !== 'main') return;
      cache(false); vise = null; pose = V.currentTime; dehors = 0; reprises = 0;
      phase = fin() - V.currentTime > DIRECT + 12 ? 'rejoue' : 'direct';
      var p = V.play(); if (p && p.catch) p.catch(function () {});
    },
    /** La barre de lecture prend la main : plus aucun saut automatique jusqu'à `rends` (ou un glissement). */
    prends: function () { if (!S.on) return; cache(false); vise = null; pose = null; tenu = true; phase = 'main'; },
    rends: function () { if (!tenu) return; tenu = false; phase = 'direct'; dehors = 0; reprises = 0; },
    etat: function () {
      if (!video()) return '';
      return phase + ';' + Math.round(Math.max(0, fin() - V.currentTime)) + ';' + (x === null ? '' : ((x + (vue()[0] + vue()[1]) / 2 * IMG) / total).toFixed(3));
    },
    _: function () { return { H: H, x: x, phase: phase, perdu: perdu }; }
  };
  setInterval(function () { try { tour(); } catch (e) {} }, 400);
})();
