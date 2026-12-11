package snowride.modele;

/**
 * État d'une liaison (piste ou remontée) : ouverte ou fermée.
 * Une liaison fermée reste dans le graphe, mais les algorithmes l'ignorent.
 */
public enum Etat {
    /**
     * La liaison peut être empruntée.
     */
    OUVERTE,
    /**
     * La liaison est fermée : les algorithmes ne l'utilisent pas.
     */
    FERMEE
}
