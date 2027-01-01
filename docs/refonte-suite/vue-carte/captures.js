// Captures et essais au doigt de vue-carte.html à 412 px. Lancer : node captures.js
const { chromium } = require("playwright");
(async () => {
  const b = await chromium.launch(), p = await b.newPage({ viewport: { width: 412, height: 892 }, deviceScaleFactor: 2, hasTouch: true, isMobile: true });
  const erreurs = []; p.on("pageerror", e => erreurs.push(e.message)); p.on("console", m => m.type() == "error" && erreurs.push(m.text()));
  await p.goto("file://" + __dirname + "/vue-carte.html");
  await p.waitForFunction(() => window.maq && window.pret);
  const cdp = await p.context().newCDPSession(p);
  const doigt = (type, pts) => cdp.send("Input.dispatchTouchEvent", { type, touchPoints: pts.map(([x, y], id) => ({ x, y, id })) });
  const geste = async (de, a) => { await doigt("touchStart", de); for (let i = 1; i <= 12; i++) await doigt("touchMove", de.map((d, k) => [d[0] + (a[k][0] - d[0]) * i / 12, d[1] + (a[k][1] - d[1]) * i / 12])); await doigt("touchEnd", []); await p.waitForTimeout(300); };
  const etat = async nom => console.log(nom, JSON.stringify(await p.evaluate(() => window.maq.etat())), await p.textContent("#titre"), await p.textContent("#pic"));
  const photo = async nom => { await p.waitForTimeout(400); await p.screenshot({ path: `captures/${nom}.jpg`, type: "jpeg", quality: 85 }); };
  const r = await p.locator("#encart").boundingBox(), cx = r.x + r.width / 2, cy = r.y + r.height * .45;
  await etat("ouverture :"); await photo("1-ouverture");
  await geste([[cx - 120, cy]], [[cx + 150, cy + 10]]); await etat("glissé vers l'ouest :"); await photo("2-deplacee-au-large");
  await p.tap('[data-s="0"]'); await p.waitForTimeout(200); await etat("favori retouché :");
  await geste([[cx + 50, cy - 10], [cx + 90, cy + 20]], [[cx - 10, cy - 55], [cx + 150, cy + 65]]); await etat("pincement :"); await photo("3-zoomee");
  await p.tap('[data-s="0"]');
  await p.evaluate(() => window.maq.agrandir(470)); await photo("4-agrandie");
  await p.evaluate(() => window.maq.agrandir(268));
  await p.touchscreen.tap(300, (await p.locator("#courbe").boundingBox()).y + 90); await etat("courbe :");
  await p.touchscreen.tap(206, (await p.locator("#semaine").boundingBox()).y + 90); await etat("semaine :");
  await p.tap("#pic"); await etat("pic :");
  await p.tap('#vues [data-m="2D"]'); await p.tap('#vues [data-m="Carte"]');
  await p.tap('[data-s="2"]'); await etat("La Gravière :");
  console.log("défilement de la page :", await p.evaluate(() => [scrollX, scrollY, visualViewport.scale]));
  console.log("erreurs :", erreurs.length ? erreurs : "aucune");
  await b.close();
})();
