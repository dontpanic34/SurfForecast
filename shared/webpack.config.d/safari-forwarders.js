// Safari 27 (iPhone avec iOS 27, et Mac) : le site dessinait des écrans au mauvais endroit (fenêtre du choix du spot collée
// en haut à gauche, lignes déformées) et ne réagissait plus là où les choses semblaient être (signalé le 4 décembre 2026).
// Cause, trouvée par d'autres (dépôt public MarcinMoskala/compose-safari-drag-repro) : la bibliothèque de dessin (skiko)
// passe chaque appel à Skia par une petite fonction JavaScript de la forme `f = (...a) => (f = wasm._.nom)(...a)`. Quand le
// moteur JavaScript de Safari optimise ces fonctions, les nombres à virgule arrivent à zéro dans Skia. Une fonction qui garde
// un bloc try/finally n'est pas optimisée ainsi : on réécrit donc chacune, une fois le fichier minifié, en
// `f = (...a) => { try { return wasm._.nom(...a) } finally {} }`. Chrome, Firefox et les anciens Safari n'y voient aucune
// différence. Si la construction n'en trouve aucune (skiko a changé sa façon de faire), elle échoue pour qu'on le voie.
;(function () {
    var pattern = /([\w$]+)\s*=\s*\(\.\.\.([\w$]+)\)\s*=>\s*\(\s*\1\s*=\s*([\w$]+\._(?:\.[\w$]+|\["[\w$]+"\]))\s*\)\s*\(\s*\.\.\.\2\s*\)/g;

    function SafariForwarders() {}
    SafariForwarders.prototype.apply = function (compiler) {
        var webpack = compiler.webpack;
        compiler.hooks.thisCompilation.tap("SafariForwarders", function (compilation) {
            compilation.hooks.processAssets.tap(
                // Après la minification (OPTIMIZE_SIZE) : la forme réécrite reste telle quelle.
                { name: "SafariForwarders", stage: webpack.Compilation.PROCESS_ASSETS_STAGE_OPTIMIZE_INLINE },
                function (assets) {
                    var count = 0;
                    Object.keys(assets).forEach(function (name) {
                        if (!/\.m?js$/.test(name)) return;
                        var code = assets[name].source().toString();
                        var fixed = code.replace(pattern, function (all, fn, args, target) {
                            count++;
                            return fn + "=(..." + args + ")=>{try{return " + target + "(..." + args + ")}finally{}}";
                        });
                        if (fixed !== code) compilation.updateAsset(name, new webpack.sources.RawSource(fixed));
                    });
                    if (count === 0) compilation.errors.push(new Error("SafariForwarders : aucune fonction de passage skiko trouvée"));
                }
            );
        });
    };

    config.plugins = config.plugins || [];
    config.plugins.push(new SafariForwarders());
})();
