# Idées pour la note : houle primaire, secondaire, période, angle, vent, marée

Conversation du propriétaire avec une autre IA, donnée le 29 décembre 2026 : « garde ça en tête ». **Rien n'est validé ni codé.** Les seuils sont des propositions, pas des mesures.

## Comparé à la note actuelle (`SurfScoring.kt`)

- **Déjà fait** : énergie des deux houles, exposition de la plage, réfraction, période trop courte, vent selon l'angle et la force, rafales, clapot, offshore fort sur petite houle, trop gros selon le niveau.
- **Manque vraiment** : la pénalité de **houles croisées**. Aujourd'hui la houle secondaire ne fait qu'ajouter de l'énergie, même si elle croise la primaire à 80°. C'est l'idée à retenir en premier.
- **À discuter** : période très longue (18 s et plus) qui ferme sur un beachbreak.
- **Contredit un choix en place** : la marée est volontairement hors de la note (« la marée n'entre plus dans la note »). Ne pas la remettre sans son accord.
- **Attention** : le texte donne deux formules de croisement différentes (sin² de l'angle, ou de sa moitié) ; prendre celle du tour 3. Il compte l'énergie en H² × T puis ajoute un bonus de période, alors que l'appli compte en H² × T² : ajouter ce bonus compterait la période deux fois.
- Avant de coder : essayer la pénalité sur ses vraies sessions du journal, puis lui montrer ce que ça change.

## Texte d'origine

=== TOUR 1 ===
Question :
Est ce que en surf la houle primaire et secondaire c'est très important ?

Réponse :
Oui, surtout pour lire la qualité réelle d'un pic et la cohérence du plan d'eau — pas juste la hauteur affichée.

* **Houle primaire (longue période / énergie) :** C'est le moteur. Elle détermine la puissance, la profondeur du déferlement, la capacité à activer les bancs de sable creux et la vitesse de la vague. Sur un beachbreak exposé, c'est elle qui dicte si tu sors un step-up ou un shortboard.
* **Houle secondaire (période plus courte / vent ou train croisé) :** Elle modifie la forme de surface. Selon son angle, elle peut soit ajouter du volume exploitable sur un spot abrité, soit croiser la houle principale et hacher le pic (clapot, fermetures prématurées, multipics désordonnés).
* **Piège classique des prévisions :** Deux spots avec la même hauteur totale peuvent être radicalement différents selon la répartition énergie/période entre primaire et secondaire (ex. 1,5 m en primaire 15 s vs 1 m primaire + 0,5 m secondaire courte croisée).
* **Lecture terrain (angle + bathymétrie) :** L'impact réel dépend de l'orientation du banc de sable, du marégraphe et du vent local. Une secondaire faible mais parfaitement alignée peut sauver une session ; une secondaire forte à 60–90° ruine souvent la propreté des murs.

**Ce qui compte en priorité selon l'usage :**
* **Débutant / coaching :** La primaire reste le repère principal pour la sécurité et la taille ; la secondaire sert surtout à repérer le clapot.
* **Free-surf engagé / lecture de pic :** Les deux comptent, avec un poids décisif sur l'angle relatif (croisement vs alignement) et l'énergie totale.

=== TOUR 2 ===
Question :
Détaille comment pondérer houle primaire, houle secondaire, période et angle dans un score de prévision surf.

Réponse :
Un bon score de prévision surf ne somme pas des mètres : il pondère l'**énergie surfacique**, la **géométrie du spot** (exposition/réfraction) et la **propreté relative** (alignement vs croisement).

### 1. Base physique : énergie avant hauteur
L'énergie d'onde en eau profonde suit $E \propto H^2 T$ (ou le flux d'énergie $P \approx 0{,}5 \cdot H_s^2 \cdot T_e$ en $\text{kW/m}$).
* **Primaire vs secondaire :** Ne jamais pondérer à poids égal. Calcule d'abord l'énergie de chaque train ($E_p$, $E_s$).
* **Règle de départ :** Le score de taille/puissance part de $E_{\text{tot}} = E_p + E_s$, puis on applique un multiplicateur de qualité (vent, marée, croisement).

### 2. Pondération de la période (filtre d'efficacité)
La période contrôle la shoaling/réfraction et la capacité à activer les bancs :
* **Courte ($< 9\text{–}10\text{ s}$) :** Poids réduit sur beachbreak creux ; pénalité si elle domine la primaire.
* **Moyenne ($10\text{–}13\text{ s}$) :** Sweet spot polyvalent.
* **Longue ($14\text{ s}$ et plus) :** Bonus de puissance, mais **plafonnement / seuil haut** par spot (au-delà d'un certain $T$, un beachbreak peut saturer ou fermer).

### 3. Pondération de l'angle (3 couches)
1. **Fenêtre du spot (exposition) :** Facteur de transmission $k_{\text{exp}} \in [0, 1]$ selon l'orientation de la côte (0 si masqué, 1 si plein axe).
2. **Réfraction / bathymétrie :** Ajustement $k_{\text{ref}}$ (ex. bancs orientés, îles, canyons).
3. **Écart angulaire relatif $|\Delta \theta| = |\theta_s - \theta_p|$ (pénalité de croisement) :**
   * $|\Delta \theta| < 25^\circ$ : Trains compatibles (bonus léger si $E_s$ est faible, ou simple addition de volume).
   * $25^\circ\text{–}60^\circ$ : Croisement modéré (pénalité progressive proportionnelle au ratio $E_s / E_p$).
   * $> 60^\circ$ : Forte pénalité de propreté (multipics, clapot, murs coupés).

### 4. Formule de score pratique (0–100)
$$\text{Score} = \text{clamp}_{0}^{100}\Big( S_{\text{énergie}}(E_{\text{eff}}) \cdot M_{\text{période}} \cdot M_{\text{croisement}} \cdot M_{\text{vent/marée}} \Big)$$

* $E_{\text{eff}} = k_{\text{exp},p} E_p + k_{\text{exp},s} E_s$ (après filtre de période min/max du spot).
* $M_{\text{croisement}} = 1 - \alpha \cdot \frac{E_s}{E_p + \epsilon} \cdot \text{sin}^2\!\left(\min\!\left(\frac{|\Delta \theta|}{2}, 90^\circ\right)\right)$, avec $\alpha$ calibré selon la tolérance du spot (ex. $\alpha \approx 0{,}35$ sur beachbreak sensible, $0{,}15$ sur reef/point).

### 5. Calibration par niveau / usage
* **Sécurité / coaching :** Poids fort sur $H_p$ et $T_p$ max ; $E_s$ traité surtout comme facteur d'agitation/clapot.
* **Free-surf engagé :** Poids fort sur $E_p$ (creux/vitesse) et pénalité stricte de $M_{\text{croisement}}$ dès que $E_s / E_p > 0{,}25$ à grand angle.

=== TOUR 3 ===
Question :
Propose des seuils de période, ratio d'énergie et pénalité d'angle calibrés pour un beachbreak atlantique exposé.

Réponse :
### 1. Seuils de période (beachbreak atlantique exposé)

| Régime $T$ | Fenêtre | Rôle sur bancs de sable | $M_{\text{période}}$ (repère) |
| :--- | :--- | :--- | :--- |
| **Clapot / vent** | $< 8\text{ s}$ | Creuse peu, multipics, ferme vite | $0{,}55\text{–}0{,}70$ |
| **Secondaire courte** | $8\text{–}10\text{ s}$ | Volume de surface, peu de puissance réelle | $0{,}75\text{–}0{,}88$ |
| **Standard polyvalent** | $11\text{–}13\text{ s}$ | Cale les séries, bon compromis vitesse/creux | $0{,}98\text{–}1{,}05$ |
| **Longue optimale** | $14\text{–}17\text{ s}$ | Énergie forte, barres marquées, tubes/sections rapides | $1{,}05\text{–}1{,}15$ |
| **Saturation / fermeture** | $\ge 18\text{–}20\text{ s}$ | Risque de murs qui déroulent trop vite ou ferment en bloc | Plafonnement à $0{,}85\text{–}1{,}00$ (selon marée) |

* **Règle d'exclusion secondaire :** Si $T_s < 8\text{ s}$ et $H_s < 0{,}6\text{ m}$, traiter la composante surtout comme bruit de surface (poids réduit dans $E_{\text{eff}}$).

### 2. Seuils de ratio d'énergie ($r = E_s / E_p$, avec $E \propto H^2 T$)

| Zone | Ratio $r = E_s / E_p$ | Lecture terrain | Traitement |
| :--- | :--- | :--- | :--- |
| **Monohoule propre** | $< 0{,}15$ | Primaire dominante, lignes lisibles | Pas de pénalité croisement |
| **Croisement léger** | $0{,}15\text{–}0{,}35$ | Petits pics secondaires, propreté dépend du vent | Pénalité modérée si angle ouvert |
| **Compétition / mixte** | $0{,}35\text{–}0{,}75$ | Plan d'eau irrégulier, multipics fréquents | Pénalité nette ; bonus nul même si aligné |
| **Train inversé / chaos** | $> 0{,}75$ | La « secondaire » dicte le plan d'eau (clapot/fermetures) | Plafonner le score qualité ($\le 55\text{–}65$) |

### 3. Pénalité d'angle et calibration de $\alpha$

* **Paramètre de spot :** $\alpha = 0{,}40$ (beachbreak exposé sensible au clapot ; $0{,}50$ si marée haute/basse bloque déjà les bancs).
* **Formule :**
  $$M_{\text{croisement}} = \max\!\Big(0{,}35,\; 1 - \alpha \cdot \min(r,\, 1{,}5) \cdot \sin^2\!\big(\min(|\Delta\theta|,\, 90^\circ)\big)\Big)$$

| Écart $|\Delta\theta| = |\theta_s - \theta_p|$ | $\sin^2(|\Delta\theta|)$ | Effet avec $r = 0{,}40$, $\alpha = 0{,}40$ | Lecture |
| :--- | :--- | :--- | :--- |
| $0^\circ\text{–}20^\circ$ | $0{,}00\text{–}0{,}12$ | $0{,}98\text{–}1{,}00$ | Trains compatibles ; addition de volume possible |
| $25^\circ\text{–}45^\circ$ | $0{,}18\text{–}0{,}50$ | $0{,}91\text{–}0{,}97$ | Premiers chop/rebonds sur l'épaule |
| $50^\circ\text{–}75^\circ$ | $0{,}59\text{–}0{,}93$ | $0{,}85\text{–}0{,}91$ | Déstructuration franche des murs |
| $80^\circ\text{–}90^\circ$ | $0{,}97\text{–}1{,}00$ | $0{,}84$ (ou $0{,}60$ si $r = 1{,}0$) | Clapot croisé sévère, départs piégeux |

### 4. Garde-fous d'exécution

* **Exposition absolue :** Appliquer $k_{\text{exp}} = 0$ si l'angle sort de la fenêtre du spot $\pm 15^\circ$ (évite qu'une grosse secondaire hors-fenêtre fausse $r$).
* **Plancher de sécurité :** Si $E_p$ dépasse le seuil haut du spot avec $T_p \ge 16\text{ s}$, appliquer un multiplicateur de taille/fermeture distinct de $M_{\text{croisement}}$ (sinon un plan d'eau glassy peut afficher un score trompeur).

=== TOUR 4 ===
Question :
Intègre un multiplicateur marée/vent cohérent avec ces seuils pour un beachbreak atlantique.

Réponse :
Pour rester cohérent avec la formule précédente, le vent et la marée ne doivent pas simplement s'additionner au score : ils agissent comme des **modulateurs physiques** de la propreté de surface ($M_{\text{vent}}$) et de la bathymétrie/ouverture du banc ($M_{\text{marée}}$).

### 1. Multiplicateur de vent ($M_{\text{vent}}$)

L'effet du vent dépend de son angle relatif à la côte ($\Delta\phi_{\text{vent}} = |\theta_{\text{vent}} - \theta_{\text{offshore}}|$) et de sa vitesse $V$ (en km/h ou nœuds).

* **Vent offshore ($0^\circ\text{–}35^\circ$)** : creuse et lisse la vague jusqu'à un seuil où il bloque l'entrée en vague.
  * $0\text{–}5\text{ km/h}$ (glassy) : $1{,}00$
  * $5\text{–}20\text{ km/h}$ (offshore idéal) : $1{,}05\text{–}1{,}12$
  * $20\text{–}35\text{ km/h}$ (offshore fort) : $0{,}95\text{–}1{,}00$ (spray gênant, take-off freiné)
  * $> 35\text{ km/h}$ : $0{,}75\text{–}0{,}85$
* **Vent cross-shore / side ($35^\circ\text{–}110^\circ$)** : dégrade plus vite que l'offshore, mais reste surfable si léger.
  * $< 10\text{ km/h}$ : $0{,}95\text{–}1{,}00$
  * $10\text{–}20\text{ km/h}$ : $0{,}80\text{–}0{,}90$
  * $> 20\text{ km/h}$ : $0{,}60\text{–}0{,}75$
* **Vent onshore ($110^\circ\text{–}180^\circ$)** : crée du clapot local qui s'ajoute à la pénalité de croisement.
  * $< 10\text{ km/h}$ : $0{,}85\text{–}0{,}92$
  * $10\text{–}20\text{ km/h}$ : $0{,}65\text{–}0{,}78$
  * $20\text{–}30\text{ km/h}$ : $0{,}45\text{–}0{,}60$
  * $> 30\text{ km/h}$ : $0{,}25\text{–}0{,}40$

**Couplage houle/vent (indispensable) :**
Un vent offshore fort ($> 25\text{ km/h}$) est bien toléré sur une houle puissante ($T_p \ge 13\text{ s}$), mais il peut écraser une petite houle courte ($T_p < 10\text{ s}$). À l'inverse, un onshore de $15\text{ km/h}$ détruit moins une houle de $15\text{ s}$ qu'une houle de $9\text{ s}$.
* Ajustement simple : réduire la pénalité onshore de $10\text{–}15\%$ si $T_p \ge 14\text{ s}$ et $H_p \ge 1{,}5\text{ m}$.

---

### 2. Multiplicateur de marée ($M_{\text{marée}}$)

Sur un beachbreak atlantique, la hauteur d'eau $h$ et le sens de la marée (**montante** vs **descendante**) modifient la vitesse de déferlement et le taux de fermeture.

* **Plage optimale (exemple type banc intermédiaire, à ajuster par spot) :**
  * **Basse ($0\text{–}25\%$ du marnage)** : $0{,}70\text{–}0{,}90$ (tendance à fermer si $T_p \ge 14\text{ s}$ ou gros coeff).
  * **Mi-marée montante ($25\text{–}65\%$)** : $1{,}00\text{–}1{,}08$ (souvent la fenêtre la plus propre et la plus longue).
  * **Haute ($75\text{–}100\%$)** : $0{,}65\text{–}0{,}85$ (vagues molles ou shorebreak selon le banc).
  * **Mi-marée descendante ($65\text{–}25\%$)** : $0{,}92\text{–}1{,}02$ (souvent plus creux, mais ferme plus vite).

**Couplage marée / période / coefficient :**
* **Forte période ($T_p \ge 15\text{ s}$) + marée basse :** pénalité supplémentaire de $-0{,}15$ (fermetures en bloc).
* **Gros coefficient ($\ge 90$)** : élargir la pénalité aux extrêmes (courants de baïne plus forts, variation rapide du banc : $-0{,}05$ à $-0{,}10$ hors fenêtre optimale).

---

### 3. Intégration dans le score global

$$M_{\text{vent/marée}} = \text{clamp}_{0{,}20}^{1{,}15}\Big( M_{\text{vent}} \cdot M_{\text{marée}} \Big)$$

Puis la formule complète devient :

$$\text{Score} = \text{clamp}_{0}^{100}\Big( S_{\text{énergie}}(E_{\text{eff}}) \cdot M_{\text{période}} \cdot M_{\text{croisement}} \cdot M_{\text{vent/marée}} \Big)$$

**Garde-fou anti-cumul :** Si $M_{\text{croisement}} < 0{,}75$ **et** $M_{\text{vent}} < 0{,}75$, la dégradation est déjà critique (plan d'eau haché + vent onshore). Inutile de laisser la marée remonter le score artificiellement : plafonner $M_{\text{vent/marée}}$ à $0{,}75$ maximum dans ce cas.
