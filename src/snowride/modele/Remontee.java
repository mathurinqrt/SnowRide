package snowride.modele;

/**
 * Remontée mécanique : liaison qui monte d'un point vers un point plus haut.
 * Elle a une capacité (en skieurs par heure), utilisée par l'analyse des capacités.
 */
public class Remontee extends Liaison {

    /**
     * Type de remontée (téléski, télésiège...).
     */
    private TypeRemontee type;

    /**
     * Capacité en skieurs par heure.
     */
    private int capacite;

    /**
     * Crée une remontée.
     *
     * @param id       identifiant unique (ex. "R1")
     * @param nom      nom de la remontée
     * @param depart   point de départ (le plus bas)
     * @param arrivee  point d'arrivée (le plus haut)
     * @param type     type de remontée
     * @param duree    durée en minutes
     * @param longueur longueur en mètres
     * @param capacite capacité en skieurs par heure
     * @param etat     état initial
     */
    public Remontee(String id, String nom, Point depart, Point arrivee, TypeRemontee type,
                    double duree, double longueur, int capacite, Etat etat) {
        super(id, nom, depart, arrivee, duree, longueur, etat);
        this.type = type;
        this.capacite = capacite;
    }

    /**
     * @return la capacité en skieurs par heure
     */
    public int getCapacite() {
        return capacite;
    }

    /**
     * Modifie la capacité (simulation du gestionnaire).
     *
     * @param c la nouvelle capacité en skieurs par heure
     */
    public void setCapacite(int c) {
        this.capacite = c;
    }

    /**
     * @return le type de remontée
     */
    public TypeRemontee getType() {
        return type;
    }

    /**
     * @return une description courte avec le type et la capacité
     */
    @Override
    public String toString() {
        return super.toString() + " [" + type + ", " + capacite + " skieurs/h]";
    }
}
