# Passation : reprendre Surf Log

État au 29 décembre (vers 17 h 50 UTC). Ce fichier est fait pour qu'une autre IA reprenne le travail sans rien connaître de la conversation.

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

## 5. Ce qui reste à faire, dans l'ordre

1. **« Placer »** : attendre qu'il place les éléments et dise OK ; relire `reglages/base` et en faire les valeurs de base de la maquette.
2. **Vagues : en pause** à sa demande, à reprendre ensuite. Il trouve l'eau avec les nouvelles textures « moins jolie qu'avant » (à comparer : A eau d'avant, affichée aujourd'hui ; B eau nouvelle + écume d'avant ; C eau nouvelle + écume dense). C n'est pas fini : l'image `deferlante_gemini.webp` (dans `docs/maquettes/journee-3d/`, raccord à vérifier) n'est pas encore branchée.
3. Il veut une **vraie lèvre qui casse** (surplomb, déroulé, embruns, face brillante, lèvre turquoise, eau claire au bord avec sable et caustiques, sable mouillé, scintillement), inspirée du niveau visuel d'Horizon Forbidden West, sans rien copier. Pas commencé. Ses images de référence ont été envoyées dans le chat, elles ne sont pas dans le dépôt. Il essaie aussi de la faire produire par ChatGPT (fichier HTML WebGL 1 autonome avec `maj({hauteur, periode, vent, directionVent, maree, heure})`), à adapter quand il l'envoie.
4. Après son « go » : porter dans l'appli tous les retours (tableau de `docs/A_FAIRE.md`), le thème clair, le correctif du ciel, « Maint. » au lieu de « Now », le repère « 1 m » qui touche la courbe, la poignée qui doit agrandir marée, vent et houle. En pleine nuit, l'étiquette de hauteur recouvre le repère « 2 m ».
5. Phrases : les nouvelles sont dans la maquette seulement. Celles proposées par l'IA (« Pas terrible aujourd'hui » et variantes) ne sont pas validées.
6. Plus tard : vagues selon la marée pour chaque plage (il faut ses observations), navigation le long de la côte Montalivet → Le Verdon, choix de la barre du haut (A par défaut, B, C), site web après accord.

### Vague produite par ChatGPT (29 décembre)
`docs/maquettes/vagues/SurfLog-Vague-Unique.html` : une vague avec lèvre qui déroule (WebGL 1). Le propriétaire la trouve « pas mal ». Défauts : quadrillage dans l'eau derrière l'écume, ciel et sable lisses, une seule vague ; fluidité sur téléphone inconnue. Une tâche programmée à 20 h 51 (heure de Paris) doit l'essayer dans la maquette derrière un bouton, la vague actuelle restant par défaut. Ceci remplace la pause sur les vagues. Version plus récente, à prendre pour l'essai : `docs/maquettes/vagues/SurfLog-Series.html` (séries de vagues au large, quadrillage disparu ; restent les crêtes en pointillés, ciel et sable lisses).

## 6. Comment travailler

- GitHub : se connecter avec un compte qui a accès au dépôt (ou donner à l'IA un accès, sans coller de jeton dans le chat).
- APK : commit sur `unified`, puis donner le lien de l'exécution « APK d'essai (unified) » (`.github/workflows/build-apk.yml`).
- À chaque modification : `docs/JOURNAL.md` (et `docs/A_FAIRE.md`) dans le même commit.
- Images qu'il génère avec Gemini (eau, écume, oyats, déferlante) : lui écrire un prompt détaillé ; textures vues pile du dessus, raccordables, fond noir pour l'écume, magenta uni pour les découpes. Il les envoie dans le chat.

## 7. Message à coller à la nouvelle IA

> Reprends le projet Surf Log du dépôt GitHub dontpanic34/SurfForecast. Lis d'abord `docs/PASSATION.md` sur la branche `claude/elegant-franklin-gjwm1y`, puis les fichiers qu'il cite. Réponds en français et court. Ne code rien dans l'appli et ne lance aucun APK sans mon accord.
