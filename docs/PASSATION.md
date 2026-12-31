# Passation : reprendre Surf Log

État au 31 décembre 2026. À lire en premier, les autres fichiers seulement quand la tâche le demande (`JOURNAL.md` et `A_FAIRE.md` sont longs : n'en lire que le haut). L'ancienne passation est dans `PASSATION_ANCIENNE.md`.

## Règles du propriétaire

- Français, réponses **courtes**. Pronom neutre. S'il demande si c'est fait : « non, en cours ».
- **Répondre avant d'agir** quand il pose une question.
- **Ne rien lancer sans lui en parler** (« tu lance rien avant de m'en parler »).
- **Maquette d'abord**, puis son « go », puis le code. **Aucun APK sans accord explicite.**
- **Ne rien retirer sans le demander** ; annoncer tout ce qui disparaît ou se déplace. Ne rien ajouter qu'il n'a pas demandé.
- Des images plutôt que des descriptions.
- **Pas de phrases** dans l'appli pour compenser : il veut des prévisions précises.
- La page d'accueil lui convient telle quelle : ne pas la retoucher sans demande.
- Économiser le quota. Il avait demandé « un agent par mission de la todo » ; un agent coûte plus de quota : je lui ai proposé de faire les petites tâches moi-même, **pas encore de réponse**.
- Vent : « glassy, offshore, side-off, side-on, onshore » ou « vent de travers », jamais « sideshore ».
- Ne pas lire `mer3d.html` ni `repere.html` en entier. Ne pas demander de secret ; ne pas lire `/api/report`. Dépôt public : aucun identifiant ni donnée personnelle.

## Branches

- `web` : le site surflog.fr, ne rien changer sans accord.
- `unified` : l'appli Android ; pousser dessus fabrique l'APK signé (numéro 1000 + run), sur son ordre seulement.
- `claude/loving-archimedes-odjqrg` : le code en cours (en avance sur `unified`).
- `claude/elegant-franklin-gjwm1y` : la documentation (dont ce fichier).

## Où on en est

- **Dernier APK : 1029** (vue 2D, vue du ciel nette, note prévue relue, nouvelles phrases, spots déplacés, orientations). **Rien de vérifié sur téléphone**, sauf les captures de l'audit. Il devait dire ce que ça donne.
- **Codé, pas encore en APK** (prochain : 1030) : barre des spots (`SpotHeader.kt`), boutons webcam en touches avec globe (`CamRail.kt`). 312 tests, 0 échec. Jamais vus à l'écran. Dernière question posée : « Je lance un APK avec la barre et les boutons ? », pas de réponse.
- **Audit et refonte** : `AUDIT_REFONTE_1029.md`.
- **Marée** : calcul de la taille selon la marée pour 41 spots, non vérifié, non codé (`MAREE.md`, `maree-regles.json`). Il a répondu « plus ou moins » : à grosse marée haute il y a parfois trop d'eau, ce que le calcul ne voit pas.
- **Observations Montalivet** : question tous les jours à 12 h 41 (tâche planifiée), réponses dans `OBSERVATIONS_MONTALIVET.md`.
- **Spots** : il peut faire lui-même un fichier « région ; nom ; position » à ajouter. Liste provisoire de 144 noms d'autres annuaires (`SPOTS_LISTE.md`, `spots-liste.json`). Sa décision (31 décembre) : ajouter des noms et positions relevés sur Duckrew est possible, sans leurs textes. Recherche dans OpenStreetMap proposée (hôte `overpass-api.de` à autoriser), pas de réponse.
- **Todo et audits** : haut de `A_FAIRE.md` et `AUDITS.md` (Litto3D, bouée dans la 3D, troisième vue carte).
- **Liste courante** : `TODO.md`, complétée le 31 décembre (refonte, comparaison des spots, « Ouvrir dans Brave »).
- **Connu** : Porspoder montre toujours le bourg en 3D ; Capbreton réglé à 300° alors que la mesure donne environ 290° (question restée sans réponse ; du sud au nord : Les Océanides, La Piste, Santosha, Le Prévent).

## Compiler

Le SDK Android n'est pas fourni : il faut le réinstaller, puis
`bash gradlew --max-workers=2 --console=plain --continue :app:compileReleaseKotlin :shared:testAndroidHostTest :shared:compileKotlinWasmJs`
