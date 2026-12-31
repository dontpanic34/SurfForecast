# Audit graphique de l’appli 1029 (31 décembre 2026)

Texte du rapport fourni par le propriétaire. Les captures et maquettes ne sont pas dans le dépôt (public, informations personnelles) : lui redemander l’archive « 07 - Audit 1029.zip » au besoin.

## Ce qu’il a décidé

- D’accord avec presque toute la refonte, **sauf la page d’accueil** : webcam, bandeau Motivation, boutons de vue et 2D / 3D ne bougent pas (« notre page elle est parfaite »).
- Exceptions validées sur l’accueil : la barre des spots (notre loupe gardée) et les quatre boutons en touches (variante A, globe). Codées, pas encore dans un APK.
- Thème clair de l’accueil et fiches 03 / 28 (webcam en écran à part) : écartés.
- Ordre proposé, pas encore validé : 1. reproduire et corriger les 4 défauts (le « + » qui couvre Sessions, niveaux coupés, formulaire de planche hors écran, deux fenêtres superposées) ; 2. carnet et matériel ; 3. modèles et choix du spot ; 4. réglages et leçons. Maquette à chaque fois.
- Réserves : la maquette 90 perd des vignettes et une caméra proche ; beaucoup de boutons deviennent du simple texte.

## Rapport

SURFLOG   /   REVUE GRAPHIQUE   /   31 DÉCEMBRE 2026
Android 2.0.1029   •   Pixel 10 Pro   •   56 comparaisons

La vue simple est la référence. La note évalue la cohérence de chaque écran actuel avec cette vue. Elle ne juge ni la précision des prévisions ni l’intérêt de la fonction. Chaque numéro relie les PNG des dossiers Pixel et Propositions. La galerie autonome inclut des versions légères à agrandir. Les originaux peuvent contenir des informations personnelles, notamment le carnet et les mensurations.

PLAN DE REFONTE

1. Modèles et choix du spot (02, 22). Les deux écrans les plus éloignés de la lecture immédiate recherchée. Une valeur par colonne et une seule unité en tête. Dans la liste, séparer l’action de choisir un spot de celle de l’ajouter aux favoris. Vérifier que la date et l’heure du modèle suivent la sélection. La différence entre 20 h et 13 h sur les premières captures ne suffit pas à prouver un défaut.
2. Carnet (15, 16, 54, 17). Bloquer une ligne d’actions hors de la liste. Sur 16, toucher le bord droit de Sessions ouvre le formulaire. Le test de correction consiste à ouvrir la liste sur toute sa largeur quand les statistiques sont déployées.
3. Profil et matériel (05, 09, 97). Tous les noms de niveaux doivent tenir même en grand texte. Après Modifier, afficher immédiatement la bonne planche. Ne pas mettre Supprimer à côté de la commande d’édition.
4. Historique (33, 34). Vérifier le sens de la conservation de deux jours. Les dates visibles couvrent dix jours. Afficher les sources au niveau du relevé. Relever les valeurs dans l’original pour l’implémentation.
5. Affichage avancé et satellite (56 à 69). Refaire le trajet Avancé → Modèles → Réglages → Simple. L’écran 69 montre deux fenêtres superposées. À reproduire sur une deuxième installation. Contrôler le bas du satellite avec la navigation Android et le texte agrandi.
6. Apprentissage et thème clair. Garder les mêmes repères d’une leçon à l’autre. En clair, conserver la scène et réserver une surface sombre aux graphiques contrastés.

RÈGLES COMMUNES PROPOSÉES

Fond bleu nuit #0B1821, groupes #132935, texte #F1F7FA, accent #80D2F3, détails #93ADBB. La qualité des conditions conserve ses couleurs. Une pastille sert à révéler une action difficile à deviner. Un onglet actif est souligné. Les listes sont séparées par un trait discret. Marges de 16 à 20 dp, titres 20 sp, corps 15 à 16 sp, chiffres tabulaires. Cibles tactiles visées de 48 dp, même pour les petites icônes. Vérifier les tailles de texte et l’agrandissement Android avant livraison. Garder le jour, l’heure et le spot au retour. Les pages de réglages et les leçons peuvent défiler, la vue simple doit rester sur un écran.

COUVERTURE ET LIMITES

L’APK GitHub du build 1029 a été récupéré. L’appli installée sur le Pixel portait déjà le même numéro. Elle a été utilisée sans réinstallation. Il ne s’agit pas d’une comparaison binaire. Les captures n’ont pas toutes été faites au même instant ou au même spot. Quelques-unes ont été prises pendant des changements de l’écran. Seules les vues lisibles sont retenues.

