package snowride.modele;

import java.util.List;

/**
 * Itinéraire : trajet d'un point de départ vers un point d'arrivée différent.
 * Il est calculé par Dijkstra.
 */
public class Itineraire extends Chemin {

    /**
     * Crée un itinéraire.
     *
     * @param liaisons les liaisons dans l'ordre de passage
     */
    public Itineraire(List<Liaison> liaisons) {
        super(liaisons);
    }
}
