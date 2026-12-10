package snowride.modele;

import java.util.List;

// Parcours de glisse = balade depuis un point, avec ou sans retour au départ
// Calculé par un DFS limité

public class ParcoursGlisse extends Chemin {

    //Vrai si le parcours est une boucle
    private boolean retourAuDepart;

    //Crée un parcours de glisse
    public ParcoursGlisse(List<Liaison> liaisons, boolean retourAuDepart) {
        super(liaisons);
        this.retourAuDepart = retourAuDepart;
    }

    //return vrai si le parcours revient au départ
    public boolean isRetourAuDepart() {
        return retourAuDepart;
    }
}