Parcours observés sur le Pixel
• Prévisions simples, webcam, annuaire, cadrage, spots, ajout de pic et onglet GPS, Où surfer, modèles, sources auto. Vues large, dune, bord et 2D. Thème clair et retour au sombre.
• Réglages, profil, aide du profil, première question sur douze, matériel, volume, formulaire de planche, calendrier, statistiques, liste, formulaire de session.
• Application, aide et langues, historique et détail, trois chapitres et douze leçons. Le bas de deux leçons longues est joint en complément.
• Affichage avancé, cartes, réglages jour et semaine, satellite Copernicus et IGN. Retour au mode simple sombre, Montalivet, motivation normale. Le créneau final dépend de l’heure de consultation.

Commandes visibles ou repérées, sans validation complète
• Les commandes de chaque fiche forment une liste de conservation. Leur fonctionnement individuel, le maintien des choix après redémarrage, les gestes longs, le mode paysage, les cinq langues et chaque combinaison de taille de texte restent à tester.
• Les onze autres étapes du questionnaire, les choix manuels de modèles, la visite guidée, les options avancées de chaque carte, les critères de classement, les flux des autres webcams, les commandes externes, les filtres détaillés et les erreurs réseau ne sont pas tous couverts.
• Le rapprochement avec une session dépend des données disponibles. Aucun rapprochement forcé. Le code de MainScreen.kt contient une comparaison conditionnelle et un branchement onOpenShore à null. Dans WeatherCardComponent.kt, onOpenDetail est déclaré mais son utilisation n’a pas été établie. Vérifier les points d’entrée avant de considérer ces vues accessibles.
• Pas de paiement, suppression, sauvegarde de profil, ajout de session ou de planche, accès développeur, géolocalisation, modification des favoris, épinglage système, envoi ou publication. Utiliser une installation de test et un profil fictif pour ces parcours.
• L’index technique recense les occurrences détectées dans les sources Kotlin. Plusieurs occurrences peuvent décrire le même bouton et les composants personnalisés peuvent échapper à la recherche. Ce n’est ni un décompte de boutons ni un procès-verbal de tests.

Lecture des propositions
Chaque note est une appréciation visuelle sur 10. Hiérarchie et composants comptent chacun pour trois points, lisibilité et espace chacun pour deux. Les images proposées sont des maquettes statiques, certaines avec contenu abrégé, valeurs illustratives et extraits des images du Pixel. Les PNG du dossier Pixel sont les originaux. Les graphiques des maquettes ne doivent pas servir de données de prévision. Aucune refonte n’a été appliquée à l’APK.

FICHES

02  /  Décider  /  Modèles   •   4/10
Le jour est identifiable. Les valeurs sont collées en bout de ligne et le grand vide avant le graphe sépare les modèles de leur contexte. Aligner chaque unité et mettre les deux écarts en tête.
À conserver — Jour · heure du graphe · réglages des sources · fermer

22  /  Décider  /  Choisir un spot   •   4/10
La recherche est bien placée. Deux rangs de pastilles coupent les régions et les favoris se perdent dans la liste. Garder deux filtres lisibles, une étoile par ligne et deux actions distinctes.
À conserver — Rechercher · pays · région · spot · étoile · pic · où surfer

13  /  Décider  /  Sources et modèles   •   6/10
Le choix Auto est clair. Les paragraphes serrés dans un cadre rendent les sources difficiles à comparer. Afficher la source en premier, puis la règle de calcul.
À conserver — Auto · choix manuel · appliquer · retour · fermer

14  /  Décider  /  Où surfer ?   •   6/10
Le fond de carte donne un repère. La légende, le bandeau et la liste répètent le classement. Garder les numéros sur la carte, le détail dans la liste et la date au-dessus.
À conserver — Distance · date · repères · classement · fermer

23  /  Décider  /  Pic personnel · position   •   6/10
La confidentialité est expliquée. Éviter la seconde fenêtre par-dessus la recherche et préciser le champ attendu avant la validation.
À conserver — Mode de position · localisation ou lire · nom · favori · enregistrer · fermer

24  /  Décider  /  Pic personnel · GPS   •   6/10
La confidentialité est expliquée. Éviter la seconde fenêtre par-dessus la recherche et préciser le champ attendu avant la validation.
À conserver — Mode de position · localisation ou lire · nom · favori · enregistrer · fermer

15  /  Carnet  /  Journal de session   •   7/10
Le calendrier fonctionne bien, mais les couleurs saturées dominent et le + flotte dans un grand vide. Garder la grille, calmer les aplats et réserver une ligne aux deux actions.
À conserver — Mois précédent et suivant · dates · stats · sessions · matériel · ajout · fermer

