package snowride.donnees;

/**
 * Erreur dans un fichier de données (domaine ou configuration).
 * C'est une exception vérifiée : celui qui charge un fichier est obligé de la traiter.
 * Elle garde le numéro de la ligne fautive (0 = erreur qui concerne tout le fichier).
 */
public class FormatFichierException extends Exception {

    /**
     * Numéro de version de la classe (demandé par Java pour toute exception).
     */
    private static final long serialVersionUID = 1L;

    /**
     * Numéro de la ligne fautive, en comptant toutes les lignes à partir de 1.
     */
    private int ligne;

    /**
     * Crée l'exception avec la ligne fautive et la cause.
     * Le message vaut "Ligne 15 : cause", ou seulement la cause si la ligne vaut 0.
     *
     * @param ligne numéro de la ligne fautive (0 si l'erreur concerne tout le fichier)
     * @param cause explication de l'erreur
     */
    public FormatFichierException(int ligne, String cause) {
        super(construireMessage(ligne, cause));
        this.ligne = ligne;
    }

    /**
     * @return le numéro de la ligne fautive (0 si l'erreur concerne tout le fichier)
     */
    public int getLigne() {
        return ligne;
    }

    /**
     * Fabrique le message affiché à l'utilisateur.
     *
     * @param ligne numéro de la ligne fautive
     * @param cause explication de l'erreur
     * @return le message complet
     */
    private static String construireMessage(int ligne, String cause) {
        if (ligne > 0) {
            return "Ligne " + ligne + " : " + cause;
        }
        return cause;
    }
}
