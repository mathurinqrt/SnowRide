package snowride.modele;

import java.util.List;

// Itinéraire = trajet d'un point de départ vers un point d'arrivée différent
// Calculé par Dijkstra

public class Itineraire extends Chemin {

    //Crée un itinéraire
    public Itineraire(List<Liaison> liaisons) {
        super(liaisons);
    }
}
