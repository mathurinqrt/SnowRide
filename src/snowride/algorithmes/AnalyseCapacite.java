package snowride.algorithmes;

import snowride.modele.DomaineSkiable;
import snowride.modele.Itineraire;
import snowride.modele.Liaison;
import snowride.modele.Point;
import snowride.modele.Preference;
import snowride.modele.Remontee;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Analyse des capacités du domaine (section 7.6 du dossier) :
 * flot maximal (Edmonds-Karp), goulots d'étranglement (coupe minimale) et taux de charge.
 * Capacité d'une remontée = sa capacité en skieurs/h ; capacité d'une piste = infinie.
 */
public final class AnalyseCapacite {

    /**
     * Capacité « infinie » d'une piste (divisée par 2 pour éviter les dépassements d'entier).
     */
    public static final int INFINI = Integer.MAX_VALUE / 2;

    /**
     * Nombre de skieurs par heure répartis sur tous les trajets pour le taux de charge.
     */
    public static final double SKIEURS_PAR_HEURE = 3000;

    /**
     * Classe utilitaire : on ne crée pas d'objet AnalyseCapacite.
     */
    private AnalyseCapacite() {
    }

    /**
     * Calcule le flot maximal de skieurs par heure entre deux points (Edmonds-Karp).
     * Complexité : O(n·m²).
     *
     * @param domaine le domaine skiable
     * @param source  le point de départ des skieurs
     * @param puits   le point d'arrivée des skieurs
     * @return le flot maximal en skieurs/h (0 si source = puits), ou {@link #INFINI}
     * si le puits est atteignable uniquement par des pistes (flot illimité)
     * @throws IllegalArgumentException si un paramètre est null
     */
    public static int flotMax(DomaineSkiable domaine, Point source, Point puits) {
        verifier(domaine, source, puits);
        Reseau r = new Reseau(domaine);
        return r.calculerFlot(source, puits);
    }

    /**
     * Trouve les remontées qui limitent le flot : celles de la coupe minimale.
     * Après le flot max, on cherche les points encore atteignables depuis la source
     * dans le graphe résiduel ; une remontée qui va d'un point atteint vers un point
     * non atteint est un goulot.
     *
     * @param domaine le domaine skiable
     * @param source  le point de départ des skieurs
     * @param puits   le point d'arrivée des skieurs
     * @return les remontées goulots (liste vide si source = puits ou si le flot est illimité)
     * @throws IllegalArgumentException si un paramètre est null
     */
    public static List<Remontee> goulots(DomaineSkiable domaine, Point source, Point puits) {
        verifier(domaine, source, puits);
        List<Remontee> resultat = new ArrayList<>();
        if (source.equals(puits)) {
            return resultat;
        }
        Reseau r = new Reseau(domaine);
        if (r.calculerFlot(source, puits) >= INFINI) {
            // flot illimité : aucune remontée ne limite le débit
            return resultat;
        }
        Map<Point, Integer> atteints = r.parcoursResiduel(source);

        // on ne regarde que les arcs « aller » (indices pairs)
        for (int a = 0; a < r.nbArcs; a = a + 2) {
            Liaison l = r.liaison[a];
            if (l instanceof Remontee
                    && atteints.containsKey(r.origine[a])
                    && !atteints.containsKey(r.destination[a])) {
                resultat.add((Remontee) l);
            }
        }
        return resultat;
    }

    /**
     * Calcule le taux de charge de chaque remontée.
     * Hypothèse : 3000 skieurs/h répartis également sur les n(n-1) trajets entre deux points
     * distincts. Chaque trajet suit l'itinéraire Dijkstra le plus rapide, et ajoute sa part
     * de skieurs à chaque remontée empruntée. Taux = demande / capacité.
     *
     * @param domaine le domaine skiable
     * @return pour chaque remontée (ordre du fichier), son taux (0.48 = 48 %)
     * @throws IllegalArgumentException si le domaine est null
     */
    public static Map<Remontee, Double> tauxCharge(DomaineSkiable domaine) {
        if (domaine == null) {
            throw new IllegalArgumentException("domaine obligatoire");
        }
        List<Point> points = domaine.getPoints();
        int n = points.size();
        Map<Remontee, Double> demande = new LinkedHashMap<>();
        for (Remontee r : domaine.getRemontees()) {
            demande.put(r, 0.0);
        }

        Map<Remontee, Double> taux = new LinkedHashMap<>();
        if (n < 2) {
            for (Remontee r : demande.keySet()) {
                taux.put(r, 0.0);
            }
            return taux;
        }

        double parTrajet = SKIEURS_PAR_HEURE / (n * (n - 1));
        Preference sansPreference = new Preference();
        for (Point a : points) {
            for (Point b : points) {
                if (a.equals(b)) {
                    continue;
                }
                Itineraire it = Dijkstra.plusCourtChemin(domaine, a, b, sansPreference);
                if (it == null) {
                    // trajet impossible : il ne charge aucune remontée
                    continue;
                }
                for (Liaison l : it.getLiaisons()) {
                    if (l instanceof Remontee) {
                        Remontee r = (Remontee) l;
                        demande.put(r, demande.get(r) + parTrajet);
                    }
                }
            }
        }

        for (Remontee r : demande.keySet()) {
            if (r.getCapacite() > 0) {
                taux.put(r, demande.get(r) / r.getCapacite());
            } else {
                taux.put(r, 0.0);
            }
        }
        return taux;
    }

    /**
     * Vérifie que les paramètres ne sont pas null.
     *
     * @param domaine le domaine
     * @param source  la source
     * @param puits   le puits
     * @throws IllegalArgumentException si un paramètre est null
     */
    private static void verifier(DomaineSkiable domaine, Point source, Point puits) {
        if (domaine == null || source == null || puits == null) {
            throw new IllegalArgumentException("domaine, source et puits sont obligatoires");
        }
    }

