package snowride.modele;

/**
 * Piste de ski : liaison qui descend d'un point vers un point plus bas.
 * La vérification « la piste descend » est faite au chargement du fichier.
 */
public class Piste extends Liaison {

    /**
     * Niveau de difficulté de la piste.
     */
    private Niveau niveau;

    /**
     * Crée une piste.
     *
     * @param id       identifiant unique (ex. "PI1")
     * @param nom      nom de la piste
     * @param depart   point de départ (le plus haut)
     * @param arrivee  point d'arrivée (le plus bas)
     * @param niveau   niveau de difficulté
     * @param duree    durée en minutes
     * @param longueur longueur en mètres
     * @param etat     état initial
     */
    public Piste(String id, String nom, Point depart, Point arrivee, Niveau niveau,
                 double duree, double longueur, Etat etat) {
        super(id, nom, depart, arrivee, duree, longueur, etat);
        this.niveau = niveau;
    }

    /**
     * @return le niveau de difficulté
     */
    public Niveau getNiveau() {
        return niveau;
    }

    /**
     * @return une description courte avec le niveau
     */
    @Override
    public String toString() {
        return super.toString() + " [piste " + niveau + "]";
    }
}
