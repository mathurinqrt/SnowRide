package snowride.modele;

import java.util.HashSet;
import java.util.Set;

//Critères de recherche d'un usager
public class Preference {

    //Niveaux de piste que l'usager refuse
    private Set<Niveau> niveauxExclus;

    //Types de remontée que l'usager refuse
    private Set<TypeRemontee> typesExclus;

    //Durée maximale en minutes
    private double dureeMax;

    //Longueur maximale en mètres
    private double longueurMax;

    //Nombre maximal de descentes
    private int nbDescentesMax;

    //Critère à minimiser
    private CritereOptimisation critere;

    //Crée une préférence vide : rien n'est exclu, aucune limite, critère DUREE
    public Preference() {
        this.niveauxExclus = new HashSet<>();
        this.typesExclus = new HashSet<>();
        this.dureeMax = 0;
        this.longueurMax = 0;
        this.nbDescentesMax = 0;
        this.critere = CritereOptimisation.DUREE;
    }

    //Indique si une liaison est autorisée par l'usager
    // ouvert ou fermé : les algorithmes le testent à part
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

    //return les niveaux exclus, modifiable
    public Set<Niveau> getNiveauxExclus() {
        return niveauxExclus;
    }

    //return les types de remontée exclus, modifiable
    public Set<TypeRemontee> getTypesExclus() {
        return typesExclus;
    }

    //return la durée maximale en minutes
    public double getDureeMax() {
        return dureeMax;
    }

    //set la durée maximale en minutes
    public void setDureeMax(double dureeMax) {
        this.dureeMax = dureeMax;
    }

    //return la longueur maximale en mètres
    public double getLongueurMax() {
        return longueurMax;
    }

    //set la longueur maximale en mètres
    public void setLongueurMax(double longueurMax) {
        this.longueurMax = longueurMax;
    }

    //return le nombre maximal de descentes
    public int getNbDescentesMax() {
        return nbDescentesMax;
    }

    //set le nombre maximal de descentes
    public void setNbDescentesMax(int nbDescentesMax) {
        this.nbDescentesMax = nbDescentesMax;
    }

    //return le critère d'optimisation
    public CritereOptimisation getCritere() {
        return critere;
    }

    //set le critère d'optimisation
    public void setCritere(CritereOptimisation critere) {
        this.critere = critere;
    }

    //return un résumé lisible des critères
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
