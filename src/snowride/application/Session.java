package snowride.application;

import snowride.donnees.Configuration;
import snowride.modele.Borne;
import snowride.modele.DomaineSkiable;
import snowride.modele.Point;
import snowride.modele.Preference;

/**
 * Une session ouverte dans l'application : un usager sur une borne, ou le gestionnaire.
 * Toutes les sessions d'un même domaine partagent le même objet DomaineSkiable :
 * une fermeture faite par le gestionnaire est vue tout de suite par les usagers.
 */
public class Session {

    /**
     * Domaine sur lequel travaille la session (partagé avec les autres sessions).
     */
    private final DomaineSkiable domaine;

    /**
     * Chemin du fichier du domaine, pour la sauvegarde.
     */
    private final String cheminFichier;

    /**
     * Borne choisie par l'usager (null pour une session gestionnaire).
     */
    private final Borne borne;

    /**
     * true une fois le mot de passe gestionnaire accepté.
     */
    private boolean modeGestionnaire;

    /**
     * Configuration qui contient le mot de passe (peut être null si config.txt est illisible).
     */
    private final Configuration config;

    /**
     * Critères de recherche de l'usager.
     */
    private final Preference preference;

    /**
     * Crée une session, en mode usager au départ.
     *
     * @param domaine       le domaine partagé
     * @param cheminFichier le fichier du domaine
     * @param borne         la borne de l'usager (null pour le gestionnaire)
     * @param config        la configuration (mot de passe), peut être null
     */
    public Session(DomaineSkiable domaine, String cheminFichier, Borne borne, Configuration config) {
        this.domaine = domaine;
        this.cheminFichier = cheminFichier;
        this.borne = borne;
        this.config = config;
        this.modeGestionnaire = false;
        this.preference = new Preference();
    }

    /**
     * Passe la session en mode gestionnaire si le mot de passe est correct.
     *
     * @param mdp le mot de passe saisi
     * @return true si le mot de passe est correct
     */
    public boolean connecterGestionnaire(String mdp) {
        if (config == null) {
            return false;
        }
        if (config.verifierMotDePasse(mdp)) {
            modeGestionnaire = true;
            return true;
        }
        return false;
    }

    /**
     * @return le point de départ par défaut (celui de la borne), ou null s'il n'y a pas de borne
     */
    public Point getDepartParDefaut() {
        if (borne == null) {
            return null;
        }
        return borne.getEmplacement();
    }

    /**
     * @return une description courte, pour la liste des sessions
     */
    public String getDescription() {
        String texte;
        if (modeGestionnaire) {
            texte = "Gestionnaire - " + domaine.getNom();
        } else {
            texte = "Usager - " + domaine.getNom();
        }
        if (borne != null) {
            texte = texte + " - borne " + borne.getId() + " (" + borne.getEmplacement().getNom() + ")";
        }
        return texte;
    }

    /**
     * @return le domaine de la session
     */
    public DomaineSkiable getDomaine() {
        return domaine;
    }

    /**
     * @return le chemin du fichier du domaine
     */
    public String getCheminFichier() {
        return cheminFichier;
    }

    /**
     * @return la borne de l'usager (null pour le gestionnaire)
     */
    public Borne getBorne() {
        return borne;
    }

    /**
     * @return true si la session est en mode gestionnaire
     */
    public boolean isModeGestionnaire() {
        return modeGestionnaire;
    }

    /**
     * @return les critères de l'usager (modifiables directement)
     */
    public Preference getPreference() {
        return preference;
    }
}
