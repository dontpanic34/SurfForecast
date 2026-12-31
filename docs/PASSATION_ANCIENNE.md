# Passation : reprendre Surf Log

État au 29 décembre (18 h 25 UTC, 19 h 25 à Paris). Ce fichier est fait pour qu'une nouvelle session reprenne le travail sans rien connaître de la conversation précédente.

**Pour économiser son quota (la raison du changement de session) :** lire ce fichier d'abord, et les autres seulement quand la tâche le demande (`JOURNAL.md` et `A_FAIRE.md` sont longs : n'en lire que le haut). Pas d'agents inutiles, pas de fork d'une grosse session, ne pas relire `repere.html` (7 Mo) en entier.

## 1. Le projet

- Appli de prévisions de surf, Kotlin Multiplatform / Compose.
- Dépôt GitHub : `dontpanic34/SurfForecast` (public : **jamais de clé, mot de passe ni identifiant** dans les fichiers).
- Branches :
  - `web` : le site surflog.fr. **Ne rien y changer sans accord.**
  - `unified` : l'appli Android. Pousser dessus lance la fabrication de l'APK.
  - `claude/elegant-franklin-gjwm1y` : la maquette et la documentation à jour (dont ce fichier).

## 2. À lire avant de travailler (branche `claude/elegant-franklin-gjwm1y`)

1. `CLAUDE.md`
2. `docs/DECISIONS.md` : les règles du propriétaire et ce qui est tranché.
3. `docs/A_FAIRE.md` : les tâches, et le tableau « appli / maquette » des retours sur la 1.0.1020.
4. `docs/JOURNAL.md` : ce qui a été fait, daté.
5. `docs/COTE.md` : les vues aériennes de tous les spots.
6. `docs/maquettes/phrases-2.md` : les nouvelles phrases.

## 3. Les règles du propriétaire (les plus importantes)

- Tout en **français**, réponses **courtes**. S'il demande si c'est fait : « non, en cours ».
- **Répondre avant d'agir** quand il pose une question.
- **Maquette d'abord**, puis son « go », puis le code. Aucun APK sans accord explicite.
- **Ne rien retirer sans le demander** ; annoncer tout ce qui disparaît ou se déplace.
- Ne rien ajouter qu'il n'a pas demandé.
- Montrer des images plutôt que décrire.
- Toujours garder les réglages de la personne.
- Tout sur l'écran principal sans défiler, lisible en dix secondes, la 3D garde la plus grande place.
- Couleurs des notes exactement celles de l'appli (« Parfait » en vert foncé).
- Vent : « glassy, offshore, side-off, side-on, onshore » ou « vent de travers » ; **jamais « sideshore »** (l'appli l'écrit encore dans `DayPhrase.kt`, à corriger). Directions abrégées (ESE, SSO).
- Réutiliser le code existant de la vue avancée (vent, trois traits de couleur `dayBandsInTimeOrder`), sans le recoder.
- **Après chaque modification, mettre à jour ce fichier**, dans le même commit.
- Économiser le quota.
- Ne pas demander de secret dans le chat ; ne pas lire `/api/report`.

## 4. Où en est-on

### Appli Android
- Dernier APK : **1.0.1020** (commit `882e28c2` sur `unified`).
- Fabrication : https://github.com/dontpanic34/SurfForecast/actions/runs/52557295525 ; le fichier est l'artefact `surflog-apk-<numéro>` (connexion GitHub nécessaire). Le prochain sera le 1.0.1021.
- Contenu : un seul écran, trois vues (Ciel, Dune, Bord) avec pivot, cartes, semaine sous la journée, sans menu du bas, pastille Modèles, webcam qui garde son zoom. Anciennes phrases.
- Scène 3D : `app/src/main/assets/mer3d.html` (WebView). Écran : `shared/src/commonMain/kotlin/com/surfcast/surfforecast/Day3DScene.kt`, `DailyTimelineCard.kt`.
- Depuis la 1.0.1020, **aucun code d'appli n'a changé**.

### Bug connu de l'appli
Pas de ciel à 12 h en vue Dune sur son téléphone (bande unie au-dessus de la mer). Non reproduit en navigateur, cause non prouvée. Correction prévue : toile du ciel `#sky` à la taille de la bande visible sans la décaler hors écran, dégradé de secours derrière, signaler l'échec du shader.

