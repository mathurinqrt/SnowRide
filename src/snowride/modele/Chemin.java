package snowride.modele;

import java.util.ArrayList;
import java.util.List;

/**
 * Suite ordonnée de liaisons parcourues l'une après l'autre.
 * Classe abstraite : un chemin est soit un {@link Itineraire} (de A vers B),
 * soit un {@link ParcoursGlisse} (balade avec ou sans retour au départ).
 */
public abstract class Chemin {

    /**
     * Liaisons du chemin, dans l'ordre de passage.
     */
    private List<Liaison> liaisons;

    /**
     * Crée un chemin à partir d'une liste de liaisons.
     * La liste est copiée : la modifier ensuite ne change pas le chemin.
     *
     * @param liaisons les liaisons dans l'ordre de passage
     */
    protected Chemin(List<Liaison> liaisons) {
        this.liaisons = new ArrayList<>(liaisons);
    }

    /**
     * @return la somme des durées des liaisons, en minutes
     */
    public double getDureeTotale() {
        double total = 0;
        for (Liaison l : liaisons) {
            total = total + l.getDuree();
        }
        return total;
    }

    /**
     * @return la somme des longueurs des liaisons, en mètres
     */
    public double getLongueurTotale() {
        double total = 0;
        for (Liaison l : liaisons) {
            total = total + l.getLongueur();
        }
        return total;
    }

    /**
     * @return le nombre de pistes du chemin
     */
    public int getNombreDescentes() {
        int nb = 0;
        for (Liaison l : liaisons) {
            if (l instanceof Piste) {
                nb++;
            }
        }
        return nb;
    }

    /**
     * @return les liaisons du chemin, dans l'ordre
     */
    public List<Liaison> getLiaisons() {
        return liaisons;
    }

    /**
     * @return la liste des identifiants et les totaux, par exemple "[R6, R4, PI5] 22.0 min, ..."
     */
    @Override
    public String toString() {
        List<String> ids = new ArrayList<>();
        for (Liaison l : liaisons) {
            ids.add(l.getId());
        }
        return ids + " " + getDureeTotale() + " min, " + getLongueurTotale() + " m, "
                + getNombreDescentes() + " descente(s)";
    }
}
