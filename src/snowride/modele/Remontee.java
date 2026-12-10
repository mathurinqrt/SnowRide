package snowride.modele;

// Remontée mécanique : liaison qui monte d'un point vers un point plus haut

public class Remontee extends Liaison {

    //Type de remontée
    private TypeRemontee type;

    //Capacité en skieurs par heure
    private int capacite;

    //Crée une remontée
    public Remontee(String id, String nom, Point depart, Point arrivee, TypeRemontee type,
                    double duree, double longueur, int capacite, Etat etat) {
        super(id, nom, depart, arrivee, duree, longueur, etat);
        this.type = type;
        this.capacite = capacite;
    }

    //return la capacité en skieurs par heure
    public int getCapacite() {
        return capacite;
    }

    //Modifie la capacité = simulation
    public void setCapacite(int c) {
        this.capacite = c;
    }

    //return le type de remontée
    public TypeRemontee getType() {
        return type;
    }

    //return une description courte
    @Override
    public String toString() {
        return super.toString() + " [" + type + ", " + capacite + " skieurs/h]";
    }
}
