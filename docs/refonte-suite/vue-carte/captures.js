// Captures de vue-carte.html à 390 px. Lancer : node captures.js
const { chromium } = require("playwright");
(async () => {
  const b = await chromium.launch(), p = await b.newPage({ viewport: { width: 390, height: 874 }, deviceScaleFactor: 2, hasTouch: true });
  const erreurs = []; p.on("pageerror", e => erreurs.push(e.message)); p.on("console", m => m.type() == "error" && erreurs.push(m.text()));
  await p.goto("file://" + __dirname + "/vue-carte.html");
  await p.waitForFunction(() => window.pret);
  const vue = async (nom, o) => { await p.evaluate(o => window.maq.poser(o), o); await p.waitForTimeout(600); await p.screenshot({ path: `captures/${nom}.jpg`, type: "jpeg", quality: 85 }); };
  await vue("a-pres", { variante: "A", large: false, t: 9, horloge: 3 });
  await vue("a-large", { large: true });
  await vue("b-pres", { variante: "B", large: false });
  await vue("b-large", { large: true });
  await vue("a-plus-tard", { variante: "A", large: false, t: 57 });
  await p.evaluate(() => window.maq.agrandir(460)); await vue("a-agrandi", { t: 9 });
  // essais d'usage : toucher la courbe, la semaine, la lecture
  await p.evaluate(() => window.maq.agrandir(268));
  const titre = () => p.textContent("#titre");
  await p.mouse.click(300, (await p.locator("#courbe").boundingBox()).y + 90); console.log("courbe :", await titre());
  await p.mouse.click(195, (await p.locator("#semaine").boundingBox()).y + 90); console.log("semaine :", await titre());
  await p.click("#lecture"); await p.waitForTimeout(1500); console.log("lecture :", await titre()); await p.click("#lecture");
  await p.click("#pic"); console.log("pic :", await titre(), await p.textContent("#pic"));
  await p.click('#vues [data-m="2D"]'); await p.click('#vues [data-m="Carte"]');
  await p.click('[data-s="2"]'); console.log("spot :", await titre());
  await p.setViewportSize({ width: 360, height: 670 }); await p.click('[data-s="0"]'); await vue("a-petit-ecran-360", { t: 9 });
  console.log("erreurs :", erreurs.length ? erreurs : "aucune");
  await b.close();
})();
