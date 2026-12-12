package snowride.algorithmes;

import snowride.modele.DomaineSkiable;
import snowride.modele.Itineraire;
import snowride.modele.Liaison;
import snowride.modele.Point;
import snowride.modele.Preference;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Recherche d'itinéraire par l'algorithme de Dijkstra (section 7.1 du dossier).
 * Le poids d'une liaison dépend du critère choisi (durée, longueur ou nombre de descentes).
 * Complexité : O((n+m) log n) avec une file de priorité.
 */
public final class Dijkstra {

    /**
     * Classe utilitaire : on ne crée pas d'objet Dijkstra.
     */
    private Dijkstra() {
    }

    /**
     * Entrée de la file de priorité : un point et la distance avec laquelle il a été ajouté.
     * Le numéro d'ordre départage les égalités (premier ajouté, premier sorti),
     * pour que le résultat soit toujours le même.
     */
    private static class Entree implements Comparable<Entree> {

        /**
         * Distance depuis le départ au moment de l'ajout.
         */
        private final double distance;

        /**
         * Point concerné.
         */
        private final Point point;

        /**
         * Numéro d'ajout dans la file.
         */
        private final long ordre;

        /**
         * Crée une entrée.
         *
         * @param distance distance depuis le départ
         * @param point    point concerné
         * @param ordre    numéro d'ajout dans la file
         */
        Entree(double distance, Point point, long ordre) {
            this.distance = distance;
            this.point = point;
            this.ordre = ordre;
        }

        /**
         * Compare d'abord les distances, puis l'ordre d'ajout.
         *
         * @param autre l'autre entrée
         * @return un nombre négatif, nul ou positif
         */
        @Override
        public int compareTo(Entree autre) {
            int c = Double.compare(distance, autre.distance);
            if (c != 0) {
                return c;
            }
            return Long.compare(ordre, autre.ordre);
        }
    }

    /**
     * Calcule le meilleur itinéraire entre deux points selon les préférences de l'usager.
     * Seules les liaisons ouvertes et acceptées par la préférence sont utilisées.
     * Les limites (durée, longueur, descentes) sont vérifiées sur le chemin trouvé.
     *
     * @param domaine le domaine skiable
     * @param depart  le point de départ
     * @param arrivee le point d'arrivée
     * @param pref    les préférences (null = aucune préférence, critère durée)
     * @return l'itinéraire trouvé (vide si départ = arrivée), ou null s'il n'existe pas
     * ou s'il dépasse les limites de la préférence
     * @throws IllegalArgumentException si le domaine, le départ ou l'arrivée est null
     */
    public static Itineraire plusCourtChemin(DomaineSkiable domaine, Point depart, Point arrivee,
                                             Preference pref) {
        if (domaine == null || depart == null || arrivee == null) {
            throw new IllegalArgumentException("domaine, départ et arrivée sont obligatoires");
        }
        if (pref == null) {
            pref = new Preference();
        }
        if (depart.equals(arrivee)) {
            return new Itineraire(new ArrayList<Liaison>());
        }

        // dist : meilleure distance connue ; predecesseur : liaison par laquelle on arrive
        Map<Point, Double> dist = new HashMap<>();
        Map<Point, Liaison> predecesseur = new HashMap<>();
        PriorityQueue<Entree> file = new PriorityQueue<>();
        long compteur = 0;

        dist.put(depart, 0.0);
        file.add(new Entree(0.0, depart, compteur));
        compteur++;

        boolean arriveeAtteinte = false;
        while (!file.isEmpty()) {
            Entree e = file.poll();
            Point p = e.point;

            // entrée périmée : on a trouvé mieux depuis (suppression paresseuse)
            if (e.distance > dist.get(p)) {
                continue;
            }
            // on s'arrête dès que l'arrivée sort de la file
            if (p.equals(arrivee)) {
                arriveeAtteinte = true;
                break;
            }

            // les sortantes sont dans l'ordre du fichier
            for (Liaison l : domaine.getSortantes(p)) {
                if (!l.estOuverte() || !pref.accepte(l)) {
                    continue;
                }
                Point q = l.getArrivee();
                double nouvelle = e.distance + l.getPoids(pref.getCritere());
                Double ancienne = dist.get(q);
                if (ancienne == null || nouvelle < ancienne) {
                    dist.put(q, nouvelle);
                    predecesseur.put(q, l);
                    file.add(new Entree(nouvelle, q, compteur));
                    compteur++;
                }
            }
        }

        if (!arriveeAtteinte) {
            return null;
        }

        // reconstruction en remontant les prédécesseurs depuis l'arrivée
        List<Liaison> liaisons = new ArrayList<>();
        Point courant = arrivee;
        while (!courant.equals(depart)) {
            Liaison l = predecesseur.get(courant);
            liaisons.add(l);
            courant = l.getDepart();
        }
        Collections.reverse(liaisons);

        Itineraire itineraire = new Itineraire(liaisons);
        if (!respecteLimites(itineraire, pref)) {
            return null;
        }
        return itineraire;
    }

    /**
     * Vérifie les limites de la préférence (0 = pas de limite).
     *
     * @param it   l'itinéraire à vérifier
     * @param pref la préférence
     * @return true si l'itinéraire respecte la durée, la longueur et le nombre de descentes max
     */
    private static boolean respecteLimites(Itineraire it, Preference pref) {
        if (pref.getDureeMax() > 0 && it.getDureeTotale() > pref.getDureeMax()) {
            return false;
        }
        if (pref.getLongueurMax() > 0 && it.getLongueurTotale() > pref.getLongueurMax()) {
            return false;
        }
        if (pref.getNbDescentesMax() > 0 && it.getNombreDescentes() > pref.getNbDescentesMax()) {
            return false;
        }
        return true;
    }
}
