package snowride.application;

/**
 * Point d'entrée de SnowRide : crée la vue et le contrôleur, puis lance l'application.
 * À lancer depuis la racine du projet (le dossier qui contient donnees/).
 */
public class Main {

    /**
     * Classe de lancement : pas d'objet Main.
     */
    private Main() {
    }

    /**
     * Lance l'application console.
     *
     * @param args arguments de la ligne de commande (non utilisés)
     */
    public static void main(String[] args) {
        VueConsole vue = new VueConsole();
        Controleur controleur = new Controleur(vue);
        controleur.demarrer();
    }
}
