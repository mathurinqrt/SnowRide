package snowride.modele;

/**
 * Type d'un point du domaine (sommet du graphe).
 */
public enum TypePoint {
    /**
     * Sommet d'une montagne.
     */
    SOMMET,
    /**
     * Col entre deux sommets.
     */
    COL,
    /**
     * Gare de départ ou d'arrivée de remontées.
     */
    GARE_REMONTEE,
    /**
     * Bas de la station.
     */
    BAS_DE_STATION
}
