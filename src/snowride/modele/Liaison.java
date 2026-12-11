package snowride.modele;

/**
 * Liaison entre deux points : c'est un arc orienté du graphe.
 * Classe abstraite : une liaison est soit une {@link Piste} (qui descend),
 * soit une {@link Remontee} (qui monte).
 */
public abstract class Liaison {

    /**
     * Identifiant unique (ex. "PI1", "R2").
     */
    private String id;

    /**
     * Nom de la liaison.
     */
    private String nom;

    /**
     * Point de départ de l'arc.
     */
    private Point depart;

    /**
     * Point d'arrivée de l'arc.
     */
    private Point arrivee;

    /**
     * Durée moyenne en minutes.
     */
    private double duree;

    /**
     * Longueur en mètres.
     */
    private double longueur;

    /**
     * État actuel (ouverte ou fermée).
     */
    private Etat etat;

    /**
     * Constructeur commun aux pistes et aux remontées.
     *
     * @param id       identifiant unique
     * @param nom      nom de la liaison
     * @param depart   point de départ
     * @param arrivee  point d'arrivée
     * @param duree    durée en minutes
     * @param longueur longueur en mètres
     * @param etat     état initial
     */
    protected Liaison(String id, String nom, Point depart, Point arrivee,
                      double duree, double longueur, Etat etat) {
        this.id = id;
        this.nom = nom;
        this.depart = depart;
        this.arrivee = arrivee;
        this.duree = duree;
        this.longueur = longueur;
        this.etat = etat;
    }

    /**
     * @return vrai si la liaison est ouverte
     */
    public boolean estOuverte() {
        return etat == Etat.OUVERTE;
    }

    /**
     * Donne le poids de l'arc selon le critère choisi.
     * <ul>
     *   <li>DUREE : la durée en minutes ;</li>
     *   <li>LONGUEUR : la longueur en mètres ;</li>
     *   <li>NOMBRE_DESCENTES : 1 pour une piste, 0 pour une remontée.</li>
     * </ul>
     *
     * @param c le critère d'optimisation
     * @return le poids de la liaison pour ce critère
     */
    public double getPoids(CritereOptimisation c) {
        if (c == CritereOptimisation.LONGUEUR) {
            return longueur;
        }
        if (c == CritereOptimisation.NOMBRE_DESCENTES) {
            // une piste compte pour une descente, une remontée pour zéro
            if (this instanceof Piste) {
                return 1;
            }
            return 0;
        }
        // critère par défaut : la durée
        return duree;
    }

    /**
     * Change l'état de la liaison.
     *
     * @param e le nouvel état
     */
    public void setEtat(Etat e) {
        this.etat = e;
    }

    /**
     * @return l'identifiant de la liaison
     */
    public String getId() {
        return id;
    }

    /**
     * @return le nom de la liaison
     */
    public String getNom() {
        return nom;
    }

    /**
     * @return le point de départ
     */
    public Point getDepart() {
        return depart;
    }

    /**
     * @return le point d'arrivée
     */
    public Point getArrivee() {
        return arrivee;
    }

    /**
     * @return la durée en minutes
     */
    public double getDuree() {
        return duree;
    }

    /**
     * @return la longueur en mètres
     */
    public double getLongueur() {
        return longueur;
    }

    /**
     * @return l'état actuel
     */
    public Etat getEtat() {
        return etat;
    }

    /**
     * @return une description courte, par exemple "R6 Teleski des Bois (Bas de station -> Bois Joli)"
     */
    @Override
    public String toString() {
        return id + " " + nom + " (" + depart.getNom() + " -> " + arrivee.getNom() + ")";
    }
}
