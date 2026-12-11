package snowride.modele;

import java.util.HashSet;
import java.util.Set;

/**
 * Critères de recherche d'un usager.
 * <ul>
 *   <li>niveaux de piste et types de remontée exclus : la liaison est refusée ;</li>
 *   <li>durée, longueur et nombre de descentes max : vérifiés sur le chemin trouvé
 *       (0 ou une valeur négative veut dire « pas de limite ») ;</li>
 *   <li>critère d'optimisation : DUREE par défaut.</li>
 * </ul>
 */
public class Preference {

    /**
     * Niveaux de piste que l'usager refuse.
     */
    private Set<Niveau> niveauxExclus;

    /**
     * Types de remontée que l'usager refuse.
     */
    private Set<TypeRemontee> typesExclus;

    /**
     * Durée maximale en minutes (0 = pas de limite).
     */
    private double dureeMax;

    /**
     * Longueur maximale en mètres (0 = pas de limite).
     */
    private double longueurMax;

    /**
     * Nombre maximal de descentes (0 = pas de limite).
     */
    private int nbDescentesMax;

    /**
     * Critère à minimiser.
     */
    private CritereOptimisation critere;

    /**
     * Crée une préférence vide : rien n'est exclu, aucune limite, critère DUREE.
     */
    public Preference() {
        this.niveauxExclus = new HashSet<>();
        this.typesExclus = new HashSet<>();
        this.dureeMax = 0;
        this.longueurMax = 0;
        this.nbDescentesMax = 0;
        this.critere = CritereOptimisation.DUREE;
    }

    /**
     * Indique si une liaison est autorisée par l'usager.
     * L'état (ouvert ou fermé) n'est pas regardé ici : les algorithmes le testent à part.
     *
     * @param l la liaison à tester
     * @return false si c'est une piste d'un niveau exclu ou une remontée d'un type exclu
     */
    public boolean accepte(Liaison l) {
        if (l instanceof Piste) {
            Piste p = (Piste) l;
            if (niveauxExclus.contains(p.getNiveau())) {
                return false;
            }
        }
        if (l instanceof Remontee) {
            Remontee r = (Remontee) l;
            if (typesExclus.contains(r.getType())) {
                return false;
            }
        }
        return true;
    }

    /**
     * @return les niveaux exclus (l'ensemble peut être modifié directement)
     */
    public Set<Niveau> getNiveauxExclus() {
        return niveauxExclus;
    }

    /**
     * @return les types de remontée exclus (l'ensemble peut être modifié directement)
     */
    public Set<TypeRemontee> getTypesExclus() {
        return typesExclus;
    }

    /**
     * @return la durée maximale en minutes (0 = pas de limite)
     */
    public double getDureeMax() {
        return dureeMax;
    }

    /**
     * @param dureeMax la durée maximale en minutes (0 = pas de limite)
     */
    public void setDureeMax(double dureeMax) {
        this.dureeMax = dureeMax;
    }

    /**
     * @return la longueur maximale en mètres (0 = pas de limite)
     */
    public double getLongueurMax() {
        return longueurMax;
    }

    /**
     * @param longueurMax la longueur maximale en mètres (0 = pas de limite)
     */
    public void setLongueurMax(double longueurMax) {
        this.longueurMax = longueurMax;
    }

    /**
     * @return le nombre maximal de descentes (0 = pas de limite)
     */
    public int getNbDescentesMax() {
        return nbDescentesMax;
    }

    /**
     * @param nbDescentesMax le nombre maximal de descentes (0 = pas de limite)
     */
    public void setNbDescentesMax(int nbDescentesMax) {
        this.nbDescentesMax = nbDescentesMax;
    }

    /**
     * @return le critère d'optimisation
     */
    public CritereOptimisation getCritere() {
        return critere;
    }

    /**
     * @param critere le critère d'optimisation
     */
    public void setCritere(CritereOptimisation critere) {
        this.critere = critere;
    }

    /**
     * @return un résumé lisible des critères
     */
    @Override
    public String toString() {
        return "niveaux exclus : " + niveauxExclus
                + ", remontées exclues : " + typesExclus
                + ", durée max : " + dureeMax
                + ", longueur max : " + longueurMax
                + ", descentes max : " + nbDescentesMax
                + ", critère : " + critere;
    }
}
