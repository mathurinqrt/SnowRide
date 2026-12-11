package snowride.modele;

/**
 * Critère que l'on cherche à minimiser lors d'une recherche de chemin.
 */
public enum CritereOptimisation {
    /**
     * Durée totale en minutes (critère par défaut).
     */
    DUREE,
    /**
     * Longueur totale en mètres.
     */
    LONGUEUR,
    /**
     * Nombre de pistes empruntées.
     */
    NOMBRE_DESCENTES
}