### Maquette
- Page en ligne, privée (visible par le propriétaire seulement) : https://claude.ai/artifact/FT9YU2Gfiv2mGdDSCbuJXG
- Une IA qui n'est pas Claude ne peut pas l'ouvrir : lui donner le fichier `repere.html` de l'archive `passation_maquette.zip` (remise au propriétaire avec cette passation).
- Sources : `docs/maquettes/journee-3d/` (`gen*.py` appliqués l'un après l'autre sur `src.html`, puis `build.py`). Le dépôt seul ne suffit pas à reconstruire la page : il faut l'archive (modèle, images, scripts de capture). Dans son dossier `repere/`, `bash voir.sh "h=10&v=1"` reconstruit `repere.html` (ordre : … `gen48`, `gen50`, `gen49`, `gen51`, puis `build.py`).
- **Mode « Placer » (livré, à essayer par le propriétaire)** : bouton « Placer » sur la webcam ; chaque élément se déplace au doigt, taille par « Taille − / + » ; **largeur** par les poignées ◀ ▶ (un bord à la fois) ou « Larg. − / + » (les deux) sur tous les éléments, encarts compris, sauf les deux petites flèches (houle secondaire et vent) ; hauteur par « Haut. − / + » quand elle a un sens ; pincer zoome la page (jusqu'à 4×), deux doigts déplacent la vue, « Vue entière » revient ; « Remettre », « Tout remettre », « Copier mes réglages », « C'est OK ». Les courbes sont redessinées (texte non étiré) et s'arrêtent au bord de leur encart ; icônes, pastilles d'heures et heures y sont déjà (on ne peut que les resserrer) ; un texte nu écarte ses lettres ; l'encart 3D n'est pas élargissable. Les encarts se prennent dans la liste ou d'un tapotement. Code : `placer.js` + `gen49.py` + `gen51.py`, tests `test-placer.js`, `test-placer-zoom.js`, `test-placer-largeur.js` (vérifié au tactile simulé seulement, pas sur son téléphone). Ses réglages se relisent dans la base de l'artefact : `db_get`, slug `75068b34-a4c5-4b3d-a992-9622142fcc9f`, chemin `reglages/base` (ou le texte copié qu'il colle dans le chat). Quand il dit OK, ils deviennent la base.
- Oyats : presque immobiles par vent calme, couchés et agités à 40 km/h (`gen48.py`).
- Eau : retour au rendu d'avant les textures Gemini (« moins joli »). Les essais B et C (`gen50.py`) sont en pause, sans bouton.
- Contenu actuel : ligne de chiffres sur la plage (houle secondaire au-dessus de la houle, kJ au-dessus de la période, « 18 km/h rafales » au-dessus du vent), thème clair et sombre, soleil dans la carte Motivation, phrase colorée sans pastille, bouton qui fait défiler les phrases, Modèles en face du coef, hauteur de marée par appui long, horizon plus bas avec nuages en volume, vrai sable, oyats.

### Vues aériennes
179 spots sur 180 générés (France, Espagne, Portugal, Maroc), scripts dans `docs/maquettes/journee-3d/cote/`, rapport dans `docs/COTE.md`. Les images ne sont pas dans le dépôt (les scripts les refont en une dizaine de minutes). Rien n'est branché dans l'appli. France : nettes ; ailleurs : floues, sans bâtiments. Legzira manque ; 17 spots ont des coordonnées loin du rivage.

## Travaux des agents : où les trouver, quand s'en servir

Tous les agents ont fini. Ce qui compte est dans le dépôt (branche `claude/elegant-franklin-gjwm1y`) ; leurs dossiers temporaires sont perdus avec l'ancienne session.

| Travail | Où | S'en servir quand |
|---|---|---|
| Nouvelles phrases | `docs/maquettes/phrases-2.md` | il valide les phrases, ou on les porte dans l'appli |
| Maquette (thème clair, sable, ciel, eau, oyats, « Placer ») | `docs/maquettes/journee-3d/` + l'archive | avant toute retouche d'écran, et comme modèle au moment de coder l'appli |
| Vues aériennes de tous les spots | scripts `docs/maquettes/journee-3d/cote/`, rapport `docs/COTE.md` | on essaie la vue Ciel d'un autre spot que Montalivet, Soulac, Le Verdon |
| Diagnostic du ciel noir de l'appli | section « Bug connu » ci-dessus | au prochain APK |
| Vagues avec lèvre (faites par ChatGPT) | `docs/maquettes/vagues/` | à l'essai de vague dans la maquette |

Refaire les vues aériennes (les images ne sont pas gardées, une dizaine de minutes), depuis le dossier `cote/` :

```
pip install rasterio numpy pillow
python3 -I spots.py <chemin de SurfSpotsData.kt>
python3 -I tout.py spots.json out/
python3 -I bilan.py
python3 -I planche.py out planche.jpg lacanau somo
```

**La liste complète des tâches** : section 5 ci-dessous (ordre de priorité) et `docs/A_FAIRE.md` (détail, tableau appli / maquette). En cas de désaccord, ce fichier est le plus récent.

## 31 décembre : APK 1029
`unified` = `claude/loving-archimedes-odjqrg` = `f6a36dfb`, APK `surflog-apk-1029` (run n° 29, https://github.com/dontpanic34/SurfForecast/actions/runs/52883111492), demandé par lui. Contenu : vue 2D en estampe et bouton 2D / 3D ; note prévue relue dans les sessions ; nouvelles phrases ; huit spots replacés et huit orientations corrigées ; vue du ciel nette (photo IGN du spot ouvert, gardée sur le téléphone) ; vues de ville refaites et tournées au bon angle (Porspoder montre toujours le bourg). 312 tests, 0 échec. Rien vu sur téléphone. `web` inchangé.
Todo ajoutées (non validées) : Litto3D, bouée dans la vue 3D, troisième vue en carte : voir `A_FAIRE.md` ; audits : `AUDITS.md`.

## 31 décembre : vue 2D codée, pas d'APK

`claude/loving-archimedes-odjqrg` = `beed2e43` : bouton 2D / 3D et image fixe en estampe (`PrintScene.kt`, `Print2DView.kt`, `app/src/main/assets/estampe`). 305 tests passés, pas vu sur téléphone. `unified` et `web` inchangés ; prochain APK (1029) seulement sur son ordre. Les images se refabriquent avec `docs/maquettes/estampe/outils/appli.py`. Manque le parapluie sans planche.

## Nuit du 30 décembre : maquettes et correctifs (rien sur le site, aucune nouvelle APK)
- **Houle secondaire** : étudiée. Présente 42 % du temps sur 5 spots, elle ajoute +5 cm au bord en médiane, +66 cm au plus (calculs, jamais comparés à des vagues vues). Les fonds et la direction pèsent bien plus. Rapport et page d'essai : `docs/maquettes/nuit/houle-rapport.md`, `houle.html`. À décider.
- **Glisser entre les jours** : maquette `docs/maquettes/nuit/jours.html`. À juger au doigt.
- **Pics en double** : corrigé sur `claude/loving-archimedes-odjqrg`, testé ; pas sur le site ni dans l'APK. La capture du 30 reste inexpliquée.
- **Lisibilité sur le sable et photo de secours** : faites sur la même branche, vérifiées en images, pas sur téléphone.
- **Webcam et haut de l'écran** (en cours avec lui) : colonne à droite, webcam réduite ; choix entre « D Fondu » et « E Aéré ».
- Vu au passage, non corrigé : Android ne relit pas la note prévue d'une session (corrigé le 31 décembre) ; un vieil onglet du site peut réécrire le journal ; la période de la houle secondaire n'est pas convertie en période de pic.

## 30 décembre : APK 1028

`unified` = `0517dd50`, APK `surflog-apk-1028` (run n° 28) : webcam qui tourne, glisser sur l'image en mode Vagues, pastille en haut à gauche à la place de la double flèche ; « Filmé à 16 h 00 » au lieu du faux « Direct » sur les caméras enregistrées, plus rien sur GoSurf. Le glissement n'a été essayé que sur une caméra simulée (`docs/outils-webcam/glisse.js`) : à essayer de jour.

## 30 décembre : APK 1027

`unified` = `36e72ac4`, APK `surflog-apk-1027` (run n° 27) : chevrons de la marée qui avancent, « Montalivet à 16 h » sans pastille, « Vue large » à la place de « Vue du ciel ». Pas vu sur téléphone. À suivre : bouton 2D / 3D avec des photos vues de la dune, voir `docs/A_FAIRE.md` et `docs/maquettes/photos-dune/` (une photo à 2 m par vent, tailles calculées ; 2 sur 5 reçues).

## 30 décembre : APK 1026, « Vagues seulement »

`unified` = `e79d597d`, APK `surflog-apk-1026` (run n° 26) : webcam 1/3 de Montalivet, bouton ↔, zone à deux poignées, rejoue le dernier passage sur les vagues quand la caméra part ailleurs. Détail dans le `docs/JOURNAL.md` de `unified`. Pas vu sur téléphone.

## 30 décembre : APK 1025

`unified` = `bb2f0bfa`, APK `surflog-apk-1025` (run n° 25). Webcam : bouton ↻, pubs GoSurf bloquées (`admysports.com`), lecteur Viewsurf démarré à sa meilleure qualité (sans effet à Montalivet : une seule qualité, vérifié ensuite) ; clapot seulement au toucher de la houle ; période de la houle secondaire convertie en période de pic ; journal relu avant chaque écriture (utile au site, pas encore en ligne) ; A-frame refait, centré et remis au hasard. Détail dans le `docs/JOURNAL.md` de `unified`. Pas essayé sur téléphone. Ses réponses à la liste des tâches sont dans le `docs/A_FAIRE.md` de `unified`.

## 30 décembre : APK 1024

`unified` = `37f3a763`, APK `surflog-apk-1024` (run n° 24, réussi). Graphique du jour fixe avec curseur qui suit le doigt, repère Now, prochaine marée en jaune, clapot dans la phrase, houle secondaire seulement si elle gêne ; quatre modèles de vague au hasard (sections, gauche, droite, vague de merde ; A-frame retiré à sa demande) ; échelle fixe par vue (Bord 1, Dune 1,25) ; marée de la 3D selon le coefficient. Détail dans le `docs/JOURNAL.md` de `unified`. Site inchangé. Pas essayé sur téléphone.

À corriger, vu au passage : à Montalivet, le soleil de la 3D se lève au-dessus de la mer. À décider avec lui : la note compte encore la houle secondaire croisée comme un bonus.

## 30 décembre : APK 1022 (nouvel écran Jour)

`unified` = `54243b31`, APK `surflog-apk-1022` (run n° 22, réussi). Nouvel écran Jour (maquette), frise des 7 jours reliée à la 3D (`DayStrip3D.kt`, `CamRail.kt`), taille de vague au bord recalée, lisibilité sur le sable, pics en double. Site inchangé. Pas essayé sur téléphone : webcam Android, thème clair.

## 5. Ce qui reste à faire

Sa dernière demande de travail : « continuer tout le projet, pas juste la vague ».

1. **Vague** : intégrer `docs/maquettes/vagues/SurfLog-Series.html` dans la maquette derrière un bouton (vague actuelle par défaut), avec nos nuages, sable et oyats ; corriger les crêtes en pointillés et les bords en escalier ; montrer avant/après. Il la trouve « pas mal ». Fluidité sur téléphone inconnue (lui demander le chiffre i/s affiché). La version `SurfLog-Vague-Unique.html` est plus ancienne. Cette vague remplace le point « vraie lèvre qui casse » et la pause sur les vagues.
   - **Fait le 29 décembre au soir** (`gen52.py`, à lancer après `gen51` : `python3 -I gen52.py ../vagues/SurfLog-Series.html src.html`) : bouton « Vague : la nôtre / Séries » en vues Dune et Bord (notre vague par défaut, choix gardé ; vue du ciel : toujours la nôtre). Artefact à jour. Pas essayé sur téléphone ; à juger par lui. Reste : crêtes au loin un peu en bandes, vague « Séries » sans mousse jusqu'au bord. La vue de côté n'est pas reprise (il doute de son utilité).
   - **Puis `gen53.py`** (après gen52 : `python3 -I gen53.py src.html`) : le propriétaire trouve « Séries » « pas fou » sur son téléphone et choisit **notre vague avec lèvre**. Bouton à trois choix : la nôtre / avec lèvre / Séries (rien retiré). Avec lèvre : ruban qui se jette, gerbe d'écume, ligne de casse oblique (déroulé). Artefact à jour, à juger par lui ; fluidité sur téléphone inconnue. Il dit que le creux n'est pas obligatoire si c'est trop dur (solution de repli : crête qui s'écroule en écume).
   - **Puis `gen54.py`** (après gen53), d'après ses photos envoyées à 21 h 15 : « avec lèvre » doit montrer **un pic** qui lève, casse au milieu et **s'ouvre des deux côtés**, amas de mousse haut au centre, voile d'embruns par vent de terre, lignes derrière. Fait et artefact à jour ; à juger par lui. En vue Bord la mousse de devant cache en partie le pic.
   - **Puis `gen55.py`** : ses réglages « Placer » du 29 décembre 20 h 13 UTC (`reglages/base`, « pas au pied de la lettre ») donnent l'ordre des chiffres sur le sable : **flèche + direction + km/h, rafales dessous ; houle primaire + période, secondaire dessous ; kJ à la fin**. Fait (disposition B), ses anciens déplacements de ces chiffres sont effacés, ses largeurs gardées dans son téléphone mais pas mises en base (il n'a pas dit OK). Pour l'appli, c'est cet ordre qui compte.
   - **Puis `gen56.py`** : à sa demande, les **kJ passent entre la houle primaire et la secondaire**, et la **marée** (Montante / Descendante, « encore X h », coef) prend leur place au bout de la ligne. La carte marée garde sa pastille « Coef. 78 » (doublon, rien retiré sans accord).
   - **Puis `gen57.py`** : bloc marée refait (il trouvait la première version bâclée, puis redondante) : flèche qui monte ou descend, **temps restant aussi gros que la houle** (« 2h04 »), « basse mer à 15:04 » dessous, « coef. 78 ». Ne pas répéter BM / descendante / basse mer. Tous les gros chiffres de la ligne passent de 76 à 62 pour tenir en largeur. Artefact à jour, à juger par lui.
   - **Puis `gen58.py`** (essai demandé par lui, remplace le bloc de gen57) : **coef en gros** (« coef 78 »), dessous les **deux prochaines marées** (« basse 15:04 », « pleine 21:37 »). Plus de flèche ni de temps restant. Gros chiffres à 68. Après 21:37, les heures de la nuit sont des estimations de la maquette. À juger par lui.
   - **Puis `gen59.py`** : titres « Vent », « Houle », « Marée » et traits de séparation sur le sable ; « 78 coef » ; « haute / basse » (plus « pleine ») ; **toucher un jour de la semaine change tout l'écran** (houle, vent, notes, marées, coef). Les heures et les coefs des autres jours sont inventés pour la maquette.
   - **Puis `gen60.py`** : ses réglages « Placer » **repris en dur et au propre** (il les juge lui-même grossiers) : marée et ligne de la semaine d'un bord à l'autre, Houle centrée sur l'écran, étiquettes dégagées. Les réglages d'avant sont vidés à l'ouverture, à sa demande : « Placer » lui sert seulement à **montrer** ce qu'il veut, à nous de l'aligner dans le code. `reglages/base` ne contient plus que cet ancien enregistrement, déjà traité.
   - **Puis `gen61.py`** : plus de mots « haute / basse » : une **flèche qui monte ou descend** devant l'heure, la **prochaine marée en plus gros** que la suivante.
   - **Puis `gen62.py`** : **les 4 marées** (c'est ce qu'il voulait) : flèche qui monte + les 2 hautes, flèche qui descend + les 2 basses, en colonnes ; la **prochaine** à l'heure choisie est un peu plus grosse. Le soir, celle du lendemain remplace la première du jour.
   - **Puis `gen63.py`** : **ligne marée retirée de la carte des courbes**, à sa demande (pastille « Coef. 78 », courbe, heures, point vert « maintenant », réglage de hauteur de la marée) : la marée est seulement sur le sable. La pastille « Modèles » reste au même endroit. La hauteur gagnée (80 sur l'écran de 1795) va à la 3D ; image de la vue du ciel redescendue de 50 pour la remplir.
   - **Puis `gen64.py`** : ligne sur le sable refaite en trois colonnes (`#tri`, seulement en « Chiffres B »), **valeur principale centrée sous son titre**. Vent : flèche à gauche, unité à droite, « rafales 31 » juste dessous. Houle : hauteur et période, kJ dessous ; **toucher la houle** montre la houle secondaire à la place des kJ. Marée : **plus de coef**, les 4 heures en plus grand, flèches **blanches de la même forme** que le vent et la houle (il n'aimait pas les flèches bleues).
   - **Puis `gen65.py`** : courbe de houle avec une **échelle régulière qui part de 0** (0 à 4, plus haut les jours de grosse houle).
   - **Puis `gen66.py`** : il aime l'**échelle de Yadusurf** : la même tous les jours, large et régulière de 0 à 2,5 m, resserrée jusqu'à 4 m, très serrée au-delà (330, 184 puis 70 par mètre sur sa capture). Un trait tous les 50 cm. **Plus de « m »** sur la courbe du jour ni sur la semaine (« ça surcharge ») ; les unités restent sur le sable, question posée.
   - **Puis `gen67.py`** (son idée) : toucher l'encart Houle le **coupe en deux**, « Primaire » et « Secondaire » côte à côte (flèche, hauteur, période, kJ), secondaire en violet ; retoucher revient à la houle seule. Remplace l'échange avec les kJ de gen64. Les **unités restent sur le sable** (décidé). À juger par lui.
   - **Puis `gen68.py`** : provenance de la houle en lettres **sous sa flèche** (ONO, SO…), comme le vent ; houle seule, primaire et secondaire. La houle coupée en deux lui plaît (« pas mal »).
   - **Puis `gen70.py`** (fait par un autre agent, d'après ses photos) : « avec lèvre » refaite. Plus de ruban turquoise : un gros amas de mousse haut qui s'ouvre des deux côtés et ne s'affaisse plus. **Pas de lèvre creuse, il n'y tient pas.** Son avis : « presque parfait ». Finitions en cours chez l'agent (bords de l'amas, haut en dents de scie, relief, embruns). « La nôtre » et « Séries » inchangées au pixel près. Fausse alerte de plantage le 29 décembre : la page s'ouvrait bien, c'était le message d'une page fermée trop tôt (corrigé par `gen69.py`, à passer avant gen70). Fluidité sur son téléphone à confirmer.
   - `gen71.py` (après gen70) : courbe de houle plus haute de 32 %, le vent remonte dans la bande vide du haut de la carte (`BT=Z0(545)`), la 3D garde sa taille. Traits d'échelle presque effacés, seuls les deux chiffres qui encadrent la houle de l'heure regardée (un seul au-dessus de 4 m). **« Modèles » a déménagé** de la carte vers la 3D, en haut à gauche sous « Meilleur ».
   - `gen72.py` (après gen71) : vent collé en haut de la carte, direction **sous** la flèche de l'heure choisie. L'espace gagné reste **vide pour respirer** : il ne veut pas que la courbe grandisse à chaque fois. Retirés avec son accord : les lignes horizontales et les chiffres du matin et du soir (reste le maximum du jour).
   - `gen73.py` (après gen72) : à gauche de la courbe de houle, le **plus haut** et le **plus bas** de la journée, chacun à son niveau (au-dessus et en dessous de la courbe). Échelle **identique tous les jours**, 0 tout en bas et 1 m nettement au-dessus, cinq petits repères au bord (un par mètre). Remplace les deux chiffres qui changeaient avec l'heure.
   - `gen75.py` (après gen73) : journées d'exemple demandées. Aujourd'hui de 0,9 à 4,5 m ; mercredi 30, journée normale de 1 à 2,2 m ; dimanche 3, de 0 à 2,5 m (mer plate à 0). Avant lui, `gen74.py` (après gen73) : échelle de la courbe de houle régulière de 0 à 3 m, resserrée de 3 à 5 m, arrêtée à 5 m (au-delà il ne surfe plus). Les deux sont dans l'artefact.
   - `gen76.py` (après gen75) : traits blancs hachés sur les crêtes supprimés (c'était le reflet du ciel, large d'un pixel) ; **reflet gardé en vue du ciel seulement**, teinte unie en Dune et Bord ; bords lissés (`antialias:true`) et départ à 75 % de netteté au lieu de 50 %. Attention : avec `?h=` la page de test est à 100 % ; ajouter `&q=.5` ou `&q=.75` pour voir comme sur le téléphone. Fluidité à confirmer.
   - `gen77.py` (après gen76) : le point et l'étiquette « Montalivet » de la vue du ciel sont retirés (sa demande). Le nom du spot est un titre en haut à gauche de la 3D, devant l'heure, dans les trois vues.
   - `gen70.py` refait le 29 décembre à 23 h 25 (même place dans l'ordre, avant gen71) : la mousse a **une seule vitesse**, comptée image par image, et avance avec la vague. Avant, l'échelle du grain multipliait un temps qui grandit : plus la page restait ouverte, plus la mousse accélérait ou reculait. Crête calculée en JavaScript. Restes faibles : petites pointes au bord de l'écume qui tombe, mousse floue en vue Bord, dérive de l'écume laissée derrière non mesurée, rien essayé sur téléphone.
   - `gen78.py` (après gen77) : grosses vagues, la mousse baisse plus tôt et plus bas une fois cassée, pour revoir la vague de derrière (il voyait « juste un amas de mousse »). Progressif à partir de 2,9 m à 13 s environ, rien en dessous. Même formule en GLSL et en JavaScript, à changer ensemble. Mouvement de la mousse jugé « pas mal du tout » sur son téléphone.
   - `gen79.py` (après gen78), son accord : la casse dépend de la période, « avec lèvre » seulement. Sous 8 s, plusieurs petits pics en désordre et mousse qui baisse vite ; de 11 à 14 s, le pic qui s'ouvre des deux côtés ; après 18 s, une grande partie de la ligne tombe presque d'un coup. Passage progressif entre les trois. C'est une tendance : les vrais bancs de sable ne sont pas connus. Même formule en GLSL et en JavaScript.
   - `gen80.py` (après gen79), son idée : jauge de marée entre les deux flèches, qui se remplit quand la mer monte et se vide quand elle descend, selon le temps écoulé entre les deux marées.
   - `gen81.py` (après gen80, dont il remplace la petite jauge), son dessin : pleines mers en haut, jauge couchée au milieu, basses mers en bas. Flèche basse à gauche, haute à droite, celle qui ne sert pas est pâle. L'eau va à droite quand ça monte, à gauche quand ça descend ; un trait à pointe donne le sens ; le temps restant est écrit dans la jauge.
   - `gen82.py` (après gen81), son choix : « Haute » et « Basse » écrits devant les heures de marée. Heures un peu réduites (26, et 32 pour la prochaine) : au-dessus, « Haute » touche une heure comme 10:51.
   - `gen83.py` (après gen82), son idée : une seule flèche en diagonale à gauche de la jauge (monte : en haut à droite ; descend : en bas à gauche, comme l'eau dans la jauge), et le **coef revient** à droite, sans le mot. Plus petit au-dessus de 99.
   - `gen84.py` (après gen83), sa disposition : tout centré, de haut en bas « Marée », « Haute », 2 heures, flèche + jauge + coef, 2 heures, « Basse ». L'encart descend de 10 unités de plus que les deux autres ; plus rien de libre en hauteur.
   - `gen85.py` (après gen84), son accord : les trois encarts remontent de 18 unités, la marée prend cette hauteur. En vue du ciel, les titres « Vent » et « Houle » arrivent sur le bord de l'eau.
   - `gen86.py` (après gen85), son idée : la jauge se remplit **toujours de gauche à droite** jusqu'à la prochaine marée, puis repart à gauche (elle ne se vide plus). Plus de pointe, un trait lumineux au bout. La flèche en diagonale donne le sens : en haut à droite ça monte, en bas à droite ça descend.
   - `gen87.py` (après gen86), son idée : une lueur bleue part des deux bouts arrière de la flèche de marée, suit les bords et se rejoint à la pointe (environ 2 s), puis pause d'une seconde. La flèche ne bouge pas. Arrêtée si le téléphone réduit les animations. À juger par lui (discrétion).
   - `gen88.py` (après gen87) : pause de la lueur ramenée à 0,5 s, à sa demande ; il la trouve jolie et fluide.
   - `gen91.py` (après gen88 ; 89 et 90 réservés aux agents), sa disposition des deux houles : 1. taille et période collées, 2. flèche, direction et degrés, 3. kJ.
   - `gen92.py` (après gen91), à sa demande : les deux houles descendent jusqu'au niveau de « Basse », taille et période en 48. C'est le maximum en largeur (« 4,4 m 16 s » laisse environ 3 px de chaque côté). Sa règle : ne pas hésiter à utiliser la hauteur libre du sable.
   - `gen93.py` (après gen92), essai demandé : **vent** : flèche plus grosse tout à gauche, décollée du chiffre, chiffre en 72 sous le titre, km/h dessous, rafales tout en bas. **Deux houles** : kJ en deuxième ligne, direction et degrés en troisième, en 18 comme « Haute » et « Basse ».
   - `gen89.py` et `gen90.py` (agents, à passer après gen88 et avant gen91). **89** : Soulac, vues Dune et Bord, 25 m plus au nord, la mer est dégagée ; à remettre à 0 (`DECAL`) si le nouveau relief de Soulac entre dans la maquette. **90** : eau refaite (grain tiré de la photo de mer déjà dans la page, teinte du ciel de l'heure, horizon adouci, dentelle d'écume, grain net sur la mousse en vue Bord). Rien essayé sur téléphone. Si la mousse en vue Bord fourmille : baisser `.33` dans la ligne `ecl=`.
   - `gen94.py` (après gen93) : largeurs vent 210, houle 390, marée 268. Houle seule en 78, les deux houles en 52, kJ réduits (23 et 22) mais plus gros que la direction (18 à 20). Calé sur ses valeurs extrêmes : vent 110 ONO, houle 4,5 m 21 s et 3,5 m 15 s, coef 129.
   - `gen96.py` (après gen94 ; gen95 réservé à l'agent des points de vue) : rafales, mot plus petit, chiffre plus gros centré sous celui du vent, unité en petit derrière.
   - `gen97.py` : vue Bord, la vague cassée baisse plus tôt et plus bas (`BD`, 0 en Dune, 1 en Bord), on revoit l'eau et la vague suivante. Vue Dune identique au pixel près.
   - `gen98.py` : **prêt, pas dans l'artefact ; il est d'accord mais plus tard, attendre son signal**. Bâtiments à leur vraie hauteur : les fichiers des villes les multiplient par 1,6 (`K` dans `cote/ville.py`), corrigé au chargement sans refaire les fichiers. À porter aussi dans `mer3d.html`.
2. **« Placer »** : un enregistrement existe dans `reglages/base` (17 h 26 UTC, écran 411×764) : `{"el":{"rafales":{"s":1.001,"x":42,"y":106},"ventu":{"x":5,"y":-26},"ventv":{"x":-1,"y":-4}},"h":{},"v":1}`. Il n'a **pas** dit OK (peut-être un essai) : lui demander avant d'en faire la base, puis relire au cas où il aurait changé.
3. **Eau** : affichée aujourd'hui = celle d'avant les textures Gemini. Comparaison à finir (A eau d'avant ; B eau nouvelle + écume d'avant ; C eau nouvelle + écume dense `deferlante_gemini.webp`, pas encore branchée).
4. **Vues aériennes** : à essayer dans la maquette ; proposer les corrections de coordonnées des spots.
5. **Appli**, préparable sur une branche à part, sans pousser sur `unified` sans son accord : tous les retours 1.0.1020 (tableau de `docs/A_FAIRE.md`), thème clair, ciel absent à 12 h, « Maint. » au lieu de « Now », repère « 1 m » qui touche la courbe, poignée qui doit agrandir marée, vent et houle, étiquette de nuit qui recouvre « 2 m », « sideshore » dans `DayPhrase.kt`.
6. **Phrases** : dans la maquette seulement. « Pas terrible aujourd'hui » et les variantes proposées par l'IA ne sont pas validées.
7. Plus tard : vagues selon la marée pour chaque plage (il faut ses observations ; question posée sans réponse : « à basse mer à Montalivet, combien reste-t-il de 2 m ? »), navigation le long de la côte Montalivet → Le Verdon, choix de la barre du haut (A par défaut, B, C), site web après accord.

### Ce qui s'est passé dans la discussion du 29 décembre
- APK 1.0.1019 puis 1.0.1020 ; il a relu la 1.0.1020 encart par encart et demandé tous les changements **d'abord en maquette**.
- Maquette, dans l'ordre : retours 1.0.1020, mot « Houle » retiré, thème clair, soleil dans Motivation, phrases colorées et bouton pour les faire défiler, Modèles en face du coef, sable réel, chiffres alignés, marée réglable, ciel agrandi, nuages en volume (les photos plates essayées ont été refusées), eau et écume Gemini (puis retour à l'eau d'avant), oyats Gemini, mode « Placer » (zoom, largeur).
- Vagues : il veut une lèvre qui s'enroule ; prompts écrits pour ChatGPT, trois fichiers reçus, le dernier (« Séries ») est le meilleur.
- Erreurs à ne pas refaire : dire qu'une chose est faite ou prouvée sans l'avoir vérifiée ; confondre « maquette » et « appli » ; retirer ou remplacer sans le dire ; réponses trop longues ; attribuer le ciel noir à la nuit (c'est un bug de l'appli).
- Il travaille souvent à la voix : la transcription déforme des mots (« Zoya » = oyats, « les marais » = la marée, « vue d'une » = vue Dune, « PK » = APK). Plusieurs personnes peuvent parler à côté.

### Tâche programmée
29 décembre à **20 h 51 (Paris)** : reprendre le travail à finir pour l'appli (point 5), sur `claude/loving-archimedes-odjqrg` partie de `unified`, sans pousser sur `unified` et sans APK. Le propriétaire autorise aussi les pushs sur `claude/elegant-franklin-gjwm1y`. (L'ancienne tâche de 20 h 51, liée à la session précédente, est désactivée.)

### Appli : commencé le 29 décembre au soir
Sur `claude/loving-archimedes-odjqrg` (partie de `unified`, rien poussé sur `unified`, pas d'APK) : « Maint. » au lieu de « Now », « vent de travers » au lieu de « sideshore ». Non compilé. Tous les autres retours 1.0.1020, le thème clair et le ciel à 12 h restent à faire.

## 6. Comment travailler

- GitHub : se connecter avec un compte qui a accès au dépôt (ou donner à l'IA un accès, sans coller de jeton dans le chat).
- APK : commit sur `unified`, puis donner le lien de l'exécution « APK d'essai (unified) » (`.github/workflows/build-apk.yml`).
- À chaque modification : `docs/JOURNAL.md` (et `docs/A_FAIRE.md`) dans le même commit.
- Images qu'il génère avec Gemini (eau, écume, oyats, déferlante) : lui écrire un prompt détaillé ; textures vues pile du dessus, raccordables, fond noir pour l'écume, magenta uni pour les découpes. Il les envoie dans le chat.

## 7. Message à coller à la nouvelle IA

> Reprends le projet Surf Log du dépôt GitHub dontpanic34/SurfForecast. Lis d'abord `docs/PASSATION.md` sur la branche `claude/elegant-franklin-gjwm1y`, puis les fichiers qu'il cite. Réponds en français et court. Ne code rien dans l'appli et ne lance aucun APK sans mon accord.
