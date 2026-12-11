package snowride.modele;

import java.util.List;

/**
 * Parcours de glisse : balade depuis un point, avec ou sans retour au départ.
 * Il est calculé par un DFS limité (backtracking).
 */
public class ParcoursGlisse extends Chemin {

    /**
     * Vrai si le parcours est une boucle (il revient à son point de départ).
     */
    private boolean retourAuDepart;

    /**
     * Crée un parcours de glisse.
     *
     * @param liaisons       les liaisons dans l'ordre de passage
     * @param retourAuDepart vrai si le parcours revient au départ
     */
    public ParcoursGlisse(List<Liaison> liaisons, boolean retourAuDepart) {
        super(liaisons);
        this.retourAuDepart = retourAuDepart;
    }

    /**
     * @return vrai si le parcours revient au départ
     */
    public boolean isRetourAuDepart() {
        return retourAuDepart;
    }
}