16  /  Carnet  /  Statistiques   •   4/10
Le + couvre le bord droit de Sessions. Un appui à cet endroit a ouvert l’ajout. Séparer le pied fixe de la liste et rendre la ligne Sessions entièrement accessible.
À conserver — Détail des notes · replier · liste · matériel · ajout

54  /  Carnet  /  Liste des sessions   •   5/10
Les filtres sortent à droite et le + concurrence Supprimer. Regrouper les filtres secondaires sous Filtres et placer les actions sur une ligne réservée.
À conserver — Tout · note · motivation · planche · modifier · supprimer · ajouter

17  /  Carnet  /  Ajouter une session   •   5/10
La comparaison prévu/vécu est précieuse. Les petites pastilles de note et le bouton grisé rendent la suite peu évidente. Afficher le choix attendu et laisser une vraie cible par appréciation.
À conserver — Spot · jour · heure · durée · planche · ressenti · note · média · enregistrer · fermer

05  /  Profil et matériel  /  Profil   •   5/10
Le niveau ressort bien. Les libellés Débuta et Intermé sont tronqués. Passer à cinq lignes de largeur complète et distinguer le niveau actuel du niveau consulté.
À conserver — Comparer les niveaux · explication · questionnaire · matériel · retour · fermer

12  /  Profil et matériel  /  Le rôle du profil   •   6/10
Les explications sont utiles mais le niveau disparaît sous le texte. Garder le résultat en tête et hiérarchiser les quatre effets du profil.
À conserver — Masquer · comparer · questionnaire · matériel

93  /  Profil et matériel  /  Questionnaire   •   7/10
Les réponses restent lisibles. Deux barres concurrentes suggèrent deux progressions. Garder celle des questions et écrire le niveau provisoire en clair.
À conserver — Retour · 3 choix · fermer · progression sur 12 questions

09  /  Profil et matériel  /  Matériel   •   5/10
Le volume est bien mis en avant. Les tags et les actions rouges se répètent trois fois. Résumer les usages en texte et déplacer Supprimer dans le détail.
À conserver — Volume · poids · âge · principale · conditions · modifier · supprimer · ajouter

10  /  Profil et matériel  /  Volume conseillé   •   7/10
Les fourchettes se comparent bien. La phrase qui explique où toucher est loin des chiffres. Montrer la sélection par une coche et garder les litres alignés.
À conserver — Types de planche · masquer · mensurations · planches

97  /  Profil et matériel  /  Édition de planche   •   4/10
Après Modifier le formulaire est sous la liste, hors champ. Faire apparaître directement le nom et les dimensions avec un retour explicite.
À conserver — Nom · type · longueur · largeur · épaisseur · volume · ailerons · annuler · enregistrer

98  /  Profil et matériel  /  Volume et ailerons   •   5/10
Le résultat calculé est pertinent. Le paramétrage de la planche du jour paraît appartenir à la fiche. Le laisser au niveau Matériel et isoler la suppression.
À conserver — Volume réel · ailerons · annuler · enregistrer · affichage planche du jour

08  /  Réglages  /  Réglages   •   7/10
Les rubriques sont déjà logiques. Le double encadrement et le bouton de soutien très présent attirent plus que les choix. Garder la valeur active en bleu et alléger le pied.
À conserver — Profil · matériel · où surfer · sources · texte · affichage · soutien · fermer

29  /  Réglages  /  Réglages · suite   •   6/10
Le libellé Widget, installation et journal promet plus que la page observée. Nommer la destination réelle et séparer les outils développeur de l’aide.
À conserver — Widget · Brave · Comprendre · aide et langue · développeur · soutien

30  /  Réglages  /  Widget   •   5/10
Une fenêtre pour une unique ligne crée un détour. Déclencher la demande Android depuis la ligne Widget des réglages. La maquette montre cet état avant appui.
À conserver — Épingler le widget · retour · fermer

32  /  Réglages  /  Aide et langue   •   6/10
Les drapeaux prennent peu de place mais ne nomment pas la langue. Utiliser les noms natifs et montrer la sélection. Aligner le nom du journal avec sa destination.
À conserver — Cinq langues · historique · visite guidée · retour · fermer

33  /  Réglages  /  Journal des prévisions   •   5/10
Les mêmes sources reviennent à chaque ligne. Les afficher une fois par groupe. Vérifier la mention « gardé 2 jours » alors que la liste visible va du 22 au 31 décembre.
À conserver — Spot actif · tous les spots · relevé · fermer

