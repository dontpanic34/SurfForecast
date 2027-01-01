# Le pic de houle dans l'encart (maquette, à valider)

Vue Nouveau, encart Motivation : les noms de planche (à droite de la phrase) sont remplacés par « Pic 4,2 m ven. 19 h ». Le toucher règle l'écran sur ce jour et cette heure. Aucun code dans l'appli.

- `maquette.html` : maquette interactive (aujourd'hui / avec le pic, quatre cas, écran de l'étoile). Refaite par `python3 gen.py` (source : `modele.html` et `../encart-boutons/maquette.html`).
- `avant-apres-412.png`, `-360.png` : aujourd'hui, avec le pic, pic touché, choix de l'étoile.
- `cas-1-*.png` : houle en baisse (rien, ou « En baisse »), pic dans 2 h. `cas-2-*.png` : texte long.

## Ce qui disparaît
Les planches de l'encart (jusqu'à 3 noms avec leur jauge de ressemblance). Rien d'autre.

## Vérifié dans le code (`unified`, 1er janvier 2027)
- Les noms de l'encart ne sont pas des onglets : ce sont les planches de tes sessions bien notées faites dans des conditions proches (`closeBoards`, `NouveauVue.kt`).
- L'étoile se choisit dans **Carnet > Mon matériel** (pas dans les Réglages) ; une planche en mousse ne peut pas l'avoir.
- **L'étoile ne guide aucun conseil** : elle ne change que le volume conseillé affiché dans Mon matériel. La phrase de l'encart ne dépend d'aucune planche. Après ce changement, la vue Nouveau ne conseillerait donc plus de planche.

## Propositions de l'assistant, à confirmer
- Pic : la plus grosse taille au bord à venir sur les 7 jours, après une montée. Pas de montée : rien (ou « En baisse »).
- Dans moins de 3 h : « dans 2 h » à la place du jour et de l'heure.
- Texte long : la phrase n'est jamais coupée ; si le pic ne tient pas à côté sur deux lignes, il passe sur une ligne au bout du détail.
- Faire suivre le conseil à la planche étoilée serait un ajout à décider (où l'écrire, et quoi).

Chiffres inventés ; écran reconstitué à partir d'une capture du téléphone.
