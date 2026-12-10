package snowride.modele;

//Borne interactive placée sur un point du domaine. Son point sert de départ par défaut pour l'usager qui l'utilise.
public class Borne {

    //Identifiant unique de la borne
    private String id;

    //Point où la borne est installée.
    private Point emplacement;

    //Crée une borne
    public Borne(String id, Point emplacement) {
        this.id = id;
        this.emplacement = emplacement;
    }

    //return l'identifiant de la borne
    public String getId() {
        return id;
    }

    //return le point où la borne est installée
    public Point getEmplacement() {
        return emplacement;
    }

    //return une description courte
    @Override
    public String toString() {
        return id + " sur " + emplacement;
    }
}