34  /  Réglages  /  Relevé horaire   •   3/10
Les sources se répètent sur plusieurs lignes et cassent l’alignement des heures. Les déplacer dans la légende et remettre chaque heure sur une ligne.
À conserver — Replier le relevé · filtre de spot · fermer

36  /  Apprendre  /  Comprendre   •   6/10
Les chapitres sont clairs. Donner une entrée plus lisible aux douze leçons et rendre le chapitre indisponible visuellement secondaire.
À conserver — Trois chapitres · météo à venir · fermer

37  /  Apprendre  /  La houle   •   7/10
Les cinq titres sont bien ordonnés. Retirer le cadre autour de chaque leçon et numéroter les entrées.
À conserver — Retour au guide · leçons · fermer

38  /  Apprendre  /  Houle et vague, pas la même chose   •   7/10
Le titre se coupe dans la fenêtre étroite. Garder une largeur de lecture stable et mettre la distinction en tête.
À conserver — Chapitre · fermer · précédente et suivante selon la position

39  /  Apprendre  /  La période, la vraie puissance   •   6/10
Quatre curseurs identiques se suivent. Regrouper chaque duo avec son résultat et garder Suivante visible.
À conserver — Chapitre · fermer · précédente et suivante selon la position · curseurs

41  /  Apprendre  /  Hauteur significative et séries   •   7/10
Le tiers supérieur est noyé dans le texte. Détacher la définition, puis isoler l’exemple des séries.
À conserver — Chapitre · fermer · précédente et suivante selon la position

42  /  Apprendre  /  Quand arrive la houle ?   •   7/10
Le résultat arrive après les réglages. Fixer la durée estimée au-dessus des deux curseurs.
À conserver — Chapitre · fermer · précédente et suivante selon la position · curseurs

43  /  Apprendre  /  Les vagues vont plus vite que la houle   •   7/10
La petite fenêtre change la position du retour. Conserver le même en-tête et isoler la précision sur le large.
À conserver — Chapitre · fermer · précédente et suivante selon la position

44  /  Apprendre  /  La vague et le spot   •   7/10
Les trois leçons se confondent avec le fond. Garder la même hauteur de ligne que dans le premier chapitre.
À conserver — Retour au guide · leçons · fermer

45  /  Apprendre  /  Quand la houle devient vague   •   7/10
La profondeur calculée est dans le pavé du curseur. La mettre au premier plan et préciser son caractère indicatif.
À conserver — Chapitre · fermer · précédente et suivante selon la position · curseurs

46  /  Apprendre  /  Bancs de sable et baïnes   •   6/10
Deux blocs sombres presque identiques se suivent. Donner la priorité au résumé et alléger le rappel du carnet.
À conserver — Chapitre · fermer · précédente et suivante selon la position

47  /  Apprendre  /  Lire l'énergie (les kJ)   •   6/10
Les trois niveaux se perdent au milieu du texte. Les présenter séparément.
À conserver — Chapitre · fermer · précédente et suivante selon la position

48  /  Apprendre  /  Les prévisions   •   7/10
Les titres longs sont serrés. Une liste pleine largeur donne une cible lisible par thème.
À conserver — Retour au guide · leçons · fermer

49  /  Apprendre  /  Pourquoi les prévisions se trompent   •   6/10
Les acronymes alourdissent le bas de page. Séparer la règle générale du cas SurfLog.
À conserver — Chapitre · fermer · précédente et suivante selon la position

50  /  Apprendre  /  Lire une carte   •   5/10
Les quatre étapes sont dans un seul paragraphe. Une ligne numérotée par étape rend le parcours visible.
À conserver — Chapitre · fermer · précédente et suivante selon la position

51  /  Apprendre  /  Lire les cartes de l'appli   •   4/10
Le guide décrit la vue avancée sans la nommer. Indiquer le mode et découper le contenu par carte.
À conserver — Chapitre · fermer · précédente et suivante selon la position

53  /  Apprendre  /  Vérifier avec la bouée   •   7/10
La mesure et la prévision sont citées au milieu du texte. Mettre les deux valeurs côte à côte.
À conserver — Chapitre · fermer · précédente et suivante selon la position

90  /  Webcams  /  Webcams de Montalivet   •   7/10
La vidéo est prioritaire et les distances sont utiles. Les trois pastilles répètent le style précédent. Reprendre le soulignement de la vue simple et afficher la source en second niveau.
À conserver — Retour · favori · spot · plein écran · caméras · voisines · annuaire

89  /  Webcams  /  Toutes les webcams   •   8/10
C’est la liste la plus proche de la référence. Rendre le pluriel régulier, différencier le spot actif et aligner le nombre de caméras.
À conserver — Recherche · choisir une ville · fermer