    /**
     * Graphe résiduel indexé par liaison.
     * La liaison numéro i donne deux arcs : l'arc aller 2i (capacité de la liaison)
     * et l'arc retour 2i+1 (capacité 0 au départ). Les arcs parallèles restent distincts.
     */
    private static class Reseau {

        /**
         * Nombre d'arcs (2 par liaison ouverte).
         */
        private final int nbArcs;

        /**
         * Point de départ de chaque arc.
         */
        private final Point[] origine;

        /**
         * Point d'arrivée de chaque arc.
         */
        private final Point[] destination;

        /**
         * Capacité restante de chaque arc.
         */
        private final int[] residu;

        /**
         * Liaison d'origine de chaque arc.
         */
        private final Liaison[] liaison;

        /**
         * Arcs qui partent de chaque point.
         */
        private final Map<Point, List<Integer>> sortants = new HashMap<>();

        /**
         * Construit le graphe résiduel avec les liaisons ouvertes du domaine.
         *
         * @param domaine le domaine
         */
        Reseau(DomaineSkiable domaine) {
            List<Liaison> ouvertes = new ArrayList<>();
            for (Liaison l : domaine.getLiaisons()) {
                if (l.estOuverte()) {
                    ouvertes.add(l);
                }
            }
            nbArcs = 2 * ouvertes.size();
            origine = new Point[nbArcs];
            destination = new Point[nbArcs];
            residu = new int[nbArcs];
            liaison = new Liaison[nbArcs];
            for (Point p : domaine.getPoints()) {
                sortants.put(p, new ArrayList<Integer>());
            }

            for (int i = 0; i < ouvertes.size(); i++) {
                Liaison l = ouvertes.get(i);
                int aller = 2 * i;
                int retour = 2 * i + 1;

                origine[aller] = l.getDepart();
                destination[aller] = l.getArrivee();
                residu[aller] = capacite(l);
                liaison[aller] = l;

                origine[retour] = l.getArrivee();
                destination[retour] = l.getDepart();
                residu[retour] = 0;
                liaison[retour] = l;

                ajouterSortant(l.getDepart(), aller);
                ajouterSortant(l.getArrivee(), retour);
            }
        }

        /**
         * Ajoute un arc à la liste des arcs sortants d'un point.
         *
         * @param p   le point
         * @param arc le numéro de l'arc
         */
        private void ajouterSortant(Point p, int arc) {
            if (!sortants.containsKey(p)) {
                sortants.put(p, new ArrayList<Integer>());
            }
            sortants.get(p).add(arc);
        }

        /**
         * Capacité d'une liaison dans le réseau.
         *
         * @param l la liaison
         * @return la capacité de la remontée, ou INFINI pour une piste
         */
        private static int capacite(Liaison l) {
            if (l instanceof Remontee) {
                return ((Remontee) l).getCapacite();
            }
            return INFINI;
        }

        /**
         * Numéro de l'arc inverse (aller ↔ retour).
         *
         * @param arc le numéro d'un arc
         * @return le numéro de l'arc dans l'autre sens
         */
        private static int inverse(int arc) {
            if (arc % 2 == 0) {
                return arc + 1;
            }
            return arc - 1;
        }

        /**
         * BFS dans le graphe résiduel (on ne suit que les arcs de capacité restante > 0).
         *
         * @param source le point de départ
         * @return pour chaque point atteint, l'arc par lequel on y arrive (-1 pour la source)
         */
        Map<Point, Integer> parcoursResiduel(Point source) {
            Map<Point, Integer> arcArrivee = new HashMap<>();
            Deque<Point> file = new ArrayDeque<>();
            arcArrivee.put(source, -1);
            file.add(source);
            while (!file.isEmpty()) {
                Point p = file.poll();
                List<Integer> arcs = sortants.get(p);
                if (arcs == null) {
                    continue;
                }
                for (int a : arcs) {
                    Point q = destination[a];
                    if (residu[a] > 0 && !arcArrivee.containsKey(q)) {
                        arcArrivee.put(q, a);
                        file.add(q);
                    }
                }
            }
            return arcArrivee;
        }

        /**
         * Edmonds-Karp : tant qu'un BFS trouve un chemin augmentant, on y envoie le maximum.
         *
         * @param source le point de départ
         * @param puits  le point d'arrivée
         * @return le flot maximal, ou INFINI si un chemin n'utilise que des pistes
         */
        int calculerFlot(Point source, Point puits) {
            if (source.equals(puits)) {
                return 0;
            }
            int total = 0;
            while (true) {
                Map<Point, Integer> arcArrivee = parcoursResiduel(source);
                if (!arcArrivee.containsKey(puits)) {
                    break;
                }

                // plus petite capacité restante le long du chemin
                int envoi = Integer.MAX_VALUE;
                Point p = puits;
                while (!p.equals(source)) {
                    int a = arcArrivee.get(p);
                    envoi = Math.min(envoi, residu[a]);
                    p = origine[a];
                }

                // chemin uniquement par des pistes : aucune remontée ne limite le flot.
                // On s'arrête tout de suite, sinon la somme de plusieurs INFINI déborderait.
                if (envoi >= INFINI) {
                    return INFINI;
                }

                // mise à jour du graphe résiduel
                p = puits;
                while (!p.equals(source)) {
                    int a = arcArrivee.get(p);
                    residu[a] = residu[a] - envoi;
                    residu[inverse(a)] = residu[inverse(a)] + envoi;
                    p = origine[a];
                }
                total = total + envoi;
            }
            return total;
        }
    }
}
