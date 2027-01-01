// Assemble vue-carte.html : proto.html + police Barlow + images IGN + data.json. Lancer : node build.js
const fs = require("fs"), { execFileSync } = require("child_process");
const xy = (lat, lon, z) => { const n = 2 ** z, r = lat * Math.PI / 180; return [Math.floor((lon + 180) / 360 * n), Math.floor((1 - Math.log(Math.tan(r) + 1 / Math.cos(r)) / Math.PI) / 2 * n)] };
// Barlow : prise dans le dépôt (branche claude/refonte), sans la recopier ici
const face = [["500Medium", 500], ["700Bold", 700], ["800ExtraBold", 800]].map(([n, w]) => {
  const ttf = execFileSync("git", ["show", `origin/claude/refonte:docs/refonte/assets/polices/Barlow_${n}.ttf`], { maxBuffer: 1e7 });
  return `@font-face{font-family:B;font-weight:${w};src:url(data:font/ttf;base64,${ttf.toString("base64")})}`;
}).join("");
const T = {};
fs.mkdirSync("tuiles", { recursive: true });
// zoom, latitude mini, maxi, longitude mini, maxi
for (const [z, a0, a1, o0, o1] of [[5, 17, 68, -63, 16], [7, 40, 51.5, -12.5, 4]]) {
  const [x0, y0] = xy(a1, o0, z), [x1, y1] = xy(a0, o1, z); T[z] = [];
  for (let x = x0; x <= x1; x++) for (let y = y0; y <= y1; y++) {
    const f = `tuiles/${z}_${x}_${y}.jpg`;
    if (!fs.existsSync(f)) execFileSync("curl", ["-s", "-f", "-o", f, `https://data.geopf.fr/wmts?SERVICE=WMTS&REQUEST=GetTile&VERSION=1.0.0&LAYER=ORTHOIMAGERY.ORTHOPHOTOS&STYLE=normal&TILEMATRIXSET=PM&FORMAT=image/jpeg&TILEMATRIX=${z}&TILECOL=${x}&TILEROW=${y}`]);
    T[z].push([x, y, "data:image/jpeg;base64," + fs.readFileSync(f).toString("base64")]);
  }
  console.log("zoom", z, T[z].length, "images");
}
const h = fs.readFileSync("proto.html", "utf8").replace("/*FACE*/", () => face).replace("/*TILES*/", () => JSON.stringify(T)).replace("/*DATA*/", () => fs.readFileSync("data.json", "utf8"));
fs.writeFileSync("vue-carte.html", h);
console.log((h.length / 1e6).toFixed(2), "Mo");
