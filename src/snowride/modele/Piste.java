package snowride.modele;

// Piste de ski : liaison qui descend d'un point vers un point plus bas

public class Piste extends Liaison {

    //Niveau de difficulté de la piste
    private Niveau niveau;

    //Crée une piste
    public Piste(String id, String nom, Point depart, Point arrivee, Niveau niveau,
                 double duree, double longueur, Etat etat) {
        super(id, nom, depart, arrivee, duree, longueur, etat);
        this.niveau = niveau;
    }

    //return le niveau de difficulté
    public Niveau getNiveau() {
        return niveau;
    }

    //return une description courte
    @Override
    public String toString() {
        return super.toString() + " [piste " + niveau + "]";
    }
}
