# SnowRide

Application console en Java 17 qui modélise un domaine skiable sous forme de graphe orienté
(points = sommets, pistes et remontées = arcs) et aide :
- les **usagers** à trouver un itinéraire ou un parcours de glisse adapté à leurs critères ;
- les **gestionnaires** à piloter le domaine (ouvertures, fermetures, services, capacités).

Projet de théorie des graphes et Java, ECE ING2 (2026-2027).
Équipe : Elio Habsieger, Lucas Poulet, Timothée Menetrat, Mathurin Quiret.

## Prérequis

- JDK 17
- JUnit 5 (Jupiter) pour les tests (déjà déclaré comme bibliothèque dans le projet IntelliJ)

## Structure du projet

```
SnowRide/
├── donnees/    fichiers lus au démarrage
│   ├── config.txt     mot de passe du gestionnaire
│   ├── domaine_exemple.txt   domaine du sujet
│   ├── domaine_grand.txt     domaine plus grand
│   └── domaine_erreurs.txt   fichier volontairement invalide (rejeté au chargement)
├── src/snowride/
│   ├── modele/ classes du graphe (points, pistes, remontées, domaine, préférences…)
│   ├── donnees/       lecture des fichiers (ChargeurDomaine, Configuration, FormatFichierException)
│   ├── algorithmes/   Dijkstra, Parcours (BFS, Tarjan), RechercheBoucle,
│   │           AnalyseCapacite (Edmonds-Karp), ServicePlusProche (extension)
│   └── application/   Main, Controleur, VueConsole, Session
└── test/snowride/            tests JUnit 5 (modele, donnees, algorithmes)
```

## Compiler et lancer

Le programme se lance **depuis la racine du projet** (le dossier qui contient `donnees/`).

**IntelliJ** : ouvrir le dossier `SnowRide`, puis exécuter `snowride.application.Main`.

**Ligne de commande** (PowerShell, depuis la racine) :

```
javac -encoding UTF-8 -d out/production/SnowRide (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out/production/SnowRide snowride.application.Main
```

Au démarrage, tous les fichiers `donnees/domaine_*.txt` sont chargés par ordre alphabétique.
Un fichier invalide est signalé par un message explicite (numéro de ligne et cause), puis ignoré :
le programme continue avec les autres domaines.

## Utilisation

**Menu principal** : ouvrir une session usager, ouvrir une session gestionnaire,
changer de session, charger un autre fichier de domaine.

**Session usager**
1. Pistes et remontées disponibles
2. Rechercher un itinéraire (plus court chemin, Dijkstra)
3. Rechercher un parcours de glisse (avec ou sans retour au départ)
4. Définir mes critères (niveaux exclus, types de remontée exclus, durée, longueur, nombre de descentes, critère d'optimisation)
5. Service le plus proche : restaurant, poste de secours… (extension)

**Session gestionnaire** (mot de passe défini dans `donnees/config.txt`)
1. Informations du domaine
2. Ouvrir / fermer une piste ou une remontée
3. Simuler une fermeture (confirmer / annuler)
4. Mettre à jour un service
5. Analyse des capacités (flot maximal, goulots, taux de charge)
6. Modifier une capacité / doubler une remontée
7. Points trop éloignés d'un service (extension)

## Tests

70 tests JUnit 5 dans `test/` : tests du plan (U, D, A, M), compléments et tests de l'extension (E1 à E7).
Les tests d'interface, de fonctionnalités et de limites (I, F, L) sont manuels et documentés dans le rapport.

**IntelliJ** : clic droit sur le dossier `test` → *Run 'All Tests'*.

> ⚠️ Les actions du gestionnaire réécrivent les fichiers de `donnees/`.
> Avant de lancer les tests ou de faire un commit, restaurer ce dossier :
> clic droit sur `donnees/` → *Git → Rollback*, ou `git checkout -- donnees/`.

## Extension : service le plus proche

- **Usager** : depuis un point, trouve le service ouvert le plus rapide à atteindre
  et affiche le trajet détaillé, en respectant ses critères.
- **Gestionnaire** : liste les points situés à plus de N minutes d'un type de service,
  pour repérer les zones mal desservies.

## Documentation

La Javadoc couvre toutes les classes. Pour la générer : IntelliJ → *Tools → Generate JavaDoc*,
dossier de sortie `doc/`, puis ouvrir `doc/index.html`.
