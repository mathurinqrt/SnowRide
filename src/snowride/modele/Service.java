package snowride.modele;

/**
 * Service rattaché à un point du domaine (restaurant, salle hors-sac,
 * sanitaires, poste de secours). Un service peut être ouvert ou fermé.
 * Ce n'est pas un sommet du graphe.
 */
public class Service {

    /**
     * Identifiant unique du service (ex. "S2").
     */
    private String id;

    /**
     * Nom du service.
     */
    private String nom;

    /**
     * Type du service.
     */
    private TypeService type;

    /**
     * Vrai si le service est ouvert.
     */
    private boolean ouvert;

    /**
     * Crée un service ouvert.
     *
     * @param id   identifiant unique
     * @param nom  nom du service
     * @param type type du service
     */
    public Service(String id, String nom, TypeService type) {
        this(id, nom, type, true);
    }

    /**
     * Crée un service avec un état donné.
     *
     * @param id     identifiant unique
     * @param nom    nom du service
     * @param type   type du service
     * @param ouvert vrai si le service est ouvert
     */
    public Service(String id, String nom, TypeService type, boolean ouvert) {
        this.id = id;
        this.nom = nom;
        this.type = type;
        this.ouvert = ouvert;
    }

    /**
     * @return vrai si le service est ouvert
     */
    public boolean estOuvert() {
        return ouvert;
    }

    /**
     * Ouvre ou ferme le service.
     *
     * @param b vrai pour ouvrir, faux pour fermer
     */
    public void setOuvert(boolean b) {
        this.ouvert = b;
    }

    /**
     * @return l'identifiant du service
     */
    public String getId() {
        return id;
    }

    /**
     * @return le nom du service
     */
    public String getNom() {
        return nom;
    }

    /**
     * @return le type du service
     */
    public TypeService getType() {
        return type;
    }

    /**
     * @return une description courte, par exemple "S2 Restaurant du Lac (RESTAURANT, ouvert)"
     */
    @Override
    public String toString() {
        String etat;
        if (ouvert) {
            etat = "ouvert";
        } else {
            etat = "fermé";
        }
        return id + " " + nom + " (" + type + ", " + etat + ")";
    }
}
