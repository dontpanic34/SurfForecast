// Capture chaque écran à 390 px (captures/) et signale ce qui dépasse. Lancer : node capturer.js
const { chromium } = require("playwright"), path = require("path");
(async () => {
  const b = await chromium.launch(), p = await b.newPage({ deviceScaleFactor: 2, viewport: { width: 1300, height: 900 } });
  await p.goto("file://" + path.resolve("ecrans.html"));
  await p.evaluate(() => document.fonts.ready);
  let soucis = 0;
  for (const t of await p.$$(".tel")) {
    const id = await t.getAttribute("id");
    const r = await t.evaluate((el) => {
      const c = el.getBoundingClientRect(), out = [];
      for (const e of el.querySelectorAll("*")) {
        const q = e.getBoundingClientRect();
        if (!q.width || e.closest("svg") !== null && e.tagName !== "svg") continue;
        if (q.bottom > c.bottom + 0.5 || q.right > c.right + 0.5 || q.left < c.left - 0.5)
          out.push("hors écran : " + e.tagName + "." + e.className + " " + (e.textContent || "").slice(0, 30));
        if (e.scrollWidth > e.clientWidth + 1 && e.clientWidth && getComputedStyle(e).display !== "inline")
          out.push("trop large : " + e.tagName + "." + e.className + " " + (e.textContent || "").slice(0, 30));
        if (e.classList.contains("pile") && e.scrollHeight > e.clientHeight + 1) out.push("pile coupée");
      }
      const bas = el.querySelector(".bas"), pile = el.querySelector(".pile");
      if (bas && pile && pile.getBoundingClientRect().bottom > bas.getBoundingClientRect().top + 1) out.push("contenu sous le bouton du bas");
      return out.slice(0, 5);
    });
    if (r.length) { soucis++; console.log(id, r); }
    await t.screenshot({ path: `captures/${id}.png` });
  }
  console.log(soucis ? soucis + " écran(s) à revoir" : "Aucun dépassement");
  await b.close();
})();