03  /  Webcams  /  Lecteur externe   •   5/10
À Capbreton les commandes roses du fournisseur se superposent aux commandes SurfLog. Placer les commandes maison hors du lecteur, en conservant la marque et les outils du fournisseur.
À conserver — Direct · compteur · caméra · recharger · agrandir · commandes fournisseur

28  /  Webcams  /  Cadrage webcam   •   6/10
Le cadre est précis mais les options empiètent sur la vidéo. Garder les poignées, placer les deux modes sous le lecteur et valider en bas.
À conserver — Direct · vagues seulement · poignées · OK

01  /  Vue simple  /  Prévisions simples   •   9/10
Référence. Le spot souligné, le rail latéral et la couleur du verdict fonctionnent ensemble. Aérer les deux lignes du verdict et conserver les graphiques.
À conserver — Recherche · spots · webcam · rail · motivation · modèles · vue · mode · heure · jour

85  /  Vue simple  /  Vue Dune   •   8/10
La scène est lisible. Les deux commandes voisines Vue Dune et 2D se confondent. Réunir le changement de point de vue et la bascule dans la même ligne avec deux cibles.
À conserver — Recherche · spots · webcam · rail · motivation · modèles · vue · mode · heure · jour

86  /  Vue simple  /  Vue Bord   •   8/10
Le cadrage change mais les chiffres restent en place. Stabiliser la largeur du sélecteur pour que les commandes ne se décalent pas.
À conserver — Recherche · spots · webcam · rail · motivation · modèles · vue · mode · heure · jour

87  /  Vue simple  /  Vue large   •   8/10
Les chiffres se détachent de la pluie. Aligner le titre du spot sur la navigation et conserver le ciel intact.
À conserver — Recherche · spots · webcam · rail · motivation · modèles · vue · mode · heure · jour

83  /  Vue simple  /  Rendu 2D   •   8/10
Le bouton 3D annonce la destination. Préciser le mode actif à gauche et le mode de destination à droite.
À conserver — Recherche · spots · webcam · rail · motivation · modèles · vue · mode · heure · jour

73  /  Vue simple  /  Thème clair   •   5/10
La coque claire et les blocs nuit paraissent assemblés. Harmoniser le fond et le verdict en bleu brume, garder les graphiques contrastés et conserver les images.
À conserver — Recherche · spots · webcam · rail · motivation · modèles · vue · mode · heure · jour

56  /  Vue avancée  /  Prévisions avancées   •   5/10
La barre basse, les onglets et le gros + rompent avec la vue simple. L’heure de consultation et l’heure actuelle se concurrencent. Conserver les cartes riches avec le même en-tête et deux repères temporels explicites.
À conserver — Spots · thème · motivation · modèles · réglages de carte · jour · semaine · navigation du bas

61  /  Vue avancée  /  Cartes détaillées   •   6/10
Les histogrammes restent utiles. Des cadres successifs et de minuscules unités affaiblissent la lecture. Mettre la mesure dans le titre et grouper les unités avec le vent.
À conserver — Heure · cartes · unité vent · options · navigation

59  /  Vue avancée  /  Réglages du jour   •   6/10
La prévisualisation est utile. Reprendre les onglets soulignés et mettre la valeur de chaque curseur sur la même ligne que son libellé.
À conserver — Fermer · indicateurs et créneaux selon la vue · curseurs · réinitialiser

60  /  Vue avancée  /  Réglages de la semaine   •   6/10
La prévisualisation est utile. Reprendre les onglets soulignés et mettre la valeur de chaque curseur sur la même ligne que son libellé.
À conserver — Fermer · indicateurs et créneaux selon la vue · curseurs · réinitialiser

69  /  Vue avancée  /  Retour des modèles   •   3/10
Le comparateur apparaît sur Réglages en revenant au mode simple. Reproduire le parcours avant correction. Afficher une seule couche, avec un retour vers le spot et le créneau consulté.
À conserver — Modèles en avancé · réglages · retour simple · fermer

57  /  Vue avancée  /  Satellite · Copernicus   •   5/10
La carte est le bon élément principal. Les séries de pastilles repoussent la vitesse contre la barre Android. Replier les paramètres en deux lignes.
À conserver — Spot · poser un pic · source · zoom · nord/sud · lieux · dates · lecture et vitesse selon le mode

58  /  Vue avancée  /  Satellite · IGN   •   6/10
La carte est le bon élément principal. Les millésimes sortent à droite. Garder l’année active et ouvrir les autres sur demande.
À conserver — Spot · poser un pic · source · zoom · nord/sud · lieux · dates · lecture et vitesse selon le mode
