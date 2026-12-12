package snowride.algorithmes;

import snowride.modele.DomaineSkiable;
import snowride.modele.Liaison;
import snowride.modele.Point;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Parcours du graphe : accessibilité par BFS (section 7.2)
 * et zones (composantes fortement connexes) par l'algorithme de Tarjan (section 7.3).
 * Seules les liaisons ouvertes sont suivies.
 */
public final class Parcours {

    /**
     * Classe utilitaire : on ne crée pas d'objet Parcours.
     */
    private Parcours() {
    }

    /**
     * Calcule tous les points qu'on peut atteindre depuis un départ (parcours en largeur).
     * Complexité : O(n+m).
     *
     * @param domaine le domaine skiable
     * @param depart  le point de départ
     * @return les points atteignables, départ compris, dans l'ordre de découverte
     * @throws IllegalArgumentException si le domaine ou le départ est null
     */
    public static Set<Point> accessibles(DomaineSkiable domaine, Point depart) {
        if (domaine == null || depart == null) {
            throw new IllegalArgumentException("domaine et départ sont obligatoires");
        }
        Set<Point> vus = new LinkedHashSet<>();
        Deque<Point> file = new ArrayDeque<>();
        vus.add(depart);
        file.add(depart);

        while (!file.isEmpty()) {
            Point p = file.poll();
            for (Liaison l : domaine.getSortantes(p)) {
                if (!l.estOuverte()) {
                    continue;
                }
                Point q = l.getArrivee();
                if (!vus.contains(q)) {
                    vus.add(q);
                    file.add(q);
                }
            }
        }
        return vus;
    }

    /**
     * Découpe le domaine en zones : dans une zone, chaque point peut atteindre tous les autres.
     * Algorithme de Tarjan, version récursive. Complexité : O(n+m).
     *
     * @param domaine le domaine skiable
     * @return la liste des composantes fortement connexes
     * @throws IllegalArgumentException si le domaine est null
     */
    public static List<Set<Point>> composantesFortementConnexes(DomaineSkiable domaine) {
        if (domaine == null) {
            throw new IllegalArgumentException("domaine obligatoire");
        }
        Tarjan t = new Tarjan(domaine);
        for (Point p : domaine.getPoints()) {
            if (!t.indice.containsKey(p)) {
                t.visiter(p);
            }
        }
        return t.composantes;
    }

    /**
     * Données de travail de l'algorithme de Tarjan.
     * On les regroupe dans un objet pour ne pas les passer à chaque appel récursif.
     */
    private static class Tarjan {

        /**
         * Domaine parcouru.
         */
        private final DomaineSkiable domaine;

        /**
         * Prochain numéro de visite.
         */
        private int compteur;

        /**
         * Numéro de visite de chaque point.
         */
        private final Map<Point, Integer> indice = new HashMap<>();

        /**
         * Plus petit numéro atteignable depuis le point (lowlink).
         */
        private final Map<Point, Integer> lowlink = new HashMap<>();

        /**
         * Pile des points en cours de traitement.
         */
        private final Deque<Point> pile = new ArrayDeque<>();

        /**
         * Points présents dans la pile (pour un test rapide).
         */
        private final Set<Point> surPile = new HashSet<>();

        /**
         * Composantes trouvées.
         */
        private final List<Set<Point>> composantes = new ArrayList<>();

        /**
         * Prépare l'algorithme.
         *
         * @param domaine le domaine à découper
         */
        Tarjan(DomaineSkiable domaine) {
            this.domaine = domaine;
            this.compteur = 0;
        }

        /**
         * Visite un point et ses successeurs (DFS), puis ferme une composante si v en est la racine.
         *
         * @param v le point à visiter
         */
        void visiter(Point v) {
            indice.put(v, compteur);
            lowlink.put(v, compteur);
            compteur++;
            pile.push(v);
            surPile.add(v);

            for (Liaison l : domaine.getSortantes(v)) {
                if (!l.estOuverte()) {
                    continue;
                }
                Point w = l.getArrivee();
                if (!indice.containsKey(w)) {
                    // w pas encore visité
                    visiter(w);
                    lowlink.put(v, Math.min(lowlink.get(v), lowlink.get(w)));
                } else if (surPile.contains(w)) {
                    // w est dans la composante en cours
                    lowlink.put(v, Math.min(lowlink.get(v), indice.get(w)));
                }
            }

            // v est la racine d'une composante : on dépile jusqu'à lui
            if (lowlink.get(v).equals(indice.get(v))) {
                Set<Point> composante = new LinkedHashSet<>();
                Point w;
                do {
                    w = pile.pop();
                    surPile.remove(w);
                    composante.add(w);
                } while (!w.equals(v));
                composantes.add(composante);
            }
        }
    }
}
