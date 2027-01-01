const { chromium } = require('playwright');
(async () => {
  const b = await chromium.launch();
  const p = await b.newPage({ viewport: { width: 390, height: 844 }, deviceScaleFactor: 2 });
  const vues = [['a1-ligne','A','plus','wg'],['a2-auto','A','modele','auto'],['a3-windguru','A','modele','wg'],
    ['a4-surfline','A','modele','surfline'],['a5-inconnu','A','modele','lsi'],['b1-auto','B','modele','auto'],['b2-yadusurf','B','modele','yadu']];
  for (const [n, v, page, site] of vues) {
    await p.goto(`file://${__dirname}/maquette.html?capture=1&v=${v}&page=${page}&site=${site}`);
    await p.evaluate(() => document.fonts.ready);
    if (n === 'a1-ligne') console.log('polices', await p.evaluate(() => [...document.fonts].map(f => f.weight + ':' + f.status).join(' ')));
    const d = await p.evaluate(() => { const e = document.getElementById('ecran'); return [e.scrollHeight, e.clientHeight, document.body.scrollWidth]; });
    console.log(n, d.join(' '));
    await p.screenshot({ path: `${__dirname}/${n}.png` });
  }
  await b.close();
})();
